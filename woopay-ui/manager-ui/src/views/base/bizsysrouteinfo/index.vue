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
					   <template
					     slot-scope="scope"
					     slot="menu">
					     <el-button
					       v-if="permissions.base_bizsysrouteinfo_add"
					       type="text"
					       size="small"
					       icon="el-icon-menu"
					       @click="handleItem(scope.row,scope.index)">路由规则
					     </el-button>
					   </template>
            </avue-crud>
        </basic-container>
		<el-dialog
		  :visible.sync="dialogFormVisible"
		  title="路由规则维护"
		  width="60%"
		  @close="itemVisible">
		  <avue-crud
		    ref="crudItem"
		    :page.sync="itemPage"
		    :data="tableItemData"
        :table-loading="tableItemLoading"
		    :permission="permissionList"
		    v-model="form"
		    :before-open="handleBeforeOpen"
		    :option="tableItemOption"
		    @size-change="itemSizeChange"
		    @current-change="itemCurrentChange"
		    @row-update="handleItemUpdate"
		    @row-save="handleItemSave"
		    @row-del="rowItemDel">
        <template slot-scope="scope"slot="menu">
          <el-button type="text"
                     icon="el-icon-edit"
                     size="small"
                     @click.stop="handleEdit(scope.row,scope.index)">编辑</el-button>
        </template>
      </avue-crud>
		</el-dialog>
    </div>
</template>

