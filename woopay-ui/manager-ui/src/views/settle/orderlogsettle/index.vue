<template>
  <div class="mod-config">
    <basic-container>
      <el-form :inline="true" :model="dataForm" @keyup.enter.native="getDataList()">
        <el-form-item>
          <el-button v-if="permissions.data_orderlogsettle_add" icon="el-icon-plus" type="primary" @click="addOrUpdateHandle()">新增</el-button>
          <el-button v-if="permissions.data_orderlogsettle_export" icon="el-icon-download" type="primary" plain @click="exportExcel()">导出</el-button>
        </el-form-item>
      </el-form>

      <div class="avue-crud">
        <el-table
                :data="dataList"
                border
                v-loading="dataListLoading">
                      <el-table-column
                    prop="logId"
                    header-align="center"
                    align="center"
                    label="日志编号">
            </el-table-column>
                      <el-table-column
                    prop="billDate"
                    header-align="center"
                    align="center"
                    label="账单日期：yyyyMMdd">
            </el-table-column>
                      <el-table-column
                    prop="organId"
                    header-align="center"
                    align="center"
                    label="机构编号">
            </el-table-column>
                      <el-table-column
                    prop="settleAmt"
                    header-align="center"
                    align="center"
                    label="结算金额">
            </el-table-column>
                      <el-table-column
                    prop="settleStatus"
                    header-align="center"
                    align="center"
                    label="结算状态：0-待结算 1-结算中 2-已结算">
            </el-table-column>
                      <el-table-column
                    prop="statusMsg"
                    header-align="center"
                    align="center"
                    label="状态描述">
            </el-table-column>
                      <el-table-column
                    prop="settleDate"
                    header-align="center"
                    align="center"
                    label="结算日期：yyyyMMdd">
            </el-table-column>
                      <el-table-column
                    prop="settleTime"
                    header-align="center"
                    align="center"
                    label="结算时间：HHmmss">
            </el-table-column>
                      <el-table-column
                    prop="createdTime"
                    header-align="center"
                    align="center"
                    label="创建时间">
            </el-table-column>
                      <el-table-column
                    prop="updatedTime"
                    header-align="center"
                    align="center"
                    label="最后更新时间">
            </el-table-column>
                      <el-table-column
                    prop="ext1"
                    header-align="center"
                    align="center"
                    label="备用字段1">
            </el-table-column>
                      <el-table-column
                    prop="ext2"
                    header-align="center"
                    align="center"
                    label="备用字段2">
            </el-table-column>
                      <el-table-column
                    prop="ext3"
                    header-align="center"
                    align="center"
                    label="备用字段3">
            </el-table-column>
                    <el-table-column
                  header-align="center"
                  align="center"
                  label="操作">
            <template slot-scope="scope">
              <el-button v-if="permissions.data_orderlogsettle_edit" type="text" size="small" icon="el-icon-edit" @click="addOrUpdateHandle(scope.row.logId)">修改</el-button>
              <el-button v-if="permissions.data_orderlogsettle_del" type="text" size="small" icon="el-icon-delete" @click="deleteHandle(scope.row.logId)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <div class="avue-crud__pagination">
        <el-pagination
                @size-change="sizeChangeHandle"
                @current-change="currentChangeHandle"
                :current-page="pageIndex"
                :page-sizes="[10, 20, 50, 100]"
                :page-size="pageSize"
                :total="totalPage"
                background
                layout="total, sizes, prev, pager, next, jumper">
        </el-pagination>
      </div>
      <!-- 弹窗, 新增 / 修改 -->
      <table-form v-if="addOrUpdateVisible" ref="addOrUpdate" @refreshDataList="getDataList"></table-form>
    </basic-container>
  </div>
</template>

<script>
  import {fetchList, delObj} from '@/api/settle/orderlogsettle'
  import TableForm from './orderlogsettle-form'
  import {mapGetters} from 'vuex'
  export default {
    data () {
      return {
        dataForm: {
          key: ''
        },
        searchForm: {},
        dataList: [],
        pageIndex: 1,
        pageSize: 10,
        totalPage: 0,
        dataListLoading: false,
        addOrUpdateVisible: false
      }
    },
    components: {
      TableForm
    },
    created () {
      this.getDataList()
    },
    computed: {
      ...mapGetters(['permissions'])
    },
    methods: {
      // 获取数据列表
      getDataList () {
        this.dataListLoading = true
        fetchList(Object.assign({
          current: this.pageIndex,
          size: this.pageSize
        })).then(response => {
          this.dataList = response.data.data.records
          this.totalPage = response.data.data.total
        })
        this.dataListLoading = false
      },
      // 每页数
      sizeChangeHandle (val) {
        this.pageSize = val
        this.pageIndex = 1
        this.getDataList()
      },
      // 当前页
      currentChangeHandle (val) {
        this.pageIndex = val
        this.getDataList()
      },
      // 新增 / 修改
      addOrUpdateHandle (id) {
        this.addOrUpdateVisible = true
        this.$nextTick(() => {
          this.$refs.addOrUpdate.init(id)
        })
      },
      // 删除
      deleteHandle (id) {
        this.$confirm('是否确认删除ID为' + id, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(function () {
          return delObj(id)
        }).then(data => {
          this.$message.success('删除成功')
          this.getDataList()
        })
      },
      //  导出excel
      exportExcel() {
        this.downBlobFile('/order/orderlogsettle/export', this.searchForm,'orderlogsettle.xlsx')
      }
    }
  }
</script>
