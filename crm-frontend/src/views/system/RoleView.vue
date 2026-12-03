<template>
  <div class="page">
    <PageHead title="角色权限" subtitle="以角色为边界分配访问能力，前端按钮与后端接口同步校验。">
      <template #eyebrow>ROLES · 权限模型</template>
      <template #actions>
        <el-button :disabled="!selectedRole || selectedRole.roleCode === 'ADMIN'" type="primary"
          :loading="saving" @click="save">
          保存权限
        </el-button>
      </template>
    </PageHead>

    <div class="role-layout">
      <section class="role-stack reveal">
        <div class="stack-head">
          <span class="eyebrow">ROLE DIRECTORY · 角色名册</span>
          <span class="mono stack-count">{{ roles.length }}</span>
        </div>
        <button
          v-for="(role, index) in roles"
          :key="role.id"
          class="role-card"
          :class="{ active: selectedId === role.id }"
          @click="selectRole(role)"
        >
          <span class="role-index mono">{{ String(index + 1).padStart(2, '0') }}</span>
          <div class="role-main">
            <div class="role-name-row">
              <span class="role-name">{{ role.roleName }}</span>
              <span class="role-code mono">{{ role.roleCode }}</span>
            </div>
            <p class="role-desc">{{ role.description }}</p>
            <div class="role-foot">
              <span class="mono">{{ role.permissionIds?.length || 0 }} / {{ totalPermissions }} 项权限</span>
              <span class="role-bar">
                <i :style="{ width: `${((role.permissionIds?.length || 0) / Math.max(1, totalPermissions)) * 100}%` }"></i>
              </span>
            </div>
          </div>
          <span class="role-mark serif">{{ role.roleName.slice(0, 1) }}</span>
        </button>
      </section>

      <section class="permission-panel paper-card reveal reveal-1">
        <div v-if="selectedRole" class="permission-head">
          <div>
            <div class="eyebrow">PERMISSION MATRIX</div>
            <h2 class="permission-title">
              {{ selectedRole.roleName }}
              <span class="mono permission-code">{{ selectedRole.roleCode }}</span>
            </h2>
            <p class="permission-desc">
              {{ selectedRole.roleCode === 'ADMIN'
                ? '系统管理员角色固定拥有全部权限，不允许修改。'
                : '勾选后立即生效；后端接口通过权限注解校验，前端按钮按权限隐藏。' }}
            </p>
          </div>
          <div class="permission-count">
            <span class="count-num num">{{ selectedIds.length }}</span>
            <span class="count-label">已授权</span>
          </div>
        </div>

        <div class="permission-groups">
          <div v-for="group in groups" :key="group.module" class="permission-group">
            <div class="group-head">
              <span class="group-name">{{ group.module }}</span>
              <span class="group-count mono">{{ checkedInGroup(group) }} / {{ group.items.length }}</span>
            </div>
            <el-checkbox-group v-model="selectedIds" :disabled="selectedRole?.roleCode === 'ADMIN'">
              <div class="perm-grid">
                <label v-for="perm in group.items" :key="perm.id" class="perm-tile"
                  :class="{ checked: selectedIds.includes(perm.id) }">
                  <el-checkbox :value="perm.id">
                    <span class="perm-name">{{ perm.permName }}</span>
                    <span class="perm-code mono">{{ perm.permCode }}</span>
                  </el-checkbox>
                </label>
              </div>
            </el-checkbox-group>
          </div>
        </div>

        <div class="permission-foot">
          <span class="mono">RBAC · ROLE BASED ACCESS CONTROL</span>
          <span class="faint">权限变更将在下一次请求时生效</span>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import PageHead from '@/components/PageHead.vue'
import { listPermissions, listRoles, updateRolePermissions } from '@/api/system'

const saving = ref(false)
const loading = ref(false)
const roles = ref([])
const groups = ref([])
const selectedId = ref(null)
const selectedIds = ref([])

const selectedRole = computed(() => roles.value.find((r) => r.id === selectedId.value) || null)
const totalPermissions = computed(() => groups.value.reduce((sum, g) => sum + g.items.length, 0))

const checkedInGroup = (group) =>
  group.items.filter((item) => selectedIds.value.includes(item.id)).length

const selectRole = (role) => {
  selectedId.value = role.id
  selectedIds.value = [...(role.permissionIds || [])]
}

const load = async () => {
  loading.value = true
  try {
    const [roleData, permissionData] = await Promise.all([listRoles(), listPermissions()])
    roles.value = roleData || []
    groups.value = permissionData || []
    if (!selectedId.value && roles.value.length) selectRole(roles.value[0])
  } catch (error) {
    ElMessage.error(error.message)
  } finally {
    loading.value = false
  }
}

