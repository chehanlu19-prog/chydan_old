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
        <template slot="organIdSearch" >
          <span class="organIdSearch-label" v-show="this.userInfo.organType=='P'">机构编号:</span>
          <el-select
            v-show="this.userInfo.organType=='P'"
            v-model="searchForm.organId"
            filterable
            remote
            reserve-keyword
            placeholder="请输入 机构编号"
            :remote-method="remoteMethod"
            :loading="organIdListLoading">
            <el-option
              v-for="item in organIdList"
              :key="item.organId"
              :label="item.name"
              :value="item.organId">
            </el-option>
          </el-select>
        </template>
        <template slot-scope="scope" slot="menu">
          <el-button type="text" size="small" @click="showDetail(scope.row)">详情</el-button>
        </template>
        <template slot="merchantId" slot-scope="scope" >
          {{scope.row.merchantId || scope.row.funderId}}
        </template>
        <template slot="merchantName" slot-scope="scope" >
          {{scope.row.merchantName || scope.row.funderName}}
        </template>
      </avue-crud>
    </basic-container>
    <Detail ref="detail"  @getList="getList"></Detail>
  </div>
</template>

<script>
  import { mapState } from "vuex";
  import {fetchList, queryList} from '@/api/error/billrecon'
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
            processId:'',
            organId:''
        },
        tableData: [],
        page: {
          total: 0, // 总页数
          currentPage: 1, // 当前页数
          pageSize: 20 // 每页显示多少条
        },
        tableLoading: false,
        organIdListLoading: false,
        tableOption: tableOption,
        organIdList:[]
      }
    },
    created(){
      if(this.$route.query.processId){
        this.searchForm.processId = this.$route.query.processId
      }
    },
    computed: {
        ...mapState({
          // this.userInfo.organType
          userInfo: (state) => state.user.userInfo,
        }),
      },
    mounted(){
    },
    methods: {
      remoteMethod(name){
        if(name){
          this.organIdListLoading = true
          queryList({
              input:name,
              type:'M'
          }).then(response => {
              this.organIdList = response.data.data
              this.organIdListLoading = false
          }).catch(() => {
              this.organIdListLoading=false
          })
        }else{
          this.organIdList = []
          this.organIdListLoading=false
        }
      },
      showDetail(row){
        this.$refs.detail.open(row)
      },
      getList(page, params) {
        if(!page){
            page = this.page
          }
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
                const billDateArr = item.billDate.split('')
                billDateArr.splice(4,0,'-')
                billDateArr.splice(7,0,'-')
                item.billDate = billDateArr.join('')
              })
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
              reconStatus: '03',
              processId:'',
              organId:''
          }
          this.getList(this.page)
      }
    }
  }
</script>
<style lang="scss" scoped>
.organIdSearch-label{
  position: absolute;
  left: -70px;
  color: #606266;
}
</style>
