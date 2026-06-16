import { defineStore } from "pinia";
import { ref } from "vue";

export const useThemeStore = defineStore("theme", () => {
  // 从 localStorage 恢复主题
  const saved = localStorage.getItem("app-theme");
  const theme = ref(saved || "blue");

  const themeMap = {
    blue: { primary: "#409EFF", label: "蓝色风格" },
    yellow: { primary: "#E6A23C", label: "黄色风格" },
    green: { primary: "#67C23A", label: "绿色风格" },
    purple: { primary: "#9B59B6", label: "紫色风格" },
    red: { primary: "#F56C6C", label: "红色风格" },
  };

  function setTheme(name) {
    theme.value = name;
    localStorage.setItem("app-theme", name);
  }

  function getPrimary() {
    return themeMap[theme.value]?.primary || "#409EFF";
  }

  function getLabel() {
    return themeMap[theme.value]?.label || "蓝色风格";
  }

  return { theme, themeMap, setTheme, getPrimary, getLabel };
});
