<script lang='ts' setup>
import {computed, onMounted, reactive, ref} from 'vue'
import {useStore} from '@/stores'
import {useRouter} from 'vue-router'
import {getDashboardStats} from '@/api/Dashboard'
import {getArticle} from '@/api/Article'
import {queryManyUser} from '@/api/User'
import {queryManyTag} from '@/api/Tag'

const store = useStore()
const router = useRouter()

const state = reactive({
  articleCount: 0,
  userCount: 0,
  tagCount: 0,
  viewCount: 0,
  likeCount: 0,
  topTags: [] as Array<{ name: string; count: number }>,
  weeklyTrend: [] as Array<{ date: string; label: string; count: number }>,
  recentArticles: [] as any[],
  isAggregated: false,
  loading: true,
  refreshing: false,
})

const greeting = ref('')
const currentDateText = ref('')

function setGreeting() {
  const now = new Date()
  const hour = now.getHours()
  if (hour < 6) greeting.value = '夜深了'
  else if (hour < 9) greeting.value = '早上好'
  else if (hour < 12) greeting.value = '上午好'
  else if (hour < 14) greeting.value = '中午好'
  else if (hour < 18) greeting.value = '下午好'
  else greeting.value = '晚上好'
  currentDateText.value = now.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric',
    weekday: 'long',
  })
}

const displayName = computed(() =>
  (store.userInfo as any)?.user?.nickName ||
  (store.userInfo as any)?.user?.userName ||
  '管理员'
)

const recentArticles = computed(() => state.recentArticles.slice(0, 6))

const trendMax = computed(() => {
  const m = Math.max(...state.weeklyTrend.map((p) => Number(p.count) || 0), 0)
  return m > 0 ? m : 1
})

const tagStats = computed(() => {
  const sorted = state.topTags.slice(0, 5)
  const max = sorted.length > 0 ? Math.max(sorted[0].count, 1) : 1
  return sorted.map((item, idx) => ({
    name: item.name,
    count: item.count,
    percent: Math.max(8, Math.round((item.count / max) * 100)),
    color: TAG_BAR_COLORS[idx % TAG_BAR_COLORS.length],
  }))
})

const TAG_BAR_COLORS = [
  'linear-gradient(90deg, #6366f1, #8b5cf6)',
  'linear-gradient(90deg, #0ea5e9, #38bdf8)',
  'linear-gradient(90deg, #10b981, #34d399)',
  'linear-gradient(90deg, #f59e0b, #fbbf24)',
  'linear-gradient(90deg, #ec4899, #f472b6)',
]

const TAG_PILL_STYLES = [
  { bg: '#eef2ff', color: '#4f46e5' },
  { bg: '#ecfeff', color: '#0891b2' },
  { bg: '#ecfdf5', color: '#059669' },
  { bg: '#fffbeb', color: '#d97706' },
  { bg: '#fdf2f8', color: '#db2777' },
]

function getTagStyle(tag: string) {
  let hash = 0
  for (let i = 0; i < tag.length; i++) {
    hash = (hash + tag.charCodeAt(i)) % TAG_PILL_STYLES.length
  }
  const s = TAG_PILL_STYLES[hash]
  return { backgroundColor: s.bg, color: s.color }
}

const quickLinks = [
  { title: '文章管理', desc: '发布、编辑与批量导入', path: '/article', icon: 'Document', bg: '#eef2ff', color: '#4f46e5' },
  { title: '标签管理', desc: '维护文章分类与归档', path: '/tag', icon: 'CollectionTag', bg: '#fffbeb', color: '#d97706' },
  { title: '用户管理', desc: '账号维护与角色分配', path: '/user', icon: 'UserFilled', bg: '#ecfdf5', color: '#059669' },
  { title: '角色权限', desc: '配置菜单与操作权限', path: '/role', icon: 'Lock', bg: '#fdf2f8', color: '#db2777' },
]

