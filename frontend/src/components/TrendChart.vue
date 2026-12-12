<script setup>
import { computed } from 'vue'

const props = defineProps({ points: { type: Array, default: () => [] } })

const max = computed(() => Math.max(1, ...props.points.map(p => Number(p.count) || 0)))
const geometry = computed(() => {
  const pts = props.points
  if (pts.length < 2) return { line: '', area: '', dots: [] }
  const w = 640, h = 170, pad = 16
  const coords = pts.map((p, i) => ({
    x: pad + i * (w - pad * 2) / (pts.length - 1),
    y: h - pad - (Number(p.count) / max.value) * (h - pad * 2),
    ...p
  }))
  const line = coords.map((c, i) => `${i ? 'L' : 'M'}${c.x.toFixed(1)},${c.y.toFixed(1)}`).join(' ')
  const area = `${line} L${coords.at(-1).x.toFixed(1)},${h - pad} L${coords[0].x.toFixed(1)},${h - pad} Z`
  return { line, area, dots: coords, w, h, pad }
})

function shortDate(date) {
  return date ? String(date).slice(5).replace('-', '/') : ''
}
</script>

<template>
  <div class="chart-card card">
    <h4>近 30 天发文趋势</h4>
    <svg v-if="points.length > 1" :viewBox="`0 0 ${geometry.w} ${geometry.h}`" style="width:100%;height:190px">
      <defs>
        <linearGradient id="trendFill" x1="0" y1="0" x2="0" y2="1">
          <stop offset="0%" stop-color="#1266a8" stop-opacity=".28" />
          <stop offset="100%" stop-color="#1266a8" stop-opacity="0" />
        </linearGradient>
      </defs>
      <g v-for="i in 4" :key="i">
        <line :x1="geometry.pad" :x2="geometry.w - geometry.pad"
          :y1="geometry.pad + (i - 1) * (geometry.h - 2 * geometry.pad) / 3"
          :y2="geometry.pad + (i - 1) * (geometry.h - 2 * geometry.pad) / 3"
          stroke="#e8eef6" stroke-width="1" />
      </g>
      <path :d="geometry.area" fill="url(#trendFill)" />
      <path :d="geometry.line" fill="none" stroke="#1266a8" stroke-width="2.2" stroke-linejoin="round" />
      <circle v-for="(d, i) in geometry.dots" :key="i" :cx="d.x" :cy="d.y" r="2.6" fill="#c99b3f">
        <title>{{ d.date }}：{{ d.count }} 条</title>
      </circle>
      <text v-for="(d, i) in geometry.dots.filter((_, idx) => idx % 6 === 0)" :key="'t' + i"
        :x="d.x" :y="geometry.h - 2" text-anchor="middle" font-size="10" fill="#8b9bb0">
        {{ shortDate(d.date) }}
      </text>
    </svg>
    <div v-else class="empty">暂无趋势数据</div>
  </div>
</template>
