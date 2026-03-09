# App 前端重构实施计划

> **For Claude:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.
>
> **执行约束：** 每个编码任务开始前先使用 `@superpowers:test-driven-development`；若出现编译失败、接口异常或联调偏差，立即使用 `@superpowers:systematic-debugging`。

**Goal:** 完成首页分类宫格、活动横幅、活动详情页，以及配套促销活动后台管理与 DIY 装修能力。

**Architecture:** 以后端新增“促销活动”领域模型为中心，统一提供管理端 CRUD 与移动端查询接口；管理端在营销模块新增活动管理页面，并在 DIY 装修中补齐“分类宫格”“活动横幅”两类组件；App 端复用 DIY 渲染链路新增组件展示，并新增独立活动详情页承接跳转。

**Tech Stack:** Java 8 + Spring Boot 2.2.6 + MyBatis-Plus 3.3.1 + JUnit5/Mockito / Vue 2 + Element UI / uni-app + Vue 2

---

## 实施前置说明

### 关键落点

- 后端公共模型层：`crmeb/crmeb-common/src/main/java/com/zbkj/common`
- 后端服务层：`crmeb/crmeb-service/src/main/java/com/zbkj/service`
- 移动端接口层：`crmeb/crmeb-front/src/main/java/com/zbkj/front/controller`
- 管理端接口层：`crmeb/crmeb-admin/src/main/java/com/zbkj/admin/controller`
- Admin 营销页面：`admin/src/views/marketing`
- Admin DIY 装修：`admin/src/views/design/components`
- App 首页与活动页：`app/pages/index`、`app/pages/activity`、`app/components/homeIndex`

### 已验证的参考模式

1. 促销后端范式：`crmeb/crmeb-service/src/main/java/com/zbkj/service/service/promotion`
2. DIY 组件范式：`admin/src/views/design/components/mobilePage/home_menu.vue`、`admin/src/views/design/components/mobileConfig/c_home_menu.vue`
3. App 活动接口范式：`app/api/activity.js`
4. App 首页 DIY 渲染范式：`app/pages/index/index.vue`
5. 管理端营销页范式：`admin/src/views/marketing/promotion/fullReduction/index.vue`、`admin/src/views/marketing/voucher/index.vue`

### 实施决策

- 首页活动横幅组件不直接信任 DIY 快照数据，改为以 DIY 中选择的 `activityId` 列表为准，请求后端活动列表接口获取最新可展示数据。
- 分类宫格组件复用现有 DIY 分类选择器能力，保存分类 ID、名称、图标快照，前端仅负责展示与跳转。
- 活动商品列表接口直接返回适合 App 渲染的商品摘要对象，价格字段使用字符串，未登录时由后端统一返回“登录后查看”。
- DIY 组件注册继续沿用 `require.context` 自动发现机制，新增 `.vue` 文件后不额外改注册表。

## 阶段一：后端促销活动领域建模

### Task 1: 新增促销活动建表脚本

**Files:**
- Create: `crmeb/sql/promotion_activity_tables.sql`

**Step 1: 编写活动主表和活动商品关联表脚本**

- 新增 `store_promotion_activity` 表，字段包含标题、横幅图、时间区间、状态、排序、展示开关、描述。
- 新增 `store_promotion_activity_product` 表，字段包含活动 ID、商品 ID、排序、创建时间。
- 为 `status`、`start_time`、`end_time`、`activity_id`、`product_id` 增加索引。

**Step 2: 自检 SQL 可读性**

- 字段命名与 `crmeb/sql/inventory_tables.sql` 保持一致风格。
- 备注全部使用中文。

**Step 3: 提交**

```bash
git add crmeb/sql/promotion_activity_tables.sql
git commit -m "feat: 新增促销活动数据表脚本"
```

---

### Task 2: 新增活动实体、DAO 与基础常量

**Files:**
- Create: `crmeb/crmeb-common/src/main/java/com/zbkj/common/model/promotion/PromotionActivity.java`
- Create: `crmeb/crmeb-common/src/main/java/com/zbkj/common/model/promotion/PromotionActivityProduct.java`
- Create: `crmeb/crmeb-common/src/main/java/com/zbkj/common/constants/PromotionActivityConstants.java`
- Create: `crmeb/crmeb-service/src/main/java/com/zbkj/service/dao/PromotionActivityDao.java`
- Create: `crmeb/crmeb-service/src/main/java/com/zbkj/service/dao/PromotionActivityProductDao.java`

