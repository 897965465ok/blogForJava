<template>
  <div id="app">
    <transition name="fade" mode="out-in">
      <router-view :key="$route.path" />
    </transition>
    <Music></Music>
  </div>
</template>
<script>
export default {
  name: "App",
  created() {
    try {
      var saved = localStorage.getItem("mblog-theme");
      if (saved === "dark") {
        document.documentElement.classList.add("dark-mode");
      }
    } catch (e) {
      // 忽略本地存储异常
    }
  }
};
</script>
<style lang="scss">
:root {
  --bg-page: #faf8ff;
  --bg-surface: #ffffff;
  --bg-muted: #f2f3ff;
  --bg-chip: #f2f3ff;
  --bg-header: rgba(250, 248, 255, 0.88);
  --border-color: #e2e5f1;
  --border-subtle: #eff1f8;
  --text-primary: #131b2e;
  --text-secondary: #464555;
  --text-muted: #777587;
  --accent: #4f46e5;
  --accent-hover: #3525cd;
  --accent-soft: #e2dfff;
  --accent-soft-text: #3323cc;
  --shadow-card: 0 2px 10px rgba(19, 27, 46, 0.03);
  --shadow-hover: 0 10px 26px rgba(19, 27, 46, 0.07);
}

html.dark-mode {
  --bg-page: #0b0d14;
  --bg-surface: #131622;
  --bg-muted: #1b2030;
  --bg-chip: #1e2336;
  --bg-header: rgba(11, 13, 20, 0.86);
  --border-color: #252b40;
  --border-subtle: #1d2233;
  --text-primary: #f1f5f9;
  --text-secondary: #cbd5e1;
  --text-muted: #8b95b0;
  --accent: #6366f1;
  --accent-hover: #818cf8;
  --accent-soft: rgba(99, 102, 241, 0.18);
  --accent-soft-text: #c7d2fe;
  --shadow-card: 0 2px 12px rgba(0, 0, 0, 0.25);
  --shadow-hover: 0 12px 28px rgba(0, 0, 0, 0.42);
}

* {
  box-sizing: border-box;
}

body,
html {
  min-height: 100%;
  width: 100%;
  margin: 0;
  padding: 0;
  background-color: var(--bg-page);
  color: var(--text-primary);
  font-family: Inter, -apple-system, BlinkMacSystemFont, "Segoe UI", "PingFang SC", "Hiragino Sans GB", "Microsoft YaHei", sans-serif;
  -webkit-font-smoothing: antialiased;
  transition: background-color 0.25s ease, color 0.25s ease;
}

#app {
  min-height: 100vh;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.25s ease;
}

.fade-enter,
.fade-leave-to {
  opacity: 0;
}
</style>
