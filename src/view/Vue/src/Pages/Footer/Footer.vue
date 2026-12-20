<template>
  <div class="footer-inner">
    <div class="footer-left">
      <span class="footer-brand">Mblog</span>
      <span class="footer-copy">© 2021 - {{ currentYear }} · 记录技术与生活</span>
    </div>
    <div class="footer-right">
      <router-link
        v-for="item in Menu"
        :key="item.link"
        :to="item.link"
        class="footer-link"
      >
        {{ item.title }}
      </router-link>
      <a
        href="https://beian.miit.gov.cn"
        target="_blank"
        rel="noopener noreferrer"
        class="footer-beian"
      >
        桂ICP备2021004482号-1
      </a>
    </div>
    <JumpTop></JumpTop>
  </div>
</template>
<script>
import JumpTop from "./Jump/Jump";

export default {
  components: {
    JumpTop
  },
  data: () => ({
    currentYear: new Date().getFullYear(),
    Menu: [
      { title: "首页", link: "/" },
      { title: "笔记", link: "/note" },
      { title: "关于", link: "/about" }
    ]
  })
};
</script>

<style lang="scss" scoped>
.footer-inner {
  max-width: 1240px;
  margin: 0 auto;
  padding: 24px 20px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
}

.footer-left {
  display: flex;
  align-items: center;
  margin-right: 16px;
}

.footer-brand {
  font-size: 16px;
  font-weight: 700;
  color: #0f172a;
  margin-right: 12px;
}

.footer-copy {
  font-size: 13px;
  color: #64748b;
}

.footer-right {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
}

.footer-link,
.footer-beian {
  text-decoration: none;
  font-size: 13px;
  color: #64748b;
  margin-left: 18px;
  transition: color 0.2s ease;

  &:hover {
    color: #4f46e5;
  }
}

@media (max-width: 768px) {
  .footer-inner {
    flex-direction: column;
    align-items: flex-start;
  }

  .footer-right {
    margin-top: 10px;
  }

  .footer-link,
  .footer-beian {
    margin-left: 0;
    margin-right: 16px;
  }
}
</style>
