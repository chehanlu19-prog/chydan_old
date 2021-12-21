<template>
  <div class="mod-config">
    <basic-container>
      <el-form :inline="true" :model="dataForm" @keyup.enter.native="getDataList()">
        <el-form-item>
          <el-button v-if="permissions.data_calccostrule_add" icon="el-icon-plus" type="primary" @click="addOrUpdateHandle()">新增</el-button>
          <el-button v-if="permissions.data_calccostrule_export" icon="el-icon-download" type="primary" plain @click="exportExcel()">导出</el-button>
        </el-form-item>
      </el-form>

      <div class="avue-crud">
        <el-table
                :data="dataList"
                border
                v-loading="dataListLoading">
                      <el-table-column
                    prop="ruleId"
                    header-align="center"
                    align="center"
                    label="规则编号">
            </el-table-column>
                      <el-table-column
                    prop="ruleName"
                    header-align="center"
                    align="center"
                    label="规则名称">
            </el-table-column>
                      <el-table-column
                    prop="blngSrcType"
                    header-align="center"
                    align="center"
                    label="所属源类型">
                        <template slot-scope="scope">
                          {{calblngSrcType(scope.row.blngSrcType)}}
                        </template>
            </el-table-column>
                      <el-table-column
                    prop="blngSrcId"
                    header-align="center"
                    align="center"
                    label="所属源">
                        <template slot-scope="scope">
                          {{calblngSrcId(scope.row.blngSrcId)}}
                        </template>
            </el-table-column>
                      <el-table-column
                    prop="blngGalleryNo"
                    header-align="center"
                    align="center"
                    label="所属通道">
                        <template slot-scope="scope">
                          {{calblngGalleryNo(scope.row.blngGalleryNo)}}
                        </template>
            </el-table-column>
                      <el-table-column
                    prop="type"
                    header-align="center"
                    align="center"
                    label="计费类型">
                        <template slot-scope="scope">
                          {{caltype(scope.row.type)}}
                        </template>
            </el-table-column>
                      <el-table-column
                    prop="category"
                    header-align="center"
                    align="center"
                    label="计费类目">
                        <template slot-scope="scope">
                          {{calcategory(scope.row.category)}}
                        </template>
            </el-table-column>
                      <el-table-column
                    prop="formula"
                    header-align="center"
                    align="center"
                    label="计费公式">
            </el-table-column>
            <el-table-column
              prop="payMethId"
              header-align="center"
              align="center"
              label="支付方式">
              <template slot-scope="scope">
                {{calpayMethId(scope.row.payMethId)}}
              </template>
            </el-table-column>
            <el-table-column
              prop="payChannel"
              header-align="center"
              align="center"
              label="支付产品类型">
              <template slot-scope="scope">
                {{calpayChannel(scope.row.payChannel)}}
              </template>
            </el-table-column>
                      <el-table-column
                    prop="status"
                    header-align="center"
                    align="center"
                    label="状态">
                        <template slot-scope="scope">
                          {{calstatus(scope.row.status)}}
                        </template>
            </el-table-column>
                      <!--<el-table-column
                    prop="deletedFlag"
                    header-align="center"
                    align="center"
                    label="删除标记">
            </el-table-column>-->
                      <el-table-column
                    prop="createdUserId"
                    header-align="center"
                    align="center"
                    label="创建人">
                        <template slot-scope="scope">
                          {{calcreatedUserId(scope.row.createdUserId)}}
                        </template>
            </el-table-column>
                      <el-table-column
                    prop="updatedUserId"
                    header-align="center"
                    align="center"
                    label="变更人">
                        <template slot-scope="scope">
                          {{calcreatedUserId(scope.row.updatedUserId)}}
                        </template>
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
                    label="更新时间">
            </el-table-column>
                    <el-table-column
                  header-align="center"
                  fixed="right"
                  width="140"
                  align="center"
                  label="操作">
            <template slot-scope="scope">
              <el-button v-if="permissions.data_calccostrule_edit" type="text" size="small" icon="el-icon-edit" @click="addOrUpdateHandle(scope.row.ruleId)">修改</el-button>
              <el-button v-if="permissions.data_calccostrule_del" type="text" size="small" icon="el-icon-delete" @click="deleteHandle(scope.row.ruleId)">删除</el-button>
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
      <table-form v-if="addOrUpdateVisible" :coreorganinfoList="coreorganinfoList" :CalctypeList="CalctypeList"
                  :CalccategoryList="CalccategoryList" :CalcstatusList="CalcstatusList" :paymethodList="paymethodList" :paychannelList="paychannelList" :coreacqgalleryinfoList="coreacqgalleryinfoList" ref="addOrUpdate" @refreshDataList="getDataList"></table-form>
    </basic-container>
  </div>
</template>

