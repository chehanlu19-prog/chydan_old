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
<!--                <el-button  type="text" size="small" icon="el-icon-menu" @click="ratePeizhi(scope.row,scope.index)">手续费配置-->
<!--                </el-button>-->
                <el-button v-if="permissions.fee_usr_conf && scope.row.usrType!='P'"  type="text"  size="small" icon="el-icon-menu" @click="ratePeizhi(scope.row,scope.index)">手续费配置
                </el-button>
                <el-button v-if="permissions.fee_usr_conf && scope.row.usrType=='P'" disabled type="text"  size="small" icon="el-icon-menu" @click="ratePeizhi(scope.row,scope.index)">手续费配置
                </el-button>
              </template>
            </avue-crud>
        </basic-container>
<!--      <el-dialog title="手续费配置" :visible.sync="dialogVisibleFee" width="50%" center append-to-body @close="feeClose">-->

<!--        <avue-form ref="formFee" v-model="feeData" :table-loading="table_Loading" @submit="handleSubmit"-->
<!--                   :option="tatableFeeOptionSys">-->
<!--        </avue-form>-->
<!--      </el-dialog>-->
      <el-dialog
          :visible.sync="dialogVisibleFee"
          title="手续费配置"
          width="60%"
          @close="feeClose">
        <avue-crud
            ref="formFee"
            :page.sync="feePage"
            :data="feeTableData"
            v-model="feeData"
            :before-open="handleBeforeOpenFee"
            :option="tatableFeeOptionUsr"
            @size-change="feeSizeChange"
            @current-change="feeCurrentChange"
            @row-update="handleFeeUpdate"
            @row-save="handleFeeSave"
            @row-del="rowFeeDel">
<!--                  <template slot-scope="scope"slot="menu">-->
<!--                    <el-button type="text"-->
<!--                               icon="el-icon-edit"-->
<!--                               size="small"-->
<!--                               @click.stop="handleEditFee(scope.row,scope.index)">编辑</el-button>-->
<!--                  </template>-->
        </avue-crud>
      </el-dialog>
    </div>
</template>

