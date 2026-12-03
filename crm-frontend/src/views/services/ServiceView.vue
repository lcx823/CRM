<template>
  <div class="page">
    <PageHead title="服务工单" subtitle="创建、分配、处理、归档，用状态机守住每一次服务承诺。">
      <template #eyebrow>SERVICE · 服务工单</template>
      <template #actions>
        <el-button v-perm="'service:edit'" type="primary" @click="openCreate">
          <el-icon><Plus /></el-icon>
          新建工单
        </el-button>
      </template>
    </PageHead>

    <section class="status-strip reveal">
      <button
        v-for="item in statusCards"
        :key="item.code"
        class="status-card paper-card"
        :class="{ active: filters.status === item.code }"
        @click="filterStatus(item.code)"
      >
        <div class="status-top">
          <span class="status-index mono">{{ item.index }}</span>
          <span class="status-label">{{ item.label }}</span>
          <span class="status-dotmark" :style="{ background: item.color }"></span>
        </div>
        <div class="status-value num">{{ item.count }}</div>
        <div class="status-foot">{{ item.hint }}</div>
      </button>
      <div class="machine-note">
        <span class="eyebrow">STATE MACHINE</span>
        <div class="machine-flow">
          <span>待分配</span><i>→</i><span>处理中</span><i>→</i><span>已归档</span>
        </div>
        <p>每次状态变更均记录操作人与时间，形成完整处理链路。</p>
      </div>
    </section>

    <section class="filter-row paper-card reveal reveal-1">
      <div class="filter-inline">
        <el-input v-model="filters.keyword" placeholder="搜索工单标题或描述" clearable @keyup.enter="search">
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-select v-model="filters.status" placeholder="全部状态" clearable>
          <el-option v-for="(item, key) in SERVICE_STATUS" :key="key" :label="item.label" :value="key" />
        </el-select>
        <el-select v-model="filters.serviceType" placeholder="全部类型" clearable>
          <el-option v-for="item in typeOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
        <el-button @click="search">筛选</el-button>
        <el-button link @click="resetFilters">重置</el-button>
      </div>
      <span class="mono filter-code">{{ total }} TICKETS</span>
    </section>

    <section class="table-card paper-card reveal reveal-2">
      <el-table :data="rows" v-loading="loading" row-key="id" @row-dblclick="openDetail">
        <el-table-column label="工单" min-width="260">
          <template #default="{ row }">
            <div class="ticket-cell">
              <span class="ticket-id mono">#{{ String(row.id).padStart(4, '0') }}</span>
              <div>
                <button class="ticket-title" @click.stop="openDetail(row)">{{ row.title }}</button>
                <div class="ticket-customer">{{ row.customerName }} · {{ row.serviceType }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="优先级" width="88">
          <template #default="{ row }">
            <StatusBadge :label="PRIORITY[row.priority]?.label || '普通'"
              :tone="PRIORITY[row.priority]?.tone || 'muted'" />
          </template>
        </el-table-column>
        <el-table-column label="处理人" width="112">
          <template #default="{ row }">
            <div v-if="row.assigneeId" class="owner-cell">
              <AvatarName :name="row.assigneeName" size="sm" />
              <span>{{ row.assigneeName }}</span>
            </div>
            <span v-else class="mono unassigned">—</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="128">
          <template #default="{ row }">
            <div class="status-cell">
              <StatusBadge :label="SERVICE_STATUS[row.status]?.label"
                :tone="SERVICE_STATUS[row.status]?.tone || 'muted'" />
              <span class="status-rail">
                <i class="on"></i>
                <i :class="{ on: row.status !== 'PENDING' }"></i>
                <i :class="{ on: row.status === 'ARCHIVED' }"></i>
              </span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="108">
          <template #default="{ row }">
            <span class="mono date-text">{{ formatDate(row.createdAt) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="168" align="right">
          <template #default="{ row }">
            <div class="row-actions">
              <el-button
                v-if="row.status === 'PENDING'"
                v-perm="'service:assign'"
                link
                class="primary-link"
                @click="openAssign(row)"
              >
                分配
              </el-button>
              <el-button
                v-if="row.status === 'PROCESSING'"
                v-perm="'service:edit'"
                link
                @click="openProcess(row)"
              >
                处理
              </el-button>
              <el-button
                v-if="row.status === 'PROCESSING' && row.processedAt"
                v-perm="'service:archive'"
                link
                class="jade-link"
                @click="openArchive(row)"
              >
                归档
              </el-button>
              <el-button link @click="openDetail(row)">详情</el-button>
            </div>
          </template>
        </el-table-column>
        <template #empty>
          <div class="table-empty">
            <span class="empty-glyph serif">空</span>
            <p>暂无服务工单。</p>
          </div>
        </template>
      </el-table>

      <div class="pagination-row">
        <span class="mono pagination-note">第 {{ filters.page }} 页 · 共 {{ total }} 张工单</span>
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

    <!-- 详情 -->
    <el-drawer v-model="detailVisible" size="580px" :with-header="false">
      <div v-if="current" class="drawer-body">
        <div class="drawer-top">
          <div>
            <div class="eyebrow">SERVICE TICKET · #{{ String(current.id).padStart(4, '0') }}</div>
            <h2 class="drawer-title">{{ current.title }}</h2>
            <div class="drawer-badges">
              <StatusBadge :label="SERVICE_STATUS[current.status]?.label"
                :tone="SERVICE_STATUS[current.status]?.tone || 'muted'" />
              <span class="badge badge--muted">{{ current.serviceType }}</span>
              <StatusBadge :label="PRIORITY[current.priority]?.label || '普通'"
                :tone="PRIORITY[current.priority]?.tone || 'muted'" />
            </div>
          </div>
          <button class="drawer-close" @click="detailVisible = false">
            <el-icon><Close /></el-icon>
          </button>
        </div>

        <div class="flow">
          <div v-for="(step, index) in flowSteps" :key="step.label" class="flow-step"
            :class="{ done: index <= currentStep, active: index === currentStep }">
            <span class="flow-node">{{ index + 1 }}</span>
            <div class="flow-main">
              <span class="flow-label">{{ step.label }}</span>
              <span class="flow-time mono">{{ step.time || '—' }}</span>
            </div>
            <span v-if="index < flowSteps.length - 1" class="flow-line" :class="{ done: index < currentStep }"></span>
          </div>
        </div>

        <div class="detail-grid">
          <div class="detail-item">
            <span class="detail-label">服务客户</span>
            <span>{{ current.customerName }}</span>
          </div>
          <div class="detail-item">
            <span class="detail-label">创建人</span>
            <span>{{ current.creatorName }}</span>
          </div>
          <div class="detail-item">
            <span class="detail-label">处理人</span>
            <span>{{ current.assigneeName || '待分配' }}</span>
          </div>
          <div class="detail-item">
            <span class="detail-label">创建时间</span>
            <span class="mono">{{ formatDateTime(current.createdAt) }}</span>
          </div>
          <div class="detail-item detail-wide">
            <span class="detail-label">问题描述</span>
            <p>{{ current.description || '-' }}</p>
          </div>
          <div v-if="current.processResult" class="detail-item detail-wide">
            <span class="detail-label">处理结果</span>
            <p>{{ current.processResult }}</p>
          </div>
        </div>

        <div class="divider"></div>
        <h3 class="card-title log-title">处理链路</h3>
        <div v-if="logs.length" class="log-timeline">
          <div v-for="log in logs" :key="log.id" class="log-item">
            <div class="log-rail"><span class="log-node"></span></div>
            <div class="log-content">
              <div class="log-head">
                <span class="log-action">{{ ACTION_LABEL[log.logAction] || log.logAction }}</span>
                <span class="log-operator">{{ log.operatorName }}</span>
                <span class="log-time mono">{{ formatDateTime(log.createdAt) }}</span>
              </div>
              <p class="log-text">{{ log.content }}</p>
              <div v-if="log.fromStatus || log.toStatus" class="log-status mono">
                {{ log.fromStatus ? SERVICE_STATUS[log.fromStatus]?.label : '起' }}
                <span>→</span>
                {{ SERVICE_STATUS[log.toStatus]?.label }}
              </div>
            </div>
          </div>
        </div>
        <div v-else class="empty-block">
          <span class="empty-glyph serif">空</span>
          <p>暂无处理记录。</p>
        </div>

        <div class="drawer-actions">
          <el-button v-if="current.status === 'PENDING'" v-perm="'service:assign'" type="primary" @click="openAssign(current)">
            分配处理人
          </el-button>
          <el-button v-if="current.status === 'PROCESSING'" v-perm="'service:edit'" type="primary" @click="openProcess(current)">
            填写处理结果
          </el-button>
          <el-button v-if="current.status === 'PROCESSING' && current.processedAt" v-perm="'service:archive'"
            type="primary" @click="openArchive(current)">
            归档工单
          </el-button>
        </div>
      </div>
    </el-drawer>

    <!-- 新建工单 -->
    <el-dialog v-model="createVisible" title="新建服务工单" width="600px" destroy-on-close>
      <el-form ref="createRef" :model="createForm" :rules="createRules" label-position="top">
        <div class="form-grid">
          <el-form-item label="工单标题" prop="title" class="span-2">
            <el-input v-model="createForm.title" placeholder="例如：CRM 系统操作培训申请" />
          </el-form-item>
          <el-form-item label="服务客户" prop="customerId">
            <el-select v-model="createForm.customerId" placeholder="选择客户" filterable>
              <el-option v-for="c in customers" :key="c.id" :label="c.name" :value="c.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="服务类型">
            <el-select v-model="createForm.serviceType" placeholder="选择类型">
              <el-option v-for="item in typeOptions" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
          <el-form-item label="优先级">
            <el-select v-model="createForm.priority" placeholder="选择优先级">
              <el-option v-for="(item, key) in PRIORITY" :key="key" :label="item.label" :value="key" />
            </el-select>
          </el-form-item>
          <el-form-item label="问题描述" class="span-2">
            <el-input v-model="createForm.description" type="textarea" :rows="3"
              placeholder="描述客户诉求、影响范围与期望完成时间" />
          </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitCreate">创建工单</el-button>
      </template>
    </el-dialog>

    <!-- 分配 -->
    <el-dialog v-model="assignVisible" title="分配服务工单" width="480px" destroy-on-close>
      <div class="action-ticket">
        <span class="mono">#{{ String(actionTarget?.id || 0).padStart(4, '0') }}</span>
        <span>{{ actionTarget?.title }}</span>
      </div>
      <el-form label-position="top">
        <el-form-item label="处理人">
          <el-select v-model="actionForm.assigneeId" placeholder="选择处理人" filterable>
            <el-option v-for="user in owners" :key="user.id" :label="user.realName" :value="user.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="分配说明">
          <el-input v-model="actionForm.content" type="textarea" :rows="2" placeholder="填写响应时限或处理要求" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="assignVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" :disabled="!actionForm.assigneeId" @click="submitAssign">
          确认分配
        </el-button>
      </template>
    </el-dialog>

    <!-- 处理 -->
    <el-dialog v-model="processVisible" title="填写处理结果" width="520px" destroy-on-close>
      <div class="action-ticket">
        <span class="mono">#{{ String(actionTarget?.id || 0).padStart(4, '0') }}</span>
        <span>{{ actionTarget?.title }}</span>
      </div>
      <el-form label-position="top">
        <el-form-item label="处理结果">
          <el-input v-model="actionForm.content" type="textarea" :rows="4"
            placeholder="记录问题定位、处理过程与客户反馈；提交后可执行归档" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="processVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" :disabled="!actionForm.content" @click="submitProcess">
          提交处理结果
        </el-button>
      </template>
    </el-dialog>

    <!-- 归档 -->
    <el-dialog v-model="archiveVisible" title="归档服务工单" width="480px" destroy-on-close>
      <div class="archive-note">
        归档后工单转为只读，并纳入统计。请确认客户已认可处理结果。
      </div>
      <el-form label-position="top">
        <el-form-item label="归档说明">
          <el-input v-model="actionForm.content" type="textarea" :rows="2" placeholder="例如：客户确认处理结果，同意关闭工单" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="archiveVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitArchive">确认归档</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Search, Close } from '@element-plus/icons-vue'
import PageHead from '@/components/PageHead.vue'
import StatusBadge from '@/components/StatusBadge.vue'
import AvatarName from '@/components/AvatarName.vue'
import { useDictStore } from '@/stores/dict'
import { PRIORITY, SERVICE_STATUS } from '@/utils/constants'
import { formatDate, formatDateTime } from '@/utils/format'
import { userOptions } from '@/api/system'
import { customerOptions } from '@/api/customer'
import {
  archiveService,
  assignService,
  createService,
  getService,
  listServices,
  processService,
  serviceLogs
} from '@/api/service'

const dictStore = useDictStore()

const ACTION_LABEL = { CREATE: '创建工单', ASSIGN: '分配处理人', PROCESS: '提交处理结果', ARCHIVE: '工单归档' }

const loading = ref(false)
const saving = ref(false)
const rows = ref([])
const total = ref(0)
const owners = ref([])
const customers = ref([])
const typeOptions = ref([])
const stats = ref({ PENDING: 0, PROCESSING: 0, ARCHIVED: 0 })

const filters = reactive({ keyword: '', status: '', serviceType: '', page: 1, size: 10 })

const statusCards = computed(() => [
  { code: 'PENDING', label: '待分配', count: stats.value.PENDING || 0, hint: '等待指定处理人', color: 'var(--cinnabar)', index: '01' },
  { code: 'PROCESSING', label: '处理中', count: stats.value.PROCESSING || 0, hint: '正在响应客户诉求', color: 'var(--gold)', index: '02' },
  { code: 'ARCHIVED', label: '已归档', count: stats.value.ARCHIVED || 0, hint: '已闭环并纳入统计', color: 'var(--jade)', index: '03' }
])

const loadStats = async () => {
  try {
    const [pending, processing, archived] = await Promise.all([
      listServices({ status: 'PENDING', page: 1, size: 1 }),
      listServices({ status: 'PROCESSING', page: 1, size: 1 }),
      listServices({ status: 'ARCHIVED', page: 1, size: 1 })
    ])
    stats.value = {
      PENDING: pending.total || 0,
      PROCESSING: processing.total || 0,
      ARCHIVED: archived.total || 0
    }
  } catch {
    /* 统计失败不阻塞列表 */
  }
}

const load = async () => {
  loading.value = true
  try {
    const data = await listServices({
      keyword: filters.keyword || undefined,
      status: filters.status || undefined,
      serviceType: filters.serviceType || undefined,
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

const filterStatus = (status) => {
  filters.status = filters.status === status ? '' : status
  search()
}

const resetFilters = () => {
  filters.keyword = ''
  filters.status = ''
  filters.serviceType = ''
  search()
}

const handleSizeChange = () => {
  filters.page = 1
  load()
}

/* Detail */
const detailVisible = ref(false)
const current = ref(null)
const logs = ref([])

const currentStep = computed(() => {
  if (!current.value) return 0
  if (current.value.status === 'ARCHIVED') return 2
  if (current.value.status === 'PROCESSING') return 1
  return 0
})

const flowSteps = computed(() => [
  { label: '待分配', time: current.value?.createdAt ? formatDateTime(current.value.createdAt) : '' },
  { label: '处理中', time: current.value?.assignedAt ? formatDateTime(current.value.assignedAt) : '' },
  { label: '已归档', time: current.value?.archivedAt ? formatDateTime(current.value.archivedAt) : '' }
])

const openDetail = async (row) => {
  try {
    current.value = await getService(row.id)
    logs.value = await serviceLogs(row.id)
    detailVisible.value = true
  } catch (error) {
    ElMessage.error(error.message)
  }
}

/* Create */
const createVisible = ref(false)
const createRef = ref(null)
const createForm = reactive({})
const createRules = {
  title: [{ required: true, message: '请填写工单标题', trigger: 'blur' }],
  customerId: [{ required: true, message: '请选择服务客户', trigger: 'change' }]
}

const openCreate = () => {
  Object.assign(createForm, {
    title: '',
    customerId: null,
    serviceType: '咨询',
    priority: 'NORMAL',
    description: ''
  })
  createVisible.value = true
}

const submitCreate = async () => {
  try {
    await createRef.value.validate()
  } catch {
    return
  }
  saving.value = true
  try {
    await createService({ ...createForm })
    ElMessage.success('工单已创建，等待分配')
    createVisible.value = false
    load()
    loadStats()
  } catch (error) {
    ElMessage.error(error.message)
  } finally {
    saving.value = false
  }
}

/* Actions */
const assignVisible = ref(false)
const processVisible = ref(false)
const archiveVisible = ref(false)
const actionTarget = ref(null)
const actionForm = reactive({ assigneeId: null, content: '' })

const resetAction = () => {
  actionForm.assigneeId = null
  actionForm.content = ''
}

const openAssign = (row) => {
  actionTarget.value = row
  resetAction()
  assignVisible.value = true
}

const openProcess = (row) => {
  actionTarget.value = row
  resetAction()
  actionForm.content = row.processResult || ''
  processVisible.value = true
}

const openArchive = (row) => {
  actionTarget.value = row
  resetAction()
  archiveVisible.value = true
}

const afterAction = async (message) => {
  ElMessage.success(message)
  assignVisible.value = false
  processVisible.value = false
  archiveVisible.value = false
  if (detailVisible.value && actionTarget.value) {
    current.value = await getService(actionTarget.value.id)
    logs.value = await serviceLogs(actionTarget.value.id)
  }
  load()
  loadStats()
}

const submitAssign = async () => {
  saving.value = true
  try {
    await assignService(actionTarget.value.id, { ...actionForm })
    await afterAction('工单已分配，进入处理中')
  } catch (error) {
    ElMessage.error(error.message)
  } finally {
    saving.value = false
  }
}

const submitProcess = async () => {
  saving.value = true
  try {
    await processService(actionTarget.value.id, { content: actionForm.content })
    await afterAction('处理结果已提交，可执行归档')
  } catch (error) {
    ElMessage.error(error.message)
  } finally {
    saving.value = false
  }
}

const submitArchive = async () => {
  saving.value = true
  try {
    await archiveService(actionTarget.value.id, { content: actionForm.content })
    await afterAction('工单已归档，处理链路闭环')
  } catch (error) {
    ElMessage.error(error.message)
  } finally {
    saving.value = false
  }
}

onMounted(async () => {
  await dictStore.load()
  typeOptions.value = dictStore.options('service_type')
  try {
    const [ownersData, customerData] = await Promise.all([userOptions(), customerOptions()])
    owners.value = ownersData
    customers.value = customerData
  } catch {
    owners.value = []
  }
  load()
  loadStats()
})
</script>

<style scoped>
.status-strip {
  display: grid;
  grid-template-columns: repeat(3, 1fr) 1.15fr;
  gap: 12px;
  margin-bottom: 16px;
}

.status-card {
  text-align: left;
  padding: 16px 18px 13px;
  cursor: pointer;
  border-top: 2px solid transparent;
  transition: border-color 0.2s ease, transform 0.2s ease;
}

.status-card:hover {
  transform: translateY(-2px);
}

.status-card.active {
  border-top-color: var(--cinnabar);
}

.status-top {
  display: flex;
  align-items: center;
  gap: 8px;
}

.status-index {
  font-size: 8.5px;
  color: var(--ink-4);
}

.status-label {
  font-size: 11.5px;
  letter-spacing: 0.08em;
  color: var(--ink-3);
}

.status-dotmark {
  margin-left: auto;
  width: 6px;
  height: 6px;
  border-radius: 50%;
}

.status-value {
  font-size: 38px;
  color: var(--ink);
  margin-top: 10px;
}

.status-foot {
  margin-top: 6px;
  padding-top: 8px;
  border-top: 1px solid var(--line-soft);
  font-size: 9.5px;
  letter-spacing: 0.04em;
  color: var(--ink-4);
}

.machine-note {
  padding: 16px 18px;
  background: var(--ink);
  color: var(--paper);
  display: flex;
  flex-direction: column;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

.machine-note .eyebrow {
  color: rgba(251, 248, 241, 0.4);
}

.machine-flow {
  display: flex;
  align-items: center;
  gap: 8px;
  font-family: var(--font-serif);
  font-size: 13px;
  letter-spacing: 0.08em;
  margin: 10px 0 8px;
}

.machine-flow i {
  font-style: normal;
  color: var(--cinnabar-soft);
}

.machine-note p {
  margin: 0;
  font-size: 9.5px;
  line-height: 1.7;
  color: rgba(251, 248, 241, 0.4);
}

.filter-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
  padding: 13px 18px;
  margin-bottom: 16px;
}

.filter-inline {
  display: flex;
  align-items: center;
  gap: 9px;
  flex: 1;
  flex-wrap: wrap;
}

.filter-inline :deep(.el-input) {
  width: 230px;
}

.filter-inline :deep(.el-select) {
  width: 130px;
}

.filter-code {
  font-size: 9px;
  letter-spacing: 0.12em;
  color: var(--ink-4);
}

.table-card {
  padding: 6px 24px 16px;
}

.ticket-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.ticket-id {
  font-size: 9px;
  letter-spacing: 0.06em;
  color: var(--ink-4);
  width: 46px;
  flex: none;
}

.ticket-title {
  border: none;
  background: transparent;
  padding: 0;
  font-size: 12.5px;
  color: var(--ink);
  cursor: pointer;
  text-align: left;
  line-height: 1.5;
}

.ticket-title:hover {
  color: var(--cinnabar);
}

.ticket-customer {
  margin-top: 2px;
  font-size: 10px;
  color: var(--ink-4);
}

.owner-cell {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 11.5px;
}

.unassigned {
  font-size: 9px;
  color: var(--ink-4);
}

.status-cell {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 5px;
}

.status-rail {
  display: flex;
  gap: 3px;
}

.status-rail i {
  width: 12px;
  height: 2px;
  background: var(--line);
}

.status-rail i.on {
  background: var(--jade);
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

.primary-link {
  color: var(--cinnabar) !important;
}

.jade-link {
  color: var(--jade) !important;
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

/* Drawer */
.drawer-body {
  padding-bottom: 20px;
}

.drawer-top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 18px;
}

.drawer-title {
  margin: 8px 0 10px;
  font-family: var(--font-serif);
  font-size: 21px;
  font-weight: 600;
  letter-spacing: 0.03em;
  line-height: 1.4;
}

.drawer-badges {
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
}

.drawer-close {
  border: none;
  background: transparent;
  color: var(--ink-3);
  cursor: pointer;
  padding: 4px;
}

.flow {
  display: flex;
  align-items: center;
  margin: 26px 0 20px;
  padding: 16px 18px;
  border: 1px solid var(--line-soft);
  background: rgba(24, 21, 16, 0.022);
}

.flow-step {
  display: flex;
  align-items: center;
  gap: 9px;
  flex: 1;
  position: relative;
}

.flow-node {
  width: 24px;
  height: 24px;
  flex: none;
  display: grid;
  place-items: center;
  border: 1px solid var(--line);
  font-family: var(--font-mono);
  font-size: 9px;
  color: var(--ink-4);
  background: var(--paper-light);
  z-index: 1;
}

.flow-step.done .flow-node {
  border-color: var(--jade);
  color: var(--jade);
}

.flow-step.active .flow-node {
  background: var(--cinnabar);
  border-color: var(--cinnabar);
  color: var(--paper);
}

.flow-main {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.flow-label {
  font-size: 11px;
  color: var(--ink-2);
  letter-spacing: 0.04em;
}

.flow-time {
  font-size: 8px;
  color: var(--ink-4);
}

.flow-line {
  flex: 1;
  height: 1px;
  background: var(--line);
  margin: 0 8px;
}

.flow-line.done {
  background: var(--jade-soft);
}

.detail-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px 20px;
}

.detail-wide {
  grid-column: span 2;
}

.detail-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
  font-size: 12px;
  color: var(--ink-2);
}

.detail-label {
  font-family: var(--font-mono);
  font-size: 8.5px;
  letter-spacing: 0.14em;
  color: var(--ink-4);
}

.detail-item p {
  margin: 0;
  line-height: 1.8;
  color: var(--ink-2);
  background: rgba(24, 21, 16, 0.022);
  padding: 9px 11px;
  border: 1px solid var(--line-soft);
}

.log-title {
  margin: 0 0 14px;
  font-size: 15px;
}

.log-timeline {
  display: flex;
  flex-direction: column;
}

.log-item {
  display: flex;
  gap: 10px;
}

.log-rail {
  width: 10px;
  flex: none;
  display: flex;
  justify-content: center;
  position: relative;
}

.log-rail::before {
  content: "";
  position: absolute;
  top: 8px;
  bottom: -4px;
  width: 1px;
  background: var(--line);
}

.log-item:last-child .log-rail::before {
  display: none;
}

.log-node {
  width: 6px;
  height: 6px;
  margin-top: 6px;
  background: var(--cinnabar);
  transform: rotate(45deg);
  z-index: 1;
}

.log-content {
  flex: 1;
  padding-bottom: 16px;
}

.log-head {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.log-action {
  font-size: 11.5px;
  color: var(--ink);
}

.log-operator {
  font-size: 10px;
  color: var(--ink-3);
}

.log-time {
  margin-left: auto;
  font-size: 8.5px;
  color: var(--ink-4);
}

.log-text {
  margin: 5px 0 0;
  font-size: 11.5px;
  line-height: 1.75;
  color: var(--ink-3);
}

.log-status {
  margin-top: 5px;
  font-size: 8.5px;
  color: var(--ink-4);
  display: flex;
  gap: 5px;
}

.drawer-actions {
  position: sticky;
  bottom: 0;
  padding-top: 16px;
  margin-top: 10px;
  background: linear-gradient(transparent, var(--paper-light) 30%);
  display: flex;
  gap: 8px;
}

.empty-block {
  padding: 30px 0;
  text-align: center;
}

.empty-block p {
  margin: 0;
  font-size: 11px;
  color: var(--ink-4);
}

/* Dialogs */
.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0 18px;
}

.span-2 {
  grid-column: span 2;
}

.action-ticket {
  display: flex;
  gap: 9px;
  padding: 10px 12px;
  background: rgba(24, 21, 16, 0.03);
  border: 1px solid var(--line-soft);
  font-size: 11.5px;
  color: var(--ink-2);
  margin-bottom: 18px;
}

.action-ticket .mono {
  font-size: 9px;
  color: var(--ink-4);
}

.archive-note {
  padding: 12px 14px;
  border: 1px solid rgba(44, 99, 87, 0.3);
  background: rgba(44, 99, 87, 0.05);
  font-size: 11.5px;
  line-height: 1.7;
  color: var(--jade);
  margin-bottom: 18px;
}

@media (max-width: 1180px) {
  .status-strip {
    grid-template-columns: repeat(2, 1fr);
  }
  .machine-note {
    grid-column: span 2;
  }
}
</style>
