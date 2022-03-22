<template>
  <el-dialog
    title="差错详情"
    :visible.sync="dialogVisible"
    width="600px">
    <div class="dialog-content">
      <div class="table-title">基本信息</div>
      <table border="1" class="table">
        <tbody>
          <tr>
            <td class="bold">订单类别</td>
            <td>{{orderType[row.orderType]}}</td>
            <td class="bold">订单标题</td>
            <td>{{row.subject}}</td>
          </tr>
          <tr>
            <td class="bold">订单总金额</td>
            <td>{{row.orderSumAmt}}</td>
            <td class="bold">交易金额</td>
            <td>{{row.orderPayAmt}}</td>
          </tr>
          <tr>
            <td class="bold">订单总调整金额</td>
            <td>{{row.orderSumAjustAmt}}</td>
            <td class="bold">当前订单调整金额</td>
            <td>{{row.orderPayAjustAmt}}</td>
          </tr>
          <tr>
            <td class="bold">平台手续费</td>
            <td>{{row.platFeeAmt}}</td>
            <td class="bold">平台交易状态</td>
            <td>{{getTxnStatus(row.txnStatus)}}</td>
          </tr>
          <tr>
            <td class="bold">通道手续费</td>
            <td>{{row.galleryFeeAmt}}</td>
            <td class="bold">商家到账金额</td>
            <td>{{row.merchantActualAmt}}</td>
          </tr>
          <tr>
            <td class="bold">资方垫资金额</td>
            <td>{{row.funderPayAmt}}</td>
            <td class="bold">资方垫资状态</td>
            <td>{{funderPayStatus[row.funderPayStatus]}}</td>
          </tr>
          <tr>
            <td class="bold">对账状态</td>
            <td>{{reconStatus[row.reconStatus]}}</td>
            <td class="bold">落账处理状态</td>
            <td>{{chargeOffStatus[row.chargeOffStatus]}}</td>
          </tr>
          <tr v-if="row.orderType==='03'">
            <td class="bold">还款源订单号</td>
            <td>{{row.repayOriOrderId}}</td>
            <td class="bold">还款计划编号</td>
            <td>{{row.repayPlanId}}</td>
          </tr>
          <tr v-if="row.orderType==='02'">
            <td class="bold">退款源订单号</td>
            <td>{{row.refundOriOrderId}}</td>
            <td class="bold"></td>
            <td></td>
          </tr>
        </tbody>
      </table>
      <div class="table-title">异常信息</div>
      <table border="1" class="table" v-if="errDetails && errDetails.orderReconErrDtl">
        <tbody>
          <tr>
            <td></td>
            <td class="bold">{{errDetails.orderReconErrDtl[0].galleryOrderId?'通道':'分账'}}流水编号</td>
            <td class="bold">金额</td>
            <td class="bold">交易状态</td>
            <td class="bold">异常描述</td>
          </tr>
          <tr v-for="(item,index) in errDetails.orderReconErrDtl" :key="index">
            <td class="bold" :rowspan="errDetails.orderReconErrDtl.length" v-if="index===0">{{feeTypeObj[errDetails.feeType]}}</td>
            <td>{{item.galleryOrderId||item.splitOrderId}}</td>
            <td>{{item.orderAmt}}</td>
            <td>{{orderStatusObj[item.orderStatus]}}</td>
            <td :rowspan="errDetails.orderReconErrDtl.length" v-if="index===0">{{errDetails.exceMsg}}</td>
          </tr>
        </tbody>
      </table>
    </div>
    <span slot="footer" class="dialog-footer">
      <el-button type="primary" @click="handelDeal" :loading="loading">处 理</el-button>
      <el-button @click="dialogVisible = false">返 回</el-button>
    </span>
</el-dialog>
</template>

<script>
import {fetchDeal} from '@/api/error/billrecon'
export default {
  data(){
    return {
      dialogVisible:false,
      row:{},
      srcGalleryData:{},
      trgtGalleryData:{},
      loading:false,
      orderType:{
        '01':'支付',
        '02':'退款',
        '03':'还款'
      },
      funderPayStatus:{
        '1':'待垫资','2':'垫资中','3':'已垫资','4':'垫资失败','5':'已记账','6':'已通知'
      },
      reconStatus:{
        '00':'待对账','01':'对账中','02':'对账成功','03':'对账失败','04':'结算中'
      },
      chargeOffStatus:{
        '1':'待分账','2':'分账中','3':'已记账'
      },
      feeTypeObj:{
        '00':'平台服务费','01':'商户退款备付金','02':'资方放款','03':'营销放款','04':'退商户','05':'退资方','06':'退营销','07':'通道手续费'
      },
      status1:{
        '1':'已受理','2':'退款中','3':'已退款','4':'退款失败' 
      },
      status2:{
        '1':'待支付','2':'支付中','3':'已完成','4':'支付失败','5':'已取消','6':'已退款'
      },
      orderStatusObj:{
        '1':'待支付','2':'支付中','3':'支付成功','4':'支付失败'
      },
      errDetails:{}
    }
  },
  methods:{
    open(row){
      this.row = row
      this.errDetails = JSON.parse(row.errDetails)
      this.dialogVisible = true
    },
    getTxnStatus(val){
      if(this.row.orderType==='02'){
        return this.status1[val]
      }else{
        return this.status2[val]
      }
    },
    handelDeal(){
      this.$confirm('是否确定更正差错？', '', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        fetchDeal({orderDtlId:this.row.orderDtlId}).then(res => {
          this.loading = false
          this.$message({
            type: 'success',
            message: '处理成功!'
          });
        }).catch(() => {
          this.loading=false
        })
      }).catch(() => {});
    }
  }
}
</script>

<style lang="scss" scoped>
.dialog-content{
  margin-top: -20px;
}
.table-title{
  padding: 10px 0;
  font-weight: bold;
}
.table{
  border-color:#EBEEF5;
  width: 100%;
  text-align: center;
  .bold{
    font-weight: bold;
  }
}
</style>