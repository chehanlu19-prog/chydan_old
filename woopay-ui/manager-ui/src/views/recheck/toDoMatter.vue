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
        :table-loading="tableLoading"
        :option="tableOption"
        @on-load="getList"
        @size-change="sizeChange"
        @current-change="currentChange"
        @refresh-change="refreshChange">
        <template
          slot-scope="scope"
          slot="menuBtn">
          <el-dropdown-item
            v-if="permissions.act_task_manage"
            divided
            @click.native="audit(scope.row,scope.index)">审批
          </el-dropdown-item>
          <el-dropdown-item
            v-if="permissions.act_task_manage"
            divided
            @click.native="comment(scope.row,scope.index)">批注
          </el-dropdown-item>
          <el-dropdown-item
            v-if="permissions.act_task_manage"
            divided
            @click.native="viewPic(scope.row,scope.index)">流程图
          </el-dropdown-item>
        </template>
      </avue-crud>
    </basic-container>
    <el-dialog
      :visible.sync="showTask"
      title="待办事项" @close="handleClose">
      <avue-form ref="form" v-model="obj" :option="formOption">
        <template slot-scope="scope" slot="menuForm">
          <el-button
            v-for="flag in flagList"
            :key="flag"
            icon="el-icon-check"
            plain
            @click="handleTask(scope.row,flag)">{{ flag }}
          </el-button>
        </template>
      </avue-form>
    </el-dialog>
    <el-dialog
      :visible.sync="showComment"
      title="批注列表">
      <avue-crud :data="taskTableData" :option="taskOption"/>
    </el-dialog>
    <el-dialog
      :visible.sync="showPicDialog"
      title="流程图">
      <img v-if="showPicDialog" :src="actPicUrl" width="100%">
    </el-dialog>
  </div>
</template>

<script>
  import {fetchComment, fetchList} from '@/api/activiti/task'
  import {doTask,fetchDetail,taskSumbit} from '@/api/recheck/recheck-bill'
  import {formOption, tableOption, taskOption} from '@/const/crud/activiti/task'
  import AvueUeditor from 'avue-plugin-ueditor';
  import {mapGetters} from 'vuex'

  export default {
    name: 'Task',
    comments: {
      AvueUeditor
    },
    data() {
      return {
        actPicUrl: '',
        obj: {},
        flagList: [],
        showTask: false,
        showComment: false,
        showPicDialog: false,
        tableData: [],
        taskTableData: [],
        page: {
          total: 0, // 总页数
          currentPage: 1, // 当前页数
          pageSize: 20 // 每页显示多少条
        },
        tableLoading: false,
        tableOption: tableOption,
        formOption: formOption,
        taskOption: taskOption
      }
    },
    created() {
    },
    mounted: function () {
    },
    computed: {
      ...mapGetters(['permissions'])
    },
    methods: {
      getList(page, params) {
        this.tableLoading = true
        fetchList(Object.assign({
          current: page.currentPage,
          size: page.pageSize
        }, params)).then(response => {
          // this.tableData = response.data.data.records
          // this.page.total = response.data.data.total
          // this.tableLoading = false
          let tableData = [...response.data.data.records]
          for (let i=0;i<tableData.length;i++) {
            if(tableData[i].recheckContent) {
              tableData[i] = {
                ...tableData[i],
                ...tableData[i].recheckContent
              }

            }else {
              tableData[i].mchordId = ''
              tableData[i].reason = ''
              tableData[i].refAmt = ''
              tableData[i].regRefOrdId = ''
              tableData[i].sellerId = ''
            }
          }
          this.tableData = tableData
          this.page.total = response.data.data.total
          this.tableLoading = false
        })

      },
      audit: function (row) {
        console.log(row)
        fetchDetail(row.taskId).then(response => {
          var form= JSON.parse(response.data.data.content)
          console.log(response.data.data)
          this.obj = {taskName:row.taskName,...form,...response.data.data}

          console.log(form.bizContent)
          // 根据连线判断下次的流程
          this.flagList = this.obj.flagList
          this.showTask = true

        })
        this.obj = row
      },
      comment: function (row) {
        fetchComment(row.taskId).then(response => {
          this.taskTableData = response.data.data
        })
        this.showComment = true
      },
      handleTask: function (row, result) {
        if(result==='驳回'){
          if(this.obj.comment===''||this.obj.comment===null){
            this.$message.success("请填写批注")
            return
          }
        }
        this.obj.taskFlag = result
        // this.$refs.form.validate(valid => {
            taskSumbit(this.obj).then(() => {
              this.$message({
                showClose: true,
                message: '提交成功',
                type: 'success'
              })
              this.showTask = false
              this.getList(this.page)
            })

        // })
      },
      viewPic: function (row) {
        this.actPicUrl = `/act/task/view/` + row.taskId
        this.showPicDialog = true
      },
      sizeChange(pageSize) {
        this.page.pageSize = pageSize
      },
      currentChange(current) {
        this.page.currentPage = current
      },
      refreshChange() {
        this.getList(this.page)
      },
      handleClose(done) {
        // done()
      },
    }
  }
</script>

<style lang="scss" scoped>
</style>

