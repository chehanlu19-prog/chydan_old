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
			<avue-crud ref="crud"
			 @expand-change="expandChanges" 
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
			 @row-save="handleSave">
				<template slot-scope="scope" slot="menu">
					<el-button type="text" size="small" icon="el-icon-menu" @click="handleItem(scope.row,scope.index)">
						详情
					</el-button>
				</template>
				<template slot="expand" slot-scope="scope">
					<avue-crud ref="crud" 
						v-model="showBorder" 
						:page.sync="page" 
						:data="sonTableData"
						:permission="permissionList" 
						:table-loading="tableLoading" 
						:option="tableOptionSon"
						@search-change="searchChange" 
						@refresh-change="refreshChange"
						@size-change="sizeChange" 
						@current-change="currentChange" 
						@row-update="handleUpdate"
						@row-save="handleSave">
					</avue-crud>
				</template>
			</avue-crud>
		</basic-container>

		<el-dialog :visible.sync="dialogFormVisible" width="60%" @close="handleClose" type="border-card"
			class="execution-title">
			<template>
				<i class="el-icon-close" style="position: absolute; top: 20px; right: 20px;" @click="diologClose"></i>
				<el-tabs class="title-s" v-model="activeName" @tab-click="handleClick" @tab-remove="removeTab"
					type="card">
					<el-tab-pane label="订单详情" name="1" :key="'1'">
						<avue-form ref="form" v-model="formData" :table-loading="tableLoading"
							:option="tableOptionForm">
						</avue-form>
					</el-tab-pane>
					<el-tab-pane label="商户列表" name="2" :key="'2'">
						<avue-crud ref="crud" 
							:page.sync="page" 
							:data="tableDataMch" 
							:permission="permissionList"
							:table-loading="tableLoading" 
							:option="tableOptionSonMch" 
							@on-load="getList"
							@search-change="searchChange" 
							@refresh-change="refreshChange" 
							@size-change="sizeChange"
							@current-change="currentChange" 
							@row-update="handleUpdate" 
							@row-save="handleSave"
							style="min-height: 70vh;">
							<template slot-scope="scope" slot="menu">
								<el-button type="text" @click="handleItem1(scope.row)">详情
								</el-button>
								<el-button type="text" 
									size="small" icon="el-icon-menu"   
									v-if="permissions.order_refordlog_refund"
									@click="rowDel(scope.row,scope.index)">订单退款
								</el-button>
<!--                <el-dropdown-item-->
<!--                    v-if="permissions.act_leavebill_edit"-->
<!--                    divided-->
<!--                    @click.native="handleEdit(scope.row,scope.index)">编辑-->
<!--                </el-dropdown-item>-->
							</template>
						</avue-crud>
					</el-tab-pane>
				</el-tabs>
			</template>
			<el-dialog title="商户详情" :visible.sync="dialogVisible" width="50%" center append-to-body>

				<avue-form ref="form" v-model="chnPayLogData" :table-loading="tableLoading"
					:option="tableOptionChnDetail">
				</avue-form>
				<template #footer>
					<span class="dialog-footer">
						<!--				      <el-button @click="dialogVisible = false">取 消</el-button>-->
						<el-button type="primary" @click="dialogVisible = false">确 定</el-button>
					</span>
				</template>
			</el-dialog>
		</el-dialog>
    <!--退款界面-->
    <el-dialog :title="refundTitle" :visible.sync="refundFormVisible"  width="50%" @close="handleClose1">
      <el-form
          ref="tempData1"
          :model="refundForm"
          label-position="right"
          label-width="100px"

      > <!-- style="width:90%; margin:20px 20px 5px 10px;" -->
        <el-row >
          <el-col :span='12' :style="selfstyle">
            <el-form-item label="商户单流水" prop="mchOrdId" >
              <el-input v-model="refundForm.mchOrdId" disabled />
            </el-form-item>
          </el-col>
          <el-col :span='12' :style="selfstyle" hidden>
            <el-form-item label="商户支付流水" prop="mchPayOrdId">
              <el-input v-model="refundForm.mchPayOrdId" disabled  />
            </el-form-item>
          </el-col>
          <el-col :span='12' :style="selfstyle" hidden>
            <el-form-item label="请求退款单" prop="reqRefOrdId" >
              <el-input v-model="refundForm.reqRefOrdId" disabled  />
            </el-form-item>
          </el-col>

          <el-col :span='12'  :style="selfstyle">
            <el-form-item label="退款金额" prop="refAmt">
              <el-input v-model="refundForm.refAmt"  />
            </el-form-item>
          </el-col>
          <el-col :style="selfstyle" :span='12' >
            <el-form-item label="原因" prop="reason" >
              <el-input v-model="refundForm.reason" />
            </el-form-item>
          </el-col>
          <el-col :style="selfstyle" :span='12'>
            <el-form-item label="" prop="sellerId" >
              <el-input v-model="refundForm.sellerId" disabled  hidden/>
            </el-form-item>
          </el-col>
          <el-col :style="selfstyle" :span='12'>
            <el-form-item label="" prop="operator" >
              <el-input v-model="refundForm.operator" disabled  hidden/>
            </el-form-item>
          </el-col>
          <el-col :style="selfstyle" :span='12'>
            <el-form-item label="" prop="oAmt" >
              <el-input v-model="refundForm.oAmt" disabled  hidden/>
            </el-form-item>
          </el-col>
          <el-col :style="selfstyle" :span='12'>
            <el-form-item label="" prop="rAmt" >
              <el-input v-model="refundForm.rAmt" disabled  hidden/>
            </el-form-item>
          </el-col>

        </el-row>

      </el-form>
      <div slot="footer" class="dialog-footer" id="footer" >
        <el-button type="primary" @click="refundClick(refundForm)">退款</el-button>
      </div>
    </el-dialog>
	</div>
