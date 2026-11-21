<script setup>
import { reactive, ref, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import request from '@/utils/request';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Back, Delete, Edit, Upload } from '@element-plus/icons-vue';
import { resolveUrl, formatSize, getCurrentUser } from '@/utils/common';

const route = useRoute()
const router = useRouter()
const albumId = route.params.albumId
const user = getCurrentUser()
const editFormRef = ref()

const data = reactive({
    album: {},
    photos: [],
    videos: [],
    editDialogVisible: false,
    editForm: { albumId: albumId, albumName: '', albumDesc: '' }
})

const allPhotoUrls = computed(() => data.photos.map(p => resolveUrl(p.photoUrl)))

const loadAlbum = () => {
    request.get('/album/' + albumId).then(res => {
        if (res.code === '200') {
            data.album = res.data || {}
        }
    })
}

const loadPhotos = () => {
    request.get('/photo/list', { params: { albumId } }).then(res => {
        if (res.code === '200') {
            data.photos = res.data || []
        } else {
            ElMessage.error(res.message)
        }
    })
}

const loadVideos = () => {
    request.get('/video/list', { params: { albumId } }).then(res => {
        if (res.code === '200') {
            data.videos = res.data || []
        } else {
            ElMessage.error(res.message)
        }
    })
}

loadAlbum()
loadPhotos()
loadVideos()

const onPhotoSuccess = (res) => {
    if (res.code === '200') {
        ElMessage.success('照片上传成功')
        loadPhotos()
    } else {
        ElMessage.error(res.message)
    }
}

const onVideoSuccess = (res) => {
    if (res.code === '200') {
        ElMessage.success('视频上传成功')
        loadVideos()
    } else {
        ElMessage.error(res.message)
    }
}

const delPhoto = (photo) => {
    ElMessageBox.confirm('删除后将进入回收站，确认删除这张照片吗？', '删除确认', { type: 'warning' }).then(() => {
        request.delete('/photo/' + photo.photoId).then(res => {
            if (res.code === '200') {
                ElMessage.success('已移入回收站')
                loadPhotos()
            } else {
                ElMessage.error(res.message)
            }
        })
    }).catch(() => {})
}

const delVideo = (video) => {
    ElMessageBox.confirm('删除后将进入回收站，确认删除这个视频吗？', '删除确认', { type: 'warning' }).then(() => {
        request.delete('/video/' + video.videoId).then(res => {
            if (res.code === '200') {
                ElMessage.success('已移入回收站')
                loadVideos()
            } else {
                ElMessage.error(res.message)
            }
        })
    }).catch(() => {})
}

const openEdit = () => {
    data.editForm = {
        albumId: albumId,
        albumName: data.album.albumName || '',
        albumDesc: data.album.albumDesc || ''
    }
    data.editDialogVisible = true
}

const saveEdit = () => {
    const { albumId: id, albumName, albumDesc } = data.editForm
    request.put('/album/name', null, { params: { albumId: id, albumName } }).then(res => {
        if (res.code !== '200') {
            ElMessage.error(res.message)
            return
        }
        request.put('/album/desc', null, { params: { albumId: id, albumDesc } }).then(res2 => {
            if (res2.code === '200') {
                ElMessage.success('修改成功')
                data.editDialogVisible = false
                loadAlbum()
            } else {
                ElMessage.error(res2.message)
            }
        })
    })
}
</script>

