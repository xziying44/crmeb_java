<template>
  <view v-if="activityList.length" class="activity-banner" :style="[boxStyle]">
    <template v-if="dataConfig.styleConfig.tabVal === 0">
      <view class="list-item" v-for="item in activityList" :key="item.id" :style="[itemStyle]" @click="goDetail(item)">
        <image :src="item.bannerImage" class="banner-img"></image>
        <view class="title">{{ item.title }}</view>
      </view>
    </template>
    <template v-else>
      <swiper class="banner-swiper" circular autoplay interval="3000" duration="500">
        <swiper-item v-for="item in activityList" :key="item.id">
          <view class="swiper-item" :style="[itemStyle]" @click="goDetail(item)">
            <image :src="item.bannerImage" class="banner-img"></image>
            <view class="title">{{ item.title }}</view>
          </view>
        </swiper-item>
      </swiper>
    </template>
  </view>
</template>

<script>
import { getPromotionActivityList } from '@/api/activity.js';

export default {
  name: 'activityBanner',
  props: {
    dataConfig: {
      type: Object,
      default: () => ({}),
    },
  },
  data() {
    return {
      activityList: [],
    };
  },
  computed: {
    boxStyle() {
      return {
        background: this.dataConfig.bgColor.color[0].item,
        borderRadius: (this.dataConfig.bgStyle.val || 0) * 2 + 'rpx',
        margin: this.dataConfig.mbConfig.val * 2 + 'rpx ' + this.dataConfig.lrConfig.val * 2 + 'rpx 0',
        padding: this.dataConfig.upConfig.val * 2 + 'rpx 20rpx ' + this.dataConfig.downConfig.val * 2 + 'rpx',
      };
    },
    itemStyle() {
      return {
        borderRadius: (this.dataConfig.contentStyle.val || 0) * 2 + 'rpx',
      };
    },
    activityIds() {
      const list = (this.dataConfig.activitiesConfig && this.dataConfig.activitiesConfig.list) || [];
      return list.map((item) => item.activityId).filter(Boolean);
    },
  },
  mounted() {
    this.getList();
  },
  methods: {
    getList() {
      if (!this.activityIds.length) {
        this.activityList = [];
        return;
      }
      getPromotionActivityList({
        ids: this.activityIds.join(','),
        status: 1,
        page: 1,
        limit: this.activityIds.length,
      }).then((res) => {
        this.activityList = res.list || [];
      }).catch(() => {
        this.activityList = [];
      });
    },
    goDetail(item) {
      uni.navigateTo({
        url: '/pages/activity/promotion/index?id=' + item.id,
      });
    },
  },
};
</script>

<style scoped lang="scss">
.activity-banner .list-item,
.activity-banner .swiper-item {
  overflow: hidden;
  background: #fff;
}
.activity-banner .list-item + .list-item {
  margin-top: 20rpx;
}
.activity-banner .banner-img {
  width: 100%;
  height: 260rpx;
  display: block;
}
.activity-banner .title {
  padding: 20rpx;
  font-size: 28rpx;
  color: #333;
  line-height: 40rpx;
}
.activity-banner .banner-swiper {
  height: 340rpx;
}
</style>
