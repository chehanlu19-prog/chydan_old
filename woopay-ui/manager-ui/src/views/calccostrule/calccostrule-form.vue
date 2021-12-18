<template>
  <el-dialog
    :title="!dataForm.id ? '新增' : '修改'"
    :close-on-click-modal="false"
    :visible.sync="visible">
    <el-form :model="dataForm" :rules="dataRule" ref="dataForm" @keyup.enter.native="dataFormSubmit()" label-width="80px">
    <el-form-item label="规则名称" prop="ruleName">
      <el-input v-model="dataForm.ruleName" placeholder="规则名称"></el-input>
    </el-form-item>
    <el-form-item label="所属源类型" prop="blngSrcType">
      <el-input v-model="dataForm.blngSrcType" placeholder="所属源类型"></el-input>
    </el-form-item>
    <el-form-item label="所属源编号" prop="blngSrcId">
      <el-input v-model="dataForm.blngSrcId" placeholder="所属源编号"></el-input>
    </el-form-item>
    <el-form-item label="所属通道编号" prop="blngGalleryNo">
      <el-input v-model="dataForm.blngGalleryNo" placeholder="所属通道编号"></el-input>
    </el-form-item>
    <el-form-item label="计费类型" prop="type">
      <el-input v-model="dataForm.type" placeholder="计费类型"></el-input>
    </el-form-item>
    <el-form-item label="计费类目" prop="category">
      <el-input v-model="dataForm.category" placeholder="计费类目"></el-input>
    </el-form-item>
    <el-form-item label="计费公式" prop="formula">
      <el-input v-model="dataForm.formula" placeholder="计费公式"></el-input>
    </el-form-item>
    <el-form-item label="状态" prop="status">
      <el-input v-model="dataForm.status" placeholder="状态"></el-input>
    </el-form-item>
    <el-form-item label="删除标记" prop="deletedFlag">
      <el-input v-model="dataForm.deletedFlag" placeholder="删除标记"></el-input>
    </el-form-item>
    <el-form-item label="创建人" prop="createdUserId">
      <el-input v-model="dataForm.createdUserId" placeholder="创建人"></el-input>
    </el-form-item>
    <el-form-item label="变更人" prop="updatedUserId">
      <el-input v-model="dataForm.updatedUserId" placeholder="变更人"></el-input>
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
    import {getObj, addObj, putObj} from '@/api/calccostrule/calccostrule'

    export default {
    data () {
      return {
        visible: false,
        canSubmit: false,
        dataForm: {
          ruleId: 0,
          ruleName: '',
          blngSrcType: '',
          blngSrcId: '',
          blngGalleryNo: '',
          type: '',
          category: '',
          formula: '',
          status: '',
          deletedFlag: '',
          createdUserId: '',
          updatedUserId: '',
          createdTime: '',
          updatedTime: ''
        },
        dataRule: {
          ruleName: [
            { required: true, message: '规则名称不能为空', trigger: 'blur' }
          ],
          blngSrcType: [
            { required: true, message: '所属源类型不能为空', trigger: 'blur' }
          ],
          blngSrcId: [
            { required: true, message: '所属源编号不能为空', trigger: 'blur' }
          ],
          blngGalleryNo: [
            { required: true, message: '所属通道编号不能为空', trigger: 'blur' }
          ],
          type: [
            { required: true, message: '计费类型不能为空', trigger: 'blur' }
          ],
          category: [
            { required: true, message: '计费类目不能为空', trigger: 'blur' }
          ],
          formula: [
            { required: true, message: '计费公式不能为空', trigger: 'blur' }
          ],
          status: [
            { required: true, message: '状态不能为空', trigger: 'blur' }
          ],
          deletedFlag: [
            { required: true, message: '删除标记不能为空', trigger: 'blur' }
          ],
          createdUserId: [
            { required: true, message: '创建人不能为空', trigger: 'blur' }
          ],
          updatedUserId: [
            { required: true, message: '变更人不能为空', trigger: 'blur' }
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
        this.dataForm.ruleId = id || 0;
        this.visible = true;
        this.canSubmit = true;
        this.$nextTick(() => {
          this.$refs['dataForm'].resetFields()
          if (this.dataForm.ruleId) {
            getObj(this.dataForm.ruleId).then(response => {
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
            if (this.dataForm.ruleId) {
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
