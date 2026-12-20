<template>
  <div class="login-page">
    <!-- 顶部极简导航栏 -->
    <header class="login-header">
      <div class="login-header__inner">
        <a class="brand" :href="blogHomeUrl" target="_blank" rel="noopener noreferrer">
          <div class="brand__mark">M</div>
          <span class="brand__name">Mblog</span>
        </a>
        <a class="back-link" :href="blogHomeUrl" target="_blank" rel="noopener noreferrer">
          <el-icon><ArrowLeft /></el-icon>
          <span>返回博客首页</span>
        </a>
      </div>
    </header>

    <!-- 居中分栏登录工作台 -->
    <main class="login-main">
      <div class="login-card">
        <!-- 左侧品牌展示区 -->
        <section class="brand-panel">
          <div class="brand-panel__top">
            <div class="illustration-box" aria-hidden="true">
              <svg viewBox="0 0 380 180" fill="none" xmlns="http://www.w3.org/2000/svg" class="iso-svg">
                <defs>
                  <linearGradient id="bgGrad" x1="0" y1="0" x2="380" y2="180" gradientUnits="userSpaceOnUse">
                    <stop offset="0%" stop-color="#f8f9ff" />
                    <stop offset="100%" stop-color="#eef0ff" />
                  </linearGradient>
                  <linearGradient id="accentGrad" x1="0" y1="0" x2="1" y2="1">
                    <stop offset="0%" stop-color="#4f46e5" />
                    <stop offset="100%" stop-color="#3525cd" />
                  </linearGradient>
                  <filter id="cardShadow" x="-15%" y="-15%" width="130%" height="140%">
                    <feDropShadow dx="0" dy="8" stdDeviation="10" flood-color="#3525cd" flood-opacity="0.10" />
                  </filter>
                </defs>
                <rect width="380" height="180" fill="url(#bgGrad)" />
                <!-- 网格底纹 -->
                <g stroke="#d9def7" stroke-width="1" opacity="0.7">
                  <line x1="0" y1="36" x2="380" y2="36" />
                  <line x1="0" y1="72" x2="380" y2="72" />
                  <line x1="0" y1="108" x2="380" y2="108" />
                  <line x1="0" y1="144" x2="380" y2="144" />
                  <line x1="63" y1="0" x2="63" y2="180" />
                  <line x1="126" y1="0" x2="126" y2="180" />
                  <line x1="189" y1="0" x2="189" y2="180" />
                  <line x1="252" y1="0" x2="252" y2="180" />
                  <line x1="315" y1="0" x2="315" y2="180" />
                </g>
                <!-- 背景装饰圆 -->
                <circle cx="315" cy="36" r="46" fill="#4f46e5" opacity="0.06" />
                <circle cx="58" cy="150" r="34" fill="#316bf3" opacity="0.07" />
                <!-- 左侧悬浮数据卡 -->
                <g filter="url(#cardShadow)" transform="translate(36, 48) rotate(-4)">
                  <rect width="108" height="74" rx="10" fill="#ffffff" stroke="#e2e7ff" stroke-width="1.2" />
                  <rect x="12" y="14" width="38" height="6" rx="3" fill="#c7d2fe" />
                  <rect x="12" y="28" width="84" height="5" rx="2.5" fill="#eef2ff" />
                  <rect x="12" y="40" width="66" height="5" rx="2.5" fill="#eef2ff" />
                  <rect x="12" y="53" width="12" height="10" rx="2" fill="#c7d2fe" />
                  <rect x="30" y="48" width="12" height="15" rx="2" fill="#818cf8" />
                  <rect x="48" y="43" width="12" height="20" rx="2" fill="#4f46e5" />
                  <rect x="66" y="49" width="12" height="14" rx="2" fill="#a5b4fc" />
                </g>
                <!-- 中央主工作台卡 -->
                <g filter="url(#cardShadow)" transform="translate(122, 24)">
                  <rect width="142" height="132" rx="12" fill="#ffffff" stroke="#d5dcff" stroke-width="1.4" />
                  <rect x="14" y="14" width="24" height="24" rx="7" fill="url(#accentGrad)" />
                  <text x="26" y="30" text-anchor="middle" fill="#ffffff" font-size="13" font-weight="700" font-family="Inter, sans-serif">M</text>
                  <rect x="46" y="18" width="54" height="7" rx="3.5" fill="#1e293b" opacity="0.82" />
                  <rect x="46" y="30" width="36" height="5" rx="2.5" fill="#cbd5e1" />
                  <rect x="14" y="54" width="114" height="18" rx="6" fill="#f8fafc" stroke="#e2e8f0" stroke-width="1" />
                  <circle cx="25" cy="63" r="3" fill="#94a3b8" />
                  <rect x="34" y="61" width="58" height="4" rx="2" fill="#cbd5e1" />
                  <rect x="14" y="79" width="114" height="18" rx="6" fill="#f8fafc" stroke="#e2e8f0" stroke-width="1" />
                  <circle cx="25" cy="88" r="3" fill="#94a3b8" />
                  <rect x="34" y="86" width="44" height="4" rx="2" fill="#cbd5e1" />
                  <rect x="14" y="104" width="114" height="16" rx="6" fill="url(#accentGrad)" />
                  <rect x="52" y="110" width="38" height="4" rx="2" fill="#ffffff" opacity="0.9" />
                </g>
                <!-- 右侧悬浮权限徽章卡 -->
                <g filter="url(#cardShadow)" transform="translate(248, 66) rotate(4)">
                  <rect width="98" height="68" rx="10" fill="#ffffff" stroke="#e2e7ff" stroke-width="1.2" />
                  <circle cx="22" cy="22" r="10" fill="#e2dfff" />
                  <path d="M18 22L21 25L26 19" stroke="#3525cd" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" />
                  <rect x="38" y="17" width="46" height="5" rx="2.5" fill="#334155" opacity="0.7" />
                  <rect x="38" y="26" width="30" height="4" rx="2" fill="#cbd5e1" />
                  <rect x="14" y="42" width="32" height="12" rx="6" fill="#e2dfff" />
                  <rect x="52" y="42" width="32" height="12" rx="6" fill="#dbe1ff" />
                </g>
              </svg>
            </div>

            <div class="console-badge">
              <span class="console-badge__dot"></span>
              <span>Admin Console</span>
            </div>

            <h1 class="brand-panel__title">Mblog 内容管理后台</h1>
            <p class="brand-panel__desc">
              集文章发布、标签分类与 RBAC 权限管控于一体的内容工作台
            </p>
          </div>

          <div class="capability-row">
            <div class="capability-pill">
              <el-icon class="capability-pill__icon"><Document /></el-icon>
              <span>{{ stats.articles }} 篇文章</span>
            </div>
            <div class="capability-pill">
              <el-icon class="capability-pill__icon"><PriceTag /></el-icon>
              <span>{{ stats.tags }} 个分类</span>
            </div>
            <div class="capability-pill">
              <el-icon class="capability-pill__icon"><Lock /></el-icon>
              <span>RBAC 权限管控</span>
            </div>
          </div>
        </section>

        <!-- 右侧管理员登录表单区 -->
        <section class="form-panel">
          <div class="form-panel__header">
            <h2 class="form-panel__title">欢迎回来</h2>
            <p class="form-panel__subtitle">请输入管理员账号和密码登录后台</p>
          </div>

          <el-form
            ref="loginForm"
            :model="form"
            :rules="rules"
            class="login-form"
            label-position="top"
            hide-required-asterisk
            @submit.prevent="onSubmit"
          >
            <el-form-item label="账号" prop="username">
              <el-input
                v-model="form.username"
                placeholder="请输入账号或邮箱"
                :prefix-icon="User"
                size="large"
                autocomplete="username"
                @keyup.enter="onSubmit"
              />
            </el-form-item>

            <el-form-item label="密码" prop="password">
              <el-input
                v-model="form.password"
                placeholder="请输入密码"
                type="password"
                :prefix-icon="Lock"
                size="large"
                show-password
                autocomplete="current-password"
                @keyup.enter="onSubmit"
              />
            </el-form-item>

            <div class="form-options">
              <el-checkbox v-model="rememberMe">记住登录状态</el-checkbox>
            </div>

            <el-button
              class="submit-btn"
              type="primary"
              size="large"
              :loading="loading"
              @click="onSubmit"
            >
              登录后台
            </el-button>

            <div class="form-feedback" aria-live="polite">
              <p v-if="errorMsg" class="error-hint">
                <el-icon><WarningFilled /></el-icon>
                <span>{{ errorMsg }}</span>
              </p>
            </div>
          </el-form>
        </section>
      </div>
    </main>

    <!-- 底部极简页脚 -->
    <footer class="login-footer">
      <span>Mblog · Personal Tech Blog Console</span>
      <span class="footer-dot">·</span>
      <span>仅限授权管理员访问</span>
    </footer>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue';
