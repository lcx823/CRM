<template>
  <div class="page">
    <PageHead title="营销机会" subtitle="以阶段推进商机，用金额与概率衡量每一次成交的可能。">
      <template #eyebrow>PIPELINE · 商机推进</template>
      <template #actions>
        <div class="view-switch">
          <button :class="{ active: view === 'pipeline' }" @click="switchView('pipeline')">管道</button>
          <button :class="{ active: view === 'list' }" @click="switchView('list')">列表</button>
        </div>
        <el-button v-perm="'marketing:edit'" type="primary" @click="openCreate">
          <el-icon><Plus /></el-icon>
          新增机会
        </el-button>
      </template>
    </PageHead>

    <section class="pipeline-summary paper-card reveal">
      <div class="summary-main">
        <span class="eyebrow">TOTAL PIPELINE · 在途商机</span>
        <div class="summary-value">
          <span class="currency">¥</span>{{ money(pipelineAmount) }}
        </div>
      </div>
      <div class="summary-split">
        <div class="summary-item">
          <span class="summary-label">商机总数</span>
          <span class="summary-num">{{ total }}</span>
        </div>
        <div class="summary-item">
          <span class="summary-label">本月赢单</span>
          <span class="summary-num text-jade">{{ wonCount }}</span>
        </div>
        <div class="summary-item">
          <span class="summary-label">平均概率</span>
          <span class="summary-num">{{ averageProbability }}%</span>
        </div>
        <div class="summary-hint">拖动卡片可调整阶段</div>
      </div>
    </section>

    <section class="filter-row paper-card reveal reveal-1">
      <div class="filter-inline">
        <el-input v-model="filters.keyword" placeholder="搜索机会主题" clearable @keyup.enter="search">
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-select v-model="filters.stage" placeholder="全部阶段" clearable>
          <el-option v-for="stage in STAGES" :key="stage.code" :label="stage.name" :value="stage.code" />
        </el-select>
        <el-select v-model="filters.ownerId" placeholder="全部负责人" clearable filterable>
          <el-option v-for="user in owners" :key="user.id" :label="user.realName" :value="user.id" />
        </el-select>
        <el-button @click="search">筛选</el-button>
        <el-button link @click="resetFilters">重置</el-button>
      </div>
      <span class="mono filter-code">{{ rows.length }} / {{ total }} RECORDS</span>
    </section>

    <section v-if="view === 'pipeline'" class="board-wrap reveal reveal-2" v-loading="loading">
      <div class="board">
        <div
          v-for="column in grouped"
          :key="column.code"
          class="board-column"
          :class="{ 'drag-over': dragOverStage === column.code }"
          @dragover.prevent="onDragOver(column.code)"
          @dragleave="onDragLeave(column.code)"
          @drop="onDrop($event, column)"
        >
          <div class="column-head" :style="{ borderTopColor: column.color }">
            <div class="column-title">
              <span class="column-index mono">{{ column.index }}</span>
              <span>{{ column.name }}</span>
              <span class="column-count">{{ column.items.length }}</span>
            </div>
            <div class="column-amount">{{ money(column.amount) }}</div>
          </div>
          <div class="column-body">
            <article
              v-for="item in column.items"
              :key="item.id"
              class="opp-card"
              :draggable="canEdit"
              @dragstart="onDragStart($event, item)"
              @dragend="dragOverStage = ''"
              @click="openEdit(item)"
            >
              <div class="opp-top">
                <span class="opp-amount">{{ money(item.amount) }}</span>
                <span class="opp-prob mono">{{ item.probability }}%</span>
              </div>
              <h4 class="opp-subject">{{ item.subject }}</h4>
              <div class="opp-customer">{{ item.customerName }}</div>
              <div class="opp-foot">
                <div class="opp-owner">
                  <AvatarName :name="item.ownerName" size="sm" />
                  <span>{{ item.ownerName }}</span>
                </div>
                <span class="mono opp-date">{{ formatDate(item.expectedDate) }}</span>
              </div>
              <div class="opp-prob-track">
                <span :style="{ width: `${item.probability || 0}%`, background: column.color }"></span>
              </div>
            </article>
            <div v-if="!column.items.length" class="column-empty">暂无商机</div>
          </div>
        </div>
      </div>
    </section>

    <section v-else class="table-card paper-card reveal reveal-2">
      <el-table :data="rows" v-loading="loading" row-key="id">
        <el-table-column label="机会主题" min-width="230">
          <template #default="{ row }">
            <div class="subject-cell">
              <span class="subject-mark serif">机</span>
              <div>
                <div class="subject-title">{{ row.subject }}</div>
                <div class="subject-customer">{{ row.customerName }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="阶段" width="120">
          <template #default="{ row }">
            <span class="stage-pill" :style="{ borderColor: stageOf(row.stage).color, color: stageOf(row.stage).color }">
              {{ stageOf(row.stage).name }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="金额" width="120">
          <template #default="{ row }">
            <span class="amount-cell">{{ money(row.amount) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="概率" width="110">
          <template #default="{ row }">
            <div class="prob-cell">
              <div class="prob-track"><span :style="{ width: `${row.probability}%` }"></span></div>
              <span class="mono">{{ row.probability }}%</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="负责人" width="110">
          <template #default="{ row }">
            <div class="owner-cell">
              <AvatarName :name="row.ownerName" size="sm" />
              <span>{{ row.ownerName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="预计成交" width="106">
          <template #default="{ row }">
            <span class="mono date-cell">{{ formatDate(row.expectedDate) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140" align="right">
          <template #default="{ row }">
            <div class="row-actions">
              <el-dropdown v-perm="'marketing:edit'" trigger="click" @command="(stage) => changeStage(row, stage)">
                <el-button link>推进</el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item v-for="stage in STAGES" :key="stage.code" :command="stage.code"
                      :disabled="stage.code === row.stage">
                      {{ stage.name }}
                    </el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
              <el-button v-perm="'marketing:edit'" link @click="openEdit(row)">编辑</el-button>
              <el-button v-perm="'marketing:edit'" link @click="remove(row)">删除</el-button>
            </div>
          </template>
        </el-table-column>
        <template #empty>
          <div class="table-empty">
            <span class="empty-glyph serif">空</span>
            <p>暂无营销机会。</p>
          </div>
        </template>
      </el-table>
      <div class="pagination-row">
        <span class="mono pagination-note">第 {{ filters.page }} 页 · 共 {{ total }} 条</span>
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

    <el-dialog v-model="formVisible" :title="form.id ? '编辑营销机会' : '新增营销机会'" width="640px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <div class="form-grid">
          <el-form-item label="机会主题" prop="subject" class="span-2">
            <el-input v-model="form.subject" placeholder="例如：恒远科技 CRM 年度续约" />
          </el-form-item>
          <el-form-item label="关联客户">
            <el-select v-model="form.customerId" placeholder="选择客户" filterable>
              <el-option v-for="c in customers" :key="c.id" :label="c.name" :value="c.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="机会来源">
            <el-select v-model="form.source" placeholder="选择来源">
              <el-option v-for="item in sourceOptions" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
          <el-form-item label="预计金额（元）">
            <el-input-number v-model="form.amount" :min="0" :step="10000" controls-position="right" />
          </el-form-item>
          <el-form-item label="赢单概率（%）">
            <el-input-number v-model="form.probability" :min="0" :max="100" :step="5" controls-position="right" />
          </el-form-item>
          <el-form-item label="当前阶段">
            <el-select v-model="form.stage" placeholder="选择阶段">
              <el-option v-for="stage in STAGES" :key="stage.code" :label="stage.name" :value="stage.code" />
            </el-select>
          </el-form-item>
          <el-form-item label="预计成交日期">
            <el-date-picker v-model="form.expectedDate" type="date" value-format="YYYY-MM-DD" placeholder="选择日期" />
          </el-form-item>
          <el-form-item label="负责人" class="span-2">
            <el-select v-model="form.ownerId" placeholder="选择负责人" filterable :disabled="auth.roleCode === 'SALES'">
              <el-option v-for="user in owners" :key="user.id" :label="user.realName" :value="user.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="备注" class="span-2">
            <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="记录客户预算、决策链与推进动作" />
          </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitForm">保存机会</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import PageHead from '@/components/PageHead.vue'
import AvatarName from '@/components/AvatarName.vue'
import { useAuthStore } from '@/stores/auth'
import { useDictStore } from '@/stores/dict'
import { STAGES, stageOf } from '@/utils/constants'
import { formatDate, money } from '@/utils/format'
import { customerOptions } from '@/api/customer'
import { userOptions } from '@/api/system'
import {
  createOpportunity,
  deleteOpportunity,
  listOpportunities,
  updateOpportunity,
  updateOpportunityStage
} from '@/api/marketing'

const auth = useAuthStore()
const dictStore = useDictStore()
const canEdit = computed(() => auth.hasPerm('marketing:edit'))

const view = ref('pipeline')
const loading = ref(false)
const saving = ref(false)
const rows = ref([])
const total = ref(0)
const owners = ref([])
const customers = ref([])
const sourceOptions = ref([])
const dragOverStage = ref('')

const filters = reactive({ keyword: '', stage: '', ownerId: null, page: 1, size: 10 })

const pipelineAmount = computed(() =>
  rows.value.filter((r) => r.stage !== 'WON' && r.stage !== 'LOST').reduce((sum, r) => sum + Number(r.amount || 0), 0)
)
const wonCount = computed(() => rows.value.filter((r) => r.stage === 'WON').length)
const averageProbability = computed(() => {
  if (!rows.value.length) return 0
  return Math.round(rows.value.reduce((sum, r) => sum + Number(r.probability || 0), 0) / rows.value.length)
})

const pipelineStages = STAGES.filter((s) => s.code !== 'LOST')
const grouped = computed(() =>
  pipelineStages.map((stage, index) => {
    const items = rows.value.filter((item) => item.stage === stage.code)
    return {
      ...stage,
      index: String(index + 1).padStart(2, '0'),
      items,
      amount: items.reduce((sum, item) => sum + Number(item.amount || 0), 0)
    }
  })
)

const load = async () => {
  loading.value = true
  try {
    const data = await listOpportunities({
      keyword: filters.keyword || undefined,
      stage: filters.stage || undefined,
      ownerId: filters.ownerId || undefined,
      page: view.value === 'pipeline' ? 1 : filters.page,
      size: view.value === 'pipeline' ? 100 : filters.size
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
  filters.stage = ''
  filters.ownerId = null
  search()
}

const handleSizeChange = () => {
  filters.page = 1
  load()
}

const switchView = (next) => {
  if (view.value === next) return
  view.value = next
  filters.page = 1
  load()
}

const onDragStart = (event, item) => {
  if (!canEdit.value) return
  event.dataTransfer.effectAllowed = 'move'
  event.dataTransfer.setData('text/plain', String(item.id))
}

const onDragOver = (stageCode) => {
  if (!canEdit.value) return
  dragOverStage.value = stageCode
}

const onDragLeave = (stageCode) => {
  if (dragOverStage.value === stageCode) dragOverStage.value = ''
}

const onDrop = async (event, column) => {
  dragOverStage.value = ''
  if (!canEdit.value) return
  const id = Number(event.dataTransfer.getData('text/plain'))
  const item = rows.value.find((r) => r.id === id)
  if (!item || item.stage === column.code) return
  try {
    const updated = await updateOpportunityStage(item.id, column.code)
    Object.assign(item, updated)
    ElMessage.success(`已推进至「${column.name}」`)
  } catch (error) {
    ElMessage.error(error.message)
  }
}

const changeStage = async (row, stage) => {
  try {
    const updated = await updateOpportunityStage(row.id, stage)
    Object.assign(row, updated)
    ElMessage.success(`已推进至「${stageOf(stage).name}」`)
  } catch (error) {
    ElMessage.error(error.message)
  }
}

/* Form */
const formVisible = ref(false)
const formRef = ref(null)
const form = reactive({})
const rules = {
  subject: [{ required: true, message: '请填写机会主题', trigger: 'blur' }]
}

const openCreate = () => {
  Object.assign(form, {
    id: null,
    subject: '',
    customerId: null,
    source: '',
    amount: 100000,
    probability: 15,
    stage: 'CONTACT',
    expectedDate: '',
    ownerId: auth.user?.id || null,
    remark: ''
  })
  formVisible.value = true
}

const openEdit = (row) => {
  if (!canEdit.value) return
  Object.assign(form, {
    id: row.id,
    subject: row.subject,
    customerId: row.customerId,
    source: row.source,
    amount: Number(row.amount),
    probability: row.probability,
    stage: row.stage,
    expectedDate: row.expectedDate,
    ownerId: row.ownerId,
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
      await updateOpportunity(form.id, { ...form })
      ElMessage.success('营销机会已更新')
    } else {
      await createOpportunity({ ...form })
      ElMessage.success('营销机会已创建')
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
    await ElMessageBox.confirm(`确认删除营销机会「${row.subject}」？`, '删除机会', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }
  try {
    await deleteOpportunity(row.id)
    ElMessage.success('已删除')
    load()
  } catch (error) {
    ElMessage.error(error.message)
  }
}

onMounted(async () => {
  await dictStore.load()
  sourceOptions.value = dictStore.options('opportunity_source')
  try {
    const [ownersData, customerData] = await Promise.all([userOptions(), customerOptions()])
    owners.value = ownersData
    customers.value = customerData
  } catch {
    owners.value = []
  }
  load()
})
</script>

<style scoped>
.view-switch {
  display: flex;
  border: 1px solid var(--line);
  padding: 2px;
  background: rgba(255, 255, 255, 0.3);
}

.view-switch button {
  border: none;
  background: transparent;
  padding: 6px 14px;
  font-size: 11px;
  letter-spacing: 0.08em;
  color: var(--ink-3);
  cursor: pointer;
  transition: all 0.18s ease;
}

.view-switch button.active {
  background: var(--ink);
  color: var(--paper);
}

.pipeline-summary {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 30px;
  padding: 20px 26px;
  margin-bottom: 16px;
}

.summary-main {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.summary-value {
  font-family: var(--font-display);
  font-size: 40px;
  line-height: 1;
  color: var(--ink);
}

.summary-value .currency {
  font-size: 18px;
  color: var(--cinnabar);
  margin-right: 6px;
}

.summary-split {
  display: flex;
  align-items: center;
  gap: 34px;
}

.summary-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.summary-label {
  font-family: var(--font-mono);
  font-size: 8.5px;
  letter-spacing: 0.14em;
  color: var(--ink-4);
}

.summary-num {
  font-family: var(--font-display);
  font-size: 24px;
  line-height: 1;
  color: var(--ink);
}

.summary-hint {
  padding-left: 30px;
  border-left: 1px solid var(--line);
  font-size: 10px;
  letter-spacing: 0.04em;
  color: var(--ink-4);
  max-width: none;
  line-height: 1.7;
  white-space: nowrap;
}

.filter-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
  padding: 13px 18px;
  margin-bottom: 18px;
}

.filter-inline {
  display: flex;
  align-items: center;
  gap: 9px;
  flex: 1;
  flex-wrap: wrap;
}

.filter-inline :deep(.el-input) {
  width: 210px;
}

.filter-inline :deep(.el-select) {
  width: 140px;
}

.filter-code {
  font-size: 9px;
  letter-spacing: 0.12em;
  color: var(--ink-4);
  white-space: nowrap;
}

.board-wrap {
  overflow-x: auto;
  padding-bottom: 6px;
}

.board {
  display: grid;
  grid-template-columns: repeat(5, minmax(196px, 1fr));
  gap: 12px;
  min-width: 1020px;
}

.board-column {
  background: rgba(251, 248, 241, 0.5);
  border: 1px solid var(--line-soft);
  transition: background 0.18s ease, border-color 0.18s ease;
  min-height: 420px;
}

.board-column.drag-over {
  background: rgba(179, 58, 36, 0.05);
  border-color: rgba(179, 58, 36, 0.35);
}

.column-head {
  padding: 12px 13px 11px;
  border-top: 2px solid var(--ink);
  border-bottom: 1px solid var(--line-soft);
}

.column-title {
  display: flex;
  align-items: center;
  gap: 7px;
  font-size: 12.5px;
  letter-spacing: 0.06em;
  color: var(--ink);
}

.column-index {
  font-size: 8.5px;
  color: var(--ink-4);
}

.column-count {
  margin-left: auto;
  font-family: var(--font-mono);
  font-size: 10px;
  color: var(--ink-3);
}

.column-amount {
  margin-top: 5px;
  font-family: var(--font-mono);
  font-size: 9.5px;
  color: var(--ink-4);
  letter-spacing: 0.04em;
}

.column-body {
  padding: 10px;
  display: flex;
  flex-direction: column;
  gap: 9px;
}

.opp-card {
  background: var(--paper-light);
  border: 1px solid var(--line);
  padding: 12px 13px 10px;
  cursor: pointer;
  transition: transform 0.18s ease, box-shadow 0.18s ease;
  box-shadow: 2px 2px 0 rgba(24, 21, 16, 0.03);
}

.opp-card:hover {
  transform: translateY(-2px);
  box-shadow: 4px 6px 0 rgba(24, 21, 16, 0.06);
}

.opp-top {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
}

.opp-amount {
  font-family: var(--font-display);
  font-size: 22px;
  line-height: 1;
  color: var(--ink);
}

.opp-prob {
  font-size: 9px;
  color: var(--ink-4);
}

.opp-subject {
  margin: 8px 0 3px;
  font-size: 12px;
  font-weight: 500;
  line-height: 1.55;
  color: var(--ink-2);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.opp-customer {
  font-size: 10px;
  color: var(--ink-4);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.opp-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 10px;
}

.opp-owner {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 10px;
  color: var(--ink-3);
}

.opp-date {
  font-size: 8.5px;
  color: var(--ink-4);
}

.opp-prob-track {
  height: 2px;
  background: rgba(24, 21, 16, 0.07);
  margin-top: 8px;
}

.opp-prob-track span {
  display: block;
  height: 100%;
}

.column-empty {
  padding: 30px 0;
  text-align: center;
  font-size: 10px;
  color: var(--ink-4);
  border: 1px dashed var(--line-soft);
}

/* List view */
.table-card {
  padding: 6px 24px 16px;
}

.subject-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.subject-mark {
  width: 32px;
  height: 32px;
  flex: none;
  display: grid;
  place-items: center;
  border: 1px solid var(--line);
  font-size: 15px;
  color: var(--ink-2);
  background: rgba(255, 255, 255, 0.3);
}

.subject-title {
  font-size: 12.5px;
  color: var(--ink);
}

.subject-customer {
  margin-top: 2px;
  font-size: 10px;
  color: var(--ink-4);
}

.stage-pill {
  display: inline-block;
  padding: 2px 8px;
  border: 1px solid;
  font-size: 10px;
  letter-spacing: 0.04em;
}

.amount-cell {
  font-family: var(--font-display);
  font-size: 18px;
  color: var(--ink);
}

.prob-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.prob-track {
  width: 46px;
  height: 3px;
  background: rgba(24, 21, 16, 0.08);
}

.prob-track span {
  display: block;
  height: 100%;
  background: var(--cinnabar);
}

.prob-cell .mono {
  font-size: 9px;
  color: var(--ink-4);
}

.owner-cell {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 11.5px;
}

.date-cell {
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

/* Form */
.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0 18px;
}

.span-2 {
  grid-column: span 2;
}

@media (max-width: 1100px) {
  .pipeline-summary {
    flex-direction: column;
    align-items: flex-start;
  }
  .summary-split {
    flex-wrap: wrap;
    gap: 20px;
  }
  .summary-hint {
    padding-left: 0;
    border-left: none;
    max-width: none;
  }
}
</style>
