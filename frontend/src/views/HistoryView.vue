<script setup>
import { ref, onMounted } from 'vue'
import { getHistory } from '../api'

const result = ref({ content: [], total: 0, page: 0, totalPages: 0 })
const loading = ref(true)

async function load(page = 0) {
  loading.value = true
  try { result.value = await getHistory(page, 12) } finally { loading.value = false }
}
onMounted(() => load())
</script>

<template>
  <div>
    <div class="section-title"><h2>浏览足迹</h2><span>最近阅读过的新闻</span></div>
    <div v-if="loading" class="empty"><span class="spinner"></span> 加载中…</div>
    <div v-else-if="result.content.length" class="card">
      <router-link v-for="item in result.content" :key="item.id" :to="`/news/${item.id}`" class="list-item">
        <img v-if="item.coverImage" :src="'/api/media/image?url=' + encodeURIComponent(item.coverImage)" :alt="item.title" />
        <div style="flex:1">
          <h4>{{ item.title }}</h4>
          <p>{{ item.publishDate }} · {{ item.categoryName }} · {{ item.source || '校内新闻' }}</p>
        </div>
      </router-link>
    </div>
    <div v-else class="card empty">还没有阅读记录。</div>
    <div v-if="result.totalPages > 1" class="pager">
      <button class="btn ghost small" :disabled="result.page <= 0" @click="load(result.page - 1)">上一页</button>
      <span class="muted tiny">第 {{ result.page + 1 }} / {{ result.totalPages }} 页</span>
      <button class="btn ghost small" :disabled="result.page >= result.totalPages - 1" @click="load(result.page + 1)">下一页</button>
    </div>
  </div>
</template>
