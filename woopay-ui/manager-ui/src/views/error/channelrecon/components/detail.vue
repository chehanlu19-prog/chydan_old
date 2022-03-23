<template>
  <el-dialog
    title="差错详情"
    :visible.sync="dialogVisible"
    width="600px">
    <div class="dialog-content">
      <table border="1" class="table">
        <tbody>
          <tr style="width:100px">
            <td></td>
            <td class="bold">通道数据</td>
            <td class="bold">平台数据</td>
          </tr>
          <tr>
            <td class="bold">通道流水号</td>
            <td>{{trgtGalleryData.trgtGalleryOrderId}}</td>
            <td>{{srcGalleryData.srcGalleryOrderId}}</td>
          </tr>
          <!-- <tr>
            <td class="bold">通道手续费</td>
            <td>{{trgtGalleryData.trgtGalleryFeeAmt}}</td>
            <td>{{srcGalleryData.srcGalleryFeeAmt}}</td>
          </tr> -->
          <tr>
            <td class="bold">交易金额</td>
            <td>{{trgtGalleryData.trgtTrxAmt}}</td>
            <td>{{srcGalleryData.srcTrxAmt}}</td>
          </tr>
          <tr>
            <td class="bold">交易状态</td>
            <td>{{trgtGalleryData.trgtTrxStatus?statusObj[trgtGalleryData.trgtTrxStatus]:''}}</td>
            <td>{{srcGalleryData.srcTrxStatus?statusObj[srcGalleryData.srcTrxStatus]:''}}</td>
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
import {fetchDeal} from '@/api/error/channelrecon'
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
  methods:{
    open(row){
      this.row = row
      console.log(row)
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
  border-color:#EBEEF5;
  width: 100%;
  text-align: center;
  .bold{
    font-weight: bold;
  }
}
</style>