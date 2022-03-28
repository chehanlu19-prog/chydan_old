<template>
  <el-dialog
    title="余额详情"
    :visible.sync="dialogVisible"
    append-to-body
    width="600px">
    <div class="dialog-content" v-loading="loading">
      <table border="1" class="table">
        <tbody>
          <tr>
            <td class="bold">户名</td>
            <td>{{banlanceData.userName}}</td>
            <td class="bold">用户号</td>
            <td>{{banlanceData.userID}}</td>
          </tr>
          <tr>
            <td class="bold">可用账户余额</td>
            <td>{{banlanceData.balance}}</td>
            <td class="bold">到账余额</td>
            <td>{{banlanceData.receivedBalance}}</td>
          </tr>
          <tr>
            <td class="bold">在途余额</td>
            <td>{{banlanceData.receivableBalance}}</td>
            <td class="bold">冻结账户余额</td>
            <td>{{banlanceData.frozenAmount}}</td>
          </tr>
          <tr>
            <td class="bold">用户类型</td>
            <td>{{userTypeObj[banlanceData.userType]}}</td>
            <td class="bold">账户状态</td>
            <td>{{statusObj[banlanceData.status]}}</td>
          </tr>
        </tbody>
      </table>
    </div>
    <span slot="footer" class="dialog-footer">
      <el-button @click="dialogVisible = false">返 回</el-button>
    </span>
</el-dialog>
</template>

<script>
import {queryAcctBanlance} from '@/api/account/acctinfomain'
export default {
  data(){
    return {
      dialogVisible:false,
      outUserId:'',
      loading:false,
      banlanceData:{},
      userTypeObj:{
        '10':'个人用户','15':'个体工商户用户','20':'企业用户','40':'匿名用户'
      },
      statusObj:{
        '10':'正常','30':'冻结','35':'止付'
      }
    }
  },
  methods:{
    open(outUserId){
      this.outUserId = outUserId
      this.dialogVisible = true
      this.getData()
    },
    getData(){
      this.loading = true
      queryAcctBanlance(this.outUserId).then(res => {
        this.loading = false
        console.log(res)
        this.banlanceData = res.data.data.data
      }).catch(() => {
        this.loading=false
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.table-title{
  padding: 10px 0;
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
}
</style>