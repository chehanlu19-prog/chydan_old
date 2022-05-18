<template>
    <div class="execution">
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
                <template slot="fileTypeSearch">
                    <el-radio-group v-model="searchForm.fileType" @change="changeType">
                        <el-radio label="01">日账单</el-radio>
                        <el-radio label="02">月账单</el-radio>
                    </el-radio-group>
                </template>
                <template slot="billDateArrSearch">
                    <el-date-picker
                        v-show="searchForm.fileType==='01'"
                        v-model="searchForm.billDateArr"
                        type="daterange"
                        format='yyyy-MM-dd'
                        value-format='yyyy-MM-dd'
                        range-separator="-"
                        start-placeholder="开始日期"
                        end-placeholder="结束日期">
                    </el-date-picker>
                    <el-date-picker
                        v-show="searchForm.fileType==='02'"
                        v-model="searchForm.billDateArr"
                        type="monthrange"
                        format='yyyy-MM'
                        value-format='yyyy-MM'
                        range-separator="-"
                        start-placeholder="开始月份"
                        end-placeholder="结束月份">
                    </el-date-picker>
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
                    <el-button type="text" size="small" @click="downloadBill(scope.row)">账单下载</el-button>
                </template>
                <template slot="billDate" slot-scope="scope" >
                    {{changeDate(scope.row)}}
                </template>
                <template slot="refundAmt" slot-scope="scope" >
                    {{scope.row.refundAmt | changePrice}}
                </template>
                <template slot="payCnt" slot-scope="scope" >
                    {{scope.row.payCnt || 0}}笔
                </template>
                <template slot="refundCnt" slot-scope="scope" >
                    {{scope.row.refundCnt || 0}}笔
                </template>
                <template slot="mktCnt" slot-scope="scope" >
                    {{scope.row.mktCnt || 0}}笔
                </template>
                <template slot="mktAmt" slot-scope="scope" >
                    {{(scope.row.mktAmt || 0) | changePrice}}
                </template>
                <template slot="actualAmt" slot-scope="scope" >
                    {{(scope.row.actualAmt || 0) | changePrice}}
                </template>
            </avue-crud>
        </basic-container>
    </div>
</template>

<script>
    import { mapState } from "vuex";
    import {fetchList} from '@/api/recon/recondownload'
    import {queryList} from '@/api/error/billrecon'
    import {tableOption} from '@/const/crud/recon/recondownload'
    import {changePrice} from '@/filters/index'
    export default {
        name: 'RecondownloadList',
        data() {
            return {
                searchForm: {
                    fileType:'01',
                    billDateArr:[],
                    billStartDate:'',
                    billEndDate:'',
                    organId:'',
                    queryFlag: '02'
                },
                tableData: [],
                page: {
                    total: 0, // 总页数
                    currentPage: 1, // 当前页数
                    pageSize: 20 // 每页显示多少条
                },
                tableLoading: false,
                tableOption: tableOption,
                tempUrl:'/recon/reconciliation/checkAcctFile/downLoad',
                organIdListLoading: false,
                organIdList:[]
            }
        },
        computed: {
            ...mapState({
            // this.userInfo.organType
            userInfo: (state) => state.user.userInfo,
            }),
        },
        filters:{
            changePrice(key){
                return changePrice(key)
            }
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
            changeDate(row){
                console.info(row)
                let val = row.billDate
                const arr = val.split('')
                arr.splice(4,0,'-')
                if(row.fileType==='02'){
                    return arr.join('').substr(0,7)
                }
                arr.splice(7,0,'-')
                return arr.join('')
            },
            changeType(){
                // this.searchForm.billDateArr = []
                this.searchForm = {
                    fileType:this.searchForm.fileType,
                    billStartDate:'',
                    billEndDate:'',
                    billDateArr:[],
                    organId:'',
                    queryFlag: '02'
                }
            },
            getList(page, params) {
                this.tableLoading = true
                if(this.searchForm.billDateArr.length){
                    this.searchForm.billStartDate = this.searchForm.billDateArr?this.searchForm.billDateArr[0].replace(/-/g,''):''
                    this.searchForm.billEndDate = this.searchForm.billDateArr?this.searchForm.billDateArr[1].replace(/-/g,''):''
                    if(this.searchForm.fileType==='02'){
                        this.searchForm.billStartDate=this.searchForm.billStartDate
                        this.searchForm.billEndDate=this.searchForm.billEndDate
                    }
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
                    fileType:this.searchForm.fileType,
                    billStartDate:'',
                    billEndDate:'',
                    billDateArr:[],
                    organId:'',
                    queryFlag: '02'
                }
                this.getList(this.page)
            },
            downloadBill(row){
              this.downBlobFile(this.tempUrl+'/'+row.billFileName, {}, row.billFileName);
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
