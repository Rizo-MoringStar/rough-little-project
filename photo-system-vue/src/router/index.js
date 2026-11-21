import { createRouter, createWebHashHistory } from 'vue-router'

const routes = [
    {
        path: '/',
        name: 'login',
        component: () => import('@/views/Login.vue')
    },
    {
        path: '/register',
        name: 'register',
        component: () => import('@/views/Register.vue')
    },
    {
        path: '/home',
        name: 'home',
        component: () => import('@/views/Home.vue'),
        redirect: '/home/management',
        children: [
            {
                path: 'management',
                name: 'management',
                component: () => import('@/views/Management.vue'),
                meta: { title: '首页' }
            },
            {
                path: 'album',
                name: 'album',
                component: () => import('@/views/Album.vue'),
                meta: { title: '相册' }
            },
            {
                path: 'album/:albumId',
                name: 'albumDetail',
                component: () => import('@/views/AlbumDetail.vue'),
                meta: { title: '相册详情' }
            },
            {
                path: 'recycle',
                name: 'recycle',
                component: () => import('@/views/Recycle.vue'),
                meta: { title: '回收站' }
            },
            {
                path: 'introduction',
                name: 'introduction',
                component: () => import('@/views/Introduction.vue'),
                meta: { title: '攻略论坛' }
            },
            {
                path: 'notice',
                name: 'notice',
                component: () => import('@/views/Notice.vue'),
                meta: { title: '公告管理', requireAdmin: true }
            },
            {
                path: 'admin',
                name: 'admin',
                component: () => import('@/views/Admin.vue'),
                meta: { title: '管理员页面', requireAdmin: true }
            },
            {
                path: 'person',
                name: 'person',
                component: () => import('@/views/Person.vue'),
                meta: { title: '个人信息' }
            },
            {
                path: 'updataPassword',
                name: 'updataPassword',
                component: () => import('@/views/UpdataPassword.vue'),
                meta: { title: '修改密码' }
            }
        ]
    }
]

const router = createRouter({
    history: createWebHashHistory(),
    routes
})

// 全局前置守卫：未登录拦截 + 管理员页面权限校验
router.beforeEach((to, _from, next) => {
    const isHome = to.path.startsWith('/home')
    if (!isHome) {
        // 已登录用户访问登录/注册页时，直接跳首页
        if ((to.path === '/' || to.path === '/register')) {
            const user = JSON.parse(localStorage.getItem('code_user') || '{}')
            if (user.userId) {
                return next('/home')
            }
        }
        return next()
    }

    const user = JSON.parse(localStorage.getItem('code_user') || '{}')
    if (!user.userId) {
        // 未登录，回登录页
        return next('/')
    }
    if (to.meta.requireAdmin && user.role !== 'ADMIN') {
        // 非管理员访问管理页面，回首页
        return next('/home/management')
    }
    next()
})

export default router
