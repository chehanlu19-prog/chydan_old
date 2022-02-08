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
              <template slot-scope="scope" slot="menu">
                <el-button icon="el-icon-menu" type="text" size="small" v-if="scope.row.orderStatus=='3'" :loading="scope.row.loading" @click="refund(scope.row)">退款</el-button>
              </template>
            </avue-crud>
          <el-dialog title="退款理由" :close-on-click-modal="false" :visible.sync="dialogVisible" width="50%">
            <el-form :model="dataForm" ref="dataForm" label-width="90px">
              <el-form-item label="选择理由" prop="reason" :rules="[{ required: true, message: '请选择理由', trigger: 'blur' },]">
                <el-radio-group v-model="dataForm.reason">
                  <el-radio label="0">七天无理由退还</el-radio>
                  <el-radio label="1">协商一致退款</el-radio>
                  <el-radio label="2">其他</el-radio>
                </el-radio-group>
                <el-input v-if="dataForm.reason=='2'"
                  type="textarea"
                  :rows="4"
                  placeholder="请输入内容"
                  v-model="reason" style="margin-top: 10px">
                </el-input>
              </el-form-item>
            </el-form>

            <span slot="footer" class="dialog-footer">
              <el-button @click="dialogVisible = false">取 消</el-button>
              <el-button type="primary" :loading="loading" @click="dataFormSubmit">确 定</el-button>
            </span>
          </el-dialog>
        </basic-container>
    </div>
</template>

<script>
    import {fetchList, getObj, addObj, putObj, delObj,refundOrder} from '@/api/order/orderlogpay_M'
    import {tableOption} from '@/const/crud/order/orderlogpay_M'
    import {mapGetters,mapState} from 'vuex'

    export default {
        name: 'orderlogpay',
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
                dataForm:{
                    reason:'0'
                },
                reason:'',
                dialogVisible:false,
                loading:false,
                dataRow:{}
            }
        },
        computed: {
            ...mapGetters(['permissions']),
            permissionList() {
                return {
                    addBtn: this.vaildData(this.permissions.order_orderlogpayM_add, false),
                    delBtn: this.vaildData(this.permissions.order_orderlogpayM_del, false),
                    editBtn: this.vaildData(this.permissions.order_orderlogpayM_edit, false)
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
                    size: page.pageSize,
                    bizScenes:'00' //00 线上  10线下
                }, params, this.searchForm )).then(response => {
                 /* this.tableData = response.data.data
                  this.page.total = response.data.data.length*/
                    this.tableData = response.data.data.list;
                    this.tableData.map(item => {
                      //添加属性，设置默认值
                      this.$set(item, 'loading', false)
                      return item
                    })
                    this.page.total = response.data.data.num
                    this.tableLoading = false
                }).catch(() => {
                    this.tableLoading=false
                })
            },
          getCurrentTime(data) {
            //获取当前时间并打印
            var _this = this;
            let yy = new Date().getFullYear();
            let mm = new Date().getMonth() + 1;
            let dd = new Date().getDate();
            let hh = new Date().getHours();
            let mf = new Date().getMinutes() < 10 ? '0' + new Date().getMinutes() : new Date().getMinutes();
            let ss = new Date().getSeconds() < 10 ? '0' + new Date().getSeconds() : new Date().getSeconds();
            // 　　_this.gettime = yy+''+mm+''+dd+' '+hh+':'+mf+':'+ss;
            _this.gettime = data == 1 ? yy + '' + mm + '' + dd : hh + '' + mf + '' + ss;
            return _this.gettime;
          },
            refund(row){
              this.$confirm('<span style="color:#F04134">退款发起后无法取消</span>，请谨慎操作', '您确定退款吗？', {
                confirmButtonText: '确定',
                cancelButtonText: '取消',
                type: 'warning',
                dangerouslyUseHTMLString: true
              }).then(()=> {
                this.dataRow = row;
                this.dialogVisible = true;
                this.dataForm.reason='0';
                this.loading = false;
              }).then(data => {

              })
            },
            dataFormSubmit(row){
              let reason=''
              if(this.dataForm.reason=='0'){
                reason='七天无理由退还'
              }else if(this.dataForm.reason=='1'){
                reason='协商一致退款'
              }else if(this.dataForm.reason=='2'){
                reason=this.reason
              }
              if(!reason){
                this.$message.error('请输入理由！');
                return false;
              }
              this.loading=true;
              this.dataRow.loading = true;
              refundOrder({
                reqDate: this.getCurrentTime(1),
                reqTime: this.getCurrentTime(2),
                sourceType: this.userInfo.organType,
                sourceId: this.userInfo.organId,
                content: {
                  source: "02",
                  orderId: this.dataRow.orderId,
                  outOrderId: this.dataRow.outOrderId,
                  reason: reason
                }
              }).then(res => {
                this.loading = false;
                this.dataRow.loading = false;
                this.dialogVisible = false;
                if(res.data.code=='10000'){
                  this.$message.success('退款成功')
                  this.getList(this.page)
                }else{
                  this.$message.error(res.data.subMsg)
                }
              }).catch(() => {
                this.loading = false;
                this.dataRow.loading = false;
              });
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
