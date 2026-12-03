<template>
  <div class="not-found">
    <div class="nf-frame"></div>
    <div class="nf-inner">
      <div class="nf-seal serif">失</div>
      <div class="eyebrow">404 · PAGE NOT FOUND</div>
      <h1 class="nf-title">这一页，<br />没有找到。</h1>
      <p class="nf-desc">你访问的路径可能已被移动或归档。<br />回到工作台，继续处理客户与工单。</p>
      <el-button type="primary" @click="$router.push('/dashboard')">返回工作台</el-button>
    </div>
    <div class="nf-mark">404</div>
  </div>
</template>

<style scoped>
.not-found {
  min-height: 100vh;
  position: relative;
  display: grid;
  place-items: center;
  background-color: var(--paper);
  overflow: hidden;
  background-image: linear-gradient(rgba(24, 21, 16, 0.03) 1px, transparent 1px);
  background-size: 100% 38px;
}

.nf-frame {
  position: absolute;
  inset: 24px;
  border: 1px solid var(--line);
}

.nf-inner {
  position: relative;
  z-index: 1;
  text-align: center;
  padding: 40px;
  animation: rise 0.7s cubic-bezier(0.2, 0.7, 0.2, 1) both;
}

.nf-seal {
  width: 54px;
  height: 54px;
  margin: 0 auto 26px;
  display: grid;
  place-items: center;
  background: var(--cinnabar);
  color: var(--paper-light);
  font-size: 27px;
  box-shadow: inset 0 0 0 1px rgba(251, 248, 241, 0.35);
  animation: sealIn 0.8s 0.15s both;
}

.nf-title {
  margin: 22px 0 16px;
  font-family: var(--font-serif);
  font-size: 52px;
  font-weight: 600;
  line-height: 1.3;
  letter-spacing: 0.08em;
}

.nf-desc {
  margin: 0 0 34px;
  font-size: 12.5px;
  line-height: 2;
  letter-spacing: 0.05em;
  color: var(--ink-3);
}

.nf-mark {
  position: absolute;
  right: -30px;
  bottom: -70px;
  font-family: var(--font-display);
  font-size: 320px;
  line-height: 1;
  color: rgba(24, 21, 16, 0.035);
  pointer-events: none;
}
</style>