async function fetchStats(isRefresh = false) {
  if (isRefresh) state.refreshing = true
  else state.loading = true
  try {
    // 优先调用后端全量聚合统计接口
    try {
      const agg = await getDashboardStats()
      if (agg?.code === 200 && agg.result) {
        const r = agg.result
        state.articleCount = Number(r.articleCount) || 0
        state.userCount = Number(r.userCount) || 0
        state.tagCount = Number(r.tagCount) || 0
        state.viewCount = Number(r.totalViews) || 0
        state.likeCount = Number(r.totalLikes) || 0
        state.topTags = Array.isArray(r.topTags) ? r.topTags : []
        state.weeklyTrend = Array.isArray(r.weeklyTrend) ? r.weeklyTrend : []
        state.recentArticles = Array.isArray(r.recentArticles) ? r.recentArticles : []
        state.isAggregated = true
        return
      }
    } catch {
      // 旧后端未部署聚合接口时回退为前端并发拉取
    }

    state.isAggregated = false
    const [articleSettled, userSettled, tagSettled] = await Promise.allSettled([
      getArticle(1, 20),
      queryManyUser(1, 1),
      queryManyTag(0, 0),
    ])

    if (articleSettled.status === 'fulfilled' && articleSettled.value?.code === 200) {
      const res = articleSettled.value.result
      const list = Array.isArray(res?.list) ? res.list : []
      state.articleCount = res?.total ?? list.length
      state.recentArticles = list
      state.viewCount = list.reduce((sum: number, a: any) => sum + (Number(a.watchNumber) || 0), 0)
      state.likeCount = list.reduce((sum: number, a: any) => sum + (Number(a.likeCount) || 0), 0)
      const counts = new Map<string, number>()
      for (const a of list) {
        const t = (a.tag || '未分类').trim() || '未分类'
        counts.set(t, (counts.get(t) || 0) + 1)
      }
      state.topTags = Array.from(counts.entries())
        .sort((a, b) => b[1] - a[1])
        .slice(0, 5)
        .map(([name, count]) => ({ name, count }))
    }

    if (userSettled.status === 'fulfilled' && userSettled.value?.code === 200) {
      state.userCount = userSettled.value.result?.total ?? 0
    }

    if (tagSettled.status === 'fulfilled' && tagSettled.value?.code === 200) {
      const list = tagSettled.value.result
      state.tagCount = Array.isArray(list) ? list.length : 0
    }
  } finally {
    state.loading = false
    state.refreshing = false
  }
}

function goTo(path: string) {
  router.push(path)
}

function cleanTitle(name: string) {
  if (!name) return '未命名文章'
  return name.replace(/\.md$/i, '')
}

function formatDate(dateStr: string) {
  if (!dateStr) return '-'
  const d = new Date(dateStr)
  if (Number.isNaN(d.getTime())) return '-'
  const diffDays = Math.floor((Date.now() - d.getTime()) / 86400000)
  if (diffDays === 0) return '今天'
  if (diffDays === 1) return '昨天'
  if (diffDays > 1 && diffDays < 7) return `${diffDays} 天前`
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}

onMounted(() => {
  setGreeting()
  fetchStats()
})
</script>