import { ArrowLeft, Document, Lock, PriceTag, User, WarningFilled } from '@element-plus/icons-vue';
import { ElMessage } from 'element-plus';
import * as blogApi from '@/api/BlogApi';
import { api } from '@/api';
import { useRouter } from 'vue-router';
import Cookies from 'js-cookie';
import { useStore } from '@/stores/index';

const use_Store = useStore();
const router = useRouter();
const loading = ref(false);
const rememberMe = ref(true);
const errorMsg = ref('');
const loginForm = ref(null);

const blogHomeUrl = import.meta.env.VITE_BLOG_URL || (
  import.meta.env.MODE === 'development' ? 'http://localhost:8081/' : window.location.origin
);

const stats = reactive({
  articles: 112,
  tags: 12,
});

const form = ref({
  username: '',
  password: '',
  email: '',
});

const rules = ref({
  username: [{ required: true, message: '请输入管理员账号或邮箱', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
});

onMounted(async () => {
  try {
    const [articleRes, tagRes] = await Promise.allSettled([
      api.get('/v1/queryManyArticle', { params: { offset: 1, limit: 1 } }),
      api.get('/v1/tags'),
    ]);
    if (articleRes.status === 'fulfilled' && articleRes.value?.data?.code === 200) {
      const total = Number(articleRes.value.data?.result?.total);
      if (!Number.isNaN(total) && total >= 0) stats.articles = total;
    }
    if (tagRes.status === 'fulfilled' && tagRes.value?.data?.code === 200) {
      const list = tagRes.value.data?.result;
      if (Array.isArray(list)) stats.tags = list.length;
    }
  } catch {
    // 静默回退默认数字，不阻塞登录
  }
});

const onSubmit = () => {
  if (!loginForm.value) return;
  errorMsg.value = '';
  loginForm.value.validate(async (valid) => {
    if (!valid) {
      errorMsg.value = '请输入完整的管理员账号和密码';
      return false;
    }
    loading.value = true;
    try {
      const { username: account, password, email } = form.value;
      const { data } = await blogApi.userLogin(account.trim(), password, email);
      if (data && data.code === 200) {
        const timeoutSeconds = rememberMe.value
          ? Math.max(Number(data.result.tokenTimeout || 86400), 86400)
          : undefined;
        const cookieOptions = timeoutSeconds
          ? { expires: new Date(Date.now() + timeoutSeconds * 1000) }
          : undefined;
        Cookies.set('token', data.result.tokenValue, cookieOptions);
        await use_Store.setUserInfo(data.result);
        ElMessage.success('登录成功，欢迎回来');
        await router.push('/home');
      } else {
        const msg = data?.message || '账号或密码错误';
        errorMsg.value = msg;
        ElMessage.error(msg);
      }
    } catch {
      const msg = '登录请求失败，请检查网络或后端服务状态';
      errorMsg.value = msg;
      ElMessage.error(msg);
    } finally {
      loading.value = false;
    }
  });
};
</script>

<style lang="scss" scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: #faf8ff;
  color: #131b2e;
  font-family: Inter, -apple-system, BlinkMacSystemFont, 'PingFang SC', 'Microsoft YaHei', sans-serif;
}

/* 顶部导航 */
.login-header {
  width: 100%;

  &__inner {
    max-width: 1152px;
    height: 64px;
    margin: 0 auto;
    padding: 0 24px;
    display: flex;
    align-items: center;
    justify-content: space-between;
  }
}

.brand {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  text-decoration: none;

  &__mark {
    width: 32px;
    height: 32px;
    border-radius: 10px;
    background: #4f46e5;
    color: #fff;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 16px;
    font-weight: 700;
    box-shadow: 0 2px 8px rgba(79, 70, 229, 0.25);
  }

  &__name {
    font-size: 18px;
    font-weight: 700;
    color: #131b2e;
    letter-spacing: -0.02em;
  }
}

.back-link {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  border-radius: 10px;
  border: 1px solid #d5d7e6;
  background: #ffffff;
  color: #464555;
  font-size: 13px;
  text-decoration: none;
  transition: all 0.2s ease;

  &:hover {
    color: #3525cd;
    border-color: rgba(79, 70, 229, 0.4);
    background: #f2f3ff;
  }
}

/* 主体居中分栏卡片 */
.login-main {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
}

.login-card {
  width: 100%;
  max-width: 960px;
  background: #ffffff;
  border: 1px solid #d5d7e6;
  border-radius: 16px;
  overflow: hidden;
  display: grid;
  grid-template-columns: 1fr 1fr;
  box-shadow: 0 12px 40px rgba(19, 27, 46, 0.06);
  animation: fadeUp 0.45s cubic-bezier(0.16, 1, 0.3, 1);
}

@keyframes fadeUp {
  from {
    opacity: 0;
    transform: translateY(14px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 左侧品牌区 */
.brand-panel {
  background: #f2f3ff;
  border-right: 1px solid #e1e3f0;
  padding: 36px 40px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  gap: 28px;
}

.illustration-box {
  width: 100%;
  height: 186px;
  border-radius: 12px;
  overflow: hidden;
  border: 1px solid #d9dcef;
  background: #ffffff;
  margin-bottom: 24px;
}

.iso-svg {
  width: 100%;
  height: 100%;
  display: block;
}

.console-badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 4px 10px;
  border-radius: 999px;
  background: #e2dfff;
  color: #3323cc;
  font-size: 12px;
  font-weight: 500;
  font-family: 'JetBrains Mono', ui-monospace, SFMono-Regular, monospace;
  margin-bottom: 14px;

  &__dot {
    width: 6px;
    height: 6px;
    border-radius: 50%;
    background: #3525cd;
  }
}

.brand-panel__title {
  margin: 0 0 10px;
  font-size: 26px;
  line-height: 1.3;
  font-weight: 700;
  letter-spacing: -0.02em;
  color: #131b2e;
}

.brand-panel__desc {
  margin: 0;
  font-size: 14px;
  line-height: 1.65;
  color: #464555;
}

.capability-row {
  padding-top: 20px;
  border-top: 1px solid rgba(199, 196, 216, 0.7);
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.capability-pill {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  border-radius: 10px;
  background: #ffffff;
  border: 1px solid #d5d7e6;
  font-size: 12px;
  font-weight: 500;
  color: #131b2e;

  &__icon {
    color: #3525cd;
    font-size: 14px;
  }
}

/* 右侧表单区 */
.form-panel {
  padding: 48px 44px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  background: #ffffff;

  &__header {
    margin-bottom: 28px;
  }

  &__title {
    margin: 0 0 6px;
    font-size: 22px;
    font-weight: 700;
    color: #131b2e;
    letter-spacing: -0.01em;
  }

  &__subtitle {
    margin: 0;
    font-size: 14px;
    color: #64748b;
  }
}

.login-form {
  :deep(.el-form-item) {
    margin-bottom: 20px;
  }

  :deep(.el-form-item__label) {
    padding-bottom: 6px;
    font-size: 13px;
    font-weight: 500;
    color: #131b2e;
    line-height: 1.4;
  }

  :deep(.el-input__wrapper) {
    border-radius: 10px;
    background: #ffffff;
    box-shadow: 0 0 0 1px #c7c4d8 inset;
    padding: 4px 12px;
    transition: box-shadow 0.2s ease, background-color 0.2s ease;

    &:hover {
      box-shadow: 0 0 0 1px #9896ad inset;
    }

    &.is-focus {
      box-shadow: 0 0 0 1.5px #4f46e5 inset, 0 0 0 4px rgba(79, 70, 229, 0.12);
    }
  }

  :deep(.el-input__inner) {
    height: 40px;
    font-size: 14px;
    color: #131b2e;
  }

  :deep(.el-input__prefix-inner) {
    color: #64748b;
  }
}

.form-options {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 18px;

  :deep(.el-checkbox__label) {
    font-size: 13px;
    color: #464555;
  }

  :deep(.el-checkbox__input.is-checked .el-checkbox__inner) {
    background-color: #4f46e5;
    border-color: #4f46e5;
  }
}

.submit-btn {
  width: 100%;
  height: 44px;
  border: none;
  border-radius: 10px;
  background: #4f46e5;
  font-size: 14px;
  font-weight: 600;
  letter-spacing: 0.04em;
  transition: background-color 0.2s ease, transform 0.15s ease, box-shadow 0.2s ease;

  &:hover {
    background: #3525cd;
    box-shadow: 0 6px 18px rgba(79, 70, 229, 0.25);
  }

  &:active {
    transform: scale(0.99);
  }
}

.form-feedback {
  min-height: 24px;
  margin-top: 12px;
  display: flex;
  align-items: center;
}

.error-hint {
  margin: 0;
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #ba1a1a;
}

/* 底部页脚 */
.login-footer {
  padding: 20px 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  font-size: 12px;
  color: #64748b;
  flex-wrap: wrap;
}

.footer-dot {
  color: #cbd5e1;
}

/* 移动端适配 */
@media (max-width: 860px) {
  .login-card {
    grid-template-columns: 1fr;
    max-width: 460px;
  }

  .brand-panel {
    border-right: none;
    border-bottom: 1px solid #e1e3f0;
    padding: 28px 24px;
  }

  .illustration-box {
    height: 150px;
  }

  .form-panel {
    padding: 32px 24px;
  }
}
</style>
