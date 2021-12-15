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
      <avue-crud
        ref="crud"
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
        :before-open="beforeOpen"
      >
        <template slot-scope="scope" slot="menu">
          <el-button
            type="text"
            size="small"
            icon="el-icon-menu"
            @click="handleItem(scope.row, scope.index)"
          >
            详情
          </el-button>
          <el-button
            type="text"
            size="small"
            icon="el-icon-menu"
            @click="dialogOpen(scope.row, 'PROTECT')"
          >
            开户信息维护
          </el-button>
          <el-button
            type="text"
            size="small"
            icon="el-icon-menu"
            @click="dialogOpen(scope.row, 'OPEN')"
          >
            开户
          </el-button>
        </template>
      </avue-crud>
    </basic-container>
    <!-- 详情 -->
    <el-dialog
      :visible.sync="dialogFormVisible"
      width="60%"
      @close="handleClose"
      type="border-card"
      class="execution-title"
    >
      <template>
        <avue-crud
          ref="crud"
          :page.sync="pageEx"
          :data="tableDataEx"
          :permission="permissionList"
          :table-loading="tableLoadingEx"
          :option="tableOptionExpand"
          @on-load="getListEx"
          @search-change="searchChangeEx"
          @refresh-change="refreshChangeEx"
          @size-change="sizeChangeEx"
          @current-change="currentChangeEx"
          @row-update="handleUpdateEx"
          @row-save="handleSaveEx"
          @row-del="rowDelEx"
          style="min-height: 70vh"
        >
          <!--                <template slot-scope="scope" slot="menu">-->
          <!--                  <el-button type="text" @click="handleItem1(scope.row)">详情-->
          <!--                  </el-button>-->

          <!--                  &lt;!&ndash;                <el-dropdown-item&ndash;&gt;-->
          <!--                  &lt;!&ndash;                    v-if="permissions.act_leavebill_edit"&ndash;&gt;-->
          <!--                  &lt;!&ndash;                    divided&ndash;&gt;-->
          <!--                  &lt;!&ndash;                    @click.native="handleEdit(scope.row,scope.index)">编辑&ndash;&gt;-->
          <!--                  &lt;!&ndash;                </el-dropdown-item>&ndash;&gt;-->
          <!--                </template>-->
        </avue-crud>
      </template>
      <!--        <el-dialog title="商户详情" :visible.sync="dialogVisible" width="50%" center append-to-body>-->

      <!--          <avue-form ref="form" v-model="chnPayLogData" :table-loading="tableLoading"-->
      <!--                     :option="tableOptionChnDetail">-->
      <!--          </avue-form>-->
      <!--          <template #footer>-->
      <!--					<span class="dialog-footer">-->
      <!--						&lt;!&ndash;				      <el-button @click="dialogVisible = false">取 消</el-button>&ndash;&gt;-->
      <!--						<el-button type="primary" @click="dialogVisible = false">确 定</el-button>-->
      <!--					</span>-->
      <!--          </template>-->
      <!--        </el-dialog>-->
    </el-dialog>
    <!-- 开户信息维护组件 -->
    <PROTECT ref="PROTECT" />
    <!-- 开户组件 -->
    <OPEN ref="OPEN" />
  </div>
</template>

