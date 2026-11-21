<template>
    <div class="bg">
        <div style="width: 350px;height:420px;background-color:white; opacity: 0.7;border-radius: 5px; box-shadow: 0 0 10px rgba(0,0,0,0.1);padding: 20px;">
          <el-form ref="formRef" :rules="data.rules" :model="data.form" style="padding:20px 0">
          <div style="margin-bottom: 40px;text-align: center; font-weight: bold;font-size: 24px;">
            欢迎注册相册管理系统
          </div>
          <el-form-item prop="userName">
            <el-input size="large" v-model="data.form.userName" autocomplete="off" :prefix-icon="User" placeholder="请输入账号"/>
          </el-form-item>
          <el-form-item prop="password">
            <el-input size="large" show-password type="password" v-model="data.form.password" autocomplete="off" :prefix-icon="Lock" placeholder="请输入密码"/>
          </el-form-item>
          <el-form-item prop="confirmPassword">
            <el-input size="large" show-password type="password" v-model="data.form.confirmPassword" autocomplete="off" :prefix-icon="Lock" placeholder="请再次确认密码"/>
          </el-form-item>
          <div style="margin-bottom: 20px;">
            <el-button style="width: 100%;" size="large" type="info" @click="Register">注册</el-button>
          </div>
          <div style="text-align: right;">
            <router-link to="/" style="color: blueviolet;">已有账号？去登录</router-link>
          </div>
          </el-form>
        </div>
    </div>
</template>
<script setup>
import request from '@/utils/request';
import { ElMessage } from 'element-plus';
import { reactive, ref } from 'vue';
import { User, Lock } from '@element-plus/icons-vue';
import { useRouter } from 'vue-router'

const router = useRouter()

const validatePass = (_rule, value, callback) => {
    if (value === '') {
        callback(new Error('请再次确认密码'))
    } else if (value !== data.form.password) {
        callback(new Error('两次输入内容不一致'))
    } else {
        callback()
    }
}

const formRef = ref()
const data = reactive({
    form: {
        userName: '',
        password: '',
        confirmPassword: ''
    },
    rules: {
        userName: [
            { required: true, message: '请填写账号', trigger: 'blur' },
            { min: 3, message: '最少三位', trigger: 'blur' }
        ],
        password: [
            { required: true, message: '请填写密码', trigger: 'blur' }
        ],
        confirmPassword: [
            { required: true, message: '请再次确认密码', trigger: 'blur' },
            { validator: validatePass, trigger: 'blur' }
        ],
    },
})

const Register = () => {
    formRef.value.validate((valid) => {
        if (!valid) return
        // 只提交后端需要的字段
        request.post('/register', {
            userName: data.form.userName,
            password: data.form.password
        }).then(res => {
            if (res.code === '200') {
                ElMessage.success('注册成功')
                router.push('/')
            } else {
                ElMessage.error(res.message)
            }
        })
    })
}
</script>
<style scoped>
.bg {
    display: flex;
    justify-content: center;
    align-items: center;
    overflow: hidden;
    height: 100vh;
    background-image: url("@/assets/pictures/bg2.png");
    background-size: cover;
}
</style>
