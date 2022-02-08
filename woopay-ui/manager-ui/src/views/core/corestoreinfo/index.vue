<template>
  <div class="mod-config">
    <basic-container>
      <el-form :inline="true" ref="searchForm" :model="searchForm" class="demo-form-inline" label-width="80px">
        <el-form-item label="门店编号:" prop="storeId">
          <el-input v-model="searchForm.storeId" placeholder="请输入门店编号"></el-input>
        </el-form-item>
        <el-form-item label="门店名称:" prop="storeName">
          <el-input v-model="searchForm.storeName" placeholder="请输入门店名称"></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="el-icon-search" @click="searchDataList">搜索</el-button>
          <el-button @click="resetForm" icon="el-icon-delete">清空</el-button>
        </el-form-item>
      </el-form>

      <el-form :inline="true" :model="dataForm" @keyup.enter.native="getDataList()">
        <el-form-item>
          <el-button v-if="permissions.core_corestoreinfo_add" icon="el-icon-plus" type="primary" @click="addOrUpdateHandle()">新增</el-button>
          <el-button v-if="permissions.core_corestoreinfo_export" icon="el-icon-download" type="primary" plain @click="exportExcel()">导入模版下载</el-button>
          <el-button
            class="filter-item"
            plain
            type="primary"
            size="small"
            icon="el-icon-upload"
            @click="excelimport"
          >导入门店
          </el-button>
          <el-button v-if="permissions.core_staticcode_gene" icon="el-icon-menu"  @click="codeGeneAll('')"  :loading="buttonloading">一键生成收款码</el-button>
          <el-button v-if="permissions.core_staticcode_download" icon="el-icon-download"  @click="codeDownloadAll('')" :loading="buttonloading1">一键导出收款码</el-button>
        </el-form-item>
      </el-form>

      <div class="avue-crud">
        <el-table
                :data="dataList"
                border
                v-loading="dataListLoading">
                      <el-table-column
                        type="index" width="50" label="序号" align="center">
            </el-table-column>
                    <!--   <el-table-column
                    prop="organId"
                    header-align="center"
                    align="center"
                    label="机构编号">
            </el-table-column>-->
                      <el-table-column
                    prop="deptName"
                    header-align="center"
                    align="center"
                    label="部门">
            </el-table-column>
                      <el-table-column
                    prop="storeId"
                    header-align="center"
                    align="center"
                    label="门店编号">
            </el-table-column>
                      <el-table-column
                    prop="storeName"
                    header-align="center"
                    align="center"
                    label="门店名称">
            </el-table-column>
            <el-table-column
              prop="updatedTime"
              header-align="center"
              align="center" width="140"
              label="最近操作时间">
            </el-table-column>
            <el-table-column
              prop="staticCodeFlag"
              header-align="center"
              align="center"
              label="是否已生成收款码">
              <template slot-scope="scope">
                <span>{{scope.row.staticCodeFlag=='1'?'是':'否'}}</span>
              </template>
            </el-table-column>
            <!--<el-table-column
              prop="contactPerson"
              header-align="center"
              align="center"
              label="门店联系人">
            </el-table-column>
            <el-table-column
              prop="contactPersonPhone"
              header-align="center"
              align="center"
              label="门店联系人手机号">
            </el-table-column>
            <el-table-column
              prop="storePhone"
              header-align="center"
              align="center"
              label="门店电话">
            </el-table-column>
                      <el-table-column
                    prop="storeAddr"
                    header-align="center"
                    align="center"
                    label="门店地址">
            </el-table-column>-->

                      <el-table-column
                    prop="status"
                    header-align="center"
                    align="center"
                    label="状态">
                        <template slot-scope="scope">
                          <span>{{scope.row.status=='00'?'正常':'关闭'}}</span>
                        </template>
            </el-table-column>
                      <!--<el-table-column
                    prop="deletedFlag"
                    header-align="center"
                    align="center"
                    label="删除标记：0 正常 1 删除">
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
            </el-table-column>-->
                    <el-table-column
                  header-align="center"
                  align="center"
                  label="操作" width="200">
            <template slot-scope="scope">
              <el-button type="text" size="small" icon="el-icon-view" @click="addOrUpdateHandle(scope.row.id,'view')">详情
              </el-button>
              <el-button v-if="permissions.core_corestoreinfo_edit" type="text" size="small" icon="el-icon-edit" @click="addOrUpdateHandle(scope.row.id)">修改</el-button>
              <el-button v-if="permissions.core_corestoreinfo_del" type="text" size="small" icon="el-icon-delete" @click="deleteHandle(scope.row.id)">删除</el-button>
              <div>
                <el-button  v-if="permissions.core_staticcode_gene && scope.row.staticCodeFlag!='1'"  @click="codeGeneAll(scope.row)" type="text" size="small" icon="el-icon-menu" :loading="scope.row.loading">生成收款码</el-button>
                <el-button  v-if="permissions.core_staticcode_regenerate && scope.row.staticCodeFlag=='1'"  @click="codeRegene(scope.row)" type="text" size="small" icon="el-icon-refresh" :loading="scope.row.loading">重新生成收款码</el-button>
                <el-button v-if="permissions.core_staticcode_download && scope.row.staticCodeFlag=='1'" @click="codeDownloadAll(scope.row)" type="text" size="small" icon="el-icon-download" :loading="scope.row.loading">导出收款码</el-button>
              </div>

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
      <excel-upload-core
        ref="excelUpload"
        title="门店信息导入"
        url="/core/corestoreinfo/upload"
      ></excel-upload-core>
    </basic-container>
  </div>
