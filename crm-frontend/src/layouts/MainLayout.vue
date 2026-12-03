<template>
  <div class="shell">
    <aside class="sidebar">
      <div class="brand">
        <div class="brand-seal">客</div>
        <div class="brand-text">
          <div class="brand-name">客户管理中枢</div>
          <div class="brand-sub">CUSTOMER OPERATIONS</div>
        </div>
      </div>

      <nav class="nav-wrap">
        <div v-for="group in visibleGroups" :key="group.label" class="nav-group">
          <div class="nav-label">{{ group.label }}</div>
          <router-link
            v-for="item in group.items"
            :key="item.path"
            :to="item.path"
            class="nav-item"
            :class="{ active: isActive(item.path) }"
          >
            <el-icon class="nav-icon"><component :is="item.icon" /></el-icon>
            <span class="nav-name">{{ item.name }}</span>
            <span class="nav-en">{{ item.en }}</span>
          </router-link>
        </div>
      </nav>

      <div class="sidebar-foot">
        <div class="sidebar-quote">
          <span class="quote-mark">「</span>
          以客户为轴，让每一次<br />跟进都有迹可循
          <span class="quote-mark">」</span>
        </div>
        <div class="user-block">
          <AvatarName :name="auth.displayName" />
          <div class="user-meta">
            <div class="user-name">{{ auth.displayName }}</div>
            <div class="user-role">{{ auth.roleName }}</div>
          </div>
          <el-tooltip content="退出登录" placement="top">
            <button class="logout-btn" @click="handleLogout">
              <el-icon><SwitchButton /></el-icon>
            </button>
          </el-tooltip>
        </div>
      </div>
    </aside>

    <div class="main">
      <header class="topbar">
        <div class="topbar-left">
          <span class="crumb-index">CRM / {{ String(pageIndex).padStart(2, '0') }}</span>
          <span class="crumb-rule"></span>
          <span class="crumb-title">{{ route.meta.title }}</span>
        </div>
        <div class="topbar-right">
          <span class="today">{{ todayLabel() }}</span>
          <span class="topbar-rule"></span>
          <div class="mini-user">
            <AvatarName :name="auth.displayName" size="sm" />
            <span>{{ auth.roleName }}</span>
          </div>
        </div>
      </header>

      <main class="content">
        <router-view v-slot="{ Component }">
          <transition name="page" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import {
  Odometer,
  User,
  TrendCharts,
  Promotion,
  Service,
  PieChart,
  Lock,
  Collection
} from '@element-plus/icons-vue'
import AvatarName from '@/components/AvatarName.vue'
import { useAuthStore } from '@/stores/auth'
import { todayLabel } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const groups = [
  {
    label: '概览',
    items: [{ path: '/dashboard', name: '工作台', en: 'Overview', icon: Odometer, perm: 'report:view' }]
  },
  {
    label: '业务',
    items: [
      { path: '/customers', name: '客户管理', en: 'Customers', icon: User, perm: 'customer:view' },
      { path: '/marketing/opportunities', name: '营销机会', en: 'Pipeline', icon: TrendCharts, perm: 'marketing:view' },
      { path: '/marketing/clues', name: '销售线索', en: 'Leads', icon: Promotion, perm: 'marketing:view' },
      { path: '/services', name: '服务工单', en: 'Service', icon: Service, perm: 'service:view' }
    ]
  },
  {
    label: '分析',
    items: [{ path: '/reports', name: '统计报表', en: 'Analytics', icon: PieChart, perm: 'report:view' }]
  },
  {
    label: '系统设置',
    items: [
      { path: '/system/users', name: '用户管理', en: 'Users', icon: Lock, perm: 'system:user' },
      { path: '/system/roles', name: '角色权限', en: 'Roles', icon: Lock, perm: 'system:role' },
      { path: '/system/dicts', name: '数据字典', en: 'Dictionary', icon: Collection, perm: 'system:dict' }
    ]
  }
]

const visibleGroups = computed(() =>
  groups
    .map((group) => ({ ...group, items: group.items.filter((item) => auth.hasPerm(item.perm)) }))
    .filter((group) => group.items.length)
)

const flatItems = computed(() => visibleGroups.value.flatMap((group) => group.items))
const pageIndex = computed(() => Math.max(1, flatItems.value.findIndex((i) => i.path === route.path) + 1))

const isActive = (path) => route.path === path

const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('退出后需要重新登录，是否继续？', '退出登录', {
      confirmButtonText: '退出',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }
  await auth.logout()
  router.push('/login')
}
</script>

<style scoped>
.shell {
  display: flex;
  height: 100vh;
  overflow: hidden;
}

