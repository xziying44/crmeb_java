# 祺迹优选（CRMEB Java 定制版）

基于 CRMEB 开源商城 Java 版 1.4 二次开发的定制电商系统，包含 PC 管理后台、移动商城、业务员 H5 端和后端 API 服务。

> `custom` 是本项目的主分支（开发主线）；`1.4` 仅用于跟踪 CRMEB 上游代码。

## 目录结构

| 目录 | 说明 | 技术栈 |
|------|------|--------|
| `admin/` | PC 管理后台 | Vue 2.6 + Element UI 2.15 |
| `app/` | 移动商城（H5 / 微信小程序 / APP） | uni-app（HBuilderX 开发） |
| `salesman/` | 业务员 H5 端 | Vue 3 + Vite + Vant 4 + Pinia + TypeScript |
| `crmeb/` | 后端 Maven 多模块工程 | Spring Boot 2.2.6 + MyBatis-Plus 3.3.1 + Spring Security，JDK 8 |
| `docker/mysql/init/` | Docker 首次启动时自动导入的 SQL | MySQL 8.0 |
| `docs/plans/` | 定制功能的设计与实施文档 | Markdown |
| `DEPLOY.md` | 生产环境部署指南（宝塔面板） | — |

后端模块：

| 模块 | 说明 | 默认端口（dev / prod） |
|------|------|------------------------|
| `crmeb-admin` | 管理端 API + 定时任务 | 20500 / 20400 |
| `crmeb-front` | 移动端 API | 20510 / 20410 |
| `crmeb-service` | 业务逻辑 | — |
| `crmeb-common` | 实体模型、常量、工具类、异常处理 | — |

依赖关系：`crmeb-admin` / `crmeb-front` → `crmeb-service` → `crmeb-common`。

## 定制功能

相对 CRMEB 上游 1.4，本项目新增/改造了以下能力：

| 功能 | 说明 | 主要位置 |
|------|------|----------|
| 业务员体系 | 业务员与客户管理、客户绑定、推广二维码、业绩统计，独立的业务员 H5 端 | `admin/src/views/salesman/`、`salesman/`、`crmeb-common/model/salesman/`、`SalesmanBindController` |
| 销存 / 库存 | 供应商、采购入库、出库/入库、盘点、库存流水、库存报表 | `admin/src/views/stock/`、`crmeb-common/model/stock/`、`Stock*Controller` |
| 买赠 / 满减 | 买赠活动、满减活动（按参与商品子总额计算）、活动商品列表接口 | `admin/src/views/marketing/promotion/`、`crmeb-common/model/promotion/`、`BuyGiftController`、`FullReductionController` |
| 代金券 | 代金券购买、抵扣、取消/退款回滚；发券先原子扣减，防止并发超发 | `admin/src/views/marketing/voucher/`、`VoucherController`、订单/优惠券 Service |
| 活动横幅 | 管理端配置横幅，移动端首页展示 | `admin/src/views/marketing/banner/`、`crmeb-common/model/activity/`、`ActivityBannerController` |
| 首页分类宫格 | 移动端首页分类宫格组件 | `app/` 首页组件 |
| 一号通开关 | 一号通功能可选开关，默认关闭，未配置时页面不报错 | 相关 `SystemConfig` 与服务层 |
| 安全与并发加固 | 生产库/Redis 口令改为环境变量注入；核销、库存、优惠券改为原子条件更新 | `application-prod.yml`、订单/库存/优惠券 Service |

## 分支规范

| 分支 | 定位 |
|------|------|
| `custom` | **主分支（开发主线）**，所有定制功能与修复最终在此汇总 |
| `1.4` | 上游 CRMEB 官方分支，仅用于跟踪上游代码，不直接提交业务改动 |
| `feature/*`、`fix/*` 等 | 特性/修复分支，从 `custom` 拉出，开发完成后合并回 `custom` |

**收尾要求：每次开发特性分支后，必须完成合并到 `custom` 分支才算收尾。**

1. 开发前从最新的 `custom` 拉出特性分支；
2. 功能自测通过后，将特性分支合并回 `custom`（推荐 PR/MR 或 `git merge --no-ff`）；
3. 合并后推送 `custom`，并删除已合并的特性分支（本地与远程）；
4. 只有合并进 `custom` 的代码才算交付完成，避免长期游离的分支把仓库搞乱。

> 需要同步上游更新时，从 `1.4` 合并进 `custom`，不要把定制改动反向提交到 `1.4`。

## 环境要求

- JDK 1.8
- Maven 3.6+
- Node.js：管理后台建议 Node 14/16（Vue CLI 4）；业务员端需 Node 20.19+ 或 22.12+（Vite 7）
- Docker + Docker Compose（本地 MySQL / Redis）
- HBuilderX（移动端）

## 本地开发

### 1. 启动 MySQL / Redis

```bash
cp .env.example .env   # 按需修改端口和口令
docker compose up -d mysql redis
```

`.env.example` 默认映射：MySQL `127.0.0.1:3307`（库名 `single_open`），Redis `127.0.0.1:6380`。

首次创建数据卷时会自动执行 `docker/mysql/init/` 下的 SQL（01 基础库 → 02 促销表 → 03 活动横幅 → 04 业务员 → 05 演示图片）。数据卷已存在时不会重复执行；如需重新初始化，可执行 `docker compose down -v`（会删除本地数据，谨慎操作）。

