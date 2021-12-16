<template>
  <el-dialog :title="dialogTitle" :visible.sync="protectVisible" @close="close">
    <avue-form
      ref="formDataProtectAccount"
      v-model="formDataProtectAccount"
      @submit="handleSubmit"
      :option="protectAccountOption"
    >
      <!-- 企业用户 -->
      <!--经办人身份证正反面-->
      <!-- <template slot-scope="scope" slot="consigneeFace">
        <el-upload :headers="headers" :show-file-list="false"
          :on-success="(...args) => handleUploadSuccess(args, 'consigneeFace')"
          class="avatar-uploader" action="/admin/sys-file/upload">
          <img v-if="consigneeFaceUrl" :src="consigneeFaceUrl" class="avatar" />
          <i v-else class="el-icon-plus avatar-uploader-icon" />
        </el-upload>
      </template>
      <template slot-scope="scope" slot="consigneeTna">
        <el-upload :headers="headers" :show-file-list="false"
          :on-success="(...args) => handleUploadSuccess(args, 'consigneeTna')"
          class="avatar-uploader" action="/admin/sys-file/upload">
          <img v-if="consigneeTnaUrl" :src="consigneeTnaUrl" class="avatar" />
          <i v-else class="el-icon-plus avatar-uploader-icon" />
        </el-upload>
      </template> -->
      <!-- 统⼀社会代码征 -->
      <template slot-scope="scope" slot="unifiedSocialCreditImage">
        <el-upload
          :headers="headers"
          :show-file-list="false"
          :on-success="
            (...args) => handleUploadSuccess(args, 'unifiedSocialCreditImage')
          "
          :before-upload="beforeAvatarUpload"
          class="avatar-uploader"
          action="/admin/sys-file/upload"
        >
          <img
            v-if="unifiedSocialCreditImageUrl"
            :src="unifiedSocialCreditImageUrl"
            class="avatar"
          />
          <i v-else class="el-icon-plus avatar-uploader-icon" />
        </el-upload>
      </template>
      <template slot-scope="scope" slot="approvalImage">
        <el-upload
          :headers="headers"
          :show-file-list="false"
          :on-success="(...args) => handleUploadSuccess(args, 'approvalImage')"
          :before-upload="beforeAvatarUpload"
          class="avatar-uploader"
          action="/admin/sys-file/upload"
        >
          <img v-if="approvalImageUrl" :src="approvalImageUrl" class="avatar" />
          <i v-else class="el-icon-plus avatar-uploader-icon" />
        </el-upload>
      </template>
      <!--法人身份证正反面-->
      <template slot-scope="scope" slot="idCardFace">
        <el-upload
          :headers="headers"
          :show-file-list="false"
          :on-success="(...args) => handleUploadSuccess(args, 'idCardFace')"
          :before-upload="beforeAvatarUpload"
          class="avatar-uploader"
          action="/admin/sys-file/upload"
        >
          <img v-if="idCardFaceUrl" :src="idCardFaceUrl" class="avatar" />
          <i v-else class="el-icon-plus avatar-uploader-icon" />
        </el-upload>
      </template>
      <template slot-scope="scope" slot="idCardTna">
        <el-upload
          :headers="headers"
          :show-file-list="false"
          :on-success="(...args) => handleUploadSuccess(args, 'idCardTna')"
          :before-upload="beforeAvatarUpload"
          class="avatar-uploader"
          action="/admin/sys-file/upload"
        >
          <img v-if="idCardTnaUrl" :src="idCardTnaUrl" class="avatar" />
          <i v-else class="el-icon-plus avatar-uploader-icon" />
        </el-upload>
      </template>
      <!-- 个体工商户 -->
      <!-- 个体工商营业执照 -->
      <template slot-scope="scope" slot="retailerLicenseImg">
        <el-upload
          :headers="headers"
          :show-file-list="false"
          :on-success="
            (...args) => handleUploadSuccess(args, 'retailerLicenseImg')
          "
          :before-upload="beforeAvatarUpload"
          class="avatar-uploader"
          action="/admin/sys-file/upload"
        >
          <img
            v-if="retailerLicenseImgUrl"
            :src="retailerLicenseImgUrl"
            class="avatar"
          />
          <i v-else class="el-icon-plus avatar-uploader-icon" />
        </el-upload>
      </template>
      <!-- 身份证正反面 -->
      <template slot-scope="scope" slot="retailerIdCardFace">
        <el-upload
          :headers="headers"
          :show-file-list="false"
          :on-success="
            (...args) => handleUploadSuccess(args, 'retailerIdCardFace')
          "
          :before-upload="beforeAvatarUpload"
          class="avatar-uploader"
          action="/admin/sys-file/upload"
        >
          <img
            v-if="retailerIdCardFaceUrl"
            :src="retailerIdCardFaceUrl"
            class="avatar"
          />
          <i v-else class="el-icon-plus avatar-uploader-icon" />
        </el-upload>
      </template>
      <template slot-scope="scope" slot="retailerIdCardTna">
        <el-upload
          :headers="headers"
          :show-file-list="false"
          :on-success="
            (...args) => handleUploadSuccess(args, 'retailerIdCardTna')
          "
          :before-upload="beforeAvatarUpload"
          class="avatar-uploader"
          action="/admin/sys-file/upload"
        >
          <img
            v-if="retailerIdCardTnaUrl"
            :src="retailerIdCardTnaUrl"
            class="avatar"
          />
          <i v-else class="el-icon-plus avatar-uploader-icon" />
        </el-upload>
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
export default {
  name: "OPEN",
  data() {
    return {
      protectVisible: false,
      dialogTitle: "",
      userType: "",
      protectAccountOption: {},
      formDataProtectAccount: {},
      headers: {
        Authorization: "Bearer " + store.getters.access_token,
      },
      // 企业用户图片
      unifiedSocialCreditImageUrl: "",
      approvalImageUrl: "",
      idCardFaceUrl: "",
      idCardTnaUrl: "",
      consigneeFaceUrl: "",
      consigneeTnaUrl: "",
      // 个体工商户图片
      retailerLicenseImgUrl: "",
      retailerIdCardFaceUrl: "",
      retailerIdCardTnaUrl: "",
    };
  },
  methods: {
    async init(row) {
      if (row.userType == "00" || row.userType == "01") {
        await this.$nextTick();
        await getOpenWindowData(row.organId)
          .then(async (res) => {
            this.userType = row.userType;
            this.formDataProtectAccount = row;
            await this.resolutionData(res.data.data);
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
            this.protectVisible = true;
          })
          .catch((err) => {
            console.log(err);
          });
        }
      },
      // 图片上传
      handleUploadSuccess([res, file], type) {
        if (res.code == 0) {
          console.log(res.data);
          this.formDataProtectAccount[type] = res.data;
          this.formDataProtectAccount[type].ImageContent = res.data.id;
          this[`${type}Url`] = URL.createObjectURL(file.raw);
        } else {
          this.$message.warning("图片上传失败:" + res.msg);
        }
      },
       //限制用户上传的图片格式和大小
    beforeAvatarUpload(file) {
      var testmsg = file.name.substring(file.name.lastIndexOf(".") + 1).toUpperCase();
      const isJPG = testmsg === "JPG"||testmsg === "BMP"||testmsg === "PNG";
      const isLt2M = file.size / 1024 / 1024 < 1.8;

      if (!isJPG) {
        this.$message.error("上传头像图片只能是 JPG、BMP、PNG格式!");
        reject();
      }
      if (!isLt2M) {
        this.$message.error("上传头像图片大小不能超过 1.8MB!");
        reject();
      }
      return isJPG && isLt2M;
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
              unifiedSocialCreditCode:'',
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
            // const ConsigneePhoto = {
            //   consigneeFace: '',
            //   consigneeTna: '',
            // }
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
                // ConsigneePhoto: packageData(ConsigneePhoto, this.formDataProtectAccount),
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
        addObjEx(this.formatData())
          .then((data) => {
            if (data.data.code == "0") {
              this.$message.success("添加成功");
              this.close()
              done();
              this.getList(this.pageEx);
            } else {
              this.$message.warning("失败:" + data.data.msg);
            }
            this.formDataProtectAccount[key] = items[key];
          });
    },
    // 图片上传
    handleUploadSuccess([res, file], type) {
      if (res.code == 0) {
        console.log(res.data);
        this.formDataProtectAccount[type] = res.data;
        this.formDataProtectAccount[type].ImageContent = res.data.id;
        this[`${type}Url`] = URL.createObjectURL(file.raw);
      } else {
        this.$message.warning("图片上传失败:" + res.msg);
      }
    },
   
    // 组装数据
    formatData() {
      let BankAccount = {};
      let data = {};
      switch (this.userType) {
        case "00":
          // 绑卡信息
          BankAccount = {
            bankAccountNumber: "",
            bankAccountName: "",
            bankID: "",
            branchName: "",
            bankPhoneNumber: "",
            bankProvince: "",
            bankCity: "",
          };
          // 企业信息
          const CorporationInfo = {
            corporationName: "",
            corporationShort: "",
            csategoryType: "",
            corEmail: "",
            corAddress: "",
            province: "",
            city: "",
            district: "",
            industryBelongType: "",
            industry: "",
            scale: "",
            basicAcctNo: "",
            authCapital: "",
            businessScope: "",
            corType: "",
            categoryType: "",
            organId: "",
            allLicenceExpiryDate: "",
            unifiedSocialCreditCode: "",
          };
          //法人信息
          const LegalPerson = {
            legalPersonName: "",
            legalCredentialType: "",
            legalCredentialNumber: "",
            legalPersonIssDate: "",
            legalPersonExpiryDate: "",
            legalPersonContactNumber: "",
            legalPersonEmail: "",
          };
          //经办人信息
          const Consignee = {
            consigneeName: "",
            consigneeCredentialType: "",
            consigneeCredentialNumber: "",
            consigneeIssDate: "",
            consigneeExpiryDate: "",
            consigneeContactNumber: "",
          };
          //经办人影印件
          // const ConsigneePhoto = {
          //   consigneeFace: '',
          //   consigneeTna: '',
          // }
          //企业开户影印件
          const CorporationPhoto = {
            unifiedSocialCreditImage: "",
            approvalImage: "",
            idCardFace: "",
            idCardTna: "",
          };
          // 组装数据
          data = {
            organId: this.formDataProtectAccount.organId,
            paramName: "Retailer",
            paramValue: {
              BankAccount: packageData(
                BankAccount,
                this.formDataProtectAccount
              ),
              CorporationInfo: packageData(
                CorporationInfo,
                this.formDataProtectAccount
              ),
              LegalPerson: packageData(
                LegalPerson,
                this.formDataProtectAccount
              ),
              CorporationPhoto: packageData(
                CorporationPhoto,
                this.formDataProtectAccount
              ),
              Consignee: packageData(Consignee, this.formDataProtectAccount),
              // ConsigneePhoto: packageData(ConsigneePhoto, this.formDataProtectAccount),
            },
          };
          break;
        case "01":
          // 绑卡信息
          BankAccount = {
            bindingTxSN: "",
            bankID: "",
            bankAccountNumber: "",
            bankPhoneNumber: "",
            cnapsCode: "",
            branchName: "",
            bankProvince: "",
            bankCity: "",
            operationFlag: "",
            bankCardType: "",
            userID: "",
            bankAccountName: "",
          };
          //经营者证件信息
          const RetailerCertInfo = {
            managerName: "",
            managerCredentialType: "",
            managerCredentialNumber: "",
            managerIssDate: "",
            managerExpiryDate: "",
            managerCredentialAddress: "",
            managerOccupation: "",
            managerEmail: "",
            managerContactNumber: "",
          };
          //经营者⼯商信息
          const RetailerBussInfo = {
            retailerRegNumber: "",
            retailerName: "",
            retailerFormation: "",
            retailerAddress: "",
            retailerProvince: "",
            retailerCity: "",
            retailerDistrict: "",
            retailerBusinessScope: "",
            retailerLicenseIssDate: "",
            retailerLicenseExpiryDate: "",
          };
          //经营者影印件
          const RetailerPhoto = {
            retailerLicenseImg: "",
            retailerIdCardFace: "",
            retailerIdCardTna: "",
          };
          data = {
            organId: this.formDataProtectAccount.organId,
            paramName: "RetailerCertInfo",
            paramValue: {
              // ManagerName : "",
              BankAccount: packageData(
                BankAccount,
                this.formDataProtectAccount
              ),
              RetailerCertInfo: packageData(
                RetailerCertInfo,
                this.formDataProtectAccount
              ),
              RetailerBussInfo: packageData(
                RetailerBussInfo,
                this.formDataProtectAccount
              ),
              RetailerPhoto: packageData(
                RetailerPhoto,
                this.formDataProtectAccount
              ),
            },
          };
          break;
        default:
          break;
      }
      return data;
    },
    /**
     * 提交按钮
     **/
    handleSubmit(form, done) {
      addObjEx(this.formatData())
        .then((data) => {
          if (data.data.code == "1") {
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
      this.$refs.formDataProtectAccount.resetFields();
      this.$refs.formDataProtectAccount.clearValidate();
      this.unifiedSocialCreditImageUrl = "";
      this.approvalImageUrl = "";
      this.idCardFaceUrl = "";
      this.idCardTnaUrl = "";
      this.consigneeFaceUrl = "";
      this.consigneeTnaUrl = "";
      this.retailerLicenseImgUrl = "";
      this.retailerIdCardFaceUrl = "";
      this.retailerIdCardTnaUrl = "";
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
