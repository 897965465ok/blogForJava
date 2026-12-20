<template>
  <div class="header-inner">
    <router-link to="/" class="brand">
      <span class="brand-badge">M</span>
      <span class="brand-name">Mblog</span>
    </router-link>

    <nav class="nav-links" aria-label="主导航">
      <router-link
        v-for="item in Menu"
        :key="item.link"
        :to="item.link"
        exact
        class="nav-item"
      >
        {{ item.title }}
      </router-link>
    </nav>

    <div class="header-actions">
      <button
        type="button"
        class="theme-btn"
        :title="isDark ? '切换到浅色模式' : '切换到深色模式'"
        :aria-label="isDark ? '切换到浅色模式' : '切换到深色模式'"
        @click="toggleTheme"
      >
        <svg v-if="isDark" viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <circle cx="12" cy="12" r="5"></circle>
          <line x1="12" y1="1" x2="12" y2="3"></line>
          <line x1="12" y1="21" x2="12" y2="23"></line>
          <line x1="4.22" y1="4.22" x2="5.64" y2="5.64"></line>
          <line x1="18.36" y1="18.36" x2="19.78" y2="19.78"></line>
          <line x1="1" y1="12" x2="3" y2="12"></line>
          <line x1="21" y1="12" x2="23" y2="12"></line>
          <line x1="4.22" y1="19.78" x2="5.64" y2="18.36"></line>
          <line x1="18.36" y1="5.64" x2="19.78" y2="4.22"></line>
        </svg>
        <svg v-else viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z"></path>
        </svg>
      </button>
    </div>
  </div>
</template>

<script>
export default {
  data: function() {
    return {
      isDark: false,
      Menu: [
        { title: "首页", link: "/" },
        { title: "笔记", link: "/note" },
        { title: "关于", link: "/about" }
      ]
    };
  },
  mounted: function() {
    this.isDark = document.documentElement.classList.contains("dark-mode");
  },
  methods: {
    toggleTheme: function() {
      this.isDark = !this.isDark;
      if (this.isDark) {
        document.documentElement.classList.add("dark-mode");
      } else {
        document.documentElement.classList.remove("dark-mode");
      }
      try {
        localStorage.setItem("mblog-theme", this.isDark ? "dark" : "light");
      } catch (e) {
        // 忽略本地存储异常
      }
    }
  }
};
</script>

<style lang="scss" scoped>
.header-inner {
  max-width: 1240px;
  height: 100%;
  margin: 0 auto;
  padding: 0 20px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.brand {
  display: inline-flex;
  align-items: center;
  text-decoration: none;
  color: var(--text-primary);
  flex-shrink: 0;
}

.brand-badge {
  width: 32px;
  height: 32px;
  border-radius: 10px;
  background: var(--accent);
  color: #ffffff;
  font-size: 16px;
  font-weight: 800;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  margin-right: 10px;
  box-shadow: 0 4px 12px rgba(79, 70, 229, 0.25);
}

.brand-name {
  font-size: 18px;
  font-weight: 700;
  letter-spacing: -0.02em;
}

.nav-links {
  display: flex;
  align-items: center;
  padding: 3px;
  border-radius: 999px;
  background: var(--bg-surface);
  border: 1px solid var(--border-color);
}

.nav-item {
  position: relative;
  text-decoration: none;
  font-size: 14px;
  font-weight: 500;
  color: var(--text-secondary);
  padding: 6px 16px;
  border-radius: 999px;
  transition: all 0.2s ease;

  &:hover {
    color: var(--accent);
  }

  &.router-link-exact-active,
  &.router-link-active {
    color: var(--accent-soft-text);
    background-color: var(--accent-soft);
    font-weight: 600;
  }
}

.header-actions {
  display: flex;
  align-items: center;
}

.theme-btn {
  width: 34px;
  height: 34px;
  border-radius: 10px;
  border: 1px solid var(--border-color);
  background: var(--bg-surface);
  color: var(--text-secondary);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.2s ease;

  &:hover {
    color: var(--accent);
    border-color: var(--accent);
    background: var(--accent-soft);
  }
}

@media (max-width: 720px) {
  .header-inner {
    padding: 0 12px;
  }

  .nav-item {
    padding: 5px 10px;
    font-size: 13px;
  }
}
</style>
