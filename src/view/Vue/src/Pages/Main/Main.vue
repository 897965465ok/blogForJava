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
        <router-link to="/note" class="section-more">按分类浏览 →</router-link>
      </div>

      <div v-if="articles.length" class="article-list">
        <Articler
          v-for="item in articles"
          :key="item.id || item.uuid"
          :article="item"
        ></Articler>
      </div>
      <div v-else class="empty-card">
        <p>正在加载文章列表，或暂时还没有发布的文章。</p>
      </div>

      <div v-if="totalCount > pageSize" class="pagination-bar">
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
          <h3 class="side-title">热门标签</h3>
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
      pageSize: 10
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
      // 忽略图片壁纸接口异常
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
    recommended() {
      return this.articles.slice(0, 6);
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
  width: 310px;
  flex-shrink: 0;
  position: sticky;
  top: 88px;
}

.section-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin: 0 0 16px;
}

.section-title-group {
  display: flex;
  align-items: baseline;
}

.section-title {
  margin: 0;
  font-size: 20px;
  font-weight: 700;
  color: #0f172a;
}

.section-count {
  margin-left: 10px;
  font-size: 12.5px;
  color: #94a3b8;
  font-weight: 500;
}

.section-more {
  text-decoration: none;
  font-size: 13.5px;
  font-weight: 500;
  color: #4f46e5;
  transition: opacity 0.2s ease;

  &:hover {
    opacity: 0.78;
  }
}

.article-list {
  display: flex;
  flex-direction: column;
}

.empty-card {
  background: #ffffff;
  border: 1px solid #e5e7eb;
  border-radius: 14px;
  padding: 48px 20px;
  text-align: center;
  color: #64748b;
  font-size: 14px;
}

.pagination-bar {
  display: flex;
  justify-content: center;
  margin-top: 22px;
}

.side-panel {
  background: #ffffff;
  border: 1px solid #e5e7eb;
  border-radius: 16px;
  padding: 18px 20px;
  box-shadow: 0 2px 10px rgba(15, 23, 42, 0.04);
  margin-bottom: 20px;
}

.side-head {
  margin-bottom: 12px;
  padding-bottom: 10px;
  border-bottom: 1px solid #f1f5f9;
}

.side-title {
  margin: 0;
  font-size: 16px;
  font-weight: 700;
  color: #0f172a;
}

.tag-cloud {
  display: flex;
  flex-wrap: wrap;
  margin: -4px;
}

.tag-chip {
  text-decoration: none;
  font-size: 12.5px;
  color: #475569;
  background: #f1f5f9;
  padding: 5px 11px;
  border-radius: 999px;
  margin: 4px;
  transition: all 0.2s ease;

  &:hover {
    background: #eef2ff;
    color: #4f46e5;
  }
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
}
</style>
