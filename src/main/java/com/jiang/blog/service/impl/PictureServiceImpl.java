package com.jiang.blog.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.jiang.blog.model.dao.PictureUrlMapper;
import com.jiang.blog.model.pojo.PictureUrl;
import com.jiang.blog.service.PictureService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

// 图片服务实现
@Service
public class PictureServiceImpl extends ServiceImpl<PictureUrlMapper, PictureUrl> implements PictureService {
    @Autowired
    PictureUrlMapper pictureUrlMapper;

    // 分页查询图片列表（按 id 倒序）
    @Override
    public PageInfo queryManyPicture(Integer offset, Integer limit) {
        PageHelper.startPage(offset, limit, "id DESC");
        List<PictureUrl> pictureUrlList = pictureUrlMapper.queryManyPicture(offset, limit);
        PageInfo pageinfo = new PageInfo<>(pictureUrlList);

        return pageinfo;
    }
}
