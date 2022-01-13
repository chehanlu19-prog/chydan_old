<template>
  <div class="mod-config">
    <basic-container>
      <el-form :inline="true" ref="searchForm" :model="searchForm" class="demo-form-inline" label-width="80px">
        <el-form-item label="机构编号:" prop="organId">
          <el-input v-model="searchForm.organId" placeholder="请输入机构编号"></el-input>
        </el-form-item>
        <el-form-item label="业务日期:" prop="bizDate">
          <el-date-picker
            v-model="searchForm.bizDate"
            type="date"
            placeholder="选择日期" value-format="yyyyMMdd">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="状态:" prop="status">
          <el-select v-model="searchForm.status" placeholder="请选择状态">
            <el-option value="0" label="受理"></el-option>
            <el-option value="1" label="成功"></el-option>
            <el-option value="2" label="失败"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="el-icon-search" @click="searchDataList">搜索</el-button>
          <el-button @click="resetForm" icon="el-icon-delete">清空</el-button>
        </el-form-item>
      </el-form>

      <el-form :inline="true" :model="dataForm" @keyup.enter.native="getDataList()">
        <el-form-item>
<!--          <el-button v-if="permissions.core_corebizfile_add" icon="el-icon-plus" type="primary" @click="addOrUpdateHandle()">新增</el-button>-->
<!--          <el-button v-if="permissions.core_corebizfile_export" icon="el-icon-download" type="primary" plain @click="exportExcel()">导出</el-button>-->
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
                      <el-table-column
                    prop="organId"
                    header-align="center"
                    align="center"
                    label="机构编号">
            </el-table-column>
                      <el-table-column
                    prop="bizDate"
                    header-align="center"
                    align="center"
                    label="业务日期" width="90">
                        <template slot-scope="scope">
                          <span>{{formatDate(scope.row.bizDate)}}</span>
                        </template>
            </el-table-column>
                      <el-table-column
                    prop="bizType"
                    header-align="center"
                    align="center"
                    label="业务类型">
                        <template slot-scope="scope">
                          <span>{{scope.row.bizType=='01'?'门店导入':''}}</span>
                        </template>
            </el-table-column>
                      <el-table-column
                    prop="bucketName"
                    header-align="center"
                    align="center"
                    label="桶名称">
            </el-table-column>
                      <el-table-column
                    prop="bizFile"
                    header-align="center"
                    align="center"
                    label="业务文件">
            </el-table-column>
                      <el-table-column
                    prop="resultFile"
                    header-align="center"
                    align="center"
                    label="结果文件">
            </el-table-column>
                      <el-table-column
                    prop="totalCnt"
                    header-align="center"
                    align="center"
                    label="总笔数">
            </el-table-column>
                      <el-table-column
                    prop="handleCnt"
                    header-align="center"
                    align="center"
                    width="90"
                    label="已处理笔数">
            </el-table-column>
                      <el-table-column
                    prop="status"
                    header-align="center"
                    align="center"
                    label="状态">
                        <template slot-scope="scope">
                          <span>{{scope.row.status=='0'?'受理':scope.row.status=='1'?'成功':'失败'}}</span>
                        </template>
            </el-table-column>
                   <!--   <el-table-column
                    prop="deletedFlag"
                    header-align="center"
                    align="center"
                    label="删除标记：0-正常 1-删除">
            </el-table-column>-->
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
                  align="center"
                  label="操作">
            <template slot-scope="scope">
<!--              <el-button v-if="permissions.core_corebizfile_edit" type="text" size="small" icon="el-icon-edit" @click="addOrUpdateHandle(scope.row.id)">修改</el-button>-->
<!--              <el-button v-if="permissions.core_corebizfile_del" type="text" size="small" icon="el-icon-delete" @click="deleteHandle(scope.row.id)">删除</el-button>-->
              <el-button type="text" size="small" icon="el-icon-download" @click="download(scope.row, scope.index)">下载</el-button>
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
  import {fetchList, delObj} from '@/api/core/corebizfile'
  import TableForm from './corebizfile-form'
  import {mapGetters} from 'vuex'
  export default {
    data () {
      return {
        dataForm: {
          key: ''
        },
        searchForm: {
          organId:undefined,
          bizDate:undefined,
          status:undefined
        },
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
      //20220113->2022-01-13
      formatDate(date){
        return ''+date.substring(0,4)+'-'+date.substring(4,6)+'-'+date.substring(6,8)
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
        this.dataListLoading = true
        fetchList(Object.assign({
          current: this.pageIndex,
          size: this.pageSize
        },this.searchForm)).then(response => {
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
        this.downBlobFile('/core/corebizfile/export', this.searchForm,'corebizfile.xlsx')
      },
      download: function(row, index) {
        this.downBlobFile(
          "/core/corebizfile/" + row.bucketName + "/" + row.resultFile,
          this.searchForm,
          row.resultFile
        );
      },
    }
  }
</script>
