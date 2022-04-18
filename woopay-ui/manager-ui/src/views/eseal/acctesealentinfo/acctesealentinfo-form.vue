<template>
  <el-dialog
    :title="!dataForm.id ? '新增' : '修改'"
    :close-on-click-modal="false"
    :visible.sync="visible">
    <el-form :model="dataForm" :rules="dataRule" ref="dataForm" @keyup.enter.native="dataFormSubmit()" label-width="80px">
    <el-form-item label="企业类型" prop="userType">
      <el-input v-model="dataForm.userType" placeholder="企业类型"></el-input>
    </el-form-item>
    <el-form-item label="用户编号" prop="userId">
      <el-input v-model="dataForm.userId" placeholder="用户编号"></el-input>
    </el-form-item>
    <el-form-item label="注册申请证书账号" prop="applyId">
      <el-input v-model="dataForm.applyId" placeholder="注册申请证书账号"></el-input>
    </el-form-item>
    <el-form-item label="申请证书时间" prop="certApplyTime">
      <el-input v-model="dataForm.certApplyTime" placeholder="申请证书时间"></el-input>
    </el-form-item>
    <el-form-item label="证书编号" prop="certId">
      <el-input v-model="dataForm.certId" placeholder="证书编号"></el-input>
    </el-form-item>
    <el-form-item label="证书主题，即该证书代表的个人或企业的名称等信息" prop="subjectDn">
      <el-input v-model="dataForm.subjectDn" placeholder="证书主题，即该证书代表的个人或企业的名称等信息"></el-input>
    </el-form-item>
    <el-form-item label="颁发机构" prop="issuerDn">
      <el-input v-model="dataForm.issuerDn" placeholder="颁发机构"></el-input>
    </el-form-item>
    <el-form-item label="有效期开始时间" prop="certStartTime">
      <el-input v-model="dataForm.certStartTime" placeholder="有效期开始时间"></el-input>
    </el-form-item>
    <el-form-item label="有效期截止时间" prop="certStopTime">
      <el-input v-model="dataForm.certStopTime" placeholder="有效期截止时间"></el-input>
    </el-form-item>
    <el-form-item label="吊销日期" prop="certRevokedTime">
      <el-input v-model="dataForm.certRevokedTime" placeholder="吊销日期"></el-input>
    </el-form-item>
    <el-form-item label="吊销原因" prop="certRevokedReason">
      <el-input v-model="dataForm.certRevokedReason" placeholder="吊销原因"></el-input>
    </el-form-item>
    <el-form-item label="申请状态码" prop="applyStatus">
      <el-input v-model="dataForm.applyStatus" placeholder="申请状态码"></el-input>
    </el-form-item>
    <el-form-item label="电子签章文件id" prop="esealFileId">
      <el-input v-model="dataForm.esealFileId" placeholder="电子签章文件id"></el-input>
    </el-form-item>
    <el-form-item label="下载状态" prop="downloadStatus">
      <el-input v-model="dataForm.downloadStatus" placeholder="下载状态"></el-input>
    </el-form-item>
    <el-form-item label="创建时间" prop="createdTime">
      <el-input v-model="dataForm.createdTime" placeholder="创建时间"></el-input>
    </el-form-item>
    <el-form-item label="更新时间" prop="updatedTime">
      <el-input v-model="dataForm.updatedTime" placeholder="更新时间"></el-input>
    </el-form-item>
    </el-form>
    <span slot="footer" class="dialog-footer">
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" @click="dataFormSubmit()" v-if="canSubmit">确定</el-button>
    </span>
  </el-dialog>
</template>

<script>
    import {getObj, addObj, putObj} from '@/api/eseal/acctesealentinfo'

    export default {
    data () {
      return {
        visible: false,
        canSubmit: false,
        dataForm: {
          id: 0,
          userType: '',
          userId: '',
          applyId: '',
          certApplyTime: '',
          certId: '',
          subjectDn: '',
          issuerDn: '',
          certStartTime: '',
          certStopTime: '',
          certRevokedTime: '',
          certRevokedReason: '',
          applyStatus: '',
          esealFileId: '',
          downloadStatus: '',
          createdTime: '',
          updatedTime: ''
        },
        dataRule: {
          userType: [
            { required: true, message: '企业类型不能为空', trigger: 'blur' }
          ],
          userId: [
            { required: true, message: '用户编号不能为空', trigger: 'blur' }
          ],
          applyId: [
            { required: true, message: '注册申请证书账号不能为空', trigger: 'blur' }
          ],
          certApplyTime: [
            { required: true, message: '申请证书时间不能为空', trigger: 'blur' }
          ],
          certId: [
            { required: true, message: '证书编号不能为空', trigger: 'blur' }
          ],
          subjectDn: [
            { required: true, message: '证书主题，即该证书代表的个人或企业的名称等信息不能为空', trigger: 'blur' }
          ],
          issuerDn: [
            { required: true, message: '颁发机构不能为空', trigger: 'blur' }
          ],
          certStartTime: [
            { required: true, message: '有效期开始时间不能为空', trigger: 'blur' }
          ],
          certStopTime: [
            { required: true, message: '有效期截止时间不能为空', trigger: 'blur' }
          ],
          certRevokedTime: [
            { required: true, message: '吊销日期不能为空', trigger: 'blur' }
          ],
          certRevokedReason: [
            { required: true, message: '吊销原因不能为空', trigger: 'blur' }
          ],
          applyStatus: [
            { required: true, message: '申请状态码不能为空', trigger: 'blur' }
          ],
          esealFileId: [
            { required: true, message: '电子签章文件id不能为空', trigger: 'blur' }
          ],
          downloadStatus: [
            { required: true, message: '下载状态不能为空', trigger: 'blur' }
          ],
          createdTime: [
            { required: true, message: '创建时间不能为空', trigger: 'blur' }
          ],
          updatedTime: [
            { required: true, message: '更新时间不能为空', trigger: 'blur' }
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