<script>
  import {fetchList, delObj,selectcoreorganinfo,selectUser,selectCalctype,selectCalccategory,selectCalcstatus,getcoreacqgalleryinfo,getpaymethodId,getpaychannel,getblngSrcType} from '@/api/calccostrule/calccostrule'
  import TableForm from './calccostrule-form'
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
        addOrUpdateVisible: false,
        userList:[],
        coreorganinfoList:[],
        CalctypeList:[],
        CalccategoryList:[],
        CalcstatusList:[],
        coreacqgalleryinfoList:[],
        paymethodList:[],
        paychannelList:[],
        BlngSrcTypeList:[]
      }
    },
    components: {
      TableForm
    },
    async created () {
      try {
        this.dataListLoading = true;
        await this.getShowColumn();
        await this.getDataList()
        this.dataListLoading = false;
      }catch (e) {
        this.dataListLoading = false;
      }
    },
    computed: {
      ...mapGetters(['permissions'])
    },
    methods: {
      calblngSrcType(blngSrcType){
        let obj = this.BlngSrcTypeList.find(item=>item.value==blngSrcType)
        if(obj){
          return obj.label
        }else{
          return blngSrcType
        }
      },
      calblngSrcId(blngSrcId){
        let obj = this.coreorganinfoList.find(item=>item.organId==blngSrcId)
        if(obj){
          return obj.name
        }else{
          return blngSrcId
        }
      },
      calblngGalleryNo(blngGalleryNo){
        let obj = this.coreacqgalleryinfoList.find(item=>item.galleryId==blngGalleryNo)
        if(obj){
          return obj.galleryName
        }else{
          return blngGalleryNo
        }
      },
      caltype(type){
        let obj = this.CalctypeList.find(item=>item.value==type)
        if(obj){
          return obj.label
        }else{
          return type
        }
      },
      calcategory(category){
        let obj = this.CalccategoryList.find(item=>item.value==category)
        if(obj){
          return obj.label
        }else{
          return category
        }
      },
      calpayMethId(payMethId){
        let obj = this.paymethodList.find(item=>item.payMethId==payMethId)
        if(obj){
          return obj.payMethName
        }else{
          return payMethId
        }
      },
      calpayChannel(payChannel){
        let obj = this.paychannelList.find(item=>item.value==payChannel)
        if(obj){
          return obj.label
        }else{
          return payChannel
        }
      },
      calstatus(status){
        let obj = this.CalcstatusList.find(item=>item.value==status)
        if(obj){
          return obj.label
        }else{
          return status
        }
      },
      calcreatedUserId(UserId){
        let obj = this.userList.find(item=>item.value==UserId)
        if(obj){
          return obj.label
        }else{
          return UserId
        }
      },
      async getShowColumn(){
        await this.getBlngSrcType();
        await this.getUser();
        await this.getcoreorganinfo();
        await this.getCalctype();
        await this.getCalccategory();
        await this.getCalcstatus();
        await this.getcoreacqgalleryinfo();
        await this.getPaymethod();
        await this.getpaychannel();
      },
      async getBlngSrcType(){
        this.dataListLoading = true;
        getblngSrcType().then(response => {
          this.BlngSrcTypeList = response.data.data
        })
      },
      async getPaymethod(){
        this.dataListLoading = true;
        getpaymethodId().then(response => {
          this.paymethodList = response.data.data
        })
      },
      async getpaychannel(){
        this.dataListLoading = true;
        let response =  await getpaychannel()
        this.paychannelList = response.data.data
      },
      async getUser () {
        this.dataListLoading = true;
        selectUser().then(response => {
          this.userList = response.data.data
        })
      },
      async getCalctype () {
        this.dataListLoading = true;
        selectCalctype().then(response => {
          this.CalctypeList = response.data.data
        })
      },
      async getCalccategory () {
        this.dataListLoading = true;
        selectCalccategory().then(response => {
          this.CalccategoryList = response.data.data
        })
      },
      async getCalcstatus () {
        this.dataListLoading = true;
        selectCalcstatus().then(response => {
          this.CalcstatusList = response.data.data
        })
      },
      async getcoreacqgalleryinfo () {
        this.dataListLoading = true;
        getcoreacqgalleryinfo().then(response => {
          this.coreacqgalleryinfoList = response.data.data
        })
      },
      // 获取所属源
      async getcoreorganinfo () {
        this.dataListLoading = true;
        selectcoreorganinfo().then(response => {
          this.coreorganinfoList = response.data.data
        })
      },
      // 获取数据列表
      getDataList () {
        this.dataListLoading = true;
        fetchList(Object.assign({
          current: this.pageIndex,
          size: this.pageSize
        })).then(response => {
          this.dataListLoading = false;
          this.dataList = response.data.data.records
          this.totalPage = response.data.data.total
        })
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
        this.downBlobFile('/calc/calccostrule/export', this.searchForm,'calccostrule.xlsx')
      }
    }
  }
</script>
