package com.jiang.blog.model.VO;

import com.jiang.blog.model.pojo.Article;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DashboardStatsVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private long articleCount;
    private long userCount;
    private long tagCount;
    private long totalViews;
    private long totalLikes;
    private List<TagStat> topTags;
    private List<TrendPoint> weeklyTrend;
    private List<Article> recentArticles;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TagStat implements Serializable {
        private static final long serialVersionUID = 1L;
        private String name;
        private long count;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TrendPoint implements Serializable {
        private static final long serialVersionUID = 1L;
        private String date;
        private String label;
        private long count;
    }
}
