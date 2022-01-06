<template>
  <el-dialog
    :title="!dataForm.ruleId ? '新增' : '修改'"
    :close-on-click-modal="false"
    :visible.sync="visible">
    <el-form :model="dataForm" :rules="dataRule" ref="dataForm" @keyup.enter.native="dataFormSubmit()" label-width="110px">
    <el-form-item label="规则名称" prop="ruleName">
      <el-input v-model="dataForm.ruleName" placeholder="规则名称"></el-input>
    </el-form-item>
    <el-form-item label="所属源类型" prop="blngSrcType">
      <el-select :disabled="disabled" v-model="dataForm.blngSrcType" clearable placeholder="请选择" @change="getOrgan" style="width:100%">
        <el-option v-for="item in BlngSrcTypeList" :key="item.value" :label="item.label"
                   :value="item.value"  />
      </el-select>
    </el-form-item>
    <el-form-item label="所属源" prop="blngSrcId">
      <el-select :disabled="disabled" v-model="dataForm.blngSrcId" placeholder="所属源" style="width:100%">
        <el-option v-for="(item,index) in coreorganinfoList" :key="index" :label="item.name" :value="item.organId">
        </el-option>
      </el-select>
    </el-form-item>
    <el-form-item label="计费类型" prop="type">
      <el-select :disabled="disabled" v-model="dataForm.type" placeholder="计费类型" style="width:100%">
        <el-option v-for="(item,index) in CalctypeList" :key="index" :label="item.label" :value="item.value">
        </el-option>
      </el-select>

    </el-form-item>
    <el-form-item label="计费类目" prop="category" v-if="dataForm.type=='01' || dataForm.type=='02'">
      <el-select :disabled="disabled" v-model="dataForm.category" placeholder="计费类目" style="width:100%">
        <el-option v-for="(item,index) in CalccategoryList" :key="index" :label="item.label" :value="item.value">
        </el-option>
      </el-select>

    </el-form-item>
    <el-form-item label="所属通道" prop="blngGalleryNo" v-if="dataForm.type=='03' || dataForm.type=='04'">
      <el-select :disabled="disabled" v-model="dataForm.blngGalleryNo" placeholder="所属通道" style="width:100%">
        <el-option v-for="(item,index) in coreacqgalleryinfoList" :key="index" :label="item.galleryName" :value="item.galleryId">
        </el-option>
      </el-select>

    </el-form-item>
      <el-form-item label="支付方式" prop="payMethId" v-if="dataForm.type=='03' || dataForm.type=='04'">
        <el-select :disabled="disabled" v-model="dataForm.payMethId" placeholder="支付方式" style="width:100%">
          <el-option v-for="(item,index) in paymethodList" :key="index" :label="item.payMethName" :value="item.payMethId">
          </el-option>
        </el-select>

      </el-form-item>
      <el-form-item label="支付产品类型" prop="payChannel" v-if="dataForm.payMethId=='00'">
        <el-select :disabled="disabled" v-model="dataForm.payChannel" placeholder="支付产品类型" style="width:100%">
          <el-option v-for="(item,index) in paychannelList" :key="index" :label="item.label" :value="item.value">
          </el-option>
        </el-select>

      </el-form-item>
    <el-form-item label="计费公式" prop="formula">
      <el-input v-model="dataForm.formula" placeholder="计费公式"></el-input>
    </el-form-item>
    <el-form-item label="状态" prop="status">
      <el-select v-model="dataForm.status" placeholder="状态" style="width:100%">
        <el-option v-for="(item,index) in CalcstatusList" :key="index" :label="item.label" :value="item.value">
        </el-option>
      </el-select>

    </el-form-item>
   <!-- <el-form-item label="删除标记" prop="deletedFlag">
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
    </el-form-item>-->
    </el-form>
    <span slot="footer" class="dialog-footer">
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" @click="dataFormSubmit()" v-if="canSubmit">确定</el-button>
    </span>
  </el-dialog>
</template>

