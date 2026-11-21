<script setup>
import { reactive, ref } from 'vue';
import request from '@/utils/request';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Search, Plus, Delete, Edit, Picture } from '@element-plus/icons-vue';
import { resolveUrl, formatDateTime } from '@/utils/common';
import { useRouter } from 'vue-router';

const router = useRouter()
const formRef = ref()
const editFormRef = ref()

const data = reactive({
    keyword: '',
    albums: [],
    dialogFormVisible: false,
    editDialogVisible: false,
    form: { albumName: '', albumDesc: '' },
    editForm: { albumId: null, albumName: '', albumDesc: '' },
    rules: {
        albumName: [
            { required: true, message: '请填写相册名称', trigger: 'blur' }
        ]
    }
})

const load = () => {
    request.get('/album/list').then(res => {
        if (res.code === '200') {
            data.albums = (res.data || []).map(a => ({
                ...a,
                photoCount: 0,
                videoCount: 0,
                cover: ''
            }))
            enrichAlbums(data.albums)
        } else {
            ElMessage.error(res.message)
        }
    })
}
load()

// 为每个相册补充封面（第一张照片）和照片/视频数量
const enrichAlbums = (albums) => {
    albums.forEach(a => {
        request.get('/photo/list', { params: { albumId: a.albumId } }).then(r => {
            if (r.code === '200') {
                a.photoCount = (r.data || []).length
                if (a.photoCount > 0) a.cover = r.data[0].photoUrl
            }
        })
        request.get('/video/list', { params: { albumId: a.albumId } }).then(r => {
            if (r.code === '200') {
                a.videoCount = (r.data || []).length
            }
        })
    })
}

const search = () => {
    request.get('/album/search', { params: { albumName: data.keyword } }).then(res => {
        if (res.code === '200') {
            data.albums = (res.data || []).map(a => ({
                ...a,
                photoCount: 0,
                videoCount: 0,
                cover: ''
            }))
            enrichAlbums(data.albums)
        } else {
            ElMessage.error(res.message)
        }
    })
}

const reset = () => {
    data.keyword = ''
    load()
}

const handleAdd = () => {
    data.form = { albumName: '', albumDesc: '' }
    data.dialogFormVisible = true
}

const add = () => {
    formRef.value.validate((valid) => {
        if (!valid) return
        request.post('/album/add', data.form).then(res => {
            if (res.code === '200') {
                ElMessage.success('相册创建成功')
                data.dialogFormVisible = false
                load()
            } else {
                ElMessage.error(res.message)
            }
        })
    })
}

const handleEdit = (album) => {
    data.editForm = {
        albumId: album.albumId,
        albumName: album.albumName,
        albumDesc: album.albumDesc
    }
    data.editDialogVisible = true
}

const saveEdit = () => {
    editFormRef.value.validate((valid) => {
        if (!valid) return
        const { albumId, albumName, albumDesc } = data.editForm
        // 两个接口都调用；都成功后再刷新
        request.put('/album/name', null, { params: { albumId, albumName } }).then(res => {
            if (res.code !== '200') {
                ElMessage.error(res.message)
                return
            }
            request.put('/album/desc', null, { params: { albumId, albumDesc } }).then(res2 => {
                if (res2.code === '200') {
                    ElMessage.success('修改成功')
                    data.editDialogVisible = false
                    load()
                } else {
                    ElMessage.error(res2.message)
                }
            })
        })
    })
}

const del = (album) => {
    ElMessageBox.confirm(`删除相册「${album.albumName}」后将进入回收站，确认删除吗？`, '删除确认', { type: 'warning' }).then(() => {
        request.delete('/album/' + album.albumId).then(res => {
            if (res.code === '200') {
                ElMessage.success('已移入回收站')
                load()
            } else {
                ElMessage.error(res.message)
            }
        })
    }).catch(() => {})
}

const goDetail = (album) => {
    router.push(`/home/album/${album.albumId}`)
}
</script>

