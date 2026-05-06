import { createRouter, createWebHistory } from 'vue-router'
import DetailView from '@/views/DetailView.vue'
import ImportView from '@/views/ImportView.vue'
import StatisticsView from '@/views/StatisticsView.vue'
import LogView from '@/views/LogView.vue'

const routes = [
  { path: '/', redirect: '/details' },
  { path: '/details', component: DetailView, meta: { title: '送货明细' } },
  { path: '/import', component: ImportView, meta: { title: '数据导入' } },
  { path: '/statistics', component: StatisticsView, meta: { title: '统计看板' } },
  { path: '/logs', component: LogView, meta: { title: '变更日志' } }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.afterEach((to) => {
  document.title = `${to.meta.title || ''} — 食堂送货管理`
})

export default router