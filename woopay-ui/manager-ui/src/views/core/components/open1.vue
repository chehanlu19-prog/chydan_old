<template>
    <el-dialog title="测试tab切换" :visible.sync="openVisible" @close="openVisible=false">
        <el-button @click="tabs=!tabs">转化</el-button><br /><br />
        <avue-form @tab-click="handleTabClick" :option="option" v-model="form" @submit="handleSubmit">
            <template slot="group1Header">
                <h4>自定义表头</h4>
            </template>
        </avue-form>
    </el-dialog>
</template>
<script>
    export default {
        data() {
            return {
                tabs: true,
                form: {
                    text: '文本',
                    text1: '文本1',
                    text2: '文本2',
                    text3: '文本3',
                },
                openVisible: false
            }
        },
        computed: {
            option() {
                return {
                    tabs: this.tabs,
                    tabsActive: 2,
                    column: [{
                        label: '内容1',
                        prop: 'text1',
                    }],
                    group: [
                        {
                            icon: 'el-icon-info',
                            label: '分组1',
                            prop: 'group1',
                            column: [{
                                label: '内容1',
                                prop: 'text1',
                            }]
                        }, {
                            icon: 'el-icon-info',
                            label: '分组2',
                            prop: 'group2',
                            column: [{
                                label: '选项卡2',
                                prop: 'text2',
                            }, {
                                label: '选项卡3',
                                prop: 'text3',
                            }]
                        }
                    ]
                }
            }
        },
        methods: {
            init(){
                this.openVisible = true
            },
            handleSubmit(form) {
                this.$message.success(JSON.stringify(this.form))
                setTimeout(() => {
                    done()
                }, 2000)
            },
            handleTabClick(tabs, event) {
                this.$message.success('序号为:' + tabs.index)
            }
        }
    }
</script>