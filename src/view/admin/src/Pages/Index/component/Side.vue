<script lang='ts' setup>
import {computed, onBeforeMount} from 'vue';
import {useI18n} from 'vue-i18n';
import {storeToRefs} from 'pinia';
import {useStore} from '@/stores'
import {useRoute, useRouter} from 'vue-router';

const {t} = useI18n();

const store = useStore();
const {sideSwitch, treeMap} = storeToRefs(store)
const route = useRoute();
const router = useRouter();

const activeMenu = computed(() => route.path);

onBeforeMount(() => {
  store.getRouter();
})

const goHome = () => {
  router.push('/home');
}
</script>

<template>
  <div class="side-wrapper">
    <div :class="['brand', sideSwitch ? 'brand-collapsed' : '']" @click="goHome">
      <div class="brand-logo">M</div>
      <transition name="fade-brand">
        <div v-show="!sideSwitch" class="brand-text">
          <span class="brand-title">Mblog</span>
          <span class="brand-badge">Admin</span>
        </div>
      </transition>
    </div>

    <el-scrollbar class="menu-scroll">
      <el-menu
        class="side-menu"
        router
        :collapse="sideSwitch"
        :collapse-transition="false"
        :default-active="activeMenu"
        background-color="transparent"
        text-color="#cbd5e1"
        active-text-color="#ffffff"
      >
        <el-menu-item index="/home">
          <el-icon><HomeFilled /></el-icon>
          <template #title><span>{{ t('nav.Home') }}</span></template>
        </el-menu-item>

        <el-sub-menu
          v-for="(item, index) in treeMap"
          :key="item.menuId || index"
          :index="String(item.menuId || index)"
        >
          <template #title>
            <el-icon v-if="item.icon">
              <component :is="item.icon" />
            </el-icon>
            <span>{{ item.menuName }}</span>
          </template>

          <el-menu-item
            v-for="(child, childIndex) in item.children"
            :key="child.menuId || childIndex"
            :index="child.path || `${index}-${childIndex}`"
            :route="{ path: child.path }"
          >
            <el-icon v-if="child.icon">
              <component :is="child.icon" />
            </el-icon>
            <template #title>
              <span>{{ child.menuName }}</span>
            </template>
          </el-menu-item>
        </el-sub-menu>
      </el-menu>
    </el-scrollbar>
  </div>
</template>

<style lang='scss' scoped>
.side-wrapper {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.brand {
  height: 64px;
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 0 20px;
  cursor: pointer;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
  flex-shrink: 0;
  transition: padding 0.25s ease;

  &.brand-collapsed {
    padding: 0;
    justify-content: center;
  }
}

.brand-logo {
  width: 34px;
  height: 34px;
  border-radius: 10px;
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  color: #fff;
  font-size: 18px;
  font-weight: 800;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  box-shadow: 0 4px 12px rgba(99, 102, 241, 0.35);
}

.brand-text {
  display: flex;
  align-items: center;
  gap: 8px;
  white-space: nowrap;
  overflow: hidden;
}

.brand-title {
  color: #f8fafc;
  font-size: 17px;
  font-weight: 700;
  letter-spacing: 0.4px;
}

.brand-badge {
  font-size: 11px;
  font-weight: 600;
  color: #c7d2fe;
  background: rgba(99, 102, 241, 0.22);
  border: 1px solid rgba(129, 140, 248, 0.35);
  padding: 1px 6px;
  border-radius: 6px;
  line-height: 1.4;
}

.menu-scroll {
  flex: 1;
  padding: 12px 0;
}

.side-menu {
  border: 0;
  background: transparent;

  &:not(.el-menu--collapse) {
    padding: 0 10px;
  }

  :deep(.el-menu-item),
  :deep(.el-sub-menu__title) {
    height: 44px;
    line-height: 44px;
    margin: 3px 0;
    border-radius: 10px;
    font-size: 14px;
    font-weight: 500;
    transition: background-color 0.2s ease, color 0.2s ease;

    &:hover {
      background-color: rgba(255, 255, 255, 0.08) !important;
      color: #f8fafc !important;
    }
  }

  :deep(.el-menu-item.is-active) {
    background: linear-gradient(90deg, #6366f1 0%, #8b5cf6 100%) !important;
    color: #ffffff !important;
    box-shadow: 0 4px 14px rgba(99, 102, 241, 0.32);
  }

  :deep(.el-sub-menu .el-menu) {
    background: transparent;
  }

  :deep(.el-sub-menu .el-menu-item) {
    padding-left: 46px !important;
    min-width: auto;
    font-size: 13.5px;
    height: 40px;
    line-height: 40px;
  }

  :deep(.el-icon) {
    font-size: 17px;
  }
}

.side-menu.el-menu--collapse {
  width: 64px;

  :deep(.el-menu-item),
  :deep(.el-sub-menu__title) {
    margin: 4px 8px;
    padding: 0 !important;
    justify-content: center;
  }
}

.fade-brand-enter-active,
.fade-brand-leave-active {
  transition: opacity 0.15s ease;
}

.fade-brand-enter-from,
.fade-brand-leave-to {
  opacity: 0;
}
</style>