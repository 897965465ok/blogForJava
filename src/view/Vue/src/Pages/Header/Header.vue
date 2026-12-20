<template>
  <div class="header-inner">
    <router-link to="/" class="brand">
      <span class="brand-badge">M</span>
      <span class="brand-name">Mblog</span>
    </router-link>

    <nav class="nav-links">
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
  </div>
</template>

<script>
export default {
  data: () => ({
    Menu: [
      { title: "首页", link: "/" },
      { title: "笔记", link: "/note" },
      { title: "关于", link: "/about" }
    ]
  })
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
  color: #0f172a;
}

.brand-badge {
  width: 34px;
  height: 34px;
  border-radius: 10px;
  background: linear-gradient(135deg, #4f46e5 0%, #8b5cf6 100%);
  color: #ffffff;
  font-size: 18px;
  font-weight: 800;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  margin-right: 10px;
  box-shadow: 0 4px 12px rgba(79, 70, 229, 0.28);
}

.brand-name {
  font-size: 19px;
  font-weight: 700;
  letter-spacing: 0.3px;
}

.nav-links {
  display: flex;
  align-items: center;
}

.nav-item {
  position: relative;
  text-decoration: none;
  font-size: 15px;
  font-weight: 500;
  color: #475569;
  padding: 8px 16px;
  margin-left: 6px;
  border-radius: 999px;
  transition: all 0.2s ease;

  &:hover {
    color: #4f46e5;
    background-color: #eef2ff;
  }

  &.router-link-exact-active,
  &.router-link-active {
    color: #4f46e5;
    background-color: #eef2ff;
    font-weight: 600;
  }
}

@media (max-width: 640px) {
  .header-inner {
    padding: 0 12px;
  }

  .nav-item {
    padding: 6px 12px;
    font-size: 14px;
    margin-left: 2px;
  }
}
</style>
