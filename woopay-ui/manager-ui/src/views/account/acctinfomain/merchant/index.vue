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
                <div class="mi-Title2">¥{{fixedNum(dataRow.totalAmt,2)}}</div>
              </div>
              <div class="borderRight mi-rightDiv">
                <span class="mi-topT">账户状态</span>
                <div class="mi-Title1">{{stuatusFormat(dataRow)}}</div>
              </div>
              <div class="mi-rightDiv">
                <span class="mi-topT">签章</span>
                <div class="mi-Title1">
                  <el-button type="primary" @click="esealDownload">下载</el-button>
                </div>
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
                  <div class="mi-Title2">¥{{fixedNum(addNum(calcBookType('01'),calcBookType('07')))}}</div>
                </div>
              </el-col>
              <el-col :span="12">
                <div class=" texC">
                  <div class="tixianDiv">
                    <span>可提现余额：</span>
                    <span>¥{{fixedNum(calcBookType('01'))}}</span>
                  </div>
                  <div class="tixianDiv mT8">
                    <span style="margin-left: -10px;">在途余额：   </span>
                    <span>¥{{fixedNum(calcBookType('07'))}}</span>
                  </div>
                </div>
              </el-col>
            </el-row>
            <div class="actionDiv texC">
              <el-button type="primary" @click="pushMoney">充值</el-button>
              <el-button @click="withdrawal(dataRow,fixedNum(calcBookType('01')))">提现</el-button>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="grayBox">
            <el-row type="flex" class="p20 grayBox">
              <el-col :span="24">
                <div class=" texC">
                  <span class="mi-topT">退款备付金</span>
                  <div class="mi-Title2">¥{{fixedNum(addNum(calcBookType('02'),calcBookType('06')))}}</div>
                </div>
              </el-col>
            </el-row>
            <div class="actionDiv texC">
              <el-button type="primary" @click="pushMoney">充值</el-button>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="grayBox">
            <el-row type="flex" class="p20 grayBox">
              <el-col :span="24">
                <div class=" texC">
                  <span class="mi-topT">营销充值余额</span>
                  <div class="mi-Title2">¥{{fixedNum(calcBookType('03'))}}</div>
                </div>
              </el-col>
            </el-row>
            <div class="actionDiv texC">
              <el-button type="primary" @click="pushMoney">充值</el-button>
            </div>
          </div>
        </el-col>
      </el-row>

      <el-divider></el-divider>

      <el-row type="flex" justify="space-between" style="margin-bottom: 20px">
        <div>资金操作记录</div>
        <div class="lookAll"><span @click="getDataList">刷新</span>  |  <span @click="lookAll">查看全部</span></div>
      </el-row>

      <div class="avue-crud">
        <el-table :data="dataList" border v-loading="dataListLoading">
          <el-table-column type="index" header-align="center" align="center" label="序号">
          </el-table-column>
          <el-table-column prop="createdTime" header-align="center" align="center" label="操作日期">
          </el-table-column>
          <el-table-column prop="operatorName" header-align="center" align="center" label="操作人">
          </el-table-column>
          <el-table-column prop="actionType" header-align="center" align="center" label="操作类型">
            <template slot-scope="scope">
              {{scope.row.actionType==0?'充值':scope.row.actionType==1?'提现':'未知'}}
            </template>
          </el-table-column>
          <el-table-column prop="actionAmt" header-align="center" align="center" label="操作金额">
          </el-table-column>
          <el-table-column prop="orderStatus" header-align="center" align="center" label="订单状态">
            <template slot-scope="scope">
              {{scope.row.orderStatus==0?'已下单':scope.row.orderStatus==1?'通道处理中':scope.row.orderStatus==2?'通道处理完成':scope.row.orderStatus==3?'账户处理中':scope.row.orderStatus==4?'已完成':scope.row.orderStatus==5?'已关闭':scope.row.orderStatus==6?'已失败':'未知'}}
            </template>
          </el-table-column>
        </el-table>
      </div>

      <!--提现-->
      <table-form v-if="addOrUpdateVisible" ref="addOrUpdate" @refreshDataList="getDataList"></table-form>
    </basic-container>

  </div>
