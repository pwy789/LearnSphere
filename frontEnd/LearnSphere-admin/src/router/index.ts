import { createRouter, createWebHistory } from 'vue-router'
import Layout from '@/views/Layout/Layout.vue'
import Login from '@/views/Login/Login.vue'
import Statistics from '@/views/Statistics/Statistics.vue'
const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      component: Layout,
      redirect: '/statistics',
      children: [
        {
          path: '/statistics',
          component: Statistics
        },
        {
          path: '/category',
          component: () => import('@/views/Category/Category.vue')
        },
        {
          path: '/courseReview',
          component: () => import('@/views/CourseReview/CourseReview.vue')
        },
        {
          path: '/examReview',
          component: () => import('@/views/ExamReview/ExamReview.vue')
        },
        {
          path: '/courseManage',
          component: () => import('@/views/CourseManage/CourseManage.vue')
        },
        {
          path: '/staff',
          component: () => import('@/views/Staff/Staff.vue')
        },
        {
          path: '/student',
          component: () => import('@/views/Student/Student.vue')
        },
        {
          path: '/orderManage',
          component: () => import('@/views/OrderManage/OrderManage.vue')
        },
        {
          path: '/vectorStore',
          component: () => import('@/views/VectorStore/VectorStore.vue')
        }

      ]
    },
    {
      path: '/login',
      component: Login
    },
    {
      path: '/coursePlay/:id',
      component: () => import('@/views/CoursePlay/CoursePlay.vue')
    }
  ],
})

export default router
