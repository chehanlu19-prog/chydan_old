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
  <div class="app-container calendar-list-container">
    <basic-container>
      <template>
        <div style="margin-bottom:22px">
          <el-radio-group v-model="radio1" @change="radioChange">
            <el-radio-button label="0">查看</el-radio-button>
            <el-radio-button label="1">编辑</el-radio-button>
          </el-radio-group>
        </div>
        <avue-form
          :option="tableOption"
          v-model="obj"
          @submit="submit"
          @on-load="getForm"
        ></avue-form>
      </template>
    </basic-container>
  </div>
</template>

<script>
import { tableOption } from "@/const/crud/core/coreorganinfo_p";
import { getPTDetail, AddOrUpd } from "@/api/core/coreorganinfo";
import { handleImg, openWindow } from "@/util/util";
import { mapState } from "vuex";
import store from "@/store";
import { getStore, setStore } from "@/util/store";
import { isValidateNoneMobile } from "@/util/validate";
import { editInfo } from "@/api/admin/user";

export default {
  data() {
    return {
      detail: this.detail,
      radio1: '0',
      obj: {},
      deepObj: {}, //存放初始化取到的obj
      tableOption: tableOption,
      
    };
  },
  mounted() {
    this.init();
  },
  methods: {
    radioChange(){
      if(this.radio1 ==="0"){
        this.tableOption.disabled = true
        this.obj = this.deepObj
        // console.log(this.deepObj)
      }else if(this.radio1 ==="1"){
        this.tableOption.disabled = false
      }

    },
    submit(loading, done) {
      // this.$toast()
      AddOrUpd(this.obj).then((data) => {
        this.$message.success("修改成功");
        this.init();
        done();
      });
    },
    getForm: function (row) {
      getPTDetail().then((response) => {
        var data = response.data.data;
        this.obj = data;
      });
    },
    init: function () {
      getPTDetail().then((response) => {
        var data = response.data.data;
        if (data!=null) {
          this.obj = data
          this.deepObj = JSON.parse(JSON.stringify(data))
        }
      });
    },
  },
  computed: {
  },
};
</script>
<style lang="scss">
@import "@/styles/info.scss";
</style>
<style lang="scss" scoped>
// .radio111{
//   margin-bottom: 22rpx !important;
// }
// /deep/.el-radio-group{
//   margin-bottom: 22rpx;
// }
</style>
