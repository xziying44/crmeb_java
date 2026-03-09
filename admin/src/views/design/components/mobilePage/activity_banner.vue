<template>
  <div v-if="configObj" :style="boxStyle" class="activity-banner-box">
    <template v-if="configObj.styleConfig.tabVal === 0">
      <div class="list-item" v-for="(item, index) in displayList" :key="index" :style="itemStyle">
        <img v-if="item.image" :src="item.image" />
        <div v-else class="empty-box"></div>
        <div class="title">{{ item.title || '活动标题' }}</div>
      </div>
    </template>
    <template v-else>
      <div class="swiper-item" :style="itemStyle">
        <img v-if="displayList[0] && displayList[0].image" :src="displayList[0].image" />
        <div v-else class="empty-box"></div>
        <div class="title">{{ displayList[0] ? displayList[0].title : '活动标题' }}</div>
      </div>
    </template>
  </div>
</template>

<script>
import { mapState } from 'vuex';
export default {
  name: 'activity_banner',
  cname: '活动横幅',
  icon: 't-icon-zujian-lunbotu',
  configName: 'c_activity_banner',
  type: 1,
  defaultName: 'activityBanner',
  props: {
    index: { type: null },
    num: { type: null },
  },
  computed: {
    ...mapState('mobildConfig', ['defaultArray']),
    boxStyle() {
      return {
        borderRadius: (this.configObj.bgStyle.val || 0) + 'px',
        background: this.configObj.bgColor.color[0].item,
        margin: this.configObj.mbConfig.val + 'px ' + this.configObj.lrConfig.val + 'px 0',
        padding: this.configObj.upConfig.val + 'px 10px ' + this.configObj.downConfig.val + 'px',
      };
    },
    itemStyle() {
      return {
        borderRadius: (this.configObj.contentStyle.val || 0) + 'px',
      };
    },
    displayList() {
      return this.configObj.activitiesConfig.list || [];
    },
  },
  watch: {
    num: {
      handler(nVal) {
        this.configObj = JSON.parse(JSON.stringify(this.$store.state.mobildConfig.defaultArray[nVal]));
      },
      immediate: true,
    },
    defaultArray: {
      handler() {
        this.configObj = JSON.parse(JSON.stringify(this.$store.state.mobildConfig.defaultArray[this.num]));
      },
      deep: true,
    },
  },
  data() {
    return {
      configObj: null,
      defaultConfig: {
        isHide: false,
        name: 'activityBanner',
        timestamp: this.num,
        setUp: { tabVal: 0, cname: '活动横幅' },
        styleConfig: {
          title: '展示样式',
          tabTitle: '展示设置',
          tabVal: 0,
          isShow: 1,
          list: [{ val: '列表', icon: 'icon-yangshiyi' }, { val: '轮播', icon: 'icon-yangshier' }],
        },
        activitiesConfig: {
          tabTitle: '内容设置',
          title: '活动列表',
          maxList: 10,
          list: [{ activityId: '', title: '活动标题', image: '', startTime: '', endTime: '', status: true }],
        },
        bgColor: {
          tabTitle: '颜色设置',
          title: '背景颜色',
          name: 'bgColor',
          color: [{ item: '#f5f5f5' }],
          default: [{ item: '#f5f5f5' }],
        },
        upConfig: { tabTitle: '边距设置', title: '上边距', val: 10, min: 0, max: 100 },
        downConfig: { title: '下边距', val: 10, min: 0, max: 100 },
        lrConfig: { title: '左右边距', val: 12, min: 0, max: 30 },
        mbConfig: { title: '页面间距', val: 0, min: 0, max: 30 },
        bgStyle: { tabTitle: '圆角设置', title: '背景圆角', name: 'bgStyle', val: 0, min: 0, max: 30 },
        contentStyle: { title: '内容圆角', name: 'contentStyle', val: 12, min: 0, max: 30 },
      },
    };
  },
};
</script>

<style scoped lang="scss">
.list-item,
.swiper-item {
  overflow: hidden;
  background: #fff;
}
.list-item + .list-item {
  margin-top: 12px;
}
.list-item img,
.swiper-item img,
.empty-box {
  width: 100%;
  height: 120px;
  object-fit: cover;
  background: #f0f0f0;
}
.title {
  padding: 10px 12px;
  font-size: 13px;
  color: #333;
}
</style>
