<template>
  <div v-if="configObj" :style="boxStyle" class="category-grid-box">
    <div class="grid" :style="gridStyle">
      <div class="item" v-for="(item, index) in displayList" :key="index">
        <div class="icon-box" :style="iconStyle">
          <img v-if="item.icon" :src="item.icon" />
          <div v-else class="empty-box"></div>
        </div>
        <div class="name">{{ item.name || '分类' }}</div>
      </div>
    </div>
  </div>
</template>

<script>
import { mapState } from 'vuex';
export default {
  name: 'category_grid',
  cname: '分类宫格',
  icon: 't-icon-zujian-daohangzu',
  configName: 'c_category_grid',
  type: 0,
  defaultName: 'categoryGrid',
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
        padding: this.configObj.upConfig.val + 'px 0 ' + this.configObj.downConfig.val + 'px',
      };
    },
    gridStyle() {
      return {
        gridTemplateColumns: 'repeat(5, 1fr)',
      };
    },
    iconStyle() {
      return {
        borderRadius: this.configObj.iconStyleConfig.tabVal === 0 ? '50%' : '8px',
      };
    },
    displayList() {
      const max = this.configObj.rowCount.tabVal === 0 ? 5 : 10;
      return (this.configObj.categoryConfig.list || []).slice(0, max);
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
        name: 'categoryGrid',
        timestamp: this.num,
        setUp: { tabVal: 0, cname: '分类宫格' },
        rowCount: {
          title: '显示行数',
          tabTitle: '展示设置',
          tabVal: 1,
          isShow: 1,
          list: [{ val: '1行', icon: 'icon-daohang-2hang' }, { val: '2行', icon: 'icon-daohang-3hang' }],
        },
        iconStyleConfig: {
          title: '图标样式',
          tabVal: 0,
          isShow: 1,
          list: [{ val: '圆形', icon: 'icon-yangshiyi' }, { val: '方形', icon: 'icon-yangshier' }],
        },
        categoryConfig: {
          tabTitle: '内容设置',
          title: '分类列表',
          maxList: 10,
          list: [{ categoryId: '', name: '分类', icon: '', status: true }],
        },
        bgColor: {
          tabTitle: '颜色设置',
          title: '背景颜色',
          name: 'bgColor',
          color: [{ item: '#ffffff' }],
          default: [{ item: '#ffffff' }],
        },
        upConfig: { tabTitle: '边距设置', title: '上边距', val: 10, min: 0, max: 100 },
        downConfig: { title: '下边距', val: 10, min: 0, max: 100 },
        lrConfig: { title: '左右边距', val: 12, min: 0, max: 30 },
        mbConfig: { title: '页面间距', val: 0, min: 0, max: 30 },
        bgStyle: { tabTitle: '圆角设置', title: '背景圆角', name: 'bgStyle', val: 0, min: 0, max: 30 },
      },
    };
  },
};
</script>

<style scoped lang="scss">
.category-grid-box .grid {
  display: grid;
  grid-row-gap: 12px;
}
.item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}
.icon-box {
  width: 54px;
  height: 54px;
  overflow: hidden;
  background: #f7f7f7;
}
.icon-box img,
.empty-box {
  width: 100%;
  height: 100%;
}
.name {
  margin-top: 8px;
  font-size: 12px;
  color: #333;
}
</style>
