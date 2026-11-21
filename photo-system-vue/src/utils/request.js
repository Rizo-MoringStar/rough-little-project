import axios from 'axios';
import { ElMessage } from 'element-plus';

const request = axios.create({
    baseURL: 'http://localhost:8080', // 后端API地址
    timeout: 5000, // 请求超时时间
});

// request请求拦截器
request.interceptors.request.use(config => {
    // 只有 JSON 请求才手动指定 Content-Type；文件上传（FormData）交给浏览器自动带 boundary
    if (!(config.data instanceof FormData)) {
        config.headers['Content-Type'] = 'application/json;charset=UTF-8';
    }
    let user = {};
    try {
        user = JSON.parse(localStorage.getItem('code_user') || '{}');
    } catch (e) {
        user = {};
    }
    config.headers['token'] = user.token;
    return config;
}, error => {
    return Promise.reject(error);
});

//response响应拦截器
request.interceptors.response.use(response => {
    let res = response.data;
    // 兼容后端返回的字符串数据
    if (typeof res === 'string') {
        res = res ? JSON.parse(res) : res;
    }
    // 登录失效统一处理（后端把业务异常也包装成 HTTP 200，用 code 区分）
    if (res && res.code === '401') {
        ElMessage.error(res.message || '登录已过期，请重新登录');
        localStorage.removeItem('code_user');
        setTimeout(() => {
            if (!location.hash.startsWith('#/')) {
                location.hash = '#/';
            } else {
                location.reload();
            }
        }, 800);
    }
    return res;
}, error => {
    if (error.response) {
        if (error.response.status === 404) {
            ElMessage.error('请求资源不存在');
        } else if (error.response.status === 500) {
            ElMessage.error('服务器错误');
        } else {
            ElMessage.error(error.message);
        }
    } else {
        ElMessage.error(error.message || '网络请求失败');
    }
    return Promise.reject(error);
});

export default request;
