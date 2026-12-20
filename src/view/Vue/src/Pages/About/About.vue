<template>
  <div class="about-wrap">
    <div class="about-hero">
      <div class="about-banner"></div>
      <div class="about-profile">
        <img class="about-avatar" src="../../assets/jerry.png" alt="avatar" />
        <h1 class="about-name">#Jiang</h1>
        <p class="about-bio">全栈开发爱好者 · 记录前端、Java 与日常思考</p>
      </div>
    </div>

    <div class="about-grid">
      <div class="about-card">
        <div class="card-icon iconfont icon-nianling"></div>
        <h3 class="card-title">基本信息</h3>
        <div class="card-lines">
          <p>Jiang · 男 · 南宁</p>
          <p>897965465@qq.com</p>
          <a href="https://github.com/897965465ok" target="_blank" rel="noopener noreferrer" class="about-link">GitHub 主页 →</a>
        </div>
      </div>

      <div class="about-card">
        <div class="card-icon iconfont icon-jineng-copy"></div>
        <h3 class="card-title">技能清单</h3>
        <div class="skill-tags">
          <span v-for="skill in skills" :key="skill" class="skill-pill">{{ skill }}</span>
        </div>
      </div>

      <div class="about-card">
        <div class="card-icon iconfont icon-xiangmu"></div>
        <h3 class="card-title">工作经历</h3>
        <div class="card-lines">
          <p class="exp-company">微致汇网络科技有限公司</p>
          <p class="exp-time">2019 年 3 月 · 一年工作经验</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: "About",
  data() {
    return {
      skills: ["HTML", "CSS / SCSS", "JavaScript", "Vue", "Electron-Vue", "Java", "Spring Boot"]
    };
  }
};
</script>

<style lang="scss" scoped>
@import "../../assets/icon/iconfont.css";

.about-wrap {
  max-width: 980px;
  margin: 0 auto;
}

.about-hero {
  background: #ffffff;
  border: 1px solid #e5e7eb;
  border-radius: 18px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(15, 23, 42, 0.04);
  margin-bottom: 20px;
}

.about-banner {
  height: 140px;
  background: linear-gradient(135deg, #4338ca 0%, #6366f1 55%, #ec4899 100%);
}

.about-profile {
  text-align: center;
  padding: 0 24px 28px;
}

.about-avatar {
  display: inline-block;
  width: 108px;
  height: 108px;
  border-radius: 50%;
  object-fit: cover;
  margin-top: -54px;
  border: 4px solid #ffffff;
  box-shadow: 0 8px 22px rgba(15, 23, 42, 0.14);
}

.about-name {
  margin: 12px 0 6px;
  font-size: 26px;
  font-weight: 700;
  color: #0f172a;
}

.about-bio {
  margin: 0;
  font-size: 14.5px;
  color: #64748b;
}

.about-grid {
  display: flex;
  flex-wrap: wrap;
  margin: 0 -10px;
}

.about-card {
  width: calc(33.3333% - 20px);
  margin: 0 10px 20px;
  padding: 24px 20px;
  box-sizing: border-box;
  display: flex;
  flex-direction: column;
  background: #ffffff;
  border: 1px solid #e5e7eb;
  border-radius: 16px;
  text-align: center;
  box-shadow: 0 2px 10px rgba(15, 23, 42, 0.04);
}

.card-icon {
  font-size: 36px;
  color: #4f46e5;
  margin-bottom: 10px;
}

.card-title {
  margin: 0 0 14px;
  font-size: 17px;
  font-weight: 700;
  color: #0f172a;
}

.card-lines {
  font-size: 14px;
  color: #475569;
  line-height: 1.9;

  p {
    margin: 0;
  }
}

.about-link {
  display: inline-block;
  margin-top: 6px;
  color: #4f46e5;
  text-decoration: none;
  font-weight: 600;

  &:hover {
    text-decoration: underline;
  }
}

.skill-tags {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  margin: -4px;
}

.skill-pill {
  font-size: 12.5px;
  font-weight: 500;
  color: #4f46e5;
  background: #eef2ff;
  padding: 5px 12px;
  border-radius: 999px;
  margin: 4px;
}

.exp-company {
  font-weight: 600;
  color: #1e293b;
}

.exp-time {
  color: #64748b;
  font-size: 13px;
}

@media (max-width: 768px) {
  .about-card {
    width: calc(100% - 20px);
  }
}
</style>
