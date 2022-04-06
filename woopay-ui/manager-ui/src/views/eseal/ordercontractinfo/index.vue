<template>
  <div class="mod-config">
    <basic-container>
      <el-form :inline="true" ref="searchForm" :model="searchForm" class="demo-form-inline" label-width="80px">
        <el-row :gutter="20">
          <el-col :span="5">
            <el-form-item label="订单号:" prop="orderId">
              <el-input v-model="searchForm.orderId" placeholder="请输入订单号"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="4">
            <el-form-item label="外部订单号:" prop="outOrderId">
              <el-input v-model="searchForm.outOrderId"
                        placeholder="请输入外部订单号"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="选择日期:" prop="startTime">
              <el-date-picker
                  v-model="searchForm.startTime"
                  type="daterange"
                  align="right"
                  unlink-panels
                  range-separator="至"
                  start-placeholder="开始日期"
                  end-placeholder="结束日期"
                  value-format="yyyy-MM-dd HH:mm:ss"
                  :picker-options="pickerOptions">
              </el-date-picker>
            </el-form-item>
          </el-col>
          <!--          <el-col :span="5">-->
          <!--            <el-form-item label="创建结束日期:" prop="endTime">-->
          <!--              <el-date-picker-->
          <!--                  v-model="searchForm.endTime" value-format="yyyyMMdd"-->
          <!--                  type="date"-->
          <!--                  placeholder="请选择创建结束日期">-->
          <!--              </el-date-picker>-->
          <!--            </el-form-item>-->
          <!--          </el-col>-->
          <el-col :span="5">
            <el-form-item>
              <el-button type="primary" icon="el-icon-search" @click="searchDataList">搜索</el-button>
              <el-button @click="resetForm" icon="el-icon-delete">清空</el-button>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <el-form :inline="true" :model="dataForm" @keyup.enter.native="getDataList()">
        <el-form-item>
          <!--                    <el-button v-if="permissions.order_ordercontractinfo_add" icon="el-icon-plus" type="primary" @click="addOrUpdateHandle()">下载所选</el-button>-->
          <!--          <el-button v-if="permissions.order_ordercontractinfo_export" icon="el-icon-download" type="primary" plain @click="exportExcel()">导出</el-button>-->
          <el-button icon="el-icon-download" @click="contractDownloadAll" :loading="buttonloading1">批量下载</el-button>

        </el-form-item>
      </el-form>

      <div class="avue-crud">
        <el-table
            :data="dataList"
            border
            v-loading="dataListLoading"
            @selection-change="selectChanges">
          <!--                      <el-table-column-->
          <!--                    prop="id"-->
          <!--                    header-align="center"-->
          <!--                    align="center"-->
          <!--                    label="主键">-->
          <!--            </el-table-column>-->

          <el-table-column type="selection" width="55" style="" :selectable="checkboxT"></el-table-column>
          <el-table-column
              prop="orderId"
              header-align="center"
              align="center"
              label="订单号">
          </el-table-column>
          <el-table-column
              prop="outOrderId"
              header-align="center"
              align="center"
              label="外部订单号">
          </el-table-column>
          <!--          <el-table-column-->
          <!--              prop="tsContractId"-->
          <!--              header-align="center"-->
          <!--              align="center"-->
          <!--              label="分期合同编号">-->
          <!--          </el-table-column>-->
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
              {{
                scope.row.tsContractStatus == '01' ? '签署中' : scope.row.tsContractStatus == '02' ? '已完成' : scope.row.tsContractStatus == '03' ? '签署失败' : '未知'
              }}
            </template>
          </el-table-column>
          <!--          <el-table-column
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
                    </el-table-column>-->
          <!--          <el-table-column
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
                    </el-table-column>-->
          <!--          <el-table-column
                        prop="tsDownloadType"
                        header-align="center"
                        align="center"
                        label="分期合同下载状态">
                      <template slot-scope="scope">
                        {{ scope.row.tsDownloadType == '01' ? '未下载' : scope.row.tsDownloadType == '02' ? '已下载' : '未知' }}
                      </template>
                    </el-table-column>-->
          <!--          <el-table-column
                        prop="tsDownloadErrDesc"
                        header-align="center"
                        align="center"
                        label="分期合同下载错误描述">
                    </el-table-column>
                    <el-table-column
                        prop="apContractId"
                        header-align="center"
                        align="center"
                        label="转让合同编号">
                    </el-table-column>-->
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
              {{ scope.row.apContractStatus == '01' ? '签署中' : scope.row.apContractStatus == '02' ? '已完成' : '签署失败' }}
            </template>
          </el-table-column>
          <!--          <el-table-column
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
                        label="转让合同文件编号">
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
                        label="转让合同下载状态">
                      <template slot-scope="scope">
                        {{ scope.row.apDownloadType == '01' ? '未下载' : scope.row.apDownloadType == '02' ? '已下载' : '未知' }}
                      </template>
                    </el-table-column>
                    <el-table-column
                        prop="apDownloadErrDesc"
                        header-align="center"
                        align="center"
                        label="转让合同下载错误描述">
                    </el-table-column>-->
          <el-table-column
              prop="funderId"
              header-align="center"
              align="center"
              label="资方"
              :formatter="funderFormat">
          </el-table-column>
          <!--          <el-table-column-->
          <!--              prop="funderName"-->
          <!--              header-align="center"-->
          <!--              align="center"-->
          <!--              label="资金方">-->
          <!--          </el-table-column>-->
          <!--                      <el-table-column-->
          <!--                    prop="customerId"-->
          <!--                    header-align="center"-->
          <!--                    align="center"-->
          <!--                    label="客户号">-->
          <!--            </el-table-column>-->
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
              label="商户"
              :formatter="merchantFormat">
          </el-table-column>
          <!--          <el-table-column-->
          <!--              prop="merchantName"-->
          <!--              header-align="center"-->
          <!--              align="center"-->
          <!--              label="商户名称">-->
          <!--          </el-table-column>-->
          <el-table-column
              prop="createdTime"
              header-align="center"
              align="center"
              label="创建时间">
          </el-table-column>
          <!--          <el-table-column-->
          <!--              prop="updatedTime"-->
          <!--              header-align="center"-->
          <!--              align="center"-->
          <!--              label="updatedTime">-->
          <!--          </el-table-column>-->
          <el-table-column
              header-align="center"
              align="center"
              label="操作">
            <template slot-scope="scope">
              <el-button type="text" size="small" icon="el-icon-view" @click="addOrUpdateHandle(scope.row.id,'view')">
                详情
              </el-button>
              <el-button v-if="scope.row.apDownloadType=='02'||scope.row.tsDownloadType=='02'"
                         @click="contractDownload(scope.row)" type="text" size="small" icon="el-icon-download"
                         :loading="scope.row.loading">下载
              </el-button>

              <!--              <el-button v-if="permissions.order_ordercontractinfo_edit" type="text" size="small" icon="el-icon-edit"-->
              <!--                         @click="addOrUpdateHandle(scope.row.id)">修改-->
              <!--              </el-button>-->
              <!--              <el-button v-if="permissions.order_ordercontractinfo_del" type="text" size="small" icon="el-icon-delete" @click="deleteHandle(scope.row.id)">删除</el-button>-->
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
import {delObj, queryByMerchant} from '@/api/eseal/ordercontractinfo'
import TableForm from './ordercontractinfo-form'
import {mapGetters, mapState} from 'vuex'
import {getPTSelectDic} from "@/api/core/coreorganinfo";

