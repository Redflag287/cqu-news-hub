<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getStats, getCrawlLogs } from '../api'
import StatCard from '../components/StatCard.vue'
import TrendChart from '../components/TrendChart.vue'
import HotWordRank from '../components/HotWordRank.vue'
import DonutChart from '../components/DonutChart.vue'

const router = useRouter()
const stats = ref(null)
const logs = ref([])
const loading = ref(true)

function shortTime(value) {
  return value ? String(value).replace('T', ' ').slice(0, 19) : '—'
}

onMounted(async () => {
  try {
    const [s, l] = await Promise.all([getStats(), getCrawlLogs()])
    stats.value = s
    logs.value = l
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <div>
    <div v-if="loading" class="empty"><span class="spinner"></span> 加载统计数据…</div>
    <template v-else-if="stats">
      <div class="section-title"><h2>数据看板</h2><span>全部指标来自本地数据库实时聚合</span></div>
      <div class="grid stat-grid">
        <StatCard label="新闻总量" :value="stats.totalArticles" icon="▤" />
        <StatCard label="累计阅读" :value="stats.totalViews" icon="◉" />
        <StatCard label="关键词" :value="stats.keywords.length" icon="✳" />
        <StatCard label="采集状态" :value="stats.crawling ? '采集中' : '空闲'" icon="↻"
          :hint="stats.lastCrawlTime ? '上次完成：' + shortTime(stats.lastCrawlTime) : '尚未采集'" />
      </div>

      <div class="grid" style="grid-template-columns: 1.45fr 1fr; margin-top:18px; align-items:start">
        <TrendChart :points="stats.trend" />
        <DonutChart :items="stats.categories" @pick="code => router.push({ path: '/news', query: { category: code } })" />
      </div>
      <div style="margin-top:18px">
        <HotWordRank :words="stats.keywords" :limit="60"
          @pick="word => router.push({ path: '/news', query: { keyword: word } })" />
      </div>

      <section style="margin-top:30px">
        <div class="section-title"><h2>采集日志</h2><span>最近 20 次执行记录</span></div>
        <div class="card" style="overflow:hidden">
          <table>
            <thead>
              <tr><th>栏目</th><th>开始时间</th><th>结束时间</th><th>发现</th><th>新增</th><th>失败</th><th>状态</th></tr>
            </thead>
            <tbody>
              <tr v-for="log in logs" :key="log.id">
                <td>{{ log.categoryName }}</td>
                <td class="muted">{{ shortTime(log.startTime) }}</td>
                <td class="muted">{{ shortTime(log.endTime) }}</td>
                <td>{{ log.totalFound }}</td>
                <td><b style="color:var(--success)">{{ log.newCount }}</b></td>
                <td>{{ log.failedCount }}</td>
                <td>
                  <span class="badge" :style="log.status === 'SUCCESS' ? 'background:#e6f5ef;color:#2e8b6b' : 'background:#fdecec;color:#c94f4f'">
                    {{ log.status }}
                  </span>
                </td>
              </tr>
              <tr v-if="!logs.length"><td colspan="7" class="empty">暂无采集记录</td></tr>
            </tbody>
          </table>
        </div>
      </section>
    </template>
  </div>
</template>
