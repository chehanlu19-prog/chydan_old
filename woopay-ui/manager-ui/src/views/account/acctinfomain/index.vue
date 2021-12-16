<template>
  <div class="mod-config">
    <basic-container>
      <!-- <el-form :inline="true" :model="dataForm" @keyup.enter.native="getDataList()">
        <el-form-item>
          <el-button v-if="permissions.data_acctinfomain_add" icon="el-icon-plus" type="primary"
            @click="addOrUpdateHandle()">新增</el-button>
          <el-button v-if="permissions.data_acctinfomain_export" icon="el-icon-download" type="primary" plain
            @click="exportExcel()">导出</el-button>
        </el-form-item>
      </el-form> -->
      <el-form :inline="true" :model="formInline" class="demo-form-inline" ref="formInline">
        <el-row :gutter="20">
          <el-col :span="5">
            <el-form-item label="机构类型" prop="blngSrcTp">
              <el-select v-model="formInline.blngSrcTp">
                <el-option v-for="(item,index) in blngSrcTpData" :key="index" :label="item.label" :value="item.value">
                </el-option>
              </el-select>
              <!-- /admin/dict/type/core_organ_type -->
              <!-- <el-select v-model="formInline.blngSrcTp" clearable>
                <el-option label="1" value="1"></el-option>
                <el-option label="2" value="2"></el-option>
              </el-select> -->
            </el-form-item>
          </el-col>
          <el-col :span="5">
            <el-form-item label="机构名称" prop="blngSrcId">
              <el-select v-model="formInline.blngSrcId">
                <el-option v-for="(item,index) in acctNoData" :key="index" :label="item.name" :value="item.organId">
                </el-option>
              </el-select>
              <!-- blngSrcTpData -->
              <!-- <el-input v-model="formInline.name" clearable></el-input> -->
            </el-form-item>
          </el-col>
          <el-col :span="5">
            <el-form-item label="账户状态" prop="status">
              <el-select v-model="formInline.status">
                <el-option v-for="(item,index) in statusData" :key="index" :label="item.label" :value="item.value">
                </el-option>
              </el-select>
              <!-- <el-select v-model="formInline.status" clearable>
                <el-option label="1" value="1"></el-option>
                <el-option label="2" value="2"></el-option>
              </el-select> -->
            </el-form-item>
          </el-col>
          <el-col :span="5">
            <el-form-item>
              <el-button type="primary" @click="getDataList">查询</el-button>
              <el-button @click="resetForm">清空</el-button>
            </el-form-item>
          </el-col>
        </el-row>



      </el-form>

      <div class="avue-crud">
        <el-table :data="dataList" border row-key="unid" v-loading="dataListLoading"
          :tree-props="{children: 'children', hasChildren: 'hasChildren'}">
          <el-table-column type="index" width="50" label="序号" align="center">
          </el-table-column>
          <el-table-column prop="blngSrcTp" header-align="center" align="center" label="机构类型"
            :formatter="blngSrcTpFormat">
          </el-table-column>
          <el-table-column prop="blngSrcId" header-align="center" align="center" label="机构编号">
          </el-table-column>
          <!-- 晚点给字典 -->
          <el-table-column prop="acctNo" header-align="center" align="center" :formatter="acctNoFormat" label="机构名称">
          </el-table-column>
          <el-table-column prop="acctNo" header-align="center" align="center" label="账户号">
          </el-table-column>
          <!-- 使用字典 -->
          <el-table-column prop="galleryId" header-align="center" align="center" :formatter="galleryIdFormat"
            label="通道名称">
            <!-- <template slot-scope="scope"> -->
            <!-- galleryName -->
            <!-- {{galleryData.find(item=>{
             return  (item.galleryId==scope.row.galleryId)
           })}} -->
            <!-- {{galleryData.find(item=>item.galleryId==scope.row.galleryId)}} -->
            <!-- {{scope.row.tag}}} -->
            <!-- <div>

          </div> -->
            <!-- {{const a=galleryData.find(item=>item.galleryId==scope.row.galleryId)}} -->
            <!-- </template> -->
          </el-table-column>
          <!-- 暂时没有 -->
          <!--  <el-table-column prop="acctName" header-align="center" align="center" label="通道用户号">
          </el-table-column> -->

          <el-table-column prop="totalAmt" header-align="center" align="center" label="总金额">
          </el-table-column>
          <el-table-column prop="usableAmt" header-align="center" align="center" label="可用余额">
          </el-table-column>
          <el-table-column prop="pendAmt" header-align="center" align="center" label="在途余额">
          </el-table-column>


          <el-table-column prop="status" header-align="center" align="center" label="账户状态" :formatter="stuatusFormat">
          </el-table-column>

          <el-table-column header-align="center" align="center" label="操作" fixed="right" width="100">
            <template slot-scope="scope">
              <el-button type="text" size="small" icon="el-icon-edit" @click="addOrUpdateHandle(scope.row)">详情
              </el-button>
              <!-- <el-button type="text" size="small" icon="el-icon-delete"
                @click="deleteHandle(scope.row.acctNo)">删除</el-button> -->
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
  } from '@/api/account/acctinfomain'
  import {
    remote
  } from '@/api/admin/dict'
  import {
    getPTSelectDic
  } from '@/api/core/coreorganinfo'
  import {
    getList
  } from '@/api/core/coreacqgalleryinfo'
  import TableForm from './acctinfomain-form'
  import {
    mapGetters
  } from 'vuex'
  export default {
    data() {
      return {
        dataForm: {
          key: ''
        },
        statusData:[],
        blngSrcTpData: [],
        searchForm: {},
        dataList: [],
        pageIndex: 1,
        pageSize: 10,
        totalPage: 0,
        dataListLoading: false,
        galleryData: [],
        acctNoData: [],
        addOrUpdateVisible: false,

        formInline: {
          blngSrcId: '',
          status: '',
          blngSrcTp: ''
        }
      }
    },
    components: {
      TableForm
    },
    created() {
      this.getDataList();
      this.getDict();
    },
    computed: {
      ...mapGetters(['permissions'])
    },
    methods: {
      getDict() {
        remote('core_organ_type').then(response => {
          const code = response.data.code
          if (code === 0) {
            const _data = response.data.data
            this.blngSrcTpData = _data
          }
        })
        remote('open_type').then(response => {
          const code = response.data.code
          if (code === 0) {
            const _data0 = response.data.data
            this.statusData = _data0
          }
        })

        getPTSelectDic({
          type: ''
        }).then(res => {
          const _data1= res.data.data;
          this.acctNoData = _data1;

        })

        getList().then(res => {
          const _data2=res.data.data
          this.galleryData = _data2

        })
      },
      blngSrcTpFormat(row, column) {
        let a = this.blngSrcTpData.find(item => item.value == row.blngSrcTp)
        return a ? a.label : ''
      },
      galleryIdFormat(row, column) {
        let a1 = this.galleryData.find(item => item.galleryId == row.galleryId)
        return a1 ? a1.galleryName : ''
      },
      acctNoFormat(row, column) {
        let a2 = this.acctNoData.find(item => item.organId == row.blngSrcId)
        return a2 ? a2.name : ''
      },
      stuatusFormat(row, column) {
        let a3 = this.statusData.find(item => item.value == row.status)
        return a3 ? a3.label : ''
      },
      onSubmit() {
        this.getDataList();

      },
      resetForm() {
        this.$refs.formInline.resetFields();
        this.getDataList();
      },

      // 获取数据列表
      getDataList() {
        this.dataListLoading = true
        fetchList(Object.assign({
          current: this.pageIndex,
          size: this.pageSize
        }, this.formInline)).then(response => {
          this.dataListLoading = false
          this.dataList = response.data.data.records
          this.totalPage = response.data.data.total
        })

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
      addOrUpdateHandle(row) {
        console.log(row,"row")
        // const id=row.bookNo?row.bookNo:row.bookNo
        this.addOrUpdateVisible = true
        this.$nextTick(() => {
          if(row.bookNo){
            console.log("1")
             this.$refs.addOrUpdate.inits(row.bookNo)
          }else{
             console.log("2")
             this.$refs.addOrUpdate.init(row.acctNo)
          }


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
        this.downBlobFile('/data/acctinfomain/export', this.searchForm, 'acctinfomain.xlsx')
      }
    }
  }
</script>
