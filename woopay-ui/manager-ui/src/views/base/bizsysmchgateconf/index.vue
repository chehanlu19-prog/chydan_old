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
                       @row-del="rowDel"
                       @close="handleClose"
                       v-model="form">
            </avue-crud>
        </basic-container>
    </div>
</template>

<script>
    import {fetchList, getObj, addObj, putObj, delObj,getAccountRouteName,checkMchGateConf} from '@/api/base/bizsysmchgateconf'
    import {tableOption} from '@/const/crud/base/bizsysmchgateconf'
    import {mapGetters} from 'vuex'
    import {check, getParams} from "@/api/base/bizsysmchchannelconf";
    import {ListTab as fetchListSonMch} from "@/api/order/mchordonlinwoopaylog";

    export default {
        name: 'bizsysmchgateconf',
        data() {
            return {
                searchForm: {},
                tableData: [],
              form:{},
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
                    addBtn: this.vaildData(this.permissions.base_bizsysmchgateconf_add, false),
                    delBtn: this.vaildData(this.permissions.base_bizsysmchgateconf_del, false),
                    editBtn: this.vaildData(this.permissions.base_bizsysmchgateconf_edit, false)
                };
            }
        },
      // watch:{
      //   'form.bizSysId':{// form是表单或者表格绑定的数据集，v-model='form'
      //     handler(val){
      //       let accountRouteId =this.findObject(this.tableOption.column,'accountRouteId')
      //       if(val!=''){
      //         accountRouteId.dicUrl="/base/vaccountrouteinfo/getAccountRouteName/"+val
      //         accountRouteId.load=true
      //       }else{
      //         accountRouteId.dicUrl="/base/vaccountrouteinfo/getAccountRouteName/"+'1'
      //         accountRouteId.load=true
      //       }
      //
      //     },immediate:true
      //   }
      // },
        methods: {
            getList(page, params) {
				//筛选空格 处理的话，只需要在每个请求的地方复制一下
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
				        row=this.$dealUntils.dealParams(row);//处理参数

              checkMchGateConf(Object.assign(row)).then(dataCheck => {
                if(dataCheck.data.data){
                  this.$message.error('修改失败！已存在该配置')
                  // done()
                  loading();
                }else {
                  putObj(row).then(data => {
                    this.$message.success('修改成功')
                    done()
                    this.getList(this.page)
                  }).catch(() => {
                    loading();
                  });
                }
              }).catch(() => {
                loading();
              });
            },
            handleSave: function (row, done,loading) {
              row=this.$dealUntils.dealParams(row);//处理参数
              checkMchGateConf(Object.assign(row)).then(dataCheck => {
                if(dataCheck.data.data){
                  this.$message.error('添加失败！已存在该配置')
                  // done()
                  loading();
                }else {
                  addObj(row).then(data => {
                    this.$message.success('添加成功')
                    done()
                    this.getList(this.page)
                  }).catch(() => {
                    loading();
                  });
                }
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
            handleClose(done){
            }
        }
    }
</script>
