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
                       :before-open="beforeOpen"
                       @search-change="searchChange"
                       @refresh-change="refreshChange"
                       @size-change="sizeChange"
                       @current-change="currentChange"
                       @row-update="handleUpdate"
                       @row-save="handleSave"
                       @row-del="rowDel"
                        v-model="obj">
              <template slot-scope="scope" slot="paramsForm">
                <div>
                  <vue-json-editor v-model="json" :show-btns="false" />
                </div>
              </template>
              <template slot-scope="scope"slot="menuLeft">
                <el-button type="primary"
                icon="el-icon-plus" size="small"
                @click.stop="handleAdd()">新增</el-button>
              </template>
              <template slot-scope="scope"slot="menu">
                <el-button type="text"
                icon="el-icon-edit"
                size="small"
                @click.stop="handleEdit(scope.row,scope.index)">编辑</el-button>
            </template>
            </avue-crud>
        </basic-container>
    </div>
</template>

<script>
    import {fetchList, getObj, addObj, putObj, delObj,checkName} from '@/api/account/vaccountsysteminfo'
    import {tableOption} from '@/const/crud/account/vaccountsysteminfo'
    import {mapGetters} from 'vuex'
    import {getParams} from "@/api/base/bizsysmchchannelconf";
    import vueJsonEditor from "vue-json-editor";
    import {getOneByName} from "@/api/base/bizsysgatebankinfo";

    export default {
        name: 'vaccountsysteminfo',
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
                obj:{accountSysId:"",accountSysName:""}
            }
        },
        computed: {
            ...mapGetters(['permissions']),
            permissionList() {
                return {
                    addBtn: this.vaildData(this.permissions.account_vaccountsysteminfo_add, false),
                    delBtn: this.vaildData(this.permissions.account_vaccountsysteminfo_del, false),
                    editBtn: this.vaildData(this.permissions.account_vaccountsysteminfo_edit, false)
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
                this.$confirm('是否确认删除ID为' + row.accountSysId, '提示', {
                    confirmButtonText: '确定',
                    cancelButtonText: '取消',
                    type: 'warning'
                }).then(function () {
                    return delObj(row.accountSysId)
                }).then(data => {
                    this.$message.success('删除成功')
                    this.getList(this.page)
                })
            },
            handleUpdate: function (row, index, done,loading) {
				        row=this.$dealUntils.dealParams(row);//处理参数
                row.params=JSON.stringify(this.json)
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
                row.params=JSON.stringify(this.json)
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
            let accountSysName =this.findObject(this.tableOption.column,'accountSysName')
            accountSysName.rules=[{
              required: true,
              message: '请输入名称',
              trigger: 'change'
            },{validator: this.validateSysName, trigger: 'blur'}];
            show()
          },
          handleAdd(){
            this.json = {"sign_private_key":"",
            "sign_private_key_path":"",
            "encrypt_public_key":"",
            "encrypt_public_key_path":"",
            "verify_public_key":"",
            "verify_public_key_path":"",
            "domain":""};
            this.$refs.crud.rowAdd();
          },
          handleEdit (row, index){
            if(row.params!=null){
              const result = JSON.parse(row.params);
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
              this.json = result;
            }
            this.$refs.crud.rowEdit(row, index);
          },
          validateSysName(rule, value, callback) {
            let acount = /^[\u4E00-\u9FA5A-Za-z0-9_]+$/
            if (value && (!(acount).test(value))) {
              callback(new Error('请输入中文、英文、数字包括下划线'))
            } else {
              if(value.length>32){
                callback(new Error("长度不能超过32位！"));
              }else {
                var data={accountSysName:value,accountSysId:this.obj.accountSysId}
                checkName(data).then(response =>{
                  // if (window.boxType === 'edit') callback()
                  const result = response.data.data
                  if (result) {
                    callback(new Error('该账户系统名称已经存在！'))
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
