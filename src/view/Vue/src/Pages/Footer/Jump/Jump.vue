<template>
  <transition name="jump-fade">
    <button
      v-show="visible"
      type="button"
      class="jump-top"
      title="返回顶部"
      aria-label="返回顶部"
      @click="scrollToTop"
    >
      <svg
        viewBox="0 0 24 24"
        width="20"
        height="20"
        fill="none"
        stroke="currentColor"
        stroke-width="2.4"
        stroke-linecap="round"
        stroke-linejoin="round"
      >
        <polyline points="18 15 12 9 6 15"></polyline>
      </svg>
    </button>
  </transition>
</template>

<script>
export default {
  name: "JumpTop",
  data() {
    return {
      visible: false
    };
  },
  mounted() {
    window.addEventListener("scroll", this.handleScroll, { passive: true });
    this.handleScroll();
  },
  beforeDestroy() {
    window.removeEventListener("scroll", this.handleScroll);
  },
  methods: {
    handleScroll() {
      var top = window.pageYOffset || document.documentElement.scrollTop || document.body.scrollTop || 0;
      this.visible = top > 240;
    },
    scrollToTop() {
      window.scrollTo({ top: 0, behavior: "smooth" });
    }
  }
};
</script>

<style lang="scss" scoped>
.jump-top {
  position: fixed;
  right: 32px;
  bottom: 36px;
  z-index: 950;
  width: 44px;
  height: 44px;
  padding: 0;
  border: 1px solid #e2e8f0;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.94);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  color: #4f46e5;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  box-shadow: 0 8px 22px rgba(15, 23, 42, 0.1);
  transition: transform 0.2s ease, background 0.2s ease, color 0.2s ease, border-color 0.2s ease, box-shadow 0.2s ease;

  &:hover {
    background: linear-gradient(135deg, #4f46e5 0%, #7c3aed 100%);
    border-color: transparent;
    color: #ffffff;
    transform: translateY(-3px);
    box-shadow: 0 12px 28px rgba(79, 70, 229, 0.32);
  }

  &:active {
    transform: translateY(-1px) scale(0.96);
  }
}

.jump-fade-enter-active,
.jump-fade-leave-active {
  transition: opacity 0.22s ease, transform 0.22s ease;
}

.jump-fade-enter,
.jump-fade-leave-to {
  opacity: 0;
  transform: translateY(10px) scale(0.9);
}

@media (max-width: 640px) {
  .jump-top {
    right: 18px;
    bottom: 24px;
    width: 40px;
    height: 40px;
  }
}
</style>
