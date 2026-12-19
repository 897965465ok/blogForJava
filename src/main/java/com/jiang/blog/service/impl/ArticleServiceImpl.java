package com.jiang.blog.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.jiang.blog.exception.BlogException;
import com.jiang.blog.exception.BlogExceptionEnum;
import com.jiang.blog.model.VO.ArticleAndFileVO;
import com.jiang.blog.model.VO.ArticleTableHeader;
import com.jiang.blog.model.dao.ArticleMapper;
import com.jiang.blog.model.pojo.Article;
import com.jiang.blog.service.ArticleService;
import com.jiang.blog.utils.MinioServiceClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Slf4j
@Service
public class ArticleServiceImpl extends ServiceImpl<ArticleMapper, Article> implements ArticleService {
    @Autowired
    ArticleMapper articleMapper;

    @Autowired
    MinioServiceClient minioServiceClient;


    @Override
    // 根据标签查询
    public PageInfo queryArticlesByTags(String tags, Integer offset, Integer limit) {
        PageHelper.startPage(offset, limit);
        List<Article> articles = articleMapper.queryArticlesByTags(tags);
        PageInfo pageinfo = new PageInfo<>(articles);
        return pageinfo;
    }

    // 查询文章
    @Override
    public PageInfo queryManyArticle(Integer offset, Integer limit) {
        // DESC表示降序
        PageHelper.startPage(offset, limit, "id DESC");
        List<Article> articles = articleMapper.queryArticles(offset, limit);
        PageInfo pageinfo = new PageInfo<>(articles);

        return pageinfo;
    }

    @Override
    @Transactional
    public Integer deleteOneArticle(Long id) {
        Article article = articleMapper.selectById(id);
        int deleted = articleMapper.deleteById(id);
        if (deleted > 0 && article != null && article.getName() != null) {
            try {
                minioServiceClient.removeObject(article.getName());
            } catch (Exception e) {
                log.warn("删除 Minio 文件失败: {}", article.getName(), e);
            }
        }
        return deleted;
    }

    @Override
    @Transactional
    public boolean deleteManyArticle(ArrayList<Long> ids) {
        // 先查出所有文章，获取文件名
        List<Article> articles = articleMapper.selectBatchIds(ids);
        for (Article article : articles) {
            if (article != null && article.getName() != null) {
                try {
                    minioServiceClient.removeObject(article.getName());
                } catch (Exception e) {
                    log.warn("删除 Minio 文件失败: {}", article.getName(), e);
                }
            }
        }
        return this.removeByIds(ids);
    }

    @Override
    public Article queryOneArticle(Long id) {
        return articleMapper.selectById(id.longValue());
    }


    @Override
    @Transactional
    public void favor(Long id) {
        int updated = articleMapper.incrementLike(id);
        if (updated == 0) {
            throw new BlogException(BlogExceptionEnum.ARTICLE_NOT_EXISTS);
        }
    }

    @Override
    @Transactional
    public void visit(Long id) {
        int updated = articleMapper.incrementWatchNumber(id);
        if (updated == 0) {
            throw new BlogException(BlogExceptionEnum.ARTICLE_NOT_EXISTS);
        }
    }

    @Override
    @Cacheable(value = "ArticleTableHeader")
    public ArticleTableHeader ArticleTableHeader() {
        return new ArticleTableHeader();
    }

    @Override
    @Transactional
    public String addOneArticle(ArticleAndFileVO articleAndFileVO) {
        MultipartFile file = articleAndFileVO.getFile();
        if (file == null || file.isEmpty()) {
            throw new BlogException(BlogExceptionEnum.REQUEST_PARAM_ERROR.getCode(), "上传文件不能为空");
        }
        Article target = new Article();
        BeanUtils.copyProperties(articleAndFileVO, target);
        target.setHot(parseNullableLong(articleAndFileVO.getHot()));
        target.setSideArticle(parseNullableLong(articleAndFileVO.getSideArticle()));
        String safeFileName = extractSafeFileName(file.getOriginalFilename());
        String fileUrl = minioServiceClient.putObject(file, safeFileName);
        target.setName(safeFileName);
        target.setArticlePath(fileUrl);
        target.setCreatedAt(new Date());
        target.setUpdatedAt(new Date());
        try {
            this.save(target);
        } catch (Exception e) {
            safeRemoveObject(safeFileName);
            throw e;
        }
        return fileUrl;
    }

