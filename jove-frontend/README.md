# Jove Admin Frontend

Jove Admin 前端基于 Vue 3、Vite 和 Element Plus 构建，使用 `pure-admin-thin` 作为基础模板，负责后台管理系统的布局、动态菜单、权限路由和业务页面。

## 技术栈

- Vue 3.5
- Vite 7
- TypeScript
- Element Plus
- Pinia
- Vue Router
- Tailwind CSS
- Axios
- Iconify

## 开发

```bash
pnpm install
pnpm dev
```

默认开发地址：`http://localhost:8848`。

## 常用命令

```bash
pnpm dev          # 启动开发服务
pnpm build        # 生产构建
pnpm typecheck    # 类型检查
pnpm lint         # ESLint + Prettier + StyleLint
```

## 目录结构

```text
src/
├── api/          # API 请求封装
├── views/        # 业务页面
├── layout/       # 布局、侧栏、顶部栏、标签页
├── router/       # 路由和权限守卫
├── store/        # Pinia 状态
├── components/   # 通用组件
├── utils/        # HTTP、鉴权、消息等工具
└── style/        # 全局样式
```

## 路由和菜单

前端登录后从后端获取菜单树，并转换为 Vue Router 动态路由。菜单标题、图标、路径、组件地址和按钮权限均以后端 `sys_menu` 数据为准。

菜单图标支持 Iconify 名称，例如：

```text
ri:user-3-line
ri:team-line
ri:settings-3-line
```

## 环境变量

环境文件位于项目根目录：

- `.env`
- `.env.development`
- `.env.staging`
- `.env.production`

常用变量：

| 变量                  | 说明         |
| --------------------- | ------------ |
| `VITE_PORT`           | 开发服务端口 |
| `VITE_API_URL`        | API 前缀     |
| `VITE_ROUTER_HISTORY` | 路由模式     |
| `VITE_PUBLIC_PATH`    | 静态资源前缀 |

## License

MIT
