<template>
  <div class="reconflow">
    <basic-container>
      <avue-crud ref="crud"
        :page.sync="page"
        :data="tableData"
        :table-loading="tableLoading"
        :option="tableOption"
        @on-load="getList"
        @search-change="searchChange"
        @refresh-change="refreshChange"
        @size-change="sizeChange"
        @current-change="currentChange">
        <template slot="processNode2" slot-scope="scope">
            <div>
              <el-button v-if="scope.row.processStatus==='03'&&(scope.row.processNode==='02'||scope.row.processNode==='03')" type="text" @click="handleProcessNode(scope.row)">{{processStatusDicData[scope.row.processNode]}}</el-button>
              <span v-else>{{processStatusDicData[scope.row.processNode]}}</span>
            </div>
        </template>
      </avue-crud>
    </basic-container>
  </div>
</template>

<script>
  import {fetchList} from '@/api/recon/reconflow'
  import {tableOption} from '@/const/crud/recon/reconflow'

  export default {
    name: 'RecondownloadList',
    data() {
      return {
        searchForm: {
            reconStartDate:'',
            reconEndDate:''
        },
        tableData: [],
        page: {
          total: 0, // 总页数
          currentPage: 1, // 当前页数
          pageSize: 20 // 每页显示多少条
        },
        tableLoading: false,
        tableOption: tableOption,
        processNodeDicData:{
          '01':'数据同步',
          '02':'通道对账',
          '03':'订单对账',
          '04':'账务统计',
          '05':'机构对账单生成',
          '06':'商户资金结算',
        },
        processStatusDicData:{
          '01':'执行中',
          '02':'执行成功',
          '03':'执行失败',
          '04':'存在异常'
        }
      }
    },
    mounted(){
    },
    methods: {
      handleProcessNode(row){
        const path = row.processNode === '02' ? '/error/channelrecon/index':'/error/billrecon/index'
        console.log(row.processId)
        this.$router.push({
          path,
          query:{
            processId:row.processId
          }
        })
      },
      getList(page, params) {
          console.log(params)
          this.tableLoading = true
          if(params){
              this.searchForm.reconStartDate = params.reconDateArr?params.reconDateArr[0].replace(/-/g,''):''
              this.searchForm.reconEndDate = params.reconDateArr?params.reconDateArr[1].replace(/-/g,''):''
          }
          fetchList(Object.assign({
              current: page.currentPage,
              size: page.pageSize
          }, params, this.searchForm )).then(response => {
              response.data.data.records.forEach(item => {
                item.processNode2 = item.processNode
                item.processStatus2 = item.processStatus
              })
              this.tableData = response.data.data.records
              this.page.total = response.data.data.total
              this.tableLoading = false
          }).catch(() => {
              this.tableLoading=false
          })
      },
      sizeChange(pageSize){
          this.page.pageSize = pageSize
      },
      currentChange(current){
          this.page.currentPage = current
      },
      searchChange(form, done) {
          console.log(form)
          // this.searchForm = form
          this.page.currentPage = 1
          this.getList(this.page, form)
          done()
      },
      refreshChange() {
          this.searchForm = {
              reconStartDate:'',
              reconEndDate:''
          }
          this.getList(this.page)
      }
    }
  }
</script>
