<template>
  <el-dialog
    :title="!dataForm.id ? '新增' : '修改'"
    :close-on-click-modal="false"
    :visible.sync="visible">
    <el-form :model="dataForm" :rules="dataRule" ref="dataForm" @keyup.enter.native="dataFormSubmit()" label-width="80px">
    <el-form-item label="外部订单编号" prop="outOrderId">
      <el-input v-model="dataForm.outOrderId" placeholder="外部订单编号"></el-input>
    </el-form-item>
    <el-form-item label="操作类型:0-充值  1-提现" prop="actionType">
      <el-input v-model="dataForm.actionType" placeholder="操作类型:0-充值  1-提现"></el-input>
    </el-form-item>
    <el-form-item label="请求日期:yyyyMMdd" prop="requestDate">
      <el-input v-model="dataForm.requestDate" placeholder="请求日期:yyyyMMdd"></el-input>
    </el-form-item>
    <el-form-item label="请求时间:HHmmss" prop="requestTime">
      <el-input v-model="dataForm.requestTime" placeholder="请求时间:HHmmss"></el-input>
    </el-form-item>
    <el-form-item label="所属源类型" prop="blngSrcTp">
      <el-input v-model="dataForm.blngSrcTp" placeholder="所属源类型"></el-input>
    </el-form-item>
    <el-form-item label="做属源编号" prop="blngSrcId">
      <el-input v-model="dataForm.blngSrcId" placeholder="做属源编号"></el-input>
    </el-form-item>
    <el-form-item label="账户编号" prop="acctNo">
      <el-input v-model="dataForm.acctNo" placeholder="账户编号"></el-input>
    </el-form-item>
    <el-form-item label="账簿号" prop="bookNo">
      <el-input v-model="dataForm.bookNo" placeholder="账簿号"></el-input>
    </el-form-item>
    <el-form-item label="操作金额" prop="actionAmt">
      <el-input v-model="dataForm.actionAmt" placeholder="操作金额"></el-input>
    </el-form-item>
    <el-form-item label="手续费" prop="feeAmt">
      <el-input v-model="dataForm.feeAmt" placeholder="手续费"></el-input>
    </el-form-item>
    <el-form-item label="绑定银行账户编号" prop="bkAcctId">
      <el-input v-model="dataForm.bkAcctId" placeholder="绑定银行账户编号"></el-input>
    </el-form-item>
    <el-form-item label="银行账户号" prop="bkAcctNo">
      <el-input v-model="dataForm.bkAcctNo" placeholder="银行账户号"></el-input>
    </el-form-item>
    <el-form-item label="币种" prop="currency">
      <el-input v-model="dataForm.currency" placeholder="币种"></el-input>
    </el-form-item>
    <el-form-item label="订单状态:0-已下单 1-通道处理中 2-通道处理完成 3-账户处理中 4-已完成" prop="orderStatus">
      <el-input v-model="dataForm.orderStatus" placeholder="订单状态:0-已下单 1-通道处理中 2-通道处理完成 3-账户处理中 4-已完成"></el-input>
    </el-form-item>
    <el-form-item label="订单状态备注" prop="orderStatusDesc">
      <el-input v-model="dataForm.orderStatusDesc" placeholder="订单状态备注"></el-input>
    </el-form-item>
    <el-form-item label="资金状态" prop="fundStatus">
      <el-input v-model="dataForm.fundStatus" placeholder="资金状态"></el-input>
    </el-form-item>
    <el-form-item label="操作来源" prop="operatorSource">
      <el-input v-model="dataForm.operatorSource" placeholder="操作来源"></el-input>
    </el-form-item>
    <el-form-item label="操作者编号" prop="operatorId">
      <el-input v-model="dataForm.operatorId" placeholder="操作者编号"></el-input>
    </el-form-item>
    <el-form-item label="操作者名称" prop="operatorName">
      <el-input v-model="dataForm.operatorName" placeholder="操作者名称"></el-input>
    </el-form-item>
    <el-form-item label="对账状态:0-未对账 1-已对账" prop="reconStatus">
      <el-input v-model="dataForm.reconStatus" placeholder="对账状态:0-未对账 1-已对账"></el-input>
    </el-form-item>
    <el-form-item label="对账日期yyyyMMdd" prop="reconDate">
      <el-input v-model="dataForm.reconDate" placeholder="对账日期yyyyMMdd"></el-input>
    </el-form-item>
    <el-form-item label="创建时间" prop="createdTime">
      <el-input v-model="dataForm.createdTime" placeholder="创建时间"></el-input>
    </el-form-item>
    <el-form-item label="最后更新时间" prop="updatedTime">
      <el-input v-model="dataForm.updatedTime" placeholder="最后更新时间"></el-input>
    </el-form-item>
    <el-form-item label="删除标记:0-未删除  1-删除" prop="deletedFlag">
      <el-input v-model="dataForm.deletedFlag" placeholder="删除标记:0-未删除  1-删除"></el-input>
    </el-form-item>
    <el-form-item label="备注" prop="remark">
      <el-input v-model="dataForm.remark" placeholder="备注"></el-input>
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
    import {getObj, addObj, putObj} from '@/api/order/orderlogfund'

    export default {
    data () {
      return {
        visible: false,
        canSubmit: false,
        dataForm: {
          orderId: 0,
          outOrderId: '',
          actionType: '',
          requestDate: '',
          requestTime: '',
          blngSrcTp: '',
          blngSrcId: '',
          acctNo: '',
          bookNo: '',
          actionAmt: '',
          feeAmt: '',
          bkAcctId: '',
          bkAcctNo: '',
          currency: '',
          orderStatus: '',
          orderStatusDesc: '',
          fundStatus: '',
          operatorSource: '',
          operatorId: '',
          operatorName: '',
          reconStatus: '',
          reconDate: '',
          createdTime: '',
          updatedTime: '',
          deletedFlag: '',
          remark: '',
          reserve1: '',
          reserve2: '',
          reserve3: '',
          reserve4: ''
        },
        dataRule: {
          outOrderId: [
            { required: true, message: '外部订单编号不能为空', trigger: 'blur' }
          ],
          actionType: [
            { required: true, message: '操作类型:0-充值  1-提现不能为空', trigger: 'blur' }
          ],
          requestDate: [
            { required: true, message: '请求日期:yyyyMMdd不能为空', trigger: 'blur' }
          ],
          requestTime: [
            { required: true, message: '请求时间:HHmmss不能为空', trigger: 'blur' }
          ],
          blngSrcTp: [
            { required: true, message: '所属源类型不能为空', trigger: 'blur' }
          ],
          blngSrcId: [
            { required: true, message: '做属源编号不能为空', trigger: 'blur' }
          ],
          acctNo: [
            { required: true, message: '账户编号不能为空', trigger: 'blur' }
          ],
          bookNo: [
            { required: true, message: '账簿号不能为空', trigger: 'blur' }
          ],
          actionAmt: [
            { required: true, message: '操作金额不能为空', trigger: 'blur' }
          ],
          feeAmt: [
            { required: true, message: '手续费不能为空', trigger: 'blur' }
          ],
          bkAcctId: [
            { required: true, message: '绑定银行账户编号不能为空', trigger: 'blur' }
          ],
          bkAcctNo: [
            { required: true, message: '银行账户号不能为空', trigger: 'blur' }
          ],
          currency: [
            { required: true, message: '币种不能为空', trigger: 'blur' }
          ],
          orderStatus: [
            { required: true, message: '订单状态:0-已下单 1-通道处理中 2-通道处理完成 3-账户处理中 4-已完成不能为空', trigger: 'blur' }
          ],
          orderStatusDesc: [
            { required: true, message: '订单状态备注不能为空', trigger: 'blur' }
          ],
          fundStatus: [
            { required: true, message: '资金状态不能为空', trigger: 'blur' }
          ],
          operatorSource: [
            { required: true, message: '操作来源不能为空', trigger: 'blur' }
          ],
          operatorId: [
            { required: true, message: '操作者编号不能为空', trigger: 'blur' }
          ],
          operatorName: [
            { required: true, message: '操作者名称不能为空', trigger: 'blur' }
          ],
          reconStatus: [
            { required: true, message: '对账状态:0-未对账 1-已对账不能为空', trigger: 'blur' }
          ],
          reconDate: [
            { required: true, message: '对账日期yyyyMMdd不能为空', trigger: 'blur' }
          ],
          createdTime: [
            { required: true, message: '创建时间不能为空', trigger: 'blur' }
          ],
          updatedTime: [
            { required: true, message: '最后更新时间不能为空', trigger: 'blur' }
          ],
          deletedFlag: [
            { required: true, message: '删除标记:0-未删除  1-删除不能为空', trigger: 'blur' }
          ],
          remark: [
            { required: true, message: '备注不能为空', trigger: 'blur' }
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
        this.dataForm.orderId = id || 0;
        this.visible = true;
        this.canSubmit = true;
        this.$nextTick(() => {
          this.$refs['dataForm'].resetFields()
          if (this.dataForm.orderId) {
            getObj(this.dataForm.orderId).then(response => {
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
            if (this.dataForm.orderId) {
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
