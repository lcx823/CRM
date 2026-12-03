<template>
  <div class="login">
    <section class="stage">
      <div class="stage-frame"></div>
      <div class="stage-top">
        <div class="stage-brand">
          <span class="stage-seal">客</span>
          <span class="stage-code">CRM / 2026</span>
        </div>
        <span class="stage-doc">SJ003303 · 软件工程综合实践</span>
      </div>

      <div class="stage-body">
        <div class="vertical-type">CUSTOMER RELATIONSHIP MANAGEMENT</div>
        <div class="stage-copy">
          <div class="stage-eyebrow">客户管理中枢 · CUSTOMER OPERATIONS</div>
          <h1 class="stage-title">
            <span>让客户关系</span>
            <span>成为可经营的</span>
            <span class="accent">资产。</span>
          </h1>
          <p class="stage-desc">
            客户资料、跟进轨迹、营销机会与服务工单，在一处沉淀。<br />
            以数据看见关系，以流程守住承诺。
          </p>
          <div class="stage-metrics">
            <div class="metric">
              <span class="metric-num">05</span>
              <span class="metric-label">核心业务模块</span>
            </div>
            <div class="metric">
              <span class="metric-num">11</span>
              <span class="metric-label">数据实体</span>
            </div>
            <div class="metric">
              <span class="metric-num">02</span>
              <span class="metric-label">角色协作链路</span>
            </div>
          </div>
        </div>
      </div>

      <div class="stage-foot">
        <span>HANGZHOU · 2026</span>
        <span class="foot-rule"></span>
        <span>VERSION 1.0</span>
      </div>

      <div class="watermark">客</div>
    </section>

    <section class="panel">
      <div class="panel-inner">
        <div class="panel-mark">
          <span class="mark-line"></span>
          <span>WELCOME BACK · 账号登录</span>
        </div>
        <h2 class="panel-title">进入工作台</h2>
        <p class="panel-sub">使用企业分配的账号登录客户管理中枢</p>

        <el-form class="login-form" @submit.prevent="submit">
          <div class="field">
            <label>账号 / ACCOUNT</label>
            <el-input
              v-model="form.username"
              size="large"
              placeholder="请输入账号"
              :prefix-icon="User"
              autocomplete="username"
            />
          </div>
          <div class="field">
            <label>密码 / PASSWORD</label>
            <el-input
              v-model="form.password"
              type="password"
              size="large"
              show-password
              placeholder="请输入密码"
              :prefix-icon="Lock"
              autocomplete="current-password"
              @keyup.enter="submit"
            />
          </div>

          <div class="form-row">
            <span class="form-hint">登录状态将保持 12 小时</span>
            <span class="form-hint mono">JWT · SECURED</span>
          </div>

          <el-button type="primary" size="large" class="submit-btn" :loading="loading" @click="submit">
            进入系统
            <el-icon class="submit-arrow"><Right /></el-icon>
          </el-button>
        </el-form>

        <div class="demo">
          <div class="demo-head">
            <span>演示账号</span>
            <span class="mono">PASSWORD · 123456</span>
          </div>
          <div class="demo-list">
            <button v-for="account in demoAccounts" :key="account.username" type="button" @click="fill(account)">
              <span class="demo-role">{{ account.role }}</span>
              <span class="demo-user">{{ account.username }}</span>
            </button>
          </div>
        </div>

        <div class="panel-foot">
          客户资料属企业机密，请勿外传 · 系统已启用操作留痕
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, Right } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const loading = ref(false)
const form = reactive({ username: '', password: '' })

const demoAccounts = [
  { role: '系统管理员', username: 'admin' },
  { role: '销售经理', username: 'manager' },
  { role: '销售人员', username: 'lij' }
]

const fill = (account) => {
  form.username = account.username
  form.password = '123456'
}

