<template>
  <view class="promotion-page" :data-theme="theme">
    <view v-if="detail.id">
      <image v-if="detail.bannerImage" :src="detail.bannerImage" class="banner"></image>
      <view class="card">
        <view class="title">{{ detail.title }}</view>
        <view class="time">{{ detail.startTime }} - {{ detail.endTime }}</view>
        <view class="status">{{ statusText }}</view>
        <view class="desc" v-if="detail.description">{{ detail.description }}</view>
      </view>
    </view>

    <view class="goods-list">
      <view class="goods-item acea-row row-middle" v-for="item in goodsList" :key="item.id" @click="goGoods(item)">
        <image :src="item.image" class="goods-image"></image>
        <view class="goods-info">
          <view class="goods-name line2">{{ item.name }}</view>
          <view class="goods-price">{{ item.price === '登录后查看' ? item.price : '¥' + item.price }}</view>
          <view class="goods-stock">库存：{{ item.stock || 0 }}</view>
        </view>
      </view>
      <view class="empty-box" v-if="!loading && !goodsList.length">暂无活动商品</view>
      <view class="loading-box" v-if="loading">加载中...</view>
      <view class="loading-box" v-if="finished && goodsList.length">我也是有底线的~</view>
    </view>
  </view>
</template>

<script>
import { getPromotionActivityDetail, getPromotionActivityProductList } from '@/api/activity.js';
let app = getApp();
export default {
  data() {
    return {
      theme: app.globalData.theme,
      id: 0,
      detail: {},
      goodsList: [],
      loading: false,
      finished: false,
      params: {
        page: 1,
        limit: 10,
      },
    };
  },
  computed: {
    statusText() {
      if (this.detail.status === 0) return '即将开始';
      if (this.detail.status === 2) return '活动已结束';
      return '进行中';
    },
  },
  onLoad(options) {
    this.id = Number(options.id || 0);
    this.getDetail();
    this.getGoods();
  },
  onReachBottom() {
    if (!this.finished && !this.loading) {
      this.getGoods();
    }
  },
  methods: {
    getDetail() {
      if (!this.id) return;
      getPromotionActivityDetail(this.id).then((res) => {
        this.detail = res || {};
        uni.setNavigationBarTitle({ title: this.detail.title || '活动详情' });
      }).catch((err) => {
        uni.showToast({ title: err || '活动不存在或已下架', icon: 'none' });
      });
    },
    getGoods() {
      if (!this.id || this.finished) return;
      this.loading = true;
      getPromotionActivityProductList(this.id, this.params).then((res) => {
        const list = res.list || [];
        this.goodsList = this.goodsList.concat(list);
        this.finished = list.length < this.params.limit;
        this.params.page += 1;
        this.loading = false;
      }).catch(() => {
        this.loading = false;
        this.finished = true;
        uni.showToast({ title: '活动商品加载失败，请稍后重试', icon: 'none' });
      });
    },
    goGoods(item) {
      uni.navigateTo({
        url: '/pages/goods/goods_details/index?id=' + item.productId,
      });
    },
  },
};
</script>

<style scoped lang="scss">
.promotion-page {
  min-height: 100vh;
  background: #f5f5f5;
}
.banner {
  width: 100%;
  height: 360rpx;
}
.card {
  margin: 20rpx;
  padding: 24rpx;
  background: #fff;
  border-radius: 16rpx;
}
.title {
  font-size: 36rpx;
  color: #333;
  font-weight: 600;
  line-height: 50rpx;
}
.time,
.status,
.desc {
  margin-top: 16rpx;
  font-size: 24rpx;
  color: #666;
  line-height: 36rpx;
}
.goods-list {
  margin: 20rpx;
}
.goods-item {
  padding: 20rpx;
  margin-bottom: 20rpx;
  background: #fff;
  border-radius: 16rpx;
}
.goods-image {
  width: 180rpx;
  height: 180rpx;
  border-radius: 12rpx;
}
.goods-info {
  flex: 1;
  margin-left: 20rpx;
}
.goods-name {
  font-size: 28rpx;
  line-height: 40rpx;
  color: #333;
}
.goods-price {
  margin-top: 20rpx;
  font-size: 30rpx;
  color: #e93323;
}
.goods-stock {
  margin-top: 10rpx;
  font-size: 22rpx;
  color: #999;
}
.empty-box,
.loading-box {
  padding: 30rpx 0;
  text-align: center;
  color: #999;
  font-size: 24rpx;
}
</style>
