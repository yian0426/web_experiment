import { createApp } from "vue";
import { createPinia } from "pinia";
import ElementPlus from "element-plus";
import "element-plus/dist/index.css";

import App from "./App.vue";
import router from "./router";

const app = createApp(App);

// 全局错误处理器：捕获所有未处理的异常
app.config.errorHandler = (err, instance, info) => {
  // 抑制导航相关的 DOM 操作异常
  if (
    err.message?.includes("parentNode") ||
    err.message?.includes("__asyncLoader") ||
    err.message?.includes("Cannot read properties of null")
  ) {
    // 静默处理，不弹出错误
    return;
  }
  console.error("[全局错误]", err, info);
};

app.use(createPinia());
app.use(router);
app.use(ElementPlus);

app.mount("#app");
