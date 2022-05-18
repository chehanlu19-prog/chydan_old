<template>
  <div class="mod-config">
    <basic-container>

      <el-form :inline="true" :model="formInline" class="demo-form-inline" ref="formInline">
        <el-row :gutter="20">
          <el-col :span="5">
            <el-form-item label="机构类型" prop="blngSrcTp">
              <el-select v-model="formInline.blngSrcTp">
                <el-option v-for="(item,index) in blngSrcTpData" :key="index" :label="item.label" :value="item.value">
                </el-option>
              </el-select>

            </el-form-item>
          </el-col>
          <el-col :span="5">
            <el-form-item label="机构名称" prop="blngSrcId">
              <el-select v-model="formInline.blngSrcId">
                <el-option v-for="(item,index) in acctNoData" :key="index" :label="item.name" :value="item.organId">
                </el-option>
              </el-select>

            </el-form-item>
          </el-col>
          <el-col :span="5">
            <el-form-item label="账户状态" prop="status">
              <el-select v-model="formInline.status">
                <el-option v-for="(item,index) in statusData" :key="index" :label="item.label" :value="item.value">
                </el-option>
              </el-select>

            </el-form-item>
          </el-col>
          <el-col :span="5">
            <el-form-item>
              <el-button type="primary" icon="el-icon-search" @click="getDataList">查询</el-button>
              <el-button @click="resetForm" icon="el-icon-delete">清空</el-button>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row>
          <el-button class="filter-item" type="primary" size="small" icon="el-icon-refresh-left" @click="getDataList">刷新
          </el-button>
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
          <el-table-column prop="bookNo" header-align="center" align="center" label="电子账簿号">
          </el-table-column>
          <el-table-column prop="bookType" header-align="center" align="center" label="账簿类型"
            :formatter="bookTypeFormat">
          </el-table-column>
          <!-- 使用字典 -->
          <el-table-column prop="galleryId" header-align="center" align="center" :formatter="galleryIdFormat"
            label="通道名称">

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
          <el-table-column prop="freezeAmt" header-align="center" align="center" label="冻结余额">
          </el-table-column>


          <el-table-column prop="status" header-align="center" align="center" label="账户状态" :formatter="stuatusFormat">
          </el-table-column>
          <el-table-column prop="status" label="账簿状态" header-align="center" align="center"
            :formatter="bookstatusFormat">
          </el-table-column>

          <el-table-column header-align="center" align="center" label="操作" fixed="right" width="180">
            <template slot-scope="scope">
              <el-button type="text" size="small" icon="el-icon-edit" v-if="scope.row.children"
                @click="openChildren(scope.row)">开通电子账簿
              </el-button>

              <el-button type="text" size="small" icon="el-icon-edit" v-if="scope.row.children==null"
                @click="pushMoney(scope.row)">充值
              </el-button>
              <el-button type="text" size="small" icon="el-icon-view" @click="addOrUpdateHandle(scope.row)">详情
              </el-button>
            <!--  <el-button type="text" size="small" icon="el-icon-delete" v-if="scope.row.children==null"
                @click="deleteRow(scope.row)">删除
              </el-button>-->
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
      <table-form v-if="addOrUpdateVisible" :accbookstatusData="accbookstatus Data" :ismain="ismain"
        :booktypeData="booktypeData" :acctypeData="acctypeData" :statusData="statusData" :blngSrcTpData="blngSrcTpData"
        :galleryData="galleryData" :acctNoData="acctNoData" ref="addOrUpdate" @refreshDataList="getDataList">
      </table-form>
    </basic-container>
    <el-dialog title="开通电子账簿" :close-on-click-modal="false" :visible.sync="dialogVisible" width="50%">
      <el-form :model="dataForm" :rules="dataRule" ref="dataForm" @keyup.enter.native="dataFormSubmit()"
        label-width="90px">
        <el-row :gutter="10">
          <el-col :span="8">
            <el-form-item label="账户号" prop="acctNo">
              <el-input v-model="dataForm.acctNo" disabled></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="账簿类型" prop="bookType">

              <el-select v-model="dataForm.bookType">
                <!-- <el-option v-for="(item,index) in booktypeData" :disabled="tableData.find((itemss)=>{return itemss.bookType==item.value})" :key="index" :label="item.label" :value="item.value"> -->
                <el-option v-for="(item,index) in booktypeDatas" :disabled="item.disaled" :key="index"
                  :label="item.label" :value="item.value">

                  <!-- {{tableData.find((itemss)=>{ return itemss.bookType==item.value  )})}} <!{{tableData.find(items=>items.bookType==item.value)}} -->
                  <!-- {{tableData.find((items)=>{return item})}} -->
                </el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="账簿名称" prop="bookName">
              <el-input v-model="dataForm.bookName"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <div class="avue-crud">
        <el-table :data="tableData" border>
          <el-table-column type="index" width="50" label="序号" align="center">
          </el-table-column>
          <el-table-column prop="bookNo" label="电子账簿号" header-align="center" align="center" width="180">
          </el-table-column>
          <el-table-column prop="bookName" label="账簿名称" header-align="center" align="center" width="180">
          </el-table-column>
          <el-table-column prop="bookType" header-align="center" align="center" label="账簿类型"
            :formatter="bookTypeFormat">
          </el-table-column>
          <el-table-column prop="status" label="账簿状态" header-align="center" align="center"
            :formatter="bookstatusFormat">
          </el-table-column>
        </el-table>
      </div>

      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" :loading="loadings" @click="dataFormSubmit">确 定</el-button>
      </span>
    </el-dialog>
    <el-dialog title="充值" :close-on-click-modal="false" :visible.sync="dialogVisibles" width="50%">
      <el-form :model="dataForms" :rules="dataRules" ref="dataForms" @keyup.enter.native="dataFormSubmitPush()"
        label-width="120px">
        <el-row :gutter="10">
          <el-col :span="12">
            <el-form-item label="机构编号" prop="blngSrcId">
              <el-input v-model="dataForms.blngSrcId" disabled></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="机构名称" prop="blngSrcName">
              <el-input v-model="dataForms.blngSrcName" disabled></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="10">
          <el-col :span="12">
            <el-form-item label="账户号" prop="acctNo">
              <el-input v-model="dataForms.acctNo" disabled></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="电子账簿号" prop="bookNo">
              <el-input v-model="dataForms.bookNo" disabled></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="10">
          <el-col :span="12">
            <el-form-item label="账簿类型" prop="bookTypeName">
              <el-input v-model="dataForms.bookTypeName" disabled></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="银行名称" prop="bankId">
              <el-select v-model="dataForms.bankId" filterable style="width: 100%;">
                <el-option v-for="(item,index) in bankCodeData" :key="index" :label="item.label" :value="item.value">
                </el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="10">
          <el-col :span="12">
            <el-form-item label="账户类型" prop="bankAccountType">
              <el-select v-model="dataForms.bankAccountType" style="width: 100%;">
                <!--<el-option label="个人账户" value="11">
                </el-option>-->
                <el-option label="企业账户" value="12">
                </el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="充值金额(元)" prop="actionAmt">
              <el-input v-model="dataForms.actionAmt" type="number" precision="2"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisibles = false">取 消</el-button>
        <el-button type="primary" :loading="loadings2" @click="dataFormSubmitPush">确 定</el-button>
      </span>
    </el-dialog>

  </div>
