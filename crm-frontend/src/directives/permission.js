import { useAuthStore } from '@/stores/auth'

export default {
  mounted(el, binding) {
    const auth = useAuthStore()
    const value = binding.value
    const required = Array.isArray(value) ? value : [value]
    if (required.length && !required.some((p) => auth.hasPerm(p))) {
      el.parentNode && el.parentNode.removeChild(el)
    }
  }
}
