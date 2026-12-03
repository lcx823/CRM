<template>
  <span class="badge" :class="`badge--${tone}`">
    <i v-if="dot" class="dot"></i>
    {{ label }}
  </span>
</template>

<script setup>
defineProps({
  label: { type: String, default: '' },
  tone: { type: String, default: 'muted' },
  dot: { type: Boolean, default: true }
})
</script>
