<script lang="ts" setup>
import {useStore} from '@/stores'
import {storeToRefs} from 'pinia';
import HeaderVue from './component/Header.vue';
import MainVue from './component/Main.vue';
import SideVue from './component/Side.vue';

const indexStore = useStore()
const {sideSwitch} = storeToRefs(indexStore);
</script>

<template>
  <el-container :class="[sideSwitch ? 'is-collapsed' : '', 'app-wrapper']">
    <el-aside class="sidebar-container">
      <SideVue />
    </el-aside>
    <el-container class="right-container">
      <el-header class="app-header">
        <HeaderVue />
      </el-header>
      <el-main class="app-main">
        <MainVue />
      </el-main>
    </el-container>
  </el-container>
</template>

<style lang="scss" scoped>
.app-wrapper {
  position: relative;
  min-height: 100vh;
  background-color: #f4f6fb;
}

.sidebar-container {
  width: 232px !important;
  height: 100vh;
  position: fixed;
  top: 0;
  bottom: 0;
  left: 0;
  z-index: 1001;
  overflow: hidden;
  background: linear-gradient(180deg, #0f172a 0%, #1e293b 100%);
  border-right: 1px solid rgba(255, 255, 255, 0.06);
  box-shadow: 4px 0 24px rgba(15, 23, 42, 0.08);
  transition: width 0.25s cubic-bezier(0.4, 0, 0.2, 1);
}

.right-container {
  position: relative;
  min-height: 100vh;
  margin-left: 232px;
  display: flex;
  flex-direction: column;
  background-color: #f4f6fb;
  transition: margin-left 0.25s cubic-bezier(0.4, 0, 0.2, 1);
}

.app-header {
  position: sticky;
  top: 0;
  z-index: 999;
  height: 64px !important;
  padding: 0 24px;
  background: rgba(255, 255, 255, 0.88);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border-bottom: 1px solid #e5e7eb;
  box-shadow: 0 1px 4px rgba(15, 23, 42, 0.04);
}

.app-main {
  flex: 1;
  padding: 20px 24px 28px;
  overflow-x: hidden;
}

.is-collapsed {
  .sidebar-container {
    width: 64px !important;
  }

  .right-container {
    margin-left: 64px;
  }
}

@media (max-width: 768px) {
  .app-header {
    padding: 0 14px;
  }

  .app-main {
    padding: 14px 12px 24px;
  }
}
</style>
