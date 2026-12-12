import { createRouter, createWebHistory } from 'vue-router'
import HomeView from './views/HomeView.vue'
import NewsListView from './views/NewsListView.vue'
import DetailView from './views/DetailView.vue'
import StatsView from './views/StatsView.vue'
import FavoritesView from './views/FavoritesView.vue'
import HistoryView from './views/HistoryView.vue'
import AdminView from './views/AdminView.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', component: HomeView, meta: { title: '首页' } },
    { path: '/news', component: NewsListView, meta: { title: '新闻' } },
    { path: '/news/:id', component: DetailView, meta: { title: '详情' } },
    { path: '/stats', component: StatsView, meta: { title: '数据看板' } },
    { path: '/favorites', component: FavoritesView, meta: { title: '我的收藏' } },
    { path: '/history', component: HistoryView, meta: { title: '浏览历史' } },
    { path: '/admin', component: AdminView, meta: { title: '采集管理' } },
    { path: '/:pathMatch(.*)*', redirect: '/' }
  ],
  scrollBehavior() { return { top: 0 } }
})

router.afterEach((to) => {
  document.title = (to.meta.title ? to.meta.title + ' · ' : '') + '重大新闻汇'
})

export default router
