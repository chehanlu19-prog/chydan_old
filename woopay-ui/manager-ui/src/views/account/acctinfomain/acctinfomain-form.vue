<template>
  <el-dialog :title="ismain==true?'主单详情':'子单详情'" :close-on-click-modal="false" :visible.sync="visible">
    <el-form :model="dataForm" :rules="dataRule" ref="dataForm" @keyup.enter.native="dataFormSubmit()"
      label-width="100px">
      <el-row :gutter="20" v-if="ismain==true">
        <el-col :span="12">
          <el-form-item label="账户名称" prop="acctName">
            <el-input v-model="dataForm.acctName" disabled></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="账户类型" prop="acctType">
            <el-input v-model="dataForm.acctType" disabled></el-input>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20" v-if="ismain==false">
        <el-col :span="12">
          <el-form-item label="账簿名称" prop="bookName">
            <el-input v-model="dataForm.bookName" disabled></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="账簿类型" prop="bookType">
            <el-input v-model="dataForm.bookType" disabled></el-input>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="机构编号" prop="blngSrcId">
            <el-input v-model="dataForm.blngSrcId" disabled></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="机构名称" prop="blngSrcName">
            <el-input v-model="dataForm.blngSrcName" disabled></el-input>
          </el-form-item>
        </el-col>

      </el-row>
      <el-row :gutter="20" v-if="ismain==true">
        <el-col :span="12">
          <el-form-item label="机构类型" prop="blngSrcTp">
            <el-input v-model="dataForm.blngSrcTp" disabled></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="通道名称" prop="galleryName">
            <el-input v-model="dataForm.galleryName" disabled></el-input>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20" v-if="ismain==true">
        <el-col :span="12">
          <el-form-item label="通道编号" prop="galleryId">
            <el-input v-model="dataForm.galleryId" disabled></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="外部用户ID" prop="outUserId">
            <el-input v-model="dataForm.outUserId" disabled></el-input>
            <el-button v-if="dataForm.blngSrcTp==='平台'" type="text" @click="showAcctBanlance(dataForm.outUserId)">余额信息</el-button>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12" v-if="ismain==true">
          <el-form-item label="外部通道电子账户号" prop="outAcctNo">
            <el-input v-model="dataForm.outAcctNo" disabled></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12" v-if="ismain==false">
          <el-form-item label="子账户号" prop="bookNo">
            <el-input v-model="dataForm.bookNo" disabled></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item :label="ismain==true?'账户金额':'账簿总额'" prop="totalAmt">
            <el-input v-model="dataForm.totalAmt" disabled></el-input>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item :label="ismain==true?'可用余额':'账簿可用余额'" prop="usableAmt">
            <el-input v-model="dataForm.usableAmt" disabled></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="在途余额" prop="pendAmt">
            <el-input v-model="dataForm.pendAmt" disabled></el-input>
          </el-form-item>
        </el-col>
      </el-row>
      <div v-if="ismain==false">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="ismain==true?'冻结余额':'账簿冻结余额'" prop="freezeAmt">
              <el-input v-model="dataForm.freezeAmt" disabled></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="币种" prop="currency">
              <el-input v-model="dataForm.currency" disabled></el-input>
            </el-form-item>

          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="生效时间" prop="effectTime">
              <el-input v-model="dataForm.effectTime" disabled></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="失效时间" prop="invalidTime">
              <el-input v-model="dataForm.invalidTime" disabled></el-input>
            </el-form-item>

          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="ismain==true?'账户状态':'账簿状态'" prop="status">
              <el-input v-model="dataForm.status" disabled></el-input>
            </el-form-item>
          </el-col>

        </el-row>
      </div>
      <div v-if="ismain==true">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="ismain==true?'冻结余额':'账簿冻结余额'" prop="freezeAmt">
              <el-input v-model="dataForm.freezeAmt" disabled></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="币种" prop="currency">
              <el-input v-model="dataForm.currency" disabled></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="生效时间" prop="effectTime">
              <el-input v-model="dataForm.effectTime" disabled></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="失效时间" prop="invalidTime">
              <el-input v-model="dataForm.invalidTime" disabled></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="ismain==true?'账户状态':'账簿状态'" prop="status">
              <el-input v-model="dataForm.status" disabled></el-input>
            </el-form-item>
          </el-col>

        </el-row>
      </div>

    </el-form>
    <span slot="footer" class="dialog-footer">
      <el-button @click="visible = false">关闭</el-button>
    </span>
    <AcctBanlanceDialog ref="AcctBanlanceDialog"></AcctBanlanceDialog>
  </el-dialog>
</template>

<script>
  import {
    getObj,
    addObj,
    putObj
  } from '@/api/account/acctinfomain'
  import {
    getObjs
  } from '@/api/account/acctinfoelecbook'
  import AcctBanlanceDialog from './acctBanlance-dialog.vue'
  export default {
    props: ['ismain', 'statusData', 'accbookstatusData', 'booktypeData', 'blngSrcTpData', 'galleryData', 'acctNoData',
      'acctypeData'
    ],
    components:{AcctBanlanceDialog},
    data() {
      return {
        visible: false,
        canSubmit: false,
        dataForm: {
          bookName: '',
          bookType: '',
          blngSrcName: '',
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
          updatedTime: '',
          galleryName: ''
        },
        dataRule: {

        }
      }
    },
    methods: {
      init(id) {
        this.dataForm.acctNo = id || 0;
        this.visible = true;
        this.canSubmit = true;
        this.$nextTick(() => {
          this.$refs['dataForm'].resetFields()
          if (this.dataForm.acctNo) {
            getObj(this.dataForm.acctNo).then(response => {
              this.dataForm = response.data.data;

              this.changeLabel(this.dataForm)
            })
          }
        })
      },
      showAcctBanlance(outUserId){
        this.$refs.AcctBanlanceDialog.open(outUserId)
      },
      changeLabel(paras) {
        //机构类型
        if (paras.blngSrcTp) {
          let a = this.blngSrcTpData.find(item => item.value == paras.blngSrcTp)
          a ? paras.blngSrcTp = a.label : paras.blngSrcTp = ''
        }
        //账户状态
        if (paras.status) {
          if (this.ismain == true) {
            let a = this.statusData.find(item => item.value == paras.status)
            a ? paras.status = a.label : paras.status = ''
          } else {

            let a = this.accbookstatusData.find(item => item.value == paras.status)
            a ? paras.status = a.label : paras.status = ''
          }

        }
        //账户类型
        if (paras.acctType) {
          let a = this.acctypeData.find(item => item.value == paras.acctType)
          a ? paras.acctType = a.label : paras.acctType = ''
        }
        //子账户类型
        if (paras.bookType) {
          let a = this.booktypeData.find(item => item.value == paras.bookType)
          a ? paras.bookType = a.label : paras.bookType = ''
        }
        //机构名称
        let b = this.acctNoData.find(item => item.organId == paras.blngSrcId)
        b ? paras.blngSrcName = b.name : paras.blngSrcName = '';
        let c = this.galleryData.find(item => item.galleryId == paras.galleryId)
        c ? paras.galleryName = c.galleryName : paras.galleryName = ''
      },
      inits(id) {
        this.visible = true;
        this.canSubmit = true;
        this.$nextTick(() => {
          this.$refs['dataForm'].resetFields()
          getObjs(id).then(response => {
            this.dataForm = response.data.data
            this.changeLabel(this.dataForm)
          })
        })
      },
      // 表单提交
      dataFormSubmit() {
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
