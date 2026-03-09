<template>
  <div class="mobile-config pro">
    <div v-for="(item, key) in rCom" :key="key">
      <component
        :is="item.components.name"
        :configObj="configObj"
        :configNme="item.configNme"
        :key="key"
        :index="activeIndex"
        :num="item.num"
      ></component>
    </div>
    <rightBtn :activeIndex="activeIndex" :configObj="configObj"></rightBtn>
  </div>
</template>

<script>
import toolCom from '../mobileConfigRight/index.js';
import rightBtn from '../rightBtn/index.vue';
export default {
  name: 'c_category_grid',
  componentsName: 'category_grid',
  props: {
    activeIndex: { type: null },
    num: { type: null },
    index: { type: null },
  },
  components: {
    ...toolCom,
    rightBtn,
  },
  data() {
    return {
      configObj: {},
      rCom: [{ components: toolCom.c_checked_tab, configNme: 'setUp' }],
    };
  },
  watch: {
    num(nVal) {
      this.configObj = JSON.parse(JSON.stringify(this.$store.state.mobildConfig.defaultArray[nVal]));
    },
    configObj: {
      handler(nVal) {
        this.$store.commit('mobildConfig/UPDATEARR', { num: this.num, val: nVal });
      },
      deep: true,
    },
    'configObj.setUp.tabVal': {
      handler(nVal) {
        const base = [this.rCom[0]];
        if (nVal === 0) {
          this.rCom = base.concat([
            { components: toolCom.c_title, configNme: 'rowCount' },
            { components: toolCom.c_txt_tab, configNme: 'rowCount' },
            { components: toolCom.c_title, configNme: 'iconStyleConfig' },
            { components: toolCom.c_txt_tab, configNme: 'iconStyleConfig' },
            { components: toolCom.c_category_grid_list, configNme: 'categoryConfig' },
          ]);
        } else {
          this.rCom = base.concat([
            { components: toolCom.c_title, configNme: 'bgColor' },
            { components: toolCom.c_bg_color, configNme: 'bgColor' },
            { components: toolCom.c_title, configNme: 'upConfig' },
            { components: toolCom.c_slider, configNme: 'upConfig' },
            { components: toolCom.c_slider, configNme: 'downConfig' },
            { components: toolCom.c_slider, configNme: 'lrConfig' },
            { components: toolCom.c_slider, configNme: 'mbConfig' },
            { components: toolCom.c_title, configNme: 'bgStyle' },
            { components: toolCom.c_slider, configNme: 'bgStyle' },
          ]);
        }
      },
      deep: true,
      immediate: true,
    },
  },
  mounted() {
    this.$nextTick(() => {
      this.configObj = JSON.parse(JSON.stringify(this.$store.state.mobildConfig.defaultArray[this.num]));
    });
  },
};
</script>
