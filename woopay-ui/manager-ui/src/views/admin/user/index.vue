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
  <div class="user">
    <basic-container>
      <el-row :span="24">
        <!--<el-col :xs="24" :sm="24" :md="5" class="user__tree">
          <avue-tree
            :option="treeOption"
            :data="treeData"
            @node-click="nodeClick"
          >
            <span class="el-tree-node__label" slot-scope="{ node, data }">
              <el-tooltip
                class="item"
                effect="dark"
                content="无数据权限"
                placement="right-start"
                v-if="data.isLock"
              >
                <span>{{ node.label }} <i class="el-icon-lock"></i></span>
              </el-tooltip>
              <span v-if="!data.isLock">{{ node.label }}</span>
            </span>
          </avue-tree>
        </el-col>-->
        <el-col :xs="24" :sm="24" :md="24" class="user__main">
          <avue-crud
            ref="crud"
            :search.sync="searchForm"
            :option="option"
            v-model="form"
            :page.sync="page"
            :table-loading="listLoading"
            :before-open="handleOpenBefore"
            :data="list"
            @on-load="getList"
            @select-all="selectAll"
            @selection-change="selectionChange"
            @search-change="searchChange"
            @refresh-change="refreshChange"
            @size-change="sizeChange"
            @current-change="currentChange"
            @row-update="update"
            @row-save="create"
            @search-reset="searchReset"
          >
            <template slot-scope="scope" slot="search">
              <el-form ref="searchForm" :model="searchForm"  label-width="80px">
                <el-row>
                  <el-col :xs="24" :sm="12" :md="6">
                    <el-form-item label="机构类型:" prop="organType">
                      <el-select v-model="searchForm.organType" clearable placeholder="请选择" @change="getOrgan">
                        <el-option v-for="item in organTypeList" :key="item.value" :label="item.label"
                                   :value="item.value"  />
                      </el-select>
                    </el-form-item>
                  </el-col>
                  <el-col :xs="24" :sm="12" :md="6">
                    <el-form-item label="所属机构:" prop="organId">
                      <el-select v-model="searchForm.organId" clearable filterable placeholder="请选择"
                                 :loading="loading" @change="selectFunction">
                        <el-option v-for="item in options" :key="item.organId" :label="item.name" :value="item.organId" />
                      </el-select>
                    </el-form-item>
                  </el-col>
                  <el-col :xs="24" :sm="12" :md="6">
                    <el-form-item label="所属部门:">
                      <avue-input-tree
                        v-model="searchForm.deptId"
                        :dic="treeDeptData"
                        :props="defaultProps"
                        placeholder="请选择所属部门"
                      />
                    </el-form-item>
                  </el-col>
                  <el-col :xs="24" :sm="12" :md="6">
                    <el-form-item label="用户名:">
                      <el-input v-model="searchForm.username"></el-input>
                    </el-form-item>
                  </el-col>

                </el-row>
              </el-form>
            </template>

            <template slot="menuLeft">
              <el-button
                v-if="sys_user_add"
                class="filter-item"
                type="primary"
                size="small"
                icon="el-icon-edit"
                @click="$refs.crud.rowAdd()"
                >添加
              </el-button>
              <el-button
                class="filter-item"
                plain
                type="primary"
                size="small"
                icon="el-icon-upload"
                @click="$refs.excelUpload.show()"
                >导入
              </el-button>
              <el-button
                class="filter-item"
                plain
                type="primary"
                size="small"
                icon="el-icon-download"
                @click="exportExcel"
                >导出
              </el-button>
            </template>
            <template slot="username" slot-scope="scope">
              <span>{{ scope.row.username }}</span>
            </template>
            <template slot="role" slot-scope="scope">
              <span v-for="(role, index) in scope.row.roleList" :key="index">
                <el-tag>{{ role.roleName }} </el-tag>&nbsp;&nbsp;
              </span>
            </template>
            <template slot="deptId" slot-scope="scope">
              {{ scope.row.deptName }}
            </template>
            <template slot="lockFlag" slot-scope="scope">
              <el-tag>{{ scope.label }}</el-tag>
            </template>
            <template slot="menu" slot-scope="scope">
              <el-button
                v-if="sys_user_edit"
                type="text"
                size="small"
                icon="el-icon-edit"
                @click="handleUpdate(scope.row, scope.index)"
                >编辑
              </el-button>
              <el-button
                v-if="sys_user_del"
                type="text"
                size="small"
                icon="el-icon-delete"
                @click="deletes(scope.row, scope.index)"
                >删除
              </el-button>
            </template>
            <template slot="organIdForm" slot-scope="scope">
              <avue-select
                  v-model="form.organId"
                  :dic="organNameOptions"
                  :props="organNameProps"
                  placeholder="请选择机构"
                  @change="selectName" :disabled="form.userId?true:false"
                />
                 </template>
            <template slot="deptIdForm" slot-scope="scope">
              <!-- <avue-select
                  v-model="form.organName"
                  :dic="organNameOptions"
                  :props="organNameProps"
                  placeholder="请选择机构"
                /> -->
              <!-- </template> -->
              <avue-input-tree
                v-model="form.deptId"
                :node-click="getNodeData"
                :dic="treeDeptData"
                :props="defaultProps"
                placeholder="请选择所属部门" @change="selectStore"
              />
            </template>
            <template slot="storeIdForm" slot-scope="scope" v-if="form.deptId">
              <el-select v-model="form.storeId" filterable prop="storeId" clearable placeholder="请选择所属门店">
                <el-option
                  v-for="item in storeOptions"
                  :key="item.id"
                  :label="item.storeName"
                  :value="item.id"
                ></el-option>
              </el-select>
             <!-- <avue-select
                v-model="form.storeId"
                :dic="storeOptions"
                :props="storeProps"
                placeholder="请选择所属门店"
              />-->
            </template>
            <template slot="roleForm" slot-scope="scope">
              <avue-select
                v-model="role"
                :dic="rolesOptions"
                :props="roleProps"
                multiple
                placeholder="请选择角色"
              />
            </template>
          </avue-crud>
        </el-col>
        <!--excel 模板导入 -->
        <excel-upload
          ref="excelUpload"
          title="用户信息导入"
          url="/admin/user/import"
          temp-url="/admin/sys-file/local/user.xlsx"
          @refreshDataList="refreshChange"
        ></excel-upload>
      </el-row>
    </basic-container>
  </div>
