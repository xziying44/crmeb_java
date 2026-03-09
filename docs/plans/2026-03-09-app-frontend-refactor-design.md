# App 前端重构设计文档

## 文档信息

- **创建日期**: 2026-03-09
- **设计者**: AI Assistant
- **项目**: CRMEB Java 商城系统
- **版本**: v1.0

## 一、需求概述

### 1.1 背景

根据业务需求，需要对移动端商城的首页和活动详情页进行重构，主要目标是：

1. 优化首页布局，增强活动展示能力
2. 新增独立的促销活动管理系统
3. 扩展 DIY 装修系统，支持更灵活的页面配置

### 1.2 重构范围

- **首页**: 新增分类宫格组件和活动横幅组件
- **活动详情页**: 创建全新的活动详情页面
- **后端**: 新增活动管理模块和相关 API
- **管理后台**: 新增活动管理功能和 DIY 组件配置

### 1.3 设计原则

- 保留 CRMEB 现有的设计系统和颜色主题
- 参考截图的布局结构进行调整
- 最小化对现有功能的影响
- 保持代码的可维护性和扩展性

## 二、系统架构

### 2.1 整体架构

```
┌─────────────────────────────────────────────────────────────┐
│                    移动端 (uni-app)                          │
│  ┌──────────────────┐         ┌──────────────────┐          │
│  │   首页 DIY       │         │  活动详情页       │          │
│  │  - 分类宫格组件   │────────▶│  - 活动横幅       │          │
│  │  - 活动横幅组件   │         │  - 活动商品列表   │          │
│  └──────────────────┘         └──────────────────┘          │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                    后端 API (SpringBoot)                     │
│  ┌──────────────────┐  ┌──────────────────┐                 │
│  │  活动管理 API     │  │  DIY 配置 API    │                 │
│  │  - 活动列表       │  │  - 组件配置      │                 │
│  │  - 活动详情       │  │  - 组件数据      │                 │
│  │  - 活动商品       │  └──────────────────┘                 │
│  └──────────────────┘                                        │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                    管理后台 (Vue)                            │
│  ┌──────────────────┐  ┌──────────────────┐                 │
│  │  活动管理         │  │  DIY 装修         │                 │
│  │  - 活动列表       │  │  - 添加分类宫格   │                 │
│  │  - 创建活动       │  │  - 添加活动横幅   │                 │
│  │  - 活动商品配置   │  └──────────────────┘                 │
│  └──────────────────┘                                        │
└─────────────────────────────────────────────────────────────┘
```

### 2.2 核心模块

#### 2.2.1 活动管理模块

- 活动基本信息管理（标题、时间、横幅图）
- 活动商品关联管理
- 活动状态控制（未开始/进行中/已结束）

#### 2.2.2 DIY 组件扩展

- 分类宫格组件（`categoryGrid`）
- 活动横幅组件（`activityBanner`）

#### 2.2.3 活动详情页

- 独立页面路由：`pages/activity/promotion/index.vue`
- 展示活动信息和商品列表

## 三、数据库设计

### 3.1 活动表 (store_promotion_activity)

