<script setup>
import { reactive, ref } from 'vue';
import request from '@/utils/request';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Search, Edit, Delete } from '@element-plus/icons-vue';
import { formatDateTime, resolveUrl, getCurrentUser } from '@/utils/common';

const user = getCurrentUser()
const formRef = ref()

const data = reactive({
    title: '',
    pageNum: 1,
    pageSize: 5,
    total: 0,
    tableData: [],
    form: {},
    dialogFormVisible: false,
    rules: {
        title: [
            { required: true, message: '请填写标题', trigger: 'blur' }
        ],
        content: [
            { required: true, message: '请填写内容', trigger: 'blur' }
        ]
    }
})

const load = () => {
    request.get('/introduction/selectPage', {
        params: {
            pageNum: data.pageNum,
            pageSize: data.pageSize,
            title: data.title
        }
    }).then(res => {
        if (res.code === '200') {
            data.tableData = res.data?.list || []
            data.total = res.data?.total || 0
        } else {
            ElMessage.error(res.message)
        }
    })
}
load()

const handleAdd = () => {
    data.form = { userId: user.userId, title: '', content: '', img: '' }
    data.dialogFormVisible = true
}

const add = () => {
    request.post('/introduction/add', data.form).then(res => {
        if (res.code === '200') {
            ElMessage.success('发布成功')
            data.dialogFormVisible = false
            load()
        } else {
            ElMessage.error(res.message)
        }
    })
}

const update = () => {
    request.put('/introduction/update', data.form).then(res => {
        if (res.code === '200') {
            ElMessage.success('修改成功')
            data.dialogFormVisible = false
            load()
        } else {
            ElMessage.error(res.message)
        }
    })
}

const save = () => {
    formRef.value.validate((valid) => {
        if (!valid) return
        data.form.introductionId ? update() : add()
    })
}

const searchByTitle = () => {
    data.pageNum = 1
    load()
}

const reset = () => {
    data.title = ''
    data.pageNum = 1
    load()
}

const handleEdit = (row) => {
    data.form = JSON.parse(JSON.stringify(row))
    data.dialogFormVisible = true
}

const del = (id) => {
    ElMessageBox.confirm('确定删除这条攻略吗？', '删除确认', { type: 'warning' }).then(() => {
        request.delete('/introduction/delete/' + id).then(res => {
            if (res.code === '200') {
                ElMessage.success('删除成功')
                load()
            } else {
                ElMessage.error(res.message)
            }
        })
    }).catch(() => {})
}

const handleImgSuccess = (res) => {
    if (res.code === '200') {
        data.form.img = res.data
    } else {
        ElMessage.error(res.message)
    }
}
</script>

<template>
    <div>
        <div class="toolbar">
            <el-input clearable style="width:260px;margin-right:8px;" v-model="data.title" placeholder="请输入标题查询" :prefix-icon="Search"></el-input>
            <el-button type="primary" @click="searchByTitle">查询</el-button>
            <el-button type="warning" @click="reset">重置</el-button>
            <el-button type="success" @click="handleAdd">发布攻略</el-button>
        </div>

        <el-table :data="data.tableData" style="width: 100%" border>
            <el-table-column prop="introductionId" label="编号" width="80" />
            <el-table-column prop="title" label="标题" min-width="180" show-overflow-tooltip />
            <el-table-column prop="content" label="内容" min-width="260" show-overflow-tooltip />
            <el-table-column label="图片" width="90">
                <template #default="scope">
                    <el-image
                        v-if="scope.row.img"
                        :src="resolveUrl(scope.row.img)"
                        :preview-src-list="[resolveUrl(scope.row.img)]"
                        :preview-teleported="true"
                        fit="cover"
                        style="width: 48px; height: 48px; border-radius: 4px;"
                    />
                    <span v-else style="color:#c0c4cc;">无</span>
                </template>
            </el-table-column>
            <el-table-column label="发布时间" width="180">
                <template #default="scope">{{ formatDateTime(scope.row.createTime) }}</template>
            </el-table-column>
            <el-table-column label="操作" width="120">
                <template #default="scope">
                    <el-button type="primary" :icon="Edit" circle @click="handleEdit(scope.row)"></el-button>
                    <el-button type="danger" :icon="Delete" circle @click="del(scope.row.introductionId)"></el-button>
                </template>
            </el-table-column>
        </el-table>

        <div style="margin-top:10px;">
            <el-pagination
                v-model:current-page="data.pageNum"
                v-model:page-size="data.pageSize"
                :page-size="data.pageSize"
                layout="total, prev, pager, sizes, next"
                :page-sizes="[5,10,20]"
                :total="data.total"
                @current-change="load"
                @size-change="load"
            />
        </div>

        <el-dialog title="攻略" v-model="data.dialogFormVisible" width="560" destroy-on-close>
            <el-form ref="formRef" :rules="data.rules" :model="data.form" label-width="80px" style="padding: 10px 20px 0 0">
                <el-form-item prop="title" label="标题">
                    <el-input v-model="data.form.title" placeholder="请输入标题" />
                </el-form-item>
                <el-form-item prop="content" label="内容">
                    <el-input type="textarea" :rows="5" v-model="data.form.content" placeholder="请输入内容" />
                </el-form-item>
                <el-form-item label="图片">
                    <div style="display:flex;align-items:center;gap:12px;">
                        <el-image
                            v-if="data.form.img"
                            :src="resolveUrl(data.form.img)"
                            :preview-src-list="[resolveUrl(data.form.img)]"
                            :preview-teleported="true"
                            fit="cover"
                            style="width:64px;height:64px;border-radius:4px;"
                        />
                        <el-upload
                            action="http://localhost:8080/files/upload"
                            :headers="{ token: user.token }"
                            :show-file-list="false"
                            :on-success="handleImgSuccess"
                            accept="image/*"
                        >
                            <el-button type="primary">上传图片</el-button>
                        </el-upload>
                    </div>
                </el-form-item>
            </el-form>
            <template #footer>
                <el-button type="warning" @click="data.dialogFormVisible = false">取消</el-button>
                <el-button type="primary" @click="save">保存</el-button>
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
</style>
