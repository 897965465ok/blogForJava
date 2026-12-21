package com.jiang.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.jiang.blog.model.VO.RoleTableHeader;
import com.jiang.blog.model.dao.MenuMapper;
import com.jiang.blog.model.dao.RoleMapper;
import com.jiang.blog.model.dao.RoleMenuMapper;
import com.jiang.blog.model.dao.UserRoleMapper;
import com.jiang.blog.model.pojo.Menu;
import com.jiang.blog.model.pojo.Role;
import com.jiang.blog.model.pojo.RoleMenu;
import com.jiang.blog.model.pojo.UserRole;
import com.jiang.blog.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

// 角色服务实现
@Service
public class RoleServiceImpl extends ServiceImpl<RoleMapper, Role> implements RoleService {


    @Autowired
    RoleMapper roleMapper;

    @Autowired
    RoleMenuMapper roleMenuMapper;
    @Autowired
    MenuMapper menuMapper;
    @Autowired
    UserRoleMapper userRoleMapper;

    // 查询角色绑定的菜单权限列表（编辑角色回显用）
    @Override
    @Cacheable(value = "getPermsByRoleId")
    public List getPermsByRoleId(Role role) {
        LambdaQueryWrapper<RoleMenu> query = new LambdaQueryWrapper();
        query.eq(RoleMenu::getRoleId, role.getRoleId());
        List<Long> menuId = roleMenuMapper.selectList(query).
                stream().
                map((RoleMenu item) -> item.getMenuId()).
                collect(Collectors.toList());
        return menuId.
                stream().
                map(id -> menuMapper.selectById(id)).
                distinct().
                collect(Collectors.toList());
    }


    // 分页查询角色列表
    @Override
    public PageInfo queryManyRole(Integer offset, Integer limit) {
        PageHelper.startPage(offset, limit);

        QueryWrapper<Role> query = new QueryWrapper();

        List<Role> roles = roleMapper.selectList(query);

        PageInfo pageinfo = new PageInfo<Role>(roles);

        return pageinfo;
    }


    // 获取角色动态表头
    @Override
    @Cacheable(value = "queryRoleTableHeader")
    public RoleTableHeader queryRoleTableHeader() {
        return new RoleTableHeader();
    }

    // 新增角色并绑定菜单权限
    @Override
    @Transactional
    @CacheEvict(value = {"getPermsByRoleId", "getRouter"}, allEntries = true)
    public int createRole(Role role, Menu[] menus) {
        int result = roleMapper.insert(role);
        if (result == 1) {
            if (menus != null) {
                Arrays.stream(menus).forEach((menu -> {
                    RoleMenu roleMenu = new RoleMenu();
                    roleMenu.setMenuId(menu.getMenuId());
                    roleMenu.setRoleId(role.getRoleId());
                    roleMenuMapper.insert(roleMenu);
                }));
            }
            return 1;
        } else {
            return 0;
        }
    }

    // 修改角色并重置其菜单权限关联
    @Override
    @Transactional
    @CacheEvict(value = {"getPermsByRoleId", "getRouter"}, allEntries = true)
    public int changeRole(Role role, Menu[] menus) {
        boolean result = this.saveOrUpdate(role);
        if (result && role.getRoleId() != null) {
            LambdaQueryWrapper<RoleMenu> query = new LambdaQueryWrapper<>();
            query.eq(RoleMenu::getRoleId, role.getRoleId());
            roleMenuMapper.delete(query);
            if (menus != null) {
                Arrays.stream(menus).forEach((menu -> {
                    RoleMenu roleMenu = new RoleMenu();
                    roleMenu.setMenuId(menu.getMenuId());
                    roleMenu.setRoleId(role.getRoleId());
                    roleMenuMapper.insert(roleMenu);
                }));
            }
            return 1;
        } else {
            return 0;
        }
    }


    // 批量删除角色及其关联的角色-菜单、用户-角色记录
    @Override
    @Transactional
    @CacheEvict(value = {"getPermsByRoleId", "getRouter"}, allEntries = true)
    public Long deleteManyRole(ArrayList<Role> roles) {
        if (roles == null || roles.isEmpty()) {
            return 0L;
        }
        List<Long> ids = roles.stream()
                .map(Role::getRoleId)
                .collect(Collectors.toList());
        long count = ids.stream()
                .mapToLong((Long id) -> {
                    LambdaQueryWrapper<RoleMenu> rmQuery = new LambdaQueryWrapper<>();
                    rmQuery.eq(RoleMenu::getRoleId, id);
                    long rmDeleted = roleMenuMapper.delete(rmQuery);
                    LambdaQueryWrapper<UserRole> urQuery = new LambdaQueryWrapper<>();
                    urQuery.eq(UserRole::getRoleId, id);
                    long urDeleted = userRoleMapper.delete(urQuery);
                    return rmDeleted + urDeleted;
                }).sum();
        long result = roleMapper.deleteBatchIds(ids);
        return count + result;
    }

}