<template>
  <div class="dashboard">
    <!-- 顶部欢迎横幅 -->
    <section class="hero-card">
      <div class="hero-orb hero-orb-1" />
      <div class="hero-orb hero-orb-2" />
      <div class="hero-inner">
        <div class="hero-left">
          <div class="hero-date">{{ currentDateText }}</div>
          <h1 class="hero-title">{{ greeting }}，{{ displayName }}</h1>
          <p class="hero-subtitle">
            当前共管理 <strong>{{ state.articleCount }}</strong> 篇文章、
            <strong>{{ state.tagCount }}</strong> 个标签与
            <strong>{{ state.userCount }}</strong> 位用户。
          </p>
        </div>
        <div class="hero-actions">
          <button class="hero-btn hero-btn-primary" type="button" @click="goTo('/article')">
            <el-icon :size="15"><Plus /></el-icon>
            <span>管理文章</span>
          </button>
          <button class="hero-btn hero-btn-ghost" type="button" :disabled="state.refreshing" @click="fetchStats(true)">
            <el-icon :size="15" :class="{ 'is-spinning': state.refreshing }"><Refresh /></el-icon>
            <span>{{ state.refreshing ? '刷新中' : '刷新数据' }}</span>
          </button>
        </div>
      </div>
    </section>

    <!-- 核心指标卡 -->
    <section class="kpi-grid" v-loading="state.loading">
      <div class="kpi-card kpi-blue" @click="goTo('/article')">
        <div class="kpi-top">
          <span class="kpi-label">文章总数</span>
          <div class="kpi-icon"><el-icon :size="20"><Document /></el-icon></div>
        </div>
        <div class="kpi-value">{{ state.articleCount.toLocaleString() }}</div>
        <div class="kpi-foot">
          <span>点击进入文章管理</span>
          <el-icon :size="13"><ArrowRight /></el-icon>
        </div>
      </div>

      <div class="kpi-card kpi-green" @click="goTo('/user')">
        <div class="kpi-top">
          <span class="kpi-label">注册用户</span>
          <div class="kpi-icon"><el-icon :size="20"><UserFilled /></el-icon></div>
        </div>
        <div class="kpi-value">{{ state.userCount.toLocaleString() }}</div>
        <div class="kpi-foot">
          <span>查看账号与角色</span>
          <el-icon :size="13"><ArrowRight /></el-icon>
        </div>
      </div>

      <div class="kpi-card kpi-amber" @click="goTo('/tag')">
        <div class="kpi-top">
          <span class="kpi-label">标签总数</span>
          <div class="kpi-icon"><el-icon :size="20"><CollectionTag /></el-icon></div>
        </div>
        <div class="kpi-value">{{ state.tagCount.toLocaleString() }}</div>
        <div class="kpi-foot">
          <span>维护分类体系</span>
          <el-icon :size="13"><ArrowRight /></el-icon>
        </div>
      </div>

      <div class="kpi-card kpi-rose" @click="goTo('/article')">
        <div class="kpi-top">
          <span class="kpi-label">{{ state.isAggregated ? '累计阅读' : '近期阅读' }}</span>
          <div class="kpi-icon"><el-icon :size="20"><View /></el-icon></div>
        </div>
        <div class="kpi-value">{{ state.viewCount.toLocaleString() }}</div>
        <div class="kpi-foot">
          <span>{{ state.isAggregated ? '全站累计获赞' : '近期样本获赞' }} {{ state.likeCount }}</span>
        </div>
      </div>
    </section>

    <!-- 主内容双栏 -->
    <section class="content-grid">
      <!-- 最近文章 -->
      <div class="panel">
        <div class="panel-header">
          <div>
            <h2 class="panel-title">最近文章</h2>
            <p class="panel-desc">按最新顺序展示近期发布的内容</p>
          </div>
          <el-button text type="primary" @click="goTo('/article')">
            全部文章
            <el-icon class="ml-1" :size="14"><ArrowRight /></el-icon>
          </el-button>
        </div>

        <div v-if="state.loading" class="panel-skeleton">
          <el-skeleton :rows="5" animated />
        </div>

        <div v-else-if="recentArticles.length > 0" class="article-list">
          <div
            v-for="item in recentArticles"
            :key="item.id"
            class="article-row"
            @click="goTo('/article')"
          >
            <div class="article-avatar">{{ cleanTitle(item.name).slice(0, 1).toUpperCase() }}</div>
            <div class="article-main">
              <div class="article-title" :title="item.name">{{ cleanTitle(item.name) }}</div>
              <div class="article-meta">
                <span
                  v-if="item.tag"
                  class="tag-pill"
                  :style="getTagStyle(item.tag)"
                >{{ item.tag }}</span>
                <span v-else class="tag-pill tag-pill-muted">未分类</span>
                <span class="meta-dot">·</span>
                <span class="meta-time">{{ formatDate(item.createdAt) }}</span>
              </div>
            </div>
            <div class="article-metrics">
              <span class="metric" title="阅读量">
                <el-icon :size="14"><View /></el-icon>
                {{ item.watchNumber || 0 }}
              </span>
              <span class="metric" title="点赞数">
                <el-icon :size="14"><Star /></el-icon>
                {{ item.likeCount || 0 }}
              </span>
            </div>
          </div>
        </div>

        <el-empty v-else description="暂无文章数据，去发布第一篇吧" :image-size="90">
          <el-button type="primary" @click="goTo('/article')">前往文章管理</el-button>
        </el-empty>
      </div>

      <!-- 右侧栏：近 7 天发文趋势 + 标签分布 + 快捷入口 -->
      <div class="side-stack">
        <div v-if="state.weeklyTrend.length > 0" class="panel">
          <div class="panel-header">
            <div>
              <h2 class="panel-title">近 7 天发文趋势</h2>
              <p class="panel-desc">每日新增文章数</p>
            </div>
          </div>
          <div class="trend-chart">
            <div v-for="point in state.weeklyTrend" :key="point.date" class="trend-col" :title="`${point.date}: ${point.count} 篇`">
              <span class="trend-num">{{ point.count }}</span>
              <div class="trend-track">
                <div
                  class="trend-bar"
                  :style="{ height: Math.max(point.count > 0 ? 14 : 4, Math.round((point.count / trendMax) * 100)) + '%' }"
                />
              </div>
              <span class="trend-label">{{ point.label }}</span>
            </div>
          </div>
        </div>

        <div class="panel">
          <div class="panel-header">
            <div>
              <h2 class="panel-title">标签分布</h2>
              <p class="panel-desc">{{ state.isAggregated ? '全站文章 Top 5' : '基于近期文章 Top 5' }}</p>
            </div>
            <el-button text type="primary" @click="goTo('/tag')">管理</el-button>
          </div>

          <div v-if="tagStats.length > 0" class="tag-bars">
            <div v-for="t in tagStats" :key="t.name" class="tag-bar-item">
              <div class="tag-bar-label">
                <span class="tag-bar-name">{{ t.name }}</span>
                <span class="tag-bar-count">{{ t.count }} 篇</span>
              </div>
              <div class="tag-bar-track">
                <div class="tag-bar-fill" :style="{ width: t.percent + '%', background: t.color }" />
              </div>
            </div>
          </div>
          <el-empty v-else description="暂无标签统计" :image-size="64" />
        </div>

        <div class="panel">
          <div class="panel-header">
            <div>
              <h2 class="panel-title">快捷入口</h2>
              <p class="panel-desc">高频后台功能直达</p>
            </div>
          </div>
          <div class="quick-grid">
            <button
              v-for="link in quickLinks"
              :key="link.path"
              class="quick-tile"
              type="button"
              @click="goTo(link.path)"
            >
              <div class="quick-icon" :style="{ backgroundColor: link.bg, color: link.color }">
                <el-icon :size="18"><component :is="link.icon" /></el-icon>
              </div>
              <div class="quick-text">
                <span class="quick-title">{{ link.title }}</span>
                <span class="quick-desc">{{ link.desc }}</span>
              </div>
            </button>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<style lang='scss' scoped>
