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
  name: "App"
};
</script>
<style lang="scss">
* {
  box-sizing: border-box;
}

body,
html {
  min-height: 100%;
  width: 100%;
  margin: 0;
  padding: 0;
  background-color: #f5f7fb;
  color: #1e293b;
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", "PingFang SC", "Hiragino Sans GB", "Microsoft YaHei", sans-serif;
  -webkit-font-smoothing: antialiased;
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
