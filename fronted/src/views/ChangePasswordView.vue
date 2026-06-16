<template>
  <div class="form-bg">
    <div class="form-card">
      <div class="card-body">
        <h3 class="card-title">修改密码</h3>

        <el-form :model="form" :rules="rules" ref="formRef">
          <div class="layout-wrapper">
            <div class="layout-left">
              <el-form-item prop="account">
                <el-input
                  v-model="form.account"
                  placeholder="用户名"
                  prefix-icon="User"
                  size="large"
                ></el-input>
              </el-form-item>
              <el-form-item prop="oldPass">
                <el-input
                  v-model="form.oldPass"
                  type="password"
                  placeholder="旧密码"
                  prefix-icon="Lock"
                  show-password
                  size="large"
                ></el-input>
              </el-form-item>
            </div>

            <div class="layout-divider"></div>

            <div class="layout-right">
              <el-form-item prop="newPass">
                <el-input
                  v-model="form.newPass"
                  type="password"
                  placeholder="新密码（至少6位）"
                  prefix-icon="Lock"
                  show-password
                  size="large"
                ></el-input>
              </el-form-item>
              <!-- 密码强度指示器 -->
              <div class="password-strength" v-if="form.newPass">
                <div class="strength-bar">
                  <div
                    class="strength-fill"
                    :style="{
                      width: strengthPercent + '%',
                      background: strengthColor,
                    }"
                  ></div>
                </div>
                <span class="strength-text" :style="{ color: strengthColor }">{{
                  strengthLabel
                }}</span>
              </div>
              <el-form-item prop="confirmPass">
                <el-input
                  v-model="form.confirmPass"
                  type="password"
                  placeholder="确认新密码"
                  prefix-icon="Lock"
                  show-password
                  size="large"
                ></el-input>
              </el-form-item>
            </div>
          </div>
        </el-form>
      </div>

      <div class="card-footer">
        <div
          class="footer-btn primary-btn"
          :class="{ 'is-loading': submitLoading }"
          @click="handleChangePassword"
        >
          <el-icon v-if="submitLoading" class="is-loading"><Loading /></el-icon>
          {{ submitLoading ? "提交中..." : "修改密码" }}
        </div>
        <div class="footer-btn" @click="$router.push('/login')">返回登录</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from "vue";
import { useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import { Loading, User, Lock } from "@element-plus/icons-vue";
import { changePassword } from "@/api";
import md5 from "js-md5";

const router = useRouter();
const formRef = ref(null);
const submitLoading = ref(false);

const form = ref({ account: "", oldPass: "", newPass: "", confirmPass: "" });

const validateConfirm = (rule, value, callback) => {
  if (!value) return callback(new Error("请再次输入密码"));
  if (value !== form.value.newPass)
    return callback(new Error("两次输入的密码不一致"));
  callback();
};

const validateNewPass = (rule, value, callback) => {
  if (!value) return callback(new Error("请输入新密码"));
  if (value.length < 6) return callback(new Error("密码长度不能少于6位"));
  if (value === form.value.oldPass)
    return callback(new Error("新密码不能与旧密码相同"));
  callback();
};

const rules = {
  account: [{ required: true, message: "请输入用户名", trigger: "blur" }],
  oldPass: [{ required: true, message: "请输入旧密码", trigger: "blur" }],
  newPass: [{ required: true, validator: validateNewPass, trigger: "blur" }],
  confirmPass: [
    { required: true, validator: validateConfirm, trigger: "blur" },
  ],
};

/** 密码强度计算 */
const strengthPercent = computed(() => {
  const p = form.value.newPass;
  if (!p) return 0;
  let score = 0;
  if (p.length >= 6) score += 20;
  if (p.length >= 10) score += 15;
  if (/[a-z]/.test(p) && /[A-Z]/.test(p)) score += 25;
  if (/\d/.test(p)) score += 20;
  if (/[^a-zA-Z0-9]/.test(p)) score += 20;
  return Math.min(score, 100);
});

const strengthColor = computed(() => {
  const s = strengthPercent.value;
  if (s < 40) return "#f56c6c";
  if (s < 70) return "#e6a23c";
  return "#67c23a";
});

const strengthLabel = computed(() => {
  const s = strengthPercent.value;
  if (s < 40) return "弱";
  if (s < 70) return "中";
  return "强";
});

async function handleChangePassword() {
  if (submitLoading.value) return;
  try {
    await formRef.value.validate();
    submitLoading.value = true;
    const res = await changePassword({
      name: form.value.account,
      oldPassword: md5(form.value.oldPass),
      newPassword: md5(form.value.newPass),
    });
    if (res.data.code === 200) {
      ElMessage.success("密码修改成功，请重新登录！");
      setTimeout(() => router.push("/login"), 800);
    } else {
      ElMessage.error(res.data.msg || "修改失败");
    }
  } catch (err) {
    if (err.response) {
      ElMessage.error(err.response.data?.msg || "网络错误，请稍后重试");
    }
  } finally {
    submitLoading.value = false;
  }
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
.layout-left,
.layout-right {
  flex: 1;
}
.layout-divider {
  width: 1px;
  background: #ccc;
  margin: 0 40px;
}

/* 密码强度指示器 */
.password-strength {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 18px;
  padding: 0 2px;
}
.strength-bar {
  flex: 1;
  height: 4px;
  background: #eee;
  border-radius: 2px;
  overflow: hidden;
}
.strength-fill {
  height: 100%;
  border-radius: 2px;
  transition:
    width 0.3s ease,
    background 0.3s ease;
}
.strength-text {
  font-size: 12px;
  font-weight: 600;
  min-width: 20px;
  transition: color 0.3s ease;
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
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  user-select: none;
}
.footer-btn:hover {
  background: #444;
}
.footer-btn:active {
  transform: scale(0.97);
  background: #333;
}
.footer-btn.primary-btn {
  background: var(--primary, #409eff);
  font-weight: 600;
  letter-spacing: 1px;
}
.footer-btn.primary-btn:hover {
  background: var(--primary-dark, #3a8ee6);
}
.footer-btn.primary-btn:active {
  background: #2d7bd3;
}
.footer-btn.primary-btn.is-loading {
  pointer-events: none;
  opacity: 0.85;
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
  .card-footer {
    flex-direction: column;
  }
  .footer-btn + .footer-btn {
    border-top: 1px solid #666;
  }
}
</style>
