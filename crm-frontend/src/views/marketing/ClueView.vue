<template>
  <div class="page">
    <PageHead title="销售线索" subtitle="从初次接触到客户建档，让每一条线索都有明确的去向。">
      <template #eyebrow>LEADS · 线索转化</template>
      <template #actions>
        <el-button v-perm="'marketing:edit'" type="primary" @click="openCreate">
          <el-icon><Plus /></el-icon>
          新增线索
        </el-button>
      </template>
    </PageHead>

    <section class="lead-note paper-card reveal">
      <div class="note-seal serif">线</div>
      <div class="note-copy">
        <div class="note-title">线索转化路径</div>
        <p>录入线索 → 持续跟进 → 一键转化为客户档案。转化动作自动生成客户记录，并回写线索状态与客户标识。</p>
      </div>
      <div class="note-flow mono">
        <span>LEAD</span><span class="note-arrow">→</span><span>CUSTOMER</span>
      </div>
    </section>

    <section class="filter-row paper-card reveal reveal-1">
      <div class="filter-inline">
        <el-input v-model="filters.keyword" placeholder="搜索联系人或公司" clearable @keyup.enter="search">
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-select v-model="filters.status" placeholder="全部状态" clearable>
          <el-option v-for="(item, key) in CLUE_STATUS" :key="key" :label="item.label" :value="key" />
        </el-select>
        <el-select v-model="filters.source" placeholder="全部来源" clearable>
          <el-option v-for="item in sourceOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
        <el-button @click="search">筛选</el-button>
        <el-button link @click="resetFilters">重置</el-button>
      </div>
      <span class="mono filter-code">{{ total }} LEADS</span>
    </section>

    <section class="table-card paper-card reveal reveal-2">
      <el-table :data="rows" v-loading="loading" row-key="id">
        <el-table-column label="线索联系人" min-width="210">
          <template #default="{ row }">
            <div class="lead-cell">
              <span class="lead-mark serif">{{ (row.name || '线').slice(0, 1) }}</span>
              <div>
                <div class="lead-name">{{ row.name }}</div>
                <div class="lead-company">{{ row.company || '未填写公司' }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="联系电话" width="128">
          <template #default="{ row }">
            <span class="mono phone-text">{{ row.phone || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="来源" width="100">
          <template #default="{ row }">
            <span class="source-text">{{ row.source || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="106">
          <template #default="{ row }">
            <StatusBadge :label="CLUE_STATUS[row.status]?.label || row.status"
              :tone="CLUE_STATUS[row.status]?.tone || 'muted'" />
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
        <el-table-column label="录入时间" width="108">
          <template #default="{ row }">
            <span class="mono date-text">{{ formatDate(row.createdAt) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="190" align="right">
          <template #default="{ row }">
            <div class="row-actions">
              <el-button
                v-if="row.status !== 'CONVERTED'"
                v-perm="'marketing:edit'"
                link
                class="convert-link"
                @click="convert(row)"
              >
                转化为客户
              </el-button>
              <span v-else class="converted-mark">已建档</span>
              <el-button v-perm="'marketing:edit'" link @click="openEdit(row)">编辑</el-button>
              <el-button v-perm="'marketing:edit'" link @click="remove(row)">删除</el-button>
            </div>
          </template>
        </el-table-column>
        <template #empty>
          <div class="table-empty">
            <span class="empty-glyph serif">空</span>
            <p>暂无销售线索。</p>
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

    <el-dialog v-model="formVisible" :title="form.id ? '编辑线索' : '新增线索'" width="600px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <div class="form-grid">
          <el-form-item label="联系人" prop="name">
            <el-input v-model="form.name" placeholder="例如：周女士" />
          </el-form-item>
          <el-form-item label="公司名称">
            <el-input v-model="form.company" placeholder="例如：启明新能源科技有限公司" />
          </el-form-item>
          <el-form-item label="联系电话">
            <el-input v-model="form.phone" placeholder="手机号码" />
          </el-form-item>
          <el-form-item label="线索来源">
            <el-select v-model="form.source" placeholder="选择来源">
              <el-option v-for="item in sourceOptions" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
          <el-form-item label="线索状态">
            <el-select v-model="form.status" placeholder="选择状态">
              <el-option v-for="(item, key) in CLUE_STATUS" :key="key" :label="item.label" :value="key" />
            </el-select>
          </el-form-item>
          <el-form-item label="负责人">
            <el-select v-model="form.ownerId" placeholder="选择负责人" filterable :disabled="auth.roleCode === 'SALES'">
              <el-option v-for="user in owners" :key="user.id" :label="user.realName" :value="user.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="跟进备注" class="span-2">
            <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="记录线索来源背景、客户诉求与下一步动作" />
          </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitForm">保存线索</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import PageHead from '@/components/PageHead.vue'
import StatusBadge from '@/components/StatusBadge.vue'
import AvatarName from '@/components/AvatarName.vue'
import { useAuthStore } from '@/stores/auth'
import { useDictStore } from '@/stores/dict'
import { CLUE_STATUS } from '@/utils/constants'
import { formatDate } from '@/utils/format'
import { userOptions } from '@/api/system'
import { convertClue, createClue, deleteClue, listClues, updateClue } from '@/api/marketing'

const auth = useAuthStore()
const dictStore = useDictStore()

const loading = ref(false)
const saving = ref(false)
const rows = ref([])
const total = ref(0)
const owners = ref([])
const sourceOptions = ref([])
const filters = reactive({ keyword: '', status: '', source: '', page: 1, size: 10 })

const load = async () => {
  loading.value = true
  try {
    const data = await listClues({
      keyword: filters.keyword || undefined,
      status: filters.status || undefined,
      source: filters.source || undefined,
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
  filters.status = ''
  filters.source = ''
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
  name: [{ required: true, message: '请填写联系人', trigger: 'blur' }]
}

const openCreate = () => {
  Object.assign(form, {
    id: null,
    name: '',
    company: '',
    phone: '',
    source: '',
    status: 'NEW',
    ownerId: auth.user?.id || null,
    remark: ''
  })
  formVisible.value = true
}

const openEdit = (row) => {
  Object.assign(form, {
    id: row.id,
    name: row.name,
    company: row.company,
    phone: row.phone,
    source: row.source,
    status: row.status,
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
      await updateClue(form.id, { ...form })
      ElMessage.success('线索已更新')
    } else {
      await createClue({ ...form })
      ElMessage.success('线索已录入')
    }
    formVisible.value = false
    load()
  } catch (error) {
    ElMessage.error(error.message)
  } finally {
    saving.value = false
  }
}

const convert = async (row) => {
  try {
    await ElMessageBox.confirm(
      `将线索「${row.name}」转换为客户档案？系统会自动创建客户并回写转化状态。`,
      '线索转化',
      { confirmButtonText: '确认转化', cancelButtonText: '取消', type: 'info' }
    )
  } catch {
    return
  }
  try {
    const customer = await convertClue(row.id)
    ElMessage.success(`已创建客户「${customer.name}」`)
    load()
  } catch (error) {
    ElMessage.error(error.message)
  }
}

const remove = async (row) => {
  try {
    await ElMessageBox.confirm(`确认删除线索「${row.name}」？`, '删除线索', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }
  try {
    await deleteClue(row.id)
    ElMessage.success('已删除')
    load()
  } catch (error) {
    ElMessage.error(error.message)
  }
}

onMounted(async () => {
  await dictStore.load()
  sourceOptions.value = dictStore.options('clue_source')
  try {
    owners.value = await userOptions()
  } catch {
    owners.value = []
  }
  load()
})
</script>

<style scoped>
.lead-note {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 15px 20px;
  margin-bottom: 16px;
}

.note-seal {
  width: 38px;
  height: 38px;
  flex: none;
  display: grid;
  place-items: center;
  border: 1px solid var(--cinnabar);
  color: var(--cinnabar);
  font-size: 19px;
}

.note-copy {
  flex: 1;
  min-width: 0;
}

.note-title {
  font-size: 12.5px;
  letter-spacing: 0.08em;
  color: var(--ink);
  margin-bottom: 3px;
}

.note-copy p {
  margin: 0;
  font-size: 10.5px;
  color: var(--ink-3);
  line-height: 1.7;
}

.note-flow {
  display: flex;
  align-items: center;
  gap: 9px;
  font-size: 9px;
  letter-spacing: 0.16em;
  color: var(--ink-4);
  white-space: nowrap;
}

.note-arrow {
  color: var(--cinnabar);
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
  width: 220px;
}

.filter-inline :deep(.el-select) {
  width: 140px;
}

.filter-code {
  font-size: 9px;
  letter-spacing: 0.12em;
  color: var(--ink-4);
}

.table-card {
  padding: 6px 24px 16px;
}

.lead-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.lead-mark {
  width: 32px;
  height: 32px;
  flex: none;
  display: grid;
  place-items: center;
  background: rgba(179, 58, 36, 0.06);
  color: var(--cinnabar);
  font-size: 15px;
}

.lead-name {
  font-size: 12.5px;
  color: var(--ink);
}

.lead-company {
  margin-top: 2px;
  font-size: 10px;
  color: var(--ink-4);
}

.phone-text,
.date-text {
  font-size: 9.5px;
  color: var(--ink-3);
}

.source-text {
  font-size: 11.5px;
  color: var(--ink-3);
}

.owner-cell {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 11.5px;
}

.row-actions {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 2px;
}

.row-actions :deep(.el-button) {
  font-size: 11px;
  color: var(--ink-3);
}

.row-actions :deep(.el-button:hover) {
  color: var(--cinnabar);
}

.convert-link {
  color: var(--cinnabar) !important;
  font-weight: 500;
}

.converted-mark {
  font-family: var(--font-mono);
  font-size: 9px;
  letter-spacing: 0.08em;
  color: var(--jade);
  padding: 0 6px;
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
  .lead-note {
    align-items: flex-start;
  }
  .note-flow {
    display: none;
  }
}
</style>