**Step 1: 参考既有营销实体补齐模型类**

- 参考 `crmeb/crmeb-common/src/main/java/com/zbkj/common/model/promotion/FullReduction.java` 的注解风格。
- 状态常量统一定义为“未开始 / 进行中 / 已结束”。
- `isShow`、`sort`、`createTime`、`updateTime` 与现有模型字段命名保持一致。

**Step 2: 新增 MyBatis-Plus DAO 接口**

- DAO 仅继承 `BaseMapper`，不提前引入 XML。
- 若后续需要复杂查询，优先在 Service 中通过 LambdaQueryWrapper 处理。

**Step 3: 编译公共模块**

Run: `cd crmeb && JAVA_HOME=$(/usr/libexec/java_home -v 1.8) PATH="$JAVA_HOME/bin:$PATH" mvn -q -pl crmeb-common,crmeb-service -am compile`
Expected: `BUILD SUCCESS`

**Step 4: 提交**

```bash
git add crmeb/crmeb-common/src/main/java/com/zbkj/common/model/promotion crmeb/crmeb-common/src/main/java/com/zbkj/common/constants/PromotionActivityConstants.java crmeb/crmeb-service/src/main/java/com/zbkj/service/dao/PromotionActivityDao.java crmeb/crmeb-service/src/main/java/com/zbkj/service/dao/PromotionActivityProductDao.java
git commit -m "feat: 新增促销活动基础实体与DAO"
```

---

### Task 3: 先补请求对象、响应对象与服务层单测骨架

**Files:**
- Create: `crmeb/crmeb-common/src/main/java/com/zbkj/common/request/PromotionActivitySearchRequest.java`
- Create: `crmeb/crmeb-common/src/main/java/com/zbkj/common/request/PromotionActivitySaveRequest.java`
- Create: `crmeb/crmeb-common/src/main/java/com/zbkj/common/request/PromotionActivityProductAddRequest.java`
- Create: `crmeb/crmeb-common/src/main/java/com/zbkj/common/response/PromotionActivityAdminResponse.java`
- Create: `crmeb/crmeb-common/src/main/java/com/zbkj/common/response/PromotionActivityFrontResponse.java`
- Create: `crmeb/crmeb-common/src/main/java/com/zbkj/common/response/PromotionActivityDetailResponse.java`
- Create: `crmeb/crmeb-common/src/main/java/com/zbkj/common/response/PromotionActivityProductResponse.java`
- Create: `crmeb/crmeb-service/src/test/java/com/zbkj/service/service/impl/PromotionActivityServiceImplTest.java`

**Step 1: 先写失败的服务层单测**

- 覆盖以下边界：
  - 活动时间为空或结束时间早于开始时间时拒绝保存。
  - `activityIds` 为空时首页活动列表返回空集合。
  - 未登录用户查询活动商品列表时价格文案为“登录后查看”。
  - 已结束活动不出现在首页横幅可展示结果中。

**Step 2: 运行单测确认失败**

Run: `cd crmeb && JAVA_HOME=$(/usr/libexec/java_home -v 1.8) PATH="$JAVA_HOME/bin:$PATH" mvn -q -pl crmeb-service -Dtest=PromotionActivityServiceImplTest test`
Expected: 失败，提示 `PromotionActivityServiceImpl` 或相关方法尚不存在

**Step 3: 定义请求/响应对象**

- 保存请求对象包含标题、图片、时间、描述、是否展示、排序、商品 ID 列表。
- 前台活动列表响应只保留首页需要字段。
- 活动商品响应增加 `price` 字符串字段，避免前端自行拼装未登录文案。

**Step 4: 提交**

