# 前端（Vue 3 + TypeScript + Vite）

按《项目开发手册 v1.4》§3.3 / §5 初始化的工程骨架（对应任务 T4）。

## 环境

- Node 24.22.2（/home/user/tool/node，清单见仓库外 tool/技术栈版本.md）
- 依赖版本按手册 §5、§5.1 精确锁定，不要改成 ^ 或 ~ 范围

## 命令

    npm ci                 # 严格按 lockfile 安装
    npm run dev            # 开发服务器 :5173，/api 代理到 :8080
    npm run type-check     # vue-tsc 类型检查
    npm run build          # 类型检查 + 生产构建，输出 dist/
    npm run test:unit      # Vitest 单元测试

## 目录

    src/
    ├─ api/          # http 实例、令牌内存存储、公开/认证接口
    ├─ assets/       # 全局样式
    ├─ components/   # 页头页脚等通用组件
    ├─ layouts/      # PublicLayout / AdminLayout
    ├─ router/       # 路由表，与手册 §3.2 一一对应
    ├─ stores/       # Pinia（auth）
    ├─ types/        # API 类型，与 §7.1 响应结构一致
    ├─ utils/        # 工具函数（含单测）
    └─ views/
       ├─ public/    # 8 个公开页面
       └─ admin/     # 6 个后台页面

## 约定

- 令牌只存内存（src/api/token.ts），刷新即失效——手册 §7.1 的硬性规定
- 页面刷新丢失登录态是预期行为，不要改成 localStorage
- 当前为骨架：页面内容、后台 CRUD、留言表单分别在 T5 / T8 / T9 实现
