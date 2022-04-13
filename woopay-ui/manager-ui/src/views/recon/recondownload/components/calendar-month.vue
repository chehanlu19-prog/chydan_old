<template>
  <div class="calendar-month">
    <div class="calendar-box" v-loading="loading">
      <div class="calendar">
        <div class="calendar-top">
          <div class="year">{{ selectYear }}年</div>
          <el-button-group>
            <el-button size="mini" @click="changeYear('last')"
              >上一年</el-button
            >
            <el-button size="mini" @click="changeYear('now')">今年</el-button>
            <el-button size="mini" @click="changeYear('next')"
              >下一年</el-button
            >
          </el-button-group>
        </div>
        <div class="calendar-content">
          <div
            class="month"
            v-for="item in 12"
            :key="item"
            :class="{
              'is-disabled': computeMoreThanToday(selectYear + '-' + item),
              'is-checked': checkedMonth === item,
            }"
            @click="handlerCheckedMonth(item)"
          >
            <div class="val">{{ item }}月</div>
            <div class="btn" v-if="loading === false">
              <el-button
                v-if="
                  dataListObj[selectYear + '' + getTwo(item)] &&
                  dataListObj[selectYear + '' + getTwo(item)].billFlag === '01'
                "
                type="text"
                @click="
                  handleDownload(dataListObj[selectYear + '' + getTwo(item)])
                "
                >下载</el-button
              >
              <span v-else class="no-bill">{{
                getBillStatus(selectYear, item)
              }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { fetchList } from "@/api/recon/recondownload";
import { dateFormat } from "@/filters/index";
export default {
  data() {
    return {
      selectedDate: "",
      searchForm: {
        fileType: "02",
        billStartDate: "",
        billEndDate: "",
        queryFlag: "01",
        page: {
          size: 12,
          current: 1,
        },
      },
      dataListObj: {}, // {'202203':1}
      dataList: [],
      loading: false,
      tempUrl: "/recon/reconciliation/checkAcctFile/downLoad",
      checkedMonth: 1,
    };
  },
  watch: {
    selectedDate: {
      handler(newVal, oldVal) {
        let newTime = newVal
          ? newVal.getFullYear() + "" + newVal.getMonth()
          : "";
        let oldTime = oldVal
          ? oldVal.getFullYear() + "" + oldVal.getMonth()
          : "";
        if (newTime !== oldTime) {
          this.$emit("changeSelectedDate", newVal);
          this.getList();
        }
      },
    },
  },
  computed: {
    selectYear() {
      return this.selectedDate.getFullYear();
    },
  },
  created() {
    this.selectedDate = new Date();
  },
  methods: {
    handlerCheckedMonth(item) {
      this.checkedMonth = item;
    },
    getBillStatus(selectYear, item) {
      if (
        this.dataListObj[selectYear + "" + this.getTwo(item)] &&
        !this.computeMoreThanToday(selectYear + "-" + this.getTwo(item))
      ) {
        return this.dataListObj[selectYear + "" + this.getTwo(item)]
          .billFlag === "02"
          ? "未生成"
          : "无收支";
      } else {
        return "";
      }
    },
    computeMoreThanToday(val) {
      const today = dateFormat(new Date());
      return new Date(val).getTime() >= new Date(today.substr(0, 7)).getTime();
    },
    changeYear(type) {
      switch (type) {
        case "last":
          this.selectedDate = new Date(
            this.selectedDate.getFullYear() - 1 + ""
          );
          break;
        case "now":
          this.selectedDate = new Date();
          break;
        case "next":
          this.selectedDate = new Date(
            this.selectedDate.getFullYear() + 1 + ""
          );
          break;
      }
    },
    getTwo(val) {
      return val > 9 ? val : "0" + val;
    },
    // 计算查询时间
    getBillDate() {
      if (this.selectedDate) {
        let y = this.selectedDate.getFullYear();
        this.searchForm.billEndDate = `${y + 1}01`;
        this.searchForm.billStartDate = `${y}01`;
      } else {
        this.searchForm.billStartDate = "";
        this.searchForm.billEndDate = "";
      }
    },
    // 查询列表
    getList() {
      this.loading = true;
      this.getBillDate();
      fetchList(this.searchForm)
        .then((response) => {
          this.dataList = response.data.data.records;
          this.dataList.forEach((item) => {
            this.dataListObj[item.billDate] = item;
          });
          this.getCheckedMonth();
          this.loading = false;
        })
        .catch(() => {
          this.loading = false;
        });
    },
    getCheckedMonth() {
      let y = this.selectedDate.getFullYear();
      let nowy = new Date().getFullYear();
      if (nowy === y) {
        this.checkedMonth = new Date().getMonth() + 1;
      } else {
        this.checkedMonth = 1;
      }
    },
    handleDownload(row) {
      this.downBlobFile(
        this.tempUrl + "/" + row.billFileName,
        {},
        row.billFileName
      );
    },
  },
};
</script>

<style lang="scss" scoped>
.calendar-box {
  display: flex;
  justify-content: center;
  .calendar {
    width: 700px;
    .calendar-top {
      padding: 12px 30px;
      display: flex;
      justify-content: space-between;
      align-items: center;
      border-bottom: 1px solid #ebeef5;
      .year {
        font-size: 16px;
      }
    }
    .calendar-content {
      margin-top: 20px;
      display: flex;
      flex-wrap: wrap;
      align-items: center;
      border-bottom: 1px solid #ebeef5;
      .month {
        border: 1px solid #ebeef5;
        width: 232px;
        text-align: center;
        height: 80px;
        &:hover {
          background-color: #f2f8fe;
        }
        &.is-checked {
          background-color: #f2f8fe;
        }
        .val {
          padding: 10px;
        }
      }
      & > div:nth-child(3n + 1) {
        border-right: none;
        border-bottom: none;
      }
      & > div:nth-child(3n + 2) {
        border-right: none;
        border-bottom: none;
      }
      & > div:nth-child(3n) {
        border-bottom: none;
      }
    }
  }
  .no-bill {
    font-size: 12px;
    color: #c0c4cc;
  }
  .is-disabled {
    color: #c0c4cc;
  }
  .is-checked {
    color: #c0c4cc;
  }
}
</style>