```bash
git add crmeb/crmeb-common/src/main/java/com/zbkj/common/request/PromotionActivitySearchRequest.java crmeb/crmeb-common/src/main/java/com/zbkj/common/request/PromotionActivitySaveRequest.java crmeb/crmeb-common/src/main/java/com/zbkj/common/request/PromotionActivityProductAddRequest.java crmeb/crmeb-common/src/main/java/com/zbkj/common/response/PromotionActivityAdminResponse.java crmeb/crmeb-common/src/main/java/com/zbkj/common/response/PromotionActivityFrontResponse.java crmeb/crmeb-common/src/main/java/com/zbkj/common/response/PromotionActivityDetailResponse.java crmeb/crmeb-common/src/main/java/com/zbkj/common/response/PromotionActivityProductResponse.java crmeb/crmeb-service/src/test/java/com/zbkj/service/service/impl/PromotionActivityServiceImplTest.java
git commit -m "test: 补充促销活动服务层测试骨架与DTO"
```

---

### Task 4: 实现服务接口、实现类与核心业务逻辑

**Files:**
- Create: `crmeb/crmeb-service/src/main/java/com/zbkj/service/service/PromotionActivityService.java`
- Create: `crmeb/crmeb-service/src/main/java/com/zbkj/service/service/PromotionActivityProductService.java`
- Create: `crmeb/crmeb-service/src/main/java/com/zbkj/service/service/impl/PromotionActivityServiceImpl.java`
- Create: `crmeb/crmeb-service/src/main/java/com/zbkj/service/service/impl/PromotionActivityProductServiceImpl.java`
- Modify: `crmeb/crmeb-service/src/test/java/com/zbkj/service/service/impl/PromotionActivityServiceImplTest.java`

**Step 1: 实现最小可通过逻辑**

- `PromotionActivityService` 提供：分页列表、详情、保存/更新、删除、首页查询、详情查询。
- `PromotionActivityProductService` 提供：按活动查询商品 ID、按活动重建商品关联、删除关联。
- 保存活动时统一走“主表保存 + 旧关联清空 + 新关联批量写入”。
- 活动状态不落库做定时刷新，统一在查询时根据时间推导，必要时同步写回数据库状态字段。

**Step 2: 复用现有商品服务拼装商品摘要**

- 参考 `StoreProductService` 现有查询能力，避免新增重复商品查询 SQL。
- 对已删除、下架商品做过滤，保证活动详情页不渲染脏数据。

**Step 3: 运行单测并修正实现**

Run: `cd crmeb && JAVA_HOME=$(/usr/libexec/java_home -v 1.8) PATH="$JAVA_HOME/bin:$PATH" mvn -q -pl crmeb-service -Dtest=PromotionActivityServiceImplTest test`
Expected: `Tests run` 完成且 `BUILD SUCCESS`

**Step 4: 提交**

```bash
git add crmeb/crmeb-service/src/main/java/com/zbkj/service/service/PromotionActivityService.java crmeb/crmeb-service/src/main/java/com/zbkj/service/service/PromotionActivityProductService.java crmeb/crmeb-service/src/main/java/com/zbkj/service/service/impl/PromotionActivityServiceImpl.java crmeb/crmeb-service/src/main/java/com/zbkj/service/service/impl/PromotionActivityProductServiceImpl.java crmeb/crmeb-service/src/test/java/com/zbkj/service/service/impl/PromotionActivityServiceImplTest.java
git commit -m "feat: 实现促销活动服务层核心逻辑"
```

---

### Task 5: 实现管理端与移动端控制器

**Files:**
- Create: `crmeb/crmeb-admin/src/main/java/com/zbkj/admin/controller/PromotionActivityController.java`
- Create: `crmeb/crmeb-front/src/main/java/com/zbkj/front/controller/PromotionActivityController.java`

**Step 1: 实现管理端接口**

- 路由前缀使用 `api/admin/promotion/activity`。
- 提供列表、详情、保存、更新、删除、添加商品、删除商品接口。
- 权限标识统一为：`admin:promotion:activity:list/info/save/update/delete/product`。

**Step 2: 实现移动端接口**

- 路由前缀使用 `api/front/promotion/activity`。
- 提供：
  - `GET /list`：支持 `page`、`limit`、`status`、`ids`。
  - `GET /detail/{id}`
  - `GET /product/list/{activityId}`

**Step 3: 编译前后台接口模块**

Run: `cd crmeb && JAVA_HOME=$(/usr/libexec/java_home -v 1.8) PATH="$JAVA_HOME/bin:$PATH" mvn -q -pl crmeb-admin,crmeb-front -am compile`
Expected: `BUILD SUCCESS`

**Step 4: 提交**

