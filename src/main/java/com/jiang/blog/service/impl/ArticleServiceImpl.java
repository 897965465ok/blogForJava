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

    // 删除单篇文章（仅删除数据库记录）
    @Override
    @Transactional
    public Integer deleteOneArticle(Long id) {
        return articleMapper.deleteById(id);
    }

    // 批量删除文章（仅删除数据库记录）
    @Override
    @Transactional
    public boolean deleteManyArticle(ArrayList<Long> ids) {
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

    // 新增文章（正文直接存入数据库，不再同步 MinIO）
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
        // 提取安全文件名并读取正文入库
        String safeFileName = extractSafeFileName(file.getOriginalFilename());
        target.setName(safeFileName);
        target.setArticlePath("");
        target.setContent(readFileContent(file));
        target.setCreatedAt(new Date());
        target.setUpdatedAt(new Date());
        this.save(target);
        return "成功";
    }

    // 修改文章（仅更新数据库，不再同步 MinIO）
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
        // 有上传新文件时，读取文件内容更新正文
        if (file != null && !file.isEmpty()) {
            String newFileName = extractSafeFileName(file.getOriginalFilename());
            article.setContent(readFileContent(file));
            if (article.getName() == null || article.getName().trim().isEmpty()) {
                article.setName(newFileName);
            }
        }
        article.setUpdatedAt(new Date());
        this.updateById(article);
        return "成功";
    }

    // 批量导入文章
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

                // 直接读取 Markdown 正文写入数据库，不再同步到 MinIO
                Article article = new Article();
                article.setName(fileName);
                article.setArticlePath("");
                article.setTag(tag);
                article.setContent(readFileContent(file));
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

    // 按 UTF-8 读取上传文件的正文内容
    private String readFileContent(MultipartFile file) {
        StringBuilder content = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
        } catch (Exception e) {
            throw new BlogException(BlogExceptionEnum.REQUEST_PARAM_ERROR.getCode(), "读取文件内容失败: " + e.getMessage());
        }
        return content.toString();
    }

    // 字符串安全转 Long，空或非法时返回 null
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

    // 提取纯文件名，防止路径穿越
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

}
