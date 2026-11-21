<template>
    <div>
      <div class="card" style="margin-bottom: 10px;">
        <el-input clearable style="width:260px;margin-right: 8px;" v-model="data.name" placeholder="请输入账号或昵称查询" :prefix-icon="Search"></el-input>
        <el-button type="primary" @click="searchByName">查询</el-button>
        <el-button type="warning" @click="reset">重置</el-button>
        <el-button type="success" @click="handleAdd">添加</el-button>
      </div>

      <div class="card" style="margin-bottom: 10px;">
        <el-button type="danger" @click="deleteBatch">批量删除</el-button>
        <el-button type="info" @click="exportData">批量导出</el-button>
        <el-upload
          style="display: inline-block;margin-left: 10px;"
          action="http://localhost:8080/user/import"
          :headers="{ token: data.user.token }"
          :show-file-list="false"
          :on-success="handleImportSuccess"
        >
          <el-button type="success">批量导入</el-button>
        </el-upload>
      </div>

      <div class="table">
        <el-table :data="data.tableData" style="width: 100%" border @selection-change="handleSelectionChange">
          <el-table-column type="selection" width="55" />
          <el-table-column prop="userId" label="编号" width="80" />
          <el-table-column prop="userName" label="账号" width="140" />
          <el-table-column prop="nickName" label="昵称" width="140" />
          <el-table-column prop="password" label="密码" />
          <el-table-column prop="role" label="身份" width="100" />
          <el-table-column prop="avatar" label="头像" width="100">
            <template #default="scope">
              <el-image
                v-if="scope.row.avatar"
                :src="resolveUrl(scope.row.avatar)"
                :preview-src-list="[resolveUrl(scope.row.avatar)]"
                :preview-teleported="true"
                fit="cover"
                style="width: 40px; height: 40px; border-radius: 50%; display: block;"
              />
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120">
            <template #default="scope">
              <el-button type="primary" :icon="Edit" circle @click="handleEdit(scope.row)"></el-button>
              <el-button type="danger" :icon="Delete" circle @click="del(scope.row.userId)"></el-button>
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
    </div>

    <el-dialog title="用户" v-model="data.dialogFormVisible" @closed="resetForm" width="500" destroy-on-close>
      <el-form ref="formRef" :rules="data.rules" :model="data.form" label-width="80px" style="padding: 10px 20px 0 0">
        <el-form-item prop="userName" label="账号:">
          <el-input v-model="data.form.userName" autocomplete="off" />
        </el-form-item>
        <el-form-item prop="password" label="密码:">
          <el-input v-model="data.form.password" autocomplete="off" />
        </el-form-item>
        <el-form-item prop="nickName" label="昵称:">
          <el-input v-model="data.form.nickName" autocomplete="off" />
        </el-form-item>
        <el-form-item prop="role" label="身份:">
          <el-select v-model="data.form.role" style="width:100%">
            <el-option label="GUEST" value="GUEST" />
            <el-option label="ADMIN" value="ADMIN" />
          </el-select>
        </el-form-item>
        <el-form-item prop="avatar" label="头像:">
          <el-upload
            action="http://localhost:8080/files/upload"
            :headers="{ token: data.user.token }"
            :on-success="handleFileSuccess"
            :show-file-list="false"
            accept="image/*"
          >
            <el-button type="primary">上传头像</el-button>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button type="warning" @click="data.dialogFormVisible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
</template>

<script setup>
import { reactive, ref } from 'vue'
import request from '@/utils/request';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Search, Edit, Delete } from '@element-plus/icons-vue';
import { resolveUrl, getCurrentUser } from '@/utils/common';

const formRef = ref()

