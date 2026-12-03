<template>
  <div class="page">
    <PageHead title="用户管理" subtitle="账号、角色与在职状态，构成客户资源归属与权限控制的基础。">
      <template #eyebrow>USERS · 团队与账号</template>
      <template #actions>
        <el-button v-perm="'system:user'" type="primary" @click="openCreate">
          <el-icon><Plus /></el-icon>
          新增用户
        </el-button>
      </template>
    </PageHead>

    <section class="toolbar paper-card reveal">
      <div class="toolbar-inline">
        <el-input v-model="filters.keyword" placeholder="搜索账号、姓名或电话" clearable @keyup.enter="search">
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-select v-model="filters.status" placeholder="全部状态" clearable>
          <el-option label="在职" :value="1" />
          <el-option label="离职 / 停用" :value="0" />
        </el-select>
        <el-button @click="search">查询</el-button>
        <el-button link @click="resetFilters">重置</el-button>
      </div>
      <div class="toolbar-meta mono">{{ total }} ACCOUNTS</div>
    </section>

    <section class="table-card paper-card reveal reveal-1">
      <div class="table-head">
        <div>
          <h3 class="card-title">团队成员</h3>
          <p class="card-desc">离职员工的客户请通过客户管理中的「离职客户转移」完成交接</p>
        </div>
      </div>
      <el-table :data="rows" v-loading="loading" row-key="id">
        <el-table-column label="序号" width="58">
          <template #default="{ $index }">
            <span class="mono index-cell">{{ String((filters.page - 1) * filters.size + $index + 1).padStart(2, '0') }}</span>
          </template>
        </el-table-column>
        <el-table-column label="成员" min-width="200">
          <template #default="{ row }">
            <div class="user-cell">
              <AvatarName :name="row.realName" />
              <div>
                <div class="user-name">{{ row.realName }}</div>
                <div class="user-account mono">{{ row.username }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="角色" width="130">
          <template #default="{ row }">
            <span class="role-pill" :class="`role-${row.roleCode?.toLowerCase()}`">{{ row.roleName }}</span>
          </template>
        </el-table-column>
        <el-table-column label="联系方式" min-width="190">
          <template #default="{ row }">
            <div class="contact-cell">
              <span class="mono">{{ row.phone || '-' }}</span>
              <span class="contact-mail">{{ row.email || '-' }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="112">
          <template #default="{ row }">
            <div class="status-toggle">
              <el-switch
                :model-value="row.status === 1"
                :disabled="row.id === auth.user?.id"
                @change="(value) => toggleStatus(row, value)"
              />
              <span class="status-text" :class="{ off: row.status !== 1 }">
                {{ row.status === 1 ? '在职' : '离职' }}
              </span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="入职时间" width="108">
          <template #default="{ row }">
            <span class="mono date-text">{{ formatDate(row.createdAt) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="122" align="right">
          <template #default="{ row }">
            <div class="row-actions">
              <el-button link @click="openEdit(row)">编辑</el-button>
              <el-button link :disabled="row.id === auth.user?.id" @click="remove(row)">删除</el-button>
            </div>
          </template>
        </el-table-column>
        <template #empty>
          <div class="table-empty">
            <span class="empty-glyph serif">空</span>
            <p>暂无用户。</p>
          </div>
        </template>
      </el-table>

      <div class="pagination-row">
        <span class="mono pagination-note">第 {{ filters.page }} 页 · 共 {{ total }} 个账号</span>
        <el-pagination
          v-model:current-page="filters.page"
          v-model:page-size="filters.size"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="sizes, prev, pager, next"
          background
          @current-change="load"
          @size-change="handleSizeChange"
        />
      </div>
    </section>

    <el-dialog v-model="formVisible" :title="form.id ? '编辑用户' : '新增用户'" width="580px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <div class="form-grid">
          <el-form-item label="登录账号" prop="username">
            <el-input v-model="form.username" placeholder="用于登录的英文账号" />
          </el-form-item>
          <el-form-item label="员工姓名" prop="realName">
            <el-input v-model="form.realName" placeholder="真实姓名" />
          </el-form-item>
          <el-form-item label="所属角色" prop="roleId">
            <el-select v-model="form.roleId" placeholder="选择角色">
              <el-option v-for="role in roles" :key="role.id" :label="role.roleName" :value="role.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="账号状态">
            <el-select v-model="form.status" placeholder="选择状态">
              <el-option label="在职" :value="1" />
              <el-option label="离职 / 停用" :value="0" />
            </el-select>
          </el-form-item>
          <el-form-item label="联系电话">
            <el-input v-model="form.phone" placeholder="手机号码" />
          </el-form-item>
          <el-form-item label="电子邮箱">
            <el-input v-model="form.email" placeholder="example@crm.com" />
          </el-form-item>
          <el-form-item :label="form.id ? '重置密码（留空则不修改）' : '初始密码（默认 123456）'" class="span-2">
            <el-input v-model="form.password" type="password" show-password placeholder="请输入密码" />
          </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitForm">保存用户</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import PageHead from '@/components/PageHead.vue'
import AvatarName from '@/components/AvatarName.vue'
import { useAuthStore } from '@/stores/auth'
import { formatDate } from '@/utils/format'
import {
  createUser,
  deleteUser,
  listUsers,
  roleOptions,
  updateUser,
  updateUserStatus
} from '@/api/system'

const auth = useAuthStore()

const loading = ref(false)
const saving = ref(false)
const rows = ref([])
const total = ref(0)
const roles = ref([])
const filters = reactive({ keyword: '', status: null, page: 1, size: 10 })

const load = async () => {
  loading.value = true
  try {
    const data = await listUsers({
      keyword: filters.keyword || undefined,
      status: filters.status ?? undefined,
      page: filters.page,
      size: filters.size
    })
    rows.value = data.records || []
    total.value = data.total || 0
  } catch (error) {
    ElMessage.error(error.message)
  } finally {
    loading.value = false
  }
}

const search = () => {
  filters.page = 1
  load()
}

const resetFilters = () => {
  filters.keyword = ''
  filters.status = null
  search()
}

const handleSizeChange = () => {
  filters.page = 1
  load()
}

const formVisible = ref(false)
const formRef = ref(null)
const form = reactive({})
const rules = {
  username: [{ required: true, message: '请输入登录账号', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入员工姓名', trigger: 'blur' }],
  roleId: [{ required: true, message: '请选择角色', trigger: 'change' }]
}

const openCreate = () => {
  Object.assign(form, {
    id: null,
    username: '',
    realName: '',
    roleId: null,
    phone: '',
    email: '',
    password: '',
    status: 1
  })
  formVisible.value = true
}

const openEdit = (row) => {
  Object.assign(form, {
    id: row.id,
    username: row.username,
    realName: row.realName,
    roleId: row.roleId,
    phone: row.phone,
    email: row.email,
    password: '',
    status: row.status
  })
  formVisible.value = true
}

const submitForm = async () => {
  try {
    await formRef.value.validate()
  } catch {
    return
  }
  saving.value = true
  try {
    if (form.id) {
      await updateUser(form.id, { ...form })
      ElMessage.success('用户信息已更新')
    } else {
      await createUser({ ...form })
      ElMessage.success('用户已创建')
    }
    formVisible.value = false
    load()
  } catch (error) {
    ElMessage.error(error.message)
  } finally {
    saving.value = false
  }
}

const toggleStatus = async (row, value) => {
  const nextStatus = value ? 1 : 0
  const message = value
    ? `恢复「${row.realName}」的登录权限？`
    : `停用后「${row.realName}」将无法登录，其名下客户需通过离职转移交接。是否继续？`
  try {
    await ElMessageBox.confirm(message, value ? '恢复账号' : '停用账号', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }
  try {
    await updateUserStatus(row.id, nextStatus)
    row.status = nextStatus
    ElMessage.success(value ? '账号已恢复' : '账号已停用')
  } catch (error) {
    ElMessage.error(error.message)
  }
}

const remove = async (row) => {
  try {
    await ElMessageBox.confirm(`确认删除用户「${row.realName}」？`, '删除用户', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }
  try {
    await deleteUser(row.id)
    ElMessage.success('用户已删除')
    load()
  } catch (error) {
    ElMessage.error(error.message)
  }
}

onMounted(async () => {
  try {
    roles.value = await roleOptions()
  } catch {
    roles.value = []
  }
  load()
})
</script>

<style scoped>
.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
  padding: 13px 18px;
  margin-bottom: 16px;
}

.toolbar-inline {
  display: flex;
  align-items: center;
  gap: 9px;
  flex-wrap: wrap;
}

.toolbar-inline :deep(.el-input) {
  width: 250px;
}

.toolbar-inline :deep(.el-select) {
  width: 140px;
}

.toolbar-meta {
  font-size: 9px;
  letter-spacing: 0.12em;
  color: var(--ink-4);
}

.table-card {
  padding: 22px 24px 16px;
}

.table-head {
  margin-bottom: 12px;
}

.index-cell {
  font-size: 9px;
  color: var(--ink-4);
}

.user-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.user-name {
  font-size: 12.5px;
  color: var(--ink);
}

.user-account {
  margin-top: 2px;
  font-size: 9px;
  color: var(--ink-4);
  letter-spacing: 0.04em;
}

.role-pill {
  display: inline-block;
  padding: 3px 9px;
  font-size: 10px;
  letter-spacing: 0.04em;
  border: 1px solid var(--line);
  color: var(--ink-2);
}

.role-admin {
  color: var(--cinnabar);
  border-color: rgba(179, 58, 36, 0.32);
  background: rgba(179, 58, 36, 0.05);
}

.role-manager {
  color: #8a6a38;
  border-color: rgba(169, 134, 82, 0.36);
  background: rgba(169, 134, 82, 0.06);
}

.role-sales {
  color: var(--jade);
  border-color: rgba(44, 99, 87, 0.3);
  background: rgba(44, 99, 87, 0.05);
}

.contact-cell {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.contact-cell .mono {
  font-size: 10px;
  color: var(--ink-2);
}

.contact-mail {
  font-size: 9.5px;
  color: var(--ink-4);
}

.status-toggle {
  display: flex;
  align-items: center;
  gap: 8px;
}

.status-text {
  font-size: 10.5px;
  color: var(--jade);
}

.status-text.off {
  color: var(--ink-4);
}

.date-text {
  font-size: 9.5px;
  color: var(--ink-4);
}

.row-actions {
  display: flex;
  justify-content: flex-end;
  gap: 2px;
}

.row-actions :deep(.el-button) {
  font-size: 11px;
  color: var(--ink-3);
}

.row-actions :deep(.el-button:hover) {
  color: var(--cinnabar);
}

.pagination-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 0 0;
  border-top: 1px solid var(--line-soft);
}

.pagination-note {
  font-size: 9.5px;
  color: var(--ink-4);
}

.table-empty {
  padding: 44px 0;
  text-align: center;
}

.empty-glyph {
  display: inline-grid;
  place-items: center;
  width: 42px;
  height: 42px;
  border: 1px solid var(--line);
  color: var(--ink-4);
  font-size: 18px;
  margin-bottom: 9px;
}

.table-empty p {
  margin: 0;
  font-size: 11px;
  color: var(--ink-4);
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0 18px;
}

.span-2 {
  grid-column: span 2;
}

@media (max-width: 900px) {
  .form-grid {
    grid-template-columns: 1fr;
  }
  .span-2 {
    grid-column: span 1;
  }
}
</style>
