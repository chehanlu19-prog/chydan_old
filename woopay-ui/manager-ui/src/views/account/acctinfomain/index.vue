<template>
  <div class="mod-config">
    <basic-container>
      <el-form :inline="true" :model="dataForm" @keyup.enter.native="getDataList()">
        <el-form-item>
          <el-button v-if="permissions.data_acctinfomain_add" icon="el-icon-plus" type="primary" @click="addOrUpdateHandle()">新增</el-button>
          <el-button v-if="permissions.data_acctinfomain_export" icon="el-icon-download" type="primary" plain @click="exportExcel()">导出</el-button>
        </el-form-item>
      </el-form>

      <div class="avue-crud">
        <el-table
                :data="dataList"
                border
                v-loading="dataListLoading">
                      <el-table-column
                    prop="acctNo"
                    header-align="center"
                    align="center"
                    label="账户号">
            </el-table-column>
                      <el-table-column
                    prop="acctName"
                    header-align="center"
                    align="center"
                    label="账户名称">
            </el-table-column>
                      <el-table-column
                    prop="acctType"
                    header-align="center"
                    align="center"
                    label="账户类型（00-企业，01-个体, 03-个人）">
            </el-table-column>
                      <el-table-column
                    prop="blngSrcId"
                    header-align="center"
                    align="center"
                    label="所属源编号">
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
                    prop="outUserId"
                    header-align="center"
                    align="center"
                    label="外部用户ID">
            </el-table-column>
                      <el-table-column
                    prop="outAcctNo"
                    header-align="center"
                    align="center"
                    label="外部通道电子账户号">
            </el-table-column>
                      <el-table-column
                    prop="totalAmt"
                    header-align="center"
                    align="center"
                    label="账户金额">
            </el-table-column>
                      <el-table-column
                    prop="usableAmt"
                    header-align="center"
                    align="center"
                    label="账户可用余额">
            </el-table-column>
                      <el-table-column
                    prop="pendAmt"
                    header-align="center"
                    align="center"
                    label="账户在途余额">
            </el-table-column>
                      <el-table-column
                    prop="freezeAmt"
                    header-align="center"
                    align="center"
                    label="账户冻结余额">
            </el-table-column>
                      <el-table-column
                    prop="currency"
                    header-align="center"
                    align="center"
                    label="币种">
            </el-table-column>
                      <el-table-column
                    prop="effectTime"
                    header-align="center"
                    align="center"
                    label="账户生效时间">
            </el-table-column>
                      <el-table-column
                    prop="invalidTime"
                    header-align="center"
                    align="center"
                    label="账户失效时间">
            </el-table-column>
                      <el-table-column
                    prop="status"
                    header-align="center"
                    align="center"
                    label="账户状态">
            </el-table-column>
                      <el-table-column
                    prop="deletedFlag"
                    header-align="center"
                    align="center"
                    label="删除标记">
            </el-table-column>
                      <el-table-column
                    prop="updatedFlag"
                    header-align="center"
                    align="center"
                    label="更新标识">
            </el-table-column>
                      <el-table-column
                    prop="overQuota"
                    header-align="center"
                    align="center"
                    label="可透支余额">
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
                  header-align="center"
                  align="center"
                  label="操作">
            <template slot-scope="scope">
              <el-button v-if="permissions.data_acctinfomain_edit" type="text" size="small" icon="el-icon-edit" @click="addOrUpdateHandle(scope.row.acctNo)">修改</el-button>
              <el-button v-if="permissions.data_acctinfomain_del" type="text" size="small" icon="el-icon-delete" @click="deleteHandle(scope.row.acctNo)">删除</el-button>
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
  import {fetchList, delObj} from '@/api/account/acctinfomain'
  import TableForm from './acctinfomain-form'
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
        this.downBlobFile('/data/acctinfomain/export', this.searchForm,'acctinfomain.xlsx')
      }
    }
  }
</script>
