<template>
  <el-dialog
    :title="!dataForm.id ? '新增' : '修改'"
    :close-on-click-modal="false"
    :visible.sync="visible">
    <el-form :model="dataForm" :rules="dataRule" ref="dataForm" @keyup.enter.native="dataFormSubmit()" label-width="80px">
    <el-form-item label="所属源编号" prop="blngSrcId">
      <el-input v-model="dataForm.blngSrcId" placeholder="所属源编号"></el-input>
    </el-form-item>
    <el-form-item label="所属源名称" prop="blngSrcName">
      <el-input v-model="dataForm.blngSrcName" placeholder="所属源名称"></el-input>
    </el-form-item>
    <el-form-item label="所属源类型" prop="blngSrcTp">
      <el-input v-model="dataForm.blngSrcTp" placeholder="所属源类型"></el-input>
    </el-form-item>
    <el-form-item label="通道编号" prop="galleryId">
      <el-input v-model="dataForm.galleryId" placeholder="通道编号"></el-input>
    </el-form-item>
    <el-form-item label="账户类型（00-企业，01-个体）" prop="acctType">
      <el-input v-model="dataForm.acctType" placeholder="账户类型（00-企业，01-个体）"></el-input>
    </el-form-item>
    <el-form-item label="申请类型" prop="applyType">
      <el-input v-model="dataForm.applyType" placeholder="申请类型"></el-input>
    </el-form-item>
    <el-form-item label="申请数据" prop="applyData">
      <el-input v-model="dataForm.applyData" placeholder="申请数据"></el-input>
    </el-form-item>
    <el-form-item label="galleryReqId" prop="galleryReqId">
      <el-input v-model="dataForm.galleryReqId" placeholder="galleryReqId"></el-input>
    </el-form-item>
    <el-form-item label="通道返回流水号" prop="galleryBackId">
      <el-input v-model="dataForm.galleryBackId" placeholder="通道返回流水号"></el-input>
    </el-form-item>
    <el-form-item label="通道返回数据" prop="galleryBackData">
      <el-input v-model="dataForm.galleryBackData" placeholder="通道返回数据"></el-input>
    </el-form-item>
    <el-form-item label="通道返回其他参数（备用）" prop="galleryBackOtherData">
      <el-input v-model="dataForm.galleryBackOtherData" placeholder="通道返回其他参数（备用）"></el-input>
    </el-form-item>
    <el-form-item label="申请状态" prop="applyStatus">
      <el-input v-model="dataForm.applyStatus" placeholder="申请状态"></el-input>
    </el-form-item>
    <el-form-item label="创建时间" prop="createdTime">
      <el-input v-model="dataForm.createdTime" placeholder="创建时间"></el-input>
    </el-form-item>
    <el-form-item label="修改时间" prop="updatedTime">
      <el-input v-model="dataForm.updatedTime" placeholder="修改时间"></el-input>
    </el-form-item>
    <el-form-item label="删除标识" prop="deletedFlag">
      <el-input v-model="dataForm.deletedFlag" placeholder="删除标识"></el-input>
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
    import {getObj, addObj, putObj} from '@/api/account/acctlogapplyincome'

    export default {
    data () {
      return {
        visible: false,
        canSubmit: false,
        dataForm: {
          applyId: 0,
          blngSrcId: '',
          blngSrcName: '',
          blngSrcTp: '',
          galleryId: '',
          acctType: '',
          applyType: '',
          applyData: '',
          galleryReqId: '',
          galleryBackId: '',
          galleryBackData: '',
          galleryBackOtherData: '',
          applyStatus: '',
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
          blngSrcId: [
            { required: true, message: '所属源编号不能为空', trigger: 'blur' }
          ],
          blngSrcName: [
            { required: true, message: '所属源名称不能为空', trigger: 'blur' }
          ],
          blngSrcTp: [
            { required: true, message: '所属源类型不能为空', trigger: 'blur' }
          ],
          galleryId: [
            { required: true, message: '通道编号不能为空', trigger: 'blur' }
          ],
          acctType: [
            { required: true, message: '账户类型（00-企业，01-个体）不能为空', trigger: 'blur' }
          ],
          applyType: [
            { required: true, message: '申请类型不能为空', trigger: 'blur' }
          ],
          applyData: [
            { required: true, message: '申请数据不能为空', trigger: 'blur' }
          ],
          galleryReqId: [
            { required: true, message: 'galleryReqId不能为空', trigger: 'blur' }
          ],
          galleryBackId: [
            { required: true, message: '通道返回流水号不能为空', trigger: 'blur' }
          ],
          galleryBackData: [
            { required: true, message: '通道返回数据不能为空', trigger: 'blur' }
          ],
          galleryBackOtherData: [
            { required: true, message: '通道返回其他参数（备用）不能为空', trigger: 'blur' }
          ],
          applyStatus: [
            { required: true, message: '申请状态不能为空', trigger: 'blur' }
          ],
          createdTime: [
            { required: true, message: '创建时间不能为空', trigger: 'blur' }
          ],
          updatedTime: [
            { required: true, message: '修改时间不能为空', trigger: 'blur' }
          ],
          deletedFlag: [
            { required: true, message: '删除标识不能为空', trigger: 'blur' }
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
        this.dataForm.applyId = id || 0;
        this.visible = true;
        this.canSubmit = true;
        this.$nextTick(() => {
          this.$refs['dataForm'].resetFields()
          if (this.dataForm.applyId) {
            getObj(this.dataForm.applyId).then(response => {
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
            if (this.dataForm.applyId) {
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
