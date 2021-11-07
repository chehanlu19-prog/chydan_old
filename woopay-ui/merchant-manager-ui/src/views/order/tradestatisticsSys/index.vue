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
                       :search.sync="searchForm"
                       @on-load="getList"
                       @search-change="searchChange"
                       @refresh-change="refreshChange"
                       @size-change="sizeChange"
                       @current-change="currentChange"
                       @row-update="handleUpdate"
                       @row-save="handleSave"
                       @row-del="rowDel"
                       v-model="searchForm">
<!--              <template slot-scope="{disabled,size}" slot="tradeDateSearch">-->
<!--                <el-date-picker-->
<!--                    ref="refDatePicker"-->
<!--                    v-model="searchForm.tradeDate"-->
<!--                    :type="dateType"-->
<!--                    style="width:100px"-->
<!--                    placeholder="请选择"-->
<!--                    :picker-options="pickerOptions"-->
<!--                    @change="dateChange"-->
<!--                />-->
<!--              </template>-->
            </avue-crud>
        </basic-container>
    </div>
</template>

<script>
    import {fetchList, getObj, addObj, putObj, delObj} from '@/api/order/tradestatistics'
    import {tableOption} from '@/const/crud/order/tradestatisticsSys'
    import {mapGetters} from 'vuex'
    import {dateFormat} from '@/util/date'
    export default {
        props: {
          mulDateType: {
            type: String,
            default: ''
          },
          config: {
            type: Object,
            default: () => {}
          }
        },
        name: 'tradestatistics',
        data() {
          const clickFuncGenerator = (picker, type, text) => {
            this.dateType = type
            picker.$emit('pick', new Date())
            setTimeout(() => {
              // this.$refs.refDatePicker.focus()
              this.active(text)
            }, 200)
          }

            return {
                searchForm: {flag:'1'},
                tableData: [],
                page: {
                    total: 0, // 总页数
                    currentPage: 1, // 当前页数
                    pageSize: 20 // 每页显示多少条
                },
                tableLoading: false,
                tableOption: tableOption,
              flag:''
              // dateType: 'date',
              // startTime: '',
              // endTime: '',
              // datePickerTime: '', // 控件日期
              // myInput: '', // 输入框日期
              // pickerOptions: {
              //   firstDayOfWeek: 1,
              //   shortcuts: [{
              //     text: '日',
              //     onClick: picker => clickFuncGenerator(picker, 'daterange', '日')
              //   },  {
              //     text: '月',
              //     onClick: picker => clickFuncGenerator(picker, 'month', '月')
              //   }, {
              //     text: '年',
              //     onClick: picker => clickFuncGenerator(picker, 'yearrange', '年') }]
              // }
            }
        },
        computed: {
            ...mapGetters(['permissions']),
            permissionList() {
                return {
                    addBtn: this.vaildData(this.permissions.order_tradestatistics_add, false),
                    delBtn: this.vaildData(this.permissions.order_tradestatistics_del, false),
                    editBtn: this.vaildData(this.permissions.order_tradestatistics_edit, false)
                };
            }
        },
      // watch:{
      //   'searchForm.flag':{
      //     handler(value){
      //       let tableOption1=this.tableOption
      //
      //       var bizSysId =this.findObject(tableOption1.column,'bizSysId')
      //       var merchantId =this.findObject(tableOption1.column,'merchantId')
      //         if(value==1){
      //           bizSysId.hide=false;
      //           merchantId.hide=true
      //           this.tableOption=tableOption1
      //         }else{
      //           bizSysId.hide=true
      //           merchantId.hide=false
      //           this.tableOption=tableOption1
      //         }
      //         // this.getList(this.pag)
      //       console.log(this.tableOption)
      //     },
      //     immediate: true
      //   }},
      // mounted() {
      //   this.dateType = this.mulDateType || 'date'
      //   this.startTime = this.startTime
      //   this.endTime = this.endTime
      //   this.myInput = '' // 取消输入框回显
      // },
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


          // 激活组件左边快捷选项的状态
          // active(str) { // 传入中文或英文都可以
          //   const map = { date: '日', month: '月', quarter: '季', year: '年' }
          //   const zh = map[str] || str
          //   const doms = document.getElementsByClassName('el-picker-panel__shortcut')
          //   Array.from(doms).forEach(dom => {
          //     if (dom.innerText === zh) { // dom的innerText是中文
          //       dom.classList.add('date-picker-selected-shortcut')
          //     }
          //   })
          // },
          // // 时间控件的change事件
          // dateChange(val) {
          //
          //   const dateObj = new Date(val)
          //   const today = {
          //     year: new Date().getFullYear(),
          //     month: new Date().getMonth() + 1,
          //     date: new Date().getDate()
          //   }
          //   const todayTs = new Date(today.year + '-' + today.month + '-' + today.date).getTime()
          //   // const yesterday = dateFormat(new Date().getTime() - 24 * 60 * 60 * 1000,'YYYY-MM-DD')
          //   var day1 = new Date();
          //   day1.setTime(day1.getTime()-24*60*60*1000);
          //   const yesterday = day1.getFullYear()+"-" + (day1.getMonth()+1) + "-" + day1.getDate()
          //   // 传入一个日期对象，返回该日期对象当月的总天数。  如：getLastDay(new Date('2020-11-02'))  =>  31
          //   const getLastDay = (date) => {
          //     const dateObj = new Date(date)
          //     const month = dateObj.getMonth()
          //     const year = dateObj.getFullYear()
          //     const lastDay = new Date(new Date(year, month + 1, 1).getTime() - 1000 * 60 * 60 * 24)
          //     return lastDay.getDate()
          //   }
          //   if (this.dateType === 'date') {
          //     this.startTime = dateFormat(dateObj,'YYYY-MM-DD') === dateFormat(new Date(),'YYYY-MM-DD') ? yesterday : dateFormat(dateObj,'YYYY-MM-DD')
          //     this.endTime = this.startTime
          //     this.myInput = this.endTime
          //   } else if (this.dateType === 'month') {
          //     this.startTime = dateFormat(dateObj,'YYYY-MM') + '-01'
          //     const shortTime = dateFormat(dateObj,'YYYY-MM') + '-' + getLastDay(dateObj)
          //     this.endTime = todayTs < new Date(shortTime).getTime() ? yesterday : shortTime
          //     this.myInput = this.startTime + ' ~ ' + this.endTime
          //   // } else if (this.dateType === 'quarter') {
          //   //   const month = dateObj.getMonth()
          //   //   const year = dateObj.getFullYear()
          //   //   const startMonth = (month / 3) * 3 // 该季度的第一个月
          //   //   const endMonth = startMonth + 2 // 该季度的最后一个月
          //   //
          //   //   const firstDay = new Date(year, startMonth, 1)
          //   //   const lastDay = new Date(new Date(year, endMonth + 1, 1).getTime() - 1000 * 60 * 60 * 24)
          //   //   this.startTime = dateFormat(firstDay,'YYYY-MM-DD')
          //   //   const shortTime = dateFormat(lastDay,'YYYY-MM-DD')
          //   //   this.endTime = todayTs < new Date(shortTime).getTime() ? yesterday : shortTime
          //   //   this.myInput = this.startTime + ' ~ ' + this.endTime
          //   } else if (this.dateType === 'year') {
          //     this.startTime = dateObj.getFullYear() + '-01-01'
          //     const shortTime = dateObj.getFullYear() + '-12-31'
          //     this.endTime = todayTs < new Date(shortTime).getTime() ? yesterday : shortTime
          //     this.myInput = this.startTime + ' ~ ' + this.endTime
          //   }
          //   this.datePickerTime = this.endTime
          //   this.$emit('handleMuldate', { mulDateType: this.dateType, startTime: this.startTime, endTime: this.endTime })
          // },
          // // 假input框获取焦点时让原始日期组件获取焦点
          // // onInputFocus() {
          // //   this.$refs.refDatePicker.focus()
          // //   this.$nextTick(() => {
          // //     this.active(this.dateType)
          // //   })
          // // }
          // doSomething(val) {
          //   console.log(val)
          // }

        }
    }
</script>
