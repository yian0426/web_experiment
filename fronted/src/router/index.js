import { createRouter, createWebHistory } from "vue-router";

const routes = [
  {
    path: "/",
    redirect: "/login",
  },
  {
    path: "/login",
    name: "Login",
    component: () => import("@/views/LoginView.vue"),
    meta: { title: "登录" },
  },
  {
    path: "/register",
    name: "Register",
    component: () => import("@/views/RegisterView.vue"),
    meta: { title: "注册" },
  },
  {
    path: "/change-password",
    name: "ChangePassword",
    component: () => import("@/views/ChangePasswordView.vue"),
    meta: { title: "修改密码" },
  },
  {
    path: "/home",
    name: "Home",
    component: () => import("@/views/HomeView.vue"),
    redirect: "/home/welcome",
    children: [
      {
        path: "welcome",
        name: "Welcome",
        component: () => import("@/views/WelcomeView.vue"),
        meta: { title: "首页" },
      },
      {
        path: "users",
        name: "Users",
        component: () => import("@/views/UsersView.vue"),
        meta: { title: "用户管理" },
      },
      {
        path: "articles",
        name: "Articles",
        component: () => import("@/views/ArticlesView.vue"),
        meta: { title: "文章管理" },
      },
    ],
  },
];

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
});

router.beforeEach((to, from) => {
  document.title =
    (to.meta.title ? to.meta.title + " - " : "") + "综合管理系统";

  // 路由守卫：进入 /home 需要已登录
  const isLoggedIn = !!localStorage.getItem("currentUser");
  if (to.path.startsWith("/home") && !isLoggedIn) {
    return "/login";
  }
});

// 全局导航错误处理：抑制导航重复异常
router.onError((err) => {
  if (err.name !== "NavigationDuplicated") {
    console.error("路由错误:", err);
  }
});

export default router;
