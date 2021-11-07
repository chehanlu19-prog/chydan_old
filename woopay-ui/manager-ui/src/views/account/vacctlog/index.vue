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
                <el-button type="text" size="small" icon="el-icon-menu" @click="handleItem(scope.row,scope.index)">
                  详情
                </el-button>
              </template>
            </avue-crud>

        </basic-container>
      <el-dialog :visible.sync="dialogFormVisible" width="70%" height="60%" @close="handleClose" type="border-card"
                 class="execution-title">
<!--        <avue-tabs v-model="formData" @change="handleChange" :option="option"></avue-tabs>-->
        <template>
          <i class="el-icon-close" style="position: absolute; top: 20px; right: 20px;" @click="diologClose"></i>
          <el-tabs class="title-s" type="card" v-model="activeName">
            <el-tab-pane label="详情" name="1" :key="'1'">
              <avue-form  v-model="formData" :option="tableOptionForm" ref="form" :table-loading="tableLoading">
              </avue-form>
            </el-tab-pane>
            <el-tab-pane v-if="this.tabsFlag=='D'"  label="担保支付流水" name="2" :key="'2'">
              <avue-crud ref="crudConsume"
                         :page.sync="pageConsume"
                         :data="tableDataConsume"
                         :permission="permissionList"
                         :table-loading="tableLoadingConsume"
                         :option="tableOptionConsume"
                         @search-change="searchChange"
                         @refresh-change="refreshChange"
                         @size-change="sizeChange"
                         @current-change="currentChange"
                         @row-update="handleUpdate"
                         @row-save="handleSave"
                         style="min-height: 70vh;">
                <template slot-scope="scope" slot="menu">
                  <el-button type="text" @click="handleConsume(scope.row)">支付详情
                  </el-button>
                </template>
              </avue-crud>
            </el-tab-pane>
            <el-tab-pane v-else="this.tabsFlag!='D'" label="即时到账流水" name="3" :key="'3'">
              <avue-crud ref="crudCharge"
                         :page.sync="pageCharge"
                         :data="tableDataCharge"
                         :permission="permissionList"
                         :table-loading="tableLoadingCharge"
                         :option="tableOptionCharge"
                         @search-change="searchChange"
                         @refresh-change="refreshChange"
                         @size-change="sizeChange"
                         @current-change="currentChange"
                         @row-update="handleUpdate"
                         @row-save="handleSave"
                         style="min-height: 70vh;">
                                <template slot-scope="scope" slot="menu">
                                  <el-button type="text" @click="handleCharge(scope.row)">流水详情
                                  </el-button>
                                </template>
              </avue-crud>
            </el-tab-pane>
          </el-tabs>
        </template>
              <el-dialog title="担保支付详情" :visible.sync="dialogVisibleConsume" width="55%" center append-to-body @close="feeClose">

                <avue-crud ref="formConsume" :data="consumeData"  :option="tableOptionConsumeDetail">
                </avue-crud>
              </el-dialog>
              <el-dialog title="即时到账详情" :visible.sync="dialogVisibleCharge" width="55%" center append-to-body @close="feeClose">

                <avue-crud ref="formCharge" :data="chargeData"  :option="tableOptionChargeeDetail">
                </avue-crud>
              </el-dialog>
      </el-dialog>

    </div>
</template>

