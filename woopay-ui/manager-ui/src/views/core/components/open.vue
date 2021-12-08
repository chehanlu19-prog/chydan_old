<template>
    <el-dialog :title="dialogTitle" :visible.sync="openVisible" @close="close">
        <avue-form ref="form3" v-model="formDataOpenAccount" @submit="handleSubmit" :option="openAccountOption">
            <!-- 企业用户 -->
            <!-- 统⼀社会代码征 -->
            <template slot-scope="scope" slot="unifiedSocialCreditImage">
                <el-upload :headers="headers" :show-file-list="false"
                    :on-success="(...args) => handleUploadSuccess(args, 'unifiedSocialCreditImage')" class="avatar-uploader"
                    action="/admin/sys-file/upload">
                    <img :src="unifiedSocialCreditImageUrl" class="avatar" />
                </el-upload>
            </template>
            <template slot-scope="scope" slot="approvalImage">
                <el-upload :headers="headers" :show-file-list="false"
                    :on-success="(...args) => handleUploadSuccess(args, 'approvalImage')" class="avatar-uploader"
                    action="/admin/sys-file/upload">
                    <img :src="approvalImageUrl" class="avatar" />
                </el-upload>
            </template>
            <!-- 法人身份证正反面 -->
            <template slot-scope="scope" slot="legalPersonFace">
                <el-upload :headers="headers" :show-file-list="false"
                    :on-success="(...args) => handleUploadSuccess(args, 'legalPersonFace')" class="avatar-uploader"
                    action="/admin/sys-file/upload">
                    <img :src="legalPersonFaceUrl" class="avatar" />
                </el-upload>
            </template>
            <template slot-scope="scope" slot="legalPersonTna">
                <el-upload :headers="headers" :show-file-list="false"
                    :on-success="(...args) => handleUploadSuccess(args, 'legalPersonTna')" class="avatar-uploader"
                    action="/admin/sys-file/upload">
                    <img :src="legalPersonTnaUrl" class="avatar" />
                </el-upload>
            </template>
        </avue-form>
    </el-dialog>
</template>

<script>
    import { openAccountCorporationOption, openAccountRetailerOption } from '@/const/crud/core/coreorganinfo'
    import store from "@/store";
    export default {
        name: 'OPEN',
        data() {
            return {
                openVisible: false,
                dialogTitle: '',
                userType: '',
                openAccountOption: '',
                formDataOpenAccount: {},
                headers: {
                    Authorization: "Bearer " + store.getters.access_token,
                },
                // 企业
                legalPersonFaceUrl: '',
                legalPersonTnaUrl: '',
                unifiedSocialCreditImageUrl: '',
                approvalImageUrl: '',
                // 个体
            }
        },
        methods: {
            init(row) {
                this.userType = row.userType
                if (row.userType == "00") {
                    this.dialogTitle = "企业开户"
                    this.openAccountOption = openAccountCorporationOption
                } else if (row.userType == "01") {
                    this.dialogTitle = "个体开户"
                    this.openAccountOption = openAccountRetailerOption
                } else {
                    this.$message.warning('userType:' + row.userType)
                }
                this.openVisible = true
            },
            handleUploadSuccess([res, file], type) {
                if(res.code==0){
                    if (this.userType == '00') { // 企业用户
                        this[`${type}Url`] = URL.createObjectURL(file.raw);
                        this.openAccountOption[type] = res.data
                    }
                }else{
                    this.$message.warning('图片上传失败:' + res.msg)
                }
            },
            /**
             * 提交按钮
             **/
            handleSubmit(formName) {
                console.log(formName, this[formName])
            },
            close() {
                this.openVisible = false
            }
        }
    }
</script>