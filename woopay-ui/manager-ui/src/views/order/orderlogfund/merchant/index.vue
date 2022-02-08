<template>
  <div class="mod-config">
    <basic-container>
      <el-form :inline="true" label-width="100px" :model="dataForm" @keyup.enter.native="getDataList()" ref="dataForm">
        <el-form-item label="操作类型" prop="actionType">
          <el-select v-model="dataForm.actionType">
            <el-option value="0" label="充值">
            </el-option>
            <el-option value="1" label="提现">
            </el-option>
          </el-select>

        </el-form-item>

        <el-form-item label="订单状态" prop="orderStatus">
          <el-select v-model="dataForm.orderStatus">
            <el-option value="0" label="已下单">
            </el-option>
            <el-option value="1" label="通道处理中">
            </el-option>
            <el-option value="2" label="通道处理完成">
            </el-option>
            <el-option value="3" label="账户处理中">
            </el-option>
            <el-option value="4" label="已完成">
            </el-option>
            <el-option value="5" label="已关闭">
            </el-option>
            <el-option value="6" label="已失败">
            </el-option>
          </el-select>
        </el-form-item>

        <el-form-item label="请求日期" prop="requestDate">
          <el-date-picker value-format="yyyyMMdd" format="yyyy-MM-dd" style="width: 205px;" start-placeholder="开始日期" end-placeholder="结束日期" align="right"
                          v-model="requestDate" type="daterange" @change="changeDate">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="金额" prop="actionAmt">
          <el-row type="flex">
            <el-input v-model="dataForm.startAmt" style="width:95px"></el-input>
            <span style="margin: 0 5px">-</span>
            <el-input v-model="dataForm.endAmt" style="width:95px"> </el-input>
          </el-row>

        </el-form-item>

        <el-form-item label="操作人" prop="operatorName">
          <el-input v-model="dataForm.operatorName" style="width: 205px"></el-input>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" icon="el-icon-search" @click="getDataList">查询</el-button>
          <el-button @click="resetForm" icon="el-icon-delete">清空</el-button>
        </el-form-item>

        <el-row>
          <el-form-item>
            <el-button class="filter-item" type="primary" size="small" icon="el-icon-refresh-left" @click="getDataList">
              刷新
            </el-button>

            <el-button v-if="permissions.data_orderlogfund_export" icon="el-icon-download" type="primary" plain
              @click="exportExcel()">导出</el-button>
          </el-form-item>
        </el-row>
      </el-form>

      <div class="avue-crud">
        <el-table :data="dataList" border v-loading="dataListLoading">
          <el-table-column type="index" header-align="center" align="center" label="序号">
          </el-table-column>
          <el-table-column prop="createdTime" header-align="center" align="center" label="操作日期">
          </el-table-column>
          <el-table-column prop="operatorName" header-align="center" align="center" label="操作人">
          </el-table-column>
          <el-table-column prop="actionType" header-align="center" align="center" label="操作类型">
            <template slot-scope="scope">
              {{scope.row.actionType==0?'充值':scope.row.actionType==1?'提现':'未知'}}
            </template>
          </el-table-column>
          <el-table-column prop="actionAmt" header-align="center" align="center" label="操作金额">
          </el-table-column>
          <el-table-column prop="orderStatus" header-align="center" align="center" label="订单状态">
            <template slot-scope="scope">
              {{scope.row.orderStatus==0?'已下单':scope.row.orderStatus==1?'通道处理中':scope.row.orderStatus==2?'通道处理完成':scope.row.orderStatus==3?'账户处理中':scope.row.orderStatus==4?'已完成':scope.row.orderStatus==5?'已关闭':scope.row.orderStatus==6?'已失败':'未知'}}
            </template>
          </el-table-column>
        </el-table>
      </div>

      <div class="avue-crud__pagination">
        <el-pagination @size-change="sizeChangeHandle" @current-change="currentChangeHandle" :current-page="pageIndex"
          :page-sizes="[10, 20, 50, 100]" :page-size="pageSize" :total="totalPage" background
          layout="total, sizes, prev, pager, next, jumper">
        </el-pagination>
      </div>
    </basic-container>
  </div>
</template>

<script>
  import {
    fetchListM,
    delObj
  } from '@/api/order/orderlogfund'

  import {
    mapGetters
  } from 'vuex'
  import {
    remote,
  } from '@/api/admin/dict'
  import {
    getPTSelectDic
  } from '@/api/core/coreorganinfo'
  export default {
    data() {
      return {
        dataForm: {
          actionType: undefined,
          operatorName:undefined,
          orderStatus: undefined,
          startAmt:undefined,
          endAmt:undefined
        },
        searchForm: {},
        dataList: [],
        pageIndex: 1,
        pageSize: 10,
        totalPage: 0,
        dataListLoading: false,
        addOrUpdateVisible: false,
        blngSrcTpData: [],
        acctNoData: [],
        requestDate:undefined
      }
    },
    created() {
      this.getDataList()
      this.getDict();
    },
    computed: {
      ...mapGetters(['permissions'])
    },
    methods: {
      changeDate(val){
        this.dataForm.startDate = val[0];
        this.dataForm.endDate = val[1]
      },
      blngSrcTpFormat(row, column) {
        let a = this.blngSrcTpData.find(item => item.value == row.blngSrcTp)
        return a ? a.label : ''
      },
      acctNoFormat(row, column) {
        let a2 = this.acctNoData.find(item => item.organId == row.blngSrcId)
        return a2 ? a2.name : ''
      },
      getDict() {
        remote('core_organ_type').then(response => {
          const code = response.data.code
          if (code === 0) {
            const _data = response.data.data
            this.blngSrcTpData = _data
          }
        })
        getPTSelectDic({
          type: ''
        }).then(res => {
          const _data1 = res.data.data;
          this.acctNoData = _data1;

        })
      },
      resetForm() {
        this.$refs.dataForm.resetFields();
        this.dataForm.startDate = undefined;
        this.dataForm.endDate = undefined;
        this.requestDate=undefined;
        this.dataForm.startAmt = undefined;
        this.dataForm.endAmt = undefined;
        this.getDataList();
      },
      // 获取数据列表
      getDataList() {
        this.dataListLoading = true
        fetchListM(Object.assign({
          current: this.pageIndex,
          size: this.pageSize,
        }, this.dataForm)).then(response => {
          this.dataListLoading = false
          this.dataList = response.data.data.records
          this.totalPage = response.data.data.total
        })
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
      addOrUpdateHandle(id) {
        this.addOrUpdateVisible = true
        this.$nextTick(() => {
          this.$refs.addOrUpdate.init(id)
        })
      },
      // 删除
      deleteHandle(id) {
        this.$confirm('是否确认删除ID为' + id, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(function() {
          return delObj(id)
        }).then(data => {
          this.$message.success('删除成功')
          this.getDataList()
        })
      },
      //  导出excel
      exportExcel() {
        this.downBlobFile('/order/orderlogfund/export', this.searchForm, 'orderlogfund.xlsx')
      }
    }
  }
</script>