</template>

<script>
  import {
    fetchList,
    // delObj
  } from '@/api/account/acctinfomain'

  import {
    addObjBook,
    addRecharge,
    delObj
  } from '@/api/account/acctinfoelecbook'
  import {
    remote,
    getBankCode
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
        bankCodeData: [],
        dataForms: {
          acctNo: '',
          bookType: '',
          bookName: ''
        },
        dataRules: {
          actionAmt: [{
            required: true,
            message: '总金额不能为空',
            trigger: 'blur'
          }],
          bankId: [{
            required: true,
            message: '银行名称不能为空',
            trigger: 'change'
          }],
          bankAccountType: [{
            required: true,
            message: '账户类型不能为空',
            trigger: 'change'
          }],
        },
        loadings2: false,
        dialogVisibles: false,
        loadings: false,
        tableData: [],
        dataForm: {
          acctNo: '',
          bookType: '',
          bookName: ''
        },
        dataRule: {
          acctNo: [{
            required: true,
            message: '账户号不能为空',
            trigger: 'blur'
          }],
          bookType: [{
            required: true,
            message: '账簿类型不能为空',
            trigger: 'change'
          }],
          bookName: [{
            required: true,
            message: '账簿名称不能为空',
            trigger: 'blur'
          }],
        },

        ismain: true,
        statusData: [],
        blngSrcTpData: [],
        accbookstatusData: [],
        searchForm: {},
        dataList: [],
        pageIndex: 1,
        pageSize: 10,
        totalPage: 0,
        dataListLoading: false,
        galleryData: [],
        acctNoData: [],
        booktypeDatas: [],
        acctypeData: [],
        booktypeData: [],
        addOrUpdateVisible: false,

        formInline: {
          blngSrcId: '',
          status: '',
          blngSrcTp: ''
        },
        dialogVisible: false,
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
      getCurrentTime(data) {
        //获取当前时间并打印
        var _this = this;
        let yy = new Date().getFullYear();
        let mm = new Date().getMonth() + 1;
        let dd = new Date().getDate();
        let hh = new Date().getHours();
        let mf = new Date().getMinutes() < 10 ? '0' + new Date().getMinutes() : new Date().getMinutes();
        let ss = new Date().getSeconds() < 10 ? '0' + new Date().getSeconds() : new Date().getSeconds();
        // 　　_this.gettime = yy+''+mm+''+dd+' '+hh+':'+mf+':'+ss;
        _this.gettime = data == 1 ? yy + '' + mm + '' + dd : hh + '' + mf + '' + ss;
        return _this.gettime;
      },
      dataFormSubmitPush() {
        this.$refs.dataForms.validate((valid) => {
          if (valid) {
            this.$confirm('是否确认向电子账簿号:' + this.dataForms.bookNo + '充值:' + this.dataForms.actionAmt + '元?', '提示', {
              confirmButtonText: '确定',
              cancelButtonText: '取消',
              type: 'warning'
            }).then(() => {
              let param = {
                blngSrcId: this.dataForms.blngSrcId,
                blngSrcTp: this.dataForms.blngSrcTp,
                acctNo: this.dataForms.acctNo,
                bookType: this.dataForms.bookType,
                actionAmt: this.dataForms.actionAmt,
                bankId: this.dataForms.bankId,
                bankAccountType: this.dataForms.bankAccountType,
                operatorSource: '1',
                pageURL: 'www.baidu.com'
                // PageURL:'www.baidu.com'
              }
              this.loadings2 = true;
              let reqTime = this.getCurrentTime(2)

              let reqDate = this.getCurrentTime(1)
              addRecharge({
                content: param,
                reqTime: reqTime,
                reqDate: reqDate

              }).then(data => {
                this.loadings2 = false;
                if (data.data.code == 10000) {
                  // console.log(data.data, "==")
                  window.open(data.data.content.ebankPayURL, '_blank');
                  this.$confirm('您是否已完成支付操作？', '提示', {
                    confirmButtonText: '完成',
                    cancelButtonText: '关闭',
                    type: 'warning'
                  }).then(() => {
                    this.dialogVisibles = false;
                    this.getDataList();

                  }).catch(() => {
                    this.$message({
                      type: 'info',
                      message: '已关闭'
                    });
                  });
                } else {
                  this.$message.error(data.data.subMsg)
                  this.loadings2 = false;
                }

              })

            }).catch(() => {
              this.$message({
                type: 'info',
                message: '已取消'
              });
            });

          } else {
            return false;
          }
        });
      },
      deleteRow(row){
        this.$confirm('是否确认删除ID为' + row.bookNo, '提示', {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
        }).then(function () {
            return delObj(row.bookNo)
        }).then(data => {
            this.$message.success('删除成功')
            this.getDataList()
        })
      },
      pushMoney(row) {
        this.dialogVisibles = true;
        this.$nextTick(() => {
          this.$refs.dataForms.clearValidate()
        })
        this.dataForms = {...row}
        let a = this.dataList.find(item => {
          return item.acctNo == row.acctNo
        })
        this.dataForms.blngSrcId = a.blngSrcId
        this.dataForms.blngSrcTp = a.blngSrcTp
        this.dataForms.blngSrcName = a.acctName

        let b = this.booktypeData.find(item => item.value == row.bookType)
        this.dataForms.bookTypeName = b ? b.label : '';
        getBankCode().then(res => {
          this.bankCodeData = res.data.data
        })
      },
      dataFormSubmit() {
        //提交开通账簿
        this.$refs.dataForm.validate((valid) => {
          if (valid) {
            this.loadings = true;
            addObjBook(this.dataForm).then(data => {
              this.loadings = false;
              this.getDataList();
              this.$notify.success('添加成功')
              this.dialogVisible = false
            }).catch(() => {
              this.loadings = false;
            });
          } else {
            return false;
          }
        });
      },

      openChildren(row) {
        //开通电子账簿
        this.dialogVisible = true;
        this.$nextTick(function() {
          this.$refs.dataForm.resetFields();
          this.dataForm.acctNo = row.acctNo

          this.tableData = row.children;
          this.booktypeDatas.forEach(e => {
            e.disaled = false
          })
          this.booktypeDatas.filter(item => !this.tableData.some(ele => {
            if (ele.bookType === item.value) {
              item.disaled = true
            }
          }))
        })

      },
      getDict() {
        remote('core_organ_type').then(response => {
          const code = response.data.code
          if (code === 0) {
            const _data = response.data.data
            this.blngSrcTpData = _data
          }
        })
        remote('acct_book_status').then(response => {
          const code = response.data.code
          if (code === 0) {
            const _data = response.data.data
            this.accbookstatusData = _data
             console.log(this.accbookstatusData,"accbookstatusData")
          }
        })
        remote('acct_main_status').then(response => {
          const code = response.data.code
          if (code === 0) {
            const _data0 = response.data.data
            this.statusData = _data0
            console.log(this.statusData,"statusData")
          }
        })
        //账户类型
        remote('acct_type').then(response => {
          const code = response.data.code
          if (code === 0) {
            const _data0 = response.data.data
            this.acctypeData = _data0
          }
        })
        //子账户类型
        remote('book_type').then(response => {
          const code = response.data.code
          if (code === 0) {
            const _data0 = response.data.data
            this.booktypeData = _data0;
            this.booktypeDatas = _data0;
          }
        })

        getPTSelectDic({
          type: ''
        }).then(res => {
          const _data1 = res.data.data;
          this.acctNoData = _data1;

        })

        getList().then(res => {
          const _data2 = res.data.data
          this.galleryData = _data2

        })
      },
      bookstatusFormat(row, column) {
        if(row.children){
         return '/'
        }else{

          let a = this.accbookstatusData.find(item => item.value == row.status)
          return a ? a.label : ''
        }

      },
      bookTypeFormat(row, column) {
        if(row.children){
         return '/'
        }else{
        let a = this.booktypeData.find(item => item.value == row.bookType)
        return a ? a.label : ''
        }
      },
      blngSrcTpFormat(row, column) {
        let a = this.blngSrcTpData.find(item => item.value == row.blngSrcTp)
        return a ? a.label : ''
      },
      galleryIdFormat(row, column) {
        if(row.children){
          let a1 = this.galleryData.find(item => item.galleryId == row.galleryId)
          return a1 ? a1.galleryName : '';

        }else{
       return '/'
        }

      },
      acctNoFormat(row, column) {
        let a2 = this.acctNoData.find(item => item.organId == row.blngSrcId)
        return a2 ? a2.name : ''
      },
      stuatusFormat(row, column) {
         if(row.children){
        let a3 = this.statusData.find(item => item.value == row.status)
        return a3 ? a3.label : ''
        }else{
        return '/'
         }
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
        // const id=row.bookNo?row.bookNo:row.bookNo
        this.addOrUpdateVisible = true
        this.$nextTick(() => {
          if (row.bookNo) {
            //子单
            this.ismain = false;
            this.$refs.addOrUpdate.inits(row.bookNo)
          } else {
            //主单
            this.ismain = true;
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
