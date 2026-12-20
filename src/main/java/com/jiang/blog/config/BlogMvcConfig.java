package com.jiang.blog.config;


import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.router.SaHttpMethod;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 描述：     配置地址映射
 */
@Configuration
public class BlogMvcConfig implements WebMvcConfigurer {


    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/static/**").addResourceLocations("classpath:/static/");
    }


    // CORS 跨域
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowCredentials(true)
                .allowedOriginPatterns("*")
                .allowedMethods(new String[]{"GET", "POST", "PUT", "DELETE"})
                .allowedHeaders("*")
                .exposedHeaders("*");
    }


    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        String[] excludePatterns = {
                "/v1/login",
                "/static/**",
                "/swagger-ui/**",
                "/swagger-ui.html",
                "/v2/api-docs",
                "/v3/api-docs/**",
                "/swagger-resources/**",
                "/webjars/**",
                "/favicon.ico",
                "/error"
        };

        // 注册 Sa-Token 登录拦截器（精确按 HTTP 方法放行前台博客只读浏览接口，避免放行同路径的 POST /v1/tags）
        registry
                .addInterceptor(new SaInterceptor(handler -> {
                    SaRouter.match(SaHttpMethod.GET)
                            .match(
                                    "/v1/queryManyArticle",
                                    "/v1/queryOneArticle",
                                    "/v1/tags",
                                    "/v1/query",
                                    "/v1/wallhaven",
                                    "/v1/watchnumber",
                                    "/v1/favor")
                            .stop();
                    StpUtil.checkLogin();
                }))
                .addPathPatterns("/**")
                .excludePathPatterns(excludePatterns);

        // 注册 Sa-Token 权限拦截器
        registry.addInterceptor(new SaInterceptor(handle -> {
            // 文章拦截（列表与详情 GET 公开浏览，写操作与表头仍需权限）
            SaRouter.match(SaHttpMethod.DELETE).match("/v1/deleteArticle").check(r -> StpUtil.checkPermission("article:delete"));
            SaRouter.match(SaHttpMethod.POST).match("/v1/deleteManyArticle").check(r -> StpUtil.checkPermission("article:delete"));
            SaRouter.match(SaHttpMethod.GET).match("/v1/queryArticleTableHeader").check(r -> StpUtil.checkPermission("article:query"));
            SaRouter.match(SaHttpMethod.POST).match("/v1/addOneArticle").check(r -> StpUtil.checkPermission("article:plus"));
            SaRouter.match(SaHttpMethod.POST).match("/v1/batchAddArticles").check(r -> StpUtil.checkPermission("article:plus"));
            SaRouter.match(SaHttpMethod.POST).match("/v1/updateOneArticle").check(r -> StpUtil.checkPermission("article:edit"));

            // 菜单拦截
            SaRouter.match(SaHttpMethod.POST).match("/v1/createMenu").check(r -> StpUtil.checkPermission("menu:plus"));
            SaRouter.match(SaHttpMethod.GET).match("/v1/deleteMenu").check(r -> StpUtil.checkPermission("menu:delete"));
            SaRouter.match(SaHttpMethod.DELETE).match("/v1/deleteMenu").check(r -> StpUtil.checkPermission("menu:delete"));
            SaRouter.match(SaHttpMethod.POST).match("/v1/deleteManyMenu").check(r -> StpUtil.checkPermission("menu:delete"));
            SaRouter.match(SaHttpMethod.GET).match("/v1/menus").check(r -> StpUtil.checkPermission("menu:query"));
            SaRouter.match(SaHttpMethod.GET).match("/v1/queryMenuTableHeader").check(r -> StpUtil.checkPermission("menu:query"));
            SaRouter.match(SaHttpMethod.GET).match("/v1/menu").check(r -> StpUtil.checkPermission("menu:query"));
            SaRouter.match(SaHttpMethod.POST).match("/v1/updateMenu").check(r -> StpUtil.checkPermission("menu:edit"));
            SaRouter.match(SaHttpMethod.GET).match("/v1/getRouter").check(r -> StpUtil.checkPermission("menu:query"));

            // 角色拦截
            SaRouter.match(SaHttpMethod.GET).match("/v1/queryManyRole").check(r -> StpUtil.checkPermission("role:query"));
            SaRouter.match(SaHttpMethod.GET).match("/v1/queryRoleTableHeader").check(r -> StpUtil.checkPermission("role:query"));
            SaRouter.match(SaHttpMethod.POST).match("/v1/createRole").check(r -> StpUtil.checkPermission("role:plus"));
            SaRouter.match(SaHttpMethod.POST).match("/v1/changeRole").check(r -> StpUtil.checkPermission("role:edit"));
            SaRouter.match(SaHttpMethod.POST).match("/v1/deleteManyRole").check(r -> StpUtil.checkPermission("role:delete"));
            SaRouter.match(SaHttpMethod.POST).match("/v1/getAllRoles").check(r -> StpUtil.checkPermission("role:query"));
            SaRouter.match(SaHttpMethod.POST).match("/v1/getPermsByRoleId").check(r -> StpUtil.checkPermission("role:query"));

            // 标签拦截（GET /v1/tags 与 GET /v1/query 公开浏览，写操作与表头仍需权限）
            SaRouter.match(SaHttpMethod.POST).match("/v1/tags").check(r -> StpUtil.checkPermission("tags:plus"));
            SaRouter.match(SaHttpMethod.GET).match("/v1/queryTagsTableHeader").check(r -> StpUtil.checkPermission("tags:query"));
            SaRouter.match(SaHttpMethod.POST).match("/v1/deleteTags").check(r -> StpUtil.checkPermission("tags:delete"));
            SaRouter.match(SaHttpMethod.POST).match("/v1/updateTags").check(r -> StpUtil.checkPermission("tags:edit"));

            // 用户管理
            SaRouter.match(SaHttpMethod.POST).match("/v1/register").check(r -> StpUtil.checkPermission("user:plus"));
            SaRouter.match(SaHttpMethod.POST).match("/v1/userUpdate").check(r -> StpUtil.checkPermission("user:edit"));
            SaRouter.match(SaHttpMethod.POST).match("/v1/deleteManyUser").check(r -> StpUtil.checkPermission("user:delete"));
            SaRouter.match(SaHttpMethod.GET).match("/v1/queryUserTableHeader").check(r -> StpUtil.checkPermission("user:query"));
            SaRouter.match(SaHttpMethod.GET).match("/v1/queryManyUser").check(r -> StpUtil.checkPermission("user:query"));
            SaRouter.match(SaHttpMethod.POST).match("/v1/queryRolesByUserId").check(r -> StpUtil.checkPermission("user:query"));
            SaRouter.match(SaHttpMethod.POST).match("/v1/getInfo").check(r -> StpUtil.checkPermission("user:query"));

        })).addPathPatterns("/**").excludePathPatterns(excludePatterns);
    }
}