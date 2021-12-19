<template>
  <div class="mod-config">
    <basic-container>
      <el-form :inline="true" :model="dataForm" @keyup.enter.native="getDataList()">
        <el-form-item>
          <el-button v-if="permissions.recon_reconfile_add" icon="el-icon-plus" type="primary"
            @click="addOrUpdateHandle()">新增</el-button>
          <el-button v-if="permissions.recon_reconfile_export" icon="el-icon-download" type="primary" plain
            @click="exportExcel()">导出</el-button>
        </el-form-item>
      </el-form>

      <div class="avue-crud">
        <el-table :data="dataList" border v-loading="dataListLoading">
         <el-table-column type="index" width="50" label="序号" align="center">
         </el-table-column>
          <el-table-column prop="id" header-align="center" align="center" label="编号">
          </el-table-column>
          <el-table-column prop="blngSrcId" header-align="center" align="center" label="机构号">
          </el-table-column>
          <el-table-column prop="blngSrcName" header-align="center" align="center" label="机构名称">
          </el-table-column>
          <el-table-column prop="blngSrcTp" header-align="center" align="center" label="机构类型" :formatter="blngSrcTpFormat">
          </el-table-column>
          <el-table-column prop="galleryId" header-align="center" align="center" label="通道编号">
          </el-table-column>
          <el-table-column prop="reconDate" header-align="center" align="center" label="对账日期">
          </el-table-column>
          <el-table-column prop="trxScences" header-align="center" align="center" label="交易场景"
            :formatter="trxScencesFormat">
          </el-table-column>
          <el-table-column prop="fileName" header-align="center" align="center" label="文件名">
          </el-table-column>
          <el-table-column prop="bucketName" header-align="center" align="center" label="空间">
          </el-table-column>
          <el-table-column prop="createdTime" header-align="center" align="center" label="创建时间">
          </el-table-column>
          <el-table-column prop="updatedTime" header-align="center" align="center" label="修改时间">
          </el-table-column>

          </el-table-column>
          <el-table-column header-align="center" align="center" label="操作" width="140">
            <template slot-scope="scope">
              <el-button type="text" size="small" icon="el-icon-view" @click="addOrUpdateHandle(scope.row.id)">查看
              </el-button>
              <el-button type="text" size="small" icon="el-icon-download" @click="download(scope.row)">下载
              </el-button>
              <!-- <el-button v-if="permissions.recon_reconfile_del" type="text" size="small" icon="el-icon-delete" @click="deleteHandle(scope.row.id)">删除</el-button> -->
            </template>
          </el-table-column>
        </el-table>
      </div>

      <div class="avue-crud__pagination">
        <el-pagination @size-change="sizeChangeHandle" @current-change="currentChangeHandle" :current-page="pageIndex"
          :page-sizes="[10, 20, 50, 100]" :page-size="pageSize" :total="totalPage" background
          layout="total, sizes, prev, pager, next, jumper">
        </el-pagination>
      </div>
      <!-- 弹窗, 新增 / 修改 -->
      <table-form v-if="addOrUpdateVisible" ref="addOrUpdate" @refreshDataList="getDataList"></table-form>
    </basic-container>

  </div>
</template>

<script>
  import {
    fetchList,
    delObj
  } from '@/api/recon/reconfile'
  import TableForm from './reconfile-form'
  import {
    remote
  } from '@/api/admin/dict'
  import {
    mapGetters
  } from 'vuex'
  export default {
    data() {
      return {
        blngSrcTpData: [],
        trxScencesData:[],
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
    created() {
      this.getDataList()
      this.getDict()
    },
    computed: {
      ...mapGetters(['permissions'])
    },
    methods: {
      blngSrcTpFormat(row, column) {
        let a = this.blngSrcTpData.find(item => item.value == row.blngSrcTp)
        return a ? a.label : ''
      },
      download(row){
        this.downBlobFile(
          "/admin/sys-file/" + row.bucketName + "/" + row.fileName,
          this.searchForm,
          row.fileName
        );
      },
      getDict(){
        remote('core_organ_type').then(response => {
          const code = response.data.code
          if (code === 0) {
            const _data = response.data.data
            this.blngSrcTpData = _data
          }
        })
        remote('recon_type').then(res => {
          let code = res.data.data
         this.trxScencesData=code
        })
      },
      trxScencesFormat(row, column) {
        let a3 = this.trxScencesData.find(item => item.value == row.trxScences)
        return a3 ? a3.label : ''

      },
      // 获取数据列表
      getDataList() {
        this.dataListLoading = true
        fetchList(Object.assign({
          current: this.pageIndex,
          size: this.pageSize
        })).then(response => {
          this.dataList = response.data.data.records
          this.totalPage = response.data.data.total
          // remote('recon_type').then(res => {
          //   const code = res.data.code
          //   if (code === 0) {
          //     const _data = res.data.data
          //     console.log(_data,"_data")
          //     _data.forEach(e=>{
          //       e.value==
          //     })
          //     // this.blngSrcTpData = _data
          //   }
          // })

        })
        this.dataListLoading = false
      },
      // 每页数
      sizeChangeHandle(val) {
        this.pageSize = val
        this.pageIndex = 1
        this.getDataList()
      },
      // 当前页
      currentChangeHandle(val) {
        this.pageIndex = val
        this.getDataList()
      },
      // 新增 / 修改
      addOrUpdateHandle(id) {
        this.addOrUpdateVisible = true
        this.$nextTick(() => {
          this.$refs.addOrUpdate.init(id)
        })
      },
      // 删除
      deleteHandle(id) {
        this.$confirm('是否确认删除ID为' + id, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(function() {
          return delObj(id)
        }).then(data => {
          this.$message.success('删除成功')
          this.getDataList()
        })
      },
      //  导出excel
      exportExcel() {
        this.downBlobFile('/recon/reconfile/export', this.searchForm, 'reconfile.xlsx')
      }
    }
  }
</script>
