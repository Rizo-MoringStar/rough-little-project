<script setup>
import { reactive, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import {
  HomeFilled,
  Picture,
  Delete,
  Reading,
  Bell,
  UserFilled,
  ArrowDown
} from '@element-plus/icons-vue'
import { resolveUrl, getCurrentUser } from '@/utils/common'

const router = useRouter()
const route = useRoute()

const user = getCurrentUser()
// 是否为管理员
const isAdmin = computed(() => user.role === 'ADMIN')

// 相册详情页时仍高亮“相册”菜单
const activeMenu = computed(() => {
  if (route.path.startsWith('/home/album')) return '/home/album'
  return route.path
})

const logout = () => {
  localStorage.removeItem('code_user')
  router.push('/')
}

const data = reactive({
  user
})
</script>

<template>
  <div class="app-header">
    <span class="header-span">相册管理系统</span>
    <div class="logo-wrapper">
      <img src="@/assets/logo.svg" alt="Logo" class="header-logo" />
    </div>

    <div class="admin-info">
      <el-dropdown>
        <div class="el-dropdown-link">
          <el-image
            v-if="data.user?.avatar"
            :src="resolveUrl(data.user.avatar)"
            :preview-src-list="[resolveUrl(data.user.avatar)]"
            :preview-teleported="true"
            class="admin-avatar"
            fit="cover"
          />
          <img v-else src="@/assets/pictures/user-avatar.png" class="admin-avatar" />
          <span class="admin-name">{{ data.user?.nickName || data.user?.userName }}</span>
          <el-icon class="el-icon--right"><ArrowDown /></el-icon>
        </div>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item @click="router.push('/home/person')">个人信息</el-dropdown-item>
            <el-dropdown-item @click="router.push('/home/updataPassword')">修改密码</el-dropdown-item>
            <el-dropdown-item @click="logout" divided>退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </div>

  <div class="app-content">
    <div class="app-main">
      <el-menu router :default-active="activeMenu" class="side-menu">
        <el-menu-item index="/home/management">
          <el-icon><HomeFilled /></el-icon>
          <span>首页</span>
        </el-menu-item>
        <el-menu-item index="/home/album">
          <el-icon><Picture /></el-icon>
          <span>相册</span>
        </el-menu-item>
        <el-menu-item index="/home/recycle">
          <el-icon><Delete /></el-icon>
          <span>回收站</span>
        </el-menu-item>
        <el-menu-item index="/home/introduction">
          <el-icon><Reading /></el-icon>
          <span>攻略论坛</span>
        </el-menu-item>
        <el-menu-item v-if="isAdmin" index="/home/notice">
          <el-icon><Bell /></el-icon>
          <span>公告管理</span>
        </el-menu-item>
        <el-menu-item v-if="isAdmin" index="/home/admin">
          <el-icon><UserFilled /></el-icon>
          <span>管理员页面</span>
        </el-menu-item>
      </el-menu>
    </div>
    <div class="app-right">
      <RouterView />
    </div>
  </div>
</template>

<style scoped>
.app-header {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  background: linear-gradient(135deg, #693b98 0%, #3f59c9 100%);
  height: 100px;
  z-index: 1000;
  display: flex;
  align-items: center;
}
.header-span {
  color: rgb(255, 255, 255);
  font-size: 20px;
  line-height: 60px;
  margin-left: 20px;
}
.logo-wrapper {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 60px;
  height: 60px;
}
.header-logo {
  width: 40px;
  height: 40px;
}
.app-content {
  width: 100%;
  text-align: left;
  margin-top: 100px;
  display: flex;
}
.app-main {
  text-align: left;
  background-color: #95d788;
}
.side-menu {
  width: 200px;
  margin: 0;
  text-align: left;
  height: calc(100vh - 100px);
  background: linear-gradient(135deg, #643396 0%, #3c59a8 100%);
  border-right: none;
}
/* 顶层菜单项背景色 */
.side-menu :deep(.el-menu-item) {
  background: linear-gradient(135deg, hsl(187, 36%, 48%) 0%, #229993 100%);
  color: #fff;
}
/* 悬停 */
.side-menu :deep(.el-menu-item:hover) {
  background-color: #e0e0e0;
  color: #333;
}
/* 激活菜单项 */
.side-menu :deep(.el-menu-item.is-active) {
  background-color: #409eff;
  color: white;
}
.admin-avatar {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  margin-right: 10px;
  vertical-align: middle;
}
.admin-info {
  display: flex;
  align-items: center;
  margin-left: auto;
  margin-right: 20px;
}
.el-dropdown-link {
  display: flex;
  align-items: center;
  color: #fff;
  cursor: pointer;
  outline: none;
}
.admin-name {
  color: white;
  font-size: 14px;
  margin-right: 4px;
}
.app-right {
  flex: 1;
  height: calc(100vh - 100px);
  display: flex;
  flex-direction: column;
  justify-content: flex-start;
  background-color: #ffffff;
  overflow: auto;
  gap: 24px;
  padding: 24px;
  box-sizing: border-box;
}
</style>
