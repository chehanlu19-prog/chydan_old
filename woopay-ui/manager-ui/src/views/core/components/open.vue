<template>
  <el-dialog :title="dialogTitle" :visible.sync="openVisible" @close="close">
    <avue-form
      ref="formDataOpenAccount"
      v-model="formDataOpenAccount"
      @submit="handleSubmit"
      :option="openAccountOption"
      @tab-click="handleTabClick"
    >
      <!-- 影印件采集申请结果 -->
      <template slot-scope="scope" slot="corporationPhotoApplyMsg">
          <el-tag :type="formDataOpenAccount.corporationPhotoApplyStatus=='S'?'success':'warning'">{{formDataOpenAccount.corporationPhotoApplyMsg}}</el-tag>
      </template>

      <!-- 影印件采集申请结果描述 -->
      <template slot-scope="scope" slot="corporationPhotoNotifyMsg">
        <span>{{formDataOpenAccount.corporationPhotoNotifyMsg}}</span>

      </template>

      <!-- 绑卡提交申请结果 -->
      <template slot-scope="scope" slot="bankAccountApplyMsg">
        <el-tag :type="formDataOpenAccount.bankAccountApplyStatus=='S'?'success':'warning'">{{formDataOpenAccount.bankAccountApplyMsg}}</el-tag>
      </template>
      <!-- 绑卡确认申请结果 -->
      <template slot-scope="scope" slot="bindConfirmApplyMsg">
        <el-tag :type="formDataOpenAccount.bindConfirmApplyStatus=='S'?'success':'warning'">{{formDataOpenAccount.bindConfirmApplyMsg}}</el-tag>
      </template>
      <!-- 开户申请结果 -->
      <template slot-scope="scope" slot="corporationInfoApplyMsg">
        <el-tag :type="formDataOpenAccount.corporationInfoApplyStatus=='S'?'success':'warning'">{{formDataOpenAccount.corporationInfoApplyMsg}}</el-tag>
      </template>
      <!-- 协议签署申请结果 -->
      <template slot-scope="scope" slot="signApplyMsg">
        <el-tag :type="formDataOpenAccount.signApplyStatus=='S'?'success':'warning'">{{formDataOpenAccount.signApplyMsg}}</el-tag>
      </template>
      <!-- 微信进件申请结果 -->
      <template slot-scope="scope" slot="bindingApplyMsg">
        <el-tag :type="formDataOpenAccount.bindingApplyStatus=='S'?'success':'warning'">{{formDataOpenAccount.bindingApplyMsg}}</el-tag>
      </template>

      <!-- 微信进件申请结果描述 -->
      <template slot-scope="scope" slot="bindingNotifyMsg">
        <span>{{formDataOpenAccount.bindingNotifyMsg}}</span>
      </template>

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

	  <template slot-scope="scope" slot="consigneeFace">
	    <UPLOAD :imgData.sync="formDataOpenAccount.consigneeFace"/>
	  </template>
	  <template slot-scope="scope" slot="consigneeTna">
	    <UPLOAD :imgData.sync="formDataOpenAccount.consigneeTna"/>
	  </template>

      <!-- 跳转签约地址 -->
      <template slot-scope="scope" slot="redirectUrl">
        <span class="redirect-url" @click="jumpUrl">前往签约</span>
      </template>
	   <template slot-scope="scope" slot="menuForm" v-if="tabsActives==0">
	        <el-button @click="retrySubmit" :loading="retryloading">补发提交</el-button>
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
  incomeApply,
  uploadImagerRetry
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
      retryloading:false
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
          this.userType = row.userType;
          if (row.userType == "00") {
            this.dialogTitle = "企业开户";
            this.openAccountOption = openAccountCorporationOption
          } else if (row.userType == "01") {
            this.dialogTitle = "个体开户";
            this.openAccountOption = openAccountRetailerOption
          }
          await this.resolutionBaseData(res.data.data.base);
          await this.resolutionApplyData(res.data.data.apply);
          // 给一些默认值
          // 微信进件的模板编号默认
          this.formDataOpenAccount.protocolNumber = ""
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
    // 解析返回的详情数据
    resolutionBaseData(data) {
      if (data.length > 0) {
        data.forEach((item) => {
          let items = JSON.parse(item.paramValue);
          Object.keys(items).forEach((key) => {
            // 数据赋值
            this.formDataOpenAccount[key] = items[key];
          });
        });
      }else{
        this.formDataOpenAccount = {}
        // 无图片，赋值为空对象
        // key == "consigneeFace" ||
        // key == "consigneeTna" ||
        const imgList = ["unifiedSocialCreditImage","approvalImage","idCardFace","idCardTna","retailerIdCardFace","retailerIdCardTna","retailerLicenseImg"]
        imgList.forEach(key=>{
          this.formDataOpenAccount[key] = {}
        })
      }
    },
    // 解析返回的申请数据
    resolutionApplyData(data){
      if(data.length>0){
        data.forEach(item=>{
          if(item.applyType == '01'){ // 影印件申请结果
            this.openAccountOption.group[0].column[0].display = true;
            this.openAccountOption.group[0].column[1].display = true;
            this.formDataOpenAccount.corporationPhotoApplyMsg = item.applyMsg;
            this.formDataOpenAccount.corporationPhotoNotifyMsg = item.notifyMsg;
            this.formDataOpenAccount.corporationPhotoApplyStatus = item.applyStatus
          }else if(item.applyType == '02'){ // 绑卡提交申请结果
            this.openAccountOption.group[1].column[0].display = true
            this.formDataOpenAccount.bankAccountApplyMsg = item.applyMsg
            this.formDataOpenAccount.bankAccountApplyStatus = item.applyStatus
          }else if(item.applyType == '03'){ // 绑卡确认申请结果
            this.openAccountOption.group[2].column[0].display = true
            this.formDataOpenAccount.bindConfirmApplyMsg = item.applyMsg
            this.formDataOpenAccount.bindConfirmApplyStatus = item.applyStatus
          }else if(item.applyType == '04'){ // 开户申请结果
            this.openAccountOption.group[3].column[0].display = true
            this.formDataOpenAccount.corporationInfoApplyMsg = item.applyMsg
            this.formDataOpenAccount.corporationInfoApplyStatus = item.applyStatus
          }else if(item.applyType == '05'){ // 协议签署申请结果
            this.openAccountOption.group[4].column[0].display = true
            this.formDataOpenAccount.signApplyMsg = item.applyMsg
            this.formDataOpenAccount.signApplyStatus = item.applyStatus
          }else if(item.applyType == '06'){ // 微信进件申请结果
            this.openAccountOption.group[5].column[0].display = true;
            this.openAccountOption.group[5].column[1].display = true;
            this.formDataOpenAccount.bindingApplyMsg = item.applyMsg;
            this.formDataOpenAccount.bindingNotifyMsg = item.notifyMsg;
            this.formDataOpenAccount.bindingApplyStatus = item.applyStatus
          }
        })
      }
    },
    // 协议签署-跳转签约地址
    jumpUrl(){
      window.open("https://elr.cpcn.com.cn/EnrollmentWeb/",'_blank')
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
    formatData(tabsActives,type) {
      let data = {};
      let submitUrl = "";
        switch (tabsActives) {
          case 0:
            // 影印件
            data = {
              organId: this.formDataOpenAccount.organId,
            };
			if(type=='retry'){
				submitUrl = uploadImagerRetry;
			}else{
				submitUrl = uploadImage;
			}
            break;
          case 1:
            // 绑卡提交
            data = {
              organId: this.formDataOpenAccount.organId,
            };
            submitUrl = bindBankCard;
            break;
          case 2:
            // 绑卡确认
            if (this.userType == "00") { // 企业
              data = {
                organId: this.formDataOpenAccount.organId,
                amount: this.formDataOpenAccount.amount,
              };
            }else if(this.userType == "01"){ // 个体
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
	//补发提交
	retrySubmit(){
      this.retryloading = true;
		this.formatData(this.tabsActives,'retry')
		  .submitUrl(this.formatData(this.tabsActives,'retry').data)
		  .then((res) => {
        this.retryloading = false;
		    if (res.data.code == "0") {
		      this.$message.success("成功");
		    } else {
		      this.$message.warning("失败:" + res.data.msg);
		    }
		  })
		  .catch((err) => {
        this.retryloading = false;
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
<style>
  .redirect-url{
    color: #409EFF;
    cursor: pointer;
    border-bottom: 1px solid #409EFF;
  }

</style>
