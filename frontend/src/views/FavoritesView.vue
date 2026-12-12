<script setup>
import { ref, onMounted } from 'vue'
import { getFavorites, toggleFavorite } from '../api'
import NewsCard from '../components/NewsCard.vue'

const result = ref({ content: [], total: 0, page: 0, totalPages: 0 })
const loading = ref(true)

async function load(page = 0) {
  loading.value = true
  try { result.value = await getFavorites(page, 12) } finally { loading.value = false }
}

async function fav(item) {
  item.favorited = await toggleFavorite(item.id)
  if (!item.favorited) load(result.value.page)
}
onMounted(() => load())
</script>

<template>
  <div>
    <div class="section-title"><h2>我的收藏</h2><span>保存在当前浏览器，无需登录</span></div>
    <div v-if="loading" class="empty"><span class="spinner"></span> 加载中…</div>
    <div v-else-if="result.content.length" class="grid news-grid">
      <NewsCard v-for="item in result.content" :key="item.id" :item="item" @favorite="fav" />
    </div>
    <div v-else class="card empty">还没有收藏。在新闻卡片点击 ☆ 即可加入。</div>
    <div v-if="result.totalPages > 1" class="pager">
      <button class="btn ghost small" :disabled="result.page <= 0" @click="load(result.page - 1)">上一页</button>
      <span class="muted tiny">第 {{ result.page + 1 }} / {{ result.totalPages }} 页</span>
      <button class="btn ghost small" :disabled="result.page >= result.totalPages - 1" @click="load(result.page + 1)">下一页</button>
    </div>
  </div>
</template>
