<template>
  <div class="blog-layout">
    <header class="blog-header">
      <Header></Header>
    </header>
    <main class="blog-main">
      <router-view />
    </main>
    <footer class="blog-footer">
      <Footer></Footer>
    </footer>
  </div>
</template>
<script>
import Header from "@/Pages/Header/Header.vue";
import Footer from "@/Pages/Footer/Footer.vue";

export default {
  name: "home",
  components: {
    Header,
    Footer
  }
};
</script>
<style lang="scss" scoped>
.blog-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: var(--bg-page);
  transition: background-color 0.25s ease;
}

.blog-header {
  position: sticky;
  top: 0;
  z-index: 1000;
  height: 64px;
  background: var(--bg-header);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border-bottom: 1px solid var(--border-color);
  transition: background-color 0.25s ease, border-color 0.25s ease;
}

.blog-main {
  flex: 1;
  width: 100%;
  max-width: 1240px;
  margin: 0 auto;
  padding: 28px 20px 44px;
}

.blog-footer {
  background: var(--bg-surface);
  border-top: 1px solid var(--border-color);
  transition: background-color 0.25s ease, border-color 0.25s ease;
}

@media (max-width: 768px) {
  .blog-main {
    padding: 16px 12px 32px;
  }
}
</style>
