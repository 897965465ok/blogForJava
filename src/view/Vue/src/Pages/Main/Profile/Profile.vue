<template>
  <div class="profile-card">
    <div class="profile-banner"></div>
    <div class="profile-body">
      <div class="avatar-wrap">
        <img class="avatar-img" src="../../../assets/jerry.png" alt="avatar" />
      </div>
      <h3 class="profile-name">#Jiang</h3>
      <p class="profile-bio">热爱前端、Java 与一切简洁优雅的事物</p>

      <div class="profile-stats">
        <div class="stat-item">
          <span class="stat-num">{{ articleCount }}</span>
          <span class="stat-label">文章</span>
        </div>
        <div class="stat-divider"></div>
        <div class="stat-item">
          <span class="stat-num">{{ tagCount }}</span>
          <span class="stat-label">标签</span>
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
  background: #ffffff;
  border: 1px solid #e5e7eb;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 2px 10px rgba(15, 23, 42, 0.04);
  margin-bottom: 20px;
}

.profile-banner {
  height: 76px;
  background: linear-gradient(135deg, #4f46e5 0%, #7c3aed 55%, #ec4899 100%);
}

.profile-body {
  padding: 0 18px 18px;
  text-align: center;
}

.avatar-wrap {
  margin-top: -42px;
  margin-bottom: 8px;
}

.avatar-img {
  display: inline-block;
  width: 80px;
  height: 80px;
  border-radius: 50%;
  object-fit: cover;
  border: 4px solid #ffffff;
  box-shadow: 0 6px 18px rgba(15, 23, 42, 0.12);
}

.profile-name {
  margin: 0 0 4px;
  font-size: 18px;
  font-weight: 700;
  color: #0f172a;
}

.profile-bio {
  margin: 0 0 14px;
  font-size: 12.5px;
  color: #64748b;
  line-height: 1.45;
}

.profile-stats {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 10px 0;
  margin-bottom: 12px;
  background: #f8fafc;
  border-radius: 12px;
}

.stat-item {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.stat-num {
  font-size: 20px;
  font-weight: 700;
  color: #0f172a;
}

.stat-label {
  font-size: 12px;
  color: #94a3b8;
  margin-top: 2px;
}

.stat-divider {
  width: 1px;
  height: 28px;
  background: #e2e8f0;
}

.social-row {
  display: flex;
  justify-content: space-between;
}

.social-btn {
  flex: 1;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  height: 38px;
  margin: 0 4px;
  border-radius: 10px;
  background: #f1f5f9;
  color: #334155;
  text-decoration: none;
  font-size: 13px;
  font-weight: 500;
  transition: all 0.2s ease;

  i {
    font-size: 18px;
    margin-right: 6px;
  }

  &:hover {
    background: #eef2ff;
    color: #4f46e5;
  }
}
</style>
