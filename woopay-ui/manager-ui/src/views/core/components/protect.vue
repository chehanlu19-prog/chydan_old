<template>
  <el-dialog :title="dialogTitle" :visible.sync="protectVisible" @close="close">
    <avue-form ref="formDataProtectAccount" v-if="protectVisible" v-model="formDataProtectAccount" @submit="handleSubmit"
      :option="protectAccountOption">
      <!-- 企业用户 -->
      <!--经办人身份证正反面-->
      <template slot-scope="scope" slot="consigneeFace">
        <UPLOAD :imgData.sync="formDataProtectAccount.consigneeFace"/>
      </template>
      <template slot-scope="scope" slot="consigneeTna">
        <UPLOAD :imgData.sync="formDataProtectAccount.consigneeTna"/>
      </template>
      <!-- 统⼀社会代码征 -->
      <template slot-scope="scope" slot="unifiedSocialCreditImage">
        <UPLOAD :imgData.sync="formDataProtectAccount.unifiedSocialCreditImage"/>
      </template>
      <template slot-scope="scope" slot="approvalImage">
        <UPLOAD :imgData.sync="formDataProtectAccount.approvalImage"/>
      </template>
      <!--法人身份证正反面-->
      <template slot-scope="scope" slot="idCardFace">
        <UPLOAD :imgData.sync="formDataProtectAccount.idCardFace"/>
      </template>
      <template slot-scope="scope" slot="idCardTna">
        <UPLOAD :imgData.sync="formDataProtectAccount.idCardTna"/>
      </template>
      <!-- 个体工商户 -->
      <!-- 个体工商营业执照 -->
      <template slot-scope="scope" slot="retailerLicenseImg">
        <UPLOAD :imgData.sync="formDataProtectAccount.retailerLicenseImg"/>
      </template>
      <!-- 身份证正反面 -->
      <template slot-scope="scope" slot="retailerIdCardFace">
        <UPLOAD :imgData.sync="formDataProtectAccount.retailerIdCardFace"/>
      </template>
      <template slot-scope="scope" slot="retailerIdCardTna">
        <UPLOAD :imgData.sync="formDataProtectAccount.retailerIdCardTna"/>
      </template>
    </avue-form>
  </el-dialog>
</template>

