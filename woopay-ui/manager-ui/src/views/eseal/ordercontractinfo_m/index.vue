<template>
  <div class="mod-config">
    <basic-container>
      <el-form :inline="true" :model="dataForm" @keyup.enter.native="getDataList()">
        <el-form-item>
          <el-button v-if="permissions.order_ordercontractinfo_add" icon="el-icon-plus" type="primary" @click="addOrUpdateHandle()">新增</el-button>
          <el-button v-if="permissions.order_ordercontractinfo_export" icon="el-icon-download" type="primary" plain @click="exportExcel()">导出</el-button>
        </el-form-item>
      </el-form>

      <div class="avue-crud">
        <el-table
                :data="dataList"
                border
                v-loading="dataListLoading">
                      <el-table-column
                    prop="id"
                    header-align="center"
                    align="center"
                    label="主键">
            </el-table-column>
                      <el-table-column
                    prop="orderId"
                    header-align="center"
                    align="center"
                    label="订单ID">
            </el-table-column>
                      <el-table-column
                    prop="outOrderId"
                    header-align="center"
                    align="center"
                    label="外部订单ID">
            </el-table-column>
                      <el-table-column
                    prop="tsContractId"
                    header-align="center"
                    align="center"
                    label="分期合同ID">
            </el-table-column>
                      <el-table-column
                    prop="tsContractName"
                    header-align="center"
                    align="center"
                    label="分期合同名称">
            </el-table-column>
                      <el-table-column
                    prop="tsContractStatus"
                    header-align="center"
                    align="center"
                    label="分期合同状态">
                <template slot-scope="scope">
                  {{scope.row.tsContractStatus=='01'?'签署中':scope.row.tsContractStatus=='02'?'已完成':scope.row.tsContractStatus=='03'?'签署失败':'未知'}}
                </template>
            </el-table-column>
                      <el-table-column
                    prop="tsValidDate"
                    header-align="center"
                    align="center"
                    label="分期合同生效日期">
            </el-table-column>
                      <el-table-column
                    prop="tsInvalidDate"
                    header-align="center"
                    align="center"
                    label="分期合同失效日期">
            </el-table-column>
                      <el-table-column
                    prop="tsContractFileId"
                    header-align="center"
                    align="center"
                    label="分期合同文件编号">
            </el-table-column>
                      <el-table-column
                    prop="tsContractFileName"
                    header-align="center"
                    align="center"
                    label="分期合同文件名称">
            </el-table-column>
                      <el-table-column
                    prop="tsBucketName"
                    header-align="center"
                    align="center"
                    label="分期合同文件桶名">
            </el-table-column>
                      <el-table-column
                    prop="tsDownloadType"
                    header-align="center"
                    align="center"
                    label="分期合同下载状态">
                        <template slot-scope="scope">
                          {{scope.row.tsDownloadType=='01'?'未下载':scope.row.tsDownloadType=='02'?'已下载':'未知'}}
                        </template>
            </el-table-column>
                      <el-table-column
                    prop="tsDownloadErrDesc"
                    header-align="center"
                    align="center"
                    label="分期合同下载错误描述">
            </el-table-column>
                      <el-table-column
                    prop="apContractId"
                    header-align="center"
                    align="center"
                    label="转让合同id">
            </el-table-column>
                      <el-table-column
                    prop="apContractName"
                    header-align="center"
                    align="center"
                    label="转让合同名称">
            </el-table-column>
                      <el-table-column
                    prop="apContractStatus"
                    header-align="center"
                    align="center"
                    label="转让合同状态">
                        <template slot-scope="scope">
                          {{scope.row.apContractStatus=='01'?'签署中':scope.row.apContractStatus=='02'?'已完成':'签署失败'}}
                        </template>
            </el-table-column>
                      <el-table-column
                    prop="apValidDate"
                    header-align="center"
                    align="center"
                    label="转让合同生效日期">
            </el-table-column>
                      <el-table-column
                    prop="apInvalidDate"
                    header-align="center"
                    align="center"
                    label="转让合同失效日期">
            </el-table-column>
                      <el-table-column
                    prop="apContractFileId"
                    header-align="center"
                    align="center"
                    label="转让合同文件id">
            </el-table-column>
                      <el-table-column
                    prop="apContractFileName"
                    header-align="center"
                    align="center"
                    label="转让合同文件名称">
            </el-table-column>
                      <el-table-column
                    prop="apBucketName"
                    header-align="center"
                    align="center"
                    label="转让合同桶名">
            </el-table-column>
                      <el-table-column
                    prop="apDownloadType"
                    header-align="center"
                    align="center"
                    label="转让合同下载状态：01未下载,02已下载">
                        <template slot-scope="scope">
                          {{scope.row.apDownloadType=='01'?'未下载':scope.row.apDownloadType=='02'?'已下载':'未知'}}
                        </template>
            </el-table-column>
                      <el-table-column
                    prop="apDownloadErrDesc"
                    header-align="center"
                    align="center"
                    label="转让合同下载错误描述">
            </el-table-column>
                      <el-table-column
                    prop="funderId"
                    header-align="center"
                    align="center"
                    label="资金方编号">
            </el-table-column>
                      <el-table-column
                    prop="funderName"
                    header-align="center"
                    align="center"
                    label="资金方">
            </el-table-column>
                      <el-table-column
                    prop="customerId"
                    header-align="center"
                    align="center"
                    label="客户号">
            </el-table-column>
                      <el-table-column
                    prop="customerName"
                    header-align="center"
                    align="center"
                    label="客户名称">
            </el-table-column>
                      <el-table-column
                    prop="merchantId"
                    header-align="center"
                    align="center"
                    label="商户号">
            </el-table-column>
                      <el-table-column
                    prop="merchantName"
                    header-align="center"
                    align="center"
                    label="商户名称">
            </el-table-column>
                      <el-table-column
                    prop="createdTime"
                    header-align="center"
                    align="center"
                    label="createdTime">
            </el-table-column>
                      <el-table-column
                    prop="updatedTime"
                    header-align="center"
                    align="center"
                    label="updatedTime">
            </el-table-column>
                    <el-table-column
                  header-align="center"
                  align="center"
                  label="操作">
            <template slot-scope="scope">
              <el-button v-if="permissions.order_ordercontractinfo_edit" type="text" size="small" icon="el-icon-edit" @click="addOrUpdateHandle(scope.row.id)">修改</el-button>
              <el-button v-if="permissions.order_ordercontractinfo_del" type="text" size="small" icon="el-icon-delete" @click="deleteHandle(scope.row.id)">删除</el-button>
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
  import {fetchList, delObj} from '@/api/eseal/ordercontractinfo'
  import TableForm from './ordercontractinfo-form'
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
        this.downBlobFile('/order/ordercontractinfo/export', this.searchForm,'ordercontractinfo.xlsx')
      }
    }
  }
</script>
