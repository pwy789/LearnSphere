import { createRouter, createWebHistory } from 'vue-router'
import Login from '@/views/Login/Login.vue'
import Layout from '@/views/Layout/Layout.vue'
const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      component: Layout,
      redirect: '/manage',
      children: [

        {
          path: '/myResource',
          component: () => import('@/views/MyResource/MyResource.vue')
        },
        {
          path: '/create',
          component: () => import('@/views/Create/Create.vue')
        },
        {
          path: '/draft',
          component: () => import('@/views/Draft/Draft.vue')
        },
        {
          path: '/manage',
          component: () => import('@/views/Manage/Manage.vue')
        },
        {
          path: '/exam',
          component: () => import('@/views/Exam/Exam.vue')
        },
        {
          path: '/exam/QuestionBank',
          component: () => import('@/views/Exam/QuestionBank/QuestionBank.vue')
        }
      ]
    },
    {
      path: '/login',
      component: Login,

    },

  ],
})

export default router
