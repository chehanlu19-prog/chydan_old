<template>
  <el-dialog
    title="提现"
    :close-on-click-modal="false"
    :visible.sync="visible">
    <el-form :model="dataForm" :rules="dataRule" ref="dataForm" @keyup.enter.native="dataFormSubmit()" label-width="110px">
      <el-form-item label="可用余额" prop="moeney">
        <span>¥ {{yue}}</span>
      </el-form-item>
      <el-form-item label="提现金额" prop="moeney">
        <el-input v-model="dataForm.moeney" placeholder="请输入提现金额"></el-input>
      </el-form-item>
      <el-form-item label="提现方式" prop="payMethId">
        <el-select :disabled="disabled" v-model="dataForm.payMethId" placeholder="请选择银行卡" style="width:100%">
          <el-option v-for="(item,index) in cardList" :key="index" :label="item.cardName" :value="item.bindLogId">
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="备注" prop="decription">
        <el-input type="textarea"
                  :rows="4"
                  placeholder="请输入内容"
                  v-model="dataForm.decription">
        </el-input>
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
    selectOrganWithdraw
  } from '@/api/account/acctinfoelecbook'
  import { mapState } from 'vuex'

  export default {
    data() {
      const validmoeney = (rule, value, callback) => {
        if(value){
          if(value){
            callback();
          }
          /*let reg = /^[A-Za-z0-9]+$/;
          if(!reg.test(value)){
            callback('请输入数字或英文字母！');
          }else{
            callback();
          }*/
        }else{
          callback('提现金额不能为空');
        }

      };
      return {
        visible: false,
        dataForm: {

        },
        dataRule: {
          moeney: [
            { required: true, message: '提现金额不能为空', trigger: 'blur' },
            { validator: validmoeney, trigger: 'blur' },
          ],
          payMethId: [
            { required: true, message: '请选择提现方式', trigger: 'change' }
          ],
        },
        loading:false,
        cardList:[],
        yue:''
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
      init(yue) {
        this.visible = true;
        this.yue = yue;
        this.$nextTick(() => {
          this.$refs['dataForm'].resetFields()
        })
      },
      // 表单提交
      dataFormSubmit() {
        this.$refs['dataForm'].validate((valid) => {
          if (valid) {
            /*putObj(this.dataForm).then(data => {
              this.$notify.success('修改成功')
              this.visible = false
              this.$emit('refreshDataList')
            }).catch(() => {
            });*/
          }
        })
      }
    }
  }
</script>
