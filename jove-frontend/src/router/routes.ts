// 公共路由
export const constantRoutes = [
  {
    path: "/login",
    name: "Login",
    component: () => import("@/views/login/index.vue"),
    meta: {
      title: "登录"
    }
  },
  {
    path: "/redirect",
    component: () => import("@/layout/index.vue"),
    children: [
      {
        path: "/redirect/:path(.*)",
        component: () => import("@/layout/redirect.vue")
      }
    ]
  },
  {
    path: "/:pathMatch(.*)*",
    component: () => import("@/views/error/404.vue")
  }
];

// 动态路由（后端返回）
export const dynamicRoutes = [
  {
    path: "/",
    component: () => import("@/layout/index.vue"),
    redirect: "/welcome",
    meta: {
      title: "首页",
      icon: "home"
    },
    children: [
      {
        path: "welcome",
        name: "Welcome",
        component: () => import("@/views/welcome/index.vue"),
        meta: {
          title: "首页",
          icon: "home"
        }
      }
    ]
  }
];