```bash
git add crmeb/crmeb-admin/src/main/java/com/zbkj/admin/controller/PromotionActivityController.java crmeb/crmeb-front/src/main/java/com/zbkj/front/controller/PromotionActivityController.java
git commit -m "feat: 新增促销活动前后台接口"
```

---

### Task 6: 补充菜单与权限 SQL

**Files:**
- Create: `crmeb/sql/promotion_activity_menu.sql`

**Step 1: 新增后台菜单 SQL**

- 将“活动管理”挂到“营销 / 促销活动”下。
- 子权限至少包含列表、详情、新增、编辑、删除。
- URL 与前端路由保持一致：`/marketing/promotion/activity`。

**Step 2: 自检幂等性与命名**

- 菜单名称、权限标识、排序值与 `crmeb/sql/inventory_menu.sql` 保持风格一致。

**Step 3: 提交**

```bash
git add crmeb/sql/promotion_activity_menu.sql
git commit -m "feat: 新增促销活动菜单权限脚本"
```

---

## 阶段二：管理端营销页与 DIY 装修组件

### Task 7: 扩展 Admin API 与营销路由

**Files:**
- Modify: `admin/src/api/promotion.js`
- Modify: `admin/src/router/modules/marketing.js`

**Step 1: 在 `promotion.js` 中新增活动管理 API**

- 新增 `promotionActivityListApi`
- 新增 `promotionActivityDetailApi`
- 新增 `promotionActivitySaveApi`
- 新增 `promotionActivityDeleteApi`
- 新增 `promotionActivityProductAddApi`
- 新增 `promotionActivityProductDeleteApi`

**Step 2: 在营销路由中挂载页面入口**

- 在 `promotion` 子路由下新增 `activity` 节点。
- 页面组件指向 `@/views/marketing/promotion/activity/index`。

**Step 3: 本地静态检查**

Run: `cd admin && npx eslint src/api/promotion.js src/router/modules/marketing.js`
Expected: 无报错输出

**Step 4: 提交**

```bash
git add admin/src/api/promotion.js admin/src/router/modules/marketing.js
git commit -m "feat: 扩展活动管理前端API与路由"
```

---

### Task 8: 新增活动管理列表页

**Files:**
- Create: `admin/src/views/marketing/promotion/activity/index.vue`

**Step 1: 搭建列表页骨架**

- 参考 `admin/src/views/marketing/voucher/index.vue` 与 `admin/src/views/marketing/promotion/fullReduction/index.vue`。
- 支持筛选：活动标题、状态、展示开关、时间区间。
- 表格列包含：活动标题、横幅图、时间、状态、排序、是否显示、商品数、操作。

**Step 2: 接入弹窗新增/编辑入口**

- 点击“新增活动”打开编辑弹窗。
- 点击“编辑”拉取详情并回填。
- 点击“删除”二次确认后刷新表格。

**Step 3: 手工验证列表行为**

- 能正常分页加载。
- 删除成功后列表刷新且页码不乱跳。

**Step 4: 提交**

```bash
git add admin/src/views/marketing/promotion/activity/index.vue
git commit -m "feat: 新增活动管理列表页"
```

---

### Task 9: 新增活动编辑弹窗并复用商品选择器

**Files:**
- Create: `admin/src/views/marketing/promotion/activity/components/edit.vue`
- Modify: `admin/src/views/marketing/promotion/activity/index.vue`

**Step 1: 搭建表单结构**

- 字段：标题、横幅图、开始时间、结束时间、排序、是否显示、活动描述。
- 商品选择复用后台现有商品弹窗能力，交互参照 `admin/src/views/marketing/promotion/fullReduction/components/edit.vue`。

**Step 2: 完成校验与提交**

- 时间区间必填且结束时间不能早于开始时间。
- 至少选择一个商品。
- 编辑态回填已选商品，并支持拖拽排序或上移下移。

**Step 3: 手工验证弹窗**

- 新建、编辑、删除商品、重新打开回显全部正确。

**Step 4: 提交**

```bash
git add admin/src/views/marketing/promotion/activity/components/edit.vue admin/src/views/marketing/promotion/activity/index.vue
git commit -m "feat: 新增活动编辑弹窗与商品选择能力"
```

---

### Task 10: 新增 DIY 预览组件

