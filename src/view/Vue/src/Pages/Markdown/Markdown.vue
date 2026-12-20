<template>
  <div class="reader-page">
    <!-- 顶部阅读进度条 -->
    <div class="read-progress">
      <div class="read-progress-bar" :style="{ width: readProgress + '%' }"></div>
    </div>

    <div class="reader-topbar">
      <button type="button" class="back-btn" @click="$router.back()">
        <span>← 返回列表</span>
      </button>
      <div class="topbar-meta" v-if="displayTag">
        <span class="tag-pill">{{ displayTag }}</span>
      </div>
    </div>

    <div class="reader-layout">
      <!-- 左侧正文卡片 -->
      <article class="reader-card">
        <!-- 文章头部信息 -->
        <header v-if="article || displayTitle" class="article-header">
          <div class="header-tags" v-if="displayTag">
            <router-link :to="{ path: '/note', query: { tag: displayTag } }" class="tag-pill tag-link">
              # {{ displayTag }}
            </router-link>
          </div>
          <h1 class="article-title">{{ displayTitle }}</h1>
          <div class="article-meta">
            <span class="meta-chip" v-if="publishDate">发布于 {{ publishDate }}</span>
            <span class="meta-dot" v-if="publishDate">·</span>
            <span class="meta-chip">阅读 {{ viewCount }}</span>
            <span class="meta-dot">·</span>
            <span class="meta-chip">点赞 {{ likeCount }}</span>
            <span class="meta-dot" v-if="readingMinutes">·</span>
            <span class="meta-chip" v-if="readingMinutes">约 {{ readingMinutes }} 分钟读完</span>
          </div>
        </header>

        <!-- Markdown 正文 -->
        <div v-if="loading" class="reader-loading">
          <div class="skeleton-line w-60"></div>
          <div class="skeleton-line w-100"></div>
          <div class="skeleton-line w-90"></div>
          <div class="skeleton-line w-75"></div>
          <div class="skeleton-line w-100"></div>
        </div>
        <div ref="viewer" class="viewer"></div>

        <!-- 文章底部互动 -->
        <footer class="article-footer" v-if="!loading">
          <button
            type="button"
            :class="['like-action', liked ? 'is-liked' : '']"
            @click="handleLike"
          >
            <span class="like-icon">{{ liked ? "❤" : "♡" }}</span>
            <span>{{ liked ? "已点赞" : "觉得不错，点个赞" }}</span>
            <span class="like-num">{{ likeCount }}</span>
          </button>
          <button type="button" class="back-foot-btn" @click="$router.push('/')">
            返回首页
          </button>
        </footer>
      </article>

      <!-- 右侧吸顶目录 -->
      <aside v-if="toc.length > 0" class="toc-aside">
        <div class="toc-card">
          <div class="toc-title">本文目录</div>
          <ul class="toc-list">
            <li
              v-for="(item, idx) in toc"
              :key="idx"
              :class="['toc-item', 'toc-level-' + item.level, activeHeading === item.id ? 'is-active' : '']"
              @click="scrollToHeading(item.id)"
            >
              {{ item.text }}
            </li>
          </ul>
        </div>
      </aside>
    </div>
  </div>
</template>

<script>
import * as api from "../../api/BlogApi";

