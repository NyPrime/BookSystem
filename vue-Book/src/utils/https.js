// axios基础的封装
import axios from 'axios'
import { useUserStore } from '@/stores/userStore'

const httpInstance = axios.create({
    baseURL: 'http://localhost:9090',
    timeout: 5000,
    headers: {
    'Content-Type': 'application/json'
  }
});

// 请求拦截器：添加Token到请求头
httpInstance.interceptors.request.use(
  (config) => {
    const userStore = useUserStore();
    // 若有token且未过期，添加到Authorization头
    if (userStore.UserInfo.token && !userStore.isTokenExpired) {
      config.headers.Authorization = `Bearer ${userStore.UserInfo.token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);


// 响应拦截器：处理Token过期/无效（后端返回401）
httpInstance.interceptors.response.use(
  (response) => response.data, // 直接返回后端业务数据
  (error) => {
    const userStore = useUserStore();
    // 后端验证Token失败（如过期、无效）时返回401
    if (error.response?.status === 401) {
      userStore.ClearUserInfo(); // 清除状态
      alert("登录已过期或无效，请重新登录");
    }
    return Promise.reject(error);
  }
);


export default httpInstance;