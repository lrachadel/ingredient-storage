import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      redirect: '/ingredientes'
    },
    {
      path: '/ingredientes',
      name: 'ingredientes',
      component: () => import('@/views/IngredientList.vue')
    },
    {
      path: '/ingredientes/novo',
      name: 'ingredientes-novo',
      component: () => import('@/views/IngredientRegister.vue')
    },
    {
      path: '/ingredientes/retirada',
      name: 'ingredientes-retirada',
      component: () => import('@/views/IngredientWithdrawal.vue')
    },
    {
      path: '/volume',
      name: 'volume',
      component: () => import('@/views/VolumeByType.vue')
    },
    {
      path: '/compartimentos',
      name: 'compartimentos',
      component: () => import('@/views/CompartmentAvailability.vue')
    },
    {
      path: '/historico',
      name: 'historico',
      component: () => import('@/views/MovementHistory.vue')
    }
  ]
})

export default router
