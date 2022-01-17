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
          <el-option v-for="(item,index) in paymethodList" :key="index" :label="item.payMethName" :value="item.payMethId">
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
      <el-button type="primary" @click="dataFormSubmit()" :loading="loading">确定</el-button>
    </span>
  </el-dialog>
</template>

<script>
  import {
    
  } from '@/api/account/acctinfoelecbook'

  export default {
    data() {
      return {
        visible: false,
        dataForm: {

        },
        dataRule: {
          moeney: [
            { required: true, message: '提现金额不能为空', trigger: 'blur' },
          ],
          payMethId: [
            { required: true, message: '请选择提现方式', trigger: 'change' }
          ],
        },
        loading:false,
        paymethodList:[{
          payMethName:'银行卡',
          payMethId:'0'
        }],
        yue:''
      }
    },
    methods: {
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
