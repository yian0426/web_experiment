<template>
  <div class="welcome-row">
    <div class="welcome-left">
      <h2>欢迎 {{ userName }}</h2>
      <div class="avatar-wrapper">
        <el-skeleton :loading="avatarLoading" animated :rows="0">
          <template #default>
            <img
              :src="avatarSrc"
              alt="头像"
              class="avatar-img"
              @error="onAvatarError"
            />
          </template>
          <template #template>
            <div class="avatar-img avatar-placeholder"></div>
          </template>
        </el-skeleton>
      </div>
      <p>头像展示</p>
      <el-upload
        ref="uploadRef"
        class="avatar-uploader"
        action="#"
        :auto-upload="false"
        :show-file-list="false"
        :on-change="handleAvatarChange"
      >
        <el-button size="small" type="primary">上传头像</el-button>
      </el-upload>
    </div>
    <div class="welcome-right">
      <h4 style="margin-bottom: 15px; color: #606266">
        {{ year }} 年 {{ month }} 月
      </h4>
      <div
        style="
          display: flex;
          justify-content: flex-end;
          gap: 8px;
          margin-bottom: 12px;
        "
      >
        <el-button size="small" @click="prevMonth">上个月</el-button>
        <el-button size="small" @click="goToday">今天</el-button>
        <el-button size="small" @click="nextMonth">下个月</el-button>
      </div>
      <!-- 日历表头 -->
      <div class="cal-header">
        <div v-for="d in ['一', '二', '三', '四', '五', '六', '日']" :key="d">
          {{ d }}
        </div>
      </div>
      <!-- 日历格子 -->
      <div class="cal-body">
        <div
          v-for="(cell, i) in cells"
          :key="i"
          class="cal-cell"
          :class="{ active: cell.active, empty: !cell.day }"
        >
          {{ cell.day || "" }}
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from "vue";
import { ElMessage } from "element-plus";
import { updateAvatar, getUserInfo } from "@/api";

const DEFAULT_AVATAR = "https://picsum.photos/id/1025/400/400";

/** 生成带缓存破坏标记的图片 URL */
function withCacheBust(url) {
  if (!url || url.startsWith("data:")) return url;
  const separator = url.includes("?") ? "&" : "?";
  return `${url}${separator}_t=${Date.now()}`;
}

/** 从 localStorage 获取当前用户信息 */
function getLocalUser() {
  try {
    return JSON.parse(localStorage.getItem("currentUser")) || {};
  } catch {
    return {};
  }
}

const localUser = ref(getLocalUser());
const userName = ref(localUser.value.name || "未知用户");
const avatarSrc = ref(localUser.value.avatar || DEFAULT_AVATAR);
const avatarLoading = ref(false);
const uploadRef = ref(null);
let isComponentActive = true;

onBeforeUnmount(() => {
  isComponentActive = false;
});

/** 页面加载时从数据库刷新用户信息 */
async function refreshUserInfo() {
  const id = localUser.value.id;
  if (!id) return;
  avatarLoading.value = true;
  try {
    const res = await getUserInfo(id);
    if (!isComponentActive) return;
    if (res.data && res.data.code === 200 && res.data.data) {
      const info = res.data.data;
      userName.value = info.name || userName.value;
      avatarSrc.value = info.avatar
        ? withCacheBust(info.avatar)
        : DEFAULT_AVATAR;
      localUser.value = { ...localUser.value, ...info };
      localStorage.setItem("currentUser", JSON.stringify(localUser.value));
    }
  } catch (e) {
    if (!isComponentActive) return;
    console.warn("获取用户信息失败:", e);
  } finally {
    if (isComponentActive) avatarLoading.value = false;
  }
}

onMounted(() => {
  refreshUserInfo();
});

function onAvatarError() {
  avatarSrc.value = DEFAULT_AVATAR;
}

/** 将 File 读取为 base64 */
function readFileAsBase64(file) {
  return new Promise((resolve, reject) => {
    const reader = new FileReader();
    reader.onload = () => resolve(reader.result);
    reader.onerror = reject;
    reader.readAsDataURL(file);
  });
}

