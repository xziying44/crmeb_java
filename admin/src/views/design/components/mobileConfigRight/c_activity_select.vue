<template>
  <div class="borderPadding" v-if="configData">
    <div class="title">{{ configData.title }}</div>
    <draggable class="dragArea list-group" :list="configData.list" handle=".move-icon">
      <div class="item" v-for="(item, index) in configData.list" :key="index">
        <div class="move-icon"><i class="iconfont icontuozhuaitubiao"></i></div>
        <div class="content">
          <div class="row-item">
            <span>活动</span>
            <el-select v-model="item.activityId" size="small" filterable placeholder="请选择活动" @change="onActivityChange(index)">
              <el-option v-for="option in options" :key="option.id" :label="option.title" :value="option.id" />
            </el-select>
          </div>
          <div class="preview" v-if="item.title">
            <el-image v-if="item.image" :src="item.image" style="width: 48px; height: 48px" fit="cover" />
            <div class="txt">
              <div>{{ item.title }}</div>
              <div class="sub">{{ item.startTime }} - {{ item.endTime }}</div>
            </div>
          </div>
        </div>
        <div class="delete" @click="remove(index)"><i class="el-icon-error"></i></div>
      </div>
    </draggable>
    <el-button v-if="configData.list.length < configData.maxList" icon="el-icon-plus" plain style="width: 100%" @click="addItem">添加活动</el-button>
  </div>
</template>

<script>
import vuedraggable from 'vuedraggable';
import { promotionActivityListApi } from '@/api/promotion';

export default {
  name: 'c_activity_select',
  components: { draggable: vuedraggable },
  props: {
    configObj: {
      type: Object,
    },
    configNme: {
      type: String,
    },
  },
  data() {
    return {
      configData: {},
      options: [],
    };
  },
  mounted() {
    this.$nextTick(() => {
      this.configData = this.configObj[this.configNme];
      this.getOptions();
    });
  },
  watch: {
    configObj: {
      handler(nVal) {
        this.configData = nVal[this.configNme];
      },
      deep: true,
    },
  },
  methods: {
    getOptions() {
      promotionActivityListApi({ page: 1, limit: 100, isShow: true }).then((res) => {
        this.options = res.list || [];
      });
    },
    addItem() {
      this.configData.list.push({
        activityId: '',
        title: '',
        image: '',
        startTime: '',
        endTime: '',
        status: true,
      });
    },
    onActivityChange(index) {
      const current = this.options.find((item) => item.id === this.configData.list[index].activityId);
      if (!current) return;
      this.$set(this.configData.list, index, {
        activityId: current.id,
        title: current.title,
        image: current.bannerImage,
        startTime: current.startTime,
        endTime: current.endTime,
        status: true,
      });
    },
    remove(index) {
      this.configData.list.splice(index, 1);
    },
  },
};
</script>

<style scoped lang="scss">
.title {
  color: #bbbbbb;
  font-size: 12px;
  margin-bottom: 12px;
}
.item {
  position: relative;
  display: flex;
  padding: 12px 16px;
  margin-bottom: 12px;
  background: #f9f9f9;
  border-radius: 4px;
}
.move-icon {
  display: flex;
  align-items: center;
  margin-right: 12px;
  color: #ddd;
  cursor: move;
}
.content {
  flex: 1;
}
.row-item {
  display: flex;
  align-items: center;
}
.row-item span {
  width: 56px;
  font-size: 12px;
  color: #999;
}
.row-item .el-select {
  flex: 1;
}
.preview {
  display: flex;
  align-items: center;
  margin-top: 10px;
}
.preview .txt {
  margin-left: 10px;
  font-size: 12px;
  color: #333;
}
.preview .sub {
  color: #999;
  margin-top: 4px;
}
.delete {
  position: absolute;
  right: -8px;
  top: -8px;
  color: #ccc;
  cursor: pointer;
}
</style>