<script>
    import {fetchList, getObj, addObj, putObj, delObj} from '@/api/base/busrinfo'
    import {tableOption} from '@/const/crud/base/busrinfo'
    import {mapGetters} from 'vuex'
    import {addObj as saveUsrFee, getObj as getFee, putObj as putUsrFee,fetchList as  fetchUsrList,checkFeeUsr,delObj as delFeeUsr} from "@/api/order/feebizuserconf";

    import  {tableOption as tatableFeeOptionUsr} from '@/const/crud/order/feebizuserconf'
    import {checkFee} from "@/api/order/feebizsysconf";

    export default {
        name: 'busrinfo',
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

              //手续费相关
              tatableFeeOptionUsr:tatableFeeOptionUsr,
              dialogVisibleFee:false,
              table_Loading:false,
              feeData:{bizUsrId:''},
              feeFlag:'add',
              feeTableData:[],
              feePage: {
                total: 0, // 总页数
                currentPage: 1, // 当前页数
                pageSize: 20 // 每页显示多少条
              },
              bizSysId:'',
              bizUsrId:''
            }
        },
        computed: {
            ...mapGetters(['permissions']),
            permissionList() {
                return {
                    addBtn: this.vaildData(this.permissions.base_busrinfo_add, false),
                    delBtn: this.vaildData(this.permissions.base_busrinfo_del, false),
                    editBtn: this.vaildData(this.permissions.base_busrinfo_edit, false)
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
                this.$confirm('是否确认删除ID为' + row.userId, '提示', {
                    confirmButtonText: '确定',
                    cancelButtonText: '取消',
                    type: 'warning'
                }).then(function () {
                    return delObj(row.userId)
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

          //手续费配置相关
          ratePeizhi(row){
            // getFee(row.bizUsrId).then(data => {
            //   if(data.data.data!=null) {
            //     this.feeData=data.data.data
            //     this.feeFlag="edit"
            //
            //   }else {
            //     this.feeData={bizUsrId:row.bizUsrId,type:'B'}
            //     this.feeFlag="add"
            //   }
            // }).catch(() => {
            //   // loading();
            // });
            this.dialogVisibleFee=true
            this.getFeeList(row)
            this.bizUsrId=row.bizUsrId
            this.feeData.type="A"
          },
          handleEmpty(){
            // this.$refs.formFee.resetForm();
          },
          // handleSubmit(done,loading){
          //   this.$refs.formFee.validate(vaild=>{
          //     if(vaild){
          //       if(this.feeFlag==='edit'){
          //         putFee(this.feeData).then(data => {
          //           this.$message.success('修改成功')
          //           this.getList(this.page)
          //           this.dialogVisibleFee=false
          //           done()
          //         }).catch(() => {
          //           loading();
          //         });
          //       }else {
          //         saveFee(this.feeData).then(data => {
          //           this.$message.success('新增成功')
          //           this.getList(this.page)
          //           this.dialogVisibleFee=false
          //           done()
          //         }).catch(() => {
          //           loading();
          //         });
          //       }
          //
          //     }
          //   })
          // },
          feeClose(formName){
            // this.$refs.formFee.clearValidate()
            this.dialogVisibleFee=false
            // this.feeData={type:'',bizUsrId:'',formula:'',rate:'',metadata:'',status:'',crt_time:'',id:''}
          },
          feeSizeChange(pageSize) {
            this.feePage.pageSize = pageSize
            this.getDictItemList()
          },
          feeCurrentChange(current) {
            this.feePage.currentPage = current
            this.getDictItemList()
          },
          handleBeforeOpenFee(show, type) {
            this.feeData.bizUsrId = this.bizUsrId
            window.boxType = type
            let feeType =this.findObject(this.tatableFeeOptionUsr.column,'feeType')
            feeType=Object.assign(feeType,{
              "type": "select",
              "label": "费项",
              "prop": "feeType",
              "span": 12,
              editDisabled:true,
              value:"00",
              "dicUrl": '/admin/dict/type/feetype_conf',
              rules: [
                {
                  required: true,
                  message: '请选择费项',
                  trigger: 'blur'
                },{validator: this.validateFee, trigger: 'blur'}
              ]
            },)
            show()
          },
          handleFeeSave: function (row, done) {
            console.log(row)
            saveUsrFee(this.feeData).then(data => {
              this.$message.success('新增成功')
              this.getFeeList(row)
              // this.dialogVisibleFee=false
              done()
            })
          },
          handleFeeUpdate: function (row, index, done) {

            putUsrFee(this.feeData).then(data => {
              this.$message.success('修改成功')
              this.getFeeList(row)
              // this.dialogVisibleFee=false
              done()
            })
          },
          rowFeeDel: function (row) {
            this.$confirm('是否确认删除该数据项?', '警告', {
              confirmButtonText: '确定',
              cancelButtonText: '取消',
              type: 'warning'
            }).then(function () {
              return delFeeUsr(row.id)
            }).then(() => {
              this.getFeeList(row)
              this.$message.success('删除成功')
            }).catch(function () {
            })
          },
          getFeeList(row) {
            fetchUsrList(Object.assign({
              current: this.feePage.currentPage,
              size: this.feePage.pageSize
            }, {
              bizUsrId: row.bizUsrId
            })).then(response => {
              this.feeTableData = response.data.data.records
              this.feePage.total = response.data.data.total
            })
          },
          validateFee(rule, value, callback) {
            console.log(this.feeData)
            if (window.boxType === 'edit') callback()
            if(this.feeData.bizSysId!=''&&
                this.feeData.bizUsrId!=''&&
                this.feeData.type!=''){

              checkFeeUsr(Object.assign({
                bizSysId: this.feeData.bizSysId,
                bizUsrId:this.feeData.bizUsrId,
                type:this.feeData.type,
                feeType:value
              })).then(response => {
                const result = response.data.data
                if (result) {
                  callback(new Error('该系统下手续费配置已经存在！'))
                } else {
                  callback()
                }
              })
            }else{
              callback(new Error('请填写前面选项！'))
            }

          }
        }
    }
</script>