<template>
    <div>
        <div class="detail-header">
            <el-button :icon="Back" @click="router.push('/home/album')">返回</el-button>
            <div class="detail-title">{{ data.album.albumName || '相册' }}</div>
            <el-button type="primary" :icon="Edit" @click="openEdit">编辑信息</el-button>
        </div>
        <div class="detail-desc" v-if="data.album.albumDesc">{{ data.album.albumDesc }}</div>

        <div class="section">
            <div class="section-header">
                <span class="section-title">照片（{{ data.photos.length }}）</span>
                <el-upload
                    action="http://localhost:8080/photo/upload"
                    :data="{ albumId: albumId }"
                    :headers="{ token: user.token }"
                    :show-file-list="false"
                    accept="image/*"
                    :on-success="onPhotoSuccess"
                >
                    <el-button type="success" :icon="Upload">上传照片</el-button>
                </el-upload>
            </div>

            <el-empty v-if="data.photos.length === 0" description="暂无照片" />
            <div v-else class="photo-grid">
                <div v-for="photo in data.photos" :key="photo.photoId" class="photo-item">
                    <el-image
                        :src="resolveUrl(photo.photoUrl)"
                        :preview-src-list="allPhotoUrls"
                        :initial-index="data.photos.indexOf(photo)"
                        :preview-teleported="true"
                        fit="cover"
                        class="photo-img"
                    />
                    <div class="photo-info">
                        <span class="photo-name" :title="photo.photoName">{{ photo.photoName }}</span>
                        <span class="photo-size">{{ formatSize(photo.photoSizeByte) }}</span>
                    </div>
                    <el-button class="photo-del" type="danger" size="small" :icon="Delete" circle @click="delPhoto(photo)"></el-button>
                </div>
            </div>
        </div>

        <div class="section">
            <div class="section-header">
                <span class="section-title">视频（{{ data.videos.length }}）</span>
                <el-upload
                    action="http://localhost:8080/video/upload"
                    :data="{ albumId: albumId }"
                    :headers="{ token: user.token }"
                    :show-file-list="false"
                    accept="video/*"
                    :on-success="onVideoSuccess"
                >
                    <el-button type="success" :icon="Upload">上传视频</el-button>
                </el-upload>
            </div>

            <el-empty v-if="data.videos.length === 0" description="暂无视频" />
            <div v-else class="video-grid">
                <div v-for="video in data.videos" :key="video.videoId" class="video-item">
                    <video :src="resolveUrl(video.videoUrl)" controls preload="metadata" class="video-player"></video>
                    <div class="video-info">
                        <span class="video-name" :title="video.videoName">{{ video.videoName }}</span>
                        <span class="video-size">{{ formatSize(video.videoSizeByte) }}</span>
                        <el-button type="danger" size="small" :icon="Delete" circle @click="delVideo(video)"></el-button>
                    </div>
                </div>
            </div>
        </div>

        <el-dialog title="编辑相册信息" v-model="data.editDialogVisible" width="480" destroy-on-close>
            <el-form ref="editFormRef" :model="data.editForm" label-width="80px" style="padding: 10px 20px 0 0">
                <el-form-item label="相册名称">
                    <el-input v-model="data.editForm.albumName" placeholder="请输入相册名称" />
                </el-form-item>
                <el-form-item label="相册描述">
                    <el-input type="textarea" :rows="3" v-model="data.editForm.albumDesc" placeholder="请输入相册描述" />
                </el-form-item>
            </el-form>
            <template #footer>
                <el-button type="warning" @click="data.editDialogVisible = false">取消</el-button>
                <el-button type="primary" @click="saveEdit">保存</el-button>
            </template>
        </el-dialog>
    </div>
</template>

<style scoped>
.detail-header {
    display: flex;
    align-items: center;
    gap: 16px;
    margin-bottom: 8px;
}
.detail-title {
    font-size: 22px;
    font-weight: bold;
    flex: 1;
}
.detail-desc {
    color: #909399;
    margin-bottom: 16px;
}
.section {
    margin-top: 24px;
}
.section-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 12px;
}
.section-title {
    font-size: 16px;
    font-weight: bold;
}
.photo-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
    gap: 16px;
}
.photo-item {
    position: relative;
    border: 1px solid #ebeef5;
    border-radius: 6px;
    overflow: hidden;
}
.photo-img {
    width: 100%;
    height: 140px;
    display: block;
}
.photo-info {
    display: flex;
    flex-direction: column;
    padding: 6px 8px;
}
.photo-name {
    font-size: 13px;
    color: #303133;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
}
.photo-size {
    font-size: 12px;
    color: #909399;
}
.photo-del {
    position: absolute;
    top: 6px;
    right: 6px;
}
.video-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
    gap: 16px;
}
.video-item {
    border: 1px solid #ebeef5;
    border-radius: 6px;
    overflow: hidden;
}
.video-player {
    width: 100%;
    height: 160px;
    background: #000;
}
.video-info {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 8px;
}
.video-name {
    flex: 1;
    font-size: 13px;
    color: #303133;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
}
.video-size {
    font-size: 12px;
    color: #909399;
}
</style>
