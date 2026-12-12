<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getNewsDetail, getRelated, toggleFavorite, proxied } from '../api'
import NewsCard from '../components/NewsCard.vue'

const route = useRoute()
const router = useRouter()
const article = ref(null)
const related = ref([])
const loading = ref(true)
const error = ref('')
const copied = ref(false)

const contentHtml = computed(() => {
  if (!article.value?.content) return '<p>暂无正文</p>'
  return article.value.content.replace(/<img src="([^"]+)"/g, (_, src) => `<img src="${proxied(src)}"`)
})

async function load() {
  loading.value = true
  error.value = ''
  try {
    const id = route.params.id
    const [detail, recs] = await Promise.all([getNewsDetail(id), getRelated(id, 4)])
    article.value = detail
    related.value = recs
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}

async function fav() {
  article.value.favorited = await toggleFavorite(article.value.id)
}

async function favRelated(item) {
  item.favorited = await toggleFavorite(item.id)
}

async function copyLink() {
  try {
    await navigator.clipboard.writeText(window.location.href)
    copied.value = true
    setTimeout(() => { copied.value = false }, 1800)
  } catch { copied.value = false }
}

function goKeyword(word) {
  router.push({ path: '/news', query: { keyword: word } })
}

function printPage() {
  window.print()
}

watch(() => route.params.id, load)
onMounted(load)
</script>

<template>
  <div v-if="loading" class="empty"><span class="spinner"></span> 正在加载正文…</div>
  <div v-else-if="error" class="card empty">加载失败：{{ error }}</div>
  <template v-else-if="article">
    <div class="detail-layout">
      <article class="card article">
        <div class="row" style="margin-bottom:12px">
          <span class="badge">{{ article.categoryName }}</span>
          <span v-if="article.source" class="badge gold">{{ article.source }}</span>
        </div>
        <h1>{{ article.title }}</h1>
        <div class="article-meta spread">
          <span>{{ article.publishDate || '—' }} · {{ article.author ? '文字：' + article.author + ' · ' : '' }}{{ article.viewCount }} 次阅读</span>
          <span class="row">
            <button class="btn ghost small" @click="fav">{{ article.favorited ? '★ 已收藏' : '☆ 收藏' }}</button>
            <button class="btn ghost small" @click="copyLink">{{ copied ? '已复制' : '复制链接' }}</button>
            <button class="btn ghost small" @click="printPage">打印</button>
          </span>
        </div>

        <div v-if="article.summary" class="card" style="padding:14px 18px; background:var(--surface-soft); border-left:3px solid var(--accent); margin:22px 0">
          <b class="tiny">摘要</b>
          <div class="tiny muted">{{ article.summary }}</div>
        </div>

        <!-- 正文由后端清洗后仅保留 p / figure / img，前端直接渲染 -->
        <div class="article-content" v-html="contentHtml"></div>

        <div class="row" style="flex-wrap:wrap;gap:8px;margin-top:28px;border-top:1px solid var(--line);padding-top:18px">
          <span class="tiny muted">关键词：</span>
          <button v-for="word in (article.keywords || '').split(',').filter(Boolean)" :key="word"
            class="badge" style="border:none" @click="goKeyword(word)">{{ word }}</button>
        </div>
        <div class="tiny muted" style="margin-top:14px">
          原文地址：<a :href="article.url" target="_blank" rel="noopener" style="color:var(--brand-2)">{{ article.url }}</a>
        </div>
      </article>

      <aside>
        <div class="card side-card">
          <h4>相关推荐</h4>
          <router-link v-for="item in related" :key="item.id" :to="`/news/${item.id}`" class="side-link">
            {{ item.title }}
          </router-link>
          <div v-if="!related.length" class="muted tiny">暂无推荐</div>
        </div>
        <div class="card side-card">
          <h4>阅读提示</h4>
          <div class="muted tiny">正文来自重庆大学官网，已过滤脚本与样式标签；图片通过本站代理加载，避免防盗链失败。</div>
        </div>
      </aside>
    </div>

    <section v-if="related.length" style="margin-top:32px">
      <div class="section-title"><h2>继续阅读</h2></div>
      <div class="grid news-grid">
        <NewsCard v-for="item in related" :key="item.id" :item="item" @favorite="favRelated" />
      </div>
    </section>
  </template>
</template>
