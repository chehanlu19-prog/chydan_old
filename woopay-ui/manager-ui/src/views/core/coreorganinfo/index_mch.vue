<!--
  -    Copyright (c) 2018-2025, woopay All rights reserved.
  -
  - Redistribution and use in source and binary forms, with or without
  - modification, are permitted provided that the following conditions are met:
  -
  - Redistributions of source code must retain the above copyright notice,
  - this list of conditions and the following disclaimer.
  - Redistributions in binary form must reproduce the above copyright
  - notice, this list of conditions and the following disclaimer in the
  - documentation and/or other materials provided with the distribution.
  - Neither the name of the pig4cloud.com developer nor the names of its
  - contributors may be used to endorse or promote products derived from
  - this software without specific prior written permission.
  - Author: woopay
  -->
<template>
  <div class="execution">
    <basic-container>
      <avue-crud
        ref="crud"
        :page.sync="page"
        :data="tableData"
        :permission="permissionList"
        :table-loading="tableLoading"
        :option="tableOption"
        @on-load="getList"
        @search-change="searchChange"
        @refresh-change="refreshChange"
        @size-change="sizeChange"
        @current-change="currentChange"
        @row-update="handleUpdate"
        @row-save="handleSave"
        @row-del="rowDel"
        :before-open="beforeOpen"
      >
        <template slot-scope="scope" slot="menu">
          <el-button
            type="text"
            size="small"
            icon="el-icon-menu"
            @click="handleItem(scope.row, scope.index)"
          >
            详情
          </el-button>
          <el-button
            type="text"
            size="small"
            icon="el-icon-menu"
            @click="dialogOpen(scope.row, 'PROTECT')"
          >
            开户信息维护
          </el-button>
          <el-button
            type="text"
            size="small"
            icon="el-icon-menu"
            @click="dialogOpen(scope.row, 'OPEN')"
          >
            开户
          </el-button>
        </template>
      </avue-crud>
    </basic-container>
    <!-- 开户信息维护组件 -->
    <PROTECT ref="PROTECT" />
    <!-- 开户组件 -->
    <OPEN ref="OPEN" />
  </div>
</template>