**Files:**
- Create: `admin/src/views/design/components/mobilePage/category_grid.vue`
- Create: `admin/src/views/design/components/mobilePage/activity_banner.vue`

**Step 1: 实现分类宫格预览组件**

- 参考 `admin/src/views/design/components/mobilePage/home_menu.vue`。
- 组件元数据：
  - `name`: `category_grid`
  - `cname`: `分类宫格`
  - `configName`: `c_category_grid`
  - `defaultName`: `categoryGrid`
  - `type`: `0`

**Step 2: 实现活动横幅预览组件**

- 参考 `admin/src/views/design/components/mobilePage/banner.vue` 与 `home_coupon.vue`。
- 组件元数据：
  - `name`: `activity_banner`
  - `cname`: `活动横幅`
  - `configName`: `c_activity_banner`
  - `defaultName`: `activityBanner`
  - `type`: `1`

**Step 3: 自检预览默认态**

- 新拖入组件时中间预览区有占位内容，不出现空白块。

**Step 4: 提交**

```bash
git add admin/src/views/design/components/mobilePage/category_grid.vue admin/src/views/design/components/mobilePage/activity_banner.vue
git commit -m "feat: 新增DIY预览组件分类宫格和活动横幅"
```

---

### Task 11: 新增 DIY 配置面板与活动选择器

**Files:**
- Create: `admin/src/views/design/components/mobileConfig/c_category_grid.vue`
- Create: `admin/src/views/design/components/mobileConfig/c_activity_banner.vue`
- Create: `admin/src/views/design/components/mobileConfigRight/c_activity_select.vue`

**Step 1: 分类宫格配置复用现有分类选择器**

- 复用 `admin/src/views/design/components/mobileConfigRight/c_classify.vue` 的数据结构思想。
- 支持：行数、背景色、图标样式、分类列表排序。

**Step 2: 活动横幅配置新增活动选择器**

- `c_activity_select.vue` 通过 `promotionActivityListApi({ page: 1, limit: 100, isShow: 1 })` 获取活动列表。
- 支持多选活动、拖拽排序、样式切换（列表 / 轮播）。
- 保存字段至少包括：`activityId`、`title`、`image`、`startTime`、`endTime`。

**Step 3: 手工验证 DIY 装修器**

- 左侧组件库能看到两个新组件。
- 拖入后右侧配置项正确渲染。
- 保存装修模板后重新进入数据不丢失。

**Step 4: 提交**

```bash
git add admin/src/views/design/components/mobileConfig/c_category_grid.vue admin/src/views/design/components/mobileConfig/c_activity_banner.vue admin/src/views/design/components/mobileConfigRight/c_activity_select.vue
git commit -m "feat: 新增DIY组件配置面板与活动选择器"
```

---

### Task 12: 管理端整体验证

**Files:**
- Modify: `admin/src/api/promotion.js`
- Modify: `admin/src/router/modules/marketing.js`
- Modify: `admin/src/views/marketing/promotion/activity/index.vue`
- Modify: `admin/src/views/marketing/promotion/activity/components/edit.vue`
- Modify: `admin/src/views/design/components/mobilePage/category_grid.vue`
- Modify: `admin/src/views/design/components/mobilePage/activity_banner.vue`
- Modify: `admin/src/views/design/components/mobileConfig/c_category_grid.vue`
- Modify: `admin/src/views/design/components/mobileConfig/c_activity_banner.vue`
- Modify: `admin/src/views/design/components/mobileConfigRight/c_activity_select.vue`

**Step 1: 执行 Admin 构建**

Run: `cd admin && npm run build:prod`
Expected: 构建完成，无 ESLint / 编译报错

**Step 2: 手工回归**

- 活动管理页可进入。
- DIY 装修页可拖入并保存新组件。
- 浏览器控制台无运行时报错。

**Step 3: 提交**

```bash
git add admin/src/api/promotion.js admin/src/router/modules/marketing.js admin/src/views/marketing/promotion/activity/index.vue admin/src/views/marketing/promotion/activity/components/edit.vue admin/src/views/design/components/mobilePage/category_grid.vue admin/src/views/design/components/mobilePage/activity_banner.vue admin/src/views/design/components/mobileConfig/c_category_grid.vue admin/src/views/design/components/mobileConfig/c_activity_banner.vue admin/src/views/design/components/mobileConfigRight/c_activity_select.vue
git commit -m "feat: 完成活动管理与DIY后台能力"
```

