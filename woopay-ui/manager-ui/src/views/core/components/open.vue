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
        <UPLOAD :imgData.sync="formDataOpenAccount.unifiedSocialCreditImage" :disabled="true"/>
      </template>
      <template slot-scope="scope" slot="approvalImage">
        <UPLOAD :imgData.sync="formDataOpenAccount.approvalImage" :disabled="true"/>
      </template>
      <!-- 法人身份证正反面 -->
      <template slot-scope="scope" slot="idCardFace">
        <UPLOAD :imgData.sync="formDataOpenAccount.idCardFace" :disabled="true"/>
      </template>
      <template slot-scope="scope" slot="idCardTna">
        <UPLOAD :imgData.sync="formDataOpenAccount.idCardTna" :disabled="true"/>
      </template>
      <!-- 个体工商户 -->
      <!-- 个体工商营业执照 -->
      <template slot-scope="scope" slot="retailerLicenseImg">
        <UPLOAD :imgData.sync="formDataOpenAccount.retailerLicenseImg" :disabled="true"/>
      </template>
      <!-- 身份证正反面 -->
      <template slot-scope="scope" slot="retailerIdCardFace">
        <UPLOAD :imgData.sync="formDataOpenAccount.retailerIdCardFace" :disabled="true"/>
      </template>
      <template slot-scope="scope" slot="retailerIdCardTna">
        <UPLOAD :imgData.sync="formDataOpenAccount.retailerIdCardTna" :disabled="true"/>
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
import UPLOAD from "../components/upload.vue"
export default {
  name: "OPEN",
  components: { UPLOAD },
  data() {
    return {
      openVisible: false,
      dialogTitle: "",
      userType: "",
      openAccountOption: "",
      formDataOpenAccount: {},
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
            // 数据赋值
            this.formDataOpenAccount[key] = items[key];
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
          if (res.data.code == "0") {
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
      this.$refs.formDataOpenAccount.clearValidate();
      this.$refs.formDataOpenAccount.resetFields();
      this.openVisible = false;
    },
  },
};
</script>
