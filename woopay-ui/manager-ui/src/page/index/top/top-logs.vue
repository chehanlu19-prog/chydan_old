<template>
  <span @click="logsFlag?'':handleOpen()">
    <!-- :value="logsFlag?'':logsLen" -->
    <el-badge
      :value="''"
      :max="99">
      <i class="icon-bug1 topMenuIcon"/>
    </el-badge>
    <!-- :visible.sync="box" -->
    <el-dialog
      title="日志"
      fullscreen
      width="100%"
      append-to-body>
      <logs/>
    </el-dialog>
  </span>
</template>
<!--
<script>
import { mapGetters } from 'vuex'
import logs from '@/page/logs/index'
export default {
  name: 'TopLogs',
  components: { logs },
  data() {
    return {
      box: false
    }
  },
  created() {},
  mounted() {},
  computed: {
    ...mapGetters(['logsFlag', 'logsLen'])
  },
  methods: {
    handleOpen() {
      this.box = true
    }
  }
}
</script>
-->
<style lang="scss" scoped>
</style>