<script>
    import {getObj, addObj, putObj,validateName} from '@/api/calccostrule/calccostrule'
    import {
      getPTSelectDic
    } from '@/api/core/coreorganinfo'
    import {mapState} from 'vuex'

    export default {
      props:['BlngSrcTypeList','CalctypeList','CalccategoryList','CalcstatusList','coreacqgalleryinfoList','paymethodList','paychannelList'],
    data () {
      const validateruleName = (rule, value, callback) => {
        if(this.dataForm.ruleId && this.orgindataForm.ruleName!=value || !this.dataForm.ruleId ){//修改并且值不一样
          validateName({
            ruleName:value
          }).then(response => {
            const result = response.data.data;
            if (result && result.length !== 0) {
              callback(new Error('规则名称已存在'))
            } else {
              callback()
            }
          })
        }else{
          callback()
        }

      }
      return {
        visible: false,
        canSubmit: false,
        dataForm: {
          ruleId: '',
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
          updatedTime: '',
          payMethId:'',
          payChannel:''
        },
        dataRule: {
          ruleName: [
            { required: true, message: '规则名称不能为空', trigger: 'blur' },
            { validator: validateruleName, trigger: 'blur' }
          ],
          blngSrcType: [
            { required: true, message: '所属源类型不能为空', trigger: 'blur' }
          ],
          blngSrcId: [
            { required: true, message: '所属源不能为空', trigger: 'change' }
          ],
          blngGalleryNo: [
            { required: true, message: '所属通道不能为空', trigger: 'change' }
          ],
          type: [
            { required: true, message: '计费类型不能为空', trigger: 'change' }
          ],
          payMethId: [
            { required: true, message: '支付方式不能为空', trigger: 'change' }
          ],
          payChannel: [
            { required: true, message: '支付产品类型不能为空', trigger: 'change' }
          ],
        /*  category: [
            { required: true, message: '计费类目不能为空', trigger: 'blur' }
          ],*/
          formula: [
            { required: true, message: '计费公式不能为空', trigger: 'blur' }
          ],
          status: [
            { required: true, message: '状态不能为空', trigger: 'change' }
          ],
         /* deletedFlag: [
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
          ]*/
        },
        orgindataForm:{},
        coreorganinfoList:[],
        disabled:false
      }
    },
      computed: {
        ...mapState({
          userInfo: (state) => state.user.userInfo,
        }),
      },
      methods: {
        async getOrgan(v){
          this.dataForm.blngSrcId='';
          this.coreorganinfoList= [];
          this.loading = true;
          let res = await  getPTSelectDic({
            type: v || this.dataForm.blngSrcType
          })
          this.loading = false;
          this.coreorganinfoList= res.data.data;
        },
      init (id) {
        this.dataForm.ruleId = id || 0;
        this.coreorganinfoList= [];
        this.visible = true;
        this.canSubmit = true;
        this.$nextTick(() => {
          this.$refs['dataForm'].resetFields();
          if (this.dataForm.ruleId) {//编辑
            getObj(this.dataForm.ruleId).then(async response => {
                await this.getOrgan(response.data.data.blngSrcType)
                this.dataForm = response.data.data;
                this.orgindataForm = {...this.dataForm};
            })
            this.disabled=true;
          }else{
            this.disabled=false;
            this.dataForm={
              ruleId: '',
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
              updatedTime: '',
              payMethId:'',
              payChannel:''
            }
            this.orgindataForm = {...this.dataForm};
          }
        })
      },
      // 表单提交
      dataFormSubmit () {
        this.$refs['dataForm'].validate((valid) => {
          if (valid) {
            this.canSubmit = false;
            if (this.dataForm.ruleId) {
              this.dataForm.updatedUserId = this.userInfo.userId;
                putObj(this.dataForm).then(data => {
                    this.$notify.success('修改成功')
                    this.visible = false
                    this.$emit('refreshDataList')
                }).catch(() => {
                    this.canSubmit = true;
                });
            } else {
                this.dataForm.createdUserId = this.userInfo.userId;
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
