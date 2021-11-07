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
                       v-model="formData"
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
                       @row-del="rowDel">
            </avue-crud>
        </basic-container>
    </div>
</template>

<script>
    import {fetchList, getObj, addObj, putObj, delObj,checkBlack,checkBizUser} from '@/api/base/bizblacklist'
    import {tableOption} from '@/const/crud/base/bizblacklist'
    import {mapGetters} from 'vuex'
    import {checkFee} from "@/api/order/feebizsysconf";

    export default {
        name: 'bizblacklist',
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
              formData:{bizUserId:''}
            }
        },
        computed: {
            ...mapGetters(['permissions']),
            permissionList() {
                return {
                    addBtn: this.vaildData(this.permissions.base_bizblacklist_add, false),
                    delBtn: this.vaildData(this.permissions.base_bizblacklist_del, false),
                    editBtn: this.vaildData(this.permissions.base_bizblacklist_edit, false)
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
                this.$confirm('是否确认删除ID为' + row.id, '提示', {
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
          beforeOpen(show, type) {
            window.boxType = type
            let bizSysId =this.findObject(this.tableOption.column,'bizSysId')
            bizSysId=Object.assign(bizSysId,{
              type: 'select',
              label: '业务系统编号',
              span: 12,
              display: true,
              parent: true,
              props: {
                label: 'name',
                value: 'bizSysId'
              },
              prop:"bizSysId",
              dicMethod: 'get',
              dicFlag: true,
              search:true,
              dicUrl: '/base/bizsysinfo/getSysIdName',
              rules: [
                {
                  required: true,
                  message: '业务系统编号不能为空',
                  trigger: 'blur'
                }
              ,{validator: this.validateBlack,
                  trigger: 'blur'}
              ]
            })
            show()
          },
          validateBlack(rule, value, callback) {
            if (window.boxType === 'edit') callback()
            checkBlack(Object.assign({
              bizUserId:this.formData.bizUserId,
              bizSysId:value
            })).then(response => {
              const result = response.data.data
              if (result) {
                callback(new Error('所填业务用户在该系统已在黑名单！'))
              } else {
                callback()
              }
            })
          }
        }
    }
</script>
