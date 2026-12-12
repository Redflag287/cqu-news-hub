<script setup>
defineProps({
  label: String,
  value: [String, Number],
  hint: String,
  icon: { type: String, default: '◆' }
})
</script>

<template>
  <div class="card stat-card">
    <div class="spread">
      <div>
        <div class="label">{{ label }}</div>
        <div class="value">{{ value }}</div>
        <div v-if="hint" class="tiny muted">{{ hint }}</div>
      </div>
      <div style="font-size:30px;opacity:.16">{{ icon }}</div>
    </div>
  </div>
</template>
