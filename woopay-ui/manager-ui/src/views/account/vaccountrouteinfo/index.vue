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
                       :before-open="beforeOpen"
                       @search-change="searchChange"
                       @refresh-change="refreshChange"
                       @size-change="sizeChange"
                       @current-change="currentChange"
                       @row-update="handleUpdate"
                       @row-save="handleSave"
                       @row-del="rowDel"
                        v-model="obj">
            </avue-crud>
        </basic-container>
    </div>
</template>

<script>
    import {fetchList, getObj, addObj, putObj, delObj,checkRouteName} from '@/api/account/vaccountrouteinfo'
    import {tableOption} from '@/const/crud/account/vaccountrouteinfo'
    import {mapGetters} from 'vuex'
    import {checkName} from "@/api/account/vaccountsysteminfo";

    export default {
        name: 'vaccountrouteinfo',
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
                obj:{accountRouteId:"",accountRouteName:""}
            }
        },
        computed: {
            ...mapGetters(['permissions']),
            permissionList() {
                return {
                    addBtn: this.vaildData(this.permissions.account_vaccountrouteinfo_add, false),
                    delBtn: this.vaildData(this.permissions.account_vaccountrouteinfo_del, false),
                    editBtn: this.vaildData(this.permissions.account_vaccountrouteinfo_edit, false)
                };
            }
        },
        methods: {
            getList(page, params) {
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
                this.$confirm('是否确认删除ID为' + row.accountRouteId, '提示', {
                    confirmButtonText: '确定',
                    cancelButtonText: '取消',
                    type: 'warning'
                }).then(function () {
                    return delObj(row.accountRouteId)
                }).then(data => {
                    this.$message.success('删除成功')
                    this.getList(this.page)
                })
            },
            handleUpdate: function (row, index, done,loading) {
				        row=this.$dealUntils.dealParams(row);//处理参数
                putObj(row).then(data => {
                    this.$message.success('修改成功')
                    done()
                    this.getList(this.page)
                }).catch(() => {
                    loading();
                });
            },
            handleSave: function (row, done,loading) {
				        row=this.$dealUntils.dealParams(row);//处理参数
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
          beforeOpen(show, type) {
            window.boxType = type
            let accountRouteName =this.findObject(this.tableOption.column,'accountRouteName')
            accountRouteName.rules=[{
              required: true,
              message: '请输入名称',
              trigger: 'change'
            },{validator: this.validateRouteName, trigger: 'blur'}];
            show()
          },
          validateRouteName(rule, value, callback) {
            let acount = /^[\u4E00-\u9FA5A-Za-z0-9_]+$/
            if (value && (!(acount).test(value))) {
              callback(new Error('请输入中文、英文、数字包括下划线'))
            } else {
              if(value.length>32){
                callback(new Error("长度不能超过32位！"));
              }else {
                var data={accountRouteName:value,accountRouteId:this.obj.accountRouteId}
                checkRouteName(data).then(response =>{
                  // if (window.boxType === 'edit') callback()
                  const result = response.data.data
                  if (result) {
                    callback(new Error('该账户路由名称已经存在！'))
                  } else {
                    callback()
                  }
                })
              }
            }
          }
        }
    }
</script>
