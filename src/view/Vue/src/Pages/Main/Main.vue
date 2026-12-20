<template>
  <div class="main-grid">
    <!-- 左侧主内容 -->
    <div class="content-left">
      <Carousel></Carousel>

      <div class="section-head">
        <div class="section-title-group">
          <h2 class="section-title">最新文章</h2>
          <span v-if="totalCount > 0" class="section-count">共 {{ totalCount }} 篇</span>
        </div>

        <div class="filter-tabs" role="tablist" aria-label="文章筛选">
          <button
            v-for="tab in tabs"
            :key="tab.key"
            type="button"
            :class="['filter-tab', activeTab === tab.key ? 'is-active' : '']"
            @click="activeTab = tab.key"
          >
            {{ tab.label }}
          </button>
        </div>
      </div>

      <div v-if="filteredArticles.length" class="article-list">
        <Articler
          v-for="item in filteredArticles"
          :key="item.id || item.uuid"
          :article="item"
        ></Articler>
      </div>
      <div v-else class="empty-card">
        <p>{{ articles.length ? '当前筛选下暂无文章，试试切换回「全部」。' : '正在加载文章列表，或暂时还没有发布的文章。' }}</p>
      </div>

      <div v-if="totalCount > pageSize" class="pagination-bar">
        <span class="page-summary">第 {{ currentPage }} 页 / 共 {{ totalPages }} 页</span>
        <el-pagination
          background
          :current-page="currentPage"
          :page-size="pageSize"
          :total="totalCount"
          layout="prev, pager, next"
          @current-change="handlePageChange"
        ></el-pagination>
      </div>
    </div>

    <!-- 右侧吸顶侧栏 -->
    <aside class="content-right">
      <Profile></Profile>

      <div v-if="recommended.length" class="side-panel">
        <div class="side-head">
          <h3 class="side-title">推荐阅读</h3>
          <span class="side-badge">TOP {{ recommended.length }}</span>
        </div>
        <ReArticle
          v-for="(item, idx) in recommended"
          :key="item.id || item.uuid || idx"
          :article="item"
          :rank="idx + 1"
        ></ReArticle>
      </div>

      <div v-if="tags.length" class="side-panel">
        <div class="side-head">
          <h3 class="side-title">分类标签</h3>
        </div>
        <div class="tag-cloud">
          <router-link
            v-for="tag in tags.slice(0, 18)"
            :key="tag.id"
            :to="{ path: '/note', query: { tag: tag.articleTag } }"
            class="tag-chip"
          >
            {{ tag.articleTag }}
          </router-link>
        </div>
      </div>
    </aside>
  </div>
</template>

<script>
import Carousel from "./Carousel/Carousel";
import Profile from "./Profile/Profile";
import { mapActions, mapState } from "vuex";
import * as api from "../../api/BlogApi";

export default {
  components: {
    Carousel,
    Profile
  },
  data() {
    return {
      currentPage: 1,
      pageSize: 10,
      activeTab: "all",
      tabs: [
        { key: "all", label: "全部" },
        { key: "hot", label: "热门" },
        { key: "rec", label: "推荐" }
      ]
    };
  },
  async created() {
    try {
      if (!this.$store.state.pictures || this.$store.state.pictures.length <= 1) {
        var pictures = await api.wallhaven();
        if (pictures && pictures.list) {
          await this.wallhaven(pictures.list);
        }
      }
    } catch (e) {
      // 忽略壁纸接口异常
    }

    try {
      var tagRes = await this.$api.get("v1/tags");
      if (tagRes && tagRes.data && tagRes.data.result) {
        await this.setRecommen({
          tags: tagRes.data.result
        });
      }
    } catch (e) {
      // 忽略标签接口异常
    }

    await this.fetchArticles(1);
  },
  computed: {
    ...mapState({
      articles: state => (state.articlers && state.articlers.length ? state.articlers : []),
      totalCount: state => state.articleTotal || 0,
      tags: state => (state.recommen && state.recommen.tags ? state.recommen.tags : [])
    }),
    filteredArticles() {
      if (this.activeTab === "hot") {
        var hotList = this.articles.filter(function(a) { return String(a.hot) === "1"; });
        if (hotList.length) return hotList;
        return this.articles.slice().sort(function(a, b) {
          return (Number(b.watchNumber) || 0) - (Number(a.watchNumber) || 0);
        });
      }
      if (this.activeTab === "rec") {
        var recList = this.articles.filter(function(a) { return String(a.rec) === "1"; });
        if (recList.length) return recList;
        return this.articles.slice(0, 6);
      }
      return this.articles;
    },
    recommended() {
      return this.articles.slice().sort(function(a, b) {
        return (Number(b.watchNumber) || 0) - (Number(a.watchNumber) || 0);
      }).slice(0, 5);
    },
    totalPages() {
      return Math.max(1, Math.ceil(this.totalCount / this.pageSize));
    }
  },
  methods: {
    ...mapActions(["changeAll", "setArticleTotal", "getPictures", "setRecommen", "wallhaven"]),
    async fetchArticles(page) {
      try {
        var artRes = await this.$api.get("v1/queryManyArticle", {
          params: {
            offset: page,
            limit: this.pageSize
          }
        });
        var result = artRes && artRes.data && artRes.data.result;
        if (result && result.list) {
          await this.changeAll(result.list);
          await this.setArticleTotal(Number(result.total) || result.list.length);
        }
      } catch (e) {
        // 忽略文章接口异常
      }
    },
    async handlePageChange(page) {
      this.currentPage = page;
      this.activeTab = "all";
      await this.fetchArticles(page);
      window.scrollTo({ top: 0, behavior: "smooth" });
    }
  }
};
</script>

