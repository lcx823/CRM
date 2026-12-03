<template>
  <div class="page">
    <PageHead title="客户管理" subtitle="统一沉淀客户档案、跟进轨迹与归属关系，让每一次触达都有迹可循。">
      <template #eyebrow>CUSTOMERS · 客户资产</template>
      <template #actions>
        <el-button v-perm="'customer:view'" @click="openLogs">转移记录</el-button>
        <el-button v-perm="'customer:transfer'" @click="openTransfer">
          <el-icon><Switch /></el-icon>
          离职客户转移
        </el-button>
        <el-button v-perm="'customer:edit'" type="primary" @click="openCreate">
          <el-icon><Plus /></el-icon>
          新增客户
        </el-button>
      </template>
    </PageHead>

    <section class="filter-card paper-card reveal">
      <div class="filter-head">
        <span class="eyebrow">FILTERS · 筛选条件</span>
        <el-button link class="reset-link" @click="resetFilters">重置</el-button>
      </div>
      <div class="filter-grid">
        <div class="filter-item filter-keyword">
          <label>客户名称 / 电话</label>
          <el-input v-model="filters.keyword" placeholder="输入关键字检索" clearable @keyup.enter="search" />
        </div>
        <div class="filter-item">
          <label>客户等级</label>
          <el-select v-model="filters.level" placeholder="全部等级" clearable>
            <el-option v-for="(item, key) in CUSTOMER_LEVELS" :key="key" :label="item.label" :value="key" />
          </el-select>
        </div>
        <div class="filter-item">
          <label>所属行业</label>
          <el-select v-model="filters.industry" placeholder="全部行业" clearable>
            <el-option v-for="item in industryOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </div>
        <div class="filter-item">
          <label>客户状态</label>
          <el-select v-model="filters.status" placeholder="全部状态" clearable>
            <el-option v-for="(item, key) in CUSTOMER_STATUS" :key="key" :label="item.label" :value="key" />
          </el-select>
        </div>
        <div class="filter-item">
          <label>负责人</label>
          <el-select v-model="filters.ownerId" placeholder="全部人员" clearable filterable>
            <el-option v-for="user in owners" :key="user.id" :label="user.realName" :value="user.id" />
          </el-select>
        </div>
        <div class="filter-item filter-date">
          <label>创建时间</label>
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
          />
        </div>
        <div class="filter-actions">
          <el-button type="primary" @click="search">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
          <el-button @click="resetFilters">清空</el-button>
        </div>
      </div>
    </section>

    <section class="table-card paper-card reveal reveal-2">
      <div class="table-head">
        <div>
          <h3 class="card-title">客户档案</h3>
          <p class="card-desc">共 {{ total }} 位客户 · 按最近更新时间排序</p>
        </div>
        <span class="mono table-code">CUSTOMER / LEDGER</span>
      </div>

      <el-table :data="rows" v-loading="loading" row-key="id" @row-dblclick="openDetail">
        <el-table-column label="客户" min-width="240">
          <template #default="{ row }">
            <div class="customer-cell">
              <span class="customer-mark serif">{{ row.name.slice(0, 1) }}</span>
              <div class="customer-info">
                <button class="customer-name" @click.stop="openDetail(row)">{{ row.name }}</button>
                <span class="customer-contact">{{ row.phone || '未留电话' }} · {{ row.email || '未留邮箱' }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="等级" width="92">
          <template #default="{ row }">
            <StatusBadge :label="CUSTOMER_LEVELS[row.customerLevel]?.label || '未分级'"
              :tone="CUSTOMER_LEVELS[row.customerLevel]?.tone || 'muted'" :dot="false" />
          </template>
        </el-table-column>
        <el-table-column prop="industry" label="行业" width="96">
          <template #default="{ row }">
            <span class="industry-text">{{ row.industry || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="负责人" width="120">
          <template #default="{ row }">
            <div class="owner-cell">
              <AvatarName :name="row.ownerName" size="sm" />
              <span>{{ row.ownerName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <StatusBadge :label="CUSTOMER_STATUS[row.status]?.label || row.status"
              :tone="CUSTOMER_STATUS[row.status]?.tone || 'muted'" />
          </template>
        </el-table-column>
        <el-table-column label="最近更新" width="112">
          <template #default="{ row }">
            <span class="mono time-text">{{ timeAgo(row.updatedAt) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" align="right">
          <template #default="{ row }">
            <div class="row-actions">
              <el-button link @click.stop="openDetail(row)">详情</el-button>
              <el-button v-perm="'customer:edit'" link @click.stop="openEdit(row)">编辑</el-button>
              <el-button v-perm="'customer:delete'" link class="danger-link" @click.stop="remove(row)">删除</el-button>
            </div>
          </template>
        </el-table-column>
        <template #empty>
          <div class="table-empty">
            <span class="empty-glyph serif">无</span>
            <p>没有符合条件的客户，试试调整筛选条件。</p>
          </div>
        </template>
      </el-table>

      <div class="pagination-row">
        <span class="mono pagination-note">第 {{ filters.page }} 页 · 每页 {{ filters.size }} 条</span>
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

    <!-- 客户详情抽屉 -->
    <el-drawer v-model="detailVisible" size="560px" :with-header="false" class="customer-drawer">
      <div v-if="current" class="drawer-body">
        <div class="drawer-top">
          <div class="drawer-seal serif">{{ current.name.slice(0, 1) }}</div>
          <div class="drawer-title-wrap">
            <h2 class="drawer-title">{{ current.name }}</h2>
            <div class="drawer-badges">
              <StatusBadge :label="CUSTOMER_LEVELS[current.customerLevel]?.label || '未分级'"
                :tone="CUSTOMER_LEVELS[current.customerLevel]?.tone || 'muted'" :dot="false" />
              <StatusBadge :label="CUSTOMER_STATUS[current.status]?.label || current.status"
                :tone="CUSTOMER_STATUS[current.status]?.tone || 'muted'" />
              <span class="badge badge--muted">{{ current.industry || '未分类' }}</span>
            </div>
          </div>
          <button class="drawer-close" @click="detailVisible = false">
            <el-icon><Close /></el-icon>
          </button>
        </div>

        <div class="drawer-meta">
          <div class="meta-item">
            <span class="meta-label">负责人</span>
            <div class="owner-cell">
              <AvatarName :name="current.ownerName" size="sm" />
              <span>{{ current.ownerName }}</span>
            </div>
          </div>
          <div class="meta-item">
            <span class="meta-label">联系电话</span>
            <span class="mono">{{ current.phone || '-' }}</span>
          </div>
          <div class="meta-item">
            <span class="meta-label">电子邮箱</span>
            <span class="mono">{{ current.email || '-' }}</span>
          </div>
          <div class="meta-item">
            <span class="meta-label">创建时间</span>
            <span class="mono">{{ formatDate(current.createdAt) }}</span>
          </div>
          <div class="meta-item meta-wide">
            <span class="meta-label">联系地址</span>
            <span>{{ current.address || '-' }}</span>
          </div>
          <div v-if="current.remark" class="meta-item meta-wide">
            <span class="meta-label">客户备注</span>
            <span>{{ current.remark }}</span>
          </div>
        </div>

        <div class="divider"></div>

        <div class="follow-head">
          <div>
            <h3 class="card-title">跟进记录</h3>
            <p class="card-desc">{{ follows.length }} 条沉淀 · 按时间倒序</p>
          </div>
        </div>

        <div v-perm="'customer:edit'" class="follow-form">
          <el-input
            v-model="followForm.content"
            type="textarea"
            :rows="2"
            maxlength="300"
            show-word-limit
            placeholder="记录本次沟通要点、客户诉求或下一步动作…"
          />
          <div class="follow-form-row">
            <el-select v-model="followForm.followType" placeholder="跟进方式">
              <el-option v-for="type in FOLLOW_TYPES" :key="type" :label="type" :value="type" />
            </el-select>
            <el-date-picker
              v-model="followForm.followTime"
              type="datetime"
              placeholder="跟进时间"
              value-format="YYYY-MM-DDTHH:mm:ss"
            />
            <el-button type="primary" :loading="followLoading" @click="submitFollow">记录跟进</el-button>
          </div>
        </div>

        <div v-if="follows.length" class="follow-timeline">
          <div v-for="item in follows" :key="item.id" class="follow-item">
            <div class="follow-rail">
              <span class="follow-node"></span>
            </div>
            <div class="follow-content">
              <div class="follow-top">
                <AvatarName :name="item.userName" size="sm" />
                <span class="follow-user">{{ item.userName }}</span>
                <span class="badge badge--muted">{{ item.followType }}</span>
                <span class="follow-time mono">{{ formatDateTime(item.followTime) }}</span>
              </div>
              <p class="follow-text">{{ item.content }}</p>
            </div>
          </div>
        </div>
        <div v-else class="empty-block">
          <span class="empty-glyph serif">空</span>
          <p>还没有跟进记录，从第一次沟通开始沉淀。</p>
        </div>
      </div>
    </el-drawer>

    <!-- 新增 / 编辑客户 -->
    <el-dialog v-model="formVisible" :title="form.id ? '编辑客户' : '新增客户'" width="640px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <div class="form-grid">
          <el-form-item label="客户名称" prop="name" class="span-2">
            <el-input v-model="form.name" placeholder="请输入企业全称" />
          </el-form-item>
          <el-form-item label="客户等级" prop="customerLevel">
            <el-select v-model="form.customerLevel" placeholder="选择等级">
              <el-option v-for="(item, key) in CUSTOMER_LEVELS" :key="key" :label="`${key} · ${item.label}`" :value="key" />
            </el-select>
          </el-form-item>
          <el-form-item label="所属行业">
            <el-select v-model="form.industry" placeholder="选择行业">
              <el-option v-for="item in industryOptions" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
          <el-form-item label="联系电话">
            <el-input v-model="form.phone" placeholder="手机或座机" />
          </el-form-item>
          <el-form-item label="电子邮箱">
            <el-input v-model="form.email" placeholder="example@company.com" />
          </el-form-item>
          <el-form-item label="负责人">
            <el-select v-model="form.ownerId" placeholder="选择负责人" filterable :disabled="auth.roleCode === 'SALES'">
              <el-option v-for="user in owners" :key="user.id" :label="user.realName" :value="user.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="客户状态">
            <el-select v-model="form.status" placeholder="选择状态">
              <el-option v-for="(item, key) in CUSTOMER_STATUS" :key="key" :label="item.label" :value="key" />
            </el-select>
          </el-form-item>
          <el-form-item label="联系地址" class="span-2">
            <el-input v-model="form.address" placeholder="省 / 市 / 区 / 详细地址" />
          </el-form-item>
          <el-form-item label="客户备注" class="span-2">
            <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="记录客户偏好、决策链或维护要点" />
          </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitForm">保存客户</el-button>
      </template>
    </el-dialog>

    <!-- 离职客户转移 -->
    <el-dialog v-model="transferVisible" title="离职客户转移" width="720px" destroy-on-close>
      <div class="transfer-note">
        <span class="seal seal--outline transfer-seal">转</span>
        <div>
          <div class="transfer-note-title">事务一致性保障</div>
          <p>负责人批量变更与转移留痕在同一数据库事务内完成，任一步骤失败整体回滚，避免客户资源悬空。</p>
        </div>
      </div>

      <div class="transfer-grid">
        <el-form-item label="原负责人（离职员工）">
          <el-select v-model="transferForm.fromUserId" placeholder="选择离职员工" @change="loadTransferCandidates">
            <el-option v-for="owner in departed" :key="owner.id"
              :label="`${owner.realName} · ${owner.customerCount} 位客户`" :value="owner.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="新负责人（在职员工）">
          <el-select v-model="transferForm.toUserId" placeholder="选择接收人" filterable>
            <el-option v-for="user in activeOwners" :key="user.id" :label="user.realName" :value="user.id" />
          </el-select>
        </el-form-item>
      </div>

      <div v-if="transferCandidates.length" class="transfer-candidates">
        <div class="transfer-candidates-head">
          <el-checkbox :model-value="allSelected" @change="toggleAll">全选</el-checkbox>
          <span class="mono">已选 {{ transferForm.customerIds.length }} / {{ transferCandidates.length }}</span>
        </div>
        <el-checkbox-group v-model="transferForm.customerIds" class="transfer-candidate-list">
          <label v-for="customer in transferCandidates" :key="customer.id" class="transfer-candidate">
            <el-checkbox :value="customer.id">
              <span class="candidate-name">{{ customer.name }}</span>
              <span class="candidate-meta">{{ customer.customerLevel }} 级 · {{ customer.industry }}</span>
            </el-checkbox>
          </label>
        </el-checkbox-group>
      </div>
      <div v-else-if="transferForm.fromUserId" class="transfer-empty">
        该员工名下暂无可转移客户。
      </div>

      <el-form-item label="转移原因">
        <el-input v-model="transferForm.reason" type="textarea" :rows="2"
          placeholder="例如：员工离职，客户资源由销售二组接手" />
      </el-form-item>

      <template #footer>
        <el-button @click="transferVisible = false">取消</el-button>
        <el-button type="primary" :loading="transferLoading" :disabled="!canTransfer" @click="submitTransfer">
          确认转移 {{ transferForm.customerIds.length }} 位客户
        </el-button>
      </template>
    </el-dialog>

    <!-- 转移记录 -->
    <el-drawer v-model="logsVisible" title="客户转移记录" size="560px">
      <div class="log-intro">
        <span class="eyebrow">TRANSFER LOG · 留痕审计</span>
        <p>每一条客户转移均记录原负责人、新负责人、操作人与时间。</p>
      </div>
      <div v-if="transferLogs.length" class="transfer-logs">
        <div v-for="log in transferLogs" :key="log.id" class="transfer-log">
          <div class="log-top">
            <span class="log-customer">{{ log.customerName }}</span>
            <span class="mono log-time">{{ formatDateTime(log.transferTime) }}</span>
          </div>
          <div class="log-flow">
            <span>{{ log.fromUserName }}</span>
            <span class="log-arrow">→</span>
            <span class="text-cinnabar">{{ log.toUserName }}</span>
          </div>
          <div class="log-reason">{{ log.reason }}</div>
        </div>
      </div>
      <div v-else class="empty-block">
        <span class="empty-glyph serif">载</span>
        <p>暂无转移记录。</p>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Switch, Close } from '@element-plus/icons-vue'
import PageHead from '@/components/PageHead.vue'
import StatusBadge from '@/components/StatusBadge.vue'
import AvatarName from '@/components/AvatarName.vue'
import { useAuthStore } from '@/stores/auth'
import { useDictStore } from '@/stores/dict'
import { CUSTOMER_LEVELS, CUSTOMER_STATUS, FOLLOW_TYPES } from '@/utils/constants'
import { formatDate, formatDateTime, localDateTimeString, timeAgo } from '@/utils/format'
import { userOptions } from '@/api/system'
import {
  addFollow,
  createCustomer,
  deleteCustomer,
  departedOwners,
  getCustomer,
  listCustomers,
  listFollows,
  transferCustomers,
  transferLogs as fetchTransferLogs,
  updateCustomer
} from '@/api/customer'

const auth = useAuthStore()
const dictStore = useDictStore()

const loading = ref(false)
const saving = ref(false)
const rows = ref([])
const total = ref(0)
const owners = ref([])
const departed = ref([])
const dateRange = ref([])
const industryOptions = ref([])

const filters = reactive({
  keyword: '',
  level: '',
  industry: '',
  status: '',
  ownerId: null,
  page: 1,
  size: 10
})

const queryParams = () => ({
  keyword: filters.keyword || undefined,
  level: filters.level || undefined,
  industry: filters.industry || undefined,
  status: filters.status || undefined,
  ownerId: filters.ownerId || undefined,
  startDate: dateRange.value?.[0] || undefined,
  endDate: dateRange.value?.[1] || undefined,
  page: filters.page,
  size: filters.size
})

const load = async () => {
  loading.value = true
  try {
    const data = await listCustomers(queryParams())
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

const handleSizeChange = () => {
  filters.page = 1
  load()
}

const resetFilters = () => {
  filters.keyword = ''
  filters.level = ''
  filters.industry = ''
  filters.status = ''
  filters.ownerId = null
  dateRange.value = []
  filters.page = 1
  load()
}

/* ---------- Detail ---------- */
const detailVisible = ref(false)
const current = ref(null)
const follows = ref([])
const followLoading = ref(false)
const followForm = reactive({
  content: '',
  followType: '电话沟通',
  followTime: localDateTimeString()
})

const openDetail = async (row) => {
  try {
    current.value = await getCustomer(row.id)
    follows.value = await listFollows(row.id)
    followForm.content = ''
    followForm.followTime = localDateTimeString()
    detailVisible.value = true
  } catch (error) {
    ElMessage.error(error.message)
  }
}

const submitFollow = async () => {
  if (!followForm.content.trim()) {
    ElMessage.warning('请填写跟进内容')
    return
  }
  followLoading.value = true
  try {
    await addFollow(current.value.id, { ...followForm })
    ElMessage.success('跟进记录已保存')
    follows.value = await listFollows(current.value.id)
    followForm.content = ''
  } catch (error) {
    ElMessage.error(error.message)
  } finally {
    followLoading.value = false
  }
}

/* ---------- Create / edit ---------- */
const formVisible = ref(false)
const formRef = ref(null)
const form = reactive({})
const rules = {
  name: [{ required: true, message: '请填写客户名称', trigger: 'blur' }],
  customerLevel: [{ required: true, message: '请选择客户等级', trigger: 'change' }]
}

const emptyForm = () => ({
  id: null,
  name: '',
  customerLevel: 'C',
  industry: '',
  phone: '',
  email: '',
  address: '',
  ownerId: auth.user?.id || null,
  status: 'FOLLOWING',
  remark: ''
})

const openCreate = () => {
  Object.assign(form, emptyForm())
  formVisible.value = true
}

const openEdit = (row) => {
  Object.assign(form, {
    id: row.id,
    name: row.name,
    customerLevel: row.customerLevel,
    industry: row.industry,
    phone: row.phone,
    email: row.email,
    address: row.address,
    ownerId: row.ownerId,
    status: row.status,
    remark: row.remark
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
      await updateCustomer(form.id, { ...form })
      ElMessage.success('客户资料已更新')
      if (current.value?.id === form.id) current.value = await getCustomer(form.id)
    } else {
      await createCustomer({ ...form })
      ElMessage.success('客户已创建')
    }
    formVisible.value = false
    load()
  } catch (error) {
    ElMessage.error(error.message)
  } finally {
    saving.value = false
  }
}

const remove = async (row) => {
  try {
    await ElMessageBox.confirm(`删除后将同时移除「${row.name}」的跟进记录，是否继续？`, '删除客户', {
      confirmButtonText: '确认删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }
  try {
    await deleteCustomer(row.id)
    ElMessage.success('客户已删除')
    if (rows.value.length === 1 && filters.page > 1) filters.page -= 1
    load()
  } catch (error) {
    ElMessage.error(error.message)
  }
}

/* ---------- Transfer ---------- */
const transferVisible = ref(false)
const transferLoading = ref(false)
const transferForm = reactive({ fromUserId: null, toUserId: null, customerIds: [], reason: '员工离职，客户资源交接' })
const transferCandidates = ref([])
const logsVisible = ref(false)
const transferLogs = ref([])

const activeOwners = computed(() => owners.value)
const allSelected = computed(
  () => transferCandidates.value.length > 0 && transferForm.customerIds.length === transferCandidates.value.length
)
const canTransfer = computed(
  () => transferForm.fromUserId && transferForm.toUserId && transferForm.customerIds.length > 0
)

const openTransfer = async () => {
  transferForm.fromUserId = null
  transferForm.toUserId = null
  transferForm.customerIds = []
  transferCandidates.value = []
  transferVisible.value = true
  await loadDeparted()
}

const loadDeparted = async () => {
  try {
    const data = await departedOwners()
    departed.value = data.owners || []
  } catch (error) {
    ElMessage.error(error.message)
  }
}

const loadTransferCandidates = async (ownerId) => {
  transferForm.customerIds = []
  if (!ownerId) {
    transferCandidates.value = []
    return
  }
  try {
    const data = await listCustomers({ ownerId, page: 1, size: 100 })
    transferCandidates.value = data.records || []
  } catch (error) {
    ElMessage.error(error.message)
  }
}

const toggleAll = (checked) => {
  transferForm.customerIds = checked ? transferCandidates.value.map((c) => c.id) : []
}

const submitTransfer = async () => {
  transferLoading.value = true
  try {
    const data = await transferCustomers({ ...transferForm })
    ElMessage.success(`已完成 ${data.count} 位客户的交接`)
    transferVisible.value = false
    load()
    await loadDeparted()
  } catch (error) {
    ElMessage.error(error.message)
  } finally {
    transferLoading.value = false
  }
}

const openLogs = async () => {
  logsVisible.value = true
  try {
    transferLogs.value = await fetchTransferLogs()
  } catch (error) {
    ElMessage.error(error.message)
  }
}

onMounted(async () => {
  await dictStore.load()
  industryOptions.value = dictStore.options('industry')
  try {
    owners.value = await userOptions()
  } catch {
    owners.value = []
  }
  load()
})
</script>

<style scoped>
.filter-card {
  padding: 18px 22px 20px;
  margin-bottom: 18px;
}

.filter-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14px;
}

.reset-link {
  font-size: 10.5px !important;
  letter-spacing: 0.08em;
  color: var(--ink-3) !important;
}

.filter-grid {
  display: grid;
  grid-template-columns: 1.6fr 1fr 1fr 1fr 1fr 1.5fr auto;
  gap: 12px 14px;
  align-items: end;
}

.filter-item {
  min-width: 0;
}

.filter-item label {
  display: block;
  font-family: var(--font-mono);
  font-size: 9px;
  letter-spacing: 0.14em;
  color: var(--ink-3);
  margin-bottom: 6px;
}

.filter-item :deep(.el-select),
.filter-item :deep(.el-date-editor) {
  width: 100%;
}

.filter-actions {
  display: flex;
  gap: 8px;
  padding-bottom: 1px;
}

.table-card {
  padding: 22px 24px 16px;
}

.table-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 12px;
}

.table-code {
  font-size: 9px;
  letter-spacing: 0.14em;
  color: var(--ink-4);
}

.customer-cell {
  display: flex;
  align-items: center;
  gap: 11px;
}

.customer-mark {
  width: 34px;
  height: 34px;
  flex: none;
  display: grid;
  place-items: center;
  border: 1px solid var(--line);
  color: var(--ink-2);
  font-size: 16px;
  background: rgba(255, 255, 255, 0.32);
}

.customer-info {
  min-width: 0;
}

.customer-name {
  display: block;
  border: none;
  background: transparent;
  padding: 0;
  font-family: var(--font-body);
  font-size: 13px;
  letter-spacing: 0.02em;
  color: var(--ink);
  cursor: pointer;
  text-align: left;
  max-width: 100%;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.customer-name:hover {
  color: var(--cinnabar);
}

.customer-contact {
  display: block;
  margin-top: 2px;
  font-family: var(--font-mono);
  font-size: 9px;
  color: var(--ink-4);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.industry-text {
  font-size: 12px;
  color: var(--ink-3);
}

.owner-cell {
  display: flex;
  align-items: center;
  gap: 7px;
  font-size: 12px;
  color: var(--ink-2);
}

.time-text {
  font-size: 10px;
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

.danger-link:hover {
  color: var(--cinnabar) !important;
}

.table-empty {
  padding: 48px 0;
  text-align: center;
}

.empty-glyph {
  display: inline-grid;
  place-items: center;
  width: 44px;
  height: 44px;
  border: 1px solid var(--line);
  color: var(--ink-4);
  font-size: 19px;
  margin-bottom: 10px;
}

.table-empty p,
.empty-block p {
  margin: 0;
  font-size: 11.5px;
  letter-spacing: 0.05em;
  color: var(--ink-4);
}

.pagination-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: 14px;
  border-top: 1px solid var(--line-soft);
}

.pagination-note {
  font-size: 9.5px;
  letter-spacing: 0.08em;
  color: var(--ink-4);
}

/* Drawer */
.drawer-body {
  padding-bottom: 20px;
}

.drawer-top {
  display: flex;
  align-items: flex-start;
  gap: 14px;
  position: relative;
}

.drawer-seal {
  width: 52px;
  height: 52px;
  flex: none;
  display: grid;
  place-items: center;
  background: var(--ink);
  color: var(--paper-light);
  font-size: 25px;
}

.drawer-title-wrap {
  flex: 1;
  min-width: 0;
  padding-right: 28px;
}

.drawer-title {
  margin: 1px 0 8px;
  font-family: var(--font-serif);
  font-size: 21px;
  font-weight: 600;
  letter-spacing: 0.04em;
  line-height: 1.35;
}

.drawer-badges {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.drawer-close {
  position: absolute;
  top: 0;
  right: 0;
  border: none;
  background: transparent;
  color: var(--ink-3);
  cursor: pointer;
  font-size: 15px;
}

.drawer-meta {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px 20px;
  margin-top: 24px;
  padding: 18px 20px;
  background: rgba(24, 21, 16, 0.028);
  border: 1px solid var(--line-soft);
}

.meta-wide {
  grid-column: span 2;
}

.meta-item {
  display: flex;
  flex-direction: column;
  gap: 5px;
  font-size: 12px;
  color: var(--ink-2);
}

.meta-label {
  font-family: var(--font-mono);
  font-size: 8.5px;
  letter-spacing: 0.14em;
  color: var(--ink-4);
}

.follow-head {
  margin-bottom: 12px;
}

.follow-form {
  padding: 14px;
  border: 1px solid var(--line);
  background: rgba(255, 255, 255, 0.3);
  margin-bottom: 20px;
}

.follow-form-row {
  display: grid;
  grid-template-columns: 130px 1fr auto;
  gap: 8px;
  margin-top: 8px;
}

.follow-timeline {
  position: relative;
}

.follow-item {
  display: flex;
  gap: 12px;
}

.follow-rail {
  width: 12px;
  flex: none;
  display: flex;
  justify-content: center;
  position: relative;
}

.follow-rail::before {
  content: "";
  position: absolute;
  top: 10px;
  bottom: -8px;
  width: 1px;
  background: var(--line);
}

.follow-item:last-child .follow-rail::before {
  display: none;
}

.follow-node {
  width: 7px;
  height: 7px;
  margin-top: 6px;
  background: var(--paper-light);
  border: 1px solid var(--cinnabar);
  transform: rotate(45deg);
  z-index: 1;
}

.follow-content {
  flex: 1;
  padding-bottom: 18px;
}

.follow-top {
  display: flex;
  align-items: center;
  gap: 7px;
}

.follow-user {
  font-size: 11.5px;
  color: var(--ink);
}

.follow-time {
  margin-left: auto;
  font-size: 8.5px;
  color: var(--ink-4);
}

.follow-text {
  margin: 7px 0 0;
  font-size: 12px;
  line-height: 1.8;
  color: var(--ink-2);
  white-space: pre-wrap;
}

/* Form dialog */
.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0 18px;
}

.span-2 {
  grid-column: span 2;
}

/* Transfer */
.transfer-note {
  display: flex;
  gap: 14px;
  padding: 14px 16px;
  border: 1px solid rgba(179, 58, 36, 0.28);
  background: rgba(179, 58, 36, 0.045);
  margin-bottom: 20px;
}

.transfer-seal {
  width: 34px;
  height: 34px;
  font-size: 17px;
}

.transfer-note-title {
  font-size: 12.5px;
  font-weight: 600;
  letter-spacing: 0.06em;
  color: var(--cinnabar);
  margin-bottom: 3px;
}

.transfer-note p {
  margin: 0;
  font-size: 11.5px;
  line-height: 1.7;
  color: var(--ink-3);
}

.transfer-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0 18px;
}

.transfer-candidates {
  border: 1px solid var(--line);
  margin-bottom: 18px;
}

.transfer-candidates-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 9px 14px;
  border-bottom: 1px solid var(--line-soft);
  background: rgba(24, 21, 16, 0.025);
  font-size: 9.5px;
  letter-spacing: 0.08em;
  color: var(--ink-3);
}

.transfer-candidate-list {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0;
  max-height: 220px;
  overflow-y: auto;
}

.transfer-candidate {
  padding: 8px 14px;
  border-bottom: 1px dashed var(--line-soft);
  cursor: pointer;
}

.transfer-candidate :deep(.el-checkbox) {
  width: 100%;
  height: auto;
  align-items: flex-start;
}

.transfer-candidate :deep(.el-checkbox__label) {
  display: flex;
  flex-direction: column;
  gap: 2px;
  white-space: normal;
  padding-left: 8px;
}

.candidate-name {
  font-size: 12px;
  color: var(--ink-2);
  line-height: 1.5;
}

.candidate-meta {
  font-family: var(--font-mono);
  font-size: 8.5px;
  color: var(--ink-4);
}

.transfer-empty {
  padding: 18px;
  text-align: center;
  font-size: 11.5px;
  color: var(--ink-4);
  border: 1px dashed var(--line);
  margin-bottom: 18px;
}

/* Logs */
.log-intro {
  padding-bottom: 14px;
  border-bottom: 1px solid var(--line-soft);
  margin-bottom: 16px;
}

.log-intro p {
  margin: 7px 0 0;
  font-size: 11.5px;
  color: var(--ink-3);
}

.transfer-logs {
  display: flex;
  flex-direction: column;
}

.transfer-log {
  padding: 13px 0;
  border-bottom: 1px dashed var(--line-soft);
}

.log-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.log-customer {
  font-size: 12.5px;
  color: var(--ink);
}

.log-time {
  font-size: 9px;
  color: var(--ink-4);
}

.log-flow {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 5px;
  font-size: 11.5px;
  color: var(--ink-2);
}

.log-arrow {
  color: var(--ink-4);
}

.log-reason {
  margin-top: 4px;
  font-size: 10.5px;
  color: var(--ink-4);
}

.empty-block {
  padding: 40px 0;
  text-align: center;
}

@media (max-width: 1340px) {
  .filter-grid {
    grid-template-columns: 1.4fr 1fr 1fr 1fr;
  }
  .filter-actions {
    grid-column: span 4;
  }
}

@media (max-width: 980px) {
  .filter-grid {
    grid-template-columns: 1fr 1fr;
  }
  .filter-actions {
    grid-column: span 2;
  }
  .form-grid,
  .transfer-grid,
  .transfer-candidate-list {
    grid-template-columns: 1fr;
  }
  .span-2 {
    grid-column: span 1;
  }
}
</style>
