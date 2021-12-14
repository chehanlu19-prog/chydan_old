<template>
  <div class="mod-config">
    <basic-container>
      <el-form :inline="true" :model="dataForm" @keyup.enter.native="getDataList()">
        <el-form-item>
          <el-button v-if="permissions.data_acctlogtrade_add" icon="el-icon-plus" type="primary" @click="addOrUpdateHandle()">新增</el-button>
          <el-button v-if="permissions.data_acctlogtrade_export" icon="el-icon-download" type="primary" plain @click="exportExcel()">导出</el-button>
        </el-form-item>
      </el-form>

      <div class="avue-crud">
        <el-table
                :data="dataList"
                border
                v-loading="dataListLoading">
                      <el-table-column
                    prop="acctId"
                    header-align="center"
                    align="center"
                    label="流水编号">
            </el-table-column>
                      <el-table-column
                    prop="acctNo"
                    header-align="center"
                    align="center"
                    label="账户号">
            </el-table-column>
                      <el-table-column
                    prop="bookNo"
                    header-align="center"
                    align="center"
                    label="电子账簿号">
            </el-table-column>
                      <el-table-column
                    prop="trxScenes"
                    header-align="center"
                    align="center"
                    label="交易场景">
            </el-table-column>
                      <el-table-column
                    prop="orderId"
                    header-align="center"
                    align="center"
                    label="订单编号">
            </el-table-column>
                      <el-table-column
                    prop="type"
                    header-align="center"
                    align="center"
                    label="账务类型">
            </el-table-column>
                      <el-table-column
                    prop="acctDrctn"
                    header-align="center"
                    align="center"
                    label="动账方向">
            </el-table-column>
                      <el-table-column
                    prop="acctAmt"
                    header-align="center"
                    align="center"
                    label="记账金额">
            </el-table-column>
                      <el-table-column
                    prop="acctAmtType"
                    header-align="center"
                    align="center"
                    label="记入余额类型：01-可用余额 02-冻结余额">
            </el-table-column>
                      <el-table-column
                    prop="acctDate"
                    header-align="center"
                    align="center"
                    label="记账日期">
            </el-table-column>
                      <el-table-column
                    prop="currency"
                    header-align="center"
                    align="center"
                    label="币种">
            </el-table-column>
                      <el-table-column
                    prop="remark"
                    header-align="center"
                    align="center"
                    label="备注">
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
                    label="修改时间">
            </el-table-column>
                      <el-table-column
                    prop="srcAcctId"
                    header-align="center"
                    align="center"
                    label="源流水编号">
            </el-table-column>
                      <el-table-column
                    prop="reserve1"
                    header-align="center"
                    align="center"
                    label="备用1">
            </el-table-column>
                      <el-table-column
                    prop="reserve2"
                    header-align="center"
                    align="center"
                    label="备用2">
            </el-table-column>
                      <el-table-column
                    prop="reserve3"
                    header-align="center"
                    align="center"
                    label="备用3">
            </el-table-column>
                      <el-table-column
                    prop="reserve4"
                    header-align="center"
                    align="center"
                    label="备用4">
            </el-table-column>
                    <el-table-column
                  header-align="center"
                  align="center"
                  label="操作">
            <template slot-scope="scope">
              <el-button v-if="permissions.data_acctlogtrade_edit" type="text" size="small" icon="el-icon-edit" @click="addOrUpdateHandle(scope.row.acctId)">修改</el-button>
              <el-button v-if="permissions.data_acctlogtrade_del" type="text" size="small" icon="el-icon-delete" @click="deleteHandle(scope.row.acctId)">删除</el-button>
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
  import {fetchList, delObj} from '@/api/account/acctlogtrade'
  import TableForm from './acctlogtrade-form'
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
        this.downBlobFile('/data/acctlogtrade/export', this.searchForm,'acctlogtrade.xlsx')
      }
    }
  }
</script>
