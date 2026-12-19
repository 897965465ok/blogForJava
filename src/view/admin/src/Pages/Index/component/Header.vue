<script lang='ts' setup>
import {computed} from 'vue';
import {storeToRefs} from 'pinia';
import {useI18n} from 'vue-i18n';
import {useStore} from '@/stores'
import {useRoute} from 'vue-router';
import ScreenFull from "@/Pages/Header/ScreenFull.vue";
import Lanuages from "@/Pages/Header/Lanuages.vue";
import Avatar from "@/Pages/Header/Avatar.vue";

const {t, te} = useI18n();
const store = useStore();
const {sideSwitch} = storeToRefs(store);
const route = useRoute();

const breadcrumbs = computed(() =>
  route.matched
    .filter((item) => item.name)
    .map((item) => {
      const name = String(item.name);
      const key = `nav.${name}`;
      return {
        path: item.path || '/home',
        label: te(key) ? t(key) : name,
      };
    })
);

const toggleSide = () => {
  store.setSideSwitch();
};
</script>

<template>
  <header class="header">
    <div class="header-left">
      <button class="collapse-btn" type="button" :title="sideSwitch ? t('header.expand') : t('header.collapse')" @click="toggleSide">
        <el-icon :size="18">
          <Expand v-if="sideSwitch" />
          <Fold v-else />
        </el-icon>
      </button>
      <div class="divider" />
      <el-breadcrumb separator="/" class="breadcrumb">
        <el-breadcrumb-item
          v-for="(item, index) in breadcrumbs"
          :key="item.path + index"
          :to="index < breadcrumbs.length - 1 ? { path: item.path } : undefined"
        >
          {{ item.label }}
        </el-breadcrumb-item>
      </el-breadcrumb>
    </div>

    <div class="header-right">
      <ScreenFull />
      <Lanuages />
      <div class="divider" />
      <Avatar />
    </div>
  </header>
</template>

<style lang='scss' scoped>
.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 100%;
}

.header-left,
.header-right {
  display: flex;
  align-items: center;
  gap: 10px;
}

.collapse-btn {
  width: 36px;
  height: 36px;
  border: 0;
  border-radius: 10px;
  background: transparent;
  color: #475569;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: background-color 0.2s ease, color 0.2s ease;

  &:hover {
    background-color: #f1f5f9;
    color: #4f46e5;
  }
}

.divider {
  width: 1px;
  height: 18px;
  background-color: #e2e8f0;
  margin: 0 2px;
}

.breadcrumb {
  font-size: 14px;

  :deep(.el-breadcrumb__inner) {
    color: #64748b;
    font-weight: 500;
  }

  :deep(.el-breadcrumb__item:last-child .el-breadcrumb__inner) {
    color: #0f172a;
    font-weight: 600;
  }
}
</style>