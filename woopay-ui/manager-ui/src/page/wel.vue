<template>
  <div>
      <template v-if="userInfo.organType=='M' || userInfo.organType=='F' ">
        <el-card class="mB20">
          <div class="dashboard mB20">工作台</div>
          {{hello()}}{{userInfo.organName}}，祝您生意兴隆！
        </el-card>
       <!-- <basic-container>-->
        <el-card class="wl-card">
          <div slot="header" class="clearfix">
            <svg class="icon" aria-hidden="true">
              <use xlink:href="#icon-kuaijie"></use>
            </svg>
            <span style="margin-left: 10px">快捷操作</span>
          </div>
          <el-row :gutter="10">
            <el-col  :xs="24" :lg="8" :sm="12" :md="8" :xl="6"  v-if="menuList.indexOf('/order/orderlogpay_M/index')!=-1 && menuList.indexOf('/order/orderlogpay_M/index1')==-1">
              <div class="colDiv"  @click="toLink('/order/orderlogpay_M/index')">
                <svg class="icon" aria-hidden="true">
                  <use xlink:href="#icon-xianshangtuikuan"></use>
                </svg>
                <div>退款</div>
              </div>
            </el-col>
            <el-col  :xs="24" :lg="8" :sm="12" :md="8" :xl="6"   v-if="menuList.indexOf('/order/orderlogpay_M/index1')!=-1 && menuList.indexOf('/order/orderlogpay_M/index')==-1">
              <div class="colDiv" @click="toLink('/order/orderlogpay_M/index1')">
                <svg class="icon" aria-hidden="true">
                  <use xlink:href="#icon-xianshangtuikuan"></use>
                </svg>
                <div>退款</div>
              </div>
            </el-col>
            <el-col  :xs="24" :lg="8" :sm="12" :md="8" :xl="6"  v-if="menuList.indexOf('/order/orderlogpay_M/index')!=-1 && menuList.indexOf('/order/orderlogpay_M/index1')!=-1">
              <div class="colDiv"  @click="toLink('/order/orderlogpay_M/index')">
                <svg class="icon" aria-hidden="true">
                  <use xlink:href="#icon-xianshangtuikuan"></use>
                </svg>
                <div>{{menuList.indexOf('/order/orderlogpay_M/index')?'线上退款':'线下退款'}}</div>
              </div>
            </el-col>
            <el-col  :xs="24" :lg="8" :sm="12" :md="8" :xl="6"  v-if="menuList.indexOf('/order/orderlogpay_M/index')!=-1 && menuList.indexOf('/order/orderlogpay_M/index1')!=-1">
              <div class="colDiv"  @click="toLink('/order/orderlogpay_M/index1')">
                <svg class="icon" aria-hidden="true">
                  <use xlink:href="#icon-xianshangtuikuan"></use>
                </svg>
                <div>{{menuList.indexOf('/order/orderlogpay_M/index1')?'线下退款':'线上退款'}}</div>
              </div>
            </el-col>
            <el-col  :xs="24" :lg="8" :sm="12" :md="8" :xl="6" v-if="userInfo.organType=='M'">
              <div class="colDiv" @click="toLink('/recon/reconOverview/index')">
                <svg class="icon" aria-hidden="true">
                  <use xlink:href="#icon-duizhang-96"></use>
                </svg>
                <div>对账</div>
              </div>
            </el-col>
            <el-col  :xs="24" :lg="8" :sm="12" :md="8" :xl="6"  v-if="permissions.account_acctinfomain_view_mf && userInfo.organType=='F'">
              <div class="colDiv" @click="toLink('/account/acctinfomain/capital/index')">
                <svg class="icon" aria-hidden="true">
                  <use xlink:href="#icon-chongzhi"></use>
                </svg>
                <div>充值</div>
              </div>
            </el-col>
            <el-col  :xs="24" :lg="8" :sm="12" :md="8" :xl="6"  v-if="permissions.account_acctinfomain_view_mf && userInfo.organType=='M'">
              <div class="colDiv" @click="toLink('/account/acctinfomain/merchant/index')">
                <svg class="icon" aria-hidden="true">
                  <use xlink:href="#icon-chongzhi"></use>
                </svg>
                <div>充值</div>
              </div>
            </el-col>
          </el-row>
        </el-card>
       <!-- </basic-container>-->
      </template>
      <template v-else>
        <basic-container>
        <div class="banner-text">
        <span>
          <a href="https://avue.top/#/pay" target="_blank">
            <img src="https://img.shields.io/badge/Avue-2.6.15-green.svg" alt="Build Status">
          </a>
          <img src="https://img.shields.io/badge/Spring%20Boot-2.5.2.RELEASE-yellowgreen.svg" alt="Downloads">
          <img src="https://img.shields.io/badge/Spring%20Cloud-2020.0.3-blue.svg" alt="Coverage Status">
        </span>
          <br>

          <span>
          <el-collapse v-model="activeNames">
            <el-collapse-item  name="1">
              <div>基于Spring Cloud Gateway</div>
              <div>基于Spring Cloud 2020.0.3</div>
              <div>基于Spring Boot 2.5.2.RELEASE</div>
              <div>基于Spring Cloud Alibaba 2021</div>
            </el-collapse-item>
            <el-collapse-item  name="2">
              <div>基于Spring Security OAuth实现鉴权体系；</div>
              <div>深度定制，支持全流程的登录授权，Server Resource</div>
            </el-collapse-item>
            <el-collapse-item  name="3">
              <div>支持docker部署</div>
              <div>支持Rancher2 + Kubernetes部署</div>
              <div>支持企业Paas Rainbond 部署</div>
            </el-collapse-item>
            <el-collapse-item  name="4">
              <div>基于开源LCN 分布式事务解决方案深度定制</div>
              <div>完美兼容2.X，优化集群部署，提升性能</div>
            </el-collapse-item>
            <el-collapse-item  name="5">
              <div>扩展Spring Cache无缝兼容</div>
              <div>支持开发过程无感知</div>
            </el-collapse-item>
            <el-collapse-item  name="6">
              <div>基于activiti5.22整合OAuth2</div>
              <div>支持在线流程设计</div>
            </el-collapse-item>
            <el-collapse-item name="7">
              <div>支持数据库存储SCG路由信息</div>
              <div>支持前端动态编辑</div>
            </el-collapse-item>
            <el-collapse-item  name="8">
              <div>单点登录</div>
              <div>扩展SBA支持服务监听事件redis保存</div>
              <div>扩展Turbine,定制展示UI</div>
              <div>扩展ResourceServer完全屏蔽实现细节开发更简单</div>
            </el-collapse-item>
          </el-collapse>
        </span>
        </div>
        </basic-container>
      </template>




  </div>
