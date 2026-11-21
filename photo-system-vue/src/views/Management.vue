<script setup>
import request from '@/utils/request';
import { ElMessage } from 'element-plus';
import { reactive } from 'vue';
import { formatDateTime, getCurrentUser } from '@/utils/common';

const data = reactive({
    user: getCurrentUser(),
    noticeData: []
})

const loadNotice = () => {
    request.get('/notice/selectAll').then(res => {
        if (res.code === '200') {
            data.noticeData = res.data || []
        } else {
            ElMessage.error(res.message)
        }
    })
}
loadNotice()
</script>

<template>
    <div>
        <div class="welcome-card">
            <div class="welcome-title">
                {{ data.user?.nickName || data.user?.userName }}，欢迎来到相册管理系统！
            </div>
            <div class="welcome-sub">
                左侧菜单可以管理你的相册，删除的内容会进入回收站，随时可以恢复。
            </div>
        </div>

        <div class="section-title">系统公告</div>
        <el-empty v-if="data.noticeData.length === 0" description="暂无公告" />
        <el-timeline v-else>
            <el-timeline-item
                :timestamp="formatDateTime(item.createTime)"
                color="#0bbc87"
                placement="top"
                v-for="item in data.noticeData"
                :key="item.noticeId"
            >
                <el-card shadow="hover">
                    <h4>{{ item.title }}</h4>
                    <p class="notice-content">{{ item.content }}</p>
                </el-card>
            </el-timeline-item>
        </el-timeline>
    </div>
</template>

<style scoped>
.welcome-card {
    background: linear-gradient(135deg, #693b98 0%, #3f59c9 100%);
    color: #fff;
    border-radius: 8px;
    padding: 24px;
    margin-bottom: 24px;
}
.welcome-title {
    font-size: 22px;
    font-weight: bold;
}
.welcome-sub {
    margin-top: 8px;
    opacity: 0.9;
}
.section-title {
    font-size: 18px;
    font-weight: bold;
    margin-bottom: 16px;
    color: #333;
}
.notice-content {
    color: #666;
    white-space: pre-wrap;
}
</style>
