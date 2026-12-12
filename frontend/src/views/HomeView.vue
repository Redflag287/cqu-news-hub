<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getStats, getRecent, toggleFavorite } from '../api'
import StatCard from '../components/StatCard.vue'
import NewsCard from '../components/NewsCard.vue'
import TrendChart from '../components/TrendChart.vue'
import HotWordRank from '../components/HotWordRank.vue'
import DonutChart from '../components/DonutChart.vue'

const router = useRouter()
const stats = ref(null)
const latest = ref([])
const loading = ref(true)

async function fav(item) {
  item.favorited = await toggleFavorite(item.id)
}

function goKeyword(word) {
  router.push({ path: '/news', query: { keyword: word } })
}

onMounted(async () => {
  try {
    const [s, r] = await Promise.all([getStats(), getRecent(30)])
    stats.value = s
    latest.value = r.slice(0, 6)
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <div>
    <div v-if="loading" class="empty"><span class="spinner"></span> 正在加载新闻数据…</div>

    <template v-else>
      <section class="hero">
        <h1>一眼读懂重大新闻</h1>
        <p>自动采集重庆大学官网重大新闻、焦点新闻、综合新闻与媒体报道，提供检索、订阅、收藏与热点分析。</p>
        <div class="hero-meta">
          <div><span>已收录新闻</span><strong>{{ stats.totalArticles }}</strong></div>
          <div><span>近 7 日新增</span><strong>{{ stats.weekCount }}</strong></div>
          <div><span>关键词条数</span><strong>{{ stats.keywords.length }}</strong></div>
          <div><span>数据状态</span><strong style="font-size:16px">{{ stats.crawling ? '采集中…' : '已同步' }}</strong></div>
        </div>
      </section>

      <div class="grid stat-grid" style="margin-top:20px">
        <StatCard label="新闻总量" :value="stats.totalArticles" icon="▤" hint="覆盖 3 个校内栏目" />
        <StatCard label="累计阅读" :value="stats.totalViews" icon="◉" hint="本地阅读计数" />
        <StatCard label="今日发布" :value="stats.todayCount" icon="✦" hint="按官网发布日期" />
        <StatCard label="我的收藏" :value="stats.favoriteCount" icon="★" hint="仅当前浏览器" />
      </div>

      <section style="margin-top:32px">
        <div class="section-title"><h2>最新动态</h2><span>按官网发布时间排序</span></div>
        <div v-if="latest.length" class="grid news-grid">
          <NewsCard v-for="item in latest" :key="item.id" :item="item" @favorite="fav" />
        </div>
        <div v-else class="card empty">尚无数据，请到「采集管理」触发一次采集。</div>
      </section>

      <div class="grid" style="grid-template-columns: 1.45fr 1fr; margin-top:32px; align-items:start">
        <TrendChart :points="stats.trend" />
        <DonutChart :items="stats.categories" @pick="code => router.push({ path: '/news', query: { category: code } })" />
      </div>

      <div style="margin-top:18px">
        <HotWordRank :words="stats.keywords" :limit="40" @pick="goKeyword" />
      </div>
    </template>
  </div>
</template>
