<template>
  <el-dialog
    :title="!dataForm.id ? '新增' : '修改'"
    :close-on-click-modal="false"
    :visible.sync="visible">
    <el-form :model="dataForm" :rules="dataRule" ref="dataForm" @keyup.enter.native="dataFormSubmit()" label-width="80px">
    <el-form-item label="账户号" prop="acctNo">
      <el-input v-model="dataForm.acctNo" placeholder="账户号"></el-input>
    </el-form-item>
    <el-form-item label="电子账簿号" prop="bookNo">
      <el-input v-model="dataForm.bookNo" placeholder="电子账簿号"></el-input>
    </el-form-item>
    <el-form-item label="交易场景" prop="trxScenes">
      <el-input v-model="dataForm.trxScenes" placeholder="交易场景"></el-input>
    </el-form-item>
    <el-form-item label="订单编号" prop="orderId">
      <el-input v-model="dataForm.orderId" placeholder="订单编号"></el-input>
    </el-form-item>
    <el-form-item label="账务类型" prop="type">
      <el-input v-model="dataForm.type" placeholder="账务类型"></el-input>
    </el-form-item>
    <el-form-item label="动账方向" prop="acctDrctn">
      <el-input v-model="dataForm.acctDrctn" placeholder="动账方向"></el-input>
    </el-form-item>
    <el-form-item label="记账金额" prop="acctAmt">
      <el-input v-model="dataForm.acctAmt" placeholder="记账金额"></el-input>
    </el-form-item>
    <el-form-item label="记入余额类型：01-可用余额 02-冻结余额" prop="acctAmtType">
      <el-input v-model="dataForm.acctAmtType" placeholder="记入余额类型：01-可用余额 02-冻结余额"></el-input>
    </el-form-item>
    <el-form-item label="记账日期" prop="acctDate">
      <el-input v-model="dataForm.acctDate" placeholder="记账日期"></el-input>
    </el-form-item>
    <el-form-item label="币种" prop="currency">
      <el-input v-model="dataForm.currency" placeholder="币种"></el-input>
    </el-form-item>
    <el-form-item label="备注" prop="remark">
      <el-input v-model="dataForm.remark" placeholder="备注"></el-input>
    </el-form-item>
    <el-form-item label="创建时间" prop="createdTime">
      <el-input v-model="dataForm.createdTime" placeholder="创建时间"></el-input>
    </el-form-item>
    <el-form-item label="修改时间" prop="updatedTime">
      <el-input v-model="dataForm.updatedTime" placeholder="修改时间"></el-input>
    </el-form-item>
    <el-form-item label="源流水编号" prop="srcAcctId">
      <el-input v-model="dataForm.srcAcctId" placeholder="源流水编号"></el-input>
    </el-form-item>
    <el-form-item label="备用1" prop="reserve1">
      <el-input v-model="dataForm.reserve1" placeholder="备用1"></el-input>
    </el-form-item>
    <el-form-item label="备用2" prop="reserve2">
      <el-input v-model="dataForm.reserve2" placeholder="备用2"></el-input>
    </el-form-item>
    <el-form-item label="备用3" prop="reserve3">
      <el-input v-model="dataForm.reserve3" placeholder="备用3"></el-input>
    </el-form-item>
    <el-form-item label="备用4" prop="reserve4">
      <el-input v-model="dataForm.reserve4" placeholder="备用4"></el-input>
    </el-form-item>
    </el-form>
    <span slot="footer" class="dialog-footer">
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" @click="dataFormSubmit()" v-if="canSubmit">确定</el-button>
    </span>
  </el-dialog>
</template>

<script>
    import {getObj, addObj, putObj} from '@/api/account/acctlogtrade'

    export default {
    data () {
      return {
        visible: false,
        canSubmit: false,
        dataForm: {
          acctId: 0,
          acctNo: '',
          bookNo: '',
          trxScenes: '',
          orderId: '',
          type: '',
          acctDrctn: '',
          acctAmt: '',
          acctAmtType: '',
          acctDate: '',
          currency: '',
          remark: '',
          createdTime: '',
          updatedTime: '',
          srcAcctId: '',
          reserve1: '',
          reserve2: '',
          reserve3: '',
          reserve4: ''
        },
        dataRule: {
          acctNo: [
            { required: true, message: '账户号不能为空', trigger: 'blur' }
          ],
          bookNo: [
            { required: true, message: '电子账簿号不能为空', trigger: 'blur' }
          ],
          trxScenes: [
            { required: true, message: '交易场景不能为空', trigger: 'blur' }
          ],
          orderId: [
            { required: true, message: '订单编号不能为空', trigger: 'blur' }
          ],
          type: [
            { required: true, message: '账务类型不能为空', trigger: 'blur' }
          ],
          acctDrctn: [
            { required: true, message: '动账方向不能为空', trigger: 'blur' }
          ],
          acctAmt: [
            { required: true, message: '记账金额不能为空', trigger: 'blur' }
          ],
          acctAmtType: [
            { required: true, message: '记入余额类型：01-可用余额 02-冻结余额不能为空', trigger: 'blur' }
          ],
          acctDate: [
            { required: true, message: '记账日期不能为空', trigger: 'blur' }
          ],
          currency: [
            { required: true, message: '币种不能为空', trigger: 'blur' }
          ],
          remark: [
            { required: true, message: '备注不能为空', trigger: 'blur' }
          ],
          createdTime: [
            { required: true, message: '创建时间不能为空', trigger: 'blur' }
          ],
          updatedTime: [
            { required: true, message: '修改时间不能为空', trigger: 'blur' }
          ],
          srcAcctId: [
            { required: true, message: '源流水编号不能为空', trigger: 'blur' }
          ],
          reserve1: [
            { required: true, message: '备用1不能为空', trigger: 'blur' }
          ],
          reserve2: [
            { required: true, message: '备用2不能为空', trigger: 'blur' }
          ],
          reserve3: [
            { required: true, message: '备用3不能为空', trigger: 'blur' }
          ],
          reserve4: [
            { required: true, message: '备用4不能为空', trigger: 'blur' }
          ]
        }
      }
    },
    methods: {
      init (id) {
        this.dataForm.acctId = id || 0;
        this.visible = true;
        this.canSubmit = true;
        this.$nextTick(() => {
          this.$refs['dataForm'].resetFields()
          if (this.dataForm.acctId) {
            getObj(this.dataForm.acctId).then(response => {
                this.dataForm = response.data.data
            })
          }
        })
      },
      // 表单提交
      dataFormSubmit () {
        this.$refs['dataForm'].validate((valid) => {
          if (valid) {
            this.canSubmit = false;
            if (this.dataForm.acctId) {
                putObj(this.dataForm).then(data => {
                    this.$notify.success('修改成功')
                    this.visible = false
                    this.$emit('refreshDataList')
                }).catch(() => {
                    this.canSubmit = true;
                });
            } else {
                addObj(this.dataForm).then(data => {
                    this.$notify.success('添加成功')
                    this.visible = false
                    this.$emit('refreshDataList')
                }).catch(() => {
                    this.canSubmit = true;
                });
            }
          }
        })
      }
    }
  }
</script>