<script>
import {
  fetchList,
  getObj,
  addObj,
  putObj,
  delObj,
  AddOrUpd
} from "@/api/core/coreorganinfo";
import { packageData } from "@/util/util";
import {
  tableOption,
  tableOptionRetailer,
} from "@/const/crud/core/coreorganinfo";
import { mapGetters } from "vuex";
import { tableOption as tableOptionExpand } from "@/const/crud/core/coreorganexpandinfo";
import {
  fetchList as fetchListEx,
  getObj as getObjEx,
  addObj as addObjEx,
  putObj as putObjEx,
  delObj as delObjEx,
  getOpenWindowData
} from "@/api/core/coreorganexpandinfo";
import store from "@/store";
import PROTECT from "../components/protect.vue";
import OPEN from "../components/open.vue";
export default {
  name: "coreorganinfo",
  components: { PROTECT, OPEN },
  data() {
    return {
      searchForm: { type: "M" },
      tableData: [],
      page: {
        total: 0, // 总页数
        currentPage: 1, // 当前页数
        pageSize: 20, // 每页显示多少条
      },
      tableLoading: false,
      tableOption: tableOption,
      //扩展信息
      searchFormEx: {},
      tableDataEx: [],
      tableOptionExpand: tableOptionExpand,
      tableLoadingEx: false,
      pageEx: {
        total: 0, // 总页数
        currentPage: 1, // 当前页数
        pageSize: 20, // 每页显示多少条
      },
      dialogFormVisible: false,
    };
  },
  computed: {
    ...mapGetters(["permissions"]),
    permissionList() {
      return {
        addBtn: this.vaildData(this.permissions.core_coreorganinfo_add, false),
        delBtn: this.vaildData(this.permissions.core_coreorganinfo_del, false),
        editBtn: this.vaildData(
          this.permissions.core_coreorganinfo_edit,
          false
        ),
      };
    },
  },
  methods: {
    getList(page, params) {
      this.searchForm = { type: "M" };
      this.tableLoading = true;
      fetchList(
        Object.assign(
          {
            current: page.currentPage,
            size: page.pageSize,
          },
          params,
          this.searchForm
        )
      )
        .then((response) => {
          this.tableData = response.data.data.records;
          this.page.total = response.data.data.total;
          this.tableLoading = false;
        })
        .catch(() => {
          this.tableLoading = false;
        });
    },
    rowDel: function (row, index) {
      this.$confirm("是否确认删除", "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
      })
        .then(function () {
          return delObj(row.organId);
        })
        .then((data) => {
          this.$message.success("删除成功");
          this.getList(this.page);
        });
    },
    handleUpdate: function (row, index, done, loading) {
      putObj(row)
        .then((data) => {
          this.$message.success("修改成功");
          done();
          this.getList(this.page);
        })
        .catch(() => {
          loading();
        });
    },
    handleSave: function (row, done, loading) {
      row.type = "M";
      row.starLevel = "1";
      row.level = "1";
      addObj(row)
        .then((data) => {
          this.$message.success("添加成功");
          done();
          this.getList(this.page);
        })
        .catch(() => {
          loading();
        });
    },
    sizeChange(pageSize) {
      this.page.pageSize = pageSize;
    },
    currentChange(current) {
      this.page.currentPage = current;
    },
    searchChange(form, done) {
      this.searchForm = form;
      this.page.currentPage = 1;
      this.getList(this.page, form);
      done();
    },
    refreshChange() {
      this.getList(this.page);
    },
    beforeOpen(show, type) {
      window.boxType = type;
      show();
    },
    //扩展信息相关
    getListEx(row) {
      var data = {
        organId: row.organId,
      };
      this.tableLoadingEx = true;
      fetchListEx(Object.assign(data))
        .then((response) => {
          this.tableDataEx = response.data.data.records;
          this.tableLoadingEx = false;
        })
        .catch(() => {
          this.tableLoadingEx = false;
        });
    },
    rowDelEx: function (row, index) {
      this.$confirm("是否确认删除ID为" + row.organExpandId, "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
      })
        .then(function () {
          return delObjEx(row.organExpandId);
        })
        .then((data) => {
          this.$message.success("删除成功");
          this.getList(this.pageEx);
        });
    },
    handleUpdateEx: function (row, index, done, loading) {
      putObjEx(row)
        .then((data) => {
          this.$message.success("修改成功");
          done();
          this.getListEx(this.pageEx);
        })
        .catch(() => {
          loading();
        });
    },
    handleSaveEx: function (row, done, loading) {
      addObjEx(row)
        .then((data) => {
          this.$message.success("添加成功");
          done();
          this.getList(this.pageEx);
        })
        .catch(() => {
          loading();
        });
    },
    sizeChangeEx(pageSize) {
      this.pageEx.pageSize = pageSize;
    },
    currentChangeEx(current) {
      this.page.currentPage = current;
    },
    searchChangeEx(form, done) {
      this.searchFormEx = form;
      this.pageEx.currentPage = 1;
      this.getListEx(this.pageEx, form);
      done();
    },
    refreshChangeEx() {
      this.getList(this.page);
    },
    handleItem: function (row) {
      this.dialogFormVisible = true;
      this.getListEx(row);
      // this.tableOptionExpand.detail = true
    },
