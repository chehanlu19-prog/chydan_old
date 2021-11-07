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
            <avue-crud ref="crud"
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
                       @row-del="rowDel">
				<template slot-scope="scope" slot="menu">
					 <el-button
					   type="text"
					   size="small"
					   icon="el-icon-menu"
					   @click="handleItem(scope.row,scope.index)">详情
					 </el-button>
				</template>
            </avue-crud>
        </basic-container>
		<el-dialog title="个人用户详情" :visible.sync="dialogFormVisible" width="60%" @close="handleClose" type="border-card" >
		  <template>
		        <avue-form ref="form"
		                   v-model="formDataPerson"
		                   :table-loading="tableLoadingDetail"
		                   :option="tableOptionForm"
		        >
		        </avue-form>
		  </template>
		</el-dialog>
		<el-dialog title="二级商户详情" :visible.sync="dialogFormMerchant" width="50%" @close="handleClose" type="border-card" >
		  <template>
		        <avue-form ref="form"
		                   v-model="formDataMerchant"
		                   :table-loading="tableLoadingDetail"
		                   :option="tableOptionFormLog"
		        >
		        </avue-form>
		  </template>
		</el-dialog>
    </div>
</template>

<script>
    import {fetchList, getObj, addObj, putObj, delObj} from '@/api/base/vuserapplication'
    import {tableOption} from '@/const/crud/base/vuserapplication'
	import {tableOption as tableOptionForm} from '@/const/crud/base/vpersonapplydetail'
	import {tableOption as tableOptionFormLog} from '@/const/crud/base/vmerchantapplydetail'
    import {mapGetters} from 'vuex'
	import {getObj as getPerson} from '@/api/base/vpersonapplydetail'
	import {getObj as getMerchant} from '@/api/base/vmerchantapplydetail'

    export default {
        name: 'vuserapplication',
        data() {
            return {
                searchForm: {},
                tableData: [],
                page: {
                    total: 0, // 总页数
                    currentPage: 1, // 当前页数
                    pageSize: 20 // 每页显示多少条
                },
                tableLoading: false,
              tableLoadingDetail:false,
                tableOption: tableOption,
				//////////////////////////////////////////
				dialogFormVisible:false,
				dialogFormMerchant:false,
				formDataPerson:[],
				formDataMerchant:[],
				tableOptionForm:tableOptionForm,
				tableOptionFormLog:tableOptionFormLog
            }
        },
        computed: {
            ...mapGetters(['permissions']),
            permissionList() {
                return {
                    addBtn: this.vaildData(this.permissions.base_vuserapplication_add, false),
                    delBtn: this.vaildData(this.permissions.base_vuserapplication_del, false),
                    editBtn: this.vaildData(this.permissions.base_vuserapplication_edit, false)
                };
            }
        },
        methods: {
            getList(page, params) {
                this.tableLoading = true
                fetchList(Object.assign({
                    current: page.currentPage,
                    size: page.pageSize
                }, params, this.searchForm
				 )).then(response => {
                    this.tableData = response.data.data.records
                    this.page.total = response.data.data.total
                    this.tableLoading = false
                }).catch(() => {
                    this.tableLoading=false
                })
            },
            rowDel: function (row, index) {
                this.$confirm('是否确认删除ID为' + row.applyId, '提示', {
                    confirmButtonText: '确定',
                    cancelButtonText: '取消',
                    type: 'warning'
                }).then(function () {
                    return delObj(row.applyId)
                }).then(data => {
                    this.$message.success('删除成功')
                    this.getList(this.page)
                })
            },
            handleUpdate: function (row, index, done,loading) {
                putObj(row).then(data => {
                    this.$message.success('修改成功')
                    done()
                    this.getList(this.page)
                }).catch(() => {
                    loading();
                });
            },
            handleSave: function (row, done,loading) {
                addObj(row).then(data => {
                    this.$message.success('添加成功')
                    done()
                    this.getList(this.page)
                }).catch(() => {
                    loading();
                });
            },
            sizeChange(pageSize){
                this.page.pageSize = pageSize
            },
            currentChange(current){
                this.page.currentPage = current
            },
            searchChange(form, done) {
                this.searchForm = form
                this.page.currentPage = 1
                this.getList(this.page, form)
                done()
            },
            refreshChange() {
                this.getList(this.page)
            },
			//////////////////////////////////////////////////
			handleItem: function (row) {
			  // this.getListSonMch(row)
			  this.formDataPerson=row
			  // this.getRefordOnlineLog(row)
			  if(row.userType == 'A' ){
				 this.dialogFormVisible = false
				 this.dialogFormMerchant = true
				 this.getMerchantApply(row)
			  }else{
				 this.dialogFormVisible = true
				 this.dialogFormMerchant = false
				 this.getPersonnn(row)
			  }
			},
			handleClose(done) {
        this.formDataPerson={applyId:'',mobileNumber:'',settleAcct:'',smsCode:'',password:'',idCard:''}
        this.formDataMerchant={ id:'',
            applyId:'',
            organizationType:'',
            shortName:'',
            businessLicense:'',
            organizationCert:'',
            taxRegistrationCert:'',
            settleAcct:'',
            legalPersonIdCard:'',
            contactIdCard:'',
            legalPersonMobileNumber:'',
            contactMobileNumber:'',
            contactEmail:'',
            businessInfo:'',
            holdingCompany:'',
            additionImgs:'',
            additionDesc:'',
            password:'',
            metadata:''}
			},
			/* getRefordOnlineLog(row){
			  var data={bizSysId: row.bizSysId,refOrdId:row.refOrdId}
			    formPersonOnlineLog(Object.assign(data)).then(response => {
			      this.tableLoading = false
			      this.formDataLog = response.data.data
			    }).catch(() => {
			      // this.tableLoading=false
			    })
			}, */
			getPersonnn(row){
			    getPerson(row.applyId).then(response => {
            this.tableLoadingDetail = true
            if(response.data.data==null){

            }else {
              this.formDataPerson = response.data.data

            }
            console.log(this.formDataPerson)
			    }).catch(() => {
			      // this.tableLoading=false
			    })
			},
			getMerchantApply(row){
			    getMerchant(row.applyId).then(response => {
			      this.tableLoadingDetail = true
            if(response.data.data==null){

            }else {
              this.formDataMerchant = response.data.data
            }
			    }).catch(() => {
			      // this.tableLoading=false
			    })
			},
        }
    }
</script>
<style>
	.el-textarea__inner{
		resize: none !important;
	}
</style>
