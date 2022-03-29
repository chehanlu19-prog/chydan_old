<template>
  <el-dialog
    :title="!dataForm.id ? '新增' : '修改'"
    :close-on-click-modal="false"
    :visible.sync="visible">
    <el-form :model="dataForm" :rules="dataRule" ref="dataForm" @keyup.enter.native="dataFormSubmit()" label-width="80px">
    <el-form-item label="订单ID" prop="orderId">
      <el-input v-model="dataForm.orderId" placeholder="订单ID"></el-input>
    </el-form-item>
    <el-form-item label="外部订单ID" prop="outOrderId">
      <el-input v-model="dataForm.outOrderId" placeholder="外部订单ID"></el-input>
    </el-form-item>
    <el-form-item label="分期合同ID" prop="tsContractId">
      <el-input v-model="dataForm.tsContractId" placeholder="分期合同ID"></el-input>
    </el-form-item>
    <el-form-item label="分期合同名称" prop="tsContractName">
      <el-input v-model="dataForm.tsContractName" placeholder="分期合同名称"></el-input>
    </el-form-item>
    <el-form-item label="分期合同状态:01-签署中,02-已完成,03-签署失败" prop="tsContractStatus">
      <el-input v-model="dataForm.tsContractStatus" placeholder="分期合同状态:01-签署中,02-已完成,03-签署失败"></el-input>
    </el-form-item>
    <el-form-item label="分期合同生效日期" prop="tsValidDate">
      <el-input v-model="dataForm.tsValidDate" placeholder="分期合同生效日期"></el-input>
    </el-form-item>
    <el-form-item label="分期合同失效日期" prop="tsInvalidDate">
      <el-input v-model="dataForm.tsInvalidDate" placeholder="分期合同失效日期"></el-input>
    </el-form-item>
    <el-form-item label="分期合同文件编号" prop="tsContractFileId">
      <el-input v-model="dataForm.tsContractFileId" placeholder="分期合同文件编号"></el-input>
    </el-form-item>
    <el-form-item label="分期合同文件名称" prop="tsContractFileName">
      <el-input v-model="dataForm.tsContractFileName" placeholder="分期合同文件名称"></el-input>
    </el-form-item>
    <el-form-item label="分期合同文件桶名" prop="tsBucketName">
      <el-input v-model="dataForm.tsBucketName" placeholder="分期合同文件桶名"></el-input>
    </el-form-item>
    <el-form-item label="分期合同下载状态：01未下载,02已下载" prop="tsDownloadType">
      <el-input v-model="dataForm.tsDownloadType" placeholder="分期合同下载状态：01未下载,02已下载"></el-input>
    </el-form-item>
    <el-form-item label="分期合同下载错误描述" prop="tsDownloadErrDesc">
      <el-input v-model="dataForm.tsDownloadErrDesc" placeholder="分期合同下载错误描述"></el-input>
    </el-form-item>
    <el-form-item label="转让合同id" prop="apContractId">
      <el-input v-model="dataForm.apContractId" placeholder="转让合同id"></el-input>
    </el-form-item>
    <el-form-item label="转让合同名称" prop="apContractName">
      <el-input v-model="dataForm.apContractName" placeholder="转让合同名称"></el-input>
    </el-form-item>
    <el-form-item label="转让合同状态:01-签署中,02-已完成,03-签署失败" prop="apContractStatus">
      <el-input v-model="dataForm.apContractStatus" placeholder="转让合同状态:01-签署中,02-已完成,03-签署失败"></el-input>
    </el-form-item>
    <el-form-item label="转让合同生效日期" prop="apValidDate">
      <el-input v-model="dataForm.apValidDate" placeholder="转让合同生效日期"></el-input>
    </el-form-item>
    <el-form-item label="转让合同失效日期" prop="apInvalidDate">
      <el-input v-model="dataForm.apInvalidDate" placeholder="转让合同失效日期"></el-input>
    </el-form-item>
    <el-form-item label="转让合同文件id" prop="apContractFileId">
      <el-input v-model="dataForm.apContractFileId" placeholder="转让合同文件id"></el-input>
    </el-form-item>
    <el-form-item label="转让合同文件名称" prop="apContractFileName">
      <el-input v-model="dataForm.apContractFileName" placeholder="转让合同文件名称"></el-input>
    </el-form-item>
    <el-form-item label="转让合同桶名" prop="apBucketName">
      <el-input v-model="dataForm.apBucketName" placeholder="转让合同桶名"></el-input>
    </el-form-item>
    <el-form-item label="转让合同下载状态：01未下载,02已下载" prop="apDownloadType">
      <el-input v-model="dataForm.apDownloadType" placeholder="转让合同下载状态：01未下载,02已下载"></el-input>
    </el-form-item>
    <el-form-item label="转让合同下载错误描述" prop="apDownloadErrDesc">
      <el-input v-model="dataForm.apDownloadErrDesc" placeholder="转让合同下载错误描述"></el-input>
    </el-form-item>
    <el-form-item label="资金方编号" prop="funderId">
      <el-input v-model="dataForm.funderId" placeholder="资金方编号"></el-input>
    </el-form-item>
    <el-form-item label="资金方" prop="funderName">
      <el-input v-model="dataForm.funderName" placeholder="资金方"></el-input>
    </el-form-item>
    <el-form-item label="客户号" prop="customerId">
      <el-input v-model="dataForm.customerId" placeholder="客户号"></el-input>
    </el-form-item>
    <el-form-item label="客户名称" prop="customerName">
      <el-input v-model="dataForm.customerName" placeholder="客户名称"></el-input>
    </el-form-item>
    <el-form-item label="商户号" prop="merchantId">
      <el-input v-model="dataForm.merchantId" placeholder="商户号"></el-input>
    </el-form-item>
    <el-form-item label="商户名称" prop="merchantName">
      <el-input v-model="dataForm.merchantName" placeholder="商户名称"></el-input>
    </el-form-item>
    <el-form-item label="createdTime" prop="createdTime">
      <el-input v-model="dataForm.createdTime" placeholder="createdTime"></el-input>
    </el-form-item>
    <el-form-item label="updatedTime" prop="updatedTime">
      <el-input v-model="dataForm.updatedTime" placeholder="updatedTime"></el-input>
    </el-form-item>
    </el-form>
    <span slot="footer" class="dialog-footer">
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" @click="dataFormSubmit()" v-if="canSubmit">确定</el-button>
    </span>
  </el-dialog>
