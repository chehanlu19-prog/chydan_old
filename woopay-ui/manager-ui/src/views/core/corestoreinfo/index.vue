<template>
  <div class="mod-config">
    <basic-container>
      <el-form :inline="true" :model="dataForm" @keyup.enter.native="getDataList()">
        <el-form-item>
          <el-button v-if="permissions.core_corestoreinfo_add" icon="el-icon-plus" type="primary" @click="addOrUpdateHandle()">新增</el-button>
          <el-button v-if="permissions.core_corestoreinfo_export" icon="el-icon-download" type="primary" plain @click="exportExcel()">导出</el-button>
          <el-button
            class="filter-item"
            plain
            type="primary"
            size="small"
            icon="el-icon-upload"
            @click="excelimport"
          >导入
          </el-button>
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
                    label="编号">
            </el-table-column>
                      <el-table-column
                    prop="organId"
                    header-align="center"
                    align="center"
                    label="机构编号">
            </el-table-column>
                      <el-table-column
                    prop="deptId"
                    header-align="center"
                    align="center"
                    label="部门编号">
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
                    prop="storeAddr"
                    header-align="center"
                    align="center"
                    label="门店地址">
            </el-table-column>
                      <el-table-column
                    prop="storePhone"
                    header-align="center"
                    align="center"
                    label="门店电话">
            </el-table-column>
                      <el-table-column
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
                    prop="status"
                    header-align="center"
                    align="center"
                    label="状态：00-正常 01-关闭">
            </el-table-column>
                      <el-table-column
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
            </el-table-column>
                    <el-table-column
                  header-align="center"
                  align="center"
                  label="操作">
            <template slot-scope="scope">
              <el-button v-if="permissions.core_corestoreinfo_edit" type="text" size="small" icon="el-icon-edit" @click="addOrUpdateHandle(scope.row.id)">修改</el-button>
              <el-button v-if="permissions.core_corestoreinfo_del" type="text" size="small" icon="el-icon-delete" @click="deleteHandle(scope.row.id)">删除</el-button>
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
      <excel-upload
        ref="excelUpload"
        title="门店信息导入"
        url="/core/corestoreinfo/import"
        temp-url="/core/corestoreinfo/local/store.xlxs"
      ></excel-upload>
    </basic-container>
  </div>
</template>

<script>
  import {fetchList, delObj} from '@/api/core/corestoreinfo'
  import TableForm from './corestoreinfo-form'
  import {mapGetters} from 'vuex'
  import ExcelUpload from "@/components/upload/excel";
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
      TableForm,
      ExcelUpload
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

          if(data.data.code===0){
            this.$notify.success(data.data.data.data)
            this.getDataList()
          }else {
            this.$notify.error(data.data.data.data)
            this.getDataList()
          }
        })
      },
      //  导出excel
      exportExcel() {
        this.downBlobFile('/core/corestoreinfo/export', this.searchForm,'corestoreinfo.xlsx')
      },
      excelimport(){
        this.$refs.excelUpload.show()
      }
    }
  }
</script>
