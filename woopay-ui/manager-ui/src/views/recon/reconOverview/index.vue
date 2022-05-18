<template>
  <div class="recon-overview">
    <div class="overview-box">
      <div class="box-top">
        <div class="title">交易统计</div>
        <div class="search">
          交易日期：
          <el-date-picker
            v-model="billDate"
            type="date"
            @change="getStatisticsData"
            placeholder="选择日期">
          </el-date-picker>
        </div>
      </div>
      <div class="amount-list">
        <div class="amount-item">
          <div class="amount">
            <div class="label">商家实收金额</div>
            <div class="value" v-if="statisticsData.actualAmt">{{statisticsData.actualAmt | changePrice}}<span>元</span></div>
            <div v-else>-</div>
          </div>
          <div class="count">
            <div class="label">笔数</div>
            <div v-if="statisticsData.payCnt" class="value">{{statisticsData.payCnt||0}}<span>笔</span></div>
            <div v-else>-</div>
          </div>
        </div>
        <div class="amount-item">
          <div class="amount">
            <div class="label">实收净额</div>
            <div v-if="statisticsData.actualNetAmt" class="value">{{statisticsData.actualNetAmt | changePrice}}<span>元</span></div>
            <div v-else>-</div>
          </div>
          <!-- <div class="count">
            <div class="label">笔数</div>
            <div class="value">{{statisticsData.mActCnt||0}}笔</div>
          </div> -->
        </div>
        <div class="amount-item">
          <div class="amount">
            <div class="label">退款订单金额</div>
            <div v-if="statisticsData.refundAmt" class="value">{{statisticsData.refundAmt | changePrice}}<span>元</span></div>
            <div v-else>-</div>
          </div>
          <div class="count">
            <div class="label">笔数</div>
            <div v-if="statisticsData.refundCnt" class="value">{{statisticsData.refundCnt||0}}<span>笔</span></div>
            <div v-else>-</div>
          </div>
        </div>
        <div class="amount-item">
          <div class="amount">
            <div class="label">商家优惠金额</div>
            <div v-if="statisticsData.mktAmt" class="value">{{statisticsData.mktAmt | changePrice}}<span>元</span></div>
            <div v-else>-</div>
          </div>
          <!-- <div class="count">
            <div class="label">笔数</div>
            <div class="value">{{statisticsData.mktCnt||0}}笔</div>
          </div> -->
        </div>
      </div>
    </div>
    <div class="overview-box">
      <div class="box-top">
        <div class="title">交易金额趋势</div>
        <div class="search">
          交易日期：
          <el-date-picker
            v-model="billDateArr"
            @change="getTendencyData"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期">
          </el-date-picker>
        </div>
      </div>
      <div class="chart">
        <v-chart :options="chartOptions"/>
      </div>
    </div>
  </div>
</template>

