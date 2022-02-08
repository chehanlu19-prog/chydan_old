<template>
  <el-dialog
    :title="dialogType=='view'?'门店详情':!dataForm.id ? '新增' : '修改'"
    :close-on-click-modal="false"
    :visible.sync="visible">
    <el-form :model="dataForm" :rules="dialogType=='view'?{}:dataRule" ref="dataForm" @keyup.enter.native="dataFormSubmit()" label-width="100px">
   <!-- <el-form-item label="机构编号" prop="organtId">
      <el-input v-model="dataForm.organtId" placeholder="机构编号"></el-input>
    </el-form-item>-->
    <el-form-item label="所属部门" prop="deptId">
      <avue-input-tree
        style="width: 100%"
        v-model="dataForm.deptId"
        :dic="treeDeptData"
        :props="defaultProps"
        placeholder="请选择所属部门" :disabled="dialogType=='view'"
      />
    </el-form-item>
    <el-form-item label="门店编号" prop="storeId">
      <el-input v-model="dataForm.storeId" placeholder="门店编号" :disabled="dialogType=='view'?true:!dataForm.id?false:true"></el-input>
    </el-form-item>
    <el-form-item label="门店名称" prop="storeName">
      <el-input v-model="dataForm.storeName"  :disabled="dialogType=='view'" placeholder="门店名称"></el-input>
    </el-form-item>
    <el-form-item label="门店联系人" prop="contactPerson">
      <el-input v-model="dataForm.contactPerson"  :disabled="dialogType=='view'" placeholder="门店联系人"></el-input>
    </el-form-item>
    <el-form-item label="门店联系人手机号" prop="contactPersonPhone">
      <el-input v-model="dataForm.contactPersonPhone"  :disabled="dialogType=='view'" placeholder="门店联系人手机号"></el-input>
    </el-form-item>
    <el-form-item label="门店电话" prop="storePhone">
      <el-input v-model="dataForm.storePhone" :disabled="dialogType=='view'" :placeholder="dialogType=='view'?'':'门店电话'"></el-input>
    </el-form-item>
    <el-form-item label="门店地址" prop="storeAddr">
      <el-input v-model="dataForm.storeAddr"  type="textarea"
                :autosize="{ minRows: 2, maxRows: 4}"  :disabled="dialogType=='view'" :placeholder="dialogType=='view'?'':'门店地址请至少输入五个字符'"></el-input>
    </el-form-item>

    <el-form-item label="状态" prop="status" v-if="dataForm.id">
      <el-select v-model="dataForm.status" placeholder="请选择" :disabled="dialogType=='view'">
        <el-option label="正常" value="00"></el-option>
        <el-option label="关闭" value="01"></el-option>
      </el-select>
    </el-form-item>
   <!-- <el-form-item label="删除标记：0 正常 1 删除" prop="deletedFlag">
      <el-input v-model="dataForm.deletedFlag" placeholder="删除标记：0 正常 1 删除"></el-input>
    </el-form-item>
    <el-form-item label="创建时间" prop="createdTime">
      <el-input v-model="dataForm.createdTime" placeholder="创建时间"></el-input>
    </el-form-item>
    <el-form-item label="更新时间" prop="updatedTime">
      <el-input v-model="dataForm.updatedTime" placeholder="更新时间"></el-input>
    </el-form-item>-->
    </el-form>
    <span slot="footer" class="dialog-footer">
      <el-button @click="visible = false">{{dialogType=='view'?'关闭':'取消'}}</el-button>
      <el-button type="primary" @click="dataFormSubmit()" v-if="dialogType!='view'" :loading="canSubmit">确定</el-button>
    </span>
  </el-dialog>
</template>

