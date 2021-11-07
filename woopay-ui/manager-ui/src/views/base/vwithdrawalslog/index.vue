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
                       :search.sync="searchForm"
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
              <template slot-scope="scope" slot="menuLeft">
                <el-button type="primary" icon="el-icon-download" size="small" plain @click.stop="excelResport()">导出</el-button>
              </template>
            </avue-crud>
        </basic-container>
    </div>
</template>

<script>
    import {fetchList, getObj, addObj, putObj, delObj,excelList} from '@/api/account/vwithdrawalslog'
    import {tableOption} from '@/const/crud/account/vwithdrawalslog'
    import {mapGetters} from 'vuex'
    import request from '@/router/axios'

    export default {
        name: 'vwithdrawalslog',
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
                tableOption: tableOption
            }
        },
        computed: {
            ...mapGetters(['permissions']),
            permissionList() {
                return {
                    addBtn: this.vaildData(this.permissions.account_vwithdrawalslog_add, false),
                    delBtn: this.vaildData(this.permissions.account_vwithdrawalslog_del, false),
                    editBtn: this.vaildData(this.permissions.account_vwithdrawalslog_edit, false)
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
                    // this.tableData = response.data.data.records
                    // this.page.total = response.data.data.total
                    // this.tableLoading = false
                  let tableData = [...response.data.data.records]
                  for (let i=0;i<tableData.length;i++) {
                    if(tableData[i].bankAcctInfo) {
                      var data= JSON.parse(tableData[i].bankAcctInfo)
                      tableData[i] = {
                        ...tableData[i],
                        ...data
                      }

                    }else {
                      tableData[i].bankBranchCode = ''
                      tableData[i].bankAcctNo = ''
                      tableData[i].bankCode = ''
                      tableData[i].name = ''
                    }
                  }
                  console.log(tableData)
                  this.tableData = tableData
                  this.page.total = response.data.data.total
                  this.tableLoading = false
                }).catch(() => {
                    this.tableLoading=false
                })
            },
            rowDel: function (row, index) {
                this.$confirm('是否确认删除ID为' + row.withdrawalsId, '提示', {
                    confirmButtonText: '确定',
                    cancelButtonText: '取消',
                    type: 'warning'
                }).then(function () {
                    return delObj(row.withdrawalsId)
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
          excelResport(){
              let _this=this
            this.$confirm('是否确认导出excel', '提示', {
              confirmButtonText: '确定',
              cancelButtonText: '取消',
              type: 'warning'
            }).then(function () {
              // _this.$export.excel({
              //   title:"提现流水",
              //   columns:[{"label": "请求提现订单号",
              //     "prop": "reqWithdrawalsId"},{"label": "错误信息",
              //     "prop": "errMessage"}],
              //   data:_this.tableData
              // })
              return _this.handleDownExecl(_this.searchForm)
            }).then(data => {
              // this.$message.success('删除成功')
              // this.getList(this.page)
            })
          },
          handleDownExecl(done) {
            this.tableLoading=true;
            return request({
              url: '/base/vwithdrawalslog/excelReport',
              method: 'get',
              responseType: 'blob',
              params:Object.assign(this.searchForm )
            }).then((response) => { // 处理返回的文件流
              const blob = response.data
              const link = document.createElement('a')
              link.href = URL.createObjectURL(blob)
              link.download = '提现流水.xlsx'
              document.body.appendChild(link)
              link.click()
              window.setTimeout(function () {
                URL.revokeObjectURL(blob)
                document.body.removeChild(link)
              }, 0)
              this.tableLoading=false;
            })
            done();
          }

        }
    }
</script>
