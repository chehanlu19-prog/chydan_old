<template>
  <div class="calendar-day">
    <div class="calendar-box" v-loading="loading">
      <el-calendar class="calendar" v-model="selectedDate">
        <template
          slot="dateCell"
          slot-scope="{data}">
          <div :class=" {'is-selected' : data.isSelected, 'is-disabled': computeMoreThanToday(data)}">
            {{ data.day.split('-').slice(2).join('-') }}
            <div v-if="loading===false">
              <el-button v-if="dataListObj[data.day.replace(/-/g,'')]&&dataListObj[data.day.replace(/-/g,'')].billFlag==='01'" type="text" @click="handleDownload(dataListObj[data.day.replace(/-/g,'')])">下载</el-button>
              <span v-else class="no-bill">{{getBillStatus(data)}}</span>
            </div>
          </div>
        </template>
      </el-calendar>
    </div>
  </div>
</template>

<script>
import {fetchList} from '@/api/recon/recondownload'
import { dateFormat } from '@/filters/index'
export default {
  data(){
    return {
      selectedDate:'',
      searchForm:{
        fileType:'01',
        billStartDate:'',
        billEndDate:'',
        queryFlag: '01',
        page:{
          size:31,
          current:1
        }
      },
      dataListObj:{}, // {'20220301':{}}
      dataList:[],
      loading: false,
      tempUrl:'/recon/reconciliation/merchantCheckAcctFile/downLoad'
    }
  },
  watch:{
    selectedDate:{
      handler(newVal,oldVal){
        let newTime = newVal?newVal.getFullYear()+''+newVal.getMonth():''
        let oldTime = oldVal?oldVal.getFullYear()+''+oldVal.getMonth():''
        if(newTime!==oldTime){
          this.$emit('changeSelectedDate',newVal)
          this.getList()
        }
      }
    }
  },
  created(){
    this.selectedDate = new Date()
  },
  methods:{
    getBillStatus(data) {
      if(this.dataListObj[data.day.replace(/-/g,'')] && !this.computeMoreThanToday(data)) {
        return this.dataListObj[data.day.replace(/-/g,'')].billFlag==='02'?'未生成':'无收支'
      }else{
        return ''
      }
    },
    computeMoreThanToday(val){
      const today = dateFormat(new Date())
      return new Date(val.day).getTime()>=new Date(today.substr(0,10)).getTime()
    },
    // 计算查询时间
    getBillDate(){
      if(this.selectedDate){
        let y = this.selectedDate.getFullYear()
        let m = this.selectedDate.getMonth()+1
        let nextM = m+1
        nextM = nextM>9?nextM:('0'+nextM)
        m = m>9?m:('0'+m)
        this.searchForm.billStartDate = `${y}${m}01`
        this.searchForm.billEndDate = `${y}${nextM}01`
      }else{
        this.searchForm.billStartDate = ''
        this.searchForm.billEndDate = ''
      }
    },
    // 查询列表
    getList() {
      this.loading = true
      this.getBillDate()
      fetchList(this.searchForm).then(response => {
        this.dataList = response.data.data.records
        this.dataList.forEach(item=>{
          this.dataListObj[item.billDate] = item
        })
        console.log(this.dataListObj)
        this.loading = false
      }).catch(() => {
        this.loading=false
      })
    },
    handleDownload(row) {
      this.downBlobFile(this.tempUrl+'/'+row.billFileName, {}, row.billFileName);
    }
  }
}
</script>

<style lang="scss" scoped>
.calendar-box{
  display: flex;
  justify-content: center;
  .calendar{
    width: 700px;
  }
  .no-bill{
    font-size: 12px;
    color: #C0C4CC;
  }
  .is-disabled{
    color: #C0C4CC;
  }
}
</style>