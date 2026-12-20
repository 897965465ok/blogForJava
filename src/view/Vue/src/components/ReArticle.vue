<template>
  <div
    class="re-item"
    @click="readArticler(article.articlePath, article.id || article.uuid)"
  >
    <span :class="['re-rank', rank && rank <= 3 ? 're-rank-top' : '']">
      {{ rank || "·" }}
    </span>
    <div class="re-content">
      <span class="re-title" :title="displayTitle">{{ displayTitle }}</span>
      <span class="re-views">{{ viewCount }} 次阅读</span>
    </div>
  </div>
</template>

<script>
export default {
  name: "ReArticle",
  props: ["article", "rank"],
  computed: {
    displayTitle() {
      var name = (this.article && this.article.name) || "未命名文章";
      return String(name).replace(/\.md$/i, "");
    },
    viewCount() {
      return (this.article && this.article.watchNumber) || 0;
    }
  },
  methods: {
    readArticler(articlerPath, id) {
      this.$router.push({ path: "markdown", query: { articlerPath, id } });
    }
  }
};
</script>

<style lang="scss" scoped>
.re-item {
  display: flex;
  align-items: flex-start;
  padding: 10px 6px;
  border-radius: 10px;
  cursor: pointer;
  transition: background-color 0.18s ease;

  &:hover {
    background: var(--bg-muted);

    .re-title {
      color: var(--accent);
    }
  }

  &:not(:last-child) {
    border-bottom: 1px dashed var(--border-subtle);
  }
}

.re-rank {
  width: 22px;
  height: 22px;
  border-radius: 6px;
  background: var(--bg-muted);
  color: var(--text-muted);
  font-size: 11.5px;
  font-weight: 700;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  margin-right: 10px;
  margin-top: 2px;
  flex-shrink: 0;
}

.re-rank-top {
  background: var(--accent);
  color: #ffffff;
}

.re-content {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
}

.re-title {
  font-size: 13.5px;
  font-weight: 500;
  color: var(--text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  transition: color 0.18s ease;
}

.re-views {
  font-size: 11.5px;
  color: var(--text-muted);
  margin-top: 2px;
}
</style>
