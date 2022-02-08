<template>
  <div class="avue-logo">
    <transition name="fade">
      <span v-if="keyCollapse" key="0" class="avue-logo_subtitle" @click="goIndex">
        <img src="/images/logoCollapse1.png" class="imgLogo1">
      <!--  {{website.subtitle}}-->
      </span>
    </transition>
    <transition-group name="fade">
      <span v-if="!keyCollapse" key="1" class="avue-logo_title" @click="goIndex">
        <img src="/images/logoCollapse.png" class="imgLogo">
        <span>{{userInfo.organType=='M'?website.titleM:userInfo.organType=='F'?website.titleF:website.title }}</span>
      </span>
    </transition-group>
  </div>
</template>

<script>
import { mapGetters,mapState } from 'vuex'
export default {
  name: 'Logo',
  computed: {
    ...mapGetters(['website', 'keyCollapse']),
    ...mapState({
      userInfo: state => state.user.userInfo
    }),
  },
  methods: {
    goIndex: function () {
      this.$store.commit('REMOVE_LIKE_TOP_MENUID')
      window.location.href = '/'
    }
  }
}
</script>

<style lang="scss">
  .imgLogo1{
    width: 35px;
    display: block;
    margin: 10px;
  }
  .imgLogo{
    width: 100px;
    vertical-align: middle;
    margin-top: -5px;
    margin-right: 8px;
  }
  .avue-logo_subtitle{
    font-size: 14px !important;
  }
.fade-leave-active {
  transition: opacity 0.2s;
}
.fade-enter-active {
  transition: opacity 2.5s;
}
.fade-enter,
.fade-leave-to {
  opacity: 0;
}
.avue-logo {
  position: fixed;
  top: 0;
  left: 0;
  width: 240px;
  height: 64px;
  line-height: 64px;
  background-color: #20222a;
  font-size: 20px;
  overflow: hidden;
  box-sizing: border-box;
  box-shadow: 0 1px 2px 0 rgba(0, 0, 0, 0.15);
  color: rgba(255, 255, 255, 0.8);
  z-index: 1024;
  &_title {
    display: block;
    text-align: center;
    font-weight: 300;
    font-size: 16px;
  }
  &_subtitle {
    display: block;
    text-align: center;
    font-size: 18px;
    font-weight: bold;
    color: #fff;
  }
}
</style>
