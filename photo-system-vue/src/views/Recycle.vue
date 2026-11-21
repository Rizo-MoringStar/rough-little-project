<script setup>
import { reactive } from 'vue';
import request from '@/utils/request';
import { ElMessage, ElMessageBox } from 'element-plus';
import { RefreshRight, Delete, Picture, VideoCamera } from '@element-plus/icons-vue';
import { formatDateTime, formatSize } from '@/utils/common';

const data = reactive({
    deletedAlbums: [],
    deletedItems: []
})

// 已删除的相册
const loadDeletedAlbums = () => {
    request.get('/album/recycle').then(res => {
        if (res.code === '200') {
            data.deletedAlbums = res.data || []
        } else {
            ElMessage.error(res.message)
        }
    })
}

// 已删除的照片/视频：遍历仍在使用的相册，汇总其回收站内容
const loadDeletedItems = () => {
    request.get('/album/list').then(res => {
        if (res.code !== '200') {
            ElMessage.error(res.message)
            return
        }
        const albums = res.data || []
        const items = []
        if (albums.length === 0) {
            data.deletedItems = []
            return
        }
        Promise.all(albums.map(album => {
            return Promise.all([
                request.get('/photo/recycle', { params: { albumId: album.albumId } }),
                request.get('/video/recycle', { params: { albumId: album.albumId } })
            ]).then(([photoRes, videoRes]) => {
                if (photoRes.code === '200') {
                    (photoRes.data || []).forEach(p => items.push({ ...p, itemType: 'photo', albumName: album.albumName }))
                }
                if (videoRes.code === '200') {
                    (videoRes.data || []).forEach(v => items.push({ ...v, itemType: 'video', albumName: album.albumName }))
                }
            })
        })).then(() => {
            data.deletedItems = items
        })
    })
}

const loadAll = () => {
    loadDeletedAlbums()
    loadDeletedItems()
}
loadAll()

const restoreAlbum = (album) => {
    request.put('/album/restore/' + album.albumId).then(res => {
        if (res.code === '200') {
            ElMessage.success('相册已恢复')
            loadAll()
        } else {
            ElMessage.error(res.message)
        }
    })
}

const permanentDeleteAlbum = (album) => {
    ElMessageBox.confirm(`彻底删除相册「${album.albumName}」后无法恢复，确认删除吗？`, '彻底删除', { type: 'error' }).then(() => {
        request.delete('/album/permanent/' + album.albumId).then(res => {
            if (res.code === '200') {
                ElMessage.success('已彻底删除')
                loadAll()
            } else {
                ElMessage.error(res.message)
            }
        })
    }).catch(() => {})
}

const restoreItem = (item) => {
    const url = item.itemType === 'photo' ? '/photo/restore/' : '/video/restore/'
    const id = item.itemType === 'photo' ? item.photoId : item.videoId
    request.put(url + id).then(res => {
        if (res.code === '200') {
            ElMessage.success('已恢复')
            loadAll()
        } else {
            ElMessage.error(res.message)
        }
    })
}

const permanentDeleteItem = (item) => {
    ElMessageBox.confirm('彻底删除后无法恢复，确认删除吗？', '彻底删除', { type: 'error' }).then(() => {
        const url = item.itemType === 'photo' ? '/photo/permanent/' : '/video/permanent/'
        const id = item.itemType === 'photo' ? item.photoId : item.videoId
        request.delete(url + id).then(res => {
            if (res.code === '200') {
                ElMessage.success('已彻底删除')
                loadAll()
            } else {
                ElMessage.error(res.message)
            }
        })
    }).catch(() => {})
}
</script>

<template>
    <div>
        <div class="section-title">已删除的相册</div>
        <el-empty v-if="data.deletedAlbums.length === 0" description="回收站里没有相册" />
        <el-table v-else :data="data.deletedAlbums" style="width: 100%" border>
            <el-table-column prop="albumName" label="相册名称" min-width="160" />
            <el-table-column label="创建时间" width="180">
                <template #default="scope">{{ formatDateTime(scope.row.createTime) }}</template>
            </el-table-column>
            <el-table-column label="删除时间" width="180">
                <template #default="scope">{{ formatDateTime(scope.row.deleteAt) }}</template>
            </el-table-column>
            <el-table-column label="操作" width="200">
                <template #default="scope">
                    <el-button type="success" size="small" :icon="RefreshRight" @click="restoreAlbum(scope.row)">恢复</el-button>
                    <el-button type="danger" size="small" :icon="Delete" @click="permanentDeleteAlbum(scope.row)">彻底删除</el-button>
                </template>
            </el-table-column>
        </el-table>

        <div class="section-title" style="margin-top:28px;">已删除的照片 / 视频</div>
        <el-empty v-if="data.deletedItems.length === 0" description="回收站里没有照片或视频" />
        <el-table v-else :data="data.deletedItems" style="width: 100%" border>
            <el-table-column label="类型" width="90">
                <template #default="scope">
                    <el-tag :type="scope.row.itemType === 'photo' ? 'primary' : 'success'">
                        <el-icon style="vertical-align:middle;margin-right:4px;">
                            <Picture v-if="scope.row.itemType === 'photo'" />
                            <VideoCamera v-else />
                        </el-icon>
                        {{ scope.row.itemType === 'photo' ? '照片' : '视频' }}
                    </el-tag>
                </template>
            </el-table-column>
            <el-table-column label="名称" min-width="200">
                <template #default="scope">
                    {{ scope.row.itemType === 'photo' ? scope.row.photoName : scope.row.videoName }}
                </template>
            </el-table-column>
            <el-table-column prop="albumName" label="所属相册" min-width="140" />
            <el-table-column label="大小" width="110">
                <template #default="scope">
                    {{ formatSize(scope.row.itemType === 'photo' ? scope.row.photoSizeByte : scope.row.videoSizeByte) }}
                </template>
            </el-table-column>
            <el-table-column label="删除时间" width="180">
                <template #default="scope">{{ formatDateTime(scope.row.deleteAt) }}</template>
            </el-table-column>
            <el-table-column label="操作" width="200">
                <template #default="scope">
                    <el-button type="success" size="small" :icon="RefreshRight" @click="restoreItem(scope.row)">恢复</el-button>
                    <el-button type="danger" size="small" :icon="Delete" @click="permanentDeleteItem(scope.row)">彻底删除</el-button>
                </template>
            </el-table-column>
        </el-table>
    </div>
</template>

<style scoped>
.section-title {
    font-size: 16px;
    font-weight: bold;
    margin-bottom: 12px;
    color: #303133;
}
</style>