</template>

<script>
  import {
    fetchListMF,
  } from '@/api/account/acctinfomain'

  import {
    fetchListM,
  } from '@/api/order/orderlogfund'

  import {
    remote
  } from '@/api/admin/dict'
  import {
    getPTSelectDic
  } from '@/api/core/coreorganinfo'

  import tableForm from './withdrawal-form'

  import {
    mapGetters, mapState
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
        dataRow:{},
      }
    },
    components:{
      tableForm
    },
    created() {
      this.getDataList();
      this.getDict();
    },
    computed: {
      ...mapState({
        userInfo: (state) => state.user.userInfo,
      }),
    },
    methods: {
      addNum(num1,num2){
        if(!num1){
          num1=0
        }
        if(!num2){
          num2=0
        }
        const arr = [num1, num2]
        const fieldArr = []
        for (var i = 0; i < arr.length; i++) {
          var m, field;
          try {
            field = arr[i].toString().split('.')[1].length;
          } catch (e) {
            field = 0;
          }
          fieldArr.push(field)
        }
        m = Math.pow(10, Math.max(...fieldArr));
        let add = 0
        arr.forEach(function (item) {
          add = add + item * m
        })
        let sum = Math.round(add) / m
        return sum
      },
      lookAll(){
        this.$router.push('/order/orderlogfund/merchant/index')
      },
      pushMoney(){
        this.$message.warning('敬请期待！')
      },
      withdrawal(data,yue){
        this.addOrUpdateVisible = true
        this.$nextTick(() => {
          this.$refs.addOrUpdate.init(data,yue)
        })
      },
      fixedNum(s,n){//固定两位小数并格式化
        if(!s){
          return 0.00
        }
        n = n > 0 && n <= 20 ? n : 2;
        s = parseFloat((s + "").replace(/[^\d\.-]/g, "")).toFixed(n) + "";
        let l = s.split(".")[0].split("").reverse(), r = s.split(".")[1];
        let t = "";
        for (let i = 0; i < l.length; i++) {
          t += l[i] + ((i + 1) % 3 == 0 && (i + 1) != l.length ? "," : "");
        }
        return t.split("").reverse().join("") + "." + r;
      },
      calcBookType(type){
        if(this.dataRow.children){
          //01 余额账簿 02退款备付金账簿 03营销账簿 04服务费账簿 05资金账簿 06冻结账簿 07在途账簿 字典配置
          for(let item of this.dataRow.children){
            if(type==item.bookType){
              if(item.usableAmt){
                return item.usableAmt
              }else{
                return 0.00
              }
            }
          }
        }

      },
      getDict() {
        remote('acct_main_status').then(response => {
          const code = response.data.code
          if (code === 0) {
            const _data0 = response.data.data
            this.statusData = _data0
          }
        })

        getPTSelectDic({
          type: 'M'
        }).then(res => {
          const _data1 = res.data.data;
          this.acctNoData = _data1;

        })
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
        fetchListM({
          current: this.pageIndex,
          size: this.pageSize,
        }).then(response => {
          this.dataListLoading = false
          this.dataList = response.data.data.records
        })

        fetchListMF(Object.assign({
          current: this.pageIndex,
          size: this.pageSize
        }, this.formInline)).then(response => {
          this.dataRow = response.data.data.records[0];
        })

      },
      //下载签章
      async esealDownload() {
        if (this.userInfo.organId) {
        } else {
          this.buttonloading1 = true;
        }
        if (this.userInfo.organId) {
          await this.downBlobFilePost('/account/acctesealentinfo/eseal/download', {userId: this.userInfo.organId})
        }
      },
    }
  }
</script>

<style scoped type="scss">
  .lookAll{
    font-size: 14px;
    color: #00cc8f;
    cursor: pointer;
  }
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
