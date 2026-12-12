<script setup>
import { ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'

const router = useRouter()
const route = useRoute()
const keyword = ref('')

const links = [
  { to: '/', label: '首页' },
  { to: '/news', label: '新闻' },
  { to: '/stats', label: '数据看板' },
  { to: '/favorites', label: '收藏' },
  { to: '/history', label: '足迹' },
  { to: '/admin', label: '采集管理' }
]

function search() {
  router.push({ path: '/news', query: { keyword: keyword.value } })
}
</script>

<template>
  <header class="site-header">
    <div class="container header-inner">
      <router-link to="/" class="brand">
        <div class="brand-mark">重</div>
        <div class="brand-text">
          <strong>重大新闻汇</strong>
          <small>CQU NEWS HUB</small>
        </div>
      </router-link>

      <nav class="nav">
        <router-link v-for="link in links" :key="link.to" :to="link.to"
          :class="{ active: link.to === '/' ? route.path === '/' : route.path.startsWith(link.to) }">
          {{ link.label }}
        </router-link>
      </nav>

      <form class="header-search" @submit.prevent="search">
        <input v-model="keyword" placeholder="搜索校内新闻…" aria-label="搜索新闻" />
        <button class="icon-btn" type="submit" title="搜索">⌕</button>
      </form>
    </div>
  </header>

  <main class="container page">
    <router-view v-slot="{ Component }">
      <transition name="fade" mode="out-in">
        <component :is="Component" />
      </transition>
    </router-view>
  </main>

  <footer class="container tiny muted" style="padding: 0 0 28px; text-align: center">
    重大新闻汇 · 基于 Spring Boot + Vue 3 的校内新闻聚合与智能分析平台 · 数据来源：重庆大学官网
  </footer>
</template>

<style scoped>
.fade-enter-active, .fade-leave-active { transition: opacity .18s; }
.fade-enter-from, .fade-leave-to { opacity: 0; }
</style>