```sql
CREATE TABLE `store_promotion_activity` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '活动ID',
  `title` varchar(200) NOT NULL COMMENT '活动标题',
  `banner_image` varchar(500) DEFAULT NULL COMMENT '活动横幅图',
  `start_time` datetime NOT NULL COMMENT '开始时间',
  `end_time` datetime NOT NULL COMMENT '结束时间',
  `status` tinyint(1) DEFAULT '0' COMMENT '状态：0=未开始，1=进行中，2=已结束',
  `sort` int(11) DEFAULT '0' COMMENT '排序',
  `is_show` tinyint(1) DEFAULT '1' COMMENT '是否显示：0=隐藏，1=显示',
  `description` text COMMENT '活动描述',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_status` (`status`),
  KEY `idx_time` (`start_time`, `end_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='促销活动表';
```

### 3.2 活动商品关联表 (store_promotion_activity_product)

```sql
CREATE TABLE `store_promotion_activity_product` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '关联ID',
  `activity_id` int(11) NOT NULL COMMENT '活动ID',
  `product_id` int(11) NOT NULL COMMENT '商品ID',
  `sort` int(11) DEFAULT '0' COMMENT '排序',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_activity_id` (`activity_id`),
  KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动商品关联表';
```

### 3.3 实体类设计

#### PromotionActivity.java

```java
@Data
@TableName("store_promotion_activity")
public class PromotionActivity {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String title;
    private String bannerImage;
    private Date startTime;
    private Date endTime;
    private Integer status;  // 0=未开始，1=进行中，2=已结束
    private Integer sort;
    private Boolean isShow;
    private String description;
    private Date createTime;
    private Date updateTime;
}
```

#### PromotionActivityProduct.java

```java
@Data
@TableName("store_promotion_activity_product")
public class PromotionActivityProduct {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer activityId;
    private Integer productId;
    private Integer sort;
    private Date createTime;
}
```

## 四、前端组件设计

### 4.1 分类宫格组件 (categoryGrid)

#### 组件配置结构

```javascript
{
  name: 'categoryGrid',
  title: '分类宫格',
  isHide: false,
  config: {
    rowCount: 2,             // 显示行数（1行5个，2行10个）
    columnCount: 5,          // 每行显示数量
    bgColor: '#ffffff',      // 背景颜色
    iconStyle: 'circle',     // 图标样式：circle=圆形，square=方形
    categories: [            // 快速选择的分类列表
      {
        categoryId: 10,      // 商品分类ID（自动关联）
        name: '日用',        // 自动从分类获取
        icon: 'https://...'  // 自动从分类获取或手动上传
      }
    ]
  }
}
```

#### 展示效果

- 固定的宫格布局（不滚动）
- 每个图标显示分类名称和图片
- 点击跳转到对应分类的商品列表

#### 管理后台配置

- 点击"添加分类"按钮
- 弹出分类选择器（树形结构）
- 选择分类后，自动填充分类名称和图标
- 可以拖拽调整顺序

### 4.2 活动横幅组件 (activityBanner)

#### 组件配置结构

```javascript
{
  name: 'activityBanner',
  title: '活动横幅',
  isHide: false,
  config: {
    style: 'list',           // 展示样式：list=列表，swiper=轮播
    bgColor: '#f5f5f5',      // 背景颜色
    activities: [            // 活动列表（从后台活动管理中选择）
      {
        activityId: 1,       // 活动ID
        title: '三月特惠 冰爽啤酒专场',
        image: 'https://...',
        startTime: '2026-03-01',
        endTime: '2026-03-15'
      }
    ]
  }
}
```

#### 展示效果

- 列表或轮播展示活动横幅
- 显示活动标题和图片
- 点击跳转到活动详情页

## 五、API 设计

### 5.1 移动端 API (crmeb-front)

#### 5.1.1 获取活动列表

```
GET /front/promotion/activity/list

参数：
  - page: 页码
  - limit: 每页数量
  - status: 状态（0=未开始，1=进行中，2=已结束）

响应：
{
  "list": [
    {
      "id": 1,
      "title": "三月特惠 冰爽啤酒专场",
      "bannerImage": "https://...",
      "startTime": "2026-03-01 00:00:00",
      "endTime": "2026-03-15 23:59:59",
      "status": 1
    }
  ],
  "total": 10
}
```

#### 5.1.2 获取活动详情

```
GET /front/promotion/activity/detail/{id}

响应：
{
  "id": 1,
  "title": "三月特惠 冰爽啤酒专场",
  "bannerImage": "https://...",
  "startTime": "2026-03-01 00:00:00",
  "endTime": "2026-03-15 23:59:59",
  "status": 1,
  "description": "活动描述"
}
```

#### 5.1.3 获取活动商品列表

```
GET /front/promotion/activity/product/list/{activityId}

参数：
  - page: 页码
  - limit: 每页数量

响应：
{
  "list": [
    {
      "id": 100,
      "name": "乐堡啤酒【大听】8度500ml（1*12）",
      "image": "https://...",
      "price": "需登录查看",
      "stock": 100
    }
  ],
  "total": 20
}
```

### 5.2 管理端 API (crmeb-admin)

```
GET  /admin/promotion/activity/list          # 活动列表
POST /admin/promotion/activity/save          # 创建活动
POST /admin/promotion/activity/update        # 更新活动
POST /admin/promotion/activity/delete/{id}   # 删除活动
POST /admin/promotion/activity/product/add   # 添加活动商品
POST /admin/promotion/activity/product/delete/{id}  # 删除活动商品
```

## 六、数据流设计

### 6.1 首页加载流程

```
用户打开首页
    ↓
加载 DIY 配置
    ↓
解析组件配置
    ↓
┌─────────────────┬─────────────────┐
│  分类宫格组件    │  活动横幅组件    │
│  读取分类配置    │  读取活动ID列表  │
└─────────────────┴─────────────────┘
         ↓                  ↓
    渲染分类图标      调用活动列表API
         ↓                  ↓
    点击跳转分类      渲染活动横幅
                           ↓
                      点击跳转活动详情页
```

### 6.2 活动详情页加载流程

```
用户点击活动横幅
    ↓
跳转到活动详情页 (传递 activityId)
    ↓
调用活动详情 API
    ↓
┌─────────────────────────────────┐
│  显示活动信息                    │
│  - 横幅图                        │
│  - 活动标题                      │
│  - 活动时间                      │
└─────────────────────────────────┘
    ↓
调用活动商品列表 API
    ↓
┌─────────────────────────────────┐
│  显示商品列表                    │
│  - 商品图片                      │
│  - 商品名称                      │
│  - 价格（未登录显示"登录查看"）  │
└─────────────────────────────────┘
    ↓
用户点击商品 → 跳转商品详情页
```

## 七、页面交互设计

### 7.1 管理后台 - 创建活动

```
营销 → 活动管理 → 创建活动
    ↓
填写活动信息
  - 活动标题
  - 活动横幅图（上传）
  - 开始时间
  - 结束时间
  - 活动描述
    ↓
选择活动商品
  - 搜索商品
  - 添加到活动
  - 设置排序
    ↓
保存活动
    ↓
活动列表中显示新活动
```

### 7.2 管理后台 - DIY 装修配置

```
装修 → DIY 装修 → 编辑首页
    ↓
添加分类宫格组件
  - 选择分类
  - 上传图标
  - 设置排序
    ↓
添加活动横幅组件
  - 选择活动（从活动管理中选择）
  - 设置展示样式（列表/轮播）
    ↓
保存配置
    ↓
移动端首页实时更新
```

### 7.3 关键交互细节

#### 价格显示逻辑
- 未登录用户：显示"登录查看价格"
- 已登录用户：显示实际价格

#### 活动状态控制
- 未开始：显示"即将开始"
- 进行中：正常显示
- 已结束：显示"活动已结束"，商品置灰

## 八、错误处理

### 8.1 前端错误处理

```javascript
// 活动列表加载失败
try {
  const res = await getActivityList()
  this.activityList = res.data.list
} catch (error) {
  uni.showToast({
    title: '活动加载失败，请稍后重试',
    icon: 'none'
  })
}

// 活动详情加载失败
if (!activityDetail) {
  uni.showModal({
    title: '提示',
    content: '活动不存在或已下架',
    showCancel: false,
    success: () => {
      uni.navigateBack()
    }
  })
}
```

### 8.2 后端错误处理

```java
// 活动不存在
if (activity == null) {
    throw new CrmebException("活动不存在");
}

// 活动未开始
if (activity.getStartTime().after(new Date())) {
    throw new CrmebException("活动未开始");
}

// 活动已结束
if (activity.getEndTime().before(new Date())) {
    throw new CrmebException("活动已结束");
}
```

### 8.3 数据校验

```java
// 活动时间校验
if (request.getStartTime().after(request.getEndTime())) {
    throw new CrmebException("开始时间不能晚于结束时间");
}

// 活动商品校验
if (CollectionUtils.isEmpty(request.getProductIds())) {
    throw new CrmebException("请至少选择一个商品");
}
```

## 九、测试策略

### 9.1 单元测试

```java
@Test
public void testCreateActivity() {
    PromotionActivityRequest request = new PromotionActivityRequest();
    request.setTitle("测试活动");
    request.setStartTime(new Date());
    request.setEndTime(DateUtils.addDays(new Date(), 7));

    PromotionActivity activity = promotionActivityService.create(request);
    assertNotNull(activity.getId());
}
```

### 9.2 接口测试

- 使用 Postman 或 Swagger 测试所有 API 接口
- 测试正常流程和异常流程
- 测试权限控制（管理员/普通用户）

### 9.3 前端测试

- 测试组件渲染
- 测试页面跳转
- 测试数据加载和刷新
- 测试不同屏幕尺寸的适配

### 9.4 集成测试

- 管理后台创建活动 → 移动端显示活动
- DIY 配置组件 → 移动端实时更新
- 活动时间到期 → 自动更新状态

### 9.5 兼容性测试

- 微信小程序
- H5 浏览器
- APP（iOS/Android）

## 十、性能优化

### 10.1 图片优化
- 活动横幅图压缩
- 使用 CDN 加速
- 懒加载商品图片

### 10.2 数据缓存
- 活动列表缓存 5 分钟
- 分类数据缓存 30 分钟

### 10.3 分页加载
- 活动商品列表分页（每页 20 条）
- 上拉加载更多

## 十一、实施计划

详细的实施计划将在设计文档确认后，通过 writing-plans 技能生成。

预计开发周期：7-10 个工作日

主要里程碑：
1. 数据库设计和后端 API 开发（2-3 天）
2. 管理后台功能开发（2-3 天）
3. 移动端组件和页面开发（2-3 天）
4. 测试和优化（1-2 天）

## 十二、风险评估

### 12.1 技术风险

- DIY 系统扩展可能影响现有组件
- 活动状态自动更新需要定时任务支持

### 12.2 业务风险

- 活动商品价格显示逻辑需要与现有权限系统对接
- 活动数据统计需求可能后续扩展

### 12.3 风险应对

- 充分测试 DIY 系统的兼容性
- 预留活动数据统计的扩展接口
- 做好数据备份和回滚方案

## 十三、附录

### 13.1 参考资料

- CRMEB 官方文档
- uni-app 开发文档
- SpringBoot 开发文档

### 13.2 变更记录

| 日期 | 版本 | 变更内容 | 变更人 |
|------|------|---------|--------|
| 2026-03-09 | v1.0 | 初始版本 | AI Assistant |