const data = reactive({
    name: null,
    pageNum: 1,
    pageSize: 5,
    total: 0,
    tableData: [],
    dialogFormVisible: false,
    form: {
        userId: '',
        userName: '',
        password: '',
        nickName: '',
        email: '',
        avatar: '',
        role: ''
    },
    rows: [],
    rules: {
        userName: [
            { required: true, message: '请填写账号', trigger: 'blur' }
        ],
        password: [
            { required: true, message: '请填写密码', trigger: 'blur' }
        ],
        nickName: [
            { required: true, message: '请填写昵称', trigger: 'blur' }
        ],
        role: [
            { required: true, message: '请选择身份', trigger: 'change' }
        ]
    },
    user: getCurrentUser()
})

const load = () => {
    request.get('/user/selectPage', {
        params: {
            pageNum: data.pageNum,
            pageSize: data.pageSize
        }
    }).then(res => {
        if (res.code === '200') {
            data.tableData = res.data.list || []
            data.total = res.data.total || 0
        } else {
            ElMessage.error(res.message)
        }
    }).catch(() => {})
}
load()

const selectName = () => {
    request.get('/user/selectUserByName', {
        params: {
            pageNum: data.pageNum,
            pageSize: data.pageSize,
            name: data.name
        }
    }).then(res => {
        if (res.code === '200') {
            data.tableData = res.data.list || []
            data.total = res.data.total || 0
        } else {
            ElMessage.error(res.message)
        }
    }).catch(() => {})
}

const searchByName = () => {
    data.pageNum = 1
    selectName()
}

const reset = () => {
    data.name = null
    data.pageNum = 1
    load()
}

const resetForm = () => {
    data.form = {
        userId: '',
        userName: '',
        password: '',
        nickName: '',
        email: '',
        avatar: '',
        role: ''
    }
}

const handleAdd = () => {
    resetForm()
    data.dialogFormVisible = true
}

const add = () => {
    request.post('/user/add', data.form).then(res => {
        if (res.code === '200') {
            data.dialogFormVisible = false
            ElMessage.success('新增成功')
            load()
        } else {
            ElMessage.error(res.message)
        }
    })
}

const handleEdit = (row) => {
    data.form = JSON.parse(JSON.stringify(row))
    data.dialogFormVisible = true
}

const update = () => {
    request.put('/user/update', data.form).then(res => {
        if (res.code === '200') {
            data.dialogFormVisible = false
            ElMessage.success('修改成功')
            load()
        } else {
            ElMessage.error(res.message)
        }
    })
}

const save = () => {
    formRef.value.validate((valid) => {
        if (!valid) return
        data.form.userId ? update() : add()
    })
}

const del = (userId) => {
    ElMessageBox.confirm('该行数据删除后无法恢复，确认删除吗？', '删除确认', { type: 'warning' }).then(() => {
        request.delete('/user/delete/' + userId).then(res => {
            if (res.code === '200') {
                ElMessage.success('删除成功')
                load()
            } else {
                ElMessage.error(res.message)
            }
        })
    }).catch(() => {})
}

const handleSelectionChange = (rows) => {
    data.rows = rows
}

const deleteBatch = () => {
    if (data.rows.length === 0) {
        ElMessage.warning('未选择数据')
        return
    }
    ElMessageBox.confirm('批量删除后无法恢复，确定要批量删除吗？', '批量删除确认', { type: 'warning' }).then(() => {
        request.delete('/user/deleteBatch', { data: data.rows }).then(res => {
            if (res.code === '200') {
                ElMessage.success('批量删除成功')
                load()
            } else {
                ElMessage.error(res.message)
            }
        })
    }).catch(() => {})
}

const exportData = () => {
    // 导出接口需要 token，通过 query 参数携带（拦截器会从参数里读取）
    window.open('http://localhost:8080/user/export?token=' + (data.user.token || ''))
}

const handleImportSuccess = (res) => {
    if (res.code === '200') {
        ElMessage.success('批量导入成功')
        load()
    } else {
        ElMessage.error(res.message)
    }
}

const handleFileSuccess = (res) => {
    if (res.code === '200') {
        data.form.avatar = res.data
    } else {
        ElMessage.error(res.message)
    }
}
</script>

<style scoped>
.card {
    display: flex;
    align-items: center;
}
</style>
