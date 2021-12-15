<template>
  <el-dialog :title="dialogTitle" :visible.sync="openVisible" @close="close">
    <avue-form
      ref="formDataOpenAccount"
      v-model="formDataOpenAccount"
      @submit="handleSubmit"
      :option="openAccountOption"
      @tab-click="handleTabClick"
    >
      <!-- 企业用户 -->
      <!-- 统⼀社会代码征 -->
      <template slot-scope="scope" slot="unifiedSocialCreditImage">
        <el-upload
          :headers="headers"
          :show-file-list="false"
          :on-success="
            (...args) => handleUploadSuccess(args, 'unifiedSocialCreditImage')
          "
          class="avatar-uploader"
          action="/admin/sys-file/upload"
          disabled
        >
          <img v-if="unifiedSocialCreditImageUrl" :src="unifiedSocialCreditImageUrl" class="avatar" />
          <i v-else class="el-icon-warning-outline
          avatar-uploader-icon" />
        </el-upload>
      </template>
      <template slot-scope="scope" slot="approvalImage">
        <el-upload
          :headers="headers"
          :show-file-list="false"
          :on-success="(...args) => handleUploadSuccess(args, 'approvalImage')"
          class="avatar-uploader"
          action="/admin/sys-file/upload"
          disabled
        >
          <img v-if="approvalImageUrl" :src="approvalImageUrl" class="avatar" />
          <i v-else class="el-icon-warning-outline avatar-uploader-icon" />
        </el-upload>
      </template>
      <!-- 法人身份证正反面 -->
      <template slot-scope="scope" slot="idCardFace">
        <el-upload
          :headers="headers"
          :show-file-list="false"
          :on-success="(...args) => handleUploadSuccess(args, 'idCardFace')"
          class="avatar-uploader"
          action="/admin/sys-file/upload"
          disabled
        >
          <img v-if="idCardFaceUrl" :src="idCardFaceUrl" class="avatar" />
          <i v-else class="el-icon-warning-outline avatar-uploader-icon" />
        </el-upload>
      </template>
      <template slot-scope="scope" slot="idCardTna">
        <el-upload
          :headers="headers"
          :show-file-list="false"
          :on-success="(...args) => handleUploadSuccess(args, 'idCardTna')"
          class="avatar-uploader"
          action="/admin/sys-file/upload"
          disabled
        >
          <img v-if="idCardTnaUrl" :src="idCardTnaUrl" class="avatar" />
          <i v-else class="el-icon-warning-outline avatar-uploader-icon" />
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
          class="avatar-uploader"
          action="/admin/sys-file/upload"
          disabled
        >
          <img v-if="retailerLicenseImgUrl" :src="retailerLicenseImgUrl" class="avatar" />
          <i v-else class="el-icon-warning-outline avatar-uploader-icon" />
        </el-upload>
      </template>
      <!-- 身份证正反面 -->
      <template slot-scope="scope" slot="retailerIdCardFace">
        <el-upload
          :headers="headers"
          :show-file-list="false"
          :on-success="(...args) => handleUploadSuccess(args, 'retailerIdCardFace')"
          class="avatar-uploader"
          action="/admin/sys-file/upload"
          disabled
        >
          <img v-if="retailerIdCardFaceUrl" :src="retailerIdCardFaceUrl" class="avatar" />
          <i v-else class="el-icon-warning-outline avatar-uploader-icon" />
        </el-upload>
      </template>
      <template slot-scope="scope" slot="retailerIdCardTna">
        <el-upload
          :headers="headers"
          :show-file-list="false"
          :on-success="(...args) => handleUploadSuccess(args, 'retailerIdCardTna')"
          class="avatar-uploader"
          action="/admin/sys-file/upload"
          disabled
        >
          <img v-if="retailerIdCardTnaUrl" :src="retailerIdCardTnaUrl" class="avatar" />
          <i v-else class="el-icon-warning-outline avatar-uploader-icon" />
        </el-upload>
      </template>
    </avue-form>
  </el-dialog>
</template>

