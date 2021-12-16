<template>
  <el-dialog
    title="详情"
    :close-on-click-modal="false"
    :visible.sync="visible">
    <el-form :model="dataForm" :rules="dataRule" ref="dataForm" @keyup.enter.native="dataFormSubmit()" label-width="80px">
    <el-form-item label="账户名称" prop="acctName">
      <el-input v-model="dataForm.acctName" placeholder="账户名称"></el-input>
    </el-form-item>
    <el-form-item label="账户类型（00-企业，01-个体, 03-个人）" prop="acctType">
      <el-input v-model="dataForm.acctType" placeholder="账户类型（00-企业，01-个体, 03-个人）"></el-input>
    </el-form-item>
    <el-form-item label="机构名称" prop="blngSrcId">
      <el-input v-model="dataForm.blngSrcId" placeholder="所属源编号"></el-input>
    </el-form-item>
    <el-form-item label="机构类型" prop="blngSrcTp">
      <el-input v-model="dataForm.blngSrcTp" placeholder="所属源类型"></el-input>
    </el-form-item>
    <el-form-item label="通道编号" prop="galleryId">
      <el-input v-model="dataForm.galleryId" placeholder="通道编号"></el-input>
    </el-form-item>
    <el-form-item label="外部用户ID" prop="outUserId">
      <el-input v-model="dataForm.outUserId" placeholder="外部用户ID"></el-input>
    </el-form-item>
    <el-form-item label="外部通道电子账户号" prop="outAcctNo">
      <el-input v-model="dataForm.outAcctNo" placeholder="外部通道电子账户号"></el-input>
    </el-form-item>
    <el-form-item label="账户金额" prop="totalAmt">
      <el-input v-model="dataForm.totalAmt" placeholder="账户金额"></el-input>
    </el-form-item>
    <el-form-item label="账户可用余额" prop="usableAmt">
      <el-input v-model="dataForm.usableAmt" placeholder="账户可用余额"></el-input>
    </el-form-item>
    <el-form-item label="账户在途余额" prop="pendAmt">
      <el-input v-model="dataForm.pendAmt" placeholder="账户在途余额"></el-input>
    </el-form-item>
    <el-form-item label="账户冻结余额" prop="freezeAmt">
      <el-input v-model="dataForm.freezeAmt" placeholder="账户冻结余额"></el-input>
    </el-form-item>
    <el-form-item label="币种" prop="currency">
      <el-input v-model="dataForm.currency" placeholder="币种"></el-input>
    </el-form-item>
    <el-form-item label="账户生效时间" prop="effectTime">
      <el-input v-model="dataForm.effectTime" placeholder="账户生效时间"></el-input>
    </el-form-item>
    <el-form-item label="账户失效时间" prop="invalidTime">
      <el-input v-model="dataForm.invalidTime" placeholder="账户失效时间"></el-input>
    </el-form-item>
    <el-form-item label="账户状态" prop="status">
      <el-input v-model="dataForm.status" placeholder="账户状态"></el-input>
    </el-form-item>
    <el-form-item label="删除标记" prop="deletedFlag">
      <el-input v-model="dataForm.deletedFlag" placeholder="删除标记"></el-input>
    </el-form-item>
    <el-form-item label="更新标识" prop="updatedFlag">
      <el-input v-model="dataForm.updatedFlag" placeholder="更新标识"></el-input>
    </el-form-item>
    <el-form-item label="可透支余额" prop="overQuota">
      <el-input v-model="dataForm.overQuota" placeholder="可透支余额"></el-input>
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
      <!-- <el-button type="primary" @click="dataFormSubmit()" v-if="canSubmit">确定</el-button> -->
    </span>
  </el-dialog>
</template>

<script>
    import {getObj, addObj, putObj} from '@/api/account/acctinfomain'
    import {getObjs} from '@/api/account/acctinfoelecbook'

    export default {
    data () {
      return {
        visible: false,
        canSubmit: false,
        dataForm: {
          acctNo: 0,
          acctName: '',
          acctType: '',
          blngSrcId: '',
          blngSrcTp: '',
          galleryId: '',
          outUserId: '',
          outAcctNo: '',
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
          overQuota: '',
          createdTime: '',
          updatedTime: ''
        },
        dataRule: {
          acctName: [
            { required: true, message: '账户名称不能为空', trigger: 'blur' }
          ],
          acctType: [
            { required: true, message: '账户类型（00-企业，01-个体, 03-个人）不能为空', trigger: 'blur' }
          ],
          blngSrcId: [
            { required: true, message: '所属源编号不能为空', trigger: 'blur' }
          ],
          blngSrcTp: [
            { required: true, message: '所属源类型不能为空', trigger: 'blur' }
          ],
          galleryId: [
            { required: true, message: '通道编号不能为空', trigger: 'blur' }
          ],
          outUserId: [
            { required: true, message: '外部用户ID不能为空', trigger: 'blur' }
          ],
          outAcctNo: [
            { required: true, message: '外部通道电子账户号不能为空', trigger: 'blur' }
          ],
          totalAmt: [
            { required: true, message: '账户金额不能为空', trigger: 'blur' }
          ],
          usableAmt: [
            { required: true, message: '账户可用余额不能为空', trigger: 'blur' }
          ],
          pendAmt: [
            { required: true, message: '账户在途余额不能为空', trigger: 'blur' }
          ],
          freezeAmt: [
            { required: true, message: '账户冻结余额不能为空', trigger: 'blur' }
          ],
          currency: [
            { required: true, message: '币种不能为空', trigger: 'blur' }
          ],
          effectTime: [
            { required: true, message: '账户生效时间不能为空', trigger: 'blur' }
          ],
          invalidTime: [
            { required: true, message: '账户失效时间不能为空', trigger: 'blur' }
          ],
          status: [
            { required: true, message: '账户状态不能为空', trigger: 'blur' }
          ],
          deletedFlag: [
            { required: true, message: '删除标记不能为空', trigger: 'blur' }
          ],
          updatedFlag: [
            { required: true, message: '更新标识不能为空', trigger: 'blur' }
          ],
          overQuota: [
            { required: true, message: '可透支余额不能为空', trigger: 'blur' }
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
        this.dataForm.acctNo = id || 0;
        this.visible = true;
        this.canSubmit = true;
        this.$nextTick(() => {
          this.$refs['dataForm'].resetFields()
          if (this.dataForm.acctNo) {
            getObj(this.dataForm.acctNo).then(response => {
                this.dataForm = response.data.data
            })
          }
        })
      },
      inits (id) {
        // this.dataForm.acctNo = id || 0;
        this.visible = true;
        this.canSubmit = true;
        this.$nextTick(() => {
          this.$refs['dataForm'].resetFields()
          // if (this.dataForm.acctNo) {
            getObjs(id).then(response => {
                this.dataForm = response.data.data
            })
          // }
        })
      },
      // 表单提交
      dataFormSubmit () {
        this.$refs['dataForm'].validate((valid) => {
          if (valid) {
            this.canSubmit = false;
            if (this.dataForm.acctNo) {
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
