<template>
  <div id="app">
    <router-view/>
  </div>
</template>

<script>
export default {
  name: 'App',
  data() {
    return {}
  },
  computed: {},
  watch: {},
  created() {
    this.$store.commit('SET_THEME', '#00cc8f');
    this.$store.commit('SET_THEME_NAME', 'theme-white')
  },
  methods: {}
}
</script>
<style lang="scss">
  #app {
    width: 100%;
    height: 100%;
    overflow: hidden;
  }
  .topMenuIcon{
    color: rgba(0, 0, 0, 0.65)!important;
  }

</style>
