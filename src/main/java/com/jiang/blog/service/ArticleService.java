package com.jiang.blog.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.github.pagehelper.PageInfo;
import com.jiang.blog.model.VO.ArticleAndFileVO;
import com.jiang.blog.model.VO.ArticleTableHeader;
import com.jiang.blog.model.pojo.Article;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public interface ArticleService  extends IService<Article> {
    PageInfo queryArticlesByTags(String tags, Integer offset, Integer limit);

    PageInfo queryManyArticle(Integer offset, Integer limit);

    Integer deleteOneArticle(Long id);

    boolean deleteManyArticle(ArrayList<Long> id);

    Article queryOneArticle(Long id);

    void favor(Long id);

    void visit(Long id);


    ArticleTableHeader ArticleTableHeader();




    String addOneArticle(ArticleAndFileVO articleAndFileVO) throws IOException;


    String updateOneArticle(Article article, MultipartFile file);

    Integer batchAddArticles(List<MultipartFile> files) throws IOException;
}