<style lang="scss" scoped>
.main-grid {
  display: flex;
  align-items: flex-start;
}

.content-left {
  flex: 1;
  min-width: 0;
  margin-right: 24px;
}

.content-right {
  width: 312px;
  flex-shrink: 0;
  position: sticky;
  top: 88px;
}

.section-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin: 0 0 16px;
  flex-wrap: wrap;
}

.section-title-group {
  display: flex;
  align-items: baseline;
}

.section-title {
  margin: 0;
  font-size: 20px;
  font-weight: 700;
  color: var(--text-primary);
  letter-spacing: -0.01em;
}

.section-count {
  margin-left: 10px;
  font-size: 12.5px;
  color: var(--text-muted);
  font-weight: 500;
}

.filter-tabs {
  display: inline-flex;
  align-items: center;
  padding: 3px;
  border-radius: 10px;
  background: var(--bg-surface);
  border: 1px solid var(--border-color);
}

.filter-tab {
  border: none;
  background: transparent;
  color: var(--text-secondary);
  font-size: 13px;
  font-weight: 500;
  padding: 5px 12px;
  border-radius: 7px;
  cursor: pointer;
  transition: all 0.2s ease;

  &:hover {
    color: var(--accent);
  }

  &.is-active {
    background: var(--accent-soft);
    color: var(--accent-soft-text);
    font-weight: 600;
  }
}

.article-list {
  display: flex;
  flex-direction: column;
}

.empty-card {
  background: var(--bg-surface);
  border: 1px solid var(--border-color);
  border-radius: 14px;
  padding: 48px 20px;
  text-align: center;
  color: var(--text-muted);
  font-size: 14px;
}

.pagination-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 22px;
  padding-top: 16px;
  border-top: 1px solid var(--border-subtle);
  flex-wrap: wrap;
}

.page-summary {
  font-size: 12.5px;
  color: var(--text-muted);
}

.side-panel {
  background: var(--bg-surface);
  border: 1px solid var(--border-color);
  border-radius: 16px;
  padding: 18px 20px;
  box-shadow: var(--shadow-card);
  margin-bottom: 20px;
  transition: background-color 0.25s ease, border-color 0.25s ease;
}

.side-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
  padding-bottom: 10px;
  border-bottom: 1px solid var(--border-subtle);
}

.side-title {
  margin: 0;
  font-size: 15.5px;
  font-weight: 700;
  color: var(--text-primary);
}

.side-badge {
  font-size: 11px;
  font-weight: 600;
  color: var(--text-muted);
  letter-spacing: 0.05em;
}

.tag-cloud {
  display: flex;
  flex-wrap: wrap;
  margin: -4px;
}

.tag-chip {
  text-decoration: none;
  font-size: 12.5px;
  color: var(--text-secondary);
  background: var(--bg-chip);
  border: 1px solid transparent;
  padding: 5px 11px;
  border-radius: 8px;
  margin: 4px;
  transition: all 0.2s ease;

  &:hover {
    background: var(--accent-soft);
    border-color: var(--accent);
    color: var(--accent-soft-text);
  }
}

::v-deep .el-pagination.is-background .el-pager li:not(.disabled).active {
  background-color: var(--accent);
  color: #ffffff;
}

::v-deep .el-pagination.is-background .btn-prev,
::v-deep .el-pagination.is-background .btn-next,
::v-deep .el-pagination.is-background .el-pager li {
  background-color: var(--bg-surface);
  border: 1px solid var(--border-color);
  color: var(--text-secondary);
  border-radius: 8px;
}

@media (max-width: 960px) {
  .main-grid {
    flex-direction: column;
  }

  .content-left {
    width: 100%;
    margin-right: 0;
    margin-bottom: 24px;
  }

  .content-right {
    width: 100%;
    position: static;
  }

  .pagination-bar {
    justify-content: center;
  }

  .page-summary {
    width: 100%;
    text-align: center;
    margin-bottom: 10px;
  }
}
</style>
