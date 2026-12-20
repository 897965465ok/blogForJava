<template>
  <div class="profile-card">
    <div class="profile-top">
      <img class="avatar-img" src="../../../assets/jerry.png" alt="Jiang" />
      <div class="profile-meta">
        <h3 class="profile-name">Jiang</h3>
        <p class="profile-bio">全栈开发工程师 / 热爱简洁代码与技术写作</p>
      </div>
    </div>

    <div class="profile-stats">
      <div class="stat-tile">
        <span class="stat-num">{{ articleCount }}</span>
        <span class="stat-label">篇文章</span>
      </div>
      <div class="stat-tile">
        <span class="stat-num">{{ tagCount }}</span>
        <span class="stat-label">个分类</span>
      </div>
    </div>

    <div class="social-row">
      <a
        v-for="(item, index) in icon"
        :key="index"
        :href="item.link"
        target="_blank"
        rel="noopener noreferrer"
        class="social-btn"
      >
        <i :class="item.icon" class="iconfont"></i>
        <span>{{ item.title }}</span>
      </a>
    </div>
  </div>
</template>
<script>
import { mapState } from "vuex";

export default {
  data() {
    return {
      icon: [
        {
          title: "GitHub",
          icon: "icon-huaban88",
          link: "https://github.com/897965465ok"
        },
        {
          title: "QQ",
          icon: "icon-qq",
          link: "http://wpa.qq.com/msgrd?v=3&uin=897965465&site=qq&menu=yes"
        }
      ]
    };
  },
  computed: {
    ...mapState({
      articleCount: state => state.articleTotal || (state.articlers && state.articlers.length) || 0,
      tagCount: state => (state.recommen && state.recommen.tags && state.recommen.tags.length) || 0
    })
  }
};
</script>
<style lang="scss" scoped>
@import "../../../assets/icon/iconfont.css";

.profile-card {
  background: var(--bg-surface);
  border: 1px solid var(--border-color);
  border-radius: 16px;
  padding: 20px;
  box-shadow: var(--shadow-card);
  margin-bottom: 20px;
  transition: background-color 0.25s ease, border-color 0.25s ease;
}

.profile-top {
  display: flex;
  align-items: center;
  margin-bottom: 18px;
}

.avatar-img {
  width: 56px;
  height: 56px;
  border-radius: 14px;
  object-fit: cover;
  border: 1px solid var(--border-color);
  margin-right: 14px;
  flex-shrink: 0;
}

.profile-meta {
  min-width: 0;
}

.profile-name {
  margin: 0 0 4px;
  font-size: 17px;
  font-weight: 700;
  color: var(--text-primary);
}

.profile-bio {
  margin: 0;
  font-size: 12.5px;
  color: var(--text-muted);
  line-height: 1.5;
}

.profile-stats {
  display: grid;
  grid-template-columns: 1fr 1fr;
  grid-gap: 10px;
  margin-bottom: 14px;
}

.stat-tile {
  background: var(--bg-muted);
  border: 1px solid var(--border-subtle);
  border-radius: 12px;
  padding: 12px 10px;
  text-align: center;
  display: flex;
  flex-direction: column;
}

.stat-num {
  font-size: 20px;
  font-weight: 700;
  color: var(--text-primary);
  line-height: 1.2;
}

.stat-label {
  font-size: 11.5px;
  color: var(--text-muted);
  margin-top: 3px;
}

.social-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  grid-gap: 10px;
}

.social-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  height: 36px;
  border-radius: 10px;
  border: 1px solid var(--border-color);
  background: var(--bg-surface);
  color: var(--text-secondary);
  text-decoration: none;
  font-size: 12.5px;
  font-weight: 500;
  transition: all 0.2s ease;

  i {
    font-size: 16px;
    margin-right: 6px;
  }

  &:hover {
    border-color: var(--accent);
    background: var(--accent-soft);
    color: var(--accent-soft-text);
  }
}
</style>
