<template>
  <div class="billrecon">
    <basic-container>
      <avue-crud ref="crud"
        :page.sync="page"
        :data="tableData"
        :table-loading="tableLoading"
        :option="tableOption"
        @on-load="getList"
        @search-change="searchChange"
        @search-reset="refreshChange"
        @refresh-change="refreshChange"
        @size-change="sizeChange"
        @current-change="currentChange">
        <template slot="processIdSearch">
          <el-input v-model="searchForm.processId" placeholder="请输入 流程编号"></el-input>
        </template>
        <template slot-scope="scope" slot="menu">
          <el-button type="text" size="small" @click="showDetail(scope.row)">详情</el-button>
        </template>
        <!-- <template slot="reconDate" slot-scope="scope" >
          {{changeDate(scope.row.reconDate)}}
        </template> -->
      </avue-crud>
    </basic-container>
    <Detail ref="detail"></Detail>
  </div>
</template>

<script>
// TODO 机构字段添加
  import {fetchList} from '@/api/error/billrecon'
  import {tableOption} from '@/const/crud/error/billrecon'
  import Detail from './components/detail.vue'
  export default {
    components:{Detail},
    data() {
      return {
        searchForm: {
            reconStartDate:'',
            reconEndDate:'',
            reconStatus: '03',
            processId:''
        },
        tableData: [],
        page: {
          total: 0, // 总页数
          currentPage: 1, // 当前页数
          pageSize: 20 // 每页显示多少条
        },
        tableLoading: false,
        tableOption: tableOption
      }
    },
    created(){
      if(this.$route.query.processId){
        this.searchForm.processId = this.$route.query.processId
      }
    },
    mounted(){
    },
    methods: {
      showDetail(row){
        this.$refs.detail.open(row)
      },
      getList(page, params) {
          this.tableLoading = true
          if(params){
              this.searchForm.reconStartDate = params.reconDateArr?params.reconDateArr[0].replace(/-/g,''):''
              this.searchForm.reconEndDate = params.reconDateArr?params.reconDateArr[1].replace(/-/g,''):''
          }
          fetchList(Object.assign({
              current: page.currentPage,
              size: page.pageSize
          }, params, this.searchForm )).then(response => {
              this.tableData = response.data.data.records
              this.page.total = response.data.data.total
              this.tableLoading = false
          }).catch(() => {
              this.tableLoading=false
          })
      },
      changeDate(val){
        const arr = val.split('')
        arr.splice(4,0,'-')
        arr.splice(7,0,'-')
        return arr.join('')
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
              reconEndDate:'',
              reconStatus: '02',
              processId:''
          }
          this.getList(this.page)
      }
    }
  }
</script>
