import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/User'
import Layout from '@/views/Layout/Layout.vue'
import Index from '@/views/Index/Index.vue'
import { layer } from '@layui/layui-vue'
const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      component: Layout,
      redirect: '/index',
      children: [
        {
          path: '/index',
          component: Index
        },
        {
          path: '/course',
          component: () => import('@/views/Course/Course.vue')
        },
        {
          path: '/courseDetail/:id',
          component: () => import('@/views/CourseDetail/CourseDetail.vue')
        },
        {
          path: '/courseSearch',
          component: () => import('@/views/CourseSearch/CourseSearch.vue')
        },
        {
          path: '/confirmOrder',
          component: () => import('@/views/ConfirmOrder/ConfirmOrder.vue')
        },
        {
          path: '/teacher/detail/:id',
          component: () => import('@/views/TeacherDetail/TeacherDetail.vue')
        },
        {
          path: '/student/detail',
          component: () => import('@/views/StudentDetail/StudentDetail.vue')
        }
      ]
    },
    {
      path: '/ai',
      component: () => import('@/views/AI/AILayout/AILayout.vue'),
      redirect: '/ai/chat/new',
      children: [
        {
          path: '/ai/chat/:id?',
          component: () => import('@/views/AI/Chat/Chat.vue'),
        },
        {
          path: '/ai/chat/thread/list',
          component: () => import('@/views/AI/List/List.vue'),
        },
        {
          path: '/ai/chat/new',
          component: () => import('@/views/AI/NewChat/NewChat.vue'),
        },
        {
          path: '/ai/chat/create-image',
          component: () => import('@/views/AI/CreateImage/CreateImage.vue'),
        }
      ]
    },
    {
      path: '/personalCenter',
      component: () => import('@/views/PersonalCenter/PersonalCenterLayout/PersonalCenterLayout.vue'),
      redirect: '/personalCenter/myCourse',
      children: [
        {
          path: '/personalCenter/accountManage',
          component: () => import('@/views/PersonalCenter/AccountManage/AccountManage.vue')
        },
        {
          path: '/personalCenter/myCourse',
          component: () => import('@/views/PersonalCenter/MyCourse/MyCourse.vue'),
          meta: { transitionName: 'fade' }
        },
        {
          path: '/personalCenter/myCourseDetail/:id',
          component: () => import('@/views/PersonalCenter/MyCourseDetail/MyCourseDetail.vue')
        },
        {
          path: '/personalCenter/Order',
          component: () => import('@/views/PersonalCenter/Order/Order.vue'),
          meta: { transitionName: 'flip' }
        },
        {
          path: '/personalCenter/myExam/:id',
          component: () => import('@/views/PersonalCenter/MyExam/MyExam.vue')
        },
        {
          path: '/personalCenter/notes:id(.*)',
          component: () => import('@/views/PersonalCenter/Note/Note.vue')
        }
      ]
    },
    {
      path: '/coursePlay/:id',
      component: () => import('@/views/CoursePlay/CoursePlay.vue')
    },
    {
      path: '/doExam',
      component: () => import('@/views/PersonalCenter/DoExam/DoExam.vue')
    },
    {
      path: '/viewExam',
      component: () => import('@/views/PersonalCenter/ViewExam/ViewExam.vue')
    }

  ]

})
router.beforeEach((to, _, next) => {
  if (to.path.indexOf('/personalCenter') === -1) return next()

  //这些路径是个人中心页面,都是需要登录才能访问的,这里通过路由守卫统一校验
  const userStore = useUserStore()
  if (!userStore.doubleToken) {
    layer.confirm('请先登录！', {
      btn: [
        {
          text: '去登录',
          callback: (id) => {
            router.replace('/index')
            layer.close(id)
          }
        }
      ],
      title: '温馨提示',
      closeBtn: false
    })
    return next(false); // 关键：阻止路由继续执行
  }
  next()
})
export default router
