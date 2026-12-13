# Jay Boot 管理端

基于 `Vue 3 + TypeScript + Vite` 的前端项目。

## 技术栈

- Vue 3（Composition API）
- Vue Router 4
- Pinia
- Ant Design Vue
- Vite

## 当前主要路由

- `/admin/dashboard` 控制台总览
- `/admin/users` 用户管理
- `/admin/plans` 套餐管理
- `/admin/mails/channels` 邮件通道管理
- `/admin/mails/templates` 邮件模板管理
- `/admin/mails/logs` 邮件发送日志
- `/admin/logs/requests` 请求日志
- `/admin/logs/errors` 异常日志
- `/admin/logs/operations` 操作日志
- `/admin/auth/login` 管理端登录
- `/admin/auth/register` 管理端注册

## 本地命令

```bash
npm ci
npx vite
```

在另一个终端中可执行生产构建。

```bash
npm run build
```
