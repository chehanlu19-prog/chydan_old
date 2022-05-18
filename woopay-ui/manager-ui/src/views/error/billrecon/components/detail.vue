<template>
  <el-dialog
    title="差错详情"
    :visible.sync="dialogVisible"
    width="800px">
    <div class="dialog-content">
      <div class="table-title">基本信息</div>
      <table class="table">
        <tbody>
          <tr>
            <td class="bold">订单类别</td>
            <td>{{orderType[row.orderType]}}</td>
            <td class="bold">订单标题</td>
            <td>{{row.subject}}</td>
          </tr>
          <tr>
            <td class="bold">订单总金额</td>
            <td>{{row.orderSumAmt  | changePrice}}</td>
            <td class="bold">交易金额</td>
            <td>{{row.orderPayAmt  | changePrice}}</td>
          </tr>
          <tr>
            <td class="bold">订单总调整金额</td>
            <td>{{row.orderSumAjustAmt  | changePrice}}</td>
            <td class="bold">当前订单调整金额</td>
            <td>{{row.orderPayAjustAmt  | changePrice}}</td>
          </tr>
          <tr>
            <td class="bold">平台服务费</td>
            <td>{{row.platFeeAmt | changePrice}}</td>
            <td class="bold">平台交易状态</td>
            <td>{{getTxnStatus(row.txnStatus)}}</td>
          </tr>
          <tr>
            <td class="bold">通道手续费</td>
            <td>{{row.galleryFeeAmt | changePrice}}</td>
            <td class="bold">商家到账金额</td>
            <td>{{row.merchantActualAmt | changePrice}}</td>
          </tr>
          <tr>
            <td class="bold">资方垫资金额</td>
            <td>{{row.funderPayAmt | changePrice}}</td>
            <td class="bold">资方垫资状态</td>
            <td>{{funderPayStatus[row.funderPayStatus] || row.funderPayStatus}}</td>
          </tr>
          <tr>
            <td class="bold">对账状态</td>
            <td>{{reconStatus[row.reconStatus] || row.reconStatus}}</td>
            <td class="bold">落账处理状态</td>
            <td>{{chargeOffStatus[row.chargeOffStatus] || row.chargeOffStatus}}</td>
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
            <td class="bold">退款类型</td>
            <td>{{row.refundType=='00'?'退支付':'退还款'}}</td>
          </tr>
        </tbody>
      </table>
      <div class="table-title">异常信息</div>
      <table class="table" v-if="errDetails && errDetails.length">
        <thead>
          <tr>
            <td class="bold line">
              <span>类别</span>
              <span>费项</span>
            </td>
            <td class="bold">{{errDetails[0].orderReconErrDtl && (errDetails[0].orderReconErrDtl[0].galleryOrderId?'通道':'分账')}}流水编号</td>
            <td class="bold">金额</td>
            <td class="bold">交易状态</td>
            <td class="bold">异常描述</td>
          </tr>
        </thead>
        <tbody v-for="(detail,index) in errDetails" :key="index">
          <tr v-for="(item,index) in detail.orderReconErrDtl" :key="index" v-show="detail.orderReconErrDtl">
            <td class="bold" :rowspan="detail.orderReconErrDtl.length" v-if="index===0">{{feeTypeObj[detail.feeType]}}</td>
            <td>{{item.galleryOrderId||item.splitOrderId}}</td>
            <td>{{item.orderAmt | changePrice}}</td>
            <td>{{orderStatusObjList[row.orderType][detail.feeType][item.orderStatus]||item.orderStatus}}</td>
            <td :rowspan="detail.orderReconErrDtl.length" v-if="index===0">{{detail.exceMsg}}</td>
          </tr>
          <tr v-show="!detail.orderReconErrDtl">
            <td class="bold">{{feeTypeObj[detail.feeType]}}</td>
            <td></td>
            <td></td>
            <td></td>
            <td >{{detail.exceMsg}}</td>
          </tr>
        </tbody>
      </table>
    </div>
    <span slot="footer" class="dialog-footer">
      <el-button type="primary" @click="handelDeal" :loading="loading" v-if="row.handlerStatus!=='02'">处 理</el-button>
      <el-button @click="dialogVisible = false">返 回</el-button>
    </span>
