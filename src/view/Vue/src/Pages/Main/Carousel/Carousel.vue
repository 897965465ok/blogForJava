<template>
  <section class="hero-card">
    <div class="hero-left">
      <div class="hero-badge">
        <span class="hero-badge__dot"></span>
        <span>个人技术博客 · 持续更新</span>
      </div>
      <h1 class="hero-title">探索代码、思考与技术笔记</h1>
      <p class="hero-desc">记录全栈开发实践、前端架构思考与系统化技术学习笔记</p>
      <div class="hero-actions">
        <router-link to="/note" class="hero-btn hero-btn-primary">
          <span>浏览分类笔记</span>
          <span class="hero-arrow">→</span>
        </router-link>
        <router-link to="/about" class="hero-btn hero-btn-ghost">关于我</router-link>
      </div>
    </div>

    <div class="hero-visual" aria-hidden="true">
      <svg viewBox="0 0 360 210" fill="none" xmlns="http://www.w3.org/2000/svg" class="hero-svg">
        <defs>
          <linearGradient id="heroAccent" x1="0" y1="0" x2="1" y2="1">
            <stop offset="0%" stop-color="#4f46e5" />
            <stop offset="100%" stop-color="#6366f1" />
          </linearGradient>
          <filter id="heroShadow" x="-15%" y="-15%" width="130%" height="140%">
            <feDropShadow dx="0" dy="10" stdDeviation="12" flood-color="#3525cd" flood-opacity="0.12" />
          </filter>
        </defs>
        <!-- 点阵背景 -->
        <g fill="currentColor" opacity="0.12">
          <circle cx="24" cy="24" r="2" /><circle cx="56" cy="24" r="2" /><circle cx="88" cy="24" r="2" /><circle cx="120" cy="24" r="2" />
          <circle cx="240" cy="176" r="2" /><circle cx="272" cy="176" r="2" /><circle cx="304" cy="176" r="2" /><circle cx="336" cy="176" r="2" />
        </g>
        <!-- 光晕 -->
        <circle cx="188" cy="105" r="82" fill="#4f46e5" opacity="0.08" />
        <!-- 底层浏览器卡片 -->
        <g filter="url(#heroShadow)" transform="translate(36, 28)">
          <rect width="268" height="156" rx="14" class="svg-surface" stroke-width="1.2" />
          <rect x="0" y="0" width="268" height="28" rx="14" class="svg-muted" />
          <circle cx="18" cy="14" r="3.5" fill="#fb7185" opacity="0.8" />
          <circle cx="30" cy="14" r="3.5" fill="#fbbf24" opacity="0.8" />
          <circle cx="42" cy="14" r="3.5" fill="#34d399" opacity="0.8" />
          <rect x="64" y="10" width="110" height="8" rx="4" class="svg-line" />
          <!-- 左侧文章骨架 -->
          <rect x="18" y="44" width="136" height="44" rx="8" class="svg-muted" />
          <rect x="28" y="54" width="44" height="6" rx="3" fill="url(#heroAccent)" opacity="0.7" />
          <rect x="28" y="66" width="108" height="5" rx="2.5" class="svg-line" />
          <rect x="28" y="75" width="76" height="4" rx="2" class="svg-line-soft" />
          <rect x="18" y="98" width="136" height="44" rx="8" class="svg-muted" />
          <rect x="28" y="108" width="52" height="6" rx="3" fill="#6366f1" opacity="0.5" />
          <rect x="28" y="120" width="100" height="5" rx="2.5" class="svg-line" />
          <rect x="28" y="129" width="64" height="4" rx="2" class="svg-line-soft" />
          <!-- 右侧几何图表卡片 -->
          <rect x="168" y="44" width="82" height="98" rx="8" class="svg-accent-box" />
          <path d="M180 120 L198 96 L216 106 L236 74" stroke="url(#heroAccent)" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round" fill="none" />
          <circle cx="236" cy="74" r="4" fill="#4f46e5" />
          <rect x="180" y="56" width="40" height="5" rx="2.5" fill="#4f46e5" opacity="0.55" />
        </g>
        <!-- 右上悬浮代码徽章 -->
        <g filter="url(#heroShadow)" transform="translate(260, 12) rotate(5)">
          <rect width="74" height="42" rx="10" fill="url(#heroAccent)" />
          <text x="37" y="26" text-anchor="middle" fill="#ffffff" font-size="14" font-weight="700" font-family="ui-monospace, SFMono-Regular, monospace">&lt;/&gt;</text>
        </g>
      </svg>
    </div>
  </section>
