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
                       @add-before="addBefore"
            v-model="form">
				<template slot-scope="scope" slot="paramsForm">
				  <div>
				   <vue-json-editor v-model="json" :show-btns="false" />
				  </div>
				</template>

            </avue-crud>

        </basic-container>
	</div>
</template>
<script>
    import {fetchList, getObj, addObj, putObj, delObj,getParams,check,checkGateChnName} from '@/api/base/bizsysmchchannelconf'
    import {tableOption} from '@/const/crud/base/bizsysmchchannelconf'
    import {mapGetters} from 'vuex'

    import vueJsonEditor from "vue-json-editor";
    import {checkRouteName} from "@/api/account/vaccountrouteinfo";

    export default {
        name: 'bizsysmchchannelconf',
	  components:{
		 vueJsonEditor
	  },
        data() {
            return {
                searchForm: {},
                 form:{
					  text:'',params:'',gateChnName:"",id:""
					},

                json: null,
                tableData: [],
                formData:{gateChnId:'',params:''},
                page: {
                    total: 0, // 总页数
                    currentPage: 1, // 当前页数
                    pageSize: 20 // 每页显示多少条
                },
                tableLoading: false,
                tableOption: tableOption
            }
        },
        computed: {
            ...mapGetters(['permissions']),
            permissionList() {
                return {
                    addBtn: this.vaildData(this.permissions.base_bizsysmchchannelconf_add, false),
                    delBtn: this.vaildData(this.permissions.base_bizsysmchchannelconf_del, false),
                    editBtn: this.vaildData(this.permissions.base_bizsysmchchannelconf_edit, false)
                };
            }
        },
      watch:{
        'form.gateChnId':{// form是表单或者表格绑定的数据集，v-model='form'
          handler(val){
            let mchId =this.findObject(this.tableOption.column,'mchId')
            let appId =this.findObject(this.tableOption.column,'appId')
            if(val=="WECHATPAY"){
              appId.rules=[
                {
                  required:true,
                  message:"请填写appid",
                },{
                  validator: this.validateAccountRouteId,
                  trigger: 'blur'}
              ];
              mchId.rules=[
                {
                  required:true,
                  message:"请填写商户号",
                },{
                  validator: this.validateAccountRouteId,
                  trigger: 'blur'}
              ];
              mchId.display=true;
            }else if(val=="ALIPAY"){
              appId.rules=[
                {
                  required:true,
                  message:"请填写appid",
                },{
                  validator: this.validateAccountRouteId,
                  trigger: 'blur'}
              ];
              mchId.rules=[];
              mchId.display=false;
            }else{
              appId.rules=[
                {
                  required:true,
                  message:"请填写appid",
                },{
                  validator: this.validateAccountRouteId,
                  trigger: 'blur'}
              ];
              mchId.rules=[
                {
                  required:true,
                  message:"请填写商户号",
                },{
                  validator: this.validateAccountRouteId,
                  trigger: 'blur'}
              ];
              mchId.display=true;
            }
            // this.getList(this.page,this.params)
            if (window.boxType === 'add') {
              this.form.params=null
              this.json={}
              getParams(val).then(response => {
                const result = response.data.data;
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
              });
            }
            else if(window.boxType === 'edit'||window.boxType==='view'){
              //参数域
              if(this.form.params!=null){
                const result = JSON.parse(this.form.params);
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
            }

          },immediate:false
        }
      },
        methods: {
          addBefore () {
            this.$Log.primary("sss")
          },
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
              check(Object.assign(row)).then(dataCheck => {
                console.log(dataCheck)
                if(dataCheck.data.data>0){
                  this.$message.error('添加失败！已存在该配置')
                  // done()
                  loading();
                }else {
                  row.params=JSON.stringify(this.json)
                  addObj(row).then(data => {
                    this.$message.success('添加成功')
                    done()
                    this.getList(this.page)
                  }).catch(() => {
                    loading();
                  });
                }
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
            let gateChnName =this.findObject(this.tableOption.column,'gateChnName')
            gateChnName.rules = [{
              required: true,
              message: '请输入支付渠道名称',
              trigger: 'change'
            }
              // ,{validator: this.validateGateChnName, trigger: 'blur'}
            ];
            show()
          },
         handleClose(done) {
           this.tableOption.detail=false
           done()

          },
          //查看
          handleItem(row,index){
			      tableOption.detail=true
            this.dialogViewVisible = true
            const result = row.params;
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
            row.params = result;
            this.form=row
          },
          //编辑
          handleItem1(row){
            this.dialogVisible = true
          },
          validateAccountRouteId(rule, value, callback)  {
            var reg = /^\w+$/;
            var pattern = new RegExp(reg);
            if (pattern.test(value)) {
              if(value.length>32){
                callback(new Error("长度不能超过32位！"));
              }else {
                callback();
              }
            } else {
              callback(new Error("只能输入数字、字母和下划线！"));
            }
          },
          validateGateChnName(rule, value, callback) {
            // let acount = /^[\u4E00-\u9FA5A-Za-z0-9_]+$/
            // if (value && (!(acount).test(value))) {
            //   callback(new Error('请输入中文、英文、数字包括下划线'))
            // } else {
              if(value.length>32){
                callback(new Error("长度不能超过32位！"));
              }else {
                var data = {
                  gateChnName: value,
                  id: this.form.id,
                  bizSysId: this.form.bizSysId,
                  gateChnId: this.form.gateChnId
                }
                checkGateChnName(data).then(response =>{
                  // if (window.boxType === 'edit') callback()
                  const result = response.data.data
                  if (result) {
                    callback(new Error('该支付渠道名称已经存在！'))
                  } else {
                    callback()
                  }
                })
              }
           // }
          }
        }
    }
</script>
