export const CUSTOMER_LEVELS = {
  A: { label: '重点客户', short: 'A', tone: 'cinnabar' },
  B: { label: '重要客户', short: 'B', tone: 'gold' },
  C: { label: '普通客户', short: 'C', tone: 'jade' },
  D: { label: '潜在客户', short: 'D', tone: 'muted' }
}

export const CUSTOMER_STATUS = {
  FOLLOWING: { label: '跟进中', tone: 'jade' },
  POTENTIAL: { label: '潜在', tone: 'gold' },
  WON: { label: '已成交', tone: 'ink' },
  LOST: { label: '已流失', tone: 'muted' }
}

export const STAGES = [
  { code: 'CONTACT', name: '初步接触', short: '接触', color: '#8a8172', probability: 15 },
  { code: 'NEED', name: '需求确认', short: '需求', color: '#a98652', probability: 35 },
  { code: 'PROPOSAL', name: '方案报价', short: '方案', color: '#b8703f', probability: 55 },
  { code: 'NEGOTIATION', name: '商务谈判', short: '谈判', color: '#b33a24', probability: 80 },
  { code: 'WON', name: '赢单', short: '赢单', color: '#2c6357', probability: 100 },
  { code: 'LOST', name: '输单', short: '输单', color: '#b5ab9b', probability: 0 }
]

export const CLUE_STATUS = {
  NEW: { label: '新线索', tone: 'cinnabar' },
  FOLLOWING: { label: '跟进中', tone: 'gold' },
  CONVERTED: { label: '已转化', tone: 'jade' },
  INVALID: { label: '无效', tone: 'muted' }
}

export const SERVICE_STATUS = {
  PENDING: { label: '待分配', tone: 'cinnabar' },
  PROCESSING: { label: '处理中', tone: 'gold' },
  ARCHIVED: { label: '已归档', tone: 'jade' }
}

export const PRIORITY = {
  URGENT: { label: '紧急', tone: 'cinnabar' },
  NORMAL: { label: '普通', tone: 'muted' },
  LOW: { label: '低', tone: 'jade' }
}

export const FOLLOW_TYPES = ['电话沟通', '上门拜访', '微信沟通', '线上会议', '客户接待']

export const stageOf = (code) => STAGES.find((s) => s.code === code) || STAGES[0]

export const stageColor = (code) => stageOf(code).color
