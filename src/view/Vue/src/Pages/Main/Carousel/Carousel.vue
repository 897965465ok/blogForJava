<template>
  <el-carousel
    v-if="displayPictures.length"
    :interval="4000"
    class="carousel-box"
    height="276px"
    arrow="hover"
  >
    <el-carousel-item v-for="(item, index) in displayPictures" :key="index">
      <div class="slide-wrap">
        <el-image :src="item.large || item.small" fit="cover" class="slide-img">
          <div slot="error" class="slide-fallback">
            <i class="el-icon-picture-outline"></i>
          </div>
        </el-image>
        <div class="slide-overlay">
          <div class="slide-badge">精选推荐</div>
          <h2 class="slide-title">探索代码、架构与日常思考</h2>
          <p class="slide-desc">记录每一次学习与沉淀，打造自己的知识花园</p>
        </div>
      </div>
    </el-carousel-item>
  </el-carousel>
  <div v-else class="hero-fallback">
    <div class="hero-orb orb-1"></div>
    <div class="hero-orb orb-2"></div>
    <div class="hero-content">
      <div class="slide-badge">Mblog</div>
      <h2 class="slide-title">探索代码、架构与日常思考</h2>
      <p class="slide-desc">记录每一次学习与沉淀，打造自己的知识花园</p>
      <div class="hero-actions">
        <router-link to="/note" class="hero-btn hero-btn-primary">浏览分类笔记</router-link>
        <router-link to="/about" class="hero-btn hero-btn-ghost">关于我</router-link>
      </div>
    </div>
  </div>
</template>

<script>
import { mapState } from "vuex";

export default {
  name: "Carousel",
  computed: {
    ...mapState({
      displayPictures(state) {
        var list = state.pictures && state.pictures.length ? state.pictures : [];
        if (list.length <= 5) {
          return list;
        }
        var maxStart = Math.max(0, list.length - 5);
        var start = Math.floor(Math.random() * maxStart);
        return list.slice(start, start + 5);
      }
    })
  }
};
</script>

<style lang="scss" scoped>
.carousel-box {
  width: 100%;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 10px 26px rgba(15, 23, 42, 0.08);
  margin-bottom: 24px;
}

.slide-wrap {
  position: relative;
  width: 100%;
  height: 276px;
}

.slide-img {
  width: 100%;
  height: 100%;
  display: block;
}

.slide-fallback {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #4f46e5 0%, #7c3aed 100%);
  color: rgba(255, 255, 255, 0.6);
  font-size: 40px;
}

.slide-overlay {
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  padding: 40px 28px 24px;
  background: linear-gradient(180deg, rgba(15, 23, 42, 0) 0%, rgba(15, 23, 42, 0.72) 100%);
  color: #ffffff;
}

.hero-fallback {
  position: relative;
  overflow: hidden;
  height: 276px;
  border-radius: 16px;
  padding: 36px 40px;
  margin-bottom: 24px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  background: linear-gradient(125deg, #4338ca 0%, #6366f1 50%, #8b5cf6 100%);
  color: #ffffff;
  box-shadow: 0 12px 30px rgba(79, 70, 229, 0.22);
}

.hero-orb {
  position: absolute;
  border-radius: 50%;
  pointer-events: none;
}

.orb-1 {
  width: 280px;
  height: 280px;
  top: -110px;
  right: 60px;
  background: radial-gradient(circle, rgba(255, 255, 255, 0.22) 0%, rgba(255, 255, 255, 0) 70%);
}

.orb-2 {
  width: 220px;
  height: 220px;
  bottom: -90px;
  right: -30px;
  background: radial-gradient(circle, rgba(236, 72, 153, 0.34) 0%, rgba(236, 72, 153, 0) 70%);
}

.hero-content {
  position: relative;
  z-index: 1;
  display: flex;
  flex-direction: column;
}

.slide-badge {
  display: inline-block;
  align-self: flex-start;
  font-size: 12px;
  font-weight: 600;
  background: rgba(255, 255, 255, 0.2);
  padding: 4px 12px;
  border-radius: 999px;
  margin-bottom: 14px;
  letter-spacing: 0.3px;
}

.slide-title {
  margin: 0 0 10px;
  font-size: 28px;
  font-weight: 800;
  letter-spacing: 0.2px;
}

.slide-desc {
  margin: 0;
  font-size: 14.5px;
  color: rgba(255, 255, 255, 0.88);
}

.hero-actions {
  display: flex;
  align-items: center;
  margin-top: 22px;
}

.hero-btn {
  display: inline-flex;
  align-items: center;
  height: 36px;
  padding: 0 18px;
  border-radius: 999px;
  text-decoration: none;
  font-size: 13.5px;
  font-weight: 600;
  margin-right: 12px;
  transition: transform 0.18s ease, background-color 0.2s ease;

  &:hover {
    transform: translateY(-1px);
  }
}

.hero-btn-primary {
  background: #ffffff;
  color: #4f46e5;
  box-shadow: 0 4px 14px rgba(15, 23, 42, 0.14);

  &:hover {
    background: #eef2ff;
  }
}

.hero-btn-ghost {
  background: rgba(255, 255, 255, 0.14);
  border: 1px solid rgba(255, 255, 255, 0.34);
  color: #ffffff;

  &:hover {
    background: rgba(255, 255, 255, 0.24);
  }
}

@media (max-width: 640px) {
  .hero-fallback {
    height: auto;
    padding: 28px 22px;
  }

  .slide-wrap {
    height: 220px;
  }

  .slide-title {
    font-size: 21px;
  }
}
</style>