</template>

<script>
import { mapGetters,mapState } from 'vuex'

export default {
  name: 'Wel',
  data() {
    return {
      activeNames: ['1', '2', '3', '4'],
      DATA: [],
      text: '',
      actor: '',
      count: 0,
      isText: false
    }
  },
  computed: {
    ...mapGetters(['website','permissions','menu']),
    ...mapState({
      userInfo: (state) => state.user.userInfo,
    }),
    menuList() {
      return this.ListData(this.menu,-1)
    },
  },
  methods: {
    ListData(data,pid){
      return data.reduce((arr, { id, name, children = [],path }) =>
        arr.concat([path], this.ListData(children, id)), [])
    },
    toLink(path){
      if(path){
        this.$router.push(path)
      }else{
        this.$message.warning('敬请期待！')
      }
    },
    hello(){
      var now = new Date();
      var hour = now.getHours();
      var h = "您好！";
      if(hour < 6){h = "凌晨好！"}
      else if (hour < 9){h = "早上好！"}
      else if (hour < 12){h = "上午好！"}
      else if (hour < 14){h = "中午好！"}
      else if (hour < 17){h = "下午好！"}
      else if (hour < 19){h = "傍晚好！"}
      else if (hour < 22){h = "晚上好！"}
      else {h = "夜里好！"}

      return h;
    },
    getData() {
      if (this.count < this.DATA.length - 1) {
        this.count++
      } else {
        this.count = 0
      }
      this.isText = true
      this.actor = this.DATA[this.count]
    },
    setData() {
      let num = 0
      let count = 0
      let active = false
      const timeoutstart = 5000
      const timeoutend = 1000
      const timespeed = 10
      setInterval(() => {
        if (this.isText) {
          if (count == this.actor.length) {
            active = true
          } else {
            active = false
          }
          if (active) {
            num--
            this.text = this.actor.substr(0, num)
            if (num == 0) {
              this.isText = false
              setTimeout(() => {
                count = 0
                this.getData()
              }, timeoutend)
            }
          } else {
            num++
            this.text = this.actor.substr(0, num)
            if (num == this.actor.length) {
              this.isText = false
              setTimeout(() => {
                this.isText = true
                count = this.actor.length
              }, timeoutstart)
            }
          }
        }
      }, timespeed)
    }
  }
}
</script>
<style>
  .icon {
    width: 28px;
    height: 28px;
    vertical-align: -0.5em;
    fill: currentColor;
    overflow: hidden;
  }
</style>

<style scoped="scoped" lang="scss">
  .colDiv{
    text-align: center;
    padding: 20px;
    cursor: pointer;
    .icon{
      width: 36px;
      height: 36px;
      margin-bottom: 10px;
    }
  }
  .colDiv:hover{
    box-shadow: 0 0 6px 0 #1890ff;
  }
  .wl-card{
    margin: 20px;
  }
  .mB20{
    margin-bottom: 20px;
  }
  .dashboard{
    font-size: 1.25rem;
    font-weight: 600;
  }
  .el-collapse-item__header {
    display: block !important;
  }

  .wel-contailer {
    position: relative;
  }

  .banner-text {
    position: relative;
    padding: 0 20px;
    font-size: 20px;
    text-align: center;
    color: #333;
  }

  .banner-img {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    opacity: 0.8;
    display: none;
  }

  .actor {
    height: 250px;
    overflow: hidden;
    font-size: 18px;
    color: #333;
  }

  .actor:after {
    content: '';
    width: 3px;
    height: 25px;
    vertical-align: -5px;
    margin-left: 5px;
    background-color: #333;
    display: inline-block;
    animation: blink 0.4s infinite alternate;
  }

  .typeing:after {
    animation: none;
  }

  @keyframes blink {
    to {
      opacity: 0;
    }
  }
</style>
