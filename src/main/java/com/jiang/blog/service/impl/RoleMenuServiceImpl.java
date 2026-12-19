package com.jiang.blog.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jiang.blog.model.dao.RoleMenuMapper;
import com.jiang.blog.model.pojo.RoleMenu;
import com.jiang.blog.service.RoleMenuService;

import org.springframework.stereotype.Service;

@Service
public class RoleMenuServiceImpl extends ServiceImpl<RoleMenuMapper, RoleMenu> implements RoleMenuService {
}
