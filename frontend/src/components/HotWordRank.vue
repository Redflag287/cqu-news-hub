<script setup>
import { computed } from 'vue'

const props = defineProps({
  words: { type: Array, default: () => [] },
  limit: { type: Number, default: 40 }
})
const emit = defineEmits(['pick'])

// 后端已按频次降序返回，这里再排一次，保证组件独立可用
const ranked = computed(() => [...props.words]
  .sort((a, b) => (Number(b.weight) || 0) - (Number(a.weight) || 0))
  .slice(0, props.limit)
  .map((w, i) => ({ ...w, rank: i + 1 })))

// 按名次切成前后两段：左列 1~N/2，右列 N/2+1~N（而非逐行交替）
const columns = computed(() => {
  const half = Math.ceil(ranked.value.length / 2)
  return [ranked.value.slice(0, half), ranked.value.slice(half)]
})

const max = computed(() => Math.max(1, ...ranked.value.map(w => Number(w.weight) || 0)))

function barWidth(word) {
  return { width: `${Math.max(4, (Number(word.weight) || 0) / max.value * 100)}%` }
}
</script>

<template>
  <div class="chart-card card">
    <h4>热词 Top 榜
      <span class="tiny muted" style="font-weight:400;margin-left:8px">
        按出现次数排名 · 共 {{ words.length }} 个热词 · 点击词条可直接检索
      </span>
    </h4>

    <div v-if="ranked.length" class="rank-columns">
      <div v-for="(column, ci) in columns" :key="ci" class="rank-column">
        <div v-for="w in column" :key="w.word" class="rank-row"
          :title="`${w.word} · 第 ${w.rank} 名 · 出现 ${w.weight} 次`" @click="emit('pick', w.word)">
          <span class="rank-bar" :style="barWidth(w)"></span>
          <span class="rank-no" :class="'rank-' + w.rank">{{ w.rank }}</span>
          <span class="rank-word">{{ w.word }}</span>
          <span class="rank-count">{{ w.weight }} <small>次</small></span>
        </div>
      </div>
    </div>
    <div v-else class="empty">采集完成后自动生成热词榜</div>
  </div>
</template>

<style scoped>
.rank-columns {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  column-gap: 30px;
}
.rank-column { display: flex; flex-direction: column; min-width: 0; }
.rank-row {
  position: relative;
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 7px 10px;
  border-bottom: 1px dashed var(--line);
  overflow: hidden;
  cursor: pointer;
  transition: background .16s;
}
.rank-row:hover { background: var(--surface-soft); }
.rank-bar {
  position: absolute; left: 0; top: 0; bottom: 0;
  background: rgba(18, 102, 168, .075);
  z-index: 0;
}
.rank-no, .rank-word, .rank-count { position: relative; z-index: 1; }
.rank-no {
  width: 24px; flex: 0 0 24px; text-align: center;
  color: #9aabc0; font-size: 12px; font-weight: 700;
}
.rank-no.rank-1 { color: #c99b3f; font-size: 14px; }
.rank-no.rank-2 { color: #7d93ad; font-size: 14px; }
.rank-no.rank-3 { color: #b88362; font-size: 14px; }
.rank-word {
  flex: 1; min-width: 0; font-size: 13.5px;
  white-space: nowrap; overflow: hidden; text-overflow: ellipsis;
}
.rank-count {
  flex: 0 0 auto; color: var(--brand); font-size: 13px; font-weight: 700;
}
.rank-count small { font-weight: 400; font-size: 11px; color: var(--muted); }
@media (max-width: 760px) {
  .rank-columns { grid-template-columns: 1fr; row-gap: 12px; }
}
</style>