</template>

<script>
export default {
  name: "Carousel"
};
</script>

<style lang="scss" scoped>
.hero-card {
  position: relative;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: var(--bg-surface);
  border: 1px solid var(--border-color);
  border-radius: 16px;
  padding: 36px 40px;
  margin-bottom: 28px;
  box-shadow: var(--shadow-card);
  transition: background-color 0.25s ease, border-color 0.25s ease;
}

.hero-left {
  flex: 1;
  min-width: 0;
  padding-right: 24px;
}

.hero-badge {
  display: inline-flex;
  align-items: center;
  padding: 4px 12px;
  border-radius: 999px;
  background: var(--accent-soft);
  color: var(--accent-soft-text);
  font-size: 12px;
  font-weight: 600;
  margin-bottom: 18px;
}

.hero-badge__dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: var(--accent);
  margin-right: 8px;
}

.hero-title {
  margin: 0 0 12px;
  font-size: 32px;
  line-height: 1.25;
  font-weight: 800;
  letter-spacing: -0.025em;
  color: var(--text-primary);
}

.hero-desc {
  margin: 0;
  font-size: 15px;
  line-height: 1.65;
  color: var(--text-secondary);
}

.hero-actions {
  display: flex;
  align-items: center;
  margin-top: 24px;
  flex-wrap: wrap;
}

.hero-btn {
  display: inline-flex;
  align-items: center;
  height: 40px;
  padding: 0 20px;
  border-radius: 10px;
  text-decoration: none;
  font-size: 14px;
  font-weight: 600;
  margin-right: 12px;
  margin-bottom: 6px;
  transition: all 0.2s ease;
}

.hero-arrow {
  margin-left: 8px;
  transition: transform 0.2s ease;
}

.hero-btn-primary {
  background: var(--accent);
  color: #ffffff;
  box-shadow: 0 4px 14px rgba(79, 70, 229, 0.25);

  &:hover {
    background: var(--accent-hover);
    transform: translateY(-1px);

    .hero-arrow {
      transform: translateX(3px);
    }
  }
}

.hero-btn-ghost {
  background: var(--bg-surface);
  border: 1px solid var(--border-color);
  color: var(--text-primary);

  &:hover {
    border-color: var(--accent);
    color: var(--accent);
    background: var(--accent-soft);
  }
}

.hero-visual {
  width: 340px;
  flex-shrink: 0;
  color: var(--text-muted);
}

.hero-svg {
  width: 100%;
  height: auto;
  display: block;
}

.svg-surface {
  fill: var(--bg-surface);
  stroke: var(--border-color);
}

.svg-muted {
  fill: var(--bg-muted);
}

.svg-line {
  fill: var(--border-color);
}

.svg-line-soft {
  fill: var(--border-subtle);
}

.svg-accent-box {
  fill: var(--accent-soft);
}

@media (max-width: 900px) {
  .hero-card {
    flex-direction: column;
    align-items: flex-start;
    padding: 28px 24px;
  }

  .hero-left {
    padding-right: 0;
  }

  .hero-visual {
    width: 100%;
    max-width: 340px;
    margin-top: 20px;
  }

  .hero-title {
    font-size: 25px;
  }
}
</style>
