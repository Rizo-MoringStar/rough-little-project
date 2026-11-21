<template>
    <div class="card">
      <div style="font-size:20px;font-weight:bold;margin-bottom:20px;">
        修改密码
      </div>
      <el-form ref="formRef" :model="data.user" label-width="80px" :rules="data.rule" style="max-width:460px;">
        <el-form-item prop="password" label="原密码">
          <el-input size="large" show-password v-model="data.user.password" placeholder="请输入原密码" autocomplete="off" :prefix-icon="Lock"></el-input>
        </el-form-item>
        <el-form-item prop="newpassword" label="新密码">
          <el-input size="large" show-password v-model="data.user.newpassword" placeholder="请输入新密码" autocomplete="off" :prefix-icon="Lock"></el-input>
        </el-form-item>
        <el-form-item prop="confirmpassword" label="确认密码">
          <el-input size="large" show-password v-model="data.user.confirmpassword" placeholder="请再次输入新密码" autocomplete="off" :prefix-icon="Lock"></el-input>
        </el-form-item>
      </el-form>
      <div style="text-align: center;">
        <el-button type="primary" @click="updatapassword">保存</el-button>
      </div>
    </div>
</template>
<script setup>
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Lock } from '@element-plus/icons-vue'
import request from '@/utils/request'
import { useRouter } from 'vue-router'

const router = useRouter()
const formRef = ref()

const validateConfirm = (_rule, value, callback) => {
    if (value === '') {
        callback(new Error('请再次输入新密码'))
    } else if (value !== data.user.newpassword) {
        callback(new Error('两次输入的新密码不一致'))
    } else {
        callback()
    }
}

const data = reactive({
    user: {
        password: '',
        newpassword: '',
        confirmpassword: ''
    },
    rule: {
        password: [
            { required: true, message: '请输入原密码', trigger: 'blur' }
        ],
        newpassword: [
            { required: true, message: '请输入新密码', trigger: 'blur' }
        ],
        confirmpassword: [
            { required: true, message: '请再次输入新密码', trigger: 'blur' },
            { validator: validateConfirm, trigger: 'blur' }
        ]
    }
})

const updatapassword = () => {
    formRef.value.validate((valid) => {
        if (!valid) return
        request.post('/user/updatapassword', data.user).then(res => {
            if (res.code === '200') {
                ElMessage.success('修改成功，即将重新登录')
                setTimeout(() => {
                    localStorage.removeItem('code_user')
                    router.push('/')
                }, 800)
            } else {
                ElMessage.error(res.message)
            }
        })
    })
}
</script>
<style scoped>
</style>
