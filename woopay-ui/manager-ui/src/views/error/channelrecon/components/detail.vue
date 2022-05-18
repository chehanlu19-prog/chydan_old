<template>
  <el-dialog
    title="差错详情"
    :visible.sync="dialogVisible"
    width="800px">
    <div class="dialog-content">
      <table class="table">
        <tbody>
          <tr style="width:100px">
            <td class="bold"></td>
            <td class="bold">通道数据</td>
            <td class="bold">平台数据</td>
          </tr>
          <tr>
            <td :class="{'red':compareVal('GalleryOrderId')}" class="bold">通道流水号</td>
            <td :class="{'red':compareVal('GalleryOrderId')}">{{trgtGalleryData.trgtGalleryOrderId}}</td>
            <td :class="{'red':compareVal('GalleryOrderId')}">{{srcGalleryData.srcGalleryOrderId}}</td>
          </tr>
          <!-- <tr>
            <td class="bold">通道手续费</td>
            <td>{{trgtGalleryData.trgtGalleryFeeAmt}}</td>
            <td>{{srcGalleryData.srcGalleryFeeAmt}}</td>
          </tr> -->
          <tr>
            <td :class="{'red':compareVal('TrxAmt')}" class="bold">交易金额</td>
            <td :class="{'red':compareVal('TrxAmt')}">{{trgtGalleryData.trgtTrxAmt | changePrice}}</td>
            <td :class="{'red':compareVal('TrxAmt')}">{{srcGalleryData.srcTrxAmt | changePrice}}</td>
          </tr>
          <tr>
            <td :class="{'red':compareVal('TrxStatus')}" class="bold">交易状态</td>
            <td :class="{'red':compareVal('TrxStatus')}">{{trgtGalleryData.trgtTrxStatus?statusObj[trgtGalleryData.trgtTrxStatus]:''}}</td>
            <td :class="{'red':compareVal('TrxStatus')}">{{srcGalleryData.srcTrxStatus?statusObj[srcGalleryData.srcTrxStatus]:''}}</td>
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
import {fetchDeal} from '@/api/error/channelrecon'
import {changePrice} from '@/filters/index'
export default {
  data(){
    return {
      dialogVisible:false,
      row:{},
      srcGalleryData:{
        srcGalleryOrderId: '',
        srcGalleryFeeAmt: '',
        srcTrxAmt: '',
        srcTrxStatus: '',
      },
      trgtGalleryData:{
        trgtGalleryOrderId: '',
        trgtGalleryFeeAmt: '',
        trgtTrxAmt: '',
        trgtTrxStatus: '',
      },
      loading:false,
      statusObj:{
        '1':'待支付','2':'支付中','3':'支付成功','4':'支付失败'
      }
    }
  },
  filters:{
    changePrice(key){
      if(key || key == '0'){
        return changePrice(key)
      }else{
        return ''
      }
    }
  },
  methods:{
    compareVal(name){
      return !(this.trgtGalleryData['trgt'+name] === this.srcGalleryData['src'+name])
    },
    open(row){
      this.row = row
      if(row.srcGalleryData){
        this.srcGalleryData = JSON.parse(JSON.parse(row.srcGalleryData))
      }else{
        this.srcGalleryData = {
          srcGalleryOrderId: '',
          srcGalleryFeeAmt: '',
          srcTrxAmt: '',
          srcTrxStatus: '',
        }
      }
      console.log(this.srcGalleryData)
      if(row.trgtGalleryData){
        this.trgtGalleryData = JSON.parse(JSON.parse(row.trgtGalleryData))
      }else{
        this.trgtGalleryData = {
          trgtGalleryOrderId: '',
          trgtGalleryFeeAmt: '',
          trgtTrxAmt: '',
          trgtTrxStatus: '',
        }
      }
      this.dialogVisible = true
    },
    handelDeal(){
      this.$confirm('是否确定更正差错？', '', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        fetchDeal({galleryDtlErrId:this.row.galleryDtlErrId,handlerStatus:'02'}).then(res => {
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
.table{
  // border-color:#ebeef5;
  width: 100%;
  text-align: center;
  border-collapse:inherit;
  // border-style: solid;
  // border-width: 1px;
  border-left: 1px solid;
  border-top: 1px solid;
  border-color:#606266;
  tr{
    height: 39px;
  }
  td{
    // border-style: solid;
    // border-width: 1px;
    border-color:#606266;
    border-bottom: 1px solid;
    border-right: 1px solid;
    width: 150px;
  }
  .bold{
    font-weight: bold;
    background-color: #FAFAFA;
  }
  .red{
    color: red;
    border-color:#606266;
  }
}
</style>