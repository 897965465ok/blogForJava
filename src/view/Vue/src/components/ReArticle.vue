<template>
  <div
    class="re-item"
    @click="readArticler(article.articlePath, article.id || article.uuid)"
  >
    <span :class="['re-rank', rank && rank <= 3 ? 're-rank-top' : '']">
      {{ rank || "·" }}
    </span>
    <span class="re-title" :title="displayTitle">{{ displayTitle }}</span>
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
  align-items: center;
  padding: 10px 8px;
  border-radius: 10px;
  cursor: pointer;
  transition: background-color 0.18s ease, color 0.18s ease;

  &:hover {
    background: #f8fafc;

    .re-title {
      color: #4f46e5;
    }
  }

  &:not(:last-child) {
    border-bottom: 1px dashed #f1f5f9;
  }
}

.re-rank {
  width: 22px;
  height: 22px;
  border-radius: 6px;
  background: #f1f5f9;
  color: #64748b;
  font-size: 12px;
  font-weight: 700;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  margin-right: 10px;
  flex-shrink: 0;
}

.re-rank-top {
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  color: #ffffff;
}

.re-title {
  flex: 1;
  min-width: 0;
  font-size: 13.5px;
  color: #334155;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  transition: color 0.18s ease;
}
</style>
