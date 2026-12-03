<template>
  <div class="page">
    <PageHead title="数据字典" subtitle="客户等级、行业、服务类型等基础枚举统一维护，供全系统引用。">
      <template #eyebrow>DICTIONARY · 基础数据</template>
      <template #actions>
        <el-button v-perm="'system:dict'" type="primary" @click="openCreate">
          <el-icon><Plus /></el-icon>
          新增字典项
        </el-button>
      </template>
    </PageHead>

    <div class="dict-layout">
      <aside class="type-panel paper-card reveal">
        <div class="type-head">
          <span class="eyebrow">DICT TYPES · 字典类型</span>
          <span class="mono type-total">{{ typeList.length }}</span>
        </div>
        <button
          v-for="type in typeList"
          :key="type.code"
          class="type-item"
          :class="{ active: activeType === type.code }"
          @click="activeType = type.code"
        >
          <span class="type-mark serif">{{ type.label.slice(0, 1) }}</span>
          <span class="type-main">
            <span class="type-label">{{ type.label }}</span>
            <span class="type-code mono">{{ type.code }}</span>
          </span>
          <span class="type-count">{{ type.count }}</span>
        </button>
      </aside>

      <section class="dict-panel paper-card reveal reveal-1">
        <div class="dict-head">
          <div>
            <h2 class="dict-title">{{ activeTypeLabel }}</h2>
            <p class="dict-desc">共 {{ filteredItems.length }} 个字典项 · 排序值越小越靠前</p>
          </div>
          <div class="dict-tools">
            <el-input v-model="keyword" placeholder="搜索标签或值" clearable>
              <template #prefix><el-icon><Search /></el-icon></template>
            </el-input>
            <el-button v-perm="'system:dict'" @click="openCreate">新增</el-button>
          </div>
        </div>

        <el-table :data="filteredItems" v-loading="loading" row-key="id">
          <el-table-column label="排序" width="76">
            <template #default="{ row }">
              <span class="mono sort-cell">{{ String(row.sort ?? 0).padStart(2, '0') }}</span>
            </template>
          </el-table-column>
          <el-table-column label="字典标签" min-width="180">
            <template #default="{ row }">
              <span class="label-cell">{{ row.dictLabel }}</span>
            </template>
          </el-table-column>
          <el-table-column label="字典值" min-width="160">
            <template #default="{ row }">
              <span class="value-cell mono">{{ row.dictValue }}</span>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="110">
            <template #default="{ row }">
              <StatusBadge :label="row.status === 1 ? '启用' : '停用'" :tone="row.status === 1 ? 'jade' : 'muted'" />
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120" align="right">
            <template #default="{ row }">
              <div class="row-actions">
                <el-button link @click="openEdit(row)">编辑</el-button>
                <el-button link @click="remove(row)">删除</el-button>
              </div>
            </template>
          </el-table-column>
          <template #empty>
            <div class="table-empty">
              <span class="empty-glyph serif">空</span>
              <p>该类型下暂无字典项。</p>
            </div>
          </template>
        </el-table>

        <div class="dict-foot">
          <span class="mono">CACHE · 字典读取具备本地缓存，变更后自动失效</span>
          <span class="faint">生产环境可平滑切换至 Redis 缓存</span>
        </div>
      </section>
    </div>

    <el-dialog v-model="formVisible" :title="form.id ? '编辑字典项' : '新增字典项'" width="520px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <div class="form-grid">
          <el-form-item label="字典类型" prop="dictType" class="span-2">
            <el-select v-model="form.dictType" placeholder="选择类型" :disabled="!!form.id">
              <el-option v-for="type in typeList" :key="type.code" :label="`${type.label} · ${type.code}`" :value="type.code" />
            </el-select>
          </el-form-item>
          <el-form-item label="字典标签" prop="dictLabel">
            <el-input v-model="form.dictLabel" placeholder="用于界面展示" />
          </el-form-item>
          <el-form-item label="字典值" prop="dictValue">
            <el-input v-model="form.dictValue" placeholder="用于数据存储" />
          </el-form-item>
          <el-form-item label="排序">
            <el-input-number v-model="form.sort" :min="0" :max="999" controls-position="right" />
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="form.status">
              <el-option label="启用" :value="1" />
              <el-option label="停用" :value="0" />
            </el-select>
          </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitForm">保存字典项</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import PageHead from '@/components/PageHead.vue'
import StatusBadge from '@/components/StatusBadge.vue'
import { useDictStore } from '@/stores/dict'
import { createDict, deleteDict, groupedDicts, updateDict } from '@/api/system'

const TYPE_LABELS = {
  customer_level: '客户等级',
  industry: '所属行业',
  service_type: '服务类型',
  clue_source: '线索来源',
  opportunity_source: '机会来源',
  service_priority: '服务优先级'
}

const dictStore = useDictStore()
const loading = ref(false)
const saving = ref(false)
const grouped = ref({})
const activeType = ref('customer_level')
const keyword = ref('')

const typeList = computed(() =>
  Object.keys(grouped.value).map((code) => ({
    code,
    label: TYPE_LABELS[code] || code,
    count: grouped.value[code]?.length || 0
  }))
)