.sidebar {
  width: 240px;
  flex: none;
  display: flex;
  flex-direction: column;
  background:
    radial-gradient(120% 60% at 0% 0%, rgba(179, 58, 36, 0.14), transparent 60%),
    linear-gradient(180deg, #1c1915 0%, #141210 100%);
  color: var(--paper);
  position: relative;
  z-index: 2;
}

.sidebar::after {
  content: "";
  position: absolute;
  inset: 0;
  pointer-events: none;
  opacity: 0.25;
  background-image: linear-gradient(rgba(251, 248, 241, 0.035) 1px, transparent 1px);
  background-size: 100% 38px;
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 26px 22px 22px;
  border-bottom: 1px solid rgba(251, 248, 241, 0.09);
  position: relative;
  z-index: 1;
}

.brand-seal {
  width: 42px;
  height: 42px;
  flex: none;
  display: grid;
  place-items: center;
  background: var(--cinnabar);
  color: var(--paper-light);
  font-family: var(--font-serif);
  font-size: 24px;
  line-height: 1;
  box-shadow: inset 0 0 0 1px rgba(251, 248, 241, 0.35), 3px 3px 0 rgba(0, 0, 0, 0.22);
}

.brand-name {
  font-family: var(--font-serif);
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 0.14em;
  white-space: nowrap;
}

.brand-sub {
  font-family: var(--font-mono);
  font-size: 8px;
  letter-spacing: 0.18em;
  color: rgba(251, 248, 241, 0.34);
  margin-top: 5px;
  white-space: nowrap;
}

.nav-wrap {
  flex: 1;
  overflow-y: auto;
  padding: 14px 12px 20px;
  position: relative;
  z-index: 1;
}

.nav-wrap::-webkit-scrollbar-thumb {
  background: rgba(251, 248, 241, 0.14);
  border-color: transparent;
}

.nav-label {
  font-family: var(--font-mono);
  font-size: 9px;
  letter-spacing: 0.24em;
  color: rgba(251, 248, 241, 0.3);
  padding: 16px 12px 7px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  margin-bottom: 1px;
  color: rgba(251, 248, 241, 0.6);
  font-size: 13px;
  letter-spacing: 0.07em;
  position: relative;
  transition: color 0.18s ease, background 0.18s ease;
}

.nav-item:hover {
  color: var(--paper);
  background: rgba(251, 248, 241, 0.045);
}

.nav-item.active {
  color: var(--paper);
  background: rgba(251, 248, 241, 0.075);
}

.nav-item.active::before {
  content: "";
  position: absolute;
  left: 0;
  top: 50%;
  width: 2px;
  height: 17px;
  transform: translateY(-50%);
  background: var(--cinnabar-soft);
}

.nav-icon {
  font-size: 15px;
  opacity: 0.82;
}

.nav-name {
  white-space: nowrap;
}

.nav-en {
  margin-left: auto;
  font-family: var(--font-mono);
  font-size: 8px;
  letter-spacing: 0.1em;
  text-transform: uppercase;
  color: rgba(251, 248, 241, 0.25);
}

.nav-item.active .nav-en {
  color: rgba(251, 248, 241, 0.45);
}

.sidebar-foot {
  position: relative;
  z-index: 1;
  border-top: 1px solid rgba(251, 248, 241, 0.09);
  padding: 18px 18px 18px;
}

.sidebar-quote {
  font-family: var(--font-serif);
  font-size: 11px;
  line-height: 1.95;
  letter-spacing: 0.08em;
  color: rgba(251, 248, 241, 0.34);
  margin-bottom: 16px;
}

.quote-mark {
  color: var(--cinnabar-soft);
  opacity: 0.7;
}

.user-block {
  display: flex;
  align-items: center;
  gap: 10px;
}

.user-meta {
  min-width: 0;
  flex: 1;
}

.user-name {
  font-size: 12.5px;
  letter-spacing: 0.08em;
  color: rgba(251, 248, 241, 0.9);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.user-role {
  font-family: var(--font-mono);
  font-size: 8.5px;
  letter-spacing: 0.14em;
  color: rgba(251, 248, 241, 0.36);
  margin-top: 2px;
}

.logout-btn {
  border: 1px solid rgba(251, 248, 241, 0.14);
  background: transparent;
  color: rgba(251, 248, 241, 0.55);
  width: 28px;
  height: 28px;
  display: grid;
  place-items: center;
  cursor: pointer;
  transition: all 0.18s ease;
  border-radius: 1px;
}

.logout-btn:hover {
  color: var(--paper);
  border-color: rgba(251, 248, 241, 0.4);
  background: rgba(251, 248, 241, 0.06);
}

.main {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  background-color: var(--paper);
  background-image: linear-gradient(rgba(24, 21, 16, 0.026) 1px, transparent 1px);
  background-size: 100% 38px;
}

.topbar {
  height: 64px;
  flex: none;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 38px;
  border-bottom: 1px solid var(--line-soft);
  background: rgba(242, 237, 226, 0.72);
  backdrop-filter: blur(8px);
  position: relative;
  z-index: 3;
}

.topbar-left {
  display: flex;
  align-items: center;
  gap: 14px;
}

.crumb-index {
  font-family: var(--font-mono);
  font-size: 10px;
  letter-spacing: 0.18em;
  color: var(--ink-4);
}

.crumb-rule {
  width: 22px;
  height: 1px;
  background: var(--cinnabar);
  opacity: 0.7;
}

.crumb-title {
  font-family: var(--font-serif);
  font-size: 15px;
  letter-spacing: 0.12em;
  color: var(--ink);
}

.topbar-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.today {
  font-family: var(--font-mono);
  font-size: 10px;
  letter-spacing: 0.1em;
  color: var(--ink-3);
}

.topbar-rule {
  width: 1px;
  height: 18px;
  background: var(--line);
}

.mini-user {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 11px;
  letter-spacing: 0.08em;
  color: var(--ink-3);
}

.content {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  overflow-x: hidden;
}

@media (max-width: 1180px) {
  .sidebar {
    width: 214px;
  }
  .brand-sub,
  .sidebar-quote,
  .nav-en {
    display: none;
  }
  .topbar {
    padding: 0 22px;
  }
  .today {
    display: none;
  }
}
</style>
