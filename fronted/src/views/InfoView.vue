<template>
  <el-card shadow="hover">
    <template #header>
      <span style="font-weight: bold; font-size: 16px">系统信息</span>
    </template>

    <el-descriptions :column="1" border>
      <el-descriptions-item label="系统名称">综合管理系统</el-descriptions-item>
      <el-descriptions-item label="技术栈"
        >Vue 3 + Element Plus + Vue Router</el-descriptions-item
      >
      <el-descriptions-item label="开发语言"
        >HTML / CSS / JavaScript</el-descriptions-item
      >
      <el-descriptions-item label="当前主题">
        <el-tag>{{ themeStore.getLabel() }}</el-tag>
      </el-descriptions-item>
      <el-descriptions-item label="页面状态">
        <el-tag type="success">响应式布局已启用</el-tag>
      </el-descriptions-item>
    </el-descriptions>

    <el-alert
      style="margin-top: 20px"
      title="提示：缩小浏览器窗口至 1000px 以下可查看侧边栏隐藏效果。"
      type="info"
      show-icon
      :closable="false"
    />
  </el-card>
</template>

<script setup>
import { useThemeStore } from "@/stores/theme";
const themeStore = useThemeStore();
</script>
