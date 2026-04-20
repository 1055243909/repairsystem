import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/resident',
    name: 'ResidentLayout',
    component: () => import('../views/resident/ResidentLayout.vue'),
    children: [
      {
        path: 'dashboard',
        name: 'ResidentDashboard',
        component: () => import('../views/resident/Dashboard.vue')
      },
      {
        path: 'chat',
        name: 'ResidentChat',
        component: () => import('../views/resident/Chat.vue')
      },
      {
        path: 'notifications',
        name: 'ResidentNotifications',
        component: () => import('../views/resident/Notifications.vue')
      },
      {
        path: 'forum',
        name: 'ResidentForum',
        component: () => import('../views/forum/Forum.vue')
      },
      {
        path: 'forum/:id',
        name: 'ResidentForumDetail',
        component: () => import('../views/forum/ForumDetail.vue')
      },
      {
        path: 'profile',
        name: 'ResidentProfile',
        component: () => import('../views/resident/Profile.vue')
      },
      {
        path: 'faq',
        name: 'ResidentFaq',
        component: () => import('../views/resident/Faq.vue')
      },
      {
        path: 'assistant',
        name: 'ResidentAssistant',
        component: () => import('../views/assistant/Assistant.vue')
      }
    ]
  },
  {
    path: '/worker',
    name: 'WorkerLayout',
    component: () => import('../views/worker/WorkerLayout.vue'),
    children: [
      {
        path: 'dashboard',
        name: 'WorkerDashboard',
        component: () => import('../views/worker/Dashboard.vue')
      },
      {
        path: 'chat',
        name: 'WorkerChat',
        component: () => import('../views/worker/Chat.vue')
      },
      {
        path: 'notifications',
        name: 'WorkerNotifications',
        component: () => import('../views/worker/Notifications.vue')
      },
      {
        path: 'forum',
        name: 'WorkerForum',
        component: () => import('../views/forum/Forum.vue')
      },
      {
        path: 'forum/:id',
        name: 'WorkerForumDetail',
        component: () => import('../views/forum/ForumDetail.vue')
      },
      {
        path: 'profile',
        name: 'WorkerProfile',
        component: () => import('../views/worker/Profile.vue')
      },
      {
        path: 'faq',
        name: 'WorkerFaq',
        component: () => import('../views/worker/Faq.vue')
      },
      {
        path: 'assistant',
        name: 'WorkerAssistant',
        component: () => import('../views/assistant/Assistant.vue')
      }
    ]
  },
  {
    path: '/admin',
    name: 'AdminLayout',
    component: () => import('../views/admin/AdminLayout.vue'),
    children: [
      {
        path: 'dashboard',
        name: 'AdminDashboard',
        component: () => import('../views/admin/Dashboard.vue')
      },
      {
        path: 'forum',
        name: 'AdminForum',
        component: () => import('../views/forum/Forum.vue')
      },
      {
        path: 'forum/:id',
        name: 'AdminForumDetail',
        component: () => import('../views/forum/ForumDetail.vue')
      },
      {
        path: 'stats',
        name: 'AdminStats',
        component: () => import('../views/admin/Stats.vue')
      },
      {
        path: 'faqs',
        name: 'AdminFaqs',
        component: () => import('../views/admin/FaqManagement.vue')
      },
      {
        path: 'assistant',
        name: 'AdminAssistant',
        component: () => import('../views/assistant/Assistant.vue')
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