</template>

<script>
  import {fetchList, delObj,codeDownload,codeGene,codeRegene,codeGeneQuery} from '@/api/core/corestoreinfo'
  import TableForm from './corestoreinfo-form'
  import {mapGetters} from 'vuex'
  import ExcelUploadCore from "@/components/upload/excelCore";
  export default {
    data () {
      return {
        dataForm: {
          key: ''
        },
        searchForm: {
          storeId:undefined,
          storeName:undefined
        },
        dataList: [],
        pageIndex: 1,
        pageSize: 10,
        totalPage: 0,
        dataListLoading: false,
        addOrUpdateVisible: false,
        blngSrcIdList:[],
        buttonloading:false,
        buttonloading1:false,
      }
    },
    components: {
      TableForm,
      ExcelUploadCore
    },
    created () {
      this.getDataList()
    },
    computed: {
      ...mapGetters(['permissions'])
    },
    methods: {
      codeGeneAll(row){
        if(row.storeId){
          row.loading = true
        }else{
          this.buttonloading = true;
        }
        codeGene({
          storeId:row.storeId
        }).then(response => {
          if(row.storeId){
            row.loading = false
          }else{
            this.buttonloading = false;
          }
          this.$confirm('您可以继续导出收款码', '生成收款码成功', {
            confirmButtonText: '确定',
            type: 'success',
            showCancelButton:false,
            center: false
          }).then(() => {
            this.getDataList();
          }).catch(() => {
            this.getDataList();
          });
        })
        .catch(()=>{
          if(row.storeId){
            row.loading = false
          }else{
            this.buttonloading = false;
          }
        })
      },
      async codeDownloadAll(row){
        if(row.storeId){
          row.loading = true
        }else{
          this.buttonloading1 = true;
        }
        if(row.storeId){
          await this.downBlobFilePost('/core/corecodeinfo/download',{storeId:row.storeId})
          row.loading = false
        }else{//批量
          codeGeneQuery({}).then(async res => {
            if(res.data.data.flag=='true'){
              await this.downBlobFilePost('/core/corecodeinfo/download',{storeId:''})
              this.buttonloading1 = false
            }else{
              this.$confirm(`尚有${res.data.data.notGenerateNum}家门店未生成收款码，您确定要继续导出嘛？`, '提示', {
                confirmButtonText: '确定',
                type: 'warning',
                cancelButtonText: '取消',
              }).then(async () => {
                await this.downBlobFilePost('/core/corecodeinfo/download',{storeId:''})
                this.buttonloading1 = false
              }).catch(()=>{
                this.buttonloading1 = false
              })
            }
          }).catch(()=>{
            this.buttonloading1 = false
          })
        }
      },
      codeRegene(row){
        row.loading = true
        codeRegene({
          storeId:row.storeId
        }).then(response => {
          row.loading = false;
          this.$confirm('您可以继续导出收款码', '重新生成收款码成功', {
            confirmButtonText: '确定',
            type: 'success',
            showCancelButton:false,
            center: false
          }).then(() => {
            this.getDataList();
          })
            .catch(() => {
              this.getDataList();
            });
        })
          .catch(()=>{
            row.loading = false;
        })
      },
      searchDataList(){
        this.pageIndex=1;
        this.getDataList();
      },
      resetForm(){
        this.$refs.searchForm.resetFields()
      },
      // 获取数据列表
      getDataList () {
        this.buttonloading = false;
        this.buttonloading1 = false;
        this.dataListLoading = true
        fetchList(Object.assign({
          current: this.pageIndex,
          size: this.pageSize
        },this.searchForm)).then(response => {
          this.dataListLoading = false
          this.dataList = response.data.data.records;
          this.dataList.map(item => {
            //添加属性，设置默认值
            this.$set(item, 'loading', false)
            return item
          })
          this.totalPage = response.data.data.total
        })
        .catch(()=>{
          this.dataListLoading = false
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
      addOrUpdateHandle (id,type) {
        this.addOrUpdateVisible = true
        this.$nextTick(() => {
          this.$refs.addOrUpdate.init(id,type)
        })
      },
      // 删除
      deleteHandle (id) {
        this.$confirm('是否确认删除？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(function () {
          return delObj(id)
        }).then(res => {
          if(res.data.data.code == 0){
            this.$message.success(res.data.data.data)
            this.getDataList()
          }else {
            this.$message.error(res.data.data.msg)
          }
        })
      },
      //  导出excel
      exportExcel() {
        this.downBlobFile('/core/corestoreinfo/exportTemplate',this.searchForm,'门店导入模版.xlsx')
      },
      excelimport(){
        this.$refs.excelUpload.show()
      }
    }
  }
</script>