</template>

<script>
import { addObj, delObj, fetchList, putObj } from "@/api/admin/user";
import {getStoreByDeptId} from '@/api/core/corestoreinfo'
import { deptRoleList } from "@/api/admin/role";
import { fetchTree } from "@/api/admin/dept";
import { tableOption } from "@/const/crud/admin/user";
import { mapGetters } from "vuex";
import ExcelUpload from "@/components/upload/excel";
import {
  getPTSelectDic,
  selectOrganList
} from '@/api/core/coreorganinfo'

export default {
  name: "SysUser",
  components: {
    ExcelUpload
  },
  data() {
    return {
      searchForm: {
        username:'',
        organType:'',
        organId:'',
        deptId:''
      },
      organNameProps:{
        label: 'name',
        value: 'organId'
      },
      treeOption: {
        nodeKey: "id",
        addBtn: false,
        menu: false,
        props: {
          label: "name",
          value: "id"
        }
      },
      organTypeList: [{
        value: 'P',
        label: '平台'
      }, {
        value: 'F',
        label: '资方'
      }, {
        value: 'M',
        label: '商户'
      }],
      options: [],
      treeData: [],
      option: tableOption,
      treeDeptData: [],
      checkedKeys: [],
      roleProps: {
        label: "roleName",
        value: "roleId"
      },
      storeProps: {
        label: "storeName",
        value: "storeId"
      },
      defaultProps: {
        label: "name",
        value: "id"
      },
      page: {
        total: 0, // 总页数
        currentPage: 1, // 当前页数
        pageSize: 20, // 每页显示多少条,
        isAsc: false // 是否倒序
      },
      list: [],
      listLoading: true,
      role: [],
      form: {
      },
      rolesOptions: [],
      organNameOptions:[],
      excelUpload: false,
      storeOptions:[]
    };
  },
  computed: {
    ...mapGetters(["permissions"])
  },
  watch: {
    role() {
      this.form.role = this.role;
    }
  },
  created() {
    this.sys_user_add = this.permissions["sys_user_add"];
    this.sys_user_edit = this.permissions["sys_user_edit"];
    this.sys_user_del = this.permissions["sys_user_del"];
    this.init();
  },
  methods: {
    selectStore(){
      this.form.storeId=''
      getStoreByDeptId(this.form.deptId).then(response => {
        this.storeOptions = response.data.data;
      });
    },
    selectName(v,s){
      // console.log(v,"1")
      console.log(v,"2")
      const a=this.organNameOptions.find(item=>item.organId==v);
      // console.log(this.organNameOptions.find(item=>item.organId==v),"22")
    console.log(this.form,"form")
    this.form.organType=a?a.type:'';
    this.getTreeselect();
    },
    selectAll(v,s){
      console.log(v,"1")
      console.log(s,"2")
    },
    selectionChange(v,s){
      console.log(v,"3")
      console.log(s,"4")
    },
    init() {
      fetchTree().then(response => {
        this.treeDeptData = response.data.data;
        console.log(this.treeDeptData,"this.treeDeptData")
      });
      this.getOrgan();
      this.getOrganName();
    },
    selectFunction(a) {
      this.getTreeselect();
    },
    getOrganName(){
      selectOrganList('').then(response => {
        this.organNameOptions = response.data.data || []
      });
    },
    getTreeselect() {
      fetchTree({
      organId:this.form.organId,
      organType:this.form.organType
      }).then(response => {
      // fetchTree(this.searchForm).then(response => {
        this.treeDeptData = response.data.data || []
      });
    },
    getOrgan(){
      this.loading = true;
      getPTSelectDic({
        type: this.searchForm.organType
      }).then(res => {
        this.loading = false;
        this.options= res.data.data;
      })
        .catch(()=>{
          this.loading = false;
        })
    },
    nodeClick(data) {
      this.page.page = 1;
      this.getList(this.page, { deptId: data.id });
    },
    getList(page, params) {
      this.listLoading = true;
      fetchList(
        Object.assign(
          {
            current: page.currentPage,
            size: page.pageSize
          },
          params,
          this.searchForm
        )
      ).then(response => {
        this.list = response.data.data.records;
        this.page.total = response.data.data.total;
        this.listLoading = false;
      });
    },
    getNodeData() {
      deptRoleList().then(response => {
        this.rolesOptions = response.data.data;
      });
    },
    searchChange(param, done) {
      this.searchForm = param;
      this.page.currentPage = 1;
      this.getList(this.page, param);
      done();
    },
    searchReset(){
      this.$refs['searchForm'].resetFields()
      this.options= [];
      this.treeDeptData=[];
      this.init();
    },
    sizeChange(pageSize) {
      this.page.pageSize = pageSize;
    },
    currentChange(current) {
      this.page.currentPage = current;
    },
    refreshChange() {
      this.getList(this.page);
    },
    handleOpenBefore(show, type) {
      window.boxType = type;
      // 查询部门树
      fetchTree().then(response => {
        this.treeDeptData = response.data.data;
      });
      // 查询角色列表
      deptRoleList().then(response => {
        this.rolesOptions = response.data.data;
      });

      if (["edit", "views"].includes(type)) {
        this.role = [];
        for (let i = 0; i < this.form.roleList.length; i++) {
          this.role[i] = this.form.roleList[i].roleId;
        }
      } else if (type === "add") {
        this.role = [];
        this.form.username = undefined;
        this.form.phone = undefined;
        this.form.password = undefined;
      }
      show();
    },
    async handleUpdate(row, index) {
      await this.$refs.crud.rowEdit(row, index);
      this.$nextTick(() => {
        this.form.password = undefined;
        this.form.storeId = row.storeId;
      })
    },
    create(row, done, loading) {
      if (this.form.phone && this.form.phone.indexOf("*") > 0) {
        this.form.phone = undefined;
      }
      delete this.form.storeName
      addObj(this.form)
        .then(() => {
          this.getList(this.page);
          done();
          this.$notify.success("创建成功");
        })
        .catch(() => {
          loading();
        });
    },
    update(row, index, done, loading) {
      if (this.form.phone && this.form.phone.indexOf("*") > 0) {
        this.form.phone = undefined;
      }
      delete this.form.storeName
      putObj(this.form)
        .then(() => {
          this.getList(this.page);
          done();
          this.$notify.success("修改成功");
        })
        .catch(() => {
          loading();
        });
    },
    deletes(row, index) {
      this.$confirm(
        "此操作将永久删除该用户(用户名:" + row.username + "), 是否继续?",
        "提示",
        {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }
      ).then(() => {
        delObj(row.userId)
          .then(() => {
            this.list.splice(index, 1);
            this.$notify.success("删除成功");
          })
          .catch(() => {
            this.$notify.error("删除失败");
          });
      });
    },
    exportExcel() {
      this.downBlobFile("/admin/user/export", this.searchForm, "user.xlsx");
    }
  }
};
</script>
<style lang="scss">
.user {
  height: 100%;

  &__tree {
    padding-top: 3px;
    padding-right: 20px;
  }

  &__main {
    .el-card__body {
      padding-top: 0;
    }
  }
}
</style>