<script>
    import {getObj, addObj, putObj} from '@/api/core/corestoreinfo'
    import { mapState } from "vuex";
    import { fetchTree } from "@/api/admin/dept";
    import { isvalidatemobile } from "@/util/validate";

    export default {
    data () {
      const validLength = function (rule, value, callback) {
        function getStrLength(str) {
          // 当数据库编码为一个汉字占3个字节时，把字符中的每个汉字都替换成'xxx'再得出长度
          return str.replace(/[^x00-xff]/g, 'xx').length;
        }

        if (!value) {
          callback();
        } else if (getStrLength(value) <= 24) {
          let reg = /[<>"'~^#*;$+&%/]/;
          if(reg.test(value)){
            return callback(new Error('门店名称不能输入特殊字符'))
          }else{
            callback();
          }
        } else if (getStrLength(value) > 24) {
          return callback(new Error('门店名称长度错误，最大长度为24位'))
        }
      }
      const validatePhone = (rule, value, callback) => {
        if(value){
          if (isvalidatemobile(value)[0]) {
            callback(new Error(isvalidatemobile(value)[1]));
          } else {
            callback();
          }
        }else{
          callback();
        }

      };
      const validStoreId = (rule, value, callback) => {
        if(value){
          let reg = /^[A-Za-z0-9]+$/;
          if(!reg.test(value)){
            callback('请输入数字或英文字母！');
          }else{
            callback();
          }
        }else{
          callback('门店编号不能为空');
        }

      };
      return {
        visible: false,
        canSubmit: false,
        dataForm: {
          id: 0,
          deptId: '',
          storeId: '',
          storeName: '',
          storeAddr: '',
          storePhone: '',
          contactPerson: '',
          contactPersonPhone: '',
          status: '',
        },
        dataRule: {
          organId: [
            { required: true, message: '机构编号不能为空', trigger: 'blur' }
          ],
          deptId: [
            { required: true, message: '所属部门不能为空', trigger: 'change' },
          ],
          storeId: [
            { required: true, message: '门店编号不能为空', trigger: 'blur' },
            { validator: validStoreId, trigger: 'blur' },
            {min:1,max:32,message: '门店编号长度错误，最大长度为32位'}
          ],
          storeName: [
            { required: true, message: '门店名称不能为空', trigger: 'blur' },
            { validator: validLength, trigger: 'blur' }
           /* {min:1,max:20,message: '门店名称长度错误，最大长度为20位'}*/
          ],
          storeAddr: [
            { required: false, message: '门店地址不能为空', trigger: 'blur' },
            {min:5,message: '至少五个字符'},
            {max:255,message: '门店地址长度错误，最大长度为255位'}
          ],
          storePhone: [
            { required: false, message: '门店电话不能为空', trigger: 'blur' },
            {max:16,message: '门店电话长度错误，最大长度为16位'}
          ],
          contactPerson: [
            { required: true, message: '门店联系人不能为空', trigger: 'blur' },
            {min:1,max:32,message: '门店联系人长度错误，最大长度为32位'}
          ],
          contactPersonPhone: [
            { required: true, message: '门店联系人手机号不能为空', trigger: 'blur' },
            { validator: validatePhone, trigger: 'blur' }
          ],
          status: [
            { required: true, message: '状态不能为空', trigger: 'blur' }
          ],
         /* deletedFlag: [
            { required: true, message: '删除标记：0 正常 1 删除不能为空', trigger: 'blur' }
          ],
          createdTime: [
            { required: true, message: '创建时间不能为空', trigger: 'blur' }
          ],
          updatedTime: [
            { required: true, message: '更新时间不能为空', trigger: 'blur' }
          ]*/
        },
        treeDeptData: [],
        defaultProps: {
          label: "name",
          value: "id"
        },
        dialogType:''
      }
    },
      computed: {
        ...mapState({
          userInfo: (state) => state.user.userInfo,
        }),
      },
      created() {
        this.getTreeselect()
      },
      methods: {
      getTreeselect() {
        fetchTree({
          organId:this.userInfo.organId,
          organType:this.userInfo.organType
        }).then(response => {
          this.treeDeptData = response.data.data || []
        });
      },
      async init (id,type) {
        this.dialogType = type;
        this.dataForm.id = id || 0;
        this.visible = true;
        this.canSubmit = false;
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
            this.canSubmit = true;
            if (this.dataForm.id) {
                putObj(this.dataForm).then(data => {
                  this.messageResult(data)
                }).catch(() => {
                    this.canSubmit = false;
                });
            } else {
                addObj(this.dataForm).then(data => {
                 this.messageResult(data)
                }).catch(() => {
                    this.canSubmit = false;
                });
            }
          }
        })
      },
      messageResult(res){
        if(res.data.data.code == 0){
          this.$message.success(res.data.data.data);
          this.canSubmit = false;
          this.visible = false
          this.$emit('refreshDataList')
        }else {
          this.canSubmit = false;
          this.$message.error(res.data.data.msg)
        }
      }
    }
  }
</script>
