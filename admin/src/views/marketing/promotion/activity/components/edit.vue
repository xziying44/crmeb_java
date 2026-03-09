<template>
  <el-dialog :title="form.id ? '编辑活动' : '新增活动'" :visible.sync="visible" width="860px" :close-on-click-modal="false">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="110px">
      <el-form-item label="活动标题" prop="title">
        <el-input v-model="form.title" placeholder="请输入活动标题" />
      </el-form-item>
      <el-form-item label="横幅图片" prop="bannerImage">
        <div class="acea-row row-middle">
          <div v-if="form.bannerImage" class="pictrue mr10">
            <img :src="form.bannerImage" />
          </div>
          <el-button size="small" @click="handleUpload">选择图片</el-button>
        </div>
      </el-form-item>
      <el-form-item label="时间范围" required>
        <el-date-picker v-model="form.startTime" type="datetime" value-format="yyyy-MM-dd HH:mm:ss" placeholder="开始时间" style="width: 260px" />
        <span style="margin: 0 10px">-</span>
        <el-date-picker v-model="form.endTime" type="datetime" value-format="yyyy-MM-dd HH:mm:ss" placeholder="结束时间" style="width: 260px" />
      </el-form-item>
      <el-form-item label="排序" prop="sort">
        <el-input-number v-model="form.sort" :min="0" controls-position="right" />
      </el-form-item>
      <el-form-item label="是否显示" prop="isShow">
        <el-switch v-model="form.isShow" :active-value="true" :inactive-value="false" active-text="显示" inactive-text="隐藏" />
      </el-form-item>
      <el-form-item label="活动描述">
        <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请输入活动描述" />
      </el-form-item>
      <el-form-item label="活动商品" prop="selectedProducts">
        <div class="acea-row product-wrap">
          <template v-if="form.selectedProducts.length">
            <div class="pictrue" v-for="(item, index) in form.selectedProducts" :key="item.id || item.productId">
              <img :src="item.image" />
              <div class="product-name">{{ item.storeName || item.name }}</div>
              <i class="el-icon-error btndel" @click="removeProduct(index)" />
            </div>
          </template>
          <div class="upLoadPicBox" @click="selectProducts">
            <div class="upLoad">
              <i class="el-icon-plus" style="font-size: 24px; color: #c0c4cc;" />
            </div>
          </div>
        </div>
      </el-form-item>
    </el-form>

    <span slot="footer" class="dialog-footer">
      <el-button @click="visible = false">取 消</el-button>
      <el-button type="primary" :loading="loading" @click="handleSubmit">保 存</el-button>
    </span>
  </el-dialog>
</template>

<script>
import { promotionActivityDetailApi, promotionActivitySaveApi, promotionActivityUpdateApi } from '@/api/promotion';

export default {
  name: 'PromotionActivityEdit',
  props: {
    visible: {
      type: Boolean,
      default: false,
    },
    editId: {
      type: [Number, String],
      default: null,
    },
  },
  data() {
    return {
      loading: false,
      form: this.getDefaultForm(),
      rules: {
        title: [{ required: true, message: '请输入活动标题', trigger: 'blur' }],
        sort: [{ required: true, message: '请输入排序', trigger: 'blur' }],
        selectedProducts: [{ validator: this.validateProducts, trigger: 'change' }],
      },
    };
  },
  watch: {
    visible(val) {
      if (val) {
        this.init();
      }
    },
  },
  methods: {
    getDefaultForm() {
      return {
        id: null,
        title: '',
        bannerImage: '',
        startTime: '',
        endTime: '',
        sort: 0,
        isShow: true,
        description: '',
        selectedProducts: [],
      };
    },
    validateProducts(rule, value, callback) {
      if (!value || !value.length) {
        return callback(new Error('请选择活动商品'));
      }
      callback();
    },
    init() {
      this.loading = false;
      this.form = this.getDefaultForm();
      if (this.editId) {
        promotionActivityDetailApi(this.editId).then((res) => {
          this.form.id = res.id;
          this.form.title = res.title;
          this.form.bannerImage = res.bannerImage;
          this.form.startTime = res.startTime;
          this.form.endTime = res.endTime;
          this.form.sort = res.sort;
          this.form.isShow = !!res.isShow;
          this.form.description = res.description;
          this.form.selectedProducts = (res.products || []).map((item) => ({
            id: item.productId,
            productId: item.productId,
            image: item.image,
            storeName: item.storeName,
          }));
        });
      }
    },
    handleUpload() {
      this.$modalUpload((img) => {
        if (!img) return;
        this.form.bannerImage = img[0].sattDir;
      });
    },
    selectProducts() {
      const selected = this.form.selectedProducts.map((item) => ({
        id: item.productId || item.id,
        image: item.image,
        storeName: item.storeName,
      }));
      this.$modalGoodList((products) => {
        this.form.selectedProducts = products.map((item) => ({
          id: item.id,
          productId: item.id,
          image: item.image,
          storeName: item.storeName,
        }));
      }, 'many', selected);
    },
    removeProduct(index) {
      this.form.selectedProducts.splice(index, 1);
    },
    handleSubmit() {
      this.$refs.formRef.validate((valid) => {
        if (!valid) return;
        if (!this.form.startTime || !this.form.endTime) {
          return this.$message.error('请选择时间范围');
        }
        const payload = {
          id: this.form.id,
          title: this.form.title,
          bannerImage: this.form.bannerImage,
          startTime: this.form.startTime,
          endTime: this.form.endTime,
          sort: this.form.sort,
          isShow: this.form.isShow,
          description: this.form.description,
          productIds: this.form.selectedProducts.map((item) => item.productId || item.id),
        };
        this.loading = true;
        const request = this.form.id ? promotionActivityUpdateApi(payload) : promotionActivitySaveApi(payload);
        request
          .then(() => {
            this.$message.success('保存成功');
            this.$emit('success');
          })
          .finally(() => {
            this.loading = false;
          });
      });
    },
  },
};
</script>

<style scoped>
.pictrue {
  position: relative;
  width: 88px;
  height: 88px;
  margin-right: 10px;
  margin-bottom: 10px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  overflow: hidden;
  background: #fff;
}
.pictrue img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.product-name {
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  font-size: 12px;
  line-height: 16px;
  color: #fff;
  background: rgba(0, 0, 0, 0.45);
  padding: 2px 4px;
}
.pictrue .btndel {
  position: absolute;
  top: -2px;
  right: -2px;
  color: #f56c6c;
  font-size: 18px;
  cursor: pointer;
}
.upLoadPicBox {
  width: 88px;
  height: 88px;
  border: 1px dashed #c0c4cc;
  border-radius: 4px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
}
.product-wrap {
  flex-wrap: wrap;
}
</style>
