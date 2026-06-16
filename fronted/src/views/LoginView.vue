<template>
  <div class="login-bg">
    <div class="login-box">
      <div class="login-left">
        <h2>综合管理系统</h2>
        <p>基于 Vue 3 + Element Plus 的响应式页面系统</p>
      </div>
      <div class="login-right">
        <h3>用户登录</h3>
        <el-form :model="form" :rules="rules" ref="formRef" label-width="0">
          <el-form-item prop="username">
            <el-input
              v-model="form.username"
              placeholder="用户名"
              size="large"
            ></el-input>
          </el-form-item>
          <el-form-item prop="password">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="密码"
              show-password
              size="large"
            ></el-input>
          </el-form-item>
          <el-form-item>
            <el-button
              type="primary"
              style="width: 100%"
              size="large"
              :loading="loginLoading"
              @click="handleLogin"
              >登 录</el-button
            >
          </el-form-item>
          <div class="login-links">
            <el-link
              type="primary"
              :underline="false"
              @click="$router.push('/register')"
              >新用户注册</el-link
            >
            <el-link
              type="warning"
              :underline="false"
              @click="$router.push('/change-password')"
              >修改密码</el-link
            >
          </div>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from "vue";
import { useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import { login } from "@/api";
import md5 from "js-md5";

const router = useRouter();
const formRef = ref(null);

const loginLoading = ref(false);
const form = ref({ username: "", password: "" });
const rules = {
  username: [{ required: true, message: "请输入用户名", trigger: "blur" }],
  password: [{ required: true, message: "请输入密码", trigger: "blur" }],
};

async function handleLogin() {
  if (loginLoading.value) return;
  try {
    await formRef.value.validate();
    loginLoading.value = true;
    const res = await login({
      name: form.value.username,
      password: md5(form.value.password),
    });
    if (res.data.code === 200) {
      localStorage.setItem("currentUser", JSON.stringify(res.data.data));
      ElMessage.success("登录成功，欢迎回来！");
      router.push("/home");
    } else {
      ElMessage.error(res.data.msg || "登录失败");
    }
  } catch (err) {
    if (err?.response) {
      ElMessage.error(err.response.data?.msg || "网络错误，请稍后重试");
    } else if (err?.message) {
      // 校验失败或网络异常
      console.warn("登录异常:", err);
    }
  } finally {
    loginLoading.value = false;
  }
}
</script>

<style scoped>
.login-bg {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: url("https://picsum.photos/id/1015/1920/1080") center/cover
    no-repeat fixed;
  padding: 20px;
  position: relative;
}
.login-bg::before {
  content: "";
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.4);
}
.login-box {
  display: flex;
  width: 820px;
  max-width: 95vw;
  min-height: 400px;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.3);
  position: relative;
  z-index: 1;
  animation: cardSlideIn 0.4s ease-out;
}
@keyframes cardSlideIn {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
.login-left {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.55);
  color: #fff;
  padding: 40px;
}
.login-left h2 {
  font-size: 22px;
  margin-bottom: 10px;
}
.login-left p {
  font-size: 14px;
  opacity: 0.8;
  text-align: center;
}
.login-right {
  flex: 1;
  padding: 50px 40px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  background: #fff;
}
.login-right h3 {
  text-align: center;
  font-size: 22px;
  color: #333;
  margin-bottom: 30px;
}
.login-links {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.login-links .el-link {
  transition:
    transform 0.2s ease,
    opacity 0.2s ease;
}
.login-links .el-link:active {
  transform: scale(0.95);
}
.login-right .el-button--primary {
  transition: all 0.25s ease;
  letter-spacing: 2px;
}
.login-right .el-button--primary:active {
  transform: scale(0.97);
}
.login-right .el-button--primary.is-loading {
  pointer-events: none;
}
@media (max-width: 800px) {
  .login-box {
    flex-direction: column;
    min-height: auto;
    animation: none;
  }
  .login-left {
    padding: 30px 20px;
    min-height: 80px;
  }
  .login-left h2 {
    font-size: 18px;
  }
  .login-left p {
    display: none;
  }
  .login-right {
    padding: 30px 20px;
  }
}
</style>
