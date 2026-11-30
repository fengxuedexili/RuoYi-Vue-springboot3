import { createRouter, createWebHistory } from 'vue-router'


const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'home',
      component: () => import('@/views/HomeView.vue'),
    },

    // 登录页面
    {path: '/login',name: 'login',component: () => import('@/views/LoginView.vue'),},
    // 注册页面
    {path: '/register',name: 'register',component: () => import('@/views/RegisterView.vue'),},

    // 图片管理
    // {path: '/image-management',name: 'image-management',component: () => import('@/views/ImageManagement.vue'),},

//AboutView 关于我们
    {path: '/about',name: 'about',component: () => import('@/views/about/AboutView.vue'),},
    {path: '/about-1',name: 'about-1',component: () => import('@/views/about/about-1.vue'),},
    {path: '/about-2',name: 'about-2',component: () => import('@/views/about/about-2.vue'),},
    {path: '/about-3',name: 'about-3',component: () => import('@/views/about/about-3.vue'),},
    {path: '/about-4',name: 'about-4',component: () => import('@/views/about/about-4.vue'),},

// 产品中心
    {path: '/product',name: 'product',component: () => import('@/views/product/index.vue'),},
//http://localhost:8080/system/product/list
//http://localhost:8080/system/product/list?categoryId=6
     

    
    // 产品详情
    {path: '/product/:id',name: 'product-detail',component: () => import('@/views/product/ProductDetail.vue'),},

    // 新闻资讯
    {path: '/news',name: 'news',component: () => import('@/views/news/index.vue'),},
    {path: '/news/:id',name: 'news-detail',component: () => import('@/views/news/NewsDetail.vue'),},

    // 文件上传测试
    {path: '/upload-test',name: 'upload-test',component: () => import('@/views/UploadTest.vue'),},

  ],
})

export default router
