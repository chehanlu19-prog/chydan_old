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
                       @row-del="rowDel" @tree-load="treeLoad">
            </avue-crud>
        </basic-container>
    </div>
</template>

<script>
    import {fetchList, getObj, addObj, putObj, delObj} from '@/api/order/orderlogrefund_M'
    import {tableOption} from '@/const/crud/order/orderlogrefund_M'
    import {mapGetters,mapState} from 'vuex'

    export default {
        name: 'orderlogrefund',
        data() {
            return {
                maps: new Map(),
                searchForm: {},
                tableData: [],
                page: {
                    total: 0, // 总页数
                    currentPage: 1, // 当前页数
                    pageSize: 20 // 每页显示多少条
                },
                tableLoading: false,
                tableOption: tableOption
            }
        },
        computed: {
            ...mapGetters(['permissions']),
            permissionList() {
                return {
                    addBtn: this.vaildData(this.permissions.order_orderlogrefundM_add, false),
                    delBtn: this.vaildData(this.permissions.order_orderlogrefundM_del, false),
                    editBtn: this.vaildData(this.permissions.order_orderlogrefundM_edit, false)
                };
            },
            ...mapState({
              userInfo: (state) => state.user.userInfo,
            }),
        },
        methods: {
            getList(page, params) {
                this.searchForm.merchantId = this.userInfo.organId;
                this.tableLoading = true
                fetchList(Object.assign({
                    current: page.currentPage,
                    size: page.pageSize
                }, params, this.searchForm )).then(response => {
                  let arr = [...response.data.data.list];
                  for(let item of arr){
                    item.hasChildren = true;
                  }
                    this.tableData=arr
                    this.page.total = response.data.data.num
                    this.tableLoading = false
                }).catch(() => {
                    this.tableLoading=false
                })
            },
            rowDel: function (row, index) {
                this.$confirm('是否确认删除ID为' + row.orderId, '提示', {
                    confirmButtonText: '确定',
                    cancelButtonText: '取消',
                    type: 'warning'
                }).then(function () {
                    return delObj(row.orderId)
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
            treeLoad(node, child, resolve) { // 懒加载子级
              const id = node.id
              this.maps.set(id, { node, child, resolve }) // 将当前选中节点数据存储到maps中
              fetchList({
                current: 1,
                size: 20,
                prntRefundId:node.refundId
              }).then(response => {
                let arr = [...response.data.data.list];
                for(let item of arr){
                  item.hasChildren = false;
                }
                resolve(arr)
              }).catch(() => {
                this.tableLoading=false
              })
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
