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
                       :before-open="beforeOpen"
                       @on-load="getList"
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
import {fetchList, getObj, addObj, putObj, delObj, getOneByName} from '@/api/base/bizsysgatebankinfo'
    import {tableOption} from '@/const/crud/base/bizsysgatebankinfo'
    import {mapGetters} from 'vuex'

    export default {
        name: 'bizsysgatebankinfo',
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
              obj:{gateBankName:"",id:""}
            }
        },
        computed: {
            ...mapGetters(['permissions']),
            permissionList() {
                return {
                    addBtn: this.vaildData(this.permissions.base_bizsysgatebankinfo_add, false),
                    delBtn: this.vaildData(this.permissions.base_bizsysgatebankinfo_del, false),
                    editBtn: this.vaildData(this.permissions.base_bizsysgatebankinfo_edit, false)
                };
            }
        },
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
                this.$confirm('是否确认删除名称为' + row.gateBankName+"的网关银行", '提示', {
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
            let gateBankName =this.findObject(this.tableOption.column,'gateBankName')
            gateBankName.rules=[{
              required: true,
              message: '请输入网关银行名称',
              trigger: 'change'
            },{validator: this.validateBankName, trigger: 'blur'}];
            show()
          },
          validateBankName(rule, value, callback) {
            var reg = /^[a-zA-Z0-9_\u4e00-\u9fa5]+$/;
            var pattern = new RegExp(reg);
            if(pattern.test(value)) {
              if(value.length>32){
                callback(new Error("长度不能超过32位！"));
              }else {
                var data={gateBankName:value,id:this.obj.id}
                getOneByName(data).then(response =>{
                  // if (window.boxType === 'edit') callback()
                  const result = response.data.data
                  if (result) {
                    callback(new Error('该网关银行名称已经存在！'))
                  } else {
                    callback()
                  }
                })
              }
            }else{
              callback(new Error('只能输入汉字、数字、字母和下划线！'))
            }
          }
        }
    }
</script>