<script>
import {fetchList} from '@/api/recon/reconOverview'
import {statistics} from '@/api/recon/reconOverview'
import {changePrice} from '@/filters/index'
import ECharts from 'vue-echarts'
import 'echarts/lib/chart/line'
import 'echarts/lib/component/legend'
import 'echarts/lib/component/tooltip'
import {dateFormat} from '@/util/date'
export default {
  components: {
    'v-chart': ECharts
  },
  data(){
    return {
      billDate:'',
      billDateArr:[],
      statisticsData:{},
      statisticsLoading:false,
      tendencyData:[],
      tendencyLoading:false,
      chartOptions:{
        tooltip: {
          trigger: 'axis'
        },
        legend: {
          right: 40,
          top:15,
          data: ['收款订单金额', '退款订单金额', '商家实收金额']
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '5%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          boundaryGap: false,
          data: []
        },
        yAxis: {
          type: 'value'
        },
        series: [
          {
            name: '收款订单金额',
            type: 'line',
            stack: 'Total',
            data: []
          },
          {
            name: '退款订单金额',
            type: 'line',
            stack: 'Total',
            data: []
          },
          {
            name: '商家实收金额',
            type: 'line',
            stack: 'Total',
            data: []
          }
        ]
      },
      xAxisArr:[]
    }
  },
  filters:{
    changePrice(key){
      return changePrice(key-0)
    }
  },
  created(){
    this.initBillDateArr()
  },
  mounted(){
    this.getTendencyData()
    this.getStatisticsData()
  },
  methods:{
    getDateList(){
      this.xAxisArr = []
      let arr = []
      let end = this.billDateArr[1]
      let start = this.billDateArr[0]
      console.log(end,start)
      while(end>=start){
        this.xAxisArr.unshift(dateFormat(new Date(end)).replace(/-/g,'').substr(0,8))
        arr.unshift(dateFormat(new Date(end)).replace(/-/g,'.').substr(5,5))
        end = end - 3600 * 1000 * 24
      }
      console.log(12345,arr)
      this.chartOptions.xAxis.data = arr
    },
    getChartData(){
      let obj = {}
      this.tendencyData.forEach(item=>{
        obj[item.billDate] = item
      })
      let arr0 = []
      let arr1 = []
      let arr2 = []
      this.xAxisArr.forEach(item=>{
        if(obj[item]){
          arr0.push(obj[item].payAmt||'0')
          arr1.push(obj[item].refundAmt||'0')
          arr2.push(obj[item].actualAmt||'0')
        }else{
          arr0.push('0')
          arr1.push('0')
          arr2.push('0')
        }
      })
      this.chartOptions.series[0].data = arr0
      this.chartOptions.series[1].data = arr1
      this.chartOptions.series[2].data = arr2
      console.log(this.chartOptions)
    },
    initBillDateArr(){
      let today = new Date(dateFormat(new Date()).substr(0,10))
      let billDate= new Date(today.getTime() - 3600 * 1000 * 24 * 1)
      this.billDate = billDate
      this.billDateArr = []
      this.billDateArr[1]=billDate
      this.billDateArr[0]=new Date(today.getTime() - 3600 * 1000 * 24 * 30)
    },
    changeDateType(val){
      if(typeof val === 'number'){
        val = new Date(val)
      }
      return dateFormat(val).replace(/-/g,'').substr(0,8)
    },
    getTendencyData(val){
      if(!val){
        this.initBillDateArr()
      }
      this.tendencyLoading = true
      const params = {
        billStartDate:this.changeDateType(this.billDateArr[0]),
        billEndDate:this.changeDateType(this.billDateArr[1])
      }
      this.getDateList()
      fetchList(params).then(response => {
        this.tendencyData = response.data.data
        this.getChartData()
        this.tendencyLoading = false
      }).catch(() => {
        this.tendencyLoading=false
      })
    },
    getStatisticsData(val){
      if(!val){
        let today = new Date(dateFormat(new Date()).substr(0,10))
        this.billDate= new Date(today.getTime() - 3600 * 1000 * 24 * 1)
      }
      this.statisticsLoading = true
      const params = {
        billDate:this.changeDateType(this.billDate)
      }
      statistics(params).then(response => {
        if(response.data.data.length){
          this.statisticsData = response.data.data[0]
        }else{
          this.statisticsData = {
            billDate: "",
            billId: "",
            mactAmt: "",
            mktAmt: "",
            mktCnt: "",
            payAmt: "",
            payCnt: "",
            refundAmt: "",
            refundCnt: ""
          }
        }
        this.statisticsLoading = false
      }).catch(() => {
        this.statisticsLoading=false
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.overview-box{
  margin: 0 10px 10px;
  background-color: #fff;
  border-radius: 10px;
  border: 1px solid #EBEEF5;
  .box-top{
    display: flex;
    justify-content: space-between;
    align-items: center;
    font-size: 14px;
    height: 50px;
    padding: 0 10px;
    border-bottom: 1px solid #EBEEF5;
  }
  .amount-list{
    display: flex;
    justify-content: space-around;
    align-items: center;
    flex-wrap: wrap;
    .amount-item{
      width: 40%;
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin: 10px 40px 10px 0;
      padding: 20px 15px;
      border: 1px solid #EBEEF5;
      border-radius: 10px;
      .amount{
        display: flex;
        align-items: center;
        .label{font-size: 16px;margin-right: 10px;}
        .value{
          font-size: 28px;
          font-weight: bold;
          color: #00cc8f;
          span{
            color: #2c3e50;
            margin-left: 5px;
            font-size: 16px;
          }
        }
      }
      .count{
        display: flex;
        align-items: center;
        padding-top: 10px;
        .label{font-size: 14px;margin-right: 10px;}
        .value{
          font-size: 14px;
          color: #00cc8f;
          span{
            color: #2c3e50;
          }
        }
      }
    }
  }
  .chart /deep/ .echarts{
    width: 100%;
    height: 330px;
  }
}
</style>
