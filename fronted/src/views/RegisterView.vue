<template>
  <div class="form-bg">
    <div class="form-card">
      <div class="card-body">
        <h3 class="card-title">注册新用户</h3>

        <el-form :model="form" :rules="rules" ref="formRef">
          <div class="layout-wrapper">
            <div class="layout-left">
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
              <el-form-item prop="email">
                <el-input
                  v-model="form.email"
                  placeholder="邮箱"
                  size="large"
                ></el-input>
              </el-form-item>
              <el-form-item prop="dob">
                <el-date-picker
                  v-model="form.dob"
                  type="date"
                  placeholder="年 / 月 / 日"
                  style="width: 100%"
                  value-format="YYYY-MM-DD"
                  size="large"
                ></el-date-picker>
              </el-form-item>
            </div>

            <div class="layout-divider"></div>

            <div class="layout-right">
              <p class="upload-label">请上传头像</p>
              <el-upload
                class="avatar-uploader"
                action="#"
                list-type="picture-card"
                :auto-upload="false"
                :limit="1"
                :on-change="handleFileChange"
                :on-remove="handleFileRemove"
                :file-list="uploadFileList"
                ref="uploadRef"
              >
                <el-icon v-if="uploadFileList.length === 0"><Plus /></el-icon>
              </el-upload>
            </div>
          </div>
        </el-form>
      </div>

      <div class="card-footer">
        <div
          class="footer-btn"
          @click="handleRegister"
          :class="{ 'is-loading': registerLoading }"
        >
          <el-icon v-if="registerLoading" class="is-loading"
            ><Loading
          /></el-icon>
          {{ registerLoading ? "注册中..." : "注册用户" }}
        </div>
        <div class="footer-btn" @click="$router.push('/login')">返回登录</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from "vue";
import { useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import { Plus } from "@element-plus/icons-vue";
import { Loading } from "@element-plus/icons-vue";
import { register } from "@/api";
import md5 from "js-md5";

const router = useRouter();
const formRef = ref(null);
const uploadRef = ref(null);
const registerLoading = ref(false);
const avatarFile = ref(null);
const uploadFileList = ref([]);

function handleFileChange(file) {
  avatarFile.value = file.raw;
  uploadFileList.value = [file];
}

function handleFileRemove() {
  avatarFile.value = null;
  uploadFileList.value = [];
}

const form = ref({ username: "", password: "", email: "", dob: "" });
const rules = {
  username: [{ required: true, message: "用户名不能为空", trigger: "blur" }],
  password: [{ required: true, message: "密码不能为空", trigger: "blur" }],
  email: [
    { required: true, message: "电子邮箱不能为空", trigger: "blur" },
    {
      type: "email",
      message: "请输入正确的邮箱格式",
      trigger: ["blur", "change"],
    },
  ],
  dob: [{ required: true, message: "请选择出生年月", trigger: "change" }],
};

async function handleRegister() {
  if (registerLoading.value) return;
  try {
    await formRef.value.validate();
    registerLoading.value = true;

    // 构建请求数据
    const payload = {
      name: form.value.username,
      password: md5(form.value.password),
      email: form.value.email,
      birthday: form.value.dob,
    };

    // 如果有选择头像，读取为 base64 一并发送
    if (avatarFile.value) {
      const base64 = await fileToBase64(avatarFile.value);
      payload.avatar = base64;
    }

    const res = await register(payload);
    if (res.data.code === 200) {
      ElMessage.success("注册成功，请登录！");
      setTimeout(() => router.push("/login"), 800);
    } else {
      ElMessage.error(res.data.msg || "注册失败");
    }
  } catch (err) {
    if (err.response) {
      ElMessage.error(err.response.data?.msg || "网络错误，请稍后重试");
    }
  } finally {
    registerLoading.value = false;
  }
}

/** 将 File 对象读取为 base64 字符串 */
function fileToBase64(file) {
  return new Promise((resolve, reject) => {
    const reader = new FileReader();
    reader.onload = () => resolve(reader.result);
    reader.onerror = reject;
    reader.readAsDataURL(file);
  });
}
</script>

<style scoped>
.form-bg {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: url("https://picsum.photos/id/1015/1920/1080") center/cover
    no-repeat fixed;
  padding: 20px;
}
.form-card {
  background: #fdfdfd;
  width: 780px;
  max-width: 95vw;
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.3);
  display: flex;
  flex-direction: column;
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
.card-body {
  padding: 40px;
}
.card-title {
  text-align: center;
  font-size: 22px;
  color: #000;
  margin-bottom: 30px;
  font-weight: bold;
}
.layout-wrapper {
  display: flex;
  align-items: stretch;
}
.layout-left {
  flex: 1;
}
.layout-divider {
  width: 1px;
  background: #ccc;
  margin: 0 40px;
}
.layout-right {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
}
.upload-label {
  font-size: 14px;
  color: #333;
  margin-bottom: 10px;
  font-weight: bold;
}
:deep(.avatar-uploader .el-upload) {
  border: 1px dashed #999;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  width: 200px;
  height: 120px;
  background: #fdfdfd;
}
:deep(.avatar-uploader .el-upload:hover) {
  border-color: #409eff;
}

.card-footer {
  display: flex;
  background: #555;
}
.footer-btn {
  flex: 1;
  text-align: center;
  color: #fff;
  padding: 16px 0;
  cursor: pointer;
  transition: all 0.25s ease;
  font-size: 15px;
  user-select: none;
}
.footer-btn:hover {
  background: #444;
}
.footer-btn:active {
  transform: scale(0.97);
  background: #333;
}

/* @media 800px */
@media (max-width: 800px) {
  .form-card {
    animation: none;
  }
  .layout-wrapper {
    flex-direction: column;
  }
  .layout-divider {
    display: none;
  }
  .layout-right {
    margin-top: 20px;
  }
  .card-footer {
    flex-direction: column;
  }
  .footer-btn + .footer-btn {
    border-top: 1px solid #666;
  }
}
</style>
