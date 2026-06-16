<script setup>
import { useThemeStore } from "@/stores/theme";
import { computed, onErrorCaptured } from "vue";

const themeStore = useThemeStore();
const themeClass = computed(() => "theme-" + themeStore.theme);

// 捕获子组件错误，防止错误冒泡导致白屏
onErrorCaptured((err) => {
  console.error("组件错误被捕获:", err);
  return false; // 阻止错误继续向上传播
});
</script>

<template>
  <div :class="themeClass" id="theme-root">
    <router-view />
  </div>
</template>

<style>
/* ====== 全局重置 ====== */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}
body,
html {
  height: 100%;
  font-family: "Microsoft YaHei", "PingFang SC", sans-serif;
}
#app {
  height: 100%;
}
#theme-root {
  height: 100%;
}

/* ====== 主题变量 ====== */
.theme-blue {
  --primary: #409eff;
  --primary-light: #ecf5ff;
  --primary-dark: #3a8ee6;
  --sidebar-bg: #304156;
  --sidebar-hover: #263445;
  --sidebar-active: #1890ff;
  --header-bg: #409eff;
  --body-bg: #e8edf3;
}
.theme-yellow {
  --primary: #e6a23c;
  --primary-light: #fdf6ec;
  --primary-dark: #cf9236;
  --sidebar-bg: #5c4a1e;
  --sidebar-hover: #4a3a15;
  --sidebar-active: #e6a23c;
  --header-bg: #e6a23c;
  --body-bg: #f5ecd6;
}
.theme-green {
  --primary: #67c23a;
  --primary-light: #f0f9eb;
  --primary-dark: #5daf34;
  --sidebar-bg: #1e3a1e;
  --sidebar-hover: #162d16;
  --sidebar-active: #67c23a;
  --header-bg: #67c23a;
  --body-bg: #e8f5e0;
}
.theme-purple {
  --primary: #9b59b6;
  --primary-light: #f4ecf7;
  --primary-dark: #884ea0;
  --sidebar-bg: #3d1e4a;
  --sidebar-hover: #2e1538;
  --sidebar-active: #9b59b6;
  --header-bg: #9b59b6;
  --body-bg: #ede4f2;
}
.theme-red {
  --primary: #f56c6c;
  --primary-light: #fef0f0;
  --primary-dark: #f45a5a;
  --sidebar-bg: #4a1a1a;
  --sidebar-hover: #381212;
  --sidebar-active: #f56c6c;
  --header-bg: #f56c6c;
  --body-bg: #fde8e8;
}

/* ====== 覆盖 Element Plus 按钮颜色 ====== */
.theme-blue .el-button--primary,
.theme-yellow .el-button--primary,
.theme-green .el-button--primary,
.theme-purple .el-button--primary,
.theme-red .el-button--primary {
  background-color: var(--primary);
  border-color: var(--primary);
}
.theme-blue .el-button--primary:hover,
.theme-yellow .el-button--primary:hover,
.theme-green .el-button--primary:hover,
.theme-purple .el-button--primary:hover,
.theme-red .el-button--primary:hover {
  background-color: var(--primary-dark);
  border-color: var(--primary-dark);
}

/* ====== 侧边栏 ====== */
.home-wrap {
  display: flex;
  height: 100vh;
  overflow: hidden;
}
.home-sidebar {
  width: 220px;
  min-width: 220px;
  background: var(--sidebar-bg);
  display: flex;
  flex-direction: column;
  transition: width 0.3s;
  overflow-y: auto;
  overflow-x: hidden;
}
.home-sidebar.collapsed {
  width: 64px;
  min-width: 64px;
}
.sidebar-footer {
  margin-top: auto;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
  padding: 12px;
  display: flex;
  align-items: center;
  gap: 8px;
}
.sidebar-logout-text {
  color: #bfcbd9;
  font-size: 14px;
}
.collapse-btn {
  font-size: 20px;
  color: #fff;
  cursor: pointer;
  transition: color 0.3s;
}
.collapse-btn:hover {
  color: var(--primary-light);
}
.home-sidebar .logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 18px;
  font-weight: bold;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}
