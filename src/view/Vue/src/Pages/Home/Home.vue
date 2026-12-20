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
  background-color: #f5f7fb;
}

.blog-header {
  position: sticky;
  top: 0;
  z-index: 1000;
  height: 64px;
  background: rgba(255, 255, 255, 0.88);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border-bottom: 1px solid #e5e7eb;
  box-shadow: 0 1px 4px rgba(15, 23, 42, 0.04);
}

.blog-main {
  flex: 1;
  width: 100%;
  max-width: 1240px;
  margin: 0 auto;
  padding: 24px 20px 40px;
}

.blog-footer {
  background: #ffffff;
  border-top: 1px solid #e5e7eb;
}

@media (max-width: 768px) {
  .blog-main {
    padding: 16px 12px 32px;
  }
}
</style>
