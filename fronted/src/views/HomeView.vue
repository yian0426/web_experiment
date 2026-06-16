<template>
  <div class="home-wrap">
    <!-- 侧边栏 -->
    <div class="home-sidebar" :class="{ collapsed: isCollapsed }">
      <div class="logo">
        <el-icon :size="22" v-if="!isCollapsed" style="margin-right: 8px"
          ><Monitor
        /></el-icon>
        <span v-show="!isCollapsed">管理系统</span>
      </div>
      <el-menu
        :default-active="activeKey"
        @select="onSelect"
        :collapse="isCollapsed"
        :collapse-transition="true"
        text-color="#bfcbd9"
        active-text-color="#fff"
      >
        <el-menu-item index="welcome">
          <el-icon><HomeFilled /></el-icon>
          <template #title>首页</template>
        </el-menu-item>
        <el-sub-menu index="manage">
          <template #title>
            <el-icon><Grid /></el-icon>
            <span>功能菜单</span>
          </template>
          <el-menu-item index="users">
            <el-icon><User /></el-icon>
            <template #title>用户管理</template>
          </el-menu-item>
          <el-menu-item index="articles">
            <el-icon><Document /></el-icon>
            <template #title>文章管理</template>
          </el-menu-item>
        </el-sub-menu>
      </el-menu>
      <!-- 侧边栏底部退出按钮 -->
      <div class="sidebar-footer">
        <el-button
          type="danger"
          :icon="SwitchButton"
          circle
          @click="handleLogout"
          title="退出登录"
        />
        <span v-show="!isCollapsed" class="sidebar-logout-text">退出</span>
      </div>
    </div>

    <!-- 右侧主区域 -->
    <div class="home-main">
      <div class="home-header">
        <div class="left">
          <!-- 折叠按钮 -->
          <el-icon class="collapse-btn" @click="toggleSidebar">
            <Fold v-if="!isCollapsed" />
            <Expand v-else />
          </el-icon>
          <span>欢迎使用综合管理系统</span>
        </div>
        <div class="right">
          <el-dropdown @command="onCommand">
            <span style="color: #fff; cursor: pointer; font-size: 14px">
              主题切换 <el-icon class="el-icon--right"><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item
                  v-for="(val, key) in themeStore.themeMap"
                  :key="key"
                  :command="key"
                >
                  <span
                    class="theme-dot"
                    :style="{ background: val.primary }"
                  ></span
                  >{{ val.label }}
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          <span style="font-size: 13px"
            >登录用户: <b>{{ currentUser }}</b>
          </span>
          <el-button type="danger" size="small" round @click="handleLogout"
            >退出
          </el-button>
        </div>
      </div>

      <div class="home-body">
        <router-view />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onBeforeUnmount, nextTick } from "vue";
import { useRoute, useRouter } from "vue-router";
import { useThemeStore } from "@/stores/theme";
import { ElMessage } from "element-plus";
import {
  Monitor,
  HomeFilled,
  Grid,
  User,
  Document,
  Brush,
  ArrowDown,
  Menu,
  Fold,
  Expand,
  SwitchButton,
} from "@element-plus/icons-vue";

const route = useRoute();
const router = useRouter();
const themeStore = useThemeStore();

/** 侧边栏折叠状态 */
const isCollapsed = ref(false);

function toggleSidebar() {
  isCollapsed.value = !isCollapsed.value;
}

/** 获取当前登录用户名 */
const currentUser = computed(() => {
  try {
    const user = JSON.parse(localStorage.getItem("currentUser"));
    return user?.name || "未知用户";
  } catch {
    return "未知用户";
  }
});

/** 退出登录 */
function handleLogout() {
  localStorage.removeItem("currentUser");
  ElMessage.success("已退出登录");
  router.push("/login");
}

const activeKey = computed(() => {
  const name = route.name?.toLowerCase() || "welcome";
  if (["welcome", "users", "articles"].includes(name)) return name;
  return "welcome";
});

let isComponentActive = true;
let navigating = false;
let navigateTimer = null;

onBeforeUnmount(() => {
  isComponentActive = false;
  if (navigateTimer) {
    clearTimeout(navigateTimer);
    navigateTimer = null;
  }
});

async function onSelect(index) {
  if (!isComponentActive) return;
  if (index.startsWith("theme-")) {
    const color = index.replace("theme-", "");
    themeStore.setTheme(color);
    ElMessage.success("已切换主题：" + themeStore.getLabel());
    return;
  }
  if (navigating) return;
  const target = "/home/" + index;
  if (route.path === target) return;
  navigating = true;
  try {
    await nextTick();
    if (!isComponentActive) return;
    await router.push(target);
  } catch (err) {
    // 忽略重复导航错误（NavigationDuplicated）
    if (err && err.name !== "NavigationDuplicated") {
      console.warn("导航异常:", err);
    }
  } finally {
    navigateTimer = setTimeout(() => {
      if (isComponentActive) navigating = false;
    }, 300);
  }
}

function onCommand(cmd) {
  if (!isComponentActive) return;
  themeStore.setTheme(cmd);
  ElMessage.success("已切换主题：" + themeStore.getLabel());
}
</script>

<style scoped>
/* 仅保留 HomeView 独有的交互增强样式 */
.collapse-btn:active {
  transform: scale(0.85);
}
.sidebar-footer .el-button {
  transition: transform 0.2s ease;
}
.sidebar-footer .el-button:active {
  transform: scale(0.9);
}
</style>