    @Override
    @Transactional
    public String updateOneArticle(Article article, MultipartFile file) {
        if (article == null || article.getId() == null) {
            throw new BlogException(BlogExceptionEnum.REQUEST_PARAM_ERROR);
        }
        Article existing = articleMapper.selectById(article.getId());
        if (existing == null) {
            throw new BlogException(BlogExceptionEnum.ARTICLE_NOT_EXISTS);
        }
        String oldFileName = existing.getName();
        String newFileName = null;
        if (file != null && !file.isEmpty()) {
            newFileName = extractSafeFileName(file.getOriginalFilename());
            String fileUrl = minioServiceClient.putObject(file, newFileName);
            article.setArticlePath(fileUrl);
            article.setName(newFileName);
        }
        article.setUpdatedAt(new Date());
        try {
            this.updateById(article);
        } catch (Exception e) {
            if (newFileName != null) {
                safeRemoveObject(newFileName);
            }
            throw e;
        }
        if (newFileName != null && oldFileName != null && !oldFileName.equals(newFileName)) {
            safeRemoveObject(oldFileName);
        }
        return "成功";
    }

    @Override
    @Transactional
    public Integer batchAddArticles(List<MultipartFile> files) {
        int count = 0;
        for (MultipartFile file : files) {
            try {
                String originalName = file.getOriginalFilename();
                if (originalName == null || !originalName.toLowerCase().endsWith(".md")) continue;

                // 兼容 Windows/Unix 路径分隔符，提取文件夹名作为 tag
                String normalized = originalName.replace('\\', '/');
                String tag = "";
                String fileName = normalized;
                if (normalized.contains("/")) {
                    String[] parts = normalized.split("/");
                    if (parts.length >= 2) {
                        tag = parts[parts.length - 2];
                        fileName = parts[parts.length - 1];
                    }
                }
                fileName = extractSafeFileName(fileName);

                // 读取 markdown 内容
                StringBuilder content = new StringBuilder();
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        content.append(line).append("\n");
                    }
                }

                // 上传到 Minio（与数据库 article.name 保持一致）
                String fileUrl = minioServiceClient.putObject(file, fileName);
                if (fileUrl == null) continue;

                // 创建文章记录
                Article article = new Article();
                article.setName(fileName);
                article.setArticlePath(fileUrl);
                article.setTag(tag);
                article.setContent(content.toString());
                article.setCreatedAt(new Date());
                article.setUpdatedAt(new Date());
                this.save(article);
                count++;
            } catch (Exception e) {
                log.error("批量导入文章失败: {}", file.getOriginalFilename(), e);
            }
        }
        return count;
    }

    private Long parseNullableLong(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException e) {
            log.warn("无法解析为 Long 的字段值: {}", value);
            return null;
        }
    }

    private String extractSafeFileName(String originalName) {
        if (originalName == null || originalName.trim().isEmpty()) {
            throw new BlogException(BlogExceptionEnum.REQUEST_PARAM_ERROR.getCode(), "文件名不能为空");
        }
        String normalized = originalName.replace('\\', '/');
        int lastSlash = normalized.lastIndexOf('/');
        String baseName = lastSlash >= 0 ? normalized.substring(lastSlash + 1) : normalized;
        if (baseName.isEmpty() || baseName.contains("..")) {
            throw new BlogException(BlogExceptionEnum.REQUEST_PARAM_ERROR.getCode(), "非法文件名");
        }
        return baseName;
    }

    private void safeRemoveObject(String objectName) {
        try {
            minioServiceClient.removeObject(objectName);
        } catch (Exception e) {
            log.warn("删除 Minio 文件失败: {}", objectName, e);
        }
    }
}
