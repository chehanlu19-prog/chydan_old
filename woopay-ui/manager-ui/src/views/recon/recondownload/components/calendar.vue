<template>
  <div class="calendar">
    <div class="search-box">
      <el-radio-group
        v-model="searchForm.fileType"
        class="file-type"
        @change="changeType"
      >
        <el-radio-button label="01">日账单</el-radio-button>
        <el-radio-button label="02">月账单</el-radio-button>
      </el-radio-group>
      <el-date-picker
        v-if="searchForm.fileType === '01'"
        class="picker"
        @change="onChangeMDate"
        v-model="mDate"
        type="month"
        placeholder="选择月"
      >
      </el-date-picker>
      <el-date-picker
        class="picker"
        v-if="searchForm.fileType === '02'"
        @change="onChangeYDate"
        v-model="yDate"
        type="year"
        placeholder="选择年"
      >
      </el-date-picker>
    </div>
    <component
      class="component-box"
      :is="currentComponent"
      :ref="currentComponent"
      @changeSelectedDate="changeSelectedDate"
    ></component>
  </div>
</template>

<script>
import CalendarDay from "./calendar-day.vue";
import CalendarMonth from "./calendar-month.vue";
export default {
  components: { CalendarDay, CalendarMonth },
  data() {
    return {
      currentComponent: "CalendarDay",
      searchForm: {
        fileType: "01",
        billStartDate: "",
        billEndDate: "",
        page: {
          size: 31,
          current: 1,
        },
      },
      mDate: "",
      yDate: "",
    };
  },
  created() {
    // this.mDate = new Date()
    // this.yDate = new Date()
  },
  mounted() {
    this.changeType("01");
  },
  methods: {
    changeType(val) {
      if (val === "01") {
        this.currentComponent = "CalendarDay";
        this.$nextTick(() => {
          this.onChangeMDate();
        });
      } else {
        this.currentComponent = "CalendarMonth";
        this.$nextTick(() => {
          this.onChangeYDate();
        });
      }
    },
    changeSelectedDate(val) {
      if (this.searchForm.fileType === "01" && this.mDate !== val) {
        this.mDate = val;
      } else if (this.searchForm.fileType === "02" && this.yDate !== val) {
        this.yDate = val;
      }
    },
    onChangeMDate() {
      this.$refs["CalendarDay"].selectedDate = this.mDate;
    },
    onChangeYDate() {
      this.$refs["CalendarMonth"].selectedDate = this.yDate;
    },
  },
};
</script>

<style scoped lang="scss">
.calendar {
  margin: 0 10px;
  padding: 20px;
  background-color: #fff;
  .file-type {
    margin-right: 20px;
    vertical-align: top;
  }
  .search-box {
    height: 37px;
  }
}
</style>
