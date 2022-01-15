<template>
  <div class="mod-config">
    <basic-container>
      <el-card shadow="hover">
        <el-row :gutter="20" type="flex" justify="space-between">
          <el-col :span="12">
            <div class="grid-content bg-purple">
              <span class="mi-topT">机构号：{{dataRow.blngSrcId}}</span>
              <div class="mi-Title">{{acctNoFormat(dataRow)}}</div>
            </div>
          </el-col>
          <el-col :span="12">
            <el-row type="flex" justify="end">
              <div class="borderRight mi-rightDiv">
                <span class="mi-topT">总金额</span>
                <div class="mi-Title2">{{dataRow.totalAmt}}</div>
              </div>
              <div class="mi-rightDiv">
                <span class="mi-topT">账户状态</span>
                <div class="mi-Title1">{{stuatusFormat(dataRow)}}</div>
              </div>
            </el-row>
          </el-col>
        </el-row>
      </el-card>

      <el-row type="flex" :gutter="20" align="middle" class="mT15">
        <el-col :span="12">
          <div class="grayBox">
            <el-row type="flex" class="p20">
              <el-col :span="12">
                <div class="borderRight texC">
                  <span class="mi-topT">余额</span>
                  <div class="mi-Title2">{{dataRow.usableAmt}}</div>
                </div>
              </el-col>
              <el-col :span="12">
                <div class=" texC">
                  <div class="tixianDiv">
                    <span>可提现：</span>
                    <span>{{calcBookType('01')}}</span>
                  </div>
                  <div class="tixianDiv mT8">
                    <span>在途账簿：   </span>
                    <span>{{calcBookType('07')}}</span>
                  </div>
                </div>
              </el-col>
            </el-row>
            <div class="actionDiv texC">
              <el-button type="primary">充值</el-button>
              <el-button >提现</el-button>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="grayBox">
            <el-row type="flex" class="p20 grayBox">
              <el-col :span="24">
                <div class=" texC">
                  <span class="mi-topT">退款备付金账簿</span>
                  <div class="mi-Title2">{{calcBookType('02')}}</div>
                </div>
              </el-col>
            </el-row>
            <div class="actionDiv texC">
              <el-button type="primary">充值</el-button>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="grayBox">
            <el-row type="flex" class="p20 grayBox">
              <el-col :span="24">
                <div class=" texC">
                  <span class="mi-topT">营销账簿</span>
                  <div class="mi-Title2">{{calcBookType('03')}}</div>
                </div>
              </el-col>
            </el-row>
            <div class="actionDiv texC">
              <el-button type="primary">充值</el-button>
            </div>
          </div>
        </el-col>
      </el-row>

      <el-divider>资金操作记录</el-divider>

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


          <el-table-column prop="status" header-align="center" align="center" label="账户状态" :formatter="stuatusFormat">
          </el-table-column>
          <el-table-column prop="status" label="账簿状态" header-align="center" align="center"
            :formatter="bookstatusFormat">
          </el-table-column>

          <el-table-column header-align="center" align="center" label="操作" fixed="right" width="180">
            <template slot-scope="scope">
              <!-- {{scope.row}} -->
             <!-- <el-button type="text" size="small" icon="el-icon-edit" v-if="scope.row.children"
                @click="openChildren(scope.row)">提现
              </el-button> -->
              <el-button type="text" size="small" icon="el-icon-view" @click="addOrUpdateHandle(scope.row)">详情
              </el-button>
              <!-- <el-button type="text" size="small" icon="el-icon-delete"
                @click="deleteHandle(scope.row.acctNo)">删除</el-button> -->
            </template>
          </el-table-column>
        </el-table>

        <div class="avue-crud__pagination">
          <el-pagination @size-change="sizeChangeHandle" @current-change="currentChangeHandle" :current-page="pageIndex"
                         :page-sizes="[10, 20, 50, 100]" :page-size="pageSize" :total="totalPage" background
                         layout="total, sizes, prev, pager, next, jumper">
          </el-pagination>
        </div>
      </div>
    </basic-container>

  </div>
</template>

<script>
  import {
    fetchListMF,
    delObj
  } from '@/api/account/acctinfomain'

  import {
    addObjBook
  } from '@/api/account/acctinfoelecbook'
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
        booktypeDatas:[],
        acctypeData: [],
        booktypeData: [],
        addOrUpdateVisible: false,

        formInline: {
          blngSrcId: '',
          status: '',
          blngSrcTp: ''
        },
        dialogVisible: false,
        dataRow:{}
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
      calcBookType(type){
        //01 余额账簿 02退款备付金账簿 03营销账簿 04服务费账簿 05资金账簿 06冻结账簿 07在途账簿 字典配置
        for(let item of this.dataRow.children){
          if(type==item.bookType){
            return item.usableAmt
          }
        }
      },
      getDict() {
       /* remote('core_organ_type').then(response => {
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
          }
        })*/
        remote('acct_main_status').then(response => {
          const code = response.data.code
          if (code === 0) {
            const _data0 = response.data.data
            this.statusData = _data0
          }
        })
       /* //账户类型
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
            this.booktypeDatas= _data0;
          }
        })*/

        getPTSelectDic({
          type: 'M'
        }).then(res => {
          const _data1 = res.data.data;
          this.acctNoData = _data1;

        })

     /*   getList().then(res => {
          const _data2 = res.data.data
          this.galleryData = _data2

        })*/
      },
     /* bookstatusFormat(row, column) {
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
      },*/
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
      // 获取数据列表
      getDataList() {
        this.dataListLoading = true
        fetchListMF(Object.assign({
          current: this.pageIndex,
          size: this.pageSize
        }, this.formInline)).then(response => {
          this.dataListLoading = false;
          this.dataList = response.data.data.records
          this.dataRow = response.data.data.records[0];
          this.totalPage = response.data.data.total
        })

      },
    }
  }
</script>
<style scoped>
  .mT8{
    margin-top: 8px;
  }
  .tixianDiv{
    font-size: 18px;
    color: #949494;
  }
  .mT15{
    margin-top: 15px;
  }
  .p20{
    padding: 20px;
  }
  .actionDiv{
    padding-bottom: 30px;
  }
  .texC{
    text-align: center;
  }
  .grayBox{
    background-color: rgba(242, 242, 242, 1);
    border-radius: 8px;
  }
  .mi-rightDiv{
    padding:0 20px 0 20px;
  }
  .mi-Title1{
    font-size: 20px;
    margin-top: 8px;
  }
  .mi-Title{
    font-size: 30px;
  }
  .mi-Title2{
    margin-top: 5px;
    font-size: 30px;
  }
  .mi-topT{
    color: #949494;
    font-size: 14px;
  }
  .borderRight{
    border-right: 1px solid #DCDFE6;
  }
</style>