handleClose() {
      this.dialogFormVisible = false;
    },
    async accountOpen(row) {
      if (row.userType == "00" || row.userType == "01"){
        await getOpenWindowData(row.organId).then(async (res) => {
          if (row.userType == "00") {
            // 企业
            this.dialogFormCorporation = true;
            // this.formDataIndividual=row
            this.formDataCorporation = row;
            // 给一些默认值
            await this.resolutionData(res.data.data,'formDataCorporation');
            // 经办人证件类型默认身份证
            this.formDataCorporation.consigneeCredentialType = "0"
            this.formDataCorporation.unifiedSocialCreditCode=row.uniqueId
          } else if (row.userType == "01") {
            // 个体
            this.formDataRetailer = row;
            // 给一些默认值
            await this.resolutionData(res.data.data,'formDataRetailer');
            // 统一社会信用代码值读取基础信息中的唯一识别号
            this.formDataRetailer.retailerRegNumber = row.uniqueId
            this.formDataRetailer.managerCredentialType = "0"
            this.dialogFormRetailer = true;
          }
        })
        .catch((err) => {
          console.log(err);
        });
      }else{
        this.$message.warning("当前是脏数据：userType:" + row.userType);
      }
    },
    // 解析返回的数据
    resolutionData(data,formType) {
      console.log(this[formType])
      if (data.length > 0) {
        data.forEach((item) => {
          let items = JSON.parse(item.paramValue);
          Object.keys(items).forEach((key) => {
            // 缺少解析图片的代码
            // 普通数据赋值
            if (
              key == "unifiedSocialCreditImage" ||
              key == "approvalImage" ||
              key == "consigneeFace" ||
              key == "consigneeTna" ||
              key == "idCardFace" ||
              key == "idCardTna" ||
              key == "retailerLicenseImg"
            ) {
              this[`${key}Url`] = items[key].url;
            }
            this[formType][key] = items[key];
          });
        });
      }
    },
    handleCloseRetailer() {
      this.dialogFormCorporation = false;
      // this.$refs.form2.clearValidate()
      // this.$refs.form2.resetFields()
      this.$refs.form3.clearValidate();
      this.$refs.form3.resetFields();
      this.retailerLicenseImgUrl = ''
      this.idCardFaceUrl = ''
      this.idCardTnaUrl = ''
    },
    handleCloseCorporation() {
      this.dialogFormRetailer = false;
      this.$refs.form1.clearValidate();
      this.$refs.form1.resetFields();
      this.unifiedSocialCreditImageUrl = ''
      this.approvalImageUrl = ''
      this.idCardFaceUrl = ''
      this.idCardTnaUrl = ''
      this.consigneeFaceUrl = ''
      this.consigneeTnaUrl = ''
    },
    // 企业开户信息维护提交
    submitCorporation(loading, done) {
      // 绑卡信息
      const BankAccount = {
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
          categoryType:'',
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
        consigneeName : '',
        consigneeCredentialType : '',
        consigneeCredentialNumber : '',
        consigneeIssDate: '',
        consigneeExpiryDate : '',
        consigneeContactNumber : '',
      }
       //经办人影印件
      const ConsigneePhoto = {
        consigneeFace : '',
        consigneeTna : '',
      }
      //企业开户影印件
      const CorporationPhoto = {
         unifiedSocialCreditImage: '',
         approvalImage: '',
         idCardFace: '',
         idCardTna: '',
      }
      // 组装数据
      var data = {
        organId: this.formDataCorporation.organId,
        paramName: "Retailer",
        paramValue: {
          BankAccount: packageData(BankAccount,this.formDataCorporation),
          CorporationInfo: packageData(CorporationInfo,this.formDataCorporation),
          LegalPerson: packageData(LegalPerson,this.formDataCorporation),
          CorporationPhoto: packageData(CorporationPhoto,this.formDataCorporation),
          Consignee: packageData(Consignee,this.formDataCorporation),
          ConsigneePhoto: packageData(ConsigneePhoto,this.formDataCorporation),
        }
      };
      addObjEx(data)
        .then((data) => {
          if(data.code == "0"){
            this.$message.success("添加成功");
            this.$refs.form2.restFrom();
            this.dialogFormCorporation = false;
            done();
            this.getList(this.pageEx);
          }else{
            this.$message.warning("失败:" + data.data.msg);
          }
        })
        .catch(() => {
          // loading();
        });

      done();
    },
    // 个体户开户信息维护提交
    submitRetailer(loading, done) {
       // 绑卡信息
      const BankAccount = {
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
        bankAccountName:''
        }
        //经营者证件信息
        const RetailerCertInfo = {
          managerName : '',
          managerCredentialType : '',
          managerCredentialNumber : '',
          managerIssDate : '',
          managerExpiryDate : '',
          managerCredentialAddress : '',
          managerOccupation : '',
          managerEmail:'',
          managerContactNumber:''
        }
        //经营者⼯商信息
        const RetailerBussInfo = {
          retailerRegNumber : '',
          retailerName : '',
          retailerFormation : '',
          retailerAddress : '',
          retailerProvince : '',
          retailerCity : '',
          retailerDistrict : '',
          retailerBusinessScope:'',
          retailerLicenseIssDate:'',
          retailerLicenseExpiryDate:''
        }
        //经营者影印件
      const RetailerPhoto = {
         retailerLicenseImg: '',
         idCardFace: '',
         idCardTna: '',
      }
      var data = {
        organId: this.formDataRetailer.organId,
        paramName: "RetailerCertInfo",
        paramValue: {
          // ManagerName : "",
          BankAccount : packageData(BankAccount,this.formDataRetailer),
          RetailerCertInfo : packageData(RetailerCertInfo,this.formDataRetailer),
          RetailerBussInfo : packageData(RetailerBussInfo,this.formDataRetailer),
          RetailerPhoto : packageData(RetailerPhoto,this.formDataRetailer),
        },
      };
      // console.log(data)
      addObjEx(data)
        .then((data) => {
          if(data.data.code == "1"){
            this.dialogFormRetailer = false
            this.$message.success("添加成功");
            this.$refs.form3.restFrom();
            done();
            this.getList(this.pageEx);
          }else{
            this.$message.warning("失败:" + data.data.msg);
          }
        }).catch(() => {
          // loading();
        });

      done();
    },    /**
     * 开户信息维护、开户
     **/
    async dialogOpen(row,type) {
      if (row.userType == "00" || row.userType == "01") {
        this.$nextTick().then(() => {
        this.$refs[type].init(row);
        })
      } else {
        this.$message.warning("userType:" + row.userType);
      }
    },
  },
};
</script>