/** 头像上传处理 */
async function handleAvatarChange(file) {
  if (!isComponentActive) return false;
  const raw = file.raw;
  if (!raw) return false;

  // 严格校验文件类型：只允许常见图片格式
  const ALLOWED_TYPES = ["image/jpeg", "image/png", "image/gif", "image/webp"];
  if (!ALLOWED_TYPES.includes(raw.type)) {
    ElMessage.error("仅支持 JPG/PNG/GIF/WebP 格式的图片");
    // 清除上传组件内部文件列表，防止残留空框
    uploadRef.value?.clearFiles();
    return false;
  }

  const MAX_SIZE = 2 * 1024 * 1024; // 2MB
  if (raw.size > MAX_SIZE) {
    ElMessage.error("图片大小不能超过 2MB");
    uploadRef.value?.clearFiles();
    return false;
  }

  try {
    const base64 = await readFileAsBase64(raw);
    if (!isComponentActive) return false;

    avatarSrc.value = base64;
    const id = localUser.value.id;
    if (!id) {
      ElMessage.error("用户信息缺失，请重新登录");
      uploadRef.value?.clearFiles();
      return false;
    }

    const res = await updateAvatar({ id, avatar: base64 });
    if (!isComponentActive) return false;

    if (res.data.code === 200) {
      ElMessage.success("头像更新成功");
    } else {
      ElMessage.error(res.data.msg || "头像保存失败");
    }
  } catch (err) {
    if (!isComponentActive) return false;
    const msg = err.response?.data?.msg || "头像保存到服务器失败，请检查网络";
    ElMessage.error(msg);
  } finally {
    // 无论成功失败，都清除上传组件内部文件列表，防止残留空框
    if (isComponentActive) {
      uploadRef.value?.clearFiles();
      await refreshUserInfo();
    }
  }
}

const now = new Date();
const year = ref(now.getFullYear());
const month = ref(now.getMonth() + 1);
const today = now.getDate();

const cells = computed(() => {
  const first = new Date(year.value, month.value - 1, 1).getDay();
  const total = new Date(year.value, month.value, 0).getDate();
  const offset = first === 0 ? 6 : first - 1; // 周一为第一天
  const arr = [];
  for (let i = 0; i < offset; i++) arr.push({ day: "", active: false });
  for (let d = 1; d <= total; d++) {
    arr.push({
      day: d,
      active:
        d === today &&
        month.value === now.getMonth() + 1 &&
        year.value === now.getFullYear(),
    });
  }
  while (arr.length % 7 !== 0) arr.push({ day: "", active: false });
  return arr;
});

function prevMonth() {
  if (month.value === 1) {
    month.value = 12;
    year.value--;
  } else month.value--;
}
function nextMonth() {
  if (month.value === 12) {
    month.value = 1;
    year.value++;
  } else month.value++;
}
function goToday() {
  year.value = new Date().getFullYear();
  month.value = new Date().getMonth() + 1;
}
</script>

<style scoped>
.welcome-row {
  display: flex;
  gap: 20px;
  flex-wrap: wrap;
}
.welcome-left {
  flex: 0 0 280px;
  background: #fff;
  border-radius: 10px;
  padding: 25px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  text-align: center;
  transition:
    transform 0.25s ease,
    box-shadow 0.25s ease;
}
.welcome-left:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.1);
}
.welcome-left h2 {
  color: #333;
  margin-bottom: 15px;
}
.welcome-left p {
  margin-top: 12px;
  color: #999;
}
.welcome-left .avatar-wrapper {
  display: flex;
  justify-content: center;
}
.welcome-left .avatar-img {
  width: 200px;
  height: 200px;
  border-radius: 8px;
  object-fit: cover;
  border: 3px solid var(--primary);
}
.welcome-left .avatar-placeholder {
  background: #f0f0f0;
  display: flex;
  align-items: center;
  justify-content: center;
}
.welcome-left .avatar-uploader {
  margin-top: 12px;
}
.welcome-right {
  flex: 1;
  min-width: 300px;
  background: #fff;
  border-radius: 10px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  transition:
    transform 0.25s ease,
    box-shadow 0.25s ease;
}
.welcome-right:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.1);
}
.cal-header {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  text-align: center;
  font-weight: bold;
  color: #606266;
  margin-bottom: 8px;
  font-size: 14px;
}
.cal-body {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 4px;
}
.cal-cell:not(.empty) {
  cursor: pointer;
}
.cal-cell:not(.empty):hover {
  background: var(--primary-light, #ecf5ff);
  color: var(--primary, #409eff);
}
.cal-cell {
  text-align: center;
  height: 42px;
  line-height: 42px;
  border-radius: 50%;
  font-size: 14px;
  color: #333;
  cursor: default;
  transition: all 0.2s ease;
}
.cal-cell.active {
  background: var(--primary);
  color: #fff;
}
.cal-cell.empty {
  color: #ccc;
}
</style>