const submit = async () => {
  if (!form.username || !form.password) {
    ElMessage.warning('请输入账号与密码')
    return
  }
  loading.value = true
  try {
    const data = await auth.login({ username: form.username.trim(), password: form.password })
    ElMessage.success(`欢迎回来，${data.user.realName}`)
    router.push(route.query.redirect || '/dashboard')
  } catch (error) {
    ElMessage.error(error.message)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login {
  min-height: 100vh;
  display: grid;
  grid-template-columns: 1.25fr 1fr;
  background: var(--paper);
}

.stage {
  position: relative;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  padding: 34px 46px 30px;
  color: var(--paper);
  background:
    radial-gradient(90% 65% at 15% 5%, rgba(179, 58, 36, 0.2), transparent 62%),
    radial-gradient(70% 50% at 100% 100%, rgba(169, 134, 82, 0.12), transparent 60%),
    linear-gradient(155deg, #1d1a15 0%, #12100d 78%);
}

.stage::before {
  content: "";
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(rgba(251, 248, 241, 0.04) 1px, transparent 1px),
    linear-gradient(90deg, rgba(251, 248, 241, 0.025) 1px, transparent 1px);
  background-size: 100% 44px, 44px 100%;
  pointer-events: none;
}

.stage-frame {
  position: absolute;
  inset: 18px;
  border: 1px solid rgba(251, 248, 241, 0.09);
  pointer-events: none;
}

.stage-top {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
}

.stage-brand {
  display: flex;
  align-items: center;
  gap: 12px;
}

.stage-seal {
  width: 38px;
  height: 38px;
  display: grid;
  place-items: center;
  background: var(--cinnabar);
  color: var(--paper-light);
  font-family: var(--font-serif);
  font-size: 21px;
  box-shadow: inset 0 0 0 1px rgba(251, 248, 241, 0.35);
}

.stage-code {
  font-family: var(--font-mono);
  font-size: 10px;
  letter-spacing: 0.24em;
  color: rgba(251, 248, 241, 0.52);
}

.stage-doc {
  font-family: var(--font-mono);
  font-size: 9px;
  letter-spacing: 0.16em;
  color: rgba(251, 248, 241, 0.32);
}

.stage-body {
  position: relative;
  z-index: 1;
  flex: 1;
  display: flex;
  align-items: center;
  padding: 30px 0;
}

.vertical-type {
  position: absolute;
  right: -14px;
  top: 50%;
  transform: translateY(-50%) rotate(90deg);
  transform-origin: center;
  font-family: var(--font-mono);
  font-size: 9px;
  letter-spacing: 0.42em;
  color: rgba(251, 248, 241, 0.2);
  white-space: nowrap;
}

.stage-copy {
  max-width: 560px;
  animation: rise 0.8s cubic-bezier(0.2, 0.7, 0.2, 1) both;
}

.stage-eyebrow {
  font-family: var(--font-mono);
  font-size: 10px;
  letter-spacing: 0.26em;
  color: var(--cinnabar-soft);
  margin-bottom: 26px;
}

.stage-title {
  font-family: var(--font-serif);
  font-size: clamp(44px, 5vw, 72px);
  font-weight: 600;
  line-height: 1.22;
  letter-spacing: 0.05em;
  margin: 0;
}

.stage-title span {
  display: block;
}

.stage-title .accent {
  color: var(--cinnabar-soft);
  font-style: italic;
  font-family: var(--font-display);
  letter-spacing: 0.02em;
}

.stage-desc {
  margin: 30px 0 0;
  font-size: 13.5px;
  line-height: 2.05;
  letter-spacing: 0.06em;
  color: rgba(251, 248, 241, 0.52);
}

.stage-metrics {
  display: flex;
  gap: 44px;
  margin-top: 46px;
  padding-top: 26px;
  border-top: 1px solid rgba(251, 248, 241, 0.12);
}

.metric {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.metric-num {
  font-family: var(--font-display);
  font-size: 34px;
  line-height: 1;
  color: var(--paper);
}

.metric-label {
  font-family: var(--font-mono);
  font-size: 9px;
  letter-spacing: 0.16em;
  color: rgba(251, 248, 241, 0.38);
}

.stage-foot {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  gap: 14px;
  font-family: var(--font-mono);
  font-size: 9px;
  letter-spacing: 0.2em;
  color: rgba(251, 248, 241, 0.3);
}

.foot-rule {
  width: 40px;
  height: 1px;
  background: rgba(251, 248, 241, 0.18);
}

.watermark {
  position: absolute;
  right: -34px;
  bottom: -58px;
  font-family: var(--font-serif);
  font-size: 300px;
  line-height: 1;
  color: rgba(251, 248, 241, 0.028);
  pointer-events: none;
  user-select: none;
}

.panel {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 48px;
  position: relative;
}

.panel::before {
  content: "";
  position: absolute;
  left: 0;
  top: 12%;
  bottom: 12%;
  width: 1px;
  background: linear-gradient(transparent, var(--line), transparent);
}

.panel-inner {
  width: 100%;
  max-width: 392px;
  animation: rise 0.7s 0.12s cubic-bezier(0.2, 0.7, 0.2, 1) both;
}

.panel-mark {
  display: flex;
  align-items: center;
  gap: 12px;
  font-family: var(--font-mono);
  font-size: 9.5px;
  letter-spacing: 0.22em;
  color: var(--ink-3);
}

.mark-line {
  width: 28px;
  height: 1px;
  background: var(--cinnabar);
}

.panel-title {
  font-family: var(--font-serif);
  font-size: 36px;
  font-weight: 600;
  letter-spacing: 0.08em;
  margin: 26px 0 8px;
}

.panel-sub {
  margin: 0 0 38px;
  font-size: 12.5px;
  color: var(--ink-3);
  letter-spacing: 0.04em;
}

.field {
  margin-bottom: 22px;
}

.field label {
  display: block;
  font-family: var(--font-mono);
  font-size: 9.5px;
  letter-spacing: 0.18em;
  color: var(--ink-3);
  margin-bottom: 8px;
}

.field :deep(.el-input__wrapper) {
  padding: 2px 14px;
  background: rgba(255, 255, 255, 0.4);
}

.field :deep(.el-input__inner) {
  height: 42px;
  font-size: 14px;
  letter-spacing: 0.05em;
}

.form-row {
  display: flex;
  justify-content: space-between;
  margin: -4px 0 26px;
}

.form-hint {
  font-size: 10px;
  letter-spacing: 0.06em;
  color: var(--ink-4);
}

.submit-btn {
  width: 100%;
  height: 50px;
  font-size: 14px;
  letter-spacing: 0.24em;
  display: flex;
  gap: 10px;
}

.submit-arrow {
  transition: transform 0.2s ease;
}

.submit-btn:hover .submit-arrow {
  transform: translateX(4px);
}

.demo {
  margin-top: 42px;
  padding-top: 20px;
  border-top: 1px solid var(--line-soft);
}

.demo-head {
  display: flex;
  justify-content: space-between;
  font-size: 10px;
  letter-spacing: 0.12em;
  color: var(--ink-3);
  margin-bottom: 12px;
}

.demo-head .mono {
  font-size: 9px;
  color: var(--ink-4);
}

.demo-list {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 8px;
}

.demo-list button {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 4px;
  padding: 10px 12px;
  border: 1px solid var(--line);
  background: transparent;
  color: var(--ink-2);
  cursor: pointer;
  text-align: left;
  transition: all 0.18s ease;
  border-radius: 1px;
}

.demo-list button:hover {
  border-color: var(--cinnabar);
  background: rgba(179, 58, 36, 0.04);
  transform: translateY(-1px);
}

.demo-role {
  font-size: 11px;
  letter-spacing: 0.04em;
}

.demo-user {
  font-family: var(--font-mono);
  font-size: 9.5px;
  color: var(--ink-4);
}

.panel-foot {
  margin-top: 38px;
  font-size: 10px;
  letter-spacing: 0.06em;
  color: var(--ink-4);
  text-align: center;
}

@media (max-width: 980px) {
  .login {
    grid-template-columns: 1fr;
  }
  .stage {
    min-height: 320px;
    padding: 24px 28px;
  }
  .stage-title {
    font-size: 38px;
  }
  .stage-desc,
  .stage-metrics,
  .vertical-type,
  .watermark {
    display: none;
  }
  .stage-body {
    padding: 26px 0 10px;
  }
  .stage-copy {
    max-width: none;
  }
  .panel {
    padding: 36px 24px 48px;
  }
  .panel::before {
    display: none;
  }
}
</style>
