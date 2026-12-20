<template>
  <div class="note-grid">
    <div class="content-left">
      <div class="filter-card">
        <div class="filter-head">
          <h2 class="filter-title">分类笔记</h2>
          <span class="filter-count">{{ currentTags || "全部" }}</span>
        </div>
        <div v-if="tagList.length" class="tag-pills">
          <button
            v-for="item in tagList"
            :key="item.id"
            type="button"
            :class="['tag-pill', currentTags === item.articleTag ? 'is-active' : '']"
            @click="check(item.articleTag)"
          >
            {{ item.articleTag }}
          </button>
        </div>
      </div>

      <div v-if="temporary && temporary.length" class="article-grid">
        <Articler
          v-for="item in temporary"
          :key="item.id"
          :article="item"
        ></Articler>
      </div>
      <div v-else class="empty-card">
        <p>该分类下暂无文章</p>
      </div>

      <div v-if="pageInfo && pageInfo.pages > 1" class="pagination-bar">
        <el-pagination
          background
          :current-page="pageInfo.pageNum"
          :page-count="pageInfo.pages"
          layout="prev, pager, next"
          @current-change="change"
        ></el-pagination>
      </div>
    </div>

    <aside class="content-right">
      <div v-if="recommended.length" class="side-panel">
        <div class="side-head">
          <h3 class="side-title">推荐阅读</h3>
        </div>
        <ReArticle
          v-for="(item, idx) in recommended"
          :key="item.id || idx"
          :article="item"
          :rank="idx + 1"
        ></ReArticle>
      </div>
    </aside>
  </div>
</template>

<script>
import { mapState } from "vuex";
import { queryByTags } from "../../api/BlogApi";

export default {
  name: "note",
  data() {
    return {
      temporary: [],
      pageInfo: {},
      currentTags: ""
    };
  },
  async created() {
    var queryTag = this.$route.query && this.$route.query.tag;
    var firstTag = this.tagList.length ? this.tagList[0].articleTag : "ES6笔记";
    await this.check(queryTag || firstTag);
  },
  computed: {
    ...mapState({
      recommen: state => state.recommen,
      articles: state => (state.articlers && state.articlers.length ? state.articlers : [])
    }),
    tagList() {
      return (this.recommen && this.recommen.tags) || [];
    },
    recommended() {
      return this.articles.slice(0, 6);
    }
  },
  methods: {
    async change(index) {
      this.pageInfo = (await queryByTags(this.currentTags, index, 9)) || {};
      this.temporary = this.pageInfo.list || [];
    },
    async check(articleTag) {
      this.currentTags = articleTag;
      this.pageInfo = (await queryByTags(articleTag, 1, 9)) || {};
      this.temporary = this.pageInfo.list || [];
    }
  }
};
</script>

<style lang="scss" scoped>
.note-grid {
  display: flex;
  align-items: flex-start;
}

.content-left {
  flex: 1;
  min-width: 0;
  margin-right: 24px;
}

.content-right {
  width: 300px;
  flex-shrink: 0;
}

.filter-card {
  background: #ffffff;
  border: 1px solid #e5e7eb;
  border-radius: 16px;
  padding: 18px 20px;
  margin-bottom: 20px;
  box-shadow: 0 2px 10px rgba(15, 23, 42, 0.04);
}

.filter-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.filter-title {
  margin: 0;
  font-size: 18px;
  font-weight: 700;
  color: #0f172a;
}

.filter-count {
  font-size: 12.5px;
  color: #4f46e5;
  background: #eef2ff;
  padding: 2px 10px;
  border-radius: 999px;
  font-weight: 600;
}

.tag-pills {
  display: flex;
  flex-wrap: wrap;
  margin: -4px;
}

.tag-pill {
  border: 1px solid #e2e8f0;
  background: #f8fafc;
  color: #475569;
  font-size: 13px;
  padding: 6px 14px;
  border-radius: 999px;
  margin: 4px;
  cursor: pointer;
  transition: all 0.2s ease;

  &:hover {
    border-color: #c7d2fe;
    color: #4f46e5;
    background: #eef2ff;
  }

  &.is-active {
    border-color: #4f46e5;
    background: linear-gradient(135deg, #4f46e5 0%, #7c3aed 100%);
    color: #ffffff;
    box-shadow: 0 4px 12px rgba(79, 70, 229, 0.25);
  }
}

.article-grid {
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
  margin-top: 24px;
}

.side-panel {
  background: #ffffff;
  border: 1px solid #e5e7eb;
  border-radius: 16px;
  padding: 18px 20px;
  box-shadow: 0 2px 10px rgba(15, 23, 42, 0.04);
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

@media (max-width: 960px) {
  .note-grid {
    flex-direction: column;
  }

  .content-left {
    width: 100%;
    margin-right: 0;
    margin-bottom: 20px;
  }

  .content-right {
    width: 100%;
  }
}
</style>
