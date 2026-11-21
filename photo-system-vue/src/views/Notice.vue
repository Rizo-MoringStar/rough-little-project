<script setup>
import { reactive, ref } from 'vue';
import request from '@/utils/request';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Search, Edit, Delete } from '@element-plus/icons-vue';
import { formatDateTime } from '@/utils/common';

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
            { required: true, message: '请填写公告标题', trigger: 'blur' }
        ],
        content: [
            { required: true, message: '请填写公告内容', trigger: 'blur' }
        ]
    }
})

const load = () => {
    request.get('/notice/selectPage', {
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
    data.form = {}
    data.dialogFormVisible = true
}

const add = () => {
    request.post('/notice/add', data.form).then(res => {
        if (res.code === '200') {
            ElMessage.success('新增成功')
            data.dialogFormVisible = false
            load()
        } else {
            ElMessage.error(res.message)
        }
    })
}

const update = () => {
    request.put('/notice/update', data.form).then(res => {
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
        data.form.noticeId ? update() : add()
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

const resetForm = () => {
    data.form = {}
    formRef.value?.resetFields()
}

const handleEdit = (row) => {
    data.form = JSON.parse(JSON.stringify(row))
    data.dialogFormVisible = true
}

const del = (noticeId) => {
    ElMessageBox.confirm('确定删除这条公告吗？', '删除确认', { type: 'warning' }).then(() => {
        request.delete('/notice/delete/' + noticeId).then(res => {
            if (res.code === '200') {
                ElMessage.success('删除成功')
                load()
            } else {
                ElMessage.error(res.message)
            }
        })
    }).catch(() => {})
}
</script>

<template>
    <div>
        <div class="card" style="margin-bottom: 10px;">
            <el-input clearable style="width:260px;margin-right: 8px;" v-model="data.title" placeholder="请输入标题查询" :prefix-icon="Search"></el-input>
            <el-button type="primary" @click="searchByTitle">查询</el-button>
            <el-button type="warning" @click="reset">重置</el-button>
            <el-button type="success" @click="handleAdd">新增公告</el-button>
        </div>

        <div class="table">
            <el-table :data="data.tableData" style="width: 100%" border>
                <el-table-column prop="noticeId" label="编号" width="80" />
                <el-table-column prop="title" label="公告标题" width="200" />
                <el-table-column prop="content" label="公告内容" show-overflow-tooltip />
                <el-table-column label="发布时间" width="180">
                    <template #default="scope">
                        {{ formatDateTime(scope.row.createTime) }}
                    </template>
                </el-table-column>
                <el-table-column label="操作" width="120">
                    <template #default="scope">
                        <el-button type="primary" :icon="Edit" circle @click="handleEdit(scope.row)"></el-button>
                        <el-button type="danger" :icon="Delete" circle @click="del(scope.row.noticeId)"></el-button>
                    </template>
                </el-table-column>
            </el-table>
        </div>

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

        <el-dialog title="公告" v-model="data.dialogFormVisible" @closed="resetForm" width="500" destroy-on-close>
            <el-form ref="formRef" :rules="data.rules" :model="data.form" label-width="80px" style="padding: 10px 20px 0 0">
                <el-form-item prop="title" label="公告标题">
                    <el-input v-model="data.form.title" autocomplete="off" placeholder="请输入公告标题" />
                </el-form-item>
                <el-form-item prop="content" label="公告内容">
                    <el-input type="textarea" :rows="4" v-model="data.form.content" autocomplete="off" placeholder="请输入公告内容" />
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
.card {
    display: flex;
    align-items: center;
}
</style>
