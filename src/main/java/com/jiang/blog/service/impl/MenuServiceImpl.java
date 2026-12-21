package com.jiang.blog.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.jiang.blog.model.VO.MenuTableHeader;
import com.jiang.blog.model.dao.MenuMapper;
import com.jiang.blog.model.dao.UserRoleMapper;
import com.jiang.blog.model.pojo.Menu;
import com.jiang.blog.service.MenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


// 菜单服务实现
@Service
public class MenuServiceImpl extends ServiceImpl<MenuMapper, Menu> implements MenuService {
    @Autowired
    MenuMapper menuMapper;
    @Autowired
    UserRoleMapper userRoleMapper;


    // 批量删除菜单并清理路由缓存
    @Override
    @CacheEvict(value = {"getRouter", "queryOneMenu"}, allEntries = true)
    public boolean deleteManyMenu(List<Menu> Menus) {
        List<Long> ids = Menus.stream()
                .map(Menu::getMenuId)
                .collect(Collectors.toList());
        if (ids.isEmpty()) {
            return false;
        }
        return this.removeByIds(ids);
    }


    // 分页查询菜单列表（按 menu_id 倒序）
    @Override
    public PageInfo queryManyMenu(Integer offset, Integer limit) {
        PageHelper.startPage(offset, limit, "menu_id DESC");

        List<Menu> menus = menuMapper.selectList(new QueryWrapper<Menu>());

        PageInfo pageinfo = new PageInfo<>(menus);

        return pageinfo;
    }

    // 获取菜单动态表头
    @Override
    @Cacheable(value = "queryMenuTableHeader")
    public MenuTableHeader queryMenuTableHeader() {
        return new MenuTableHeader();
    }

    // 查询单个菜单详情
    @Override
    @Cacheable(value = "queryOneMenu")
    public Menu queryOneMenu(Long id) {
        return menuMapper.selectById(id);
    }

    // 更新菜单并清理路由缓存
    @Override
    @CacheEvict(value = {"getRouter", "queryOneMenu"}, allEntries = true)
    public Integer updateOneMenu(Menu menu) {
        return menuMapper.updateById(menu);
    }

    // 获取当前登录用户的菜单路由树
    @Override
    @Cacheable(value = "getRouter", key = "T(cn.dev33.satoken.stp.StpUtil).getLoginId()")
    public List getRouter() {

        List<Menu> origin = filterMenu();
        if (origin == null || origin.isEmpty()) {
            return Collections.emptyList();
        }

        List<Menu> filterMenus = origin.
                stream().
                filter((Menu menu) -> "M".equals(menu.getMenuType())).
                collect(Collectors.toList());

        return generatorTree(filterMenus, origin);
    }


    // 递归构建菜单树
    private List<Map> generatorTree(List<Menu> menus, List<Menu> origin) {
        return menus.stream().map((Menu menu) -> {
            // 筛选当前菜单的子菜单
            List<Menu> builtMenu = origin.stream()
                    .filter(item -> item.getParentId() != null && item.getParentId().equals(menu.getMenuId()))
                    .collect(Collectors.toList());
            // 递归组装下级菜单
            List<Map> children = generatorTree(builtMenu, origin);
            Map<String, Object> complete = BeanUtil.beanToMap(menu);
            complete.put("children", children);
            return complete;
        }).collect(Collectors.toList());

    }

    // 按当前用户角色/权限过滤可见菜单
    private List<Menu> filterMenu() {
        List<Menu> menus;
        boolean containsAdmin = StpUtil.getRoleList()
                .stream()
                .anyMatch(s -> s != null && s.contains("admin"));
        if (containsAdmin) {
            LambdaQueryWrapper<Menu> query = new LambdaQueryWrapper<>();
            menus = menuMapper.selectList(query);
        } else {
            // 根据用户生成路由器
            List<String> permissions = StpUtil.getPermissionList();
            List<String> perms = permissions.stream()
                    .filter(item -> item != null && item.contains("list"))
                    .map(permission -> permission.split(":")[0])
                    .filter(p -> !p.isEmpty())
                    .distinct()
                    .collect(Collectors.toList());
            if (perms.isEmpty()) {
                return Collections.emptyList();
            }
            menus = menuMapper.getMenusByPerms(perms);
        }
        return menus;

    }


    // 删除单个菜单并清理路由缓存
    @Override
    @CacheEvict(value = {"getRouter", "queryOneMenu"}, allEntries = true)
    public boolean deleteMenuByOne(Long id) {
        return this.removeById(id);
    }

    // 新增或更新菜单并清理路由缓存
    @Override
    @CacheEvict(value = {"getRouter", "queryOneMenu"}, allEntries = true)
    public boolean createMenu(Menu menu) {
        return this.saveOrUpdate(menu);
    }


}
