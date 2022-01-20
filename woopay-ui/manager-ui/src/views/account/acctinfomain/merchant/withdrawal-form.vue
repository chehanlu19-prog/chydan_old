<template>
  <el-dialog
    title="提现"
    :close-on-click-modal="false"
    :visible.sync="visible">
    <el-form :model="dataForm" :rules="dataRule" ref="dataForm" @keyup.enter.native="dataFormSubmit()" label-width="110px">
      <el-form-item label="可用余额" prop="money">
        <span>¥ {{yue}}</span>
      </el-form-item>
      <el-form-item label="提现金额" prop="amt">
        <el-input v-model="dataForm.amt" placeholder="请输入提现金额"></el-input>
      </el-form-item>
      <el-form-item label="提现方式" prop="bindLogId">
        <el-select  v-model="dataForm.bindLogId" placeholder="请选择银行卡" style="width:100%">
          <el-option v-for="(item,index) in cardList" :key="index" :label="item.cardName" :value="item.bindLogId">
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="到账时间" prop="withdrawType">
        <el-select  v-model="dataForm.withdrawType" placeholder="请选择到账时间" style="width:100%">
          <el-option  :label="dataForm.acctType=='00'?'快速到账（企业提现 2元/笔）':'快速到账（个体户提现 0.4元/笔）'" value="0"></el-option>
          <el-option  :label="dataForm.acctType=='00'?'普通到账（企业提现 1元/笔）':'普通到账（个体户提现 0.2元/笔）'" value="1"></el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="备注" prop="remark">
        <el-input type="textarea" :rows="4" placeholder="请输入内容" v-model="dataForm.remark"></el-input>
      </el-form-item>

    </el-form>
    <span slot="footer" class="dialog-footer">
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" @click="dataFormSubmit" :loading="loading">确定</el-button>
    </span>
  </el-dialog>
</template>

<script>
  import {
    selectOrganWithdraw,withdraw
  } from '@/api/account/acctinfoelecbook'
  import { mapState } from 'vuex'

  export default {
    data() {
      let that = this;
      const validamt = (rule, value, callback) => {
        if(value){
          let reg = /^(?!0+(?:\.0+)?$)(?:[1-9]\d*|0)(?:\.\d{1,2})?$/;
          if(!reg.test(value)){
            callback('请输入最多两位小数的有效数字，并且大于0');
          }else{
            if(Number(value)>Number(that.yue)){
              callback('请注意提现金额不超过余额');
            }else{
              callback()
            }
          }
        }else{
          callback('提现金额不能为空');
        }
      };
      return {
        visible: false,
        dataForm: {
          blngSrcTp: "",
          blngSrcId: "",
          acctNo: "",
          bindLogId:'',
          amt:'',
          withdrawType:'',
          money:'',
          remark:''
        },
        dataRule: {
          amt: [
            { required: true, message: '提现金额不能为空', trigger: 'blur' },
            { validator: validamt, trigger: 'blur' },
          ],
          bindLogId: [
            { required: true, message: '请选择提现方式', trigger: 'change' }
          ],
          withdrawType: [
            { required: true, message: '请选择到账时间', trigger: 'change' }
          ],
          remark:[
            { required: false, message: '', trigger: 'blur' },
            {max:255,message: '备注长度错误，最大长度为255位'}
          ]
        },
        loading:false,
        cardList:[],
        yue:0
      }
    },
    created() {
      this.getOrganWithdraw()
    },
    computed: {
      ...mapState({
        userInfo: (state) => state.user.userInfo,
      }),
    },
    methods: {
      getOrganWithdraw(){
        selectOrganWithdraw({
          blngSrcTp: this.userInfo.organType,
          blngSrcId: this.userInfo.organId
        }).then(response => {
          const code = response.data.code
          if (code === 0) {
            if(response.data.data){
              this.cardList = response.data.data || [];
            }
          }
        })
      },
      init(data,yue) {
        this.dataForm.blngSrcTp = data.blngSrcTp;
        this.dataForm.blngSrcId = data.blngSrcId;
        this.dataForm.acctNo = data.acctNo;
        this.dataForm.acctType = data.acctType;
        this.yue = yue;
        this.visible = true;
        this.$nextTick(() => {
          this.$refs['dataForm'].resetFields()
        })
      },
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
      // 表单提交
      dataFormSubmit() {
        this.$refs['dataForm'].validate((valid) => {
          if (valid) {
            this.loading = true;
            withdraw({
              content: {
                blngSrcTp: this.dataForm.blngSrcTp,
                blngSrcId: this.dataForm.blngSrcId,
                acctNo: this.dataForm.acctNo,
                amt: this.dataForm.amt,
                operatorSource: "1",
                bindLogId: this.dataForm.bindLogId,
                withdrawType: this.dataForm.withdrawType,
                remark: this.dataForm.remark
              },
              reqDate: this.getCurrentTime(1),
              reqTime: this.getCurrentTime(2),
            }).then(res => {
              if(res.data.code=='10000'){
                if(res.data.content){
                  let ret = res.data.content;
                  this.$message.success(ret.message);
                }
              }else{
                this.$message.error(res.data.subMsg)
              }
              this.visible = false;
              this.loading = false;
              this.$emit('refreshDataList')
            }).catch(() => {
              this.loading = false;
            });
          }
        })
      }
    }
  }
</script>
