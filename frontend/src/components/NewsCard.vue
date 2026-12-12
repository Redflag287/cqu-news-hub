<script setup>
import { proxied } from '../api'

defineProps({ item: { type: Object, required: true } })
defineEmits(['favorite'])

function formatDate(value) {
  return value ? String(value).slice(0, 10) : '—'
}
</script>

<template>
  <article class="card news-card">
    <router-link :to="`/news/${item.id}`" class="news-cover">
      <img v-if="item.coverImage" :src="proxied(item.coverImage)" :alt="item.title" loading="lazy" />
      <div v-else class="no-img">CQU NEWS</div>
    </router-link>
    <div class="news-body">
      <div class="row" style="margin-bottom:6px">
        <span class="badge">{{ item.categoryName || '校内新闻' }}</span>
        <span v-if="item.source" class="tiny muted">{{ item.source }}</span>
      </div>
      <h3><router-link :to="`/news/${item.id}`">{{ item.title }}</router-link></h3>
      <p>{{ item.summary || '暂无摘要' }}</p>
      <div class="news-foot">
        <span>{{ formatDate(item.publishDate) }} · {{ item.viewCount || 0 }} 次阅读</span>
        <button class="star" :class="{ on: item.favorited }" :title="item.favorited ? '取消收藏' : '收藏'"
          @click="$emit('favorite', item)">{{ item.favorited ? '★' : '☆' }}</button>
      </div>
    </div>
  </article>
</template>