</template>

<script>
	import {
		fetchList,
		getObj,
		addObj,
		putObj,
		delObj,
		refundOrd,
    refundOrdOA,
    checkTask
	} from '@/api/order/ordlog'
	import {
		getListByOrdId as fetchListSon
	} from '@/api/order/mchordlog'
	import {
		ListTab as fetchListSonMch,
		ListTabDetaik
	} from '@/api/order/mchordonlinepaylog'
	import {
		tableOption
	} from '@/const/crud/order/ordlog'
	import {
		tableOption as tableOptionForm
	} from '@/const/crud/order/ordlog'
	import {
		tableOption as tableOptionSon
	} from '@/const/crud/order/mchordlog'
	import {
		tableOption as tableOptionSonMch
	} from '@/const/crud/order/mchordonlinepaylog'
	import {
		tableOption as tableOptionChnDetail
	} from '@/const/crud/order/mchordonlinepaychnlog'

  import {
    mapGetters, mapState
  } from 'vuex'
  import {dateFormat} from '@/util/date'



	export default {
		name: 'ordlog',
		data() {
			return {
				searchForm: {},
				expendForm: {},
				formData: {},
				chnPayLogData: {},
				tableData: [],
        bizSysId:"",
				tableDataMch: [],
				sonTableData: [],
				page: {
					total: 0, // 总页数
					currentPage: 1, // 当前页数
					pageSize: 20 // 每页显示多少条
				},
        acctStatus:'',
        showBorder: true,
        tableLoading: false,
        tableOption: tableOption,
        tableOptionForm:{...tableOptionForm},//form表单详情页
        tableOptionSon:tableOptionSon,//展开狂 mchordlog
        tableOptionSonMch:tableOptionSonMch,
        tableOptionChnDetail:tableOptionChnDetail,  //商户子单详情
        //tab页相关
        dialogFormVisible: false,
        dialogVisible: false,
        editableTabsValue: '1',
        activeName: '1',//选项卡默认选项
        editableTabs: [],
        tabIndex: 2,
        isTip : true,
        formInline: {
          user: '',
          region: ''
        },
        selfstyle:{
          paddingLeft: "10px",
          paddingRight: "10px"
        },
        refundFormVisible:false,
        refundTitle:"订单退款",
        refundForm:{mchOrdId: "",
          refAmt:"",
          reason:'无原因',
          sellerId:"",
          mchPayOrdId:"",
          reqRefOrdId:"",
        rAmt:"",
        oAmt:""}

			}
		},
		computed: {
			...mapGetters(['permissions']),
      ...mapState({
        userInfo: (state) => state.user.userInfo,
      }),
			permissionList() {
				return {
					addBtn: this.vaildData(this.permissions.order_ordlog_add, false),
					delBtn: this.vaildData(this.permissions.order_ordlog_del, false),
					editBtn: this.vaildData(this.permissions.order_ordlog_edit, false),
          // refundClick:this.vaildData(this.permissions.order_refordlog_refund, false)
        };
			}
		},
		methods: {
			//弹窗商户详情列表
			getListMchDetail(row) {
				var data = {
					bizSysId: row.bizSysId,
					merchantId: row.merchantId,
					mchOrdId: row.mchOrdId,
          gateChnId:row.gateChnId
				}
				ListTabDetaik(Object.assign(data)).then(response => {
					this.tableLoading = false
					if (response.data.data == null) {
						// this.chnPayLogData={}
						this.chnPayLogData = {
              bankSeqId: "",
              bizSysId: "",
              channelFeeAmt: 0.00,
              chnReqPayOrdId: "",
              crtDate: "",
              crtTime: "",
              feeAmt: 0,
              gateBankId: "WECHATPAY_WEB",
              gateChnId: "WXPAY",
              id: "76072019619217409",
              mchActualAmt: 0.02,
              mchOrdId: "",
              mchPayOrdId: "",
              merchantId: "",
              ordAmt: 0.00,
              payEndTime: "",
              platFeeAmt: 0.00,
              remark: "",
              respCode: "",
              respMsg: "",
              txnStatus: "",
              updTime: "",

						}
					} else {
						this.chnPayLogData = response.data.data
					}
				}).catch(() => {
					// this.tableLoading=false
				})

			},
			getListSonMch(row) {
				var data = {
					bizSysId: row.bizSysId,
					masterOrdId: row.payOrdId
				}
				fetchListSonMch(Object.assign(data)).then(response => {
					this.tableLoading = false
					this.tableDataMch = response.data.data
				}).catch(() => {
					// this.tableLoading=false
				})

			},
			getListSon(row) {
				var data = {
					bizSysId: row.bizSysId,
					masterReqOrdId: row.reqOrdId
				}
				// this.tableLoading = true
				fetchListSon(Object.assign({
					current: this.page.currentPage,
					size: this.page.pageSize
				}, this.params, data)).then(response => {
				  console.log(response.data.data)
					this.sonTableData = response.data.data
					// this.page.total = response.data.data.total
					// this.tableLoading = false
				}).catch(() => {
					// this.tableLoading=false
				})
			},
			getList(page, params) {
				this.tableLoading = true
				fetchList(Object.assign({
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
      rowDel: function (row, index) {
			  console.log(row)
			  var refAmt=row.refAmt
        var data1 = {
          bizSysId: row.bizSysId,
          merchantId: row.merchantId,
          mchOrdId: row.mchOrdId,
          gateChnId: row.gateChnId
        }
        if(row.acctStatus=='S'&&(row.txnStatus=='P'||row.txnStatus=='S')){

        }else{
          this.$message.error("该笔订单交易未完成，无法退款，请稍后再试！")
          return;
        }
        // checkTask(row.mchOrdId).then(data => {
        //  if(data.data.data==true){
        //     this.$message.error("该笔订单退款正在审批，请稍后再试！")
        //     return;
        //  }else {
           ListTabDetaik(Object.assign(data1)).then(response => {
             this.tableLoading = false
             if (response.data.data == null) {

             } else {
               var object = (response.data.data)
               console.log(response.data.data)
               console.log(object.refAmt)
               var amt=object.ordAmt*1-refAmt*1
               console.log(amt)
               var idd=(Math.random().toString().substr(3,length) + Date.now()).toString(36);
               this.refundForm={
                 mchOrdId:object.mchOrdId,
                 refAmt:amt,
                 sellerId:object.merchantId,
                 operator:this.userInfo.userId,
                 mchPayOrdId:object.mchPayOrdId,
                 bizSysId:object.bizSysId,
                 type:"order", reason:'退款',
                 reqRefOrdId:idd,
               oAmt: object.ordAmt,
               rAmt:row.refAmt}
             }
           }).catch(() => {})

           this.refundFormVisible=true;

           // this.refundForm={
           //   ...this.refundForm,
           //   reqRefOrdId:idd,
           // }

         // }
        // }).catch(() => {
        //   // loading();
        // });

      },
			handleUpdate: function(row, index, done, loading) {
				putObj(row).then(data => {
					this.$message.success('修改成功')
					done()
					this.getList(this.page)
				}).catch(() => {
					loading();
				});
			},
			handleSave: function(row, done, loading) {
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
			handleItem1(row) {

				this.dialogVisible = true
				this.chnPayLogData = []
				this.getListMchDetail(row)
				this.$refs.form.init();
			},
			// methods: {
			expandChanges(row, expendList) {
				if (expendList.length) {
					this.tableOption.expandRowKeys = []
					if (row) {
						this.tableOption.expandRowKeys.push(row.id)
						this.getListSon(row) //这里可以调用接口数据渲染
					}
				} else {
					this.tableOption.expandRowKeys = []
				}
			},
			handleItem: function(row) {
			  this.acctStatus=row.acctStatus
				this.getItemList()
				this.getListSonMch(row)
				this.formData = row
				this.tableOptionForm.detail = true
			},
			getItemList() {
				this.dialogFormVisible = true

			},
			itemVisible: function() {
				this.dialogFormVisible = false
				this.itemPage.currentPage = 1
			},
			//////////////
			handleClose(done) {
				this.tableOptionForm.detail = false
				this.activeName = '1'
        this.acctStatus='',
				this.editableTabs = []
				// this.$confirm('确认关闭？')
				//   .then(_ => {
				//     done();
				//   })
				//   .catch(_ => {});
			},
      handleClose1(done){
        this.bizSysId="";
        this.refundForm={mchOrdId: "",
          refAmt:"",
          reason:'无原因',
          sellerId:"",
          mchPayOrdId:"",
          reqRefOrdId:"",
          operator:"",
        type:"order"}
      },
      refundClick(data1){
			  var amt=data1.oAmt-data1.rAmt
			  if(data1.refAmt>amt){
          this.$message.error("退款金额不允许大于待退金额，待退金额为"+amt+"元")
          return;
        }
			  console.log(data1)
        this.$confirm('是否退款', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(function () {
          // var formData={type:'order',bizContent:'',bizSysId:id,transCode:'0001',"version":"1.0","signType":"RSA2","reqDate":reqDate,"reqTime":reqTime,sign:"111"}
          // formData.bizContent=data1
          return refundOrdOA(data1)
        }).then(data => {
            if(data.data.data.code=='10000'){
              this.$message.success('订单退款成功')
              this.refundFormVisible=false
              this.getList(this.page)
            } else if(data.data.data.code=='1000'){
              this.$message.success('发起退款申请，等待审核！')
              this.getList(this.page)
              this.refundFormVisible=false;
            } else{
              this.$message.error(data.data.data.subMsg)
              this.refundFormVisible=false
              this.getList(this.page)
            }


        })
      },
			handleClick(tab, event) {
				console.log(this.tabIndex);
			},
			addTab(targetId, row) {
				var content = ' <el-table :data="sonTableData" border></el-table>';
				// let newTabName = ++this.tabIndex + '';
				// this.editableTabs.push({
				//   title: '商户详情',
				//   name: newTabName,
				//   content: `<div>abc</div>`
				// });
				// this.activeName = newTabName;

				let newTabId = ++this.tabIndex + '';
				this.editableTabs.push({
					title: '商户详情',
					id: newTabId,
					name: newTabId,
					componentData: row
				});
				this.isTip = false;
				this.editableTabsValue = newTabId;
			},
			removeTab(targetName) {
				let tabs = this.editableTabs;
				let activeName1 = this.activeName;
				if (activeName1 === targetName) {
					tabs.forEach((tab, index) => {
						if (tab.name === targetName) {
							let nextTab = tabs[index + 1] || tabs[index - 1];
							if (nextTab) {
								activeName1 = nextTab.name;
							}
						}
					});
				}

				this.activeName = activeName1;
				this.editableTabs = tabs.filter(tab => tab.name !== targetName);
			},
			onSubmit() {
				// console.log('submit!');
			},
			diologClose() {
				this.dialogFormVisible = false
			},

		}
	}
</script>
<style>
	.el-size {
		padding-left: 10px;
		padding-right: 10px;
	}

	.avue-crud__menu {
		min-height: 0 !important;
	}

	.execution-title .el-dialog__header {
		display: none;
	}

	.el-dialog__header {
		border-bottom: 1px solid #e8eaec;
	}

	.el-dialog__footer {
		border-top: 1px solid #e8eaec;
	}

	.title-s > .el-tabs__header{
		width: calc(100% - 14px);
	}
</style>
