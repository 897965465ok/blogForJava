<script lang='ts' setup>
import {computed} from 'vue';
import {useI18n} from 'vue-i18n';
import {useStore} from '@/stores'
import {useRouter} from 'vue-router';
import jerry from '@/assets/jerry.png';
import * as blogApi from "@/api/BlogApi";
import Cookies from "js-cookie";

const {t} = useI18n();

const store = useStore();
const router = useRouter();

const displayName = computed(() =>
  (store.userInfo as any)?.user?.nickName ||
  (store.userInfo as any)?.user?.userName ||
  '管理员'
);

const userLogout = async () => {
  try {
    await blogApi.userLogout();
  } catch {
    // 忽略注销接口异常，确保本地登录态被清理
  } finally {
    Cookies.remove("token")
    localStorage.removeItem("index")
    localStorage.removeItem("permissions")
    localStorage.removeItem("roles")
    await router.push("/login")
  }
}
</script>

<template>
  <el-dropdown trigger="click">
    <div class="avatar-trigger">
      <el-avatar :size="32" :src="jerry" fit="cover" class="user-avatar" />
      <span class="user-name">{{ displayName }}</span>
      <el-icon class="arrow" :size="14"><ArrowDown /></el-icon>
    </div>
    <template #dropdown>
      <el-dropdown-menu>
        <el-dropdown-item @click="router.push('/home')">{{ t('header.backDashboard') }}</el-dropdown-item>
        <el-dropdown-item divided @click="userLogout()">{{ t('header.logout') }}</el-dropdown-item>
      </el-dropdown-menu>
    </template>
  </el-dropdown>
</template>

<style lang='scss' scoped>
.avatar-trigger {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 4px 10px 4px 4px;
  border-radius: 999px;
  cursor: pointer;
  transition: background-color 0.2s ease;

  &:hover {
    background-color: #f1f5f9;
  }
}

.user-avatar {
  border: 2px solid #e0e7ff;
  flex-shrink: 0;
}

.user-name {
  font-size: 13.5px;
  font-weight: 600;
  color: #1e293b;
  max-width: 110px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.arrow {
  color: #94a3b8;
}

@media (max-width: 640px) {
  .user-name,
  .arrow {
    display: none;
  }

  .avatar-trigger {
    padding: 4px;
  }
}
</style>