<script>
import {
  openAccountCorporationOption,
  openAccountRetailerOption,
} from "@/const/crud/core/coreorganinfo";
import {
  getOpenWindowData,
  uploadImage,
  bindBankCard,
  bindBankCardComfirm,
  accountOpen,
  signApply,
  incomeApply
} from "@/api/core/coreorganexpandinfo";
import store from "@/store";
export default {
  name: "OPEN",
  data() {
    return {
      openVisible: false,
      dialogTitle: "",
      userType: "",
      openAccountOption: "",
      formDataOpenAccount: {},
      headers: {
        Authorization: "Bearer " + store.getters.access_token,
      },
      // 企业
      unifiedSocialCreditImageUrl: "",
      approvalImageUrl: "",
      idCardFaceUrl: "",
      idCardTnaUrl: "",
      // 个体
      retailerLicenseImgUrl: "",
      retailerIdCardFaceUrl: '',
      retailerIdCardTnaUrl: '',
      tabsActives: 0,
    };
  },
  watch: {
    // 协议签署人类型
    'formDataOpenAccount.protocolSignType': {
      handler(nVal) {
        if(this.tabsActives==4){
          if (nVal == '20') { // 法人
            this.openAccountOption.group[this.tabsActives].column[2].display = true
            this.openAccountOption.group[this.tabsActives].column[3].display = true
            this.openAccountOption.group[this.tabsActives].column[4].display = true
          } else {
            this.openAccountOption.group[this.tabsActives].column[2].display = false
            this.openAccountOption.group[this.tabsActives].column[3].display = false
            this.openAccountOption.group[this.tabsActives].column[4].display = false
          }
        }
      },
      // immediate: true
    }
  },
  methods: {
    async init(row) {
      if (row.userType == "00" || row.userType == "01"){
        await getOpenWindowData(row.organId)
        .then(async (res) => {
          await this.resolutionData(res.data.data);
          this.userType = row.userType;
          if (row.userType == "00") {
            this.dialogTitle = "企业开户";
            this.openAccountOption = openAccountCorporationOption
          } else if (row.userType == "01") {
            this.dialogTitle = "个体开户";
            this.openAccountOption = openAccountRetailerOption
          }
          // 给一些默认值
          // 微信进件的模板编号默认
          this.formDataOpenAccount.protocolNumber = "000110"
          this.formDataOpenAccount.organId = row.organId;
          this.openVisible = true;
          this.changeRule(0, true);
        })
        .catch((err) => {
          console.log(err);
        });
      }else{
        this.$message.warning("当前是脏数据：userType:" + row.userType);
        return false
      }
    },
    // 解析返回的数据
    resolutionData(data) {
      if (data.length > 0) {
        data.forEach((item) => {
          let items = JSON.parse(item.paramValue);
          Object.keys(items).forEach((key) => {
            // 缺少解析图片的代码
            // 普通数据赋值
            if (
              key == "unifiedSocialCreditImage" ||
              key == "approvalImage" ||
              key == "idCardFace" ||
              key == "idCardTna" ||
              key == "retailerLicenseImg" ||
              key == "retailerIdCardFace" ||
              key == "retailerIdCardTna"
            ) {
              this[`${key}Url`] = items[key].url;
            }
            this.formDataOpenAccount[key] = items[key];
          });
        });
      }
    },
    // 图片上传
    handleUploadSuccess([res, file], type) {
      if (res.code == 0) {
        console.log(res.data);
        this.formDataOpenAccount[type] = res.data;
        this.formDataOpenAccount[type].ImageContent = res.data.id;
        this[`${type}Url`] = URL.createObjectURL(file.raw);
      } else {
        this.$message.warning("图片上传失败:" + res.msg);
      }
    },
    // 启用当前tab的rule，停用其他rule
    // tab 当前tab的index  isFirst 是否首次
    changeRule(tab, isFirst) {
      this.openAccountOption.group.forEach((item, index) => {
        item.column.forEach((columnItem) => {
          if (isFirst) {
            columnItem.rulesStore = columnItem.rules;
          }
          if (index == tab) {
            columnItem.rules = columnItem.rulesStore;
          } else {
            columnItem.rules = [];
          }
        });
      });
    },
    // tab切换
    handleTabClick(tabs, event) {
      this.tabsActives = tabs.index - 0;
      this.changeRule(tabs.index, false);
    },
    // 组装数据
    formatData(tabsActives) {
      let data = {};
      let submitUrl = "";
        switch (tabsActives) {
          case 0:
            // 影印件
            data = {
              organId: this.formDataOpenAccount.organId,
            };
            submitUrl = uploadImage;
            console.log("影印件");
            break;
          case 1:
            // 绑卡提交
            data = {
              organId: this.formDataOpenAccount.organId,
            };
            submitUrl = bindBankCard;
            console.log("绑卡提交");
            break;
          case 2:
            // 绑卡确认
            if (this.userType == "00") {
              data = {
                organId: this.formDataOpenAccount.organId,
                amount: this.formDataOpenAccount.amount,
              };
            }else{
              data = {
                organId: this.formDataOpenAccount.organId,
                smscode: this.formDataOpenAccount.smscode,
              };
            }
            submitUrl = bindBankCardComfirm;
            break;
          case 3:
            // 开户
            data = {
              organId: this.formDataOpenAccount.organId,
            };
            submitUrl = accountOpen;
            break;
          case 4:
            // 协议签署
            data = {
              organId: this.formDataOpenAccount.organId,
              protocolNumber: this.formDataOpenAccount.protocolNumber,
              protocolSignerType:this.formDataOpenAccount.protocolSignType
            };
            submitUrl = signApply;
            break;
          case 5:
            // 进件
            data = {
              organId: this.formDataOpenAccount.organId,
              category: this.formDataOpenAccount.category,
              servicePhone: this.formDataOpenAccount.servicePhone,
              // appId: this.formDataOpenAccount.appId,
              // authPath: this.formDataOpenAccount.authPath,
              // category: this.formDataOpenAccount.category,
              // payType: this.formDataOpenAccount.payType,
              // payWay: this.formDataOpenAccount.payWay,
            };
            submitUrl = incomeApply;
            break;
          default:
            break;
        }

      // 绑卡申请
      const BankAccount = {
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
      //企业开户
      // 企业开户影印件
      const CorporationPhoto = {
        unifiedSocialCreditImage: "",
        approvalImage: "",
        idCardFace: "",
        idCardTna: "",
      };
      //绑卡确认 BindConfirm是自命名的
      const BindConfirm = {
        txSN: "",
        verifyWay: "",
        smsCode: "",
        amount: "",
      };
      //开户
      const CorporationInfo = {
        corporationName: "",
        corporationShort: "",
        categoryType: "",
        corEmail: "",
        corAddress: "",
        province: "",
        city: "",
        district: "",
        industryBelongType: "",
        industry: "",
        scale: "",
        basicAcctNo: "",
        approvalNo: "",
        authCapital: "",
        businessScope: "",
        corType: "",
        unifiedSocialCreditCode: "",
        allLicenceIssDate: "",
        allLicenceExpiryDate: "",
      };
      //签约入网 Sign是自命名的
      const Sign = {
        protocolNumber: "",
      };
      //进件 Binding 自命名的
      const Binding = {
        bindingTxSN: "",
        payWay: "",
        category: "",
        payType: "",
        appID: "",
        authPath: "",
      };

      //个体开户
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
        idCardFace: "",
        idCardTna: "",
      };
      // var data = {
      //   organId: this.formDataOpenAccount.organId,
      //   paramName: "Retailer",
      //   paramValue: {
      //       BankAccount: packageData(BankAccount, this.formDataOpenAccount),
      //     //企业开户
      //     CorporationPhoto: packageData(CorporationPhoto,this.formDataOpenAccount),
      //     BindConfirm: packageData(BindConfirm, this.formDataOpenAccount),
      //     CorporationInfo: packageData(CorporationInfo,this.formDataOpenAccount),
      //     Sign: packageData(Sign, this.formDataOpenAccount),
      //     Binding: packageData(Binding, this.formDataOpenAccount),

      //     //个体开户
      //     RetailerCertInfo: packageData( RetailerCertInfo,this.formDataOpenAccount),
      //     RetailerBussInfo: packageData(RetailerBussInfo,this.formDataOpenAccount),
      //     RetailerPhoto: packageData(RetailerPhoto, this.formDataOpenAccount),
      //   }
      // };
      return { data, submitUrl };
    },
    /**
     * 提交按钮
     **/
    handleSubmit(form, done) {
      console.log(this.tabsActives);
      // 提交接口
      this.formatData(this.tabsActives)
        .submitUrl(this.formatData(this.tabsActives).data)
        .then((res) => {
          if (res.data.code == "1") {
            this.$message.success("成功");
          } else {
            this.$message.warning("失败:" + res.data.msg);
          }
        })
        .finally(() => {
          done();
        })
        .catch((err) => {
          console.log(err);
        });
    },
    close() {
      this.$refs.formDataOpenAccount.resetFields();
      this.unifiedSocialCreditImageUrl = ''
      this.approvalImageUrl = ''
      this.idCardFaceUrl = ''
      this.idCardTnaUrl = ''
      this.retailerLicenseImgUrl = ''
      this.retailerIdCardFaceUrl = ''
      this.retailerIdCardTnaUrl = ''
      this.openVisible = false;
    },
  },
};
</script>
