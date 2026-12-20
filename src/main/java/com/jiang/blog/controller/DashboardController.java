package com.jiang.blog.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.jiang.blog.common.ApiRestResponse;
import com.jiang.blog.model.VO.DashboardStatsVO;
import com.jiang.blog.model.dao.ArticleMapper;
import com.jiang.blog.model.dao.TagsMapper;
import com.jiang.blog.model.dao.UserMapper;
import com.jiang.blog.model.pojo.Article;
import com.jiang.blog.model.pojo.User;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/v1")
public class DashboardController {

    private static final DateTimeFormatter ISO_DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter SHORT_DATE = DateTimeFormatter.ofPattern("MM-dd");

    @Autowired
    private ArticleMapper articleMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private TagsMapper tagsMapper;

    @ApiOperation("仪表盘聚合统计")
    @GetMapping("/dashboard/stats")
    public ApiRestResponse<DashboardStatsVO> getDashboardStats() {
        // 仅查询统计所需轻量列，避免加载文章正文 content
        QueryWrapper<Article> statsQuery = new QueryWrapper<>();
        statsQuery.select("id", "name", "tag", "watch_number", "like_count", "created_at")
                .orderByDesc("id");
        List<Article> articles = articleMapper.selectList(statsQuery);

        long totalViews = 0L;
        long totalLikes = 0L;
        Map<String, Long> tagCounter = new HashMap<>();
        Map<String, Long> dayCounter = new LinkedHashMap<>();

        LocalDate today = LocalDate.now();
        for (int i = 6; i >= 0; i--) {
            dayCounter.put(today.minusDays(i).format(ISO_DATE), 0L);
        }

        for (Article article : articles) {
            totalViews += article.getWatchNumber() != null ? article.getWatchNumber() : 0L;
            totalLikes += article.getLikeCount() != null ? article.getLikeCount() : 0L;

            String tagName = (article.getTag() != null && !article.getTag().trim().isEmpty())
                    ? article.getTag().trim()
                    : "未分类";
            tagCounter.put(tagName, tagCounter.getOrDefault(tagName, 0L) + 1L);

            if (article.getCreatedAt() != null) {
                LocalDate createdDate = article.getCreatedAt().toInstant()
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate();
                String key = createdDate.format(ISO_DATE);
                if (dayCounter.containsKey(key)) {
                    dayCounter.put(key, dayCounter.get(key) + 1L);
                }
            }
        }

        List<DashboardStatsVO.TagStat> topTags = tagCounter.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(5)
                .map(e -> new DashboardStatsVO.TagStat(e.getKey(), e.getValue()))
                .collect(Collectors.toList());

        List<DashboardStatsVO.TrendPoint> weeklyTrend = new ArrayList<>();
        for (Map.Entry<String, Long> entry : dayCounter.entrySet()) {
            LocalDate d = LocalDate.parse(entry.getKey(), ISO_DATE);
            weeklyTrend.add(new DashboardStatsVO.TrendPoint(
                    entry.getKey(),
                    d.format(SHORT_DATE),
                    entry.getValue()
            ));
        }

        List<Article> recentArticles = articles.stream().limit(6).collect(Collectors.toList());

        QueryWrapper<User> userQuery = new QueryWrapper<>();
        userQuery.eq("del_flag", "0");
        long userCount = userMapper.selectCount(userQuery);
        long tagCount = tagsMapper.selectCount(null);

        DashboardStatsVO vo = new DashboardStatsVO(
                articles.size(),
                userCount,
                tagCount,
                totalViews,
                totalLikes,
                topTags,
                weeklyTrend,
                recentArticles
        );
        return ApiRestResponse.success(vo);
    }
}
