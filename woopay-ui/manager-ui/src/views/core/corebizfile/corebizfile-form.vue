<template>
  <el-dialog
    :title="!dataForm.id ? '新增' : '修改'"
    :close-on-click-modal="false"
    :visible.sync="visible">
    <el-form :model="dataForm" :rules="dataRule" ref="dataForm" @keyup.enter.native="dataFormSubmit()" label-width="80px">
    <el-form-item label="机构编号" prop="organtId">
      <el-input v-model="dataForm.organtId" placeholder="机构编号"></el-input>
    </el-form-item>
    <el-form-item label="业务日期：yyyyMMdd" prop="bizDate">
      <el-input v-model="dataForm.bizDate" placeholder="业务日期：yyyyMMdd"></el-input>
    </el-form-item>
    <el-form-item label="业务类型：01-门店导入" prop="bizType">
      <el-input v-model="dataForm.bizType" placeholder="业务类型：01-门店导入"></el-input>
    </el-form-item>
    <el-form-item label="桶名称" prop="bucketName">
      <el-input v-model="dataForm.bucketName" placeholder="桶名称"></el-input>
    </el-form-item>
    <el-form-item label="业务文件" prop="bizFile">
      <el-input v-model="dataForm.bizFile" placeholder="业务文件"></el-input>
    </el-form-item>
    <el-form-item label="结果文件" prop="resultFile">
      <el-input v-model="dataForm.resultFile" placeholder="结果文件"></el-input>
    </el-form-item>
    <el-form-item label="总笔数" prop="totalCnt">
      <el-input v-model="dataForm.totalCnt" placeholder="总笔数"></el-input>
    </el-form-item>
    <el-form-item label="已处理笔数" prop="handleCnt">
      <el-input v-model="dataForm.handleCnt" placeholder="已处理笔数"></el-input>
    </el-form-item>
    <el-form-item label="状态：0-受理 1-成功 2-失败" prop="status">
      <el-input v-model="dataForm.status" placeholder="状态：0-受理 1-成功 2-失败"></el-input>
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
    import {getObj, addObj, putObj} from '@/api/core/corebizfile'

    export default {
    data () {
      return {
        visible: false,
        canSubmit: false,
        dataForm: {
          id: 0,
          organtId: '',
          bizDate: '',
          bizType: '',
          bucketName: '',
          bizFile: '',
          resultFile: '',
          totalCnt: '',
          handleCnt: '',
          status: '',
          deletedFlag: '',
          createdTime: '',
          updatedTime: ''
        },
        dataRule: {
          organtId: [
            { required: true, message: '机构编号不能为空', trigger: 'blur' }
          ],
          bizDate: [
            { required: true, message: '业务日期：yyyyMMdd不能为空', trigger: 'blur' }
          ],
          bizType: [
            { required: true, message: '业务类型：01-门店导入不能为空', trigger: 'blur' }
          ],
          bucketName: [
            { required: true, message: '桶名称不能为空', trigger: 'blur' }
          ],
          bizFile: [
            { required: true, message: '业务文件不能为空', trigger: 'blur' }
          ],
          resultFile: [
            { required: true, message: '结果文件不能为空', trigger: 'blur' }
          ],
          totalCnt: [
            { required: true, message: '总笔数不能为空', trigger: 'blur' }
          ],
          handleCnt: [
            { required: true, message: '已处理笔数不能为空', trigger: 'blur' }
          ],
          status: [
            { required: true, message: '状态：0-受理 1-成功 2-失败不能为空', trigger: 'blur' }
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
