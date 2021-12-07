<template>
    <el-dialog :title="dialogTitle" :visible.sync="openVisible" @close="close">
        <avue-form ref="form3" v-model="formDataOpenAccount" @submit="handleSubmit" :option="openAccountOption">
        </avue-form>
    </el-dialog>
</template>

<script>
    import { openAccountCorporationOption,openAccountRetailerOption } from '@/const/crud/core/coreorganinfo'
    export default {
        data() {
            return {
                openVisible: false,
                dialogTitle: '',
                openAccountOption: '',
                formDataOpenAccount: {},
                // 影印件
                // retailerPhotoForm: {
                //     confKey: "",
                //     confKey1: ""
                // },
                // retailerPhotoRules,
                // // 绑卡信息
                // bankAccountForm: {
                //     BindingTxSN: "",
                //     BankID: "",
                //     BankAccountNumber: "",
                //     BankPhoneNumber: "",
                //     CNAPSCode: "",
                //     BranchName: "",
                //     BankProvince: "",
                //     BankCity: "",
                //     OperationFlag: ""
                // },
                // bankAccountRules,
                // // 个体
                // retailerForm: {},
                // retailerRules,
                // // 企业
                // corporationForm: {},
                // corporationRules,
            }
        },
        methods: {
            init(row) {
                if(row.userType=="00"){
                    this.dialogTitle = "企业开户"
                    this.openAccountOption = openAccountCorporationOption
                }else if(row.userType=="01"){
                    this.dialogTitle = "个体开户"
                    this.openAccountOption = openAccountRetailerOption
                }else{
                    this.$message.warning('userType:'+row.userType)
                }
                this.openVisible = true
            },
            /**
             * 提交按钮
             **/
            handleSubmit(formName) {
                console.log(formName,this[formName])
            },
            /**
             * 清空按钮
             **/
            resetForm(formName){
                this.$refs[formName].resetFields()
            },
            close() {
                this.openVisible = false
            }
        }
    }
</script>