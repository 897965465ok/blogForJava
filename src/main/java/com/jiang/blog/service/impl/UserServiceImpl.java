package com.jiang.blog.service.impl;

import cn.dev33.satoken.stp.SaTokenInfo;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.jiang.blog.exception.BlogException;
import com.jiang.blog.exception.BlogExceptionEnum;
import com.jiang.blog.model.VO.UserAndRolesIdVO;
import com.jiang.blog.model.VO.UserInfoVO;
import com.jiang.blog.model.VO.UserTableHeader;
import com.jiang.blog.model.dao.MenuMapper;
import com.jiang.blog.model.dao.UserMapper;
import com.jiang.blog.model.dao.UserRoleMapper;
import com.jiang.blog.model.pojo.Role;
import com.jiang.blog.model.pojo.User;
import com.jiang.blog.model.pojo.UserRole;
import com.jiang.blog.service.UserService;
import com.jiang.blog.utils.Crypt;
import com.jiang.blog.utils.RedisCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

// 用户服务实现
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    @Autowired
    UserMapper userMapper;


    @Autowired
    MenuMapper menuMapper;
    @Autowired
    UserRoleMapper userRoleMapper;

    @Autowired
    RedisCache redisCache;


    // 查询用户拥有的角色列表
    @Override
    @Cacheable(value = "queryRolesByUserId")
    public List<Role> queryRolesByUserId(User user) {
        return userMapper.queryRolesByUserId(user.getUserId());

    }

    // 查询用户权限关联的角色列表
    @Override
    @Cacheable(value = "queryPermissionByUserId")
    public List<Role> queryPermissionByUserId(User user) {
        List<Role> roles = userMapper.queryRolesByUserId(user.getUserId());
        return roles;
    }

    // 获取用户动态表头
    @Override
    @Cacheable(value = "queryUserTableHeader")
    public UserTableHeader queryUserTableHeader() {
        return new UserTableHeader();
    }

    // 分页查询用户列表
    @Override
    public PageInfo queryManyUser(Integer offset, Integer limit) {
        PageHelper.startPage(offset, limit);
        List<User> userList = userMapper.queryManyUser();
        return new PageInfo<>(userList);
    }

    // 批量删除用户及对应用户-角色关系
    @Override
    @Transactional
    public int deleteManyUser(ArrayList<Long> ids) {
        ids.stream().
                forEach((id) -> {
                    LambdaQueryWrapper<UserRole> query = new LambdaQueryWrapper<UserRole>();
                    query.eq(UserRole::getUserId, id);
                    userRoleMapper.delete(query);
                });
        return userMapper.deleteBatchIds(ids);
    }


    // 更新用户信息（传入新密码时自动加密，留空则不修改原密码）
    @Override
    public int userUpdate(User user) {
        if (user.getPassword() != null && !user.getPassword().trim().isEmpty()) {
            user.setPassword(Crypt.encrypt(user.getPassword()));
        } else {
            user.setPassword(null);
        }
        return userMapper.updateById(user);
    }

    // 注册新用户并绑定角色
    @Override
    @Transactional
    public Long register(UserAndRolesIdVO userAndRolesIdVO) {
        User user = userAndRolesIdVO.getUser();
        List<String> roleId = userAndRolesIdVO.getRolesId();
        Integer exists = userMapper.userExists(user.getUserName());
        if (exists != null && exists > 0) {
            throw new BlogException(BlogExceptionEnum.USER_EXISTS);
        }
        user.setPassword(Crypt.encrypt(user.getPassword()));
        userMapper.insert(user);
        Long id = user.getUserId();
        if (roleId != null && !roleId.isEmpty()) {
            for (String item : roleId) {
                if (item == null || item.trim().isEmpty()) {
                    continue;
                }
                UserRole userRole = new UserRole();
                userRole.setRoleId(Long.parseLong(item));
                userRole.setUserId(id);
                userRoleMapper.insert(userRole);
            }
        }
        return id;
    }


    // 用户登录校验，成功则返回 Token 及角色权限信息
    @Override
    public Map<String, Object> userLogin(String account, String password) {
        User user = userMapper.selectByUserName(account);
        if (!Objects.isNull(user) && password.equals(Crypt.decrypt(user.getPassword()))) {
            StpUtil.login(user.getUserId());
            List<String> permissions = StpUtil.getPermissionList();
            List<String> roles = StpUtil.getRoleList();
            Map<String, Object> userInfo = BeanUtil.beanToMap(StpUtil.getTokenInfo());
            userInfo.put("permissions", permissions);
            userInfo.put("roles", roles);
            userInfo.put("user", user);
            return userInfo;
        }
        return null;

    }

    // 用户退出登录
    @Override
    public SaTokenInfo userLogout() {
        if (StpUtil.isLogin()) {
            SaTokenInfo tokenInfo = StpUtil.getTokenInfo();
            StpUtil.logout(tokenInfo.loginId);
            return tokenInfo;
        } else {
            throw new BlogException(BlogExceptionEnum.USER_NOT_LOGIN);
        }
    }


    // 根据账号查询用户
    @Override
    public User selectByUserName(String account) {
        User user = userMapper.selectByUserName(account);
        if (!Objects.isNull(user)) {
            return user;
        }
        return null;

    }

    // 获取当前登录用户的详情、角色与权限列表
    @Override
    public UserInfoVO getInfo() {
        UserInfoVO info = new UserInfoVO();
        String id = String.valueOf(StpUtil.getLoginId());
        User user = userMapper.selectById(id);
        info.setUser(user);
        List<String> permissions = StpUtil.getPermissionList();
        List<String> roles = StpUtil.getRoleList();
        info.setPermissions(permissions);
        info.setRoles(roles);
        return info;
    }


}
