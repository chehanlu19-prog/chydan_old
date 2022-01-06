<template>
  <el-dialog
    :title="!dataForm.id ? '新增' : '修改'"
    :close-on-click-modal="false"
    :visible.sync="visible">
    <el-form :model="dataForm" :rules="dataRule" ref="dataForm" @keyup.enter.native="dataFormSubmit()" label-width="80px">
    <el-form-item label="账单日期：yyyyMMdd" prop="billDate">
      <el-input v-model="dataForm.billDate" placeholder="账单日期：yyyyMMdd"></el-input>
    </el-form-item>
    <el-form-item label="机构编号" prop="organId">
      <el-input v-model="dataForm.organId" placeholder="机构编号"></el-input>
    </el-form-item>
    <el-form-item label="结算金额" prop="settleAmt">
      <el-input v-model="dataForm.settleAmt" placeholder="结算金额"></el-input>
    </el-form-item>
    <el-form-item label="结算状态：0-待结算 1-结算中 2-已结算" prop="settleStatus">
      <el-input v-model="dataForm.settleStatus" placeholder="结算状态：0-待结算 1-结算中 2-已结算"></el-input>
    </el-form-item>
    <el-form-item label="状态描述" prop="statusMsg">
      <el-input v-model="dataForm.statusMsg" placeholder="状态描述"></el-input>
    </el-form-item>
    <el-form-item label="结算日期：yyyyMMdd" prop="settleDate">
      <el-input v-model="dataForm.settleDate" placeholder="结算日期：yyyyMMdd"></el-input>
    </el-form-item>
    <el-form-item label="结算时间：HHmmss" prop="settleTime">
      <el-input v-model="dataForm.settleTime" placeholder="结算时间：HHmmss"></el-input>
    </el-form-item>
    <el-form-item label="创建时间" prop="createdTime">
      <el-input v-model="dataForm.createdTime" placeholder="创建时间"></el-input>
    </el-form-item>
    <el-form-item label="最后更新时间" prop="updatedTime">
      <el-input v-model="dataForm.updatedTime" placeholder="最后更新时间"></el-input>
    </el-form-item>
    <el-form-item label="备用字段1" prop="ext1">
      <el-input v-model="dataForm.ext1" placeholder="备用字段1"></el-input>
    </el-form-item>
    <el-form-item label="备用字段2" prop="ext2">
      <el-input v-model="dataForm.ext2" placeholder="备用字段2"></el-input>
    </el-form-item>
    <el-form-item label="备用字段3" prop="ext3">
      <el-input v-model="dataForm.ext3" placeholder="备用字段3"></el-input>
    </el-form-item>
    </el-form>
    <span slot="footer" class="dialog-footer">
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" @click="dataFormSubmit()" v-if="canSubmit">确定</el-button>
    </span>
  </el-dialog>
</template>

<script>
    import {getObj, addObj, putObj} from '@/api/settle/orderlogsettle'

    export default {
    data () {
      return {
        visible: false,
        canSubmit: false,
        dataForm: {
          logId: 0,
          billDate: '',
          organId: '',
          settleAmt: '',
          settleStatus: '',
          statusMsg: '',
          settleDate: '',
          settleTime: '',
          createdTime: '',
          updatedTime: '',
          ext1: '',
          ext2: '',
          ext3: ''
        },
        dataRule: {
          billDate: [
            { required: true, message: '账单日期：yyyyMMdd不能为空', trigger: 'blur' }
          ],
          organId: [
            { required: true, message: '机构编号不能为空', trigger: 'blur' }
          ],
          settleAmt: [
            { required: true, message: '结算金额不能为空', trigger: 'blur' }
          ],
          settleStatus: [
            { required: true, message: '结算状态：0-待结算 1-结算中 2-已结算不能为空', trigger: 'blur' }
          ],
          statusMsg: [
            { required: true, message: '状态描述不能为空', trigger: 'blur' }
          ],
          settleDate: [
            { required: true, message: '结算日期：yyyyMMdd不能为空', trigger: 'blur' }
          ],
          settleTime: [
            { required: true, message: '结算时间：HHmmss不能为空', trigger: 'blur' }
          ],
          createdTime: [
            { required: true, message: '创建时间不能为空', trigger: 'blur' }
          ],
          updatedTime: [
            { required: true, message: '最后更新时间不能为空', trigger: 'blur' }
          ],
          ext1: [
            { required: true, message: '备用字段1不能为空', trigger: 'blur' }
          ],
          ext2: [
            { required: true, message: '备用字段2不能为空', trigger: 'blur' }
          ],
          ext3: [
            { required: true, message: '备用字段3不能为空', trigger: 'blur' }
          ]
        }
      }
    },
    methods: {
      init (id) {
        this.dataForm.logId = id || 0;
        this.visible = true;
        this.canSubmit = true;
        this.$nextTick(() => {
          this.$refs['dataForm'].resetFields()
          if (this.dataForm.logId) {
            getObj(this.dataForm.logId).then(response => {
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
            if (this.dataForm.logId) {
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