export default {
  name: "MarkdownReader",
  data() {
    return {
      loading: true,
      article: null,
      rawText: "",
      liked: false,
      readProgress: 0,
      toc: [],
      activeHeading: ""
    };
  },
  computed: {
    displayTitle() {
      var name = (this.article && this.article.name) || "";
      if (!name) return "";
      return String(name).replace(/\.md$/i, "");
    },
    displayTag() {
      var tag = this.article && this.article.tag;
      if (tag == null) return "";
      var s = String(tag).trim();
      if (!s || s === "undefined" || s === "null") return "";
      return s;
    },
    viewCount() {
      if (!this.article) return 0;
      return this.article.watchNumber || 0;
    },
    likeCount() {
      return (this.article && this.article.likeCount) || 0;
    },
    publishDate() {
      var raw = this.article && (this.article.createdAt || this.article.CreatedAt);
      if (!raw) return "";
      var d = new Date(raw);
      if (isNaN(d.getTime())) return String(raw).slice(0, 10);
      var m = String(d.getMonth() + 1).padStart(2, "0");
      var day = String(d.getDate()).padStart(2, "0");
      return d.getFullYear() + "-" + m + "-" + day;
    },
    readingMinutes() {
      if (!this.rawText) return 0;
      var len = this.rawText.replace(/\s+/g, "").length;
      return Math.max(1, Math.ceil(len / 380));
    }
  },
  async mounted() {
    window.addEventListener("scroll", this.onScroll, { passive: true });
    await this.loadArticle();
  },
  beforeDestroy() {
    window.removeEventListener("scroll", this.onScroll);
  },
  methods: {
    async loadArticle() {
      this.loading = true;
      var articleId = (this.$route.query && (this.$route.query.id || this.$route.query.uuid)) || "";
      var rawPath = (this.$route.query && this.$route.query.articlerPath) || "";
      var markdownText = "";

      if (articleId) {
        try {
          var detailRes = await this.$api.get("v1/queryOneArticle", { params: { id: articleId } });
          var detail = detailRes && detailRes.data && detailRes.data.result;
          if (detail) {
            this.article = detail;
            if (detail.content) {
              markdownText = detail.content;
            } else if (!rawPath && detail.articlePath) {
              rawPath = detail.articlePath;
            }
          }
        } catch (e) {
          // 回退走 articlePath
        }
      }

      if (!markdownText && rawPath) {
        try {
          var articlerPath = rawPath.replace("http://localhost:3800", "");
          var res = await this.$api.get(articlerPath);
          markdownText = (res && res.data) || "";
        } catch (e) {
          markdownText = "> 文章内容加载失败，请稍后重试。";
        }
      }

      this.rawText = markdownText || "";
      this.loading = false;

      this.$nextTick(() => {
        this.renderMarkdown(this.rawText || "暂无内容");
      });
    },
    renderMarkdown(text) {
      var el = this.$refs.viewer;
      if (!el || typeof toastui === "undefined" || !toastui.Editor) {
        return;
      }
      var Editor = toastui.Editor;
      var codeSyntaxHighlight = Editor.plugin && Editor.plugin.codeSyntaxHighlight;
      var viewer = Editor.factory({
        el: el,
        viewer: true,
        height: "auto",
        plugins: codeSyntaxHighlight && typeof Prism !== "undefined"
          ? [[codeSyntaxHighlight, { highlighter: Prism }]]
          : []
      });
      viewer.setMarkdown(text);

      this.$nextTick(() => {
        this.buildToc();
        this.decorateCodeBlocks();
      });
    },
    buildToc() {
      var el = this.$refs.viewer;
      if (!el) return;
      var headings = el.querySelectorAll("h1, h2, h3");
      var list = [];
      for (var i = 0; i < headings.length; i++) {
        var h = headings[i];
        var txt = (h.textContent || "").trim();
        if (!txt) continue;
        var id = "heading-" + i;
        h.setAttribute("id", id);
        list.push({
          id: id,
          text: txt,
          level: parseInt(h.tagName.substring(1), 10)
        });
      }
      this.toc = list;
      if (list.length > 0) {
        this.activeHeading = list[0].id;
      }
    },
    decorateCodeBlocks() {
      var el = this.$refs.viewer;
      if (!el) return;
      var pres = el.querySelectorAll("pre");
      for (var i = 0; i < pres.length; i++) {
        var pre = pres[i];
        if (pre.parentNode && pre.parentNode.classList && pre.parentNode.classList.contains("code-block-wrap")) {
          continue;
        }
        var wrap = document.createElement("div");
        wrap.className = "code-block-wrap";

        var bar = document.createElement("div");
        bar.className = "code-block-bar";

        var dots = document.createElement("span");
        dots.className = "code-dots";
        dots.innerHTML = '<i></i><i></i><i></i>';

        var codeEl = pre.querySelector("code");
        var lang = "";
        if (codeEl && codeEl.getAttribute && codeEl.getAttribute("data-language")) {
          lang = codeEl.getAttribute("data-language").toUpperCase();
        } else if (pre.getAttribute && pre.getAttribute("data-language")) {
          lang = pre.getAttribute("data-language").toUpperCase();
        } else if (codeEl && codeEl.className) {
          var m = codeEl.className.match(/language-([\w-]+)/);
          if (m) lang = m[1].toUpperCase();
        }
        var langLabel = document.createElement("span");
        langLabel.className = "code-lang";
        langLabel.textContent = lang || "CODE";

        var copyBtn = document.createElement("button");
        copyBtn.type = "button";
        copyBtn.className = "code-copy-btn";
        copyBtn.textContent = "复制";
        (function (btn, targetPre) {
          btn.addEventListener("click", function () {
            var text = targetPre.innerText || targetPre.textContent || "";
            if (navigator.clipboard && navigator.clipboard.writeText) {
              navigator.clipboard.writeText(text).then(function () {
                btn.textContent = "已复制";
                setTimeout(function () { btn.textContent = "复制"; }, 1500);
              });
            }
          });
        })(copyBtn, pre);

        bar.appendChild(dots);
        bar.appendChild(langLabel);
        bar.appendChild(copyBtn);

        pre.parentNode.insertBefore(wrap, pre);
        wrap.appendChild(bar);
        wrap.appendChild(pre);
      }
    },
    scrollToHeading(id) {
      var target = document.getElementById(id);
      if (target) {
        this.activeHeading = id;
        var top = target.getBoundingClientRect().top + window.pageYOffset - 88;
        window.scrollTo({ top: top, behavior: "smooth" });
      }
    },
    onScroll() {
      var doc = document.documentElement;
      var scrollTop = window.pageYOffset || doc.scrollTop || 0;
      var maxScroll = doc.scrollHeight - doc.clientHeight;
      this.readProgress = maxScroll > 0 ? Math.min(100, Math.round((scrollTop / maxScroll) * 100)) : 0;

      if (this.toc.length > 0) {
        var current = this.toc[0].id;
        for (var i = 0; i < this.toc.length; i++) {
          var node = document.getElementById(this.toc[i].id);
          if (node && node.getBoundingClientRect().top <= 130) {
            current = this.toc[i].id;
          }
        }
        this.activeHeading = current;
      }
    },
    async handleLike() {
      if (this.liked || !this.article || !this.article.id) return;
      try {
        await api.like(this.article.id);
        this.liked = true;
        this.article.likeCount = (this.article.likeCount || 0) + 1;
      } catch (e) {
        // 忽略网络错误
      }
    }
  }
};
</script>