const save = async () => {
  if (!selectedRole.value) return
  saving.value = true
  try {
    await updateRolePermissions(selectedRole.value.id, [...selectedIds.value])
    selectedRole.value.permissionIds = [...selectedIds.value]
    ElMessage.success('角色权限已更新')
  } catch (error) {
    ElMessage.error(error.message)
  } finally {
    saving.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.role-layout {
  display: grid;
  grid-template-columns: 340px 1fr;
  gap: 18px;
  align-items: start;
}

.role-stack {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.stack-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 2px 2px 8px;
}

.stack-count {
  font-size: 10px;
  color: var(--ink-4);
}

.role-card {
  position: relative;
  display: flex;
  gap: 12px;
  text-align: left;
  padding: 17px 18px;
  border: 1px solid var(--line);
  background: var(--paper-light);
  cursor: pointer;
  overflow: hidden;
  transition: all 0.22s ease;
  box-shadow: var(--shadow);
}

.role-card:hover {
  transform: translateY(-2px);
}

.role-card.active {
  background: var(--ink);
  color: var(--paper);
  border-color: var(--ink);
  box-shadow: 0 12px 28px rgba(24, 21, 16, 0.16);
}

.role-index {
  font-size: 8.5px;
  color: var(--ink-4);
  padding-top: 3px;
}

.role-card.active .role-index {
  color: rgba(251, 248, 241, 0.4);
}

.role-main {
  flex: 1;
  min-width: 0;
}

.role-name-row {
  display: flex;
  align-items: center;
  gap: 9px;
}

.role-name {
  font-family: var(--font-serif);
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 0.06em;
}

.role-code {
  font-size: 8px;
  letter-spacing: 0.1em;
  color: var(--ink-4);
  border: 1px solid var(--line);
  padding: 1px 5px;
}

.role-card.active .role-code {
  color: rgba(251, 248, 241, 0.5);
  border-color: rgba(251, 248, 241, 0.18);
}

.role-desc {
  margin: 7px 0 10px;
  font-size: 10.5px;
  line-height: 1.65;
  color: var(--ink-3);
}

.role-card.active .role-desc {
  color: rgba(251, 248, 241, 0.48);
}

.role-foot {
  display: flex;
  align-items: center;
  gap: 9px;
  font-size: 8.5px;
  color: var(--ink-4);
}

.role-card.active .role-foot {
  color: rgba(251, 248, 241, 0.4);
}

.role-bar {
  flex: 1;
  height: 2px;
  background: rgba(24, 21, 16, 0.08);
}

.role-card.active .role-bar {
  background: rgba(251, 248, 241, 0.15);
}

.role-bar i {
  display: block;
  height: 100%;
  background: var(--cinnabar-soft);
}

.role-mark {
  position: absolute;
  right: 12px;
  bottom: -10px;
  font-size: 56px;
  line-height: 1;
  color: rgba(24, 21, 16, 0.04);
  pointer-events: none;
}

.role-card.active .role-mark {
  color: rgba(251, 248, 241, 0.05);
}

.permission-panel {
  padding: 24px 26px 18px;
}

.permission-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 20px;
  padding-bottom: 18px;
  border-bottom: 1px solid var(--line);
}

.permission-title {
  margin: 8px 0 6px;
  font-family: var(--font-serif);
  font-size: 24px;
  font-weight: 600;
  letter-spacing: 0.07em;
  display: flex;
  align-items: baseline;
  gap: 10px;
}

.permission-code {
  font-size: 9px;
  letter-spacing: 0.12em;
  color: var(--ink-4);
}

.permission-desc {
  margin: 0;
  max-width: 520px;
  font-size: 11px;
  line-height: 1.75;
  color: var(--ink-3);
}

.permission-count {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 6px 16px;
  border-left: 1px solid var(--line);
}

.count-num {
  font-size: 34px;
  color: var(--cinnabar);
  line-height: 1;
}

.count-label {
  font-family: var(--font-mono);
  font-size: 8.5px;
  letter-spacing: 0.14em;
  color: var(--ink-4);
  margin-top: 4px;
}

.permission-groups {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 18px 26px;
  padding-top: 20px;
}

.permission-group {
  min-width: 0;
}

.group-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-bottom: 8px;
  border-bottom: 1px solid var(--line-soft);
  margin-bottom: 9px;
}

.group-name {
  font-family: var(--font-serif);
  font-size: 13px;
  font-weight: 600;
  letter-spacing: 0.08em;
}

.group-count {
  font-size: 9px;
  color: var(--ink-4);
}

.perm-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 6px;
}

.perm-tile {
  border: 1px solid var(--line-soft);
  padding: 7px 9px;
  cursor: pointer;
  transition: all 0.16s ease;
  background: rgba(255, 255, 255, 0.22);
}

.perm-tile:hover {
  border-color: var(--ink-4);
}

.perm-tile.checked {
  border-color: rgba(179, 58, 36, 0.3);
  background: rgba(179, 58, 36, 0.04);
}

.perm-tile :deep(.el-checkbox) {
  width: 100%;
  height: auto;
  align-items: flex-start;
}

.perm-tile :deep(.el-checkbox__label) {
  display: flex;
  flex-direction: column;
  gap: 1px;
  padding-left: 7px;
  white-space: normal;
}

.perm-name {
  font-size: 11px;
  color: var(--ink-2);
  line-height: 1.4;
}

.perm-code {
  font-size: 7.5px;
  color: var(--ink-4);
  letter-spacing: 0.02em;
}

.permission-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 22px;
  padding-top: 12px;
  border-top: 1px solid var(--line-soft);
  font-size: 8.5px;
  letter-spacing: 0.08em;
  color: var(--ink-4);
}

@media (max-width: 1100px) {
  .role-layout {
    grid-template-columns: 1fr;
  }
  .permission-groups,
  .perm-grid {
    grid-template-columns: 1fr;
  }
}
</style>
