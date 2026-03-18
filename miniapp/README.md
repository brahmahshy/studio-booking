# 摄影棚预约小程序 - 前端

## 项目简介
基于 UniApp + Vue3 的摄影棚预约小程序前端项目。

## 技术栈
- UniApp 3.x
- Vue 3
- Vite
- Pinia
- Sass
- uView Plus

## 开发

```bash
# 安装依赖
npm install

# 开发模式
npm run dev

# 构建
npm run build
```

## 页面结构

| 页面 | 路径 |
|------|------|
| 首页 | pages/index/index |
| 场景列表 | pages/studio/list |
| 场景详情 | pages/studio/detail |
| 预约日历 | pages/booking/calendar |
| 预约表单 | pages/booking/form |
| 订单列表 | pages/order/list |
| 会员中心 | pages/member/index |
| 个人中心 | pages/user/index |
| 登录 | pages/user/login |
| 注册 | pages/user/register |
| 分销中心 | pages/affiliate/index |

## 配置

修改 `src/utils/request.js` 中的 `baseURL` 为你的后端API地址：

```javascript
const request = axios.create({
  baseURL: 'http://localhost:8080/api/v1',
  // ...
})
```

## 目录结构

```
src/
├── api/              # API封装
├── components/       # 公共组件
├── pages/           # 页面
│   ├── index/       # 首页
│   ├── studio/      # 场景
│   ├── booking/     # 预约
│   ├── order/      # 订单
│   ├── member/     # 会员
│   ├── affiliate/  # 分销
│   └── user/       # 用户
├── router/          # 路由
├── store/           # 状态管理
├── styles/         # 样式
└── utils/          # 工具
```