---

## 阶段三：App 首页与活动详情页

### Task 13: 扩展 App 活动接口与首页渲染入口

**Files:**
- Modify: `app/api/activity.js`
- Modify: `app/pages/index/index.vue`
- Create: `app/components/homeIndex/categoryGrid.vue`
- Create: `app/components/homeIndex/activityBanner.vue`

**Step 1: 在活动接口文件中新增促销活动 API**

- 新增 `getPromotionActivityList(data)`
- 新增 `getPromotionActivityDetail(id)`
- 新增 `getPromotionActivityProductList(activityId, data)`

**Step 2: 在首页接入两个新组件**

- `app/pages/index/index.vue` 新增组件导入与模板渲染判断：
  - `item.name == 'categoryGrid'`
  - `item.name == 'activityBanner'`
- 不改动现有组件顺序策略，仅做增量接入。

**Step 3: 实现分类宫格组件**

- 参考 `app/components/homeIndex/menus.vue`。
- 点击分类跳转到 `/pages/goods/goods_list/index?sid=<categoryId>` 或项目现有分类列表路由。

**Step 4: 实现活动横幅组件**

- 读取 DIY 配置中的活动 ID 列表。
- 调用活动列表接口拉取最新活动信息。
- 点击横幅跳转活动详情页。

**Step 5: 手工验证首页**

- 首页装修数据包含新组件时能正常展示。
- 无活动数据时横幅组件优雅降级，不报错。

**Step 6: 提交**

```bash
git add app/api/activity.js app/pages/index/index.vue app/components/homeIndex/categoryGrid.vue app/components/homeIndex/activityBanner.vue
git commit -m "feat: App首页接入分类宫格和活动横幅"
```

---

### Task 14: 新增活动详情页与页面路由

**Files:**
- Create: `app/pages/activity/promotion/index.vue`
- Modify: `app/pages.json`

**Step 1: 新增活动详情页**

- 页面包含：横幅图、标题、时间状态、描述、商品列表。
- 下拉分页加载商品列表。
- 商品点击跳转 `pages/goods/goods_details/index?id=<productId>`。

**Step 2: 处理价格与状态展示**

- 当商品价格字段为“登录后查看”时直接显示文案，不再做数值格式化。
- 已结束活动显示灰态提示，但保留商品浏览能力。

**Step 3: 在 `pages.json` 注册路由**

- 新增页面路径：`pages/activity/promotion/index`。
- 标题建议设置为“活动详情”。

**Step 4: 手工验证详情页**

- 直接带 `id` 进入详情页可以加载。
- 异常 ID 时提示“活动不存在或已下架”。
- 滚动到底部可继续翻页。

**Step 5: 提交**

```bash
git add app/pages/activity/promotion/index.vue app/pages.json
git commit -m "feat: 新增App活动详情页"
```

---

## 阶段四：联调、验证与交付

### Task 15: 后端与前端联调验证

**Files:**
- Modify: `docs/plans/2026-03-09-app-frontend-refactor-implementation.md`

**Step 1: 后端最终编译与测试**

Run: `cd crmeb && JAVA_HOME=$(/usr/libexec/java_home -v 1.8) PATH="$JAVA_HOME/bin:$PATH" mvn -q -pl crmeb-common,crmeb-service,crmeb-front,crmeb-admin -am test`
Expected: `BUILD SUCCESS`

**Step 2: Admin 最终构建**

Run: `cd admin && npm run build:prod`
Expected: 构建成功

**Step 3: App 手工回归清单**

- [ ] 首页分类宫格显示数量、图标样式、跳转分类正确
- [ ] 首页活动横幅列表 / 轮播样式正确
- [ ] 活动横幅仅展示已上架且在有效期内活动
- [ ] 活动详情基础信息正确
- [ ] 活动详情商品分页正确
- [ ] 未登录用户价格显示“登录后查看”
- [ ] 已登录用户价格显示真实价格
- [ ] 已结束活动状态提示正确
- [ ] DIY 保存后 App 首页实时读取到新配置

**Step 4: 更新计划状态说明**

- 在本计划文档末尾补充“已验证命令”和“手工验证结果”。

**Step 5: 提交**

