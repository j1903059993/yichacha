# 衣查查（yichacha）— 多租户服饰管理与极速查价报价系统

一套面向服装档口/门店的多租户 SaaS 系统：**总管理后台管理商户**，**商户通过手机 H5（兼顾 PC 管理与后续微信小程序）极速录款、查价并一键生成报价单发给顾客**。

## 技术栈

| 模块 | 目录 | 技术栈 |
| :--- | :--- | :--- |
| **后端 API** | `backend/` | Java 21 + Spring Boot 3.4 + MyBatis-Plus 3.5（含 `TenantLineInnerInterceptor` 多租户行级隔离）+ MySQL 8 + Redis 7 + JWT |
| **总后台 & 商户 PC** | `frontend-pc/` | Vue 3 + Vite + TypeScript + Element Plus + Pinia + Vue Router |
| **商户手机 H5 & 小程序** | `frontend-mobile/` | uni-app (Vue 3 + Vite + TypeScript + Pinia)，一套代码同时编译手机 H5 与微信小程序 |
| **部署编排** | `deploy/` | Docker Compose + Nginx 单域名多端分发 + MySQL 初始化脚本 |

## 核心特性

- **多租户绝对隔离**：基于 MyBatis-Plus `TenantLineInnerInterceptor` 自动为 `categories`、`garments`、`garment_skus`、`price_bundles`、`quote_records` 注入 `merchant_id`；总后台停用商户后通过 Redis 实时拦截登录态。
- **价格隐私保护**：店员角色在后端接口层自动屏蔽进货成本价（`costPrice`）；手机端/PC 端内置一键「顾客防窥模式」隐藏成本价与底价。
- **一期统一定价 → 二期平滑扩展 SKU 独立价与搭配组合价**：数据库已预建 `garment_skus`、`price_bundles`、`price_bundle_items` 表，后端抽象统一 `PricingService`。
- **极速查价与报价**：录款自动生成中文拼音首字母索引（支持款号/名称/拼音/条码检索），支持「复制上一款」、多款加入报价篮、零售/批发价切换、一键复制微信报价文案并保存历史快照。

## 默认演示账号（首次启动自动初始化）

| 角色 | 账号 | 密码 | 说明 |
| :--- | :--- | :--- | :--- |
| **平台总管** | `admin` | `admin123` | 登录 PC 端进入总管理后台（商户开户/续期/停用/重置密码） |
| **演示商户老板** | `demo_boss` | `123456` | 登录手机 H5 或 PC 端（可见全部价格含进货成本价、可管员工） |
| **演示商户店员** | `demo_staff` | `123456` | 登录手机 H5 或 PC 端（后端接口自动屏蔽成本价） |

> 生产环境上线后，请务必第一时间修改 `admin` 密码或关闭 `yichacha.seed.enabled`。

---

## 本地开发启动

### 1. 启动 MySQL 8 & Redis 7
```bash
docker compose -f deploy/docker-compose.dev.yml up -d
```

### 2. 启动后端（端口 8080）
```bash
cd backend
mvn spring-boot:run
```

### 3. 启动 PC 端（总后台 + 商户 PC，端口 5173）
```bash
cd frontend-pc
pnpm install
pnpm dev
```

### 4. 启动商户手机 H5（端口 5174）
```bash
cd frontend-mobile
pnpm install
pnpm dev:h5
# 后期编译微信小程序（产物在 dist/build/mp-weixin，用微信开发者工具打开即可）：
pnpm build:mp-weixin
```

---

## 自有服务器一键部署（Docker Compose）

1. 在服务器上安装 Docker 与 Docker Compose，并拉取本仓库代码。
2. 复制环境变量模板并修改密码与 JWT 密钥：
   ```bash
   cp deploy/.env.example deploy/.env
   vim deploy/.env
   ```
3. 一键构建并启动整套服务（MySQL + Redis + Backend + Nginx + 前端 PC/H5）：
   ```bash
   docker compose --env-file deploy/.env -f deploy/docker-compose.prod.yml up -d --build
   ```
4. 访问地址（建议在服务器或宿主机反代层挂上 HTTPS 证书，便于手机扫码与后期微信小程序接入）：
   - 商户手机 H5：`http://你的域名/`
   - 总管理后台 & 商户 PC 端：`http://你的域名/pc/`（或 `/admin` 自动跳转）
   - 后端统一 API：`http://你的域名/api/`