<script>
  import {
    tableOptionCorporation,
    tableOptionRetailer,
  } from "@/const/crud/core/coreorganinfo";
  import {
    getOpenWindowData,
    addObj as addObjEx,
  } from "@/api/core/coreorganexpandinfo";
  import { packageData } from "@/util/util";
  import store from "@/store";
  import UPLOAD from "../components/upload.vue"
  export default {
    name: "OPEN",
    components: { UPLOAD },
    data() {
      return {
        protectVisible: false,
        dialogTitle: "",
        userType: "",
        protectAccountOption: {},
        formDataProtectAccount: {},
      };
    },
    methods: {
      async init(row) {
        this.formDataProtectAccount = {};
        if (row.userType == "00" || row.userType == "01") {
          await this.$nextTick();
          await getOpenWindowData(row.organId)
            .then(async (res) => {
              this.userType = row.userType;
              await this.resolutionData(res.data.data.base);
              if (row.userType == "00") {
                this.dialogTitle = "企业用户开户信息维护";
                // 企业
                this.protectAccountOption = tableOptionCorporation;
                // 给一些默认值
                // 经办人证件类型默认身份证
                this.formDataProtectAccount.consigneeCredentialType = "0";
                this.formDataProtectAccount.unifiedSocialCreditCode =
                  row.uniqueId;
              } else if (row.userType == "01") {
                this.dialogTitle = "个人工商体开户信息维护";
                // 个体
                this.protectAccountOption = tableOptionRetailer;
                // 给一些默认值
                // 统一社会信用代码值读取基础信息中的唯一识别号
                this.formDataProtectAccount.retailerRegNumber = row.uniqueId;
                this.formDataProtectAccount.managerCredentialType = "0";
              }
              this.formDataProtectAccount = {...row,...this.formDataProtectAccount};
              this.protectVisible = true;
            })
            .catch((err) => {
              console.log(err);
            });
        } else {
          this.$message.warning("当前是脏数据：userType:" + row.userType);
        }
      },
      // 解析返回的数据
      resolutionData(data) {
        if (data.length > 0) {
          data.forEach((item) => {
            let items = JSON.parse(item.paramValue);
            Object.keys(items).forEach((key) => {
              // 数据赋值
              this.formDataProtectAccount[key] = items[key];
            });
          });
        }else{
          this.formDataProtectAccount = {}
          // 无图片，赋值为空对象
          // key == "consigneeFace" ||
          // key == "consigneeTna" ||
          const imgList = ["unifiedSocialCreditImage","approvalImage","idCardFace","idCardTna","retailerIdCardFace","retailerIdCardTna","retailerLicenseImg"]
          imgList.forEach(key=>{
            this.formDataProtectAccount[key] = {}
          })
        }
      },
      // 组装数据
      formatData() {
        let BankAccount = {}
        let data = {}
        switch (this.userType) {
          case '00':
            // 绑卡信息
            BankAccount = {
              bankAccountNumber: '',
              bankAccountName: '',
              bankID: '',
              bankName:'',
              branchName: '',
              bankPhoneNumber: '',
              bankProvince: '',
              bankCity: ''
            }
            // 企业信息
            const CorporationInfo = {
              corporationName: '',
              corporationShort: '',
              csategoryType: '',
              corEmail: '',
              corAddress: '',
              province: '',
              city: '',
              district: '',
              industryBelongType: '',
              industry: '',
              scale: '',
              basicAcctNo: '',
              authCapital: '',
              businessScope: '',
              corType: '',
              categoryType: '',
              organId: '',
              allLicenceExpiryDate: '',
              unifiedSocialCreditCode: '',
            }
            //法人信息
            const LegalPerson = {
              legalPersonName: '',
              legalCredentialType: '',
              legalCredentialNumber: '',
              legalPersonIssDate: '',
              legalPersonExpiryDate: '',
              legalPersonContactNumber: '',
              legalPersonEmail: '',
            }
            //经办人信息
            const Consignee = {
              consigneeName: '',
              consigneeCredentialType: '',
              consigneeCredentialNumber: '',
              consigneeIssDate: '',
              consigneeExpiryDate: '',
              consigneeContactNumber: '',
            }
            //经办人影印件
            const ConsigneePhoto = {
              consigneeFace: '',
              consigneeTna: '',
            }
            //企业开户影印件
            const CorporationPhoto = {
              unifiedSocialCreditImage: '',
              approvalImage: '',
              idCardFace: '',
              idCardTna: '',
            }

            // 组装数据
            data = {
              organId: this.formDataProtectAccount.organId,
              paramName: "Retailer",
              paramValue: {
                BankAccount: packageData(BankAccount, this.formDataProtectAccount),
                CorporationInfo: packageData(CorporationInfo, this.formDataProtectAccount),
                LegalPerson: packageData(LegalPerson, this.formDataProtectAccount),
                CorporationPhoto: packageData(CorporationPhoto, this.formDataProtectAccount),
                Consignee: packageData(Consignee, this.formDataProtectAccount),
                ConsigneePhoto: packageData(ConsigneePhoto, this.formDataProtectAccount),
              }
            };
            break;
          case '01':
            // 绑卡信息
            BankAccount = {
              bindingTxSN: '',
              bankID: '',
              bankAccountNumber: '',
              bankPhoneNumber: '',
              cnapsCode: '',
              branchName: '',
              bankProvince: '',
              bankCity: '',
              operationFlag: '',
              bankCardType: '',
              userID: '',
              bankAccountName: ''
            }
            //经营者证件信息
            const RetailerCertInfo = {
              managerName: '',
              managerCredentialType: '',
              managerCredentialNumber: '',
              managerIssDate: '',
              managerExpiryDate: '',
              managerCredentialAddress: '',
              managerOccupation: '',
              managerEmail: '',
              managerContactNumber: ''
            }
            //经营者⼯商信息
            const RetailerBussInfo = {
              retailerRegNumber: '',
              retailerName: '',
              retailerFormation: '',
              retailerAddress: '',
              retailerProvince: '',
              retailerCity: '',
              retailerDistrict: '',
              retailerBusinessScope: '',
              retailerLicenseIssDate: '',
              retailerLicenseExpiryDate: ''
            }
            //经营者影印件
            const RetailerPhoto = {
              retailerLicenseImg: '',
              retailerIdCardFace: '',
              retailerIdCardTna: '',
            }
            data = {
              organId: this.formDataProtectAccount.organId,
              paramName: "RetailerCertInfo",
              paramValue: {
                // ManagerName : "",
                BankAccount: packageData(BankAccount, this.formDataProtectAccount),
                RetailerCertInfo: packageData(RetailerCertInfo, this.formDataProtectAccount),
                RetailerBussInfo: packageData(RetailerBussInfo, this.formDataProtectAccount),
                RetailerPhoto: packageData(RetailerPhoto, this.formDataProtectAccount),
              },
            }
            break
          default:
            break;
        }
        return data
      },
      /**
       * 提交按钮
       **/
      handleSubmit(form, done) {
        this.formDataProtectAccount.bankName = this.formDataProtectAccount.$bankID;
        addObjEx(this.formatData())
          .then((data) => {
            if (data.data.code == "0") {
              this.$message.success("添加成功");
              this.close();
              done();
              this.getList(this.pageEx);
            } else {
              this.$message.warning("失败:" + data.data.msg);
            }
          })
          .catch(() => {
            // loading();
          });
        done();
      },
      close() {
        this.$refs.formDataProtectAccount.resetForm();
        this.$refs.formDataProtectAccount.resetFields();
        this.$refs.formDataProtectAccount.clearValidate();
        this.protectVisible = false;
      },
    },
  };
</script>
<style lang="less" scoped>
  /deep/.el-dialog__body {
    /* background-color: #f1f1f1; */
  }

  /deep/.avue-group--arrow {
    /* margin-bottom: 20px; */
    background: #fff;
    padding: 0px 10px;
    border-radius: 6px;

    &:first-child {
      margin-bottom: 0px;
      opacity: 0;
    }

    &:last-child {
      /* margin-bottom: 40px; */
    }
  }

  /deep/.el-icon-edit-outline:before {
    color: #409eff;
  }

  /deep/.avue-group__title {
    color: #409eff;
  }

  /deep/.el-dialog__header {
    /* min-height: 54px; */
  }
</style>