const activeTypeLabel = computed(() => TYPE_LABELS[activeType.value] || activeType.value)
const filteredItems = computed(() => {
  const list = grouped.value[activeType.value] || []
  if (!keyword.value.trim()) return list
  const kw = keyword.value.trim().toLowerCase()
  return list.filter(
    (item) =>
      item.dictLabel.toLowerCase().includes(kw) || item.dictValue.toLowerCase().includes(kw)
  )
})

const load = async () => {
  loading.value = true
  try {
    grouped.value = await groupedDicts()
    if (!grouped.value[activeType.value]) {
      activeType.value = Object.keys(grouped.value)[0] || ''
    }
    await dictStore.load(true)
  } catch (error) {
    ElMessage.error(error.message)
  } finally {
    loading.value = false
  }
}

const formVisible = ref(false)
const formRef = ref(null)
const form = reactive({})
const rules = {
  dictType: [{ required: true, message: '请选择字典类型', trigger: 'change' }],
  dictLabel: [{ required: true, message: '请填写字典标签', trigger: 'blur' }],
  dictValue: [{ required: true, message: '请填写字典值', trigger: 'blur' }]
}

const openCreate = () => {
  Object.assign(form, {
    id: null,
    dictType: activeType.value || 'customer_level',
    dictLabel: '',
    dictValue: '',
    sort: 10,
    status: 1
  })
  formVisible.value = true
}

const openEdit = (row) => {
  Object.assign(form, {
    id: row.id,
    dictType: row.dictType,
    dictLabel: row.dictLabel,
    dictValue: row.dictValue,
    sort: row.sort,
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
      await updateDict(form.id, { ...form })
      ElMessage.success('字典项已更新')
    } else {
      await createDict({ ...form })
      ElMessage.success('字典项已新增')
    }
    activeType.value = form.dictType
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
    await ElMessageBox.confirm(`确认删除字典项「${row.dictLabel}」？删除后引用该值的下拉选项将同步失效。`, '删除字典项', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }
  try {
    await deleteDict(row.id)
    ElMessage.success('已删除')
    load()
  } catch (error) {
    ElMessage.error(error.message)
  }
}

onMounted(load)
</script>

<style scoped>
.dict-layout {
  display: grid;
  grid-template-columns: 300px 1fr;
  gap: 18px;
  align-items: start;
}

.type-panel {
  padding: 16px 12px 14px;
}

.type-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 8px 12px;
}

.type-total {
  font-size: 10px;
  color: var(--ink-4);
}

.type-item {
  width: 100%;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 10px;
  border: none;
  border-left: 2px solid transparent;
  background: transparent;
  cursor: pointer;
  text-align: left;
  transition: all 0.18s ease;
  margin-bottom: 2px;
}

.type-item:hover {
  background: rgba(24, 21, 16, 0.03);
}

.type-item.active {
  background: rgba(179, 58, 36, 0.05);
  border-left-color: var(--cinnabar);
}

.type-mark {
  width: 30px;
  height: 30px;
  flex: none;
  display: grid;
  place-items: center;
  border: 1px solid var(--line);
  color: var(--ink-3);
  font-size: 14px;
}

.type-item.active .type-mark {
  border-color: rgba(179, 58, 36, 0.35);
  color: var(--cinnabar);
  background: rgba(179, 58, 36, 0.04);
}

.type-main {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.type-label {
  font-size: 12px;
  color: var(--ink-2);
  letter-spacing: 0.04em;
}

.type-code {
  font-size: 8px;
  color: var(--ink-4);
}

.type-count {
  font-family: var(--font-display);
  font-size: 19px;
  color: var(--ink-3);
}

.type-item.active .type-count {
  color: var(--cinnabar);
}

.dict-panel {
  padding: 22px 24px 16px;
}

.dict-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 20px;
  margin-bottom: 14px;
}

.dict-title {
  margin: 0;
  font-family: var(--font-serif);
  font-size: 22px;
  font-weight: 600;
  letter-spacing: 0.08em;
}

.dict-desc {
  margin: 5px 0 0;
  font-size: 10.5px;
  color: var(--ink-3);
}

.dict-tools {
  display: flex;
  align-items: center;
  gap: 8px;
}

.dict-tools :deep(.el-input) {
  width: 180px;
}

.sort-cell {
  font-size: 9px;
  color: var(--ink-4);
}

.label-cell {
  font-size: 12.5px;
  color: var(--ink);
}

.value-cell {
  display: inline-block;
  font-size: 10px;
  color: var(--ink-3);
  border: 1px solid var(--line-soft);
  padding: 1px 6px;
  background: rgba(24, 21, 16, 0.025);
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

.dict-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 14px;
  padding-top: 12px;
  border-top: 1px solid var(--line-soft);
  font-size: 8.5px;
  letter-spacing: 0.06em;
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

@media (max-width: 1000px) {
  .dict-layout {
    grid-template-columns: 1fr;
  }
  .type-panel {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
  }
  .type-head {
    grid-column: span 2;
  }
}
</style>
