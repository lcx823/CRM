<template>
  <span class="avatar" :class="{ 'avatar--sm': size === 'sm', 'avatar--lg': size === 'lg' }"
    :style="{ background: avatarColor(name) }" :title="name">
    {{ initialOf(name) }}
  </span>
</template>

<script setup>
import { avatarColor, initialOf } from '@/utils/format'

defineProps({
  name: { type: String, default: '' },
  size: { type: String, default: 'md' }
})
</script>
