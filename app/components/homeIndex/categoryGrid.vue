<template>
  <view v-if="displayList.length" class="category-grid" :style="[boxStyle]">
    <view class="grid">
      <view class="item" v-for="(item, index) in displayList" :key="index" @click="goCategory(item)">
        <view class="icon-box" :style="[iconStyle]">
          <image v-if="item.icon" :src="item.icon" class="icon-img"></image>
          <view v-else class="empty-box"></view>
        </view>
        <view class="name">{{ item.name }}</view>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  name: 'categoryGrid',
  props: {
    dataConfig: {
      type: Object,
      default: () => ({}),
    },
  },
  computed: {
    displayList() {
      const list = (this.dataConfig.categoryConfig && this.dataConfig.categoryConfig.list) || [];
      const max = this.dataConfig.rowCount && this.dataConfig.rowCount.tabVal === 0 ? 5 : 10;
      return list.filter((item) => item.categoryId).slice(0, max);
    },
    boxStyle() {
      return {
        background: this.dataConfig.bgColor.color[0].item,
        borderRadius: (this.dataConfig.bgStyle.val || 0) * 2 + 'rpx',
        margin: this.dataConfig.mbConfig.val * 2 + 'rpx ' + this.dataConfig.lrConfig.val * 2 + 'rpx 0',
        padding: this.dataConfig.upConfig.val * 2 + 'rpx 0 ' + this.dataConfig.downConfig.val * 2 + 'rpx',
      };
    },
    iconStyle() {
      return {
        borderRadius: this.dataConfig.iconStyleConfig.tabVal === 0 ? '50%' : '16rpx',
      };
    },
  },
  methods: {
    goCategory(item) {
      uni.navigateTo({
        url: '/pages/goods/goods_list/index?cid=' + item.categoryId + '&title=' + encodeURIComponent(item.name || '分类'),
      });
    },
  },
};
</script>

<style scoped lang="scss">
.category-grid .grid {
  display: flex;
  flex-wrap: wrap;
}
.category-grid .item {
  width: 20%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  margin-bottom: 20rpx;
}
.category-grid .icon-box {
  width: 96rpx;
  height: 96rpx;
  overflow: hidden;
  background: #f7f7f7;
}
.category-grid .icon-img,
.category-grid .empty-box {
  width: 100%;
  height: 100%;
}
.category-grid .name {
  margin-top: 12rpx;
  font-size: 24rpx;
  color: #333;
  line-height: 32rpx;
}
</style>
