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
              <template slot-scope="scope" slot="reqParamsForm">
                <div>
                  <vue-json-editor v-model="jsonReq" :show-btns="false" />
                </div>
              </template>
              <template slot-scope="scope" slot="respParamsForm">
                <div>
                  <vue-json-editor v-model="jsonResp" :show-btns="false" />
                </div>
              </template>
              <template slot-scope="scope" slot="menu">
                <el-button type="text" size="small" icon="el-icon-menu" @click="viewDetail(scope.row,scope.index)">
                  查看
                </el-button>
              </template>
            </avue-crud>
        </basic-container>
    </div>
</template>

<script>
    import {fetchList, getObj, addObj, putObj, delObj} from '@/api/payment/riskmanageerrorlog'
    import {tableOption} from '@/const/crud/payment/riskmanageerrorlog'
    import {mapGetters} from 'vuex'
    import vueJsonEditor from "vue-json-editor";

    export default {
        name: 'riskmanageerrorlog',
        components:{
          vueJsonEditor
        },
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
              //json
              jsonReq:null,
              jsonResp:null
            }
        },
        computed: {
            ...mapGetters(['permissions']),
            permissionList() {
                return {
                    addBtn: this.vaildData(this.permissions.base_riskmanageerrorlog_add, false),
                    delBtn: this.vaildData(this.permissions.base_riskmanageerrorlog_del, false),
                    editBtn: this.vaildData(this.permissions.base_riskmanageerrorlog_edit, false)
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
          viewDetail: function(row) {
            this.jsonReq = this.toVueJsonEditor(row.reqParams);
            this.jsonResp=this.toVueJsonEditor(row.respParams)
            this.$refs.crud.rowView(row);
          },
          toVueJsonEditor:function (data){
            var result={}
            if(data!=null){
              result = JSON.parse(data);
              for (var i = 0; i < result.length; i++) {
                const route = result[i];
                if (route.predicates) {
                  const predicates = route.predicates;
                  route.predicates = JSON.parse(predicates);
                }
                if (route.filters) {
                  const filters = route.filters;
                  route.filters = JSON.parse(filters);
                }
              }
            }
            return result;
          }
        }
    }
</script>
