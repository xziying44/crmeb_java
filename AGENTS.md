# AGENTS.md

本文件用于指导 AI 编码代理在本仓库中工作。开始修改前请先阅读本文件和 `README.md`。

## 项目定位

- 项目名称：祺迹优选（CRMEB Java 定制版）。
- 基线：CRMEB 开源商城 Java 版 1.4，已按定制需求做了大量二次开发。
- 这是定制项目，**`custom` 是主分支（开发主线）**；`1.4` 是上游官方分支，仅用于跟踪上游代码。
- 定制能力包括：业务员体系、销存/库存、买赠/满减、代金券、活动横幅、首页分类宫格、一号通开关，以及订单/库存/优惠券的并发安全加固。

## 分支规范（必须遵守）

| 分支 | 用途 |
|------|------|
| `custom` | 主分支，所有定制功能与修复最终汇总于此 |
| `1.4` | 上游 CRMEB 官方分支，仅跟踪上游，不提交业务改动 |
| `feature/*`、`fix/*` | 特性/修复分支，从最新的 `custom` 拉出 |

**收尾要求：特性分支开发完成后，必须合并回 `custom` 才算完成。**

1. 开发前先同步并基于最新的 `custom` 创建特性分支；
2. 自测通过后合并回 `custom`（推荐 PR/MR 或 `git merge --no-ff`）；
3. 推送 `custom`，删除已合并的特性分支（本地与远程）；
4. 未合入 `custom` 的改动不得视为交付完成。

同步上游时从 `1.4` 合并进 `custom`，不要反向把定制代码提交到 `1.4`。未经用户明确要求，不要自行提交、推送或合并分支。

## 仓库结构

```
admin/      PC 管理后台（Vue 2.6 + Element UI 2.15）
app/        移动商城（uni-app，HBuilderX 开发）
salesman/   业务员 H5（Vue 3 + Vite + Vant 4 + Pinia + TypeScript）
crmeb/      后端 Maven 多模块工程
  crmeb-common   实体模型、常量、工具类、异常处理
  crmeb-service  业务逻辑、DAO
  crmeb-admin    管理端 API + 定时任务（dev 20500 / prod 20400）
  crmeb-front    移动端 API（dev 20510 / prod 20410）
docker/     Docker 相关配置与 MySQL 初始化脚本
docs/plans/ 定制功能设计与实施文档
DEPLOY.md   生产部署指南
```

## 本地环境

- JDK 1.8、Maven 3.6+；管理后台建议 Node 14/16（Vue CLI 4），业务员端需 Node 20.19+ 或 22.12+（Vite 7）。
- MySQL 8.0 / Redis 6 由 Docker Compose 提供：
  - MySQL：`127.0.0.1:3307`，数据库 `single_open`；
  - Redis：`127.0.0.1:6380`；
  - 变量见 `.env`（已 gitignore），模板见 `.env.example`。
- 管理后台 dev 端口 9527；业务员端 dev 端口 5173（`/api` 代理到 20500）。

## 常用命令

```bash
# 后端构建
cd crmeb && mvn clean install -DskipTests

# 启动管理端 API（20500）
cd crmeb/crmeb-admin && mvn spring-boot:run

# 启动移动端 API（20510）
cd crmeb/crmeb-front && mvn spring-boot:run

# 运行测试
cd crmeb && mvn test
mvn -pl crmeb-service test -Dtest=ClassName
mvn -pl crmeb-service test -Dtest=ClassName#methodName

# 管理后台
cd admin && npm install && npm run dev
cd admin && npm run lint && npm run test:unit

# 业务员端
cd salesman && npm install && npm run dev

# 本地基础设施
docker compose up -d mysql redis
```

移动端用 HBuilderX 打开 `app/` 运行；本地 API 地址在 `app/config/app.js` 的 `HTTP_REQUEST_URL` 中配置。

## 配置与安全

- 开发配置：`crmeb/crmeb-admin|front/src/main/resources/application-dev.yml`。
- 生产配置：`application-prod.yml` 使用环境变量：
  - 必填 `DB_PASSWORD`；
  - 可选 `DB_HOST`、`DB_PORT`、`DB_NAME`、`DB_USERNAME`、`REDIS_HOST`、`REDIS_PORT`、`REDIS_PASSWORD`。
- 严禁在配置、代码、日志、测试或文档中写入明文口令/密钥。
- `.env`、上传目录、构建产物等已在 `.gitignore` 中忽略，不要强行加入版本管理。
- 生产上传目录默认 `/www/server/crmeb/upload/`；改动部署相关配置时同步更新 `DEPLOY.md`。

## 后端开发约定

- Controller：`com.zbkj.admin.controller.*` / `com.zbkj.front.controller.*`
- Service 接口：`com.zbkj.service.service.*`
- Service 实现：`com.zbkj.service.service.impl.*`
- DAO：`com.zbkj.service.dao.*`
- 实体模型：`com.zbkj.common.model.{业务模块}.*`
- 请求/响应对象：`com.zbkj.common.request.*` / `com.zbkj.common.response.*`
- VO：`com.zbkj.common.vo.*`
- 使用 Lombok（`@Data`、`@Slf4j`）和 Swagger 注解（`@Api`、`@ApiOperation`）。
- 动态配置优先使用 `SystemConfig` 表，避免硬编码。
- 订单、库存、优惠券等并发敏感逻辑必须使用原子条件更新，不允许“先查后改”的无保护写法；修改时补充或更新 `crmeb-service/src/test/java` 下的单元测试。
- 新增业务模块时，按现有 `salesman`、`stock`、`promotion` 的目录组织方式放置 Model、DAO、Service 和 Controller。

## 前端开发约定

- 管理后台：页面在 `admin/src/views/`，API 封装在 `admin/src/api/`；遵循 ESLint + Prettier（单引号、无分号、2 空格缩进）。
- 移动端：uni-app 项目，使用 HBuilderX 运行；页面在 `app/pages/`，接口封装在 `app/api/`。
- 业务员端：Vue 3 `<script setup>` + TypeScript，页面在 `salesman/src/views/`，接口在 `salesman/src/api/`。
- 前端改动需与后端接口字段保持一致；新增接口时同步更新对应的请求封装。

## 数据库

- 基础库：`crmeb/sql/Crmeb_v1.4.sql`。
- 促销表：`crmeb/crmeb-common/src/main/resources/sql/promotion_tables.sql`。
- 活动横幅：`crmeb/sql/activity_banner.sql`。
- 业务员：`crmeb/sql/salesman_schema.sql`。
- 库存：`crmeb/sql/inventory_tables.sql`、`inventory_menu.sql`。
- Docker 首次启动按 `docker/mysql/init/01~05` 顺序自动导入。
- 注意：`.gitignore` 默认忽略 `*.sql`，仅部分脚本已纳入版本管理；新增或修改表结构时，确认脚本能被交付流程获取。

## 测试与验证

- 后端：`cd crmeb && mvn test`。
- 现有测试覆盖优惠券超发、代金券回滚、订单核销并发、满减范围、业务员等关键逻辑。
- 管理后台：`cd admin && npm run lint && npm run test:unit`。
- 完成改动前运行与改动范围相关的测试；无法运行时明确说明原因和影响范围。

## 文档

- 项目总览、启动方式、分支规范以 `README.md` 为准，改动相关流程时同步更新。
- 新功能的设计与实施记录放在 `docs/plans/`。
- 部署或配置变化同步更新 `DEPLOY.md`。
