<template>
    <div>
      <div style="font-size:20px;font-weight:bold;margin-bottom:20px;">
        个人中心
      </div>
      <el-form ref="formRef" :model="data.user" :rules="data.rules" label-width="100px" style="max-width:520px;">
          <el-form-item label="用户名:" prop="userName">
            <el-input v-model="data.user.userName" autocomplete="off" />
          </el-form-item>
          <el-form-item label="昵称:" prop="nickName">
            <el-input v-model="data.user.nickName" autocomplete="off" />
          </el-form-item>
          <el-form-item label="身份:">
            <el-input v-model="data.user.role" autocomplete="off" disabled />
          </el-form-item>
          <el-form-item label="当前密码:" prop="password">
            <el-input v-model="data.user.password" show-password autocomplete="off" placeholder="保存时需输入当前密码" />
          </el-form-item>
          <el-form-item label="头像:">
            <div style="display:flex;align-items:center;gap:12px;">
              <el-image
                v-if="data.user.avatar"
                :src="resolveUrl(data.user.avatar)"
                :preview-src-list="[resolveUrl(data.user.avatar)]"
                :preview-teleported="true"
                fit="cover"
                style="width:64px;height:64px;border-radius:50%;"
              />
              <el-upload
                action="http://localhost:8080/files/upload"
                :headers="{ token: data.user.token }"
                :show-file-list="false"
                :on-success="handleFileSuccess"
                accept="image/*"
              >
                <el-button type="primary">上传头像</el-button>
              </el-upload>
            </div>
          </el-form-item>
        </el-form>
        <div style="margin-top:12px;">
          <el-button type="primary" @click="updata">保存</el-button>
        </div>
    </div>
</template>
<script setup>
import { ElMessage } from 'element-plus';
import { reactive, ref } from 'vue';
import request from '@/utils/request';
import { resolveUrl, getCurrentUser } from '@/utils/common';

const formRef = ref()
const data = reactive({
    user: { ...getCurrentUser(), password: '' },
    rules: {
        userName: [
            { required: true, message: '请填写账号', trigger: 'blur' }
        ],
        nickName: [
            { required: true, message: '请填写昵称', trigger: 'blur' }
        ],
        password: [
            { required: true, message: '请输入当前密码', trigger: 'blur' }
        ]
    }
})

const handleFileSuccess = (res) => {
    if (res.code === '200') {
        data.user.avatar = res.data
        ElMessage.success('头像上传成功，记得点击保存')
    } else {
        ElMessage.error(res.message)
    }
}

const updata = () => {
    formRef.value.validate((valid) => {
        if (!valid) return
        request.put('/user/update', data.user).then(res => {
            if (res.code === '200') {
                // 密码回填本地缓存时清掉，避免明文长期存 localStorage
                const saved = { ...data.user, password: '' }
                localStorage.setItem('code_user', JSON.stringify(saved))
                ElMessage.success('更新成功')
            } else {
                ElMessage.error(res.message || '更新失败')
            }
        })
    })
}
</script>
<style scoped>
</style>
