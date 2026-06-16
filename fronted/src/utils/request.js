import axios from "axios";
import { ElMessage } from "element-plus";
import router from "@/router";

// 统一 axios 实例
const request = axios.create({
  baseURL: "/api",
  timeout: 15000,
  headers: { "Content-Type": "application/json" },
});

// 请求拦截器：自动携带 token 等
request.interceptors.request.use(
  (config) => {
    // 可在此添加 token：如从 localStorage 读取
    const user = JSON.parse(localStorage.getItem("currentUser") || "{}");
    if (user.token) {
      config.headers.Authorization = `Bearer ${user.token}`;
    }
    return config;
  },
  (error) => Promise.reject(error),
);

// 响应拦截器：统一错误处理
request.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response) {
      const { status } = error.response;
      if (status === 401) {
        ElMessage.error("登录已过期，请重新登录");
        localStorage.removeItem("currentUser");
        router.push("/login");
      } else if (status === 403) {
        ElMessage.error("没有权限访问");
      } else if (status === 500) {
        ElMessage.error("服务器内部错误");
      } else {
        ElMessage.error(error.response.data?.msg || "请求失败");
      }
    } else {
      ElMessage.error("网络连接失败，请检查网络");
    }
    return Promise.reject(error);
  },
);

export default request;
