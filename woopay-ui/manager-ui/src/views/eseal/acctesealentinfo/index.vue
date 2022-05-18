<template>
  <div class="mod-config">
    <basic-container>
      <el-form :inline="true" :model="dataForm" @keyup.enter.native="getDataList()">
        <el-form-item>
          <el-button v-if="permissions.order_acctesealentinfo_add" icon="el-icon-plus" type="primary" @click="addOrUpdateHandle()">新增</el-button>
          <el-button v-if="permissions.order_acctesealentinfo_export" icon="el-icon-download" type="primary" plain @click="exportExcel()">导出</el-button>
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
                    prop="userType"
                    header-align="center"
                    align="center"
                    label="企业类型">
            </el-table-column>
                      <el-table-column
                    prop="userId"
                    header-align="center"
                    align="center"
                    label="用户编号">
            </el-table-column>
                      <el-table-column
                    prop="applyId"
                    header-align="center"
                    align="center"
                    label="注册申请证书账号">
            </el-table-column>
                      <el-table-column
                    prop="certApplyTime"
                    header-align="center"
                    align="center"
                    label="申请证书时间">
            </el-table-column>
                      <el-table-column
                    prop="certId"
                    header-align="center"
                    align="center"
                    label="证书编号">
            </el-table-column>
                      <el-table-column
                    prop="subjectDn"
                    header-align="center"
                    align="center"
                    label="证书主题，即该证书代表的个人或企业的名称等信息">
            </el-table-column>
                      <el-table-column
                    prop="issuerDn"
                    header-align="center"
                    align="center"
                    label="颁发机构">
            </el-table-column>
                      <el-table-column
                    prop="certStartTime"
                    header-align="center"
                    align="center"
                    label="有效期开始时间">
            </el-table-column>
                      <el-table-column
                    prop="certStopTime"
                    header-align="center"
                    align="center"
                    label="有效期截止时间">
            </el-table-column>
                      <el-table-column
                    prop="certRevokedTime"
                    header-align="center"
                    align="center"
                    label="吊销日期">
            </el-table-column>
                      <el-table-column
                    prop="certRevokedReason"
                    header-align="center"
                    align="center"
                    label="吊销原因">
            </el-table-column>
                      <el-table-column
                    prop="applyStatus"
                    header-align="center"
                    align="center"
                    label="申请状态码">
            </el-table-column>
                      <el-table-column
                    prop="esealFileId"
                    header-align="center"
                    align="center"
                    label="电子签章文件id">
            </el-table-column>
                      <el-table-column
                    prop="downloadStatus"
                    header-align="center"
                    align="center"
                    label="下载状态">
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
              <el-button v-if="permissions.order_acctesealentinfo_edit" type="text" size="small" icon="el-icon-edit" @click="addOrUpdateHandle(scope.row.id)">修改</el-button>
              <el-button v-if="permissions.order_acctesealentinfo_del" type="text" size="small" icon="el-icon-delete" @click="deleteHandle(scope.row.id)">删除</el-button>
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
  import {fetchList, delObj} from '@/api/eseal/acctesealentinfo'
  import TableForm from './acctesealentinfo-form'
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
        this.downBlobFile('/order/acctesealentinfo/export', this.searchForm,'acctesealentinfo.xlsx')
      }
    }
  }
</script>
