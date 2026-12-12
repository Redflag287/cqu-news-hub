<script setup>
import { computed } from 'vue'

const props = defineProps({ items: { type: Array, default: () => [] } })
const emit = defineEmits(['pick'])
const colors = ['#0b3d78', '#1266a8', '#c99b3f']

const total = computed(() => props.items.reduce((sum, i) => sum + Number(i.count || 0), 0) || 1)
const segments = computed(() => {
  let offset = 0
  return props.items.map((item, index) => {
    const portion = Number(item.count || 0) / total.value * 100
    const seg = { ...item, offset, portion, color: colors[index % colors.length] }
    offset += portion
    return seg
  })
})
</script>

<template>
  <div class="chart-card card">
    <h4>栏目分布</h4>
    <div class="row" style="align-items:center;gap:22px">
      <svg viewBox="0 0 120 120" style="width:120px;height:120px;flex:0 0 120px">
        <circle cx="60" cy="60" r="42" fill="none" stroke="#edf1f7" stroke-width="16" />
        <circle v-for="seg in segments" :key="seg.code" cx="60" cy="60" r="42" fill="none"
          :stroke="seg.color" stroke-width="16"
          :stroke-dasharray="`${seg.portion * 2.6389} ${264 - seg.portion * 2.6389}`"
          :stroke-dashoffset="-seg.offset * 2.6389"
          transform="rotate(-90 60 60)" />
        <text x="60" y="57" text-anchor="middle" font-size="18" font-weight="700" fill="#0b3d78">{{ total }}</text>
        <text x="60" y="72" text-anchor="middle" font-size="9" fill="#8b9bb0">条新闻</text>
      </svg>
      <div class="donut-legend" style="flex:1">
        <div v-for="seg in segments" :key="seg.code" style="cursor:pointer" @click="emit('pick', seg.code)">
          <i :style="{ background: seg.color }"></i>{{ seg.name }}
          <b style="float:right">{{ seg.count }}</b>
        </div>
        <div v-if="!segments.length" class="muted tiny">暂无数据</div>
      </div>
    </div>
  </div>
</template>