> 注意：`docker/mysql/init/` 下的 `.sql` 目前也被 `.gitignore` 忽略，全新克隆仓库后需从现有工作区拷贝这些脚本。

### 2. 启动后端

```bash
cd crmeb
mvn clean install -DskipTests

# 管理端 API（端口 20500）
cd crmeb-admin && mvn spring-boot:run

# 移动端 API（端口 20510）
cd crmeb-front && mvn spring-boot:run
```

- 管理端 Swagger：<http://localhost:20500/doc.html>
- 移动端 Swagger：<http://localhost:20510/doc.html>

### 3. 启动管理后台

```bash
cd admin
npm install
npm run dev        # http://localhost:9527
```

开发环境接口地址在 `admin/.env.development` 的 `VUE_APP_BASE_API` 中配置（本地开发指向 `http://localhost:20500`）。Docker 开发环境使用 `admin/.env.docker`，通过 devServer 代理转发。

### 4. 启动业务员端

```bash
cd salesman
npm install
npm run dev        # http://localhost:5173
```

Vite 已将 `/api` 代理到 `http://localhost:20500`。

### 5. 运行移动端

用 HBuilderX 打开 `app/`，运行到 H5 / 微信小程序 / APP。应用名称为「祺迹优选」，API 地址在 `app/config/app.js` 的 `HTTP_REQUEST_URL` 中配置（本地开发改为 `http://localhost:20510`）。

## 配置说明

### 开发环境

| 文件 | 用途 |
|------|------|
| `crmeb/crmeb-admin/src/main/resources/application-dev.yml` | 管理端 API：端口 20500、MySQL 3307、Redis 6380 |
| `crmeb/crmeb-front/src/main/resources/application-dev.yml` | 移动端 API：端口 20510、MySQL 3307、Redis 6380 |
| `admin/.env.development` | 管理后台本地接口地址 |
| `admin/.env.docker` | 管理后台 Docker 开发环境 |
| `.env` | Docker Compose 变量（已 gitignore，不要提交） |

### 生产环境

`application-prod.yml` 已改为环境变量注入，**禁止在生产配置中提交明文口令**：

| 变量 | 必填 | 默认值 | 说明 |
|------|------|--------|------|
| `DB_PASSWORD` | 是 | 无 | 数据库口令，未设置会启动失败 |
| `DB_HOST` | 否 | `127.0.0.1` | 数据库地址 |
| `DB_PORT` | 否 | `3306` | 数据库端口 |
| `DB_NAME` | 否 | `crmeb` | 数据库名 |
| `DB_USERNAME` | 否 | `crmeb` | 数据库用户 |
| `REDIS_HOST` | 否 | `127.0.0.1` | Redis 地址 |
| `REDIS_PORT` | 否 | `6379` | Redis 端口 |
| `REDIS_PASSWORD` | 否 | 空 | Redis 口令 |

生产环境端口为管理端 `20400`、移动端 `20410`，上传目录默认 `/www/server/crmeb/upload/`。完整部署步骤见 [DEPLOY.md](DEPLOY.md)。

## 数据库脚本

手动部署时按以下顺序导入：

| 顺序 | 脚本 | 说明 |
|------|------|------|
| 1 | `crmeb/sql/Crmeb_v1.4.sql` | 基础库（必须最先导入） |
| 2 | `crmeb/crmeb-common/src/main/resources/sql/promotion_tables.sql` | 买赠 / 满减 / 代金券表 |
| 3 | `crmeb/sql/activity_banner.sql` | 活动横幅表与菜单 |
| 4 | `crmeb/sql/salesman_schema.sql` | 业务员表与菜单 |
| 5 | `crmeb/sql/inventory_tables.sql`、`crmeb/sql/inventory_menu.sql` | 销存 / 库存表与菜单 |
| 6 | `crmeb/sql/update_menu_names.sql` | 菜单名称调整（按需执行） |

> 注意：根目录 `.gitignore` 默认忽略 `*.sql`，目前仅 `Crmeb_v1.4.sql`、`activity_banner.sql`、`salesman_schema.sql` 已纳入版本管理。全新克隆仓库时，促销和库存脚本需从现有工作区或部署包获取。

## 测试

```bash
cd crmeb

# 运行全部测试
mvn test

# 运行单个测试类 / 方法
mvn -pl crmeb-service test -Dtest=ClassName
mvn -pl crmeb-service test -Dtest=ClassName#methodName
```

现有测试覆盖优惠券超发、代金券回滚、订单核销并发、满减计算范围、业务员等关键逻辑。修改订单、库存、优惠券等并发敏感代码时，应补充或更新对应测试。

## 构建与部署

```bash
# 后端 JAR
cd crmeb && mvn clean package -DskipTests
# 产物：crmeb/crmeb-admin/target/Crmeb-admin.jar
#       crmeb/crmeb-front/target/Crmeb-front.jar

# 管理后台
cd admin && npm run build:prod     # 产物：admin/dist/
```

生产部署（宝塔、Nginx、systemd、环境变量）详见 [DEPLOY.md](DEPLOY.md)。

## 相关文档

- 设计与实施记录：`docs/plans/`
- 生产部署指南：[DEPLOY.md](DEPLOY.md)
- 接口文档：启动后访问 `/doc.html`

## License

本项目基于 CRMEB 开源商城 Java 版（Apache-2.0）二次开发，遵循 Apache-2.0 协议。