<script>
import {
  fetchList,
  getObj,
  addObj,
  putObj,
  delObj,
  AddOrUpd
} from "@/api/core/coreorganinfo";
import { packageData } from "@/util/util";
import {
  tableOption,
  tableOptionRetailer,
} from "@/const/crud/core/coreorganinfo";
import { mapGetters } from "vuex";
import { tableOption as tableOptionExpand } from "@/const/crud/core/coreorganexpandinfo";
import {
  fetchList as fetchListEx,
  getObj as getObjEx,
  addObj as addObjEx,
  putObj as putObjEx,
  delObj as delObjEx,
  getOpenWindowData
} from "@/api/core/coreorganexpandinfo";
import store from "@/store";
import PROTECT from "../components/protect.vue";
import OPEN from "../components/open.vue";
export default {
  name: "coreorganinfo",
  components: { PROTECT, OPEN },
  data() {
    return {
      searchForm: { type: "M" },
      tableData: [],
      page: {
        total: 0, // 总页数
        currentPage: 1, // 当前页数
        pageSize: 20, // 每页显示多少条
      },
      tableLoading: false,
      tableOption: tableOption,
      //扩展信息
      searchFormEx: {},
      tableDataEx: [],
      tableOptionExpand: tableOptionExpand,
      tableLoadingEx: false,
      pageEx: {
        total: 0, // 总页数
        currentPage: 1, // 当前页数
        pageSize: 20, // 每页显示多少条
      },
      dialogFormVisible: false,
    };
  },
  computed: {
    ...mapGetters(["permissions"]),
    permissionList() {
      return {
        addBtn: this.vaildData(this.permissions.core_coreorganinfo_add, false),
        delBtn: this.vaildData(this.permissions.core_coreorganinfo_del, false),
        editBtn: this.vaildData(
          this.permissions.core_coreorganinfo_edit,
          false
        ),
      };
    },
  },
  methods: {
    getList(page, params) {
      this.searchForm = { type: "M" };
      this.tableLoading = true;
      fetchList(
        Object.assign(
          {
            current: page.currentPage,
            size: page.pageSize,
          },
          params,
          this.searchForm
        )
      )
        .then((response) => {
          this.tableData = response.data.data.records;
          this.page.total = response.data.data.total;
          this.tableLoading = false;
        })
        .catch(() => {
          this.tableLoading = false;
        });
    },
    rowDel: function (row, index) {
      this.$confirm("是否确认删除", "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
      })
        .then(function () {
          return delObj(row.organId);
        })
        .then((data) => {
          this.$message.success("删除成功");
          this.getList(this.page);
        });
    },
    handleUpdate: function (row, index, done, loading) {
      putObj(row)
        .then((data) => {
          this.$message.success("修改成功");
          done();
          this.getList(this.page);
        })
        .catch(() => {
          loading();
        });
    },
    handleSave: function (row, done, loading) {
      row.type = "M";
      row.starLevel = "1";
      row.level = "1";
      addObj(row)
        .then((data) => {
          this.$message.success("添加成功");
          done();
          this.getList(this.page);
        })
        .catch(() => {
          loading();
        });
    },
    sizeChange(pageSize) {
      this.page.pageSize = pageSize;
    },
    currentChange(current) {
      this.page.currentPage = current;
    },
    searchChange(form, done) {
      this.searchForm = form;
      this.page.currentPage = 1;
      this.getList(this.page, form);
      done();
    },
    refreshChange() {
      this.getList(this.page);
    },
    beforeOpen(show, type) {
      window.boxType = type;
      show();
    },
    //扩展信息相关
    getListEx(row) {
      var data = {
        organId: row.organId,
      };
      this.tableLoadingEx = true;
      fetchListEx(Object.assign(data))
        .then((response) => {
          this.tableDataEx = response.data.data.records;
          this.tableLoadingEx = false;
        })
        .catch(() => {
          this.tableLoadingEx = false;
        });
    },
    rowDelEx: function (row, index) {
      this.$confirm("是否确认删除ID为" + row.organExpandId, "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
      })
        .then(function () {
          return delObjEx(row.organExpandId);
        })
        .then((data) => {
          this.$message.success("删除成功");
          this.getList(this.pageEx);
        });
    },
    handleUpdateEx: function (row, index, done, loading) {
      putObjEx(row)
        .then((data) => {
          this.$message.success("修改成功");
          done();
          this.getListEx(this.pageEx);
        })
        .catch(() => {
          loading();
        });
    },
    handleSaveEx: function (row, done, loading) {
      addObjEx(row)
        .then((data) => {
          this.$message.success("添加成功");
          done();
          this.getList(this.pageEx);
        })
        .catch(() => {
          loading();
        });
    },
    sizeChangeEx(pageSize) {
      this.pageEx.pageSize = pageSize;
    },
    currentChangeEx(current) {
      this.page.currentPage = current;
    },
    searchChangeEx(form, done) {
      this.searchFormEx = form;
      this.pageEx.currentPage = 1;
      this.getListEx(this.pageEx, form);
      done();
    },
    refreshChangeEx() {
      this.getList(this.page);
    },
    // 打开详情
    handleItem: function (row) {
      this.dialogFormVisible = true;
      this.getListEx(row);
      // this.tableOptionExpand.detail = true
    },
    // 关闭详情
    handleClose() {
      this.dialogFormVisible = false;
    },
    /**
     * 开户信息维护、开户
     **/
    async dialogOpen(row,type) {
      if (row.userType == "00" || row.userType == "01") {
        this.$nextTick().then(() => {
        this.$refs[type].init(row);
        })
      } else {
        this.$message.warning("userType:" + row.userType);
      }
    },
  },
};
</script>