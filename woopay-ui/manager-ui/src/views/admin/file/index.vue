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
          :upload-after="uploadAfter"
          @on-load="getList"
          @search-change="searchChange"
          @refresh-change="refreshChange"
          @size-change="sizeChange"
          @current-change="currentChange"
          @row-del="rowDel">
        <template
            slot="menu"
            slot-scope="scope">
          <el-button
              type="text"
              size="small"
              icon="el-icon-download"
              @click="download(scope.row,scope.index)">下载
          </el-button>
          <el-button  type="text" size="small" icon="el-icon-chat-dot-round" @click="handleFileView(scope.row,scope.index)">预览
          </el-button>
        </template>
      </avue-crud>
    </basic-container>
        <el-dialog :title="titleView" :visible.sync="fileFormVisible"  width="30%" @close="handleClose">
          <el-form
              label-position="right"
              label-width="100px"

          >
                <img id="avatar1"  class="avatar1" src="avatarUrl1"/>

          </el-form>
        </el-dialog>
  </div>
</template>

<script>
import { delObj, fetchList } from '@/api/admin/sys-file'
import { tableOption } from '@/const/crud/admin/sys-file'
import { mapGetters } from 'vuex'
import {handleDown, handleImg} from '@/util/util'


export default {
  name: 'sys-file',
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
      fileFormVisible:false,
      titleView:"图片预览",
      avatarUrl1:""
    }
  },
  computed: {
    ...mapGetters(['permissions']),
    permissionList() {
      return {
        addBtn: this.vaildData(this.permissions.sys_file_add, true),
        delBtn: this.vaildData(this.permissions.sys_file_del, true),
        editBtn: this.vaildData(this.permissions.sys_file_edit, false)
      }
    }
  },
  methods: {
    getList(page, params) {
      this.tableLoading = true
      fetchList(Object.assign({
        descs: 'create_time',
        current: page.currentPage,
        size: page.pageSize
      }, params, this.searchForm)).then(response => {
        this.tableData = response.data.data.records
        this.page.total = response.data.data.total
        this.tableLoading = false
      }).catch(() => {
        this.tableLoading = false
      })
    },
    rowDel: function(row, index) {
      var _this = this
      this.$confirm('是否确认删除ID为' + row.id, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function() {
        return delObj(row.id)
      }).then(data => {
        _this.$message.success('删除成功')
        this.getList(this.page)
      })
    },
    searchChange(form, done) {
      this.page.currentPage = 1
      this.getList(this.page, form)
      done()
    },
    refreshChange() {
      this.searchForm = this.form
      this.getList(this.page)
    },
    sizeChange(pageSize){
      this.page.pageSize = pageSize
    },
    currentChange(current){
      this.page.currentPage = current
    },
    download: function(row, index) {
      handleDown(row.fileName, row.bucketName)
    },
    uploadAfter(res, done, loading) {
      this.$message.success('上传成功')
      done()
      this.getList(this.page)
    },
    handleFileView(row,obj2){
      if(!/(gif|jpg|jpeg|png|GIF|JPG|PNG)$/.test(row.type)) {
        this.$message.warning("仅支持图片类型预览")
        return;
      }
      this.disabled = true
      /* 	document.getElementById("footer").style.display="none"; */
      this.fileFormVisible =true
      //bucketName：桶名   fileName：文件名
      let avatrUrl1="/admin/sys-file/"+row.bucketName+"/"+row.fileName
      handleImg(avatrUrl1, 'avatar1')
    },
    handleClose(done) {
      this.avatarUrl=''
    }
  }
}
</script>
<style>
.avatar1 {
  width: 200px;
  height: 200px;
}
</style>

