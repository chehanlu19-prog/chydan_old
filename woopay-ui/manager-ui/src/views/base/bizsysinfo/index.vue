<!--
  -    Copyright (c) 2018-2025, epay All rights reserved.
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
  - Author: epay
  -->
<template>
	<div class="execution">
		<basic-container>
			
			<avue-crud ref="crud" :page.sync="page" :data="tableData" :permission="permissionList" :table-loading="tableLoading"
			 :option="tableOption" :before-open="beforeOpen" @on-load="getList" @search-change="searchChange" @refresh-change="refreshChange"
			 @size-change="sizeChange" @current-change="currentChange" @row-update="handleUpdate" @row-save="handleSave"
			 @row-del="rowDel">
				<template slot-scope="scope" slot="menu">
					<!-- 添加密钥管理按钮 -->
					<el-button  type="text" size="small" icon="el-icon-menu" @click="handleItem1(scope.row,scope.index)">密钥管理
					</el-button>
					<!-- <el-switch   v-model="scope.row.status" active-value="N" inactive-value="C" active-color="#13ce66" inactive-color="#ff4949" @change="change(scope.row)">
					</el-switch> //开关 -->
          <el-button v-if="permissions.fee_sys_conf"  type="text" size="small" icon="el-icon-menu" @click="ratePeizhi(scope.row,scope.index)">手续费配置
          </el-button>
				</template>
			</avue-crud>
		</basic-container>

<!--    <el-dialog title="手续费配置" :visible.sync="dialogVisibleFee" width="50%" center append-to-body @close="feeClose">-->

<!--      <avue-form ref="formFee" v-model="feeData" :table-loading="table_Loading" @submit="handleSubmit"-->
<!--                 :option="tatableFeeOptionSys">-->
<!--      </avue-form>-->
<!--    </el-dialog>-->
    <el-dialog
        :visible.sync="dialogVisibleFee"
        title="手续费配置"
        width="60%"
        @close="feeClose">
      <avue-crud
          ref="formFee"
          :page.sync="feePage"
          :data="feeTableData"
          :permission="permissionList"
          v-model="feeData"
          :before-open="handleBeforeOpenFee"
          :option="tatableFeeOptionSys"
          @size-change="feeSizeChange"
          @current-change="feeCurrentChange"
          @row-update="handleFeeUpdate"
          @row-save="handleFeeSave"
          @row-del="rowFeeDel">
<!--        <template slot-scope="scope"slot="menu">-->
<!--          <el-button type="text"-->
<!--                     icon="el-icon-edit"-->
<!--                     size="small"-->
<!--                     @click.stop="handleEditFee(scope.row,scope.index)">编辑</el-button>-->
<!--        </template>-->
      </avue-crud>
    </el-dialog>
		<!-- -->
		<el-dialog :title="dialogUpdateTitle" :visible.sync="dialogUpdateFormVisible"  width="60%" @close="handleClose">
			<!-- <div class="operating-floor" >
				<el-button type="warning" icon="el-icon-download" size="small" plain @click.stop="sequenceDownload()">下载密钥
				</el-button> -->
				<!-- <el-button type="button" size="small" icon="el-icon-menu" @click="updateFile()">编 辑
				</el-button> 
			</div>-->
		  <el-form
		    ref="tempData1"
		    :rules="updaterRules"
		    :model="tempForm1"
		    label-position="right"
		    label-width="100px"
			
		  > <!-- style="width:90%; margin:20px 20px 5px 10px;" -->
		  <el-row >
			  <el-col :span='12' :style="selfstyle">
				  <el-form-item label="系统编号" prop="bizSysId" >
				    <el-input v-model="tempForm1.bizSysId" disabled />
				  </el-form-item>
			  </el-col>
			  <el-col :span='12'  :style="selfstyle">
			  		<el-form-item label="签名方式" prop="signType">
			  		  <el-select v-model="tempForm1.signType" :disabled = "disabled" style="width:100%" >
							<el-option
							      v-for="item in optionsSign"
							      :key="item.value"
							      :label="item.label"
							      :value="item.value"
								  >
							    </el-option>
					  </el-select>
			  		</el-form-item>
			  </el-col>
			  <!-- <el-col :span='12'>
			  		<el-form-item label="平台私钥" prop="ourPriKey">
			  		  <el-input v-model="tempForm1.ourPriKey" disabled  />
			  		</el-form-item>
			  </el-col> -->
			  <el-col :span='12'  :style="selfstyle">
			  		<el-form-item label="平台公钥" prop="ourPubKey">
			  		  <el-input v-model="tempForm1.ourPubKey" disabled />
			  		</el-form-item>
			  </el-col>
			  <el-col :style="selfstyle" :span='12' v-show="tempForm1.signType != 'C'">
			  		<el-form-item label="业务私钥" prop="bizPriKey" >   
						<el-input v-model="tempForm1.bizPriKey" disabled />
			  		</el-form-item>
			  </el-col>
			  <el-col :style="selfstyle" :span='12'  v-show="tempForm1.signType != 'C'">
			  		<el-form-item label="业务公钥" prop="bizPubKey" >
			  		  <el-input v-model="tempForm1.bizPubKey" disabled />
			  		</el-form-item>
			  </el-col>
			 
		  </el-row>	
			
			</el-form>
			 <div slot="footer" class="dialog-footer" id="footer" >
				<!-- <el-button type="primary" @click="updateSubmit('tempData1')">修改</el-button> -->
				<el-button type="warning" icon="el-icon-download" size="small" plain @click.stop="sequenceDownload()">下载密钥</el-button>
				<el-button type="primary" @click="updateKey(tempForm1)">重置密钥</el-button>
				<!-- <el-button @click="countermand()">取 消</el-button> -->
			</div>
			</el-dialog>
	</div>
