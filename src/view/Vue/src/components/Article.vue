<template>
  <div class="article-col">
    <article
      class="article-card"
      @click="readArticler(article.articlePath, article.id)"
    >
      <div class="card-body">
        <div class="card-main">
          <div class="card-meta-top">
            <span v-if="displayTag" class="tag-pill">{{ displayTag }}</span>
            <span class="meta-date">{{ formatTime }}</span>
          </div>
          <h3 class="card-title" :title="displayTitle">{{ displayTitle }}</h3>
          <p v-if="excerpt" class="card-excerpt">{{ excerpt }}</p>
        </div>

        <div class="card-footer">
          <div class="meta-right">
            <span class="meta-item iconfont icon-yuedu">{{ viewCount }}</span>
            <span
              class="meta-item like-btn iconfont icon-zan"
              @click.stop="like(article.id, article)"
            >{{ likeCount }}</span>
          </div>
        </div>
      </div>

      <div v-if="coverUrl && !imgFailed" class="cover-box">
        <el-image
          :src="coverUrl"
          fit="cover"
          lazy
          class="cover-img"
          @error="imgFailed = true"
        ></el-image>
      </div>
    </article>
  </div>
</template>

<script>
import { mapState } from "vuex";
import * as api from "../api/BlogApi";

export default {
  name: "Articler",
  props: ["article"],
  data() {
    return {
      url: "",
      imgFailed: false
    };
  },
  mounted() {
    if (this.pictures.length > 0) {
      var idx = Math.floor(Math.random() * this.pictures.length);
      if (this.pictures[idx]) {
        this.url = this.pictures[idx].small || this.pictures[idx].large || "";
      }
    }
  },
  computed: {
    ...mapState({
      pictures: state => (state.pictures && state.pictures.length ? state.pictures : [])
    }),
    coverUrl() {
      var own = this.article && (this.article.cover || this.article.picture);
      if (own && String(own).trim() && String(own) !== "undefined" && String(own) !== "null") {
        return String(own).trim();
      }
      return this.url || "";
    },
    displayTitle() {
      var name = (this.article && this.article.name) || "未命名文章";
      return String(name).replace(/\.md$/i, "");
    },
    displayTag() {
      var tag = this.article && this.article.tag;
      if (tag == null) return "";
      var s = String(tag).trim();
      if (!s || s === "undefined" || s === "null") return "";
      return s;
    },
    excerpt() {
      var raw = this.article && (this.article.paragraph || this.article.content);
      if (!raw) return "点击阅读全文";
      var plain = String(raw)
        .replace(/```[\s\S]*?```/g, " ")
        .replace(/!\[[^\]]*\]\([^)]*\)/g, " ")
        .replace(/\[([^\]]*)\]\([^)]*\)/g, "$1")
        .replace(/<[^>]+>/g, " ")
        .replace(/https?:\/\/\S+/g, " ")
        .replace(/images\/[\w\-./%?=&%]+/gi, " ")
        .replace(/[#>*_`~]/g, " ")
        .replace(/\s+/g, " ")
        .trim();
      var title = this.displayTitle.trim();
      if (title && plain.indexOf(title) === 0) {
        plain = plain.slice(title.length).trim();
      }
      if (!plain) return "点击阅读全文";
      if (plain.length > 96) {
        return plain.slice(0, 96) + "...";
      }
      return plain;
    },
    viewCount() {
      if (!this.article) return 0;
      return this.article.watchNumber || 0;
    },
    likeCount() {
      return (this.article && this.article.likeCount) || 0;
    },
    formatTime() {
      var raw = this.article && (this.article.createdAt || this.article.CreatedAt);
      if (!raw) return "-";
      var d = new Date(raw);
      if (isNaN(d.getTime())) return String(raw).slice(0, 10);
      var m = String(d.getMonth() + 1).padStart(2, "0");
      var day = String(d.getDate()).padStart(2, "0");
      return d.getFullYear() + "-" + m + "-" + day;
    }
  },
  methods: {
    async readArticler(articlerPath, id) {
      try {
        await api.readArticler(id);
      } catch (e) {
        // 不阻断阅读跳转
      }
      this.$router.push({ path: "markdown", query: { articlerPath, id } });
    },
    async like(id, article) {
      try {
        await api.like(id);
        article.likeCount = (article.likeCount || 0) + 1;
      } catch (e) {
        // 忽略点赞请求异常
      }
    }
  }
};
</script>

<style lang="scss" scoped>
@import "../assets/icon/iconfont.css";

.article-col {
  width: 100%;
  padding: 0 0 14px;
  box-sizing: border-box;
}

.article-card {
  width: 100%;
  background: var(--bg-surface);
  border: 1px solid var(--border-color);
  border-radius: 14px;
  padding: 20px 22px;
  cursor: pointer;
  display: flex;
  flex-direction: row;
  align-items: center;
  justify-content: space-between;
  box-shadow: var(--shadow-card);
  transition: transform 0.2s ease, box-shadow 0.2s ease, border-color 0.2s ease, background-color 0.25s ease;

  &:hover {
    transform: translateY(-2px);
    box-shadow: var(--shadow-hover);
    border-color: var(--accent);

    .cover-img {
      transform: scale(1.05);
    }

    .card-title {
      color: var(--accent);
    }
  }
}

.card-body {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.card-meta-top {
  display: flex;
  align-items: center;
  margin-bottom: 8px;
}

.tag-pill {
  flex-shrink: 0;
  margin-right: 10px;
  font-size: 11.5px;
  font-weight: 600;
  color: var(--accent-soft-text);
  background: var(--accent-soft);
  padding: 2px 9px;
  border-radius: 6px;
}

.meta-date {
  font-size: 12px;
  color: var(--text-muted);
  font-family: ui-monospace, SFMono-Regular, Menlo, monospace;
}

.card-title {
  margin: 0 0 8px;
  font-size: 17.5px;
  font-weight: 700;
  color: var(--text-primary);
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  transition: color 0.2s ease;
}

.card-excerpt {
  margin: 0 0 12px;
  font-size: 13.5px;
  color: var(--text-secondary);
  line-height: 1.65;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-footer {
  display: flex;
  align-items: center;
  font-size: 12.5px;
  color: var(--text-muted);
}

.meta-right {
  display: flex;
  align-items: center;
}

.meta-item {
  display: inline-flex;
  align-items: center;
  font-size: 12.5px;

  &:before {
    margin-right: 5px;
    font-size: 13px;
  }
}

.like-btn {
  margin-left: 16px;
  transition: color 0.2s ease;

  &:hover {
    color: #e11d48;
  }
}

.cover-box {
  width: 172px;
  height: 112px;
  margin-left: 20px;
  border-radius: 10px;
  flex-shrink: 0;
  overflow: hidden;
  background: var(--bg-muted);
  border: 1px solid var(--border-subtle);
}

.cover-img {
  width: 100%;
  height: 100%;
  display: block;
  transition: transform 0.35s ease;
}

@media (max-width: 640px) {
  .article-card {
    flex-direction: column;
    align-items: stretch;
    padding: 16px;
  }

  .cover-box {
    width: 100%;
    height: 150px;
    margin-left: 0;
    margin-top: 12px;
  }
}
</style>