<template>
    <div>
        <div class="toolbar">
            <el-input clearable style="width:260px;margin-right:8px;" v-model="data.keyword" placeholder="请输入相册名称" :prefix-icon="Search" @keyup.enter="search"></el-input>
            <el-button type="primary" @click="search">搜索</el-button>
            <el-button type="warning" @click="reset">重置</el-button>
            <el-button type="success" :icon="Plus" @click="handleAdd">添加相册</el-button>
        </div>

        <el-empty v-if="data.albums.length === 0" description="还没有相册，点击右上角添加一个吧" />
        <div v-else class="album-grid">
            <div v-for="album in data.albums" :key="album.albumId" class="album-card" @click="goDetail(album)">
                <div class="album-cover">
                    <el-image v-if="album.cover" :src="resolveUrl(album.cover)" fit="cover" class="cover-img" />
                    <el-icon v-else class="cover-empty"><Picture /></el-icon>
                </div>
                <div class="album-body">
                    <div class="album-name" :title="album.albumName">{{ album.albumName }}</div>
                    <div class="album-desc" :title="album.albumDesc">{{ album.albumDesc || '暂无描述' }}</div>
                    <div class="album-meta">
                        <span>{{ album.photoCount }} 张照片</span>
                        <span>{{ album.videoCount }} 个视频</span>
                        <span>{{ formatDateTime(album.createTime).slice(0, 10) }}</span>
                    </div>
                    <div class="album-actions" @click.stop>
                        <el-button type="primary" size="small" :icon="Edit" @click="handleEdit(album)">编辑</el-button>
                        <el-button type="danger" size="small" :icon="Delete" @click="del(album)">删除</el-button>
                    </div>
                </div>
            </div>
        </div>

        <!-- 新增相册 -->
        <el-dialog title="添加相册" v-model="data.dialogFormVisible" width="480" destroy-on-close>
            <el-form ref="formRef" :rules="data.rules" :model="data.form" label-width="80px" style="padding: 10px 20px 0 0">
                <el-form-item prop="albumName" label="相册名称">
                    <el-input v-model="data.form.albumName" placeholder="请输入相册名称" />
                </el-form-item>
                <el-form-item label="相册描述">
                    <el-input type="textarea" :rows="3" v-model="data.form.albumDesc" placeholder="请输入相册描述（可选）" />
                </el-form-item>
            </el-form>
            <template #footer>
                <el-button type="warning" @click="data.dialogFormVisible = false">取消</el-button>
                <el-button type="primary" @click="add">确定</el-button>
            </template>
        </el-dialog>

        <!-- 编辑相册 -->
        <el-dialog title="编辑相册" v-model="data.editDialogVisible" width="480" destroy-on-close>
            <el-form ref="editFormRef" :rules="data.rules" :model="data.editForm" label-width="80px" style="padding: 10px 20px 0 0">
                <el-form-item prop="albumName" label="相册名称">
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
.toolbar {
    display: flex;
    align-items: center;
    margin-bottom: 16px;
}
.album-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
    gap: 20px;
}
.album-card {
    border: 1px solid #ebeef5;
    border-radius: 8px;
    overflow: hidden;
    cursor: pointer;
    transition: box-shadow 0.2s, transform 0.2s;
    background: #fff;
}
.album-card:hover {
    box-shadow: 0 6px 18px rgba(0, 0, 0, 0.12);
    transform: translateY(-3px);
}
.album-cover {
    height: 150px;
    background: #f0f2f5;
    display: flex;
    align-items: center;
    justify-content: center;
}
.cover-img {
    width: 100%;
    height: 100%;
}
.cover-empty {
    font-size: 48px;
    color: #c0c4cc;
}
.album-body {
    padding: 12px;
}
.album-name {
    font-size: 16px;
    font-weight: bold;
    color: #303133;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
}
.album-desc {
    font-size: 13px;
    color: #909399;
    height: 40px;
    margin-top: 4px;
    overflow: hidden;
}
.album-meta {
    display: flex;
    justify-content: space-between;
    font-size: 12px;
    color: #606266;
    margin: 8px 0;
}
.album-actions {
    display: flex;
    gap: 8px;
}
</style>
