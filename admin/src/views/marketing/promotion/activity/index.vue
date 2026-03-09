<template>
  <div class="divBox">
    <el-card :bordered="false" shadow="never" class="ivu-mt mb14" :body-style="{ padding: 0 }">
      <div class="padding-add">
        <el-form inline size="small">
          <el-form-item label="活动标题">
            <el-input v-model="tableFrom.title" placeholder="请输入活动标题" clearable class="selWidth" />
          </el-form-item>
          <el-form-item label="活动状态">
            <el-select v-model="tableFrom.status" placeholder="请选择" clearable class="selWidth">
              <el-option label="未开始" :value="0" />
              <el-option label="进行中" :value="1" />
              <el-option label="已结束" :value="2" />
            </el-select>
          </el-form-item>
          <el-form-item label="是否显示">
            <el-select v-model="tableFrom.isShow" placeholder="请选择" clearable class="selWidth">
              <el-option label="显示" :value="true" />
              <el-option label="隐藏" :value="false" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="seachList">搜索</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
    </el-card>

    <el-card class="box-card mt14">
      <div slot="header" class="clearfix">
        <el-button type="primary" v-hasPermi="['admin:promotion:activity:save']" @click="handleAdd">新增活动</el-button>
      </div>

      <el-table v-loading="listLoading" :data="tableData.data" size="mini">
        <el-table-column prop="id" label="ID" min-width="60" />
        <el-table-column label="横幅图" min-width="100">
          <template slot-scope="{ row }">
            <el-image v-if="row.bannerImage" :src="row.bannerImage" style="width: 56px; height: 56px" fit="cover" />
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="活动标题" min-width="200" />
        <el-table-column label="时间范围" min-width="280">
          <template slot-scope="{ row }">
            <span>{{ row.startTime }} - {{ row.endTime }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="statusName" label="活动状态" min-width="100" />
        <el-table-column label="是否显示" min-width="90">
          <template slot-scope="{ row }">
            <span>{{ row.isShow ? '显示' : '隐藏' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" min-width="80" />
        <el-table-column prop="productCount" label="商品数" min-width="80" />
        <el-table-column label="操作" width="180" fixed="right">
          <template slot-scope="scope">
            <a v-hasPermi="['admin:promotion:activity:info']" @click="handleEdit(scope.row)">编辑</a>
            <el-divider direction="vertical"></el-divider>
            <a v-hasPermi="['admin:promotion:activity:delete']" @click="handleDelete(scope.row)">删除</a>
          </template>
        </el-table-column>
      </el-table>

      <div class="block">
        <el-pagination
          :page-sizes="[20, 40, 60, 80]"
          :page-size="tableFrom.limit"
          :current-page="tableFrom.page"
          layout="total, sizes, prev, pager, next, jumper"
          :total="tableData.total"
          @size-change="handleSizeChange"
          @current-change="pageChange"
          background
        />
      </div>
    </el-card>

    <ActivityEdit ref="editRef" :visible.sync="editVisible" :edit-id="editId" @success="handleEditSuccess" />
  </div>
</template>

<script>
import { promotionActivityListApi, promotionActivityDeleteApi } from '@/api/promotion';
import ActivityEdit from './components/edit.vue';

export default {
  name: 'PromotionActivityList',
  components: { ActivityEdit },
  data() {
    return {
      listLoading: false,
      editVisible: false,
      editId: null,
      tableFrom: {
        page: 1,
        limit: 20,
        title: '',
        status: undefined,
        isShow: undefined,
      },
      tableData: {
        data: [],
        total: 0,
      },
    };
  },
  created() {
    this.getList();
  },
  methods: {
    seachList() {
      this.tableFrom.page = 1;
      this.getList();
    },
    handleReset() {
      this.tableFrom = {
        page: 1,
        limit: 20,
        title: '',
        status: undefined,
        isShow: undefined,
      };
      this.getList();
    },
    getList() {
      this.listLoading = true;
      promotionActivityListApi(this.tableFrom)
        .then((res) => {
          this.tableData.data = res.list || [];
          this.tableData.total = res.total || 0;
        })
        .finally(() => {
          this.listLoading = false;
        });
    },
    pageChange(page) {
      this.tableFrom.page = page;
      this.getList();
    },
    handleSizeChange(limit) {
      this.tableFrom.limit = limit;
      this.getList();
    },
    handleAdd() {
      this.editId = null;
      this.editVisible = true;
    },
    handleEdit(row) {
      this.editId = row.id;
      this.editVisible = true;
    },
    handleEditSuccess() {
      this.editVisible = false;
      this.getList();
    },
    handleDelete(row) {
      this.$modalSure('删除当前活动吗？').then(() => {
        promotionActivityDeleteApi(row.id).then(() => {
          this.$message.success('删除成功');
          this.getList();
        });
      });
    },
  },
};
</script>
