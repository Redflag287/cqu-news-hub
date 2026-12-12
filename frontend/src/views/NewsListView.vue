<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getNews, getStats, toggleFavorite } from '../api'
import NewsCard from '../components/NewsCard.vue'

const route = useRoute()
const router = useRouter()
const result = ref({ content: [], total: 0, page: 0, size: 12, totalPages: 0 })
const categories = ref([])
const loading = ref(false)
const keywordInput = ref(String(route.query.keyword || ''))
const sortMode = ref('date')

const category = computed(() => String(route.query.category || ''))
const page = computed(() => Number(route.query.page || 0))
const keyword = computed(() => String(route.query.keyword || ''))

async function load() {
  loading.value = true
  try {
    result.value = await getNews({ category: category.value, keyword: keyword.value, page: page.value, size: 12 })
  } finally {
    loading.value = false
  }
}

function applyQuery(patch) {
  router.push({ path: '/news', query: { ...route.query, ...patch } })
}

function pickCategory(code) {
  applyQuery({ category: code, page: 0 })
}

function submitSearch() {
  applyQuery({ keyword: keywordInput.value.trim(), page: 0 })
}

function clearFilters() {
  keywordInput.value = ''
  router.push({ path: '/news', query: {} })
}

async function fav(item) {
  item.favorited = await toggleFavorite(item.id)
}

const shown = computed(() => {
  const list = [...result.value.content]
  if (sortMode.value === 'hot') list.sort((a, b) => (b.viewCount || 0) - (a.viewCount || 0))
  return list
})

watch(() => route.query, () => { keywordInput.value = keyword.value; load() })
onMounted(async () => {
  await load()
  getStats().then(s => { categories.value = s.categories })
})
</script>

<template>
  <div>
    <div class="section-title">
      <h2>校内新闻</h2><span>共 {{ result.total }} 条结果</span>
    </div>

    <div class="card" style="padding:14px 16px; margin-bottom:20px">
      <div class="row" style="flex-wrap:wrap; gap:8px">
        <button class="btn small" :class="!category ? '' : 'ghost'" @click="pickCategory('')">全部</button>
        <button v-for="c in categories" :key="c.code" class="btn small"
          :class="category === c.code ? '' : 'ghost'" @click="pickCategory(c.code)">
          {{ c.name }} · {{ c.count }}
        </button>
      </div>
      <div class="row" style="margin-top:14px; flex-wrap:wrap">
        <input v-model="keywordInput" class="input" style="flex:1;min-width:200px"
          placeholder="输入标题、摘要或关键词…" @keyup.enter="submitSearch" />
        <button class="btn" @click="submitSearch">搜索</button>
        <select v-model="sortMode" class="select">
          <option value="date">按日期</option>
          <option value="hot">按热度</option>
        </select>
        <button class="btn ghost" @click="clearFilters">重置</button>
      </div>
    </div>

    <div v-if="loading" class="empty"><span class="spinner"></span> 加载中…</div>
    <div v-else-if="shown.length" class="grid news-grid">
      <NewsCard v-for="item in shown" :key="item.id" :item="item" @favorite="fav" />
    </div>
    <div v-else class="card empty">没有匹配的新闻，换个关键词试试。</div>

    <div v-if="result.totalPages > 1" class="pager">
      <button class="btn ghost small" :disabled="page <= 0" @click="applyQuery({ page: page - 1 })">上一页</button>
      <span class="muted tiny">第 {{ page + 1 }} / {{ result.totalPages }} 页</span>
      <button class="btn ghost small" :disabled="page >= result.totalPages - 1"
        @click="applyQuery({ page: page + 1 })">下一页</button>
    </div>
  </div>
</template>
