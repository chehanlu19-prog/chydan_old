<template>
  <div class="mod-config">
    <basic-container>
      <el-form :inline="true" :model="dataForm" @keyup.enter.native="getDataList()">
        <el-form-item>
          <el-button v-if="permissions.data_orderlogfund_add" icon="el-icon-plus" type="primary" @click="addOrUpdateHandle()">新增</el-button>
          <el-button v-if="permissions.data_orderlogfund_export" icon="el-icon-download" type="primary" plain @click="exportExcel()">导出</el-button>
        </el-form-item>
      </el-form>

      <div class="avue-crud">
        <el-table
                :data="dataList"
                border
                v-loading="dataListLoading">
                      <el-table-column
                    prop="orderId"
                    header-align="center"
                    align="center"
                    label="订单编号">
            </el-table-column>
                      <el-table-column
                    prop="outOrderId"
                    header-align="center"
                    align="center"
                    label="外部订单编号">
            </el-table-column>
                      <el-table-column
                    prop="actionType"
                    header-align="center"
                    align="center"
                    label="操作类型:0-充值  1-提现">
            </el-table-column>
                      <el-table-column
                    prop="requestDate"
                    header-align="center"
                    align="center"
                    label="请求日期:yyyyMMdd">
            </el-table-column>
                      <el-table-column
                    prop="requestTime"
                    header-align="center"
                    align="center"
                    label="请求时间:HHmmss">
            </el-table-column>
                      <el-table-column
                    prop="blngSrcTp"
                    header-align="center"
                    align="center"
                    label="所属源类型">
            </el-table-column>
                      <el-table-column
                    prop="blngSrcId"
                    header-align="center"
                    align="center"
                    label="做属源编号">
            </el-table-column>
                      <el-table-column
                    prop="acctNo"
                    header-align="center"
                    align="center"
                    label="账户编号">
            </el-table-column>
                      <el-table-column
                    prop="bookNo"
                    header-align="center"
                    align="center"
                    label="账簿号">
            </el-table-column>
                      <el-table-column
                    prop="actionAmt"
                    header-align="center"
                    align="center"
                    label="操作金额">
            </el-table-column>
                      <el-table-column
                    prop="feeAmt"
                    header-align="center"
                    align="center"
                    label="手续费">
            </el-table-column>
                      <el-table-column
                    prop="bkAcctId"
                    header-align="center"
                    align="center"
                    label="绑定银行账户编号">
            </el-table-column>
                      <el-table-column
                    prop="bkAcctNo"
                    header-align="center"
                    align="center"
                    label="银行账户号">
            </el-table-column>
                      <el-table-column
                    prop="currency"
                    header-align="center"
                    align="center"
                    label="币种">
            </el-table-column>
                      <el-table-column
                    prop="orderStatus"
                    header-align="center"
                    align="center"
                    label="订单状态:0-已下单 1-通道处理中 2-通道处理完成 3-账户处理中 4-已完成">
            </el-table-column>
                      <el-table-column
                    prop="orderStatusDesc"
                    header-align="center"
                    align="center"
                    label="订单状态备注">
            </el-table-column>
                      <el-table-column
                    prop="fundStatus"
                    header-align="center"
                    align="center"
                    label="资金状态">
            </el-table-column>
                      <el-table-column
                    prop="operatorSource"
                    header-align="center"
                    align="center"
                    label="操作来源">
            </el-table-column>
                      <el-table-column
                    prop="operatorId"
                    header-align="center"
                    align="center"
                    label="操作者编号">
            </el-table-column>
                      <el-table-column
                    prop="operatorName"
                    header-align="center"
                    align="center"
                    label="操作者名称">
            </el-table-column>
                      <el-table-column
                    prop="reconStatus"
                    header-align="center"
                    align="center"
                    label="对账状态:0-未对账 1-已对账">
            </el-table-column>
                      <el-table-column
                    prop="reconDate"
                    header-align="center"
                    align="center"
                    label="对账日期yyyyMMdd">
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
                    prop="deletedFlag"
                    header-align="center"
                    align="center"
                    label="删除标记:0-未删除  1-删除">
            </el-table-column>
                      <el-table-column
                    prop="remark"
                    header-align="center"
                    align="center"
                    label="备注">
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
              <el-button v-if="permissions.data_orderlogfund_edit" type="text" size="small" icon="el-icon-edit" @click="addOrUpdateHandle(scope.row.orderId)">修改</el-button>
              <el-button v-if="permissions.data_orderlogfund_del" type="text" size="small" icon="el-icon-delete" @click="deleteHandle(scope.row.orderId)">删除</el-button>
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
  import {fetchList, delObj} from '@/api/order/orderlogfund'
  import TableForm from './orderlogfund-form'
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
        this.downBlobFile('/order/orderlogfund/export', this.searchForm,'orderlogfund.xlsx')
      }
    }
  }
</script>
