<template>
  <el-dialog
    :title="!dataForm.id ? '新增' : '修改'"
    :close-on-click-modal="false"
    :visible.sync="visible">
    <el-form :model="dataForm" :rules="dataRule" ref="dataForm" @keyup.enter.native="dataFormSubmit()" label-width="80px">
    <el-form-item label="电子账簿名称" prop="bookName">
      <el-input v-model="dataForm.bookName" placeholder="电子账簿名称"></el-input>
    </el-form-item>
    <el-form-item label="电子账簿类型" prop="bookType">
      <el-input v-model="dataForm.bookType" placeholder="电子账簿类型"></el-input>
    </el-form-item>
    <el-form-item label="主体账户号" prop="acctNo">
      <el-input v-model="dataForm.acctNo" placeholder="主体账户号"></el-input>
    </el-form-item>
    <el-form-item label="电子账簿总额" prop="totalAmt">
      <el-input v-model="dataForm.totalAmt" placeholder="电子账簿总额"></el-input>
    </el-form-item>
    <el-form-item label="电子账簿可用余额" prop="usableAmt">
      <el-input v-model="dataForm.usableAmt" placeholder="电子账簿可用余额"></el-input>
    </el-form-item>
    <el-form-item label="账户在途余额" prop="pendAmt">
      <el-input v-model="dataForm.pendAmt" placeholder="账户在途余额"></el-input>
    </el-form-item>
    <el-form-item label="电子账簿冻结余额" prop="freezeAmt">
      <el-input v-model="dataForm.freezeAmt" placeholder="电子账簿冻结余额"></el-input>
    </el-form-item>
    <el-form-item label="币种" prop="currency">
      <el-input v-model="dataForm.currency" placeholder="币种"></el-input>
    </el-form-item>
    <el-form-item label="电子账簿生效时间" prop="effectTime">
      <el-input v-model="dataForm.effectTime" placeholder="电子账簿生效时间"></el-input>
    </el-form-item>
    <el-form-item label="电子账簿失效时间" prop="invalidTime">
      <el-input v-model="dataForm.invalidTime" placeholder="电子账簿失效时间"></el-input>
    </el-form-item>
    <el-form-item label="电子账簿状态" prop="status">
      <el-input v-model="dataForm.status" placeholder="电子账簿状态"></el-input>
    </el-form-item>
    <el-form-item label="删除标记" prop="deletedFlag">
      <el-input v-model="dataForm.deletedFlag" placeholder="删除标记"></el-input>
    </el-form-item>
    <el-form-item label="更新标识" prop="updatedFlag">
      <el-input v-model="dataForm.updatedFlag" placeholder="更新标识"></el-input>
    </el-form-item>
    <el-form-item label="创建时间" prop="createdTime">
      <el-input v-model="dataForm.createdTime" placeholder="创建时间"></el-input>
    </el-form-item>
    <el-form-item label="修改时间" prop="updatedTime">
      <el-input v-model="dataForm.updatedTime" placeholder="修改时间"></el-input>
    </el-form-item>
    </el-form>
    <span slot="footer" class="dialog-footer">
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" @click="dataFormSubmit()" v-if="canSubmit">确定</el-button>
    </span>
  </el-dialog>
</template>

<script>
    import {getObj, addObj, putObj} from '@/api/account/acctinfoelecbook'

    export default {
    data () {
      return {
        visible: false,
        canSubmit: false,
        dataForm: {
          bookNo: 0,
          bookName: '',
          bookType: '',
          acctNo: '',
          totalAmt: '',
          usableAmt: '',
          pendAmt: '',
          freezeAmt: '',
          currency: '',
          effectTime: '',
          invalidTime: '',
          status: '',
          deletedFlag: '',
          updatedFlag: '',
          createdTime: '',
          updatedTime: ''
        },
        dataRule: {
          bookName: [
            { required: true, message: '电子账簿名称不能为空', trigger: 'blur' }
          ],
          bookType: [
            { required: true, message: '电子账簿类型不能为空', trigger: 'blur' }
          ],
          acctNo: [
            { required: true, message: '主体账户号不能为空', trigger: 'blur' }
          ],
          totalAmt: [
            { required: true, message: '电子账簿总额不能为空', trigger: 'blur' }
          ],
          usableAmt: [
            { required: true, message: '电子账簿可用余额不能为空', trigger: 'blur' }
          ],
          pendAmt: [
            { required: true, message: '账户在途余额不能为空', trigger: 'blur' }
          ],
          freezeAmt: [
            { required: true, message: '电子账簿冻结余额不能为空', trigger: 'blur' }
          ],
          currency: [
            { required: true, message: '币种不能为空', trigger: 'blur' }
          ],
          effectTime: [
            { required: true, message: '电子账簿生效时间不能为空', trigger: 'blur' }
          ],
          invalidTime: [
            { required: true, message: '电子账簿失效时间不能为空', trigger: 'blur' }
          ],
          status: [
            { required: true, message: '电子账簿状态不能为空', trigger: 'blur' }
          ],
          deletedFlag: [
            { required: true, message: '删除标记不能为空', trigger: 'blur' }
          ],
          updatedFlag: [
            { required: true, message: '更新标识不能为空', trigger: 'blur' }
          ],
          createdTime: [
            { required: true, message: '创建时间不能为空', trigger: 'blur' }
          ],
          updatedTime: [
            { required: true, message: '修改时间不能为空', trigger: 'blur' }
          ]
        }
      }
    },
    methods: {
      init (id) {
        this.dataForm.bookNo = id || 0;
        this.visible = true;
        this.canSubmit = true;
        this.$nextTick(() => {
          this.$refs['dataForm'].resetFields()
          if (this.dataForm.bookNo) {
            getObj(this.dataForm.bookNo).then(response => {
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
            if (this.dataForm.bookNo) {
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
