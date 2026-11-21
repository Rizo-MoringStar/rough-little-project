<template>
  <div class="bg">
      <div style="width: 350px;height:400px;background-color:white; opacity: 0.7;border-radius: 5px; box-shadow: 0 0 10px rgba(0,0,0,0.1);padding: 20px;">
        <el-form ref="formRef" :rules="data.rules" :model="data.form" style="padding:20px 0">
        <div style="margin-bottom: 40px;text-align: center; font-weight: bold;font-size: 24px;">
          欢迎登录相册管理系统
        </div>
        <el-form-item prop="userName">
          <el-input size="large" v-model="data.form.userName" autocomplete="off" :prefix-icon="User" placeholder="请输入账号"/>
        </el-form-item>
        <el-form-item prop="password">
          <el-input size="large" show-password type="password" v-model="data.form.password" autocomplete="off" :prefix-icon="Lock" placeholder="请输入密码"/>
        </el-form-item>
        <div style="margin-bottom: 20px;">
          <el-button style="width: 100%;" size="large" type="primary" @click="Login">登录</el-button>
        </div>
        <div style="text-align: right;">
          还没有账号？<a style="color: blueviolet;" href="#/register">点击注册</a>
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

const formRef = ref()
const data = reactive({
    form: {
        userName: '',
        password: ''
    },
    rules: {
        userName: [
            { required: true, message: '请填写账号', trigger: 'blur' },
            { min: 3, message: '最少三位', trigger: 'blur' }
        ],
        password: [
            { required: true, message: '请填写密码', trigger: 'blur' }
        ],
    },
})

const Login = () => {
    formRef.value.validate((valid) => {
        if (!valid) return
        request.post('/login', data.form).then(res => {
            if (res.code === '200') {
                localStorage.setItem('code_user', JSON.stringify(res.data || {}))
                ElMessage.success('登录成功')
                router.push('/home')
            } else {
                ElMessage.error(res.message)
            }
        })
    })
}
</script>
<style>
.bg {
    display: flex;
    justify-content: center;
    align-items: center;
    overflow: hidden;
    height: 100vh;
    background-image: url("@/assets/pictures/bg1.png");
    background-size: cover;
}
</style>