.home-sidebar .el-menu {
  border-right: none;
  background: var(--sidebar-bg);
}
.home-sidebar .el-menu-item,
.home-sidebar .el-submenu__title {
  color: #bfcbd9 !important;
}
.home-sidebar .el-menu-item:hover,
.home-sidebar .el-submenu__title:hover {
  background: var(--sidebar-hover) !important;
}
.home-sidebar .el-menu-item.is-active {
  background: var(--sidebar-active) !important;
  color: #fff !important;
}
.home-sidebar .el-submenu .el-menu-item {
  padding-left: 56px !important;
}
.home-sidebar .el-submenu .el-menu {
  background: var(--sidebar-hover) !important;
}
.home-sidebar.collapsed .logo {
  font-size: 0;
  padding: 0;
  justify-content: center;
}
.home-sidebar.collapsed .el-menu--collapse {
  width: 64px;
}
.home-sidebar.collapsed .sidebar-footer {
  justify-content: center;
  padding: 12px 0;
}
.home-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}
.home-header {
  height: 56px;
  background: var(--header-bg);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  color: #fff;
  flex-shrink: 0;
}
.home-header .left {
  font-size: 16px;
  display: flex;
  align-items: center;
  gap: 10px;
}
.home-header .right {
  display: flex;
  align-items: center;
  gap: 15px;
}
.home-body {
  flex: 1;
  overflow-y: auto;
  background: var(--body-bg);
  padding: 20px;
}
@media (max-width: 1000px) {
  .home-sidebar {
    position: fixed;
    z-index: 1000;
    height: 100vh;
    transform: translateX(-100%);
  }
  .home-sidebar:not(.collapsed) {
    transform: translateX(0);
    box-shadow: 2px 0 12px rgba(0, 0, 0, 0.3);
  }
}

/* ====== 主题色点 ====== */
.theme-dot {
  display: inline-block;
  width: 14px;
  height: 14px;
  border-radius: 50%;
  margin-right: 8px;
  vertical-align: middle;
}

/* ====== 全局交互动效 ====== */
.el-button {
  transition: all 0.25s ease !important;
}
.el-button:active:not(.is-disabled) {
  transform: scale(0.96);
}
.el-link {
  transition: all 0.2s ease !important;
}
.el-link:active {
  transform: scale(0.95);
}
.el-menu-item {
  transition: all 0.2s ease !important;
}
.el-menu-item:active {
  transform: scale(0.97);
}
.el-card {
  transition:
    transform 0.25s ease,
    box-shadow 0.25s ease !important;
}
.el-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.1);
}
.el-table {
  transition: box-shadow 0.25s ease;
}
.el-table:hover {
  box-shadow: 0 2px 16px rgba(0, 0, 0, 0.08);
}
.el-table__row {
  transition: background 0.15s ease;
}
.el-dialog {
  transition: transform 0.3s ease !important;
}
.el-message {
  animation: messageSlideIn 0.3s ease-out;
}
@keyframes messageSlideIn {
  from {
    opacity: 0;
    transform: translateY(-10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
.el-pagination .el-pager li {
  transition: all 0.2s ease;
}
.el-pagination .el-pager li:active:not(.is-active) {
  transform: scale(0.9);
}
.el-tag {
  transition: all 0.2s ease;
}
.el-tag:active {
  transform: scale(0.95);
}
.el-dropdown-menu__item {
  transition: all 0.15s ease;
}
.el-dropdown-menu__item:active {
  background: var(--primary-light, #ecf5ff);
  transform: scale(0.98);
}
/* 侧边栏折叠按钮增强 */
.collapse-btn {
  transition: transform 0.25s ease;
  cursor: pointer;
}
.collapse-btn:active {
  transform: scale(0.85);
}
</style>
