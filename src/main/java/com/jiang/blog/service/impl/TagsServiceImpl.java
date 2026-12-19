package com.jiang.blog.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jiang.blog.exception.BlogException;
import com.jiang.blog.exception.BlogExceptionEnum;
import com.jiang.blog.model.VO.TagsTableHeader;
import com.jiang.blog.model.dao.TagsMapper;
import com.jiang.blog.model.pojo.Tags;
import com.jiang.blog.service.TagsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class TagsServiceImpl  extends ServiceImpl<TagsMapper, Tags> implements TagsService {

    @Autowired
    TagsMapper tagsMapper;

    @Override
    @Cacheable(value = "queryByTags")
    public List<Tags> queryByTags() {
        List<Tags> tagsList;
        tagsList = tagsMapper.queryByTagsAll();
        return tagsList;
    }

    @Override
    @CacheEvict(value = "queryByTags", allEntries = true)
    public int creatByTags(String articleTag) {

        Integer exists = tagsMapper.tagsExists(articleTag);

        if (exists == null || exists == 0) {
            Tags tags = new Tags();
            tags.setArticleTag(articleTag);
            return tagsMapper.insert(tags);
        } else {
            return 0;
        }
    }

    @Override
    @CacheEvict(value = "queryByTags", allEntries = true)
    public boolean deleteTags(ArrayList<Long> id) {
        return this.removeByIds(id);
    }

    @Override
    @CacheEvict(value = "queryByTags", allEntries = true)
    public Long updateTags(Long id, String content) {
        Tags tags = tagsMapper.selectById(id);
        if (tags == null) {
            throw new BlogException(BlogExceptionEnum.TAGS_NOT_EXISTS);
        } else {
            tags.setArticleTag(content);
            return (long) tagsMapper.updateById(tags);
        }
    }
    @Override
    @Cacheable(value = "TagsTableHeader")
    public TagsTableHeader queryTagsTableHeader() {
        return new TagsTableHeader();
    }
}