</template>

<script>
	import {
		fetchList, getObj, addObj, putObj, delObj, putStatus, getObjBySystemId} from '@/api/base/bizsysinfo'
	import {tableOption} from '@/const/crud/base/bizsysinfo'
	import {mapGetters} from 'vuex'
  import  {tableOption as tatableFeeOptionSys} from '@/const/crud/order/feebizsysconf'
  import {fetchList as fetchListFee,getObj as getFee,putObj as putFee,addObj as saveFee,checkFee,delObj as delFee} from '@/api/order/feebizsysconf'
	
	import {fetchList as fetchItemList, addObj as addItemObj, putObj as putItemObj, delObj as delItemObj, putRemake} from '@/api/base/bizsyssecretkeyconf'
	import {tableOption as tableItemOption} from '@/const/crud/base/bizsyssecretkeyconf'
	//字典
    import{remote as getDict} from '@/api/admin/dict'
  import {checkRouteName} from "@/api/account/vaccountrouteinfo";
	export default {
		name: 'bizsysinfo',
		data() {
			return {
				// permissionList:{},//avue 权限
				optionsSign:[],//elementui 签名方式
				optionsStatus:[],//elementui 密钥状态 暂时不用了
				searchForm: {},
				tableData: [], //avue 显示的数据
				page: {
					total: 0, // 总页数
					currentPage: 1, // 当前页数
					pageSize: 20 // 每页显示多少条
				},
				tableLoading: false,
				tableOption: tableOption,
				//在element ui 中改变边距
				selfstyle:{
					paddingLeft: "10px",
					paddingRight: "10px"
				},
				//路由规则
				form: {
					bizSysId: undefined,
					
				},
				tableItemOption: tableItemOption,
				dialogFormVisible: false,
				dialogUpdateTitle:'密钥信息详情',
				signData:"密钥数据",
				tempForm1: {
					bizSysId:'',
					name:'111',
					signType:'',
					ourPriKey:'',
					ourPubKey:'',
					bizPriKey:'',
					bizPubKey:'',
					encryKey:'', //密钥
					bizPriKeyDown:'',
					bizPubKeyDown:'',
					encryKeyDown:'',
					status:'',
					description:''
				},
				bizSysName:'',
				updaterRules:{
					
				},
				dialogUpdateFormVisible:false,
				disabled:true,
				footerdisplay:false,
        //手续费相关
        tatableFeeOptionSys:tatableFeeOptionSys,
        dialogVisibleFee:false,
        table_Loading:false,
        feeData:{bizSysId:''},
        feeFlag:'add',
        feeTableData:[],
        feePage: {
          total: 0, // 总页数
          currentPage: 1, // 当前页数
          pageSize: 20 // 每页显示多少条
        },
        bizSysId:'',
        bizSysIid:''
				
			}
		},
		mounted(){
			
		},
		computed: {
			...mapGetters(['permissions']),
			permissionList() {
				return {
					addBtn: this.vaildData(this.permissions.base_bizsysinfo_add, false),
					delBtn: this.vaildData(this.permissions.base_bizsysinfo_del, false),
					editBtn: this.vaildData(this.permissions.base_bizsysinfo_edit, false)
				};
			}
		},
		methods: {
			 change:function(row){
				 putStatus(row).then(data => {
					this.$message.success('状态更改成功')
					done()
					//重新赋值
					this.getList(this.page)
				}).catch(() => {
					//重新加载
					loading();
				});
			},
			updateKey:function(tempData1) {
					// 确认重新生成密钥
					
					this.$confirm('是否确认重新生成密钥', '提示', {
						confirmButtonText: '确定',
						cancelButtonText: '取消',
						type: 'warning'
					}).then(function() {
						return putRemake(tempData1)
					}).then(data => {
						this.$message.success('密钥生成成功')
						// this.getList(this.page)
						//重新赋值
						this.getItemList(tempData1.bizSysId)
						//重新加载
						loading();
					})
			},

			getList(page, params) {

				//筛选空格 处理的话，只需要在每个请求的地方复制一下
				params=this.$dealUntils.dealParams(params);//处理参数
				
				this.tableLoading = true
        this.table_Loading=true
				fetchList(Object.assign({
					current: page.currentPage,
					size: page.pageSize
				}, params, this.searchForm)).then(response => {
					this.tableData = response.data.data.records
					this.page.total = response.data.data.total
					this.tableLoading = false
          this.table_Loading=false
				}).catch(() => {
					this.tableLoading = false
          this.table_Loading=false
				})
			},
			rowDel: function(row, index) {
				this.$confirm('是否确认删除业务系统名称为' + row.name, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(function() {
					return delObj(row.id)
				}).then(data => {
					this.$message.success('删除成功')
					this.getList(this.page)
				})
			},
			handleUpdate: function(row, index, done, loading) {
				
				row=this.$dealUntils.dealParams(row);//处理参数
				putObj(row).then(data => {
					this.$message.success('修改成功')
					done()
					this.getList(this.page)
				}).catch(() => {
					loading();
				});
			},
			handleSave: function(row, done, loading) {
				row=this.$dealUntils.dealParams(row);//处理参数
				addObj(row).then(data => {
					this.$message.success('添加成功')
					done()
					this.getList(this.page)
				}).catch(() => {
					loading();
				});
			},
			sizeChange(pageSize) {
				this.page.pageSize = pageSize
			},
			currentChange(current) {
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
				show()
			},
			
			/* 签名方式和密钥状态 */
			handleItem1(row,obj2){

				this.disabled = true
				this.bizSysName = row.name
			/* 	document.getElementById("footer").style.display="none"; */
				this.dialogUpdateFormVisible =true
				this.bizSysId = row.bizSysId
				this.getDictSignType()     //获取字典里的签名
				this.getDictStatusType()  //获取字典里的状态
				this.getItemList(row.bizSysId)
			},
			getDictSignType:function(){
				getDict("sign_type").then(data=>{
					this.optionsSign= data.data.data  //elementui 签名方式
				})
			},
			getDictStatusType:function() {
				getDict("secret_status").then(data=>{
					this.optionsStatus= data.data.data
				})
			},
			//下载
			sequenceDownload() {
			   let signStr = "";
				if("C" === this.tempForm1.signType){
					signStr = "密钥："+this.tempForm1.encryKey
				}else{
					signStr = "平台公钥："+this.tempForm1.ourPubKey+"\n"+"业务公钥："+this.tempForm1.bizPubKeyDown+"\n"+"业务私钥："+this.tempForm1.bizPriKeyDown
				}
				//windows下是\n，linux下是\r\n
				const element = document.createElement('a')
				element.setAttribute('href', 'data:text/plain;charset=utf-8,' + encodeURIComponent(signStr))
				element.setAttribute('download', this.bizSysName +"_"+ this.signData)
				element.style.display = 'none'
				element.click()
				
			  },
			
			//提交和取消
			/* updateFile() {
				this.disabled = false
				document.getElementById("footer").style.display="";
				this.dialogUpdateTitle = '密钥数据修改'
			},
			countermand() {
				this.disabled = true
				document.getElementById("footer").style.display="none";
				this.dialogUpdateTitle = '密钥信息详情'
			}, */
			
			
			getItemList(bizSysID) {
        // bizSysId: this.bizSysId
				fetchItemList(Object.assign({
					bizSysId:bizSysID
				})).then(response => {
				  if(response.data.data==null){
				    this.tempForm1={bizSysId:bizSysID,
              name:'111',
              signType:'B',
              ourPriKey:'',
              ourPubKey:'',
              bizPriKey:'',
              bizPubKey:'',
              encryKey:'', //密钥
              bizPriKeyDown:'',
              bizPubKeyDown:'',
              encryKeyDown:'',
              status:'',
              description:''}
          }else{
            this.tempForm1 = response.data.data
            //密钥隐藏 并 备份下载的内容
            this.tempForm1.bizPriKeyDown = this.tempForm1.bizPriKey
            this.tempForm1.bizPubKeyDown = this.tempForm1.bizPubKey
            //this.tempForm1.encryKeyDown = this.tempForm1.encryKey //密钥
            if (this.tempForm1.signType == "C") {

              this.tempForm1.encryKey = this.tempForm1.encryKey.substr(0, 4) + "***"+this.tempForm1.encryKey.substr(-4, 4)
            } else {

              this.tempForm1.bizPubKey = this.tempForm1.bizPubKey.substr(0, 4) + "***" + this.tempForm1.bizPubKey.substr(-4, 4)

              this.tempForm1.bizPriKey = this.tempForm1.bizPriKey.substr(0, 4) + "***" + this.tempForm1.bizPriKey.substr(-4, 4)
            }
          }

				})
			},
			itemSizeChange(pageSize) {
				
				this.getDictItemList()
			},
			itemCurrentChange(current) {
				
				this.getDictItemList()
			},
			handleBeforeOpen(done) {
				this.form.bizSysId = this.bizSysId
				this.form.routeId = this.routeId
				done()
			},
			handleItemUpdate: function(type, row, index) {
				putItemObj(row).then(() => {
					this.$message.success('修改成功')
					this.getItemList(row.bizSysId)
					done()
				})
			},
      handleClose(done) {
        this.tempForm1={bizSysId:'',
          name:'',
          signType:'',
          ourPriKey:'',
          ourPubKey:'',
          bizPriKey:'',
          bizPubKey:'',
          encryKey:'', //密钥
          bizPriKeyDown:'',
          bizPubKeyDown:'',
          encryKeyDown:'',
          status:'',
          description:''}
      },


      //手续费配置相关
      ratePeizhi(row){
        // getFee(row.bizSysId).then(data => {
        //   if(data.data.data!=null) {
        //     this.feeData=data.data.data
        //     this.feeFlag="edit"
        //
        //   }else {
        //     this.feeData={bizSysId:row.bizSysId,type:'A'}
        //     this.feeFlag="add"
        //   }
        // }).catch(() => {
        //   // loading();
        // });
			  this.dialogVisibleFee=true
        this.getFeeList(row)
        this.bizSysIid=row.bizSysId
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
        // this.feeData={type:'',bizSysId:'',formula:'',rate:'',metadata:'',status:'',crt_time:'',id:''}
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
        this.feeData.bizSysId = this.bizSysIid
        window.boxType = type
        let feeType =this.findObject(this.tatableFeeOptionSys.column,'feeType')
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
            }
            ,{validator: this.validateFee, trigger: 'blur'}],
        })
        show()
      },
      handleFeeSave: function (row, done) {
			  console.log(row)
        saveFee(this.feeData).then(data => {
          this.$message.success('新增成功')
          this.getFeeList(row)
          // this.dialogVisibleFee=false
          done()
        })
      },
      handleFeeUpdate: function (row, index, done) {

        putFee(this.feeData).then(data => {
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
          return delFee(row.id)
        }).then(() => {
          this.getFeeList(row)
          this.$message.success('删除成功')
        }).catch(function () {
        })
      },
      getFeeList(row) {
        fetchListFee(Object.assign({
          current: this.feePage.currentPage,
          size: this.feePage.pageSize
        }, {
          bizSysId: row.bizSysId
        })).then(response => {
          this.feeTableData = response.data.data.records
          this.feePage.total = response.data.data.total
        })
      },
      validateFee(rule, value, callback) {
        if (window.boxType === 'edit') callback()
        if(this.feeData.bizSysId!=''&&this.feeData.type!=''){
          checkFee(Object.assign({
            bizSysId: this.feeData.bizSysId,
            type:this.feeData.type,
            feeType:value
          })).then(response => {
            const result = response.data.data
            console.log(result)
            if (result) {
              callback(new Error('该类型手续费配置已经存在！'))
            } else {
              callback()
            }
          })
        }else{
          callback(new Error('请填写前面的选项！'))
        }
      }



			
			
		}
	}
</script>
<style>
	/* 弹框按钮边距 */
	 .el-dialog__body{
		padding: 20px 20px 5px 10px !important;
		
	}
	.el-dialog__header{
		border-bottom: 1px solid #f0f0f0;
	}
	.el-size{
		padding-left: 10px;
		    padding-right: 10px;
	}
	/*
	.el-select{
		width: 100%;
	}
	 .dialog-footer{
		display: none;
	} 
	.operating-floor{
		margin-left: 10px
	} */
</style>
