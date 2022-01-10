<template>
  <el-dialog
    :title="!dataForm.id ? '新增' : '修改'"
    :close-on-click-modal="false"
    :visible.sync="visible">
    <el-form :model="dataForm" :rules="dataRule" ref="dataForm" @keyup.enter.native="dataFormSubmit()" label-width="80px">
    <el-form-item label="二维码编号" prop="codeId">
      <el-input v-model="dataForm.codeId" placeholder="二维码编号"></el-input>
    </el-form-item>
    <el-form-item label="二维码图片" prop="codeImg">
      <el-input v-model="dataForm.codeImg" placeholder="二维码图片"></el-input>
    </el-form-item>
    <el-form-item label="二维码链接" prop="codeLink">
      <el-input v-model="dataForm.codeLink" placeholder="二维码链接"></el-input>
    </el-form-item>
    <el-form-item label="状态：00-正常 01-关闭" prop="status">
      <el-input v-model="dataForm.status" placeholder="状态：00-正常 01-关闭"></el-input>
    </el-form-item>
    <el-form-item label="删除标记：0-正常 1-删除" prop="deletedFlag">
      <el-input v-model="dataForm.deletedFlag" placeholder="删除标记：0-正常 1-删除"></el-input>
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
    import {getObj, addObj, putObj} from '@/api/core/corecodeinfo'

    export default {
    data () {
      return {
        visible: false,
        canSubmit: false,
        dataForm: {
          id: 0,
          codeId: '',
          codeImg: '',
          codeLink: '',
          status: '',
          deletedFlag: '',
          createdTime: '',
          updatedTime: ''
        },
        dataRule: {
          codeId: [
            { required: true, message: '二维码编号不能为空', trigger: 'blur' }
          ],
          codeImg: [
            { required: true, message: '二维码图片不能为空', trigger: 'blur' }
          ],
          codeLink: [
            { required: true, message: '二维码链接不能为空', trigger: 'blur' }
          ],
          status: [
            { required: true, message: '状态：00-正常 01-关闭不能为空', trigger: 'blur' }
          ],
          deletedFlag: [
            { required: true, message: '删除标记：0-正常 1-删除不能为空', trigger: 'blur' }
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
