<template>
  <el-dialog
    :visible.sync="dialogVisible"
    title="营销流水查询"
    width="90%"
    @close="dialogVisible=false">
    <avue-crud
      ref="crudItem"
      :page.sync="itemPage"
      :data="tableItemData"
      :option="tableItemOption"
      @size-change="itemSizeChange"
      @current-change="itemCurrentChange"
    />
  </el-dialog>
</template>

<script>
  import {
    fetchList
  } from "@/api/order/orderlogadjust";
  import {tableOption} from '@/const/crud/order/orderlogadjust'
    export default {
        name: "adjust",
      data() {
        return {
          dialogVisible: false,
          tableItemData: [],
          itemPage: {
            total: 0, // 总页数
            currentPage: 1, // 当前页数
            pageSize: 20 // 每页显示多少条
          },
          tableItemOption: tableOption
        };
      },
      methods:{
        init(row){
          this.dialogVisible = true
          fetchList({
            current: this.itemPage.currentPage,
            size: this.itemPage.pageSize,
            orderId:row.orderId
          }).then(response => {
            this.tableItemData = response.data.data.list
            this.itemPage.total = response.data.data.num
          })
        },
        itemSizeChange(pageSize) {
          this.itemPage.pageSize = pageSize
          this.init()
        },
        itemCurrentChange(current) {
          this.itemPage.currentPage = current
          this.init()
        },
      }
    }
</script>

<style scoped>

</style>