<script>
    import {fetchList, getObj, addObj, putObj, delObj} from '@/api/account/vacctlog'
    import {fetchListConsume} from '@/api/account/vacctconsumelog'
    import {fetchListCharge} from '@/api/account/vacctrechargelog'
    import {fetchList as listConsumeDetail,getByConsumeId} from '@/api/account/vacctconsumedetaillog'
    import  {fetchList as listChargeDetail,getByChargeId} from '@/api/account/vacctrechargedetaillog'
    import {tableOption} from '@/const/crud/account/vacctlog'
    import {tableOption as tableOptionForm} from '@/const/crud/account/vacctlog'
    import {tableOption as tableOptionConsume} from "@/const/crud/account/vacctconsumelog"
    import {tableOption as tableOptionCharge} from "@/const/crud/account/vacctrechargelog"
    import {tableOption as  tableOptionConsumeDetail} from '@/const/crud/account/vacctconsumedetaillog'
    import {tableOption as  tableOptionChargeeDetail} from '@/const/crud/account/vacctrechargedetaillog'
    import {mapGetters} from 'vuex'
    import {ListTab as fetchListSonMch} from "@/api/order/mchordonlinwoopaylog";

    export default {
        name: 'vacctlog',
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
              //详情
              tableOptionConsume:tableOptionConsume,
              tableOptionCharge:tableOptionCharge,
              tableOptionForm:{...tableOptionForm},
              tableOptionConsumeDetail:tableOptionConsumeDetail,
              tableOptionChargeeDetail:tableOptionChargeeDetail,
              acctType:'',
              dialogFormVisible:false,
              activeName: '1',//选项卡默认选项
              formData:{},
              tableDataCharge:[],
              tableDataConsume:[],
              tabsFlag:'D',
              tableLoadingConsume: false,
              tableLoadingCharge: false,
              pageConsume: {
                total: 0, // 总页数
                currentPage: 1, // 当前页数
                pageSize: 20 // 每页显示多少条
              },
              pageCharge: {
                total: 0, // 总页数
                currentPage: 1, // 当前页数
                pageSize: 20 // 每页显示多少条
              },
              consumeData:[],
              chargeData:[],
              dialogVisibleConsume:false,
              dialogVisibleCharge:false,
            }
        },
        computed: {
            ...mapGetters(['permissions']),
            permissionList() {
                return {
                    addBtn: this.vaildData(this.permissions.account_vacctlog_add, false),
                    delBtn: this.vaildData(this.permissions.account_vacctlog_del, false),
                    editBtn: this.vaildData(this.permissions.account_vacctlog_edit, false)
                };
            }
        },
        methods: {
            getList(page, params) {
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
                this.$confirm('是否确认删除ID为' + row.acctId, '提示', {
                    confirmButtonText: '确定',
                    cancelButtonText: '取消',
                    type: 'warning'
                }).then(function () {
                    return delObj(row.acctId)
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
            }
            //详情子表单
          ,handleItem: function(row) {
            this.formData = row
            var acctId=row.acctId
            this.tabsFlag=row.acctType
            this.dialogFormVisible=true
            this.acctType=row.acctType
            if(row.acctType==='D'){
              this.getListConsume(acctId)
            }else {
              this.getListCharge(acctId)
            }
            this.tableOptionForm.detail = true
          },
          handleClose(done) {
            this.tableOptionForm.detail = false
            this.activeName = '1'
            this.acctStatus='',
                this.editableTabs = []

          },
          diologClose() {
            this.dialogFormVisible = false
          },
          //获取消费流水列表
          getListConsume(acctId) {

            this.tableLoadingConsume = true
            var data = {
              acctId: acctId
            }
            fetchListConsume(Object.assign(data)).then(response => {
              this.tableDataConsume = response.data.data.records
              // this.pageConsume.total = response.data.data.total
              this.tableLoadingConsume = false
            }).catch(() => {
              this.tableLoadingConsume=false
            })

          },
          //获取充值流水列表
          getListCharge(acctId) {
            this.tableLoadingCharge = true
            var data = {
              acctId: acctId
            }
            fetchListCharge(Object.assign(data)).then(response => {
              this.tableDataCharge = response.data.data.records
              // this.pageCharge.total = response.data.data.total
              this.tableLoadingCharge = false
            }).catch(() => {
              this.tableLoadingCharge=false
            })
          },
          feeClose(formName){
            this.dialogVisibleConsume=false
            this.dialogVisibleCharge=false
          },
          handleConsume(row){
            var data = {
              acctConsumeId: row.acctConsumeId
            }
            listConsumeDetail(Object.assign(data)).then(response => {
              this.consumeData = response.data.data.records
              // this.pageCharge.total = response.data.data.total
              // this.tableLoadingCharge = false
            }).catch(() => {
              // this.tableLoadingCharge=false
            })
            this.dialogVisibleConsume=true
          },
          handleCharge(row){

            var data = {
              acctRechargeId: row.acctRechargeId
            }
            listChargeDetail(Object.assign(data)).then(response => {
              this.chargeData = response.data.data.records
              // this.pageCharge.total = response.data.data.total
              // this.tableLoadingCharge = false
            }).catch(() => {
              // this.tableLoadingCharge=false
            })
            this.dialogVisibleCharge=true

          }
        }
    }
</script>
