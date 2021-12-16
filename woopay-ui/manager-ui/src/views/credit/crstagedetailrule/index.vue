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
                       @row-del="rowDel"  v-model="form" :before-open="beforeOpen">
            </avue-crud>
        </basic-container>
    </div>
</template>

<script>
    import {fetchList, getObj, addObj, putObj, delObj} from '@/api/credit/crstagedetailrule'
    import {tableOption} from '@/const/crud/credit/crstagedetailrule'
    import {mapGetters,mapState} from 'vuex'

    export default {
        name: 'crstagedetailrule',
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
                form:{
                  ruleType:'01'
                }
            }
        },
        computed: {
            ...mapGetters(['permissions']),
            permissionList() {
                return {
                    addBtn: this.vaildData(this.permissions.credit_crstagedetailrule_add, false),
                    delBtn: this.vaildData(this.permissions.credit_crstagedetailrule_del, false),
                    editBtn: this.vaildData(this.permissions.credit_crstagedetailrule_edit, false)
                };
            },
          ...mapState({
            userInfo: (state) => state.user.userInfo,
          }),
        },
        methods: {
          beforeOpen(done,type){
            this.form.ruleType='01'
            done();
          },
            getList(page, params) {
                this.tableLoading = true
                fetchList(Object.assign({
                    current: page.currentPage,
                    size: page.pageSize
                }, params, this.searchForm )).then(response => {
                    let arr = [...response.data.data.records];
                    for(let item of arr){
                        item.acctPeriod = JSON.parse(item.ruleContent).acctPeriod;
                        item.numOfPayment = JSON.parse(item.ruleContent).numOfPayment;
                        item.downPaymentRatio = JSON.parse(item.ruleContent).downPaymentRatio
                    }
                    this.tableData=arr
                    this.page.total = response.data.data.total
                    this.tableLoading = false
                }).catch(() => {
                    this.tableLoading=false
                })
            },
            rowDel: function (row, index) {
                this.$confirm('是否确认删除ID为' + row.ruleDetailId, '提示', {
                    confirmButtonText: '确定',
                    cancelButtonText: '取消',
                    type: 'warning'
                }).then(function () {
                    return delObj(row.ruleDetailId)
                }).then(data => {
                    this.$message.success('删除成功')
                    this.getList(this.page)
                })
            },
            handleUpdate: function (row, index, done,loading) {
              let params = {...row};
              params.ruleContent=JSON.stringify({
                acctPeriod:row.acctPeriod,
                numOfPayment:row.numOfPayment,
                downPaymentRatio:row.downPaymentRatio,
              })
              params.updatedUserId = this.userInfo.userId;
                putObj(params).then(data => {
                    this.$message.success('修改成功')
                    done()
                    this.getList(this.page)
                }).catch(() => {
                    loading();
                });
            },
            handleSave: function (row, done,loading) {
               let params = {...row};
               params.ruleContent=JSON.stringify({
                 acctPeriod:row.acctPeriod,
                 numOfPayment:row.numOfPayment,
                 downPaymentRatio:row.downPaymentRatio,
               })
                params.createdUserId = this.userInfo.userId;
                params.updatedUserId = this.userInfo.userId;
                addObj(params).then(data => {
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
        }
    }
</script>
