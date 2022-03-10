<template>
  <div class="recondownload">
    <el-radio-group v-model="type" class="top-btns" @change="changeType">
      <el-radio-button label="1">日历模式</el-radio-button>
      <el-radio-button label="2">列表模式</el-radio-button>
    </el-radio-group>
    <component :is="currentComponent"></component>
  </div>
</template>

<script>
import Calendar from './components/calendar.vue'
import RecondownloadList from './components/recondownload-list.vue'
export default {
  components:{Calendar,RecondownloadList},
  data(){
    return {
      type:'1', // 1日历 2列表
      currentComponent:'Calendar'
    }
  },
  methods:{
    changeType(type){
      if(type==='1'){
        this.currentComponent = 'Calendar'
      }else{
        this.currentComponent = 'RecondownloadList'
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.recondownload{
  padding-top: 37px;
  position: relative;
}
.top-btns{
  position: absolute;
  top: 0;
  right: 15px;
}
</style>