<script>
    import {fetchList, getObj, addObj, putObj, delObj} from '@/api/base/bizsysrouteinfo'
    import {fetchList as fetchItemList, addObj as addItemObj, putObj as putItemObj, delObj as delItemObj,queryGateChdId} from '@/api/base/bizsysrouteruleinfo'
    import {tableOption} from '@/const/crud/base/bizsysrouteinfo'
    import {tableOption as tableItemOption} from '@/const/crud/base/bizsysrouteruleinfo'
    import {mapGetters} from 'vuex'
    import {checkTask} from "@/api/order/ordlog";
    import {ListTabDetaik} from "@/api/order/mchordonlinwoopaylog";
    import {queryBankName} from "@/api/base/bizsysgatebankinfo";

    export default {
        name: 'bizsysrouteinfo',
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
				tableItemOption: tableItemOption,
				bizSysId: undefined,
				routeId:undefined,
				itemPage: {
				  total: 0, // 总页数
				  currentPage: 1, // 当前页数
				  pageSize: 20 // 每页显示多少条
				},
				form: {
				  bizSysId: undefined,
				  routeId:undefined
				},
				dialogFormVisible: false,
				tableItemData: [],
        tableItemLoading :false
            }
        },
        computed: {
            ...mapGetters(['permissions']),
            permissionList() {
                return {
                    addBtn: this.vaildData(this.permissions.base_bizsysrouteinfo_add, false),
                    delBtn: this.vaildData(this.permissions.base_bizsysrouteinfo_del, false),
                    editBtn: this.vaildData(this.permissions.base_bizsysrouteinfo_edit, false)
                };
            }
        },
        methods: {
            getList(page, params) {
				//筛选空格
				params=this.$dealUntils.dealParams(params);//处理参数
                this.tableLoading = true
                fetchList(Object.assign({
                    current: page.currentPage,
                    size: page.pageSize
                }, params, this.searchForm )).then(response => {
                    this.tableData = response.data.data.records
                    this.page.total = response.data.data.total
                    this.tableLoading = false
                }).catch(() => {
                    this.tableLoading=false
                })
            },
            rowDel: function (row, index) {
                this.$confirm('是否确认删除路由名为' + row.routeName+ '"的数据项?', '提示', {
                    confirmButtonText: '确定',
                    cancelButtonText: '取消',
                    type: 'warning'
                }).then(function () {
                    return delObj(row.id)
                }).then(data => {
                    this.$message.success('删除成功')
                    this.getList(this.page)
                })
            },
            handleUpdate: function (row, index, done,loading) {
				row=this.$dealUntils.dealParams(row);//处理参数  筛选空格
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
			itemVisible: function () {
			  this.dialogFormVisible = false
			  this.itemPage.currentPage = 1
			},
			handleItem: function (row) {
        var validateMaxAmt= (rule, value, callback) => {
          var reg =/^([-+]?\d{0,12})(\.\d{2})?$/;
          var pattern = new RegExp(reg);
          if (pattern.test(value)) {
            if(value<this.form.minAmt){
              callback(new Error("金额上限不能低于金额下限"))
            }else {
              callback()
            }
          } else {
            callback(new Error("请填入正确的金额,整数不超过12位保留两位小数！"));
          }
        }
        let maxAmt =this.findObject(this.tableItemOption.column,'maxAmt')
        maxAmt.rules=[
          {
            required:true,
            message:"请填写金额上限",
          },{
            validator: validateMaxAmt,
            trigger: 'blur'}
        ];
			  this.bizSysId = row.bizSysId
			  this.routeId = row.routeId
        //动态改变支付渠道下拉框字典数据
        queryGateChdId(row.bizSysId).then(data => {
          let column = this.findObject(this.tableItemOption.column,'gateChnId');
          if(data.data.data.length!=0){
            column=Object.assign(column,{
              "type": "select",
              "label": "支付渠道",
              "prop": "gateChnId",
              "span": 12,
              dicData:data.data.data,
              rules: [{
                required: true,
                message: '请选择支付渠道',
                trigger: 'blur'
              }],
            })
          }else{
            column=Object.assign(column, {
              "type": "select",
              "label": "支付渠道",
              "prop": "gateChnId",
              "span": 12,
              dicData: [],
              rules: [{
                required: true,
                message: '请选择支付渠道',
                trigger: 'blur'
              }],
            })
          }

        }).catch(() => {
        })
        queryBankName(row.bizSysId).then(data => {
          let column = this.findObject(this.tableItemOption.column, 'gateBankId');
          if (data.data.data.length != 0) {
            column = Object.assign(column, {
              "type": "select",
              "label": "网关银行",
              "span": 12,
              "prop": "gateBankId",
              props: {
                label: 'gateBankName',
                value: 'gateBankId'
              },
              // "dicUrl": '/base/bizsysrouteruleinfo/queryGateBankName',
              dicData: data.data.data,
              rules: [{
                required: true,
                message: '请选择网关银行',
                trigger: 'blur'
              }],
            })
          } else {
            column = Object.assign(column, {
              "type": "select",
              "label": "网关银行",
              "span": 12,
              "prop": "gateBankId",
              dicData: [],
              rules: [{
                required: true,
                message: '请选择支付渠道',
                trigger: 'blur'
              }],
            })
          }

        }).catch(() => {
        })
        this.getItemList()
      },
          getItemList() {
            this.dialogFormVisible = true
            this.tableItemLoading = true
            fetchItemList(Object.assign({
              current: this.itemPage.currentPage,
              size: this.itemPage.pageSize
            }, {
              bizSysId: this.bizSysId, routeId: this.routeId,
            })).then(response => {
              this.tableItemData = response.data.data.records
			    this.itemPage.total = response.data.data.total
          this.tableItemLoading = false
			  })
			},
			itemSizeChange(pageSize) {
			  this.itemPage.pageSize = pageSize
			  // this.getDictItemList()
			},
			itemCurrentChange(current) {
			  this.itemPage.currentPage = current
			  // this.getDictItemList()
			},
			handleBeforeOpen(done) {
			  this.form.bizSysId = this.bizSysId
			  this.form.routeId = this.routeId
			  done()
			},
			handleItemSave: function (row, done) {
        var timeScope=row.timeScope[0]+row.timeScope[1]
        row.timeScope=timeScope
			  addItemObj(row).then(() => {
			    this.$message.success('添加成功')
			    this.getItemList()
			    done()
			  })
			},
			handleItemUpdate: function (row, index, done) {

        var timeScope=row.timeScope[0]+row.timeScope[1]
        row.timeScope=timeScope
			  putItemObj(row).then(() => {
			    this.$message.success('修改成功')
			    this.getItemList()
			    done()
			  })
			},
			rowItemDel: function (row) {
			  this.$confirm('是否确认删除路由规则编号为"' + row.routeRuleId + '"的数据项?', '警告', {
			    confirmButtonText: '确定',
			    cancelButtonText: '取消',
			    type: 'warning'
			  }).then(function () {
			    return delItemObj(row.id)
			  }).then(() => {
			    this.getItemList()
			    this.$message.success('删除成功')
			  }).catch(function () {
			  })
			},
          handleEdit (row, index) {
            var time = [row.timeScope.substring(0, 6), row.timeScope.substring(6)]
            var data = {
              id: row.id,
              bizSysIid: row.bizSysId,
              routeId: row.routeId,
              routeRuleId: row.routeRuleId,
              gateBankId: row.gateBankId,
              gateChnId: row.gateChnId,
              priority: row.priority,
              timeScope: time,
              minAmt: row.minAmt,
              maxAmt: row.maxAmt,
              probability: row.probability,
              status: row.status,
              remark: row.remark,
              crtTime: row.crtTime,
              updTime: row.updTime
            }

            // var data=row
            // data.timeScope=[row.timeScope.substring(0,5),row.timeScope.substring(5)]
            this.$refs.crudItem.rowEdit(data, index);
          }
        }
    }
</script>
