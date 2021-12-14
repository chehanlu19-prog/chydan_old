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
            @click="accountOpen(scope.row, scope.index)"
          >
            开户信息维护
          </el-button>
          <el-button
            type="text"
            size="small"
            icon="el-icon-menu"
            @click="openAccountOpen(scope.row, scope.index)"
          >
            开户
          </el-button>
        </template>
      </avue-crud>
    </basic-container>
    <el-dialog
      :visible.sync="dialogFormVisible"
      width="60%"
      @close="handleClose"
      type="border-card"
      class="execution-title"
    >
      <template>
        <avue-crud
          ref="crud"
          :page.sync="pageEx"
          :data="tableDataEx"
          :permission="permissionList"
          :table-loading="tableLoadingEx"
          :option="tableOptionExpand"
          @on-load="getListEx"
          @search-change="searchChangeEx"
          @refresh-change="refreshChangeEx"
          @size-change="sizeChangeEx"
          @current-change="currentChangeEx"
          @row-update="handleUpdateEx"
          @row-save="handleSaveEx"
          @row-del="rowDelEx"
          style="min-height: 70vh"
        >
          <!--                <template slot-scope="scope" slot="menu">-->
          <!--                  <el-button type="text" @click="handleItem1(scope.row)">详情-->
          <!--                  </el-button>-->

          <!--                  &lt;!&ndash;                <el-dropdown-item&ndash;&gt;-->
          <!--                  &lt;!&ndash;                    v-if="permissions.act_leavebill_edit"&ndash;&gt;-->
          <!--                  &lt;!&ndash;                    divided&ndash;&gt;-->
          <!--                  &lt;!&ndash;                    @click.native="handleEdit(scope.row,scope.index)">编辑&ndash;&gt;-->
          <!--                  &lt;!&ndash;                </el-dropdown-item>&ndash;&gt;-->
          <!--                </template>-->
        </avue-crud>
      </template>
      <!--        <el-dialog title="商户详情" :visible.sync="dialogVisible" width="50%" center append-to-body>-->

      <!--          <avue-form ref="form" v-model="chnPayLogData" :table-loading="tableLoading"-->
      <!--                     :option="tableOptionChnDetail">-->
      <!--          </avue-form>-->
      <!--          <template #footer>-->
      <!--					<span class="dialog-footer">-->
      <!--						&lt;!&ndash;				      <el-button @click="dialogVisible = false">取 消</el-button>&ndash;&gt;-->
      <!--						<el-button type="primary" @click="dialogVisible = false">确 定</el-button>-->
      <!--					</span>-->
      <!--          </template>-->
      <!--        </el-dialog>-->
    </el-dialog>
    <el-dialog
      title="企业用户开户信息维护"
      :visible.sync="dialogFormCorporation"
      @close="handleCloseCorporation"
    >
      <avue-form
        ref="form1"
        v-model="formDataCorporation"
        :table-loading="tableLoading"
        @submit="submitCorporation"
        :option="tableOptionCorporation"
      >
        <!-- 统⼀社会代码征 -->
        <template slot-scope="scope" slot="unifiedSocialCreditImage">
          <el-upload :headers="headers" :show-file-list="false"
              :on-success="(...args) => handleUploadSuccess(args, 'unifiedSocialCreditImage','formDataCorporation')" class="avatar-uploader"
              action="/admin/sys-file/upload">
              <img :src="unifiedSocialCreditImageUrl" class="avatar" />
          </el-upload>
        </template>
        <template slot-scope="scope" slot="approvalImage">
            <el-upload :headers="headers" :show-file-list="false"
                :on-success="(...args) => handleUploadSuccess(args, 'approvalImage','formDataCorporation')" class="avatar-uploader"
                action="/admin/sys-file/upload">
                <img :src="approvalImageUrl" class="avatar" />
            </el-upload>
        </template>
        <!--法人身份证正反面-->
        <template slot-scope="scope" slot="idCardFace">
          <el-upload
            :headers="headers"
            :show-file-list="false"
            :on-success="(...args) => handleUploadSuccess(args, 'idCardFace','formDataCorporation')"
            class="avatar-uploader"
            action="/admin/sys-file/upload"
          >
            <img id="avatar5" :src="idCardFaceUrl" class="avatar" />
          </el-upload>
        </template>
        <template slot-scope="scope" slot="idCardTna">
          <el-upload
            :headers="headers"
            :show-file-list="false"
            :on-success="(...args) => handleUploadSuccess(args, 'idCardTna','formDataCorporation')"
            class="avatar-uploader"
            action="/admin/sys-file/upload"
          >
            <img id="avatar6" :src="idCardTnaUrl" class="avatar" />
          </el-upload>
        </template>
        <!--经办人身份证正反面-->
        <template slot-scope="scope" slot="consigneeFace">
          <el-upload
            :headers="headers"
            :show-file-list="false"
            :on-success="(...args) => handleUploadSuccess(args, 'consigneeFace','formDataCorporation')"
            class="avatar-uploader"
            action="/admin/sys-file/upload"
          >
            <img id="avatar7" :src="consigneeFaceUrl" class="avatar" />
          </el-upload>
        </template>
        <template slot-scope="scope" slot="consigneeTna">
          <el-upload
            :headers="headers"
            :show-file-list="false"
            :on-success="(...args) => handleUploadSuccess(args, 'consigneeTna','formDataCorporation')"
            class="avatar-uploader"
            action="/admin/sys-file/upload"
          >
            <img id="avatar8" :src="consigneeTnaUrl" class="avatar" />
          </el-upload>
        </template>
      </avue-form>
    </el-dialog>
    <el-dialog
      title="个人工商体开户信息维护"
      :visible.sync="dialogFormRetailer"
      @close="handleCloseRetailer"
    >
      <avue-form
        ref="form3"
        v-model="formDataRetailer"
        :table-loading="tableLoading"
        @submit="submitRetailer"
        :option="tableOptionRetailer"
      >
        <template slot-scope="scope" slot="retailerLicenseImg">
          <el-upload
            :headers="headers"
            :show-file-list="false"
            :on-success="(...args) => handleUploadSuccess(args, 'retailerLicenseImg','formDataRetailer')"
            class="avatar-uploader"
            action="/admin/sys-file/upload"
          >
            <img :src="retailerLicenseImgUrl" class="avatar" />
          </el-upload>
        </template>
        <template slot-scope="scope" slot="idCardFace">
          <el-upload
            :headers="headers"
            :show-file-list="false"
            :on-success="(...args) => handleUploadSuccess(args, 'idCardFace','formDataRetailer')"
            class="avatar-uploader"
            action="/admin/sys-file/upload"
          >
            <img :src="idCardFaceUrl" class="avatar" />
          </el-upload>
        </template>
        <template slot-scope="scope" slot="idCardTna">
          <el-upload
            :headers="headers"
            :show-file-list="false"
            :on-success="(...args) => handleUploadSuccess(args, 'idCardTna','formDataRetailer')"
            class="avatar-uploader"
            action="/admin/sys-file/upload"
          >
            <img :src="idCardTnaUrl" class="avatar" />
          </el-upload>
        </template>
      </avue-form>
    </el-dialog>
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
  tableOptionCorporation,
  tableOptionIndividual,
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
import OPEN from "../components/open.vue";
export default {
  name: "coreorganinfo",
  components: { OPEN },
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
      dialogFormAccount: false,
      dialogFormRetailer: false,
      dialogFormCorporation: false,
      activeName: "first",
      //企业
      tableOptionCorporation: tableOptionCorporation,
      formDataCorporation: {},
      //个人
      tableOptionIndividual: tableOptionIndividual,
      formDataIndividual: {},
      //个体
      tableOptionRetailer: tableOptionRetailer,
      formDataRetailer: {},
      // 企业用户图片
      unifiedSocialCreditImageUrl: '',
      approvalImageUrl: '',
      // idCardFaceUrl: '',
      // idCardTnaUrl: '',
      consigneeFaceUrl: '',
      consigneeTnaUrl: '',
      // 个体工商户图片
      retailerLicenseImgUrl: '',
      idCardFaceUrl: '',
      idCardTnaUrl: '',
      headers: {
        Authorization: "Bearer " + store.getters.access_token,
      },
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
          if(data.data.code == "1"){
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
    },
    /**
     * 开户
     **/
    async openAccountOpen(row) {
      if (row.userType == "00" || row.userType == "01") {
        this.$nextTick().then(() => {
        this.$refs.OPEN.init(row);
        })
      } else {
        this.$message.warning("userType:" + row.userType);
      }
    },
    // 图片上传

    handleUploadSuccess([res, file], type, formData) {
        if(res.code==0){
            this[formData][type] = res.data
            this[formData][type].ImageContent = res.data.id
            this[`${type}Url`] = URL.createObjectURL(file.raw);
        }else{
            this.$message.warning('图片上传失败:' + res.msg)
        }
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