</el-dialog>
</template>

<script>
import {fetchDeal} from '@/api/error/billrecon'
import {changePrice} from '@/filters/index'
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
        '00':'平台服务费','01':'退款备付金','02':'资方垫资金额','03':'订单总调整金额','04':'退商户','05':'资方垫资金额','06':'订单总调整金额','07':'通道手续费', '99':'交易金额'
      },
      status1:{
        '1':'已受理','2':'退款中','3':'已退款','4':'退款失败' 
      },
      status2:{
        '1':'待支付','2':'支付中','3':'已完成','4':'支付失败','5':'已取消','6':'已退款','7':'退款中'
      },
      orderStatusObj:{
        '1':'待支付','2':'支付中','3':'支付成功','4':'支付失败'
      },
      orderStatusObjList:{
        '01':{
          '99':{ '1':'待支付','2':'支付中','3':'已完成','4':'支付失败','5':'已取消','6':'已退款','7':'退款中' },
          '00':{ '1':'待分账','2':'分账中','3':'分账成功','4':'分账失败','5':'已记账' },
          '01':{ '1':'待分账','2':'分账中','3':'分账成功','4':'分账失败','5':'已记账' },
          '02':{ '1':'待垫资','2':'垫资中','3':'已垫资','4':'垫资失败','5':'已记账','6':'已通知' },
          '03':{ '1':'待分账','2':'分账中','3':'分账成功','4':'分账失败','5':'已记账' },
        },
        '03':{
          '99':{ '1':'待支付','2':'支付中','3':'已完成','4':'支付失败','5':'已取消','6':'已退款','7':'退款中' },
          '03':{ '1':'待分账','2':'分账中','3':'分账成功','4':'分账失败','5':'已记账' },
        },
        '02':{
          '99':{ '1':'已受理','2':'退款中','3':'已退款','4':'退款失败' },
          '03':{ '1':'待分账','2':'分账中','3':'分账成功','4':'分账失败','5':'已记账' },
          '05':{ '1':'待垫资','2':'垫资中','3':'已垫资','4':'垫资失败','5':'已记账','6':'已通知' },
          '06':{ '1':'待分账','2':'分账中','3':'分账成功','4':'分账失败','5':'已记账' },
        },
      },
      errDetails:{}
    }
  },
  filters:{
    changePrice(key){
      return changePrice(key)
    }
  },
  methods:{
    open(row){
      this.row = row
      this.errDetails = JSON.parse(row.errDetails)
      console.log(this.errDetails)
      this.dialogVisible = true
    },
    getTxnStatus(val){
      if(this.row.orderType==='02'){
        return this.status1[val] || val
      }else{
        return this.status2[val] || val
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
          this.$emit('getList')
          this.dialogVisible = false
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
  // border-color:#ebeef5;
  border-collapse:inherit;
  // border-style: solid;
  // border-width: 1px;
  border-left: 1px solid;
  border-top: 1px solid;
  width: 100%;
  text-align: center;
  tr{
    height: 39px;
  }
  td{
    width: 150px;
    border-color:#606266;
    border-right: 1px solid;
    border-bottom: 1px solid;
  }
  .bold{
    font-weight: bold;
    background-color: #FAFAFA;
  }
  .red{
    color: red;
  }
  .line{
    position: relative;
    overflow: hidden;
    span{
      display: block;
    }
    &>:nth-child(1){
      text-align: right;
      padding-right: 15px;
    }
    &>:nth-child(2){
      text-align: left;
      padding-left: 15px;
    }
    &::after{
      display: block;
      content: '';
      width: 200px;
      height: 1px;
      background-color: #606266;
      position: absolute;
      top: 20px;
      left: -3px;
      transform: rotate(11deg);
    }
  }
}
</style>