.dashboard {
  max-width: 1320px;
  margin: 0 auto;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* 顶部 Hero 欢迎卡片 */
.hero-card {
  position: relative;
  overflow: hidden;
  border-radius: 18px;
  padding: 28px 32px;
  background: linear-gradient(125deg, #4338ca 0%, #6366f1 48%, #8b5cf6 100%);
  color: #fff;
  box-shadow: 0 12px 32px rgba(79, 70, 229, 0.24);
}

.hero-orb {
  position: absolute;
  border-radius: 50%;
  pointer-events: none;
  background: radial-gradient(circle, rgba(255, 255, 255, 0.22) 0%, rgba(255, 255, 255, 0) 70%);
}

.hero-orb-1 {
  width: 260px;
  height: 260px;
  top: -110px;
  right: 80px;
}

.hero-orb-2 {
  width: 180px;
  height: 180px;
  bottom: -80px;
  right: -30px;
  background: radial-gradient(circle, rgba(244, 114, 182, 0.3) 0%, rgba(244, 114, 182, 0) 70%);
}

.hero-inner {
  position: relative;
  z-index: 1;
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 20px;
  flex-wrap: wrap;
}

.hero-date {
  display: inline-block;
  font-size: 12px;
  font-weight: 500;
  color: #e0e7ff;
  background: rgba(255, 255, 255, 0.14);
  padding: 4px 10px;
  border-radius: 999px;
  margin-bottom: 12px;
}

.hero-title {
  margin: 0 0 6px;
  font-size: 26px;
  font-weight: 700;
  letter-spacing: 0.3px;
}

.hero-subtitle {
  margin: 0;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.86);

  strong {
    color: #fff;
    font-weight: 700;
    margin: 0 2px;
  }
}

.hero-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.hero-btn {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  height: 38px;
  padding: 0 16px;
  border-radius: 10px;
  font-size: 13.5px;
  font-weight: 600;
  cursor: pointer;
  transition: transform 0.15s ease, background-color 0.2s ease, opacity 0.2s ease;

  &:active {
    transform: scale(0.97);
  }

  &:disabled {
    opacity: 0.7;
    cursor: not-allowed;
  }
}

.hero-btn-primary {
  border: none;
  background: #fff;
  color: #4f46e5;
  box-shadow: 0 4px 14px rgba(15, 23, 42, 0.12);

  &:hover {
    background: #eef2ff;
  }
}

.hero-btn-ghost {
  border: 1px solid rgba(255, 255, 255, 0.32);
  background: rgba(255, 255, 255, 0.12);
  color: #fff;
  backdrop-filter: blur(8px);

  &:hover:not(:disabled) {
    background: rgba(255, 255, 255, 0.22);
  }
}

.is-spinning {
  animation: spin 0.9s linear infinite;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

/* KPI 网格 */
.kpi-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.kpi-card {
  position: relative;
  overflow: hidden;
  background: #fff;
  border: 1px solid #e5e7eb;
  border-radius: 16px;
  padding: 20px 22px;
  cursor: pointer;
  box-shadow: 0 1px 3px rgba(15, 23, 42, 0.04);
  transition: transform 0.2s ease, box-shadow 0.2s ease, border-color 0.2s ease;

  &:hover {
    transform: translateY(-3px);
    box-shadow: 0 12px 26px rgba(15, 23, 42, 0.08);
    border-color: #c7d2fe;
  }
}

.kpi-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.kpi-label {
  font-size: 13.5px;
  font-weight: 500;
  color: #64748b;
}

.kpi-icon {
  width: 40px;
  height: 40px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.kpi-value {
  font-size: 30px;
  font-weight: 700;
  line-height: 1.15;
  color: #0f172a;
  letter-spacing: -0.5px;
  font-variant-numeric: tabular-nums;
  margin-bottom: 10px;
}

.kpi-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 12.5px;
  color: #94a3b8;
}

.kpi-blue .kpi-icon { background: #eef2ff; color: #4f46e5; }
.kpi-green .kpi-icon { background: #ecfdf5; color: #059669; }
.kpi-amber .kpi-icon { background: #fffbeb; color: #d97706; }
.kpi-rose .kpi-icon { background: #fff1f2; color: #e11d48; }

/* 主内容双栏 */
.content-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.55fr) minmax(300px, 1fr);
  gap: 20px;
  align-items: start;
}

.side-stack {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.panel {
  background: #fff;
  border: 1px solid #e5e7eb;
  border-radius: 16px;
  padding: 20px 22px;
  box-shadow: 0 1px 3px rgba(15, 23, 42, 0.04);
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 12px;
  margin-bottom: 16px;
}

.panel-title {
  margin: 0;
  font-size: 16px;
  font-weight: 700;
  color: #0f172a;
}

.panel-desc {
  margin: 3px 0 0;
  font-size: 12.5px;
  color: #94a3b8;
}

.panel-skeleton {
  padding: 8px 0;
}

/* 最近文章列表 */
.article-list {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.article-row {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 12px 10px;
  border-radius: 12px;
  cursor: pointer;
  transition: background-color 0.18s ease;

  &:hover {
    background-color: #f8fafc;
  }

  &:not(:last-child) {
    border-bottom: 1px solid #f1f5f9;
  }
}

.article-avatar {
  width: 38px;
  height: 38px;
  border-radius: 10px;
  background: linear-gradient(135deg, #eef2ff 0%, #e0e7ff 100%);
  color: #4f46e5;
  font-weight: 700;
  font-size: 15px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.article-main {
  flex: 1;
  min-width: 0;
}

.article-title {
  font-size: 14px;
  font-weight: 600;
  color: #1e293b;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-bottom: 4px;
}

.article-meta {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: #94a3b8;
}

.tag-pill {
  display: inline-block;
  padding: 1px 8px;
  border-radius: 999px;
  font-size: 11.5px;
  font-weight: 500;
  line-height: 1.5;
}

.tag-pill-muted {
  background: #f1f5f9;
  color: #64748b;
}

.article-metrics {
  display: flex;
  align-items: center;
  gap: 14px;
  flex-shrink: 0;
}

.metric {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 12.5px;
  color: #64748b;
  font-variant-numeric: tabular-nums;
  min-width: 42px;
  justify-content: flex-end;
}

/* 近 7 天发文趋势 */
.trend-chart {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 8px;
  align-items: end;
  padding-top: 4px;
}

.trend-col {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
}

.trend-num {
  font-size: 11.5px;
  font-weight: 600;
  color: #4f46e5;
  font-variant-numeric: tabular-nums;
}

.trend-track {
  width: 100%;
  max-width: 24px;
  height: 84px;
  border-radius: 999px;
  background: #f1f5f9;
  display: flex;
  align-items: flex-end;
  overflow: hidden;
}

.trend-bar {
  width: 100%;
  border-radius: 999px;
  background: linear-gradient(180deg, #6366f1 0%, #8b5cf6 100%);
  transition: height 0.45s cubic-bezier(0.4, 0, 0.2, 1);
}

.trend-label {
  font-size: 11px;
  color: #94a3b8;
  font-variant-numeric: tabular-nums;
}

/* 标签分布条形图 */
.tag-bars {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.tag-bar-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.tag-bar-label {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 13px;
}

.tag-bar-name {
  color: #334155;
  font-weight: 500;
}

.tag-bar-count {
  color: #94a3b8;
  font-size: 12px;
  font-variant-numeric: tabular-nums;
}

.tag-bar-track {
  height: 8px;
  border-radius: 999px;
  background: #f1f5f9;
  overflow: hidden;
}

.tag-bar-fill {
  height: 100%;
  border-radius: 999px;
  transition: width 0.5s cubic-bezier(0.4, 0, 0.2, 1);
}

/* 快捷入口 */
.quick-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 10px;
}

.quick-tile {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 10px;
  padding: 14px;
  border: 1px solid #f1f5f9;
  border-radius: 12px;
  background: #f8fafc;
  text-align: left;
  cursor: pointer;
  transition: transform 0.18s ease, background-color 0.18s ease, border-color 0.18s ease, box-shadow 0.18s ease;

  &:hover {
    background: #fff;
    border-color: #c7d2fe;
    transform: translateY(-2px);
    box-shadow: 0 6px 16px rgba(15, 23, 42, 0.06);
  }
}

.quick-icon {
  width: 34px;
  height: 34px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.quick-text {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.quick-title {
  font-size: 13.5px;
  font-weight: 600;
  color: #1e293b;
}

.quick-desc {
  font-size: 11.5px;
  color: #94a3b8;
  line-height: 1.4;
}

/* 响应式 */
@media (max-width: 1120px) {
  .kpi-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .content-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 600px) {
  .hero-card {
    padding: 22px 20px;
  }

  .hero-title {
    font-size: 22px;
  }

  .kpi-grid {
    grid-template-columns: 1fr;
  }

  .quick-grid {
    grid-template-columns: 1fr;
  }

  .article-metrics {
    display: none;
  }
}
</style>
