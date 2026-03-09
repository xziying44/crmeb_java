<template>
  <div class="borderPadding" v-if="configData">
    <div class="title">{{ configData.title }}</div>
    <draggable class="dragArea list-group" :list="configData.list" handle=".move-icon">
      <div class="item" v-for="(item, index) in configData.list" :key="index">
        <div class="move-icon"><i class="iconfont icontuozhuaitubiao"></i></div>
        <div class="content">
          <div class="row-item">
            <span>分类</span>
            <el-select v-model="item.categoryId" size="small" filterable placeholder="请选择分类" @change="onCategoryChange(index)">
              <el-option v-for="option in options" :key="option.id" :label="option.name" :value="option.id" />
            </el-select>
          </div>
          <div class="row-item mt8">
            <span>名称</span>
            <el-input v-model="item.name" size="small" placeholder="分类名称" />
          </div>
          <div class="row-item mt8">
            <span>图标</span>
            <div class="acea-row row-middle">
              <el-image v-if="item.icon" :src="item.icon" style="width: 42px; height: 42px" fit="cover" class="mr10" />
              <el-button size="small" @click="uploadIcon(index)">选择图片</el-button>
            </div>
          </div>
        </div>
        <div class="delete" @click="remove(index)"><i class="el-icon-error"></i></div>
      </div>
    </draggable>
    <el-button v-if="configData.list.length < configData.maxList" icon="el-icon-plus" plain style="width: 100%" @click="addItem">添加分类</el-button>
  </div>
</template>

<script>
import vuedraggable from 'vuedraggable';
import { mapGetters } from 'vuex';

export default {
  name: 'c_category_grid_list',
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
  computed: {
    ...mapGetters(['adminProductClassify']),
  },
  mounted() {
    this.$nextTick(() => {
      if (!localStorage.getItem('adminProductClassify')) this.$store.dispatch('product/getAdminProductClassify');
      this.configData = this.configObj[this.configNme];
      this.options = this.flatten(this.adminProductClassify || []);
    });
  },
  watch: {
    configObj: {
      handler(nVal) {
        this.configData = nVal[this.configNme];
      },
      deep: true,
    },
    adminProductClassify: {
      handler(val) {
        this.options = this.flatten(val || []);
      },
      deep: true,
    },
  },
  methods: {
    flatten(list, result = []) {
      list.forEach((item) => {
        result.push({ id: item.id, name: item.name });
        if (item.child && item.child.length) {
          this.flatten(item.child, result);
        }
      });
      return result;
    },
    addItem() {
      this.configData.list.push({ categoryId: '', name: '', icon: '', status: true });
    },
    onCategoryChange(index) {
      const current = this.options.find((item) => item.id === this.configData.list[index].categoryId);
      if (current) {
        this.configData.list[index].name = current.name;
      }
    },
    uploadIcon(index) {
      this.$modalUpload((img) => {
        if (!img) return;
        this.configData.list[index].icon = img[0].sattDir;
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
.row-item .el-select,
.row-item .el-input {
  flex: 1;
}
.delete {
  position: absolute;
  right: -8px;
  top: -8px;
  color: #ccc;
  cursor: pointer;
}
.mt8 {
  margin-top: 8px;
}
</style>
