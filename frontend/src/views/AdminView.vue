<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { getCrawlStatus, getCrawlLogs, runCrawl } from '../api'

const status = ref(null)
const logs = ref([])
const message = ref('')
const busy = ref(false)
let timer = null

function shortTime(value) {
  return value ? String(value).replace('T', ' ').slice(0, 19) : '—'
}

async function refresh() {
  try {
    const [s, l] = await Promise.all([getCrawlStatus(), getCrawlLogs()])
    status.value = s
    logs.value = l
  } catch (e) {
    message.value = e.message
  }
}

async function start() {
  busy.value = true
  message.value = ''
  try {
    const result = await runCrawl()
    message.value = result
    await refresh()
  } catch (e) {
    message.value = e.message
  } finally {
    busy.value = false
  }
}

onMounted(() => {
  refresh()
  timer = setInterval(refresh, 4000)
})
onUnmounted(() => clearInterval(timer))
</script>

<template>
  <div>
    <div class="section-title"><h2>采集管理</h2><span>手动触发 / 定时任务 / 运行日志</span></div>

    <div class="grid" style="grid-template-columns: 1fr 1fr; align-items:start">
      <div class="card chart-card">
        <h4>采集状态</h4>
        <div class="spread" style="margin:12px 0">
          <div>
            <div class="tiny muted">当前状态</div>
            <div style="font-size:20px;font-weight:700;color:var(--brand)">
              {{ status?.running ? '采集中…' : '空闲' }}
            </div>
          </div>
          <span v-if="status?.running" class="spinner"></span>
          <span v-else class="badge" style="background:#e6f5ef;color:#2e8b6b">READY</span>
        </div>
        <div class="tiny muted">最近一次开始：{{ shortTime(status?.lastLog?.startTime) }}</div>
        <div class="tiny muted">最近一次结束：{{ shortTime(status?.lastLog?.endTime) }}</div>
        <div class="tiny muted" style="margin:6px 0 16px">结果：{{ status?.lastLog?.message || '暂无记录' }}</div>
        <button class="btn" :disabled="busy || status?.running" @click="start">
          {{ busy ? '正在启动…' : '立即采集全部栏目' }}
        </button>
        <div v-if="message" class="tiny muted" style="margin-top:10px">{{ message }}</div>
      </div>

      <div class="card chart-card">
        <h4>数据与导出</h4>
        <div class="row" style="flex-wrap:wrap;gap:8px;margin:12px 0">
          <a class="btn ghost small" href="/api/feed/rss.xml" target="_blank">RSS 订阅源</a>
          <a class="btn ghost small" href="/api/export/news.csv">导出全部 CSV</a>
          <a class="btn ghost small" href="/actuator/health" target="_blank">健康检查</a>
        </div>
        <div class="tiny muted" style="line-height:1.9">
          默认每天 07:00 自动增量采集；启动时也会同步一次。<br />
          采集采用 URL 唯一约束去重，重复运行不会产生重复新闻。<br />
          配置见 <code>application.yml</code> 的 <code>cqu.news</code> 节点。
        </div>
      </div>
    </div>

    <section style="margin-top:28px">
      <div class="section-title"><h2>运行日志</h2></div>
      <div class="card" style="overflow:hidden">
        <table>
          <thead><tr><th>栏目</th><th>开始</th><th>结束</th><th>发现</th><th>新增</th><th>失败</th><th>状态</th><th>说明</th></tr></thead>
          <tbody>
            <tr v-for="log in logs" :key="log.id">
              <td>{{ log.categoryName }}</td>
              <td class="muted">{{ shortTime(log.startTime) }}</td>
              <td class="muted">{{ shortTime(log.endTime) }}</td>
              <td>{{ log.totalFound }}</td><td>{{ log.newCount }}</td><td>{{ log.failedCount }}</td>
              <td>{{ log.status }}</td>
              <td class="muted tiny">{{ log.message }}</td>
            </tr>
            <tr v-if="!logs.length"><td colspan="8" class="empty">暂无记录</td></tr>
          </tbody>
        </table>
      </div>
    </section>
  </div>
</template>
