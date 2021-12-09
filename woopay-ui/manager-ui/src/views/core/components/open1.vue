<template>
    <el-dialog :title="dialogTitle" :visible="openVisible" @close="close">
        <el-tabs type="border-card">
            <el-tab-pane>
                <span slot="label"><i class="el-icon-date"></i>影印件</span>
                <el-form :model="retailerPhotoForm" :rules="retailerPhotoRules" ref="retailerPhotoForm" label-width="120px">
                    <el-row>
                        <el-col :span="12">
                            <el-form-item label="参数键" prop="confKey">
                                <el-input v-model="retailerPhotoForm.confKey" placeholder="请输入参数键" />
                            </el-form-item>
                        </el-col>
                        <el-col :span="12">
                            <el-form-item label="参数键1" prop="confKey1">
                                <el-input v-model="retailerPhotoForm.confKey1" placeholder="请输入参数键1" />
                            </el-form-item>
                        </el-col>
                    </el-row>
                    <el-row style="text-align: center;">
                        <el-form-item>
                            <el-button type="primary" icon="el-icon-check" @click="handleSubmit('retailerPhotoForm')">提交</el-button>
                            <el-button icon="el-icon-delete" @click="resetForm('retailerPhotoForm')">清空</el-button>
                        </el-form-item>
                    </el-row>
                </el-form>
            </el-tab-pane>
            <el-tab-pane>
                <span slot="label"><i class="el-icon-date"></i> 绑卡信息</span>
                <el-form :model="bankAccountForm" :rules="bankAccountRules" ref="bankAccountForm" label-width="120px">
                    <el-row>
                        <el-col :span="12">
                            <el-form-item label="银⾏账户绑定流⽔号" prop="BindingTxSN">
                                <el-input v-model="bankAccountForm.BindingTxSN" placeholder="请输入" />
                            </el-form-item>
                        </el-col>
                        <el-col :span="12">
                            <el-form-item label="绑定银行" prop="BankID">
                                <el-input v-model="bankAccountForm.BankID" placeholder="请输入" />
                            </el-form-item>
                        </el-col>
                    </el-row>
                    <el-row>
                        <el-col :span="12">
                            <el-form-item label="银⾏账户绑定流⽔号" prop="BankAccountNumber">
                                <el-input v-model="bankAccountForm.BankAccountNumber" placeholder="请输入" />
                            </el-form-item>
                        </el-col>
                        <el-col :span="12">
                            <el-form-item label="银⾏卡预留⼿机号码" prop="BankPhoneNumber">
                                <el-input v-model="bankAccountForm.BankPhoneNumber" placeholder="请输入" />
                            </el-form-item>
                        </el-col>
                    </el-row>
                    <el-row>
                        <el-col :span="12">
                            <el-form-item label="⼈⺠银⾏联⾏号" prop="CNAPSCode">
                                <el-input v-model="bankAccountForm.CNAPSCode" placeholder="请输入" />
                            </el-form-item>
                        </el-col>
                        <el-col :span="12">
                            <el-form-item label="分支行名称" prop="BranchName">
                                <el-input v-model="bankAccountForm.BranchName" placeholder="请输入" />
                            </el-form-item>
                        </el-col>
                    </el-row>
                    <el-row>
                        <el-col :span="12">
                            <el-form-item label="省份" prop="BankProvince">
                                <el-input v-model="bankAccountForm.BankProvince" placeholder="请输入" />
                            </el-form-item>
                        </el-col>
                        <el-col :span="12">
                            <el-form-item label="城市" prop="BankCity">
                                <el-input v-model="bankAccountForm.BankCity" placeholder="请输入" />
                            </el-form-item>
                        </el-col>
                    </el-row>
                    <el-row>
                        <el-col :span="12">
                            <el-form-item label="操作标识" prop="OperationFlag">
                                <el-input v-model="bankAccountForm.OperationFlag" placeholder="请输入" />
                            </el-form-item>
                        </el-col>
                    </el-row>
                    <el-row style="text-align: center;">
                        <el-form-item>
                            <el-button type="primary" icon="el-icon-check" @click="handleSubmit('bankAccountForm')">提交</el-button>
                            <el-button icon="el-icon-delete" @click="resetForm('bankAccountForm')">清空</el-button>
                        </el-form-item>
                    </el-row>
                </el-form>
            </el-tab-pane>
            <el-tab-pane>
                <span slot="label"><i class="el-icon-date"></i>个体信息</span>
                <el-form :model="retailerForm" :rules="retailerRules" ref="retailerForm" label-width="120px">
                    <el-row>
                        <el-col :span="12">
                            <el-form-item label="参数键" prop="confKey">
                                <el-input v-model="retailerForm.confKey" placeholder="请输入参数键" />
                            </el-form-item>
                        </el-col>
                        <el-col :span="12">
                            <el-form-item label="参数键1" prop="confKey1">
                                <el-input v-model="retailerForm.confKey1" placeholder="请输入参数键1" />
                            </el-form-item>
                        </el-col>
                    </el-row>
                    <el-row style="text-align: center;">
                        <el-form-item>
                            <el-button type="primary" icon="el-icon-check" @click="handleSubmit('retailerForm')">提交</el-button>
                            <el-button icon="el-icon-delete" @click="resetForm('retailerForm')">清空</el-button>
                        </el-form-item>
                    </el-row>
                </el-form>
            </el-tab-pane>
            <el-tab-pane>
                <span slot="label"><i class="el-icon-date"></i>企业信息</span>
                <el-form :model="corporationForm" :rules="corporationRules" ref="corporationForm" label-width="120px">
                    <el-row>
                        <el-col :span="12">
                            <el-form-item label="参数键" prop="confKey">
                                <el-input v-model="corporationForm.confKey" placeholder="请输入参数键" />
                            </el-form-item>
                        </el-col>
                        <el-col :span="12">
                            <el-form-item label="参数键1" prop="confKey1">
                                <el-input v-model="corporationForm.confKey1" placeholder="请输入参数键1" />
                            </el-form-item>
                        </el-col>
                    </el-row>
                    <el-row style="text-align: center;">
                        <el-form-item>
                            <el-button type="primary" icon="el-icon-check" @click="handleSubmit('corporationForm')">提交</el-button>
                            <el-button icon="el-icon-delete" @click="resetForm('corporationForm')">清空</el-button>
                        </el-form-item>
                    </el-row>
                </el-form>
            </el-tab-pane>
        </el-tabs>
    </el-dialog>
</template>

<script>
    import { retailerPhotoRules,bankAccountRules,retailerRules,corporationRules } from "./rules.js"
    export default {
        data() {
            return {
                openVisible: false,
                dialogTitle: '',
                // 影印件
                retailerPhotoForm: {
                    confKey: "",
                    confKey1: ""
                },
                retailerPhotoRules,
                // 绑卡信息
                bankAccountForm: {
                    BindingTxSN: "",
                    BankID: "",
                    BankAccountNumber: "",
                    BankPhoneNumber: "",
                    CNAPSCode: "",
                    BranchName: "",
                    BankProvince: "",
                    BankCity: "",
                    OperationFlag: ""
                },
                bankAccountRules,
                // 个体
                retailerForm: {},
                retailerRules,
                // 企业
                corporationForm: {},
                corporationRules,
            }
        },
        methods: {
            init(row) {
                if(row.userType=="00"){
                    this.dialogTitle = "企业开户"
                }else if(row.userType=="01"){
                    this.dialogTitle = "个体开户"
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