<style lang="scss" scoped>
.reader-page {
  max-width: 1120px;
  margin: 0 auto;
}

/* 阅读进度条 */
.read-progress {
  position: fixed;
  top: 64px;
  left: 0;
  right: 0;
  height: 3px;
  z-index: 999;
  background: transparent;
  pointer-events: none;
}

.read-progress-bar {
  height: 100%;
  background: linear-gradient(90deg, #4f46e5 0%, #8b5cf6 55%, #ec4899 100%);
  transition: width 0.12s linear;
}

.reader-topbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

.back-btn {
  border: 1px solid #e2e8f0;
  background: #ffffff;
  color: #334155;
  font-size: 13.5px;
  font-weight: 500;
  padding: 7px 14px;
  border-radius: 10px;
  cursor: pointer;
  box-shadow: 0 1px 2px rgba(15, 23, 42, 0.04);
  transition: all 0.2s ease;

  &:hover {
    border-color: #c7d2fe;
    color: #4f46e5;
    background: #eef2ff;
  }
}

.tag-pill {
  display: inline-block;
  font-size: 12px;
  font-weight: 600;
  color: #4f46e5;
  background: #eef2ff;
  padding: 4px 12px;
  border-radius: 999px;
  text-decoration: none;
}

.tag-link:hover {
  background: #e0e7ff;
}

/* 双栏布局 */
.reader-layout {
  display: flex;
  align-items: flex-start;
}

.reader-card {
  flex: 1;
  min-width: 0;
  background: #ffffff;
  border: 1px solid #e5e7eb;
  border-radius: 18px;
  padding: 40px 44px;
  box-shadow: 0 4px 20px rgba(15, 23, 42, 0.04);
}

/* 文章头部 */
.article-header {
  margin-bottom: 28px;
  padding-bottom: 22px;
  border-bottom: 1px solid #f1f5f9;
}

.header-tags {
  margin-bottom: 12px;
}

.article-title {
  margin: 0 0 14px;
  font-size: 30px;
  font-weight: 800;
  color: #0f172a;
  line-height: 1.35;
  letter-spacing: -0.3px;
}

.article-meta {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  font-size: 13px;
  color: #64748b;
}

.meta-dot {
  margin: 0 8px;
  color: #cbd5e1;
}

/* 骨架屏 */
.reader-loading {
  padding: 12px 0;
}

.skeleton-line {
  height: 16px;
  border-radius: 6px;
  background: linear-gradient(90deg, #f1f5f9 25%, #e2e8f0 50%, #f1f5f9 75%);
  background-size: 200% 100%;
  animation: shimmer 1.4s infinite;
  margin-bottom: 14px;

  &.w-60 { width: 60%; height: 22px; }
  &.w-75 { width: 75%; }
  &.w-90 { width: 90%; }
  &.w-100 { width: 100%; }
}

@keyframes shimmer {
  0% { background-position: 200% 0; }
  100% { background-position: -200% 0; }
}

/* 文章底部互动 */
.article-footer {
  margin-top: 36px;
  padding-top: 24px;
  border-top: 1px solid #f1f5f9;
  display: flex;
  align-items: center;
  justify-content: center;
}

.like-action {
  display: inline-flex;
  align-items: center;
  height: 42px;
  padding: 0 22px;
  border: 1px solid #e2e8f0;
  border-radius: 999px;
  background: #f8fafc;
  color: #334155;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  margin-right: 12px;
  transition: all 0.2s ease;

  &:hover {
    border-color: #fda4af;
    background: #fff1f2;
    color: #e11d48;
  }

  &.is-liked {
    border-color: #fb7185;
    background: linear-gradient(135deg, #f43f5e 0%, #ec4899 100%);
    color: #ffffff;
    box-shadow: 0 6px 16px rgba(244, 63, 94, 0.25);
  }
}

.like-icon {
  margin-right: 7px;
  font-size: 16px;
}

.like-num {
  margin-left: 8px;
  padding-left: 8px;
  border-left: 1px solid rgba(148, 163, 184, 0.35);
}

.back-foot-btn {
  height: 42px;
  padding: 0 20px;
  border: 1px solid #e2e8f0;
  border-radius: 999px;
  background: #ffffff;
  color: #475569;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;

  &:hover {
    border-color: #c7d2fe;
    color: #4f46e5;
    background: #eef2ff;
  }
}

/* 右侧目录 TOC */
.toc-aside {
  width: 240px;
  flex-shrink: 0;
  margin-left: 22px;
  position: sticky;
  top: 88px;
}

.toc-card {
  background: #ffffff;
  border: 1px solid #e5e7eb;
  border-radius: 16px;
  padding: 18px 16px;
  box-shadow: 0 2px 10px rgba(15, 23, 42, 0.04);
  max-height: calc(100vh - 120px);
  overflow-y: auto;
}

.toc-title {
  font-size: 13px;
  font-weight: 700;
  color: #0f172a;
  letter-spacing: 0.4px;
  padding-bottom: 10px;
  margin-bottom: 8px;
  border-bottom: 1px solid #f1f5f9;
}

.toc-list {
  list-style: none;
  margin: 0;
  padding: 0;
}

.toc-item {
  font-size: 13px;
  line-height: 1.5;
  color: #64748b;
  padding: 5px 10px;
  border-left: 2px solid transparent;
  border-radius: 0 6px 6px 0;
  cursor: pointer;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  transition: all 0.18s ease;

  &:hover {
    color: #4f46e5;
    background: #f8fafc;
  }

  &.is-active {
    color: #4f46e5;
    font-weight: 600;
    border-left-color: #6366f1;
    background: #eef2ff;
  }

  &.toc-level-2 {
    padding-left: 18px;
  }

  &.toc-level-3 {
    padding-left: 30px;
    font-size: 12.5px;
  }
}

/* 深度定制 Markdown 正文排版 */
/deep/ .toastui-editor-contents {
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", "PingFang SC", "Hiragino Sans GB", "Microsoft YaHei", sans-serif;
  font-size: 16px;
  line-height: 1.85;
  color: #334155;
  word-break: break-word;

  > *:first-child {
    margin-top: 0;
  }

  p {
    margin: 0 0 1.15em;
  }

  h1,
  h2,
  h3,
  h4,
  h5,
  h6 {
    color: #0f172a;
    font-weight: 700;
    line-height: 1.4;
    margin: 1.65em 0 0.7em;
    padding: 0;
    border-bottom: none;
  }

  h1 {
    font-size: 24px;
    padding-bottom: 8px;
    border-bottom: 1px solid #e2e8f0;
  }

  h2 {
    font-size: 20px;
    padding-left: 12px;
    border-left: 4px solid #6366f1;
  }

  h3 {
    font-size: 17px;
    color: #1e293b;
  }

  a {
    color: #4f46e5;
    text-decoration: none;
    border-bottom: 1px dashed #a5b4fc;
    transition: all 0.2s ease;

    &:hover {
      color: #4338ca;
      border-bottom-style: solid;
    }
  }

  strong {
    color: #0f172a;
    font-weight: 700;
  }

  /* 行内代码 */
  code {
    font-family: "JetBrains Mono", "Fira Code", Consolas, Monaco, Menlo, monospace;
    font-size: 0.88em;
    color: #4f46e5;
    background-color: #eef2ff;
    padding: 2px 6px;
    border-radius: 5px;
  }

  /* macOS 风格深色代码块外壳 */
  .code-block-wrap {
    margin: 1.25em 0;
    border-radius: 12px;
    overflow: hidden;
    background: #0f172a;
    box-shadow: 0 8px 24px rgba(15, 23, 42, 0.14);
  }

  .code-block-bar {
    height: 36px;
    padding: 0 14px;
    display: flex;
    align-items: center;
    justify-content: space-between;
    background: #1e293b;
    border-bottom: 1px solid rgba(255, 255, 255, 0.06);
  }

  .code-dots {
    display: inline-flex;
    align-items: center;

    i {
      width: 10px;
      height: 10px;
      border-radius: 50%;
      margin-right: 6px;
      display: inline-block;

      &:nth-child(1) { background: #ef4444; }
      &:nth-child(2) { background: #f59e0b; }
      &:nth-child(3) { background: #22c55e; }
    }
  }

  .code-lang {
    font-size: 11px;
    font-weight: 600;
    color: #94a3b8;
    letter-spacing: 0.8px;
  }

  .code-copy-btn {
    border: 1px solid rgba(255, 255, 255, 0.14);
    background: rgba(255, 255, 255, 0.06);
    color: #cbd5e1;
    font-size: 11.5px;
    padding: 2px 10px;
    border-radius: 6px;
    cursor: pointer;
    transition: all 0.2s ease;

    &:hover {
      background: rgba(99, 102, 241, 0.35);
      border-color: #818cf8;
      color: #ffffff;
    }
  }

  pre {
    margin: 0 !important;
    padding: 16px 18px !important;
    background: #0f172a !important;
    color: #e2e8f0 !important;
    border-radius: 0;
    overflow-x: auto;
    line-height: 1.65;

    code {
      color: #e2e8f0 !important;
      background: transparent !important;
      padding: 0 !important;
      font-size: 14px;
    }
  }

  /* 覆盖 Prism 浅色主题在深色背景上的低对比度 Token */
  .token.comment,
  .token.prolog,
  .token.doctype,
  .token.cdata {
    color: #64748b !important;
    font-style: italic;
  }

  .token.punctuation {
    color: #94a3b8 !important;
  }

  .token.property,
  .token.tag,
  .token.boolean,
  .token.number,
  .token.constant,
  .token.symbol,
  .token.deleted {
    color: #f472b6 !important;
  }

  .token.selector,
  .token.attr-name,
  .token.string,
  .token.char,
  .token.builtin,
  .token.inserted {
    color: #86efac !important;
  }

  .token.operator,
  .token.entity,
  .token.url {
    color: #7dd3fc !important;
    background: transparent !important;
  }

  .token.atrule,
  .token.attr-value,
  .token.keyword {
    color: #c4b5fd !important;
  }

  .token.function,
  .token.class-name {
    color: #fde047 !important;
  }

  .token.regex,
  .token.important,
  .token.variable {
    color: #fdba74 !important;
  }

  /* 引用块 */
  blockquote {
    margin: 1.2em 0;
    padding: 14px 18px;
    border-left: 4px solid #6366f1;
    background: #f5f7ff;
    color: #475569;
    border-radius: 0 10px 10px 0;

    p:last-child {
      margin-bottom: 0;
    }
  }

  /* 列表 */
  ul,
  ol {
    padding-left: 1.6em;
    margin: 0 0 1.15em;
  }

  li {
    margin: 0.35em 0;
  }

  /* 表格 */
  table {
    width: 100%;
    border-collapse: collapse;
    margin: 1.25em 0;
    font-size: 14.5px;
    border: 1px solid #e2e8f0;
    border-radius: 10px;
    overflow: hidden;
  }

  th {
    background: #f8fafc;
    color: #0f172a;
    font-weight: 600;
    text-align: left;
    padding: 10px 14px;
    border: 1px solid #e2e8f0;
  }

  td {
    padding: 10px 14px;
    border: 1px solid #e2e8f0;
    color: #334155;
  }

  tr:nth-child(even) td {
    background: #fcfdff;
  }

  /* 图片 */
  img {
    max-width: 100%;
    border-radius: 10px;
    box-shadow: 0 4px 16px rgba(15, 23, 42, 0.08);
    margin: 1em auto;
    display: block;
  }

  hr {
    border: 0;
    height: 1px;
    background: linear-gradient(90deg, transparent, #e2e8f0, transparent);
    margin: 2em 0;
  }
}

@media (max-width: 1024px) {
  .toc-aside {
    display: none;
  }
}

@media (max-width: 640px) {
  .reader-card {
    padding: 24px 18px;
    border-radius: 14px;
  }

  .article-title {
    font-size: 22px;
  }
}
</style>
