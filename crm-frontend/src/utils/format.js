export function pad(value) {
  return String(value).padStart(2, '0')
}

export function formatDate(value) {
  if (!value) return '-'
  return String(value).slice(0, 10)
}

export function formatDateTime(value) {
  if (!value) return '-'
  const text = String(value).replace('T', ' ')
  return text.slice(0, 16)
}

export function formatTime(value) {
  if (!value) return '-'
  const text = String(value).replace('T', ' ')
  return text.slice(11, 16)
}

export function money(value) {
  const number = Number(value || 0)
  if (number >= 100000000) return `${(number / 100000000).toFixed(2)} 亿`
  if (number >= 10000) return `${(number / 10000).toFixed(1)} 万`
  return number.toLocaleString('zh-CN')
}

export function moneyFull(value) {
  return `¥ ${Number(value || 0).toLocaleString('zh-CN', { minimumFractionDigits: 0 })}`
}

export function compactNumber(value) {
  const number = Number(value || 0)
  if (number >= 10000) return `${(number / 10000).toFixed(1)}万`
  return number.toLocaleString('zh-CN')
}

export function localDateTimeString(date = new Date()) {
  const d = date instanceof Date ? date : new Date()
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`
}

export function timeAgo(value) {
  if (!value) return '-'
  const time = new Date(String(value).replace(' ', 'T')).getTime()
  if (Number.isNaN(time)) return formatDate(value)
  const diff = Date.now() - time
  const day = 24 * 60 * 60 * 1000
  if (diff < day) return '今天'
  if (diff < day * 2) return '昨天'
  if (diff < day * 7) return `${Math.floor(diff / day)} 天前`
  return formatDate(value)
}

const AVATAR_COLORS = ['#3b342a', '#2c6357', '#8c2a18', '#3d5068', '#7a5c3a', '#5c4a63']

export function avatarColor(name = '') {
  let hash = 0
  for (let i = 0; i < name.length; i += 1) hash = (hash * 31 + name.charCodeAt(i)) % 997
  return AVATAR_COLORS[hash % AVATAR_COLORS.length]
}

export function initialOf(name = '') {
  return name.trim().slice(0, 1) || '客'
}

export function todayLabel() {
  const now = new Date()
  const week = ['日', '一', '二', '三', '四', '五', '六'][now.getDay()]
  return `${now.getFullYear()} 年 ${now.getMonth() + 1} 月 ${now.getDate()} 日 · 星期${week}`
}

export function greeting() {
  const hour = new Date().getHours()
  if (hour < 6) return '夜深了'
  if (hour < 11) return '早上好'
  if (hour < 14) return '中午好'
  if (hour < 18) return '下午好'
  return '晚上好'
}
