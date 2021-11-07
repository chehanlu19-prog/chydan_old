<!--
  -    Copyright (c) 2018-20woopaywoopay All rights reserved.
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
  - Authwoopaywoopay
  -->
<template>
	<div class="execution">
		<basic-container>
			<avue-crud ref="crud" :page.sync="page" :data="tableData" :permission="permissionList"
				:table-loading="tableLoading" :option="tableOption" @on-load="getList" @search-change="searchChange"
				@refresh-change="refreshChange" @size-change="sizeChange" @current-change="currentChange"
				@row-update="handleUpdate" @row-save="handleSave" @row-del="rowDel">
				<template slot-scope="{size,type,row,index}" slot="menu">
					<el-button type="text" size="small" icon="el-icon-menu" @click="handleItem(row,index)">详情
					</el-button>
				</template>
				<!-- <div slot="menu" slot-scope="{size,type,row,index}">
				  <el-button
				      type="text"
				      size="small"
				      :disabled="index"
					  @click="$refs.crud.rowEdit(row,index)">详情
				  </el-button>
			    </div> -->
			</avue-crud>
		</basic-container>
		<el-dialog :visible.sync="dialogFormVisible" width="60%" @close="handleClose" type="border-card"
			class="execution-title">
			<template>
				<i class="el-icon-close" style="position: absolute; top: 20px; right: 20px;" @click="diologClose"></i>
				<el-tabs class="title-s" v-model="activeName" @tab-click="handleClick" type="card">
					<el-tab-pane label="退款主单详情" name="1" :key="'1'">
						<avue-form ref="form" v-model="formData" :table-loading="tableLoading"
							:option="tableOptionForm">
						</avue-form>
					</el-tab-pane>
					<el-tab-pane label="线上退款详情" name="2" :key="'2'">
						<avue-form ref="form" v-model="formDataLog" :table-loading="tableLoading"
							:option="tableOptionFormLog">
						</avue-form>
					</el-tab-pane>

				</el-tabs>
			</template>
		</el-dialog>
	</div>
</template>

<script>
	import {
		fetchList,
		getObj,
		addObj,
		putObj,
		delObj
	} from '@/api/order/refordlog'
	import {
		formRefordOnlineLog
	} from '@/api/order/refordonlinelog'
	import {
		tableOption
	} from '@/const/crud/order/refordlog'
	import {
		tableOption as tableOptionForm
	} from '@/const/crud/order/refordlog'
	import {
		tableOption as tableOptionFormLog
	} from '@/const/crud/order/refordonlinelog'
	import {
		mapGetters
	} from 'vuex'
	import {
		ListTab as fetchListSonMch
	} from "@/api/order/mchordonlinwoopaylog";

	export default {
		name: 'refordlog',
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
				tableOption: tableOption,
				tableOptionForm: {
					...tableOptionForm
				},
				tableOptionFormLog: tableOptionFormLog,
				dialogFormVisible: false,
				formData: [],
				formDataLog: [],
				activeName: '1', //选项卡默认选项
				editableTabs: [],
				tabIndex: 2,
			}
		},
		computed: {
			...mapGetters(['permissions']),
			permissionList() {
				return {
					addBtn: this.vaildData(this.permissions.order_refordlog_add, false),
					delBtn: this.vaildData(this.permissions.order_refordlog_del, false),
					editBtn: this.vaildData(this.permissions.order_refordlog_edit, false)
				};
			}
		},
		methods: {
			getList(page, params) {
				this.tableLoading = true
				fetchList(Object.assign({
					current: page.currentPage,
					size: page.pageSize
				}, params, this.searchForm)).then(response => {
					this.tableData = response.data.data.records
					this.page.total = response.data.data.total
					this.tableLoading = false
				}).catch(() => {
					this.tableLoading = false
				})
			},
			rowDel: function(row, index) {
				this.$confirm('是否确认删除ID为' + row.id, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(function() {
					return delObj(row.id)
				}).then(data => {
					this.$message.success('删除成功')
					this.getList(this.page)
				})
			},
			handleUpdate: function(row, index, done, loading) {
				putObj(row).then(data => {
					this.$message.success('修改成功')
					done()
					this.getList(this.page)
				}).catch(() => {
					loading();
				});
			},
			handleSave: function(row, done, loading) {
				addObj(row).then(data => {
					this.$message.success('添加成功')
					done()
					this.getList(this.page)
				}).catch(() => {
					loading();
				});
			},
			sizeChange(pageSize) {
				this.page.pageSize = pageSize
			},
			currentChange(current) {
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
			handleItem: function(row) {
			  console.log(row)
				this.dialogFormVisible = true
				// this.getListSonMch(row)
				this.formData = row
				this.getRefordOnlineLog(row)
				this.tableOptionForm.detail = true
			},
			handleClick(tab, event) {
				console.log(this.tabIndex);
				console.log(tab, event);

			},
			diologClose() {
				this.dialogFormVisible = false
			},
			handleClose(done) {
				this.tableOptionForm.detail = false
				this.activeName = '1'
				this.editableTabs = []
			},
			getRefordOnlineLog(row) {
				var data = {
					bizSysId: row.bizSysId,
					refOrdId: row.refOrdId
				}
				formRefordOnlineLog(Object.assign(data)).then(response => {
					this.tableLoading = false
					this.formDataLog = response.data.data
				}).catch(() => {
					// this.tableLoading=false
				})
			}
		}
	}
</script>
<style>
	/* .execution-title .el-dialog__header{
 display: none;
} */
</style>
