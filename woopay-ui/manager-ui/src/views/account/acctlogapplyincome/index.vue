<template>
  <div class="mod-config">
    <basic-container>
      <el-form :inline="true" :model="dataForm" @keyup.enter.native="getDataList()">
        <el-form-item>
          <el-button v-if="permissions.data_acctlogapplyincome_add" icon="el-icon-plus" type="primary" @click="addOrUpdateHandle()">新增</el-button>
          <el-button v-if="permissions.data_acctlogapplyincome_export" icon="el-icon-download" type="primary" plain @click="exportExcel()">导出</el-button>
        </el-form-item>
      </el-form>

      <div class="avue-crud">
        <el-table
                :data="dataList"
                border
                v-loading="dataListLoading">
                      <el-table-column
                    prop="applyId"
                    header-align="center"
                    align="center"
                    label="编号">
            </el-table-column>
                      <el-table-column
                    prop="blngSrcId"
                    header-align="center"
                    align="center"
                    label="所属源编号">
            </el-table-column>
                      <el-table-column
                    prop="blngSrcName"
                    header-align="center"
                    align="center"
                    label="所属源名称">
            </el-table-column>
                      <el-table-column
                    prop="blngSrcTp"
                    header-align="center"
                    align="center"
                    label="所属源类型">
            </el-table-column>
                      <el-table-column
                    prop="galleryId"
                    header-align="center"
                    align="center"
                    label="通道编号">
            </el-table-column>
                      <el-table-column
                    prop="acctType"
                    header-align="center"
                    align="center"
                    label="账户类型（00-企业，01-个体）">
            </el-table-column>
                      <el-table-column
                    prop="applyType"
                    header-align="center"
                    align="center"
                    label="申请类型">
            </el-table-column>
                      <el-table-column
                    prop="applyData"
                    header-align="center"
                    align="center"
                    label="申请数据">
            </el-table-column>
                      <el-table-column
                    prop="galleryReqId"
                    header-align="center"
                    align="center"
                    label="galleryReqId">
            </el-table-column>
                      <el-table-column
                    prop="galleryBackId"
                    header-align="center"
                    align="center"
                    label="通道返回流水号">
            </el-table-column>
                      <el-table-column
                    prop="galleryBackData"
                    header-align="center"
                    align="center"
                    label="通道返回数据">
            </el-table-column>
                      <el-table-column
                    prop="galleryBackOtherData"
                    header-align="center"
                    align="center"
                    label="通道返回其他参数（备用）">
            </el-table-column>
                      <el-table-column
                    prop="applyStatus"
                    header-align="center"
                    align="center"
                    label="申请状态">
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
                    label="修改时间">
            </el-table-column>
                      <el-table-column
                    prop="deletedFlag"
                    header-align="center"
                    align="center"
                    label="删除标识">
            </el-table-column>
                      <el-table-column
                    prop="remark"
                    header-align="center"
                    align="center"
                    label="备注">
            </el-table-column>
                      <el-table-column
                    prop="reserve1"
                    header-align="center"
                    align="center"
                    label="备用1">
            </el-table-column>
                      <el-table-column
                    prop="reserve2"
                    header-align="center"
                    align="center"
                    label="备用2">
            </el-table-column>
                      <el-table-column
                    prop="reserve3"
                    header-align="center"
                    align="center"
                    label="备用3">
            </el-table-column>
                      <el-table-column
                    prop="reserve4"
                    header-align="center"
                    align="center"
                    label="备用4">
            </el-table-column>
                    <el-table-column
                  header-align="center"
                  align="center"
                  label="操作">
            <template slot-scope="scope">
              <el-button v-if="permissions.data_acctlogapplyincome_edit" type="text" size="small" icon="el-icon-edit" @click="addOrUpdateHandle(scope.row.applyId)">修改</el-button>
              <el-button v-if="permissions.data_acctlogapplyincome_del" type="text" size="small" icon="el-icon-delete" @click="deleteHandle(scope.row.applyId)">删除</el-button>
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
  import {fetchList, delObj} from '@/api/account/acctlogapplyincome'
  import TableForm from './acctlogapplyincome-form'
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
          this.$message.success('删除成功')
          this.getDataList()
        })
      },
      //  导出excel
      exportExcel() {
        this.downBlobFile('/data/acctlogapplyincome/export', this.searchForm,'acctlogapplyincome.xlsx')
      }
    }
  }
</script>