```bash
git add docs/plans/2026-03-09-app-frontend-refactor-implementation.md
git commit -m "docs: 更新App前端重构联调验证记录"
```

---

## 交付清单汇总

### 后端

- `crmeb/sql/promotion_activity_tables.sql`
- `crmeb/sql/promotion_activity_menu.sql`
- `crmeb/crmeb-common/src/main/java/com/zbkj/common/model/promotion/PromotionActivity.java`
- `crmeb/crmeb-common/src/main/java/com/zbkj/common/model/promotion/PromotionActivityProduct.java`
- `crmeb/crmeb-common/src/main/java/com/zbkj/common/constants/PromotionActivityConstants.java`
- `crmeb/crmeb-common/src/main/java/com/zbkj/common/request/PromotionActivitySearchRequest.java`
- `crmeb/crmeb-common/src/main/java/com/zbkj/common/request/PromotionActivitySaveRequest.java`
- `crmeb/crmeb-common/src/main/java/com/zbkj/common/request/PromotionActivityProductAddRequest.java`
- `crmeb/crmeb-common/src/main/java/com/zbkj/common/response/PromotionActivityAdminResponse.java`
- `crmeb/crmeb-common/src/main/java/com/zbkj/common/response/PromotionActivityFrontResponse.java`
- `crmeb/crmeb-common/src/main/java/com/zbkj/common/response/PromotionActivityDetailResponse.java`
- `crmeb/crmeb-common/src/main/java/com/zbkj/common/response/PromotionActivityProductResponse.java`
- `crmeb/crmeb-service/src/main/java/com/zbkj/service/dao/PromotionActivityDao.java`
- `crmeb/crmeb-service/src/main/java/com/zbkj/service/dao/PromotionActivityProductDao.java`
- `crmeb/crmeb-service/src/main/java/com/zbkj/service/service/PromotionActivityService.java`
- `crmeb/crmeb-service/src/main/java/com/zbkj/service/service/PromotionActivityProductService.java`
- `crmeb/crmeb-service/src/main/java/com/zbkj/service/service/impl/PromotionActivityServiceImpl.java`
- `crmeb/crmeb-service/src/main/java/com/zbkj/service/service/impl/PromotionActivityProductServiceImpl.java`
- `crmeb/crmeb-admin/src/main/java/com/zbkj/admin/controller/PromotionActivityController.java`
- `crmeb/crmeb-front/src/main/java/com/zbkj/front/controller/PromotionActivityController.java`
- `crmeb/crmeb-service/src/test/java/com/zbkj/service/service/impl/PromotionActivityServiceImplTest.java`

### Admin

- `admin/src/api/promotion.js`
- `admin/src/router/modules/marketing.js`
- `admin/src/views/marketing/promotion/activity/index.vue`
- `admin/src/views/marketing/promotion/activity/components/edit.vue`
- `admin/src/views/design/components/mobilePage/category_grid.vue`
- `admin/src/views/design/components/mobilePage/activity_banner.vue`
- `admin/src/views/design/components/mobileConfig/c_category_grid.vue`
- `admin/src/views/design/components/mobileConfig/c_activity_banner.vue`
- `admin/src/views/design/components/mobileConfigRight/c_activity_select.vue`

### App

- `app/api/activity.js`
- `app/pages/index/index.vue`
- `app/components/homeIndex/categoryGrid.vue`
- `app/components/homeIndex/activityBanner.vue`
- `app/pages/activity/promotion/index.vue`
- `app/pages.json`

## 风险与回避策略

- DIY 配置结构变更风险：新组件配置字段尽量采用现有 `config / list / tabVal / color` 结构，避免保存后预览器解析失败。
- 活动商品价格展示风险：价格字符串统一后端输出，避免 App 在未登录态误走金额格式化逻辑。
- 活动与商品数据不一致风险：详情查询时过滤已删除、下架商品，并对空活动返回明确中文提示。
- 管理端选择器复杂度风险：活动选择器只支持已有活动多选和排序，不在首版追加活动内联新建功能。

## 完成标准

- 后端四个模块测试 / 编译通过。
- Admin 构建通过，活动管理与 DIY 装修入口可用。
- App 首页可渲染两个新组件，活动详情页可访问。
- SQL 脚本、菜单权限、文档与联调记录齐全。
