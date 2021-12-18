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
    <el-form-item label="对账日期" prop="reconDate">
      <el-input v-model="dataForm.reconDate" placeholder="对账日期"></el-input>
    </el-form-item>
    <el-form-item label="交易场景" prop="trxScences">
      <el-input v-model="dataForm.trxScences" placeholder="交易场景"></el-input>
    </el-form-item>
    <el-form-item label="申请类型" prop="fileName">
      <el-input v-model="dataForm.fileName" placeholder="申请类型"></el-input>
    </el-form-item>
    <el-form-item label="申请数据" prop="bucketName">
      <el-input v-model="dataForm.bucketName" placeholder="申请数据"></el-input>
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
    <el-form-item label="更新标识" prop="updatedFlag">
      <el-input v-model="dataForm.updatedFlag" placeholder="更新标识"></el-input>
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
    import {getObj, addObj, putObj} from '@/api/recon/reconfile'

    export default {
    data () {
      return {
        visible: false,
        canSubmit: false,
        dataForm: {
          id: 0,
          blngSrcId: '',
          blngSrcName: '',
          blngSrcTp: '',
          galleryId: '',
          reconDate: '',
          trxScences: '',
          fileName: '',
          bucketName: '',
          createdTime: '',
          updatedTime: '',
          deletedFlag: '',
          updatedFlag: '',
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
          reconDate: [
            { required: true, message: '对账日期不能为空', trigger: 'blur' }
          ],
          trxScences: [
            { required: true, message: '交易场景不能为空', trigger: 'blur' }
          ],
          fileName: [
            { required: true, message: '申请类型不能为空', trigger: 'blur' }
          ],
          bucketName: [
            { required: true, message: '申请数据不能为空', trigger: 'blur' }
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
          updatedFlag: [
            { required: true, message: '更新标识不能为空', trigger: 'blur' }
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
