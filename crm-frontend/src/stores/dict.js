import { defineStore } from 'pinia'
import { groupedDicts } from '@/api/system'

export const useDictStore = defineStore('dict', {
  state: () => ({
    grouped: {},
    loaded: false,
    loading: null
  }),
  actions: {
    async load(force = false) {
      if (this.loaded && !force) return this.grouped
      if (this.loading && !force) return this.loading
      this.loading = groupedDicts()
        .then((data) => {
          this.grouped = data || {}
          this.loaded = true
          return this.grouped
        })
        .finally(() => {
          this.loading = null
        })
      return this.loading
    },
    options(type) {
      return (this.grouped[type] || []).map((item) => ({
        label: item.dictLabel,
        value: item.dictValue
      }))
    },
    label(type, value) {
      const found = (this.grouped[type] || []).find(
        (item) => item.dictValue === value || item.dictLabel === value
      )
      return found ? found.dictLabel : value || '-'
    }
  }
})