export default {
  data() {
    return {
      dataForm: {
        key: ''
      },
      searchForm: {funderId: ''},
      dataList: [],
      pageIndex: 1,
      pageSize: 10,
      totalPage: 0,
      dataListLoading: false,
      addOrUpdateVisible: false,
      buttonloading1: false,
      selecteGroups: [],
      pickerOptions: {
        shortcuts: [{
          text: '最近一周',
          onClick(picker) {
            const end = new Date();
            const start = new Date();
            start.setTime(start.getTime() - 3600 * 1000 * 24 * 7);
            picker.$emit('pick', [start, end]);
          }
        }, {
          text: '最近一个月',
          onClick(picker) {
            const end = new Date();
            const start = new Date();
            start.setTime(start.getTime() - 3600 * 1000 * 24 * 30);
            picker.$emit('pick', [start, end]);
          }
        }, {
          text: '最近三个月',
          onClick(picker) {
            const end = new Date();
            const start = new Date();
            start.setTime(start.getTime() - 3600 * 1000 * 24 * 90);
            picker.$emit('pick', [start, end]);
          }
        }]
      },
      organData:[]
    }
  },
  components: {
    TableForm
  },
  created() {
    this.getDataList()
    console.log(this.dataList)
    this.getDict()
  },
  computed: {
    ...mapState({
      userInfo: (state) => state.user.userInfo,
    }),
  },
  methods: {
    // 获取数据列表
    getDataList() {
      this.dataListLoading = true
      this.searchForm.funderId = this.userInfo.organId
      queryByFunder(Object.assign({
        current: this.pageIndex,
        size: this.pageSize
      }, this.searchForm)).then(response => {
        this.dataList = response.data.data.records
        this.totalPage = response.data.data.total
      })
      this.dataListLoading = false
      console.log(this.dataList)
    },
    // 每页数
    sizeChangeHandle(val) {
      this.pageSize = val
      this.pageIndex = 1
      this.getDataList()
    },
    // 当前页
    currentChangeHandle(val) {
      this.pageIndex = val
      this.getDataList()
    },
    // 新增 / 修改
    addOrUpdateHandle(id, type) {
      this.addOrUpdateVisible = true
      this.$nextTick(() => {
        this.$refs.addOrUpdate.init(id, type)
      })
    },
    // 删除
    deleteHandle(id) {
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
      this.downBlobFile('/order/ordercontractinfo/export', this.searchForm, 'ordercontractinfo.xlsx')
    },
    //搜索
    searchDataList() {
      this.pageIndex = 1;
      this.getDataList();
    },
    resetForm() {
      this.$refs.searchForm.resetFields()
    },
    //下载文档
    async contractDownload(row) {
      if (row.id) {
        row.loading = true
      } else {
        this.buttonloading1 = true;
      }
      if (row.id) {
        await this.downBlobFilePostToIo('/order/ordercontractinfo/DownloadByContract', {id: row.id})
        row.loading = false
      }
    },
    async contractDownloadAll(row) {
      this.multiplySelect = [];
      if (this.selecteGroups.length == 0) {
        this.$message({
          type: "warning",
          message: "你还没有勾选任何文件呢!"
        });
        return;
      }
      let ids = this.selecteGroups.map((item) => item.id);    // 主要是这行代码实现

      const data = {
        ids: ids.join(","),  // 把数组以字符串拼接起来，用逗号隔开
      };
      await this.downBlobFilePostToIo('/order/ordercontractinfo/DownloadByContracts', data)
      this.buttonloading1 = false
    },


    checkboxT(row, index) {
      if (row.apDownloadType != "02" && row.tsDownloadType != "02") {
        return false  //不可勾选
      } else {
        return true  //可勾选
      }
    },
    selectChanges(selection) {
      this.selecteGroups = selection;
    },
    getDict() {

      getPTSelectDic({
        type: ''
      }).then(res => {
        const _data1 = res.data.data;
        this.organData = _data1;

      })

    },
    funderFormat(row, column) {
      let a2 = this.organData.find(item => item.organId == row.funderId)
      return a2 ? a2.name : ''
    },
    merchantFormat(row, column) {
      let a2 = this.organData.find(item => item.organId == row.merchantId)
      return a2 ? a2.name : ''
    },

  }
}
</script>
