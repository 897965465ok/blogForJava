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

// 标签服务实现
@Service
public class TagsServiceImpl extends ServiceImpl<TagsMapper, Tags> implements TagsService {

    @Autowired
    TagsMapper tagsMapper;

    // 查询全部标签（带缓存）
    @Override
    @Cacheable(value = "queryByTags")
    public List<Tags> queryByTags() {
        List<Tags> tagsList;
        tagsList = tagsMapper.queryByTagsAll();
        return tagsList;
    }

    // 新增标签（已存在则返回 0，同时清空缓存）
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

    // 批量删除标签
    @Override
    @CacheEvict(value = "queryByTags", allEntries = true)
    public boolean deleteTags(ArrayList<Long> id) {
        return this.removeByIds(id);
    }

    // 修改标签名称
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
    // 获取标签动态表头
    @Override
    @Cacheable(value = "TagsTableHeader")
    public TagsTableHeader queryTagsTableHeader() {
        return new TagsTableHeader();
    }
}