</template>

<script>
    import {getObj, addObj, putObj} from '@/api/eseal/ordercontractinfo'

    export default {
    data () {
      return {
        visible: false,
        canSubmit: false,
        dataForm: {
          id: 0,
          orderId: '',
          outOrderId: '',
          tsContractId: '',
          tsContractName: '',
          tsContractStatus: '',
          tsValidDate: '',
          tsInvalidDate: '',
          tsContractFileId: '',
          tsContractFileName: '',
          tsBucketName: '',
          tsDownloadType: '',
          tsDownloadErrDesc: '',
          apContractId: '',
          apContractName: '',
          apContractStatus: '',
          apValidDate: '',
          apInvalidDate: '',
          apContractFileId: '',
          apContractFileName: '',
          apBucketName: '',
          apDownloadType: '',
          apDownloadErrDesc: '',
          funderId: '',
          funderName: '',
          customerId: '',
          customerName: '',
          merchantId: '',
          merchantName: '',
          createdTime: '',
          updatedTime: ''
        },
        dataRule: {
          orderId: [
            { required: true, message: '订单ID不能为空', trigger: 'blur' }
          ],
          outOrderId: [
            { required: true, message: '外部订单ID不能为空', trigger: 'blur' }
          ],
          tsContractId: [
            { required: true, message: '分期合同ID不能为空', trigger: 'blur' }
          ],
          tsContractName: [
            { required: true, message: '分期合同名称不能为空', trigger: 'blur' }
          ],
          tsContractStatus: [
            { required: true, message: '分期合同状态:01-签署中,02-已完成,03-签署失败不能为空', trigger: 'blur' }
          ],
          tsValidDate: [
            { required: true, message: '分期合同生效日期不能为空', trigger: 'blur' }
          ],
          tsInvalidDate: [
            { required: true, message: '分期合同失效日期不能为空', trigger: 'blur' }
          ],
          tsContractFileId: [
            { required: true, message: '分期合同文件编号不能为空', trigger: 'blur' }
          ],
          tsContractFileName: [
            { required: true, message: '分期合同文件名称不能为空', trigger: 'blur' }
          ],
          tsBucketName: [
            { required: true, message: '分期合同文件桶名不能为空', trigger: 'blur' }
          ],
          tsDownloadType: [
            { required: true, message: '分期合同下载状态：01未下载,02已下载不能为空', trigger: 'blur' }
          ],
          tsDownloadErrDesc: [
            { required: true, message: '分期合同下载错误描述不能为空', trigger: 'blur' }
          ],
          apContractId: [
            { required: true, message: '转让合同id不能为空', trigger: 'blur' }
          ],
          apContractName: [
            { required: true, message: '转让合同名称不能为空', trigger: 'blur' }
          ],
          apContractStatus: [
            { required: true, message: '转让合同状态:01-签署中,02-已完成,03-签署失败不能为空', trigger: 'blur' }
          ],
          apValidDate: [
            { required: true, message: '转让合同生效日期不能为空', trigger: 'blur' }
          ],
          apInvalidDate: [
            { required: true, message: '转让合同失效日期不能为空', trigger: 'blur' }
          ],
          apContractFileId: [
            { required: true, message: '转让合同文件id不能为空', trigger: 'blur' }
          ],
          apContractFileName: [
            { required: true, message: '转让合同文件名称不能为空', trigger: 'blur' }
          ],
          apBucketName: [
            { required: true, message: '转让合同桶名不能为空', trigger: 'blur' }
          ],
          apDownloadType: [
            { required: true, message: '转让合同下载状态：01未下载,02已下载不能为空', trigger: 'blur' }
          ],
          apDownloadErrDesc: [
            { required: true, message: '转让合同下载错误描述不能为空', trigger: 'blur' }
          ],
          funderId: [
            { required: true, message: '资金方编号不能为空', trigger: 'blur' }
          ],
          funderName: [
            { required: true, message: '资金方不能为空', trigger: 'blur' }
          ],
          customerId: [
            { required: true, message: '客户号不能为空', trigger: 'blur' }
          ],
          customerName: [
            { required: true, message: '客户名称不能为空', trigger: 'blur' }
          ],
          merchantId: [
            { required: true, message: '商户号不能为空', trigger: 'blur' }
          ],
          merchantName: [
            { required: true, message: '商户名称不能为空', trigger: 'blur' }
          ],
          createdTime: [
            { required: true, message: 'createdTime不能为空', trigger: 'blur' }
          ],
          updatedTime: [
            { required: true, message: 'updatedTime不能为空', trigger: 'blur' }
          ]
        }
      }
    },
    methods: {
      init (id) {
        this.dataForm.id = id || 0;
        this.visible = true;
        this.canSubmit = true;
        this.$nextTick(() => {
          this.$refs['dataForm'].resetFields()
          if (this.dataForm.id) {
            getObj(this.dataForm.id).then(response => {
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
            if (this.dataForm.id) {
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
