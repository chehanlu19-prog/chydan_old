<template>
    <el-dialog :title="dialogTitle" :visible.sync="openVisible" @close="close">
        <avue-form ref="formDataOpenAccount" v-model="formDataOpenAccount" @submit="handleSubmit" :option="openAccountOption" @tab-click="handleTabClick">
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
            <template slot-scope="scope" slot="idCardFace">
                <el-upload :headers="headers" :show-file-list="false"
                    :on-success="(...args) => handleUploadSuccess(args, 'idCardFace')" class="avatar-uploader"
                    action="/admin/sys-file/upload">
                    <img :src="idCardFaceUrl" class="avatar" />
                </el-upload>
            </template>
            <template slot-scope="scope" slot="idCardTna">
                <el-upload :headers="headers" :show-file-list="false"
                    :on-success="(...args) => handleUploadSuccess(args, 'idCardTna')" class="avatar-uploader"
                    action="/admin/sys-file/upload">
                    <img :src="idCardTnaUrl" class="avatar" />
                </el-upload>
            </template>
            <!-- 个体工商户 -->
            <!-- 个体工商营业执照 -->
            <template slot-scope="scope" slot="retailerLicenseImg">
                <el-upload :headers="headers" :show-file-list="false"
                    :on-success="(...args) => handleUploadSuccess(args, 'retailerLicenseImg')" class="avatar-uploader"
                    action="/admin/sys-file/upload">
                    <img :src="retailerLicenseImgUrl" class="avatar" />
                </el-upload>
            </template>
            <!-- 身份证正反面 -->
            <template slot-scope="scope" slot="idCardFace">
                <el-upload :headers="headers" :show-file-list="false"
                    :on-success="(...args) => handleUploadSuccess(args, 'idCardFace')" class="avatar-uploader"
                    action="/admin/sys-file/upload">
                    <img :src="idCardFaceUrl" class="avatar" />
                </el-upload>
            </template>
            <template slot-scope="scope" slot="idCardTna">
                <el-upload :headers="headers" :show-file-list="false"
                    :on-success="(...args) => handleUploadSuccess(args, 'idCardTna')" class="avatar-uploader"
                    action="/admin/sys-file/upload">
                    <img :src="idCardTnaUrl" class="avatar" />
                </el-upload>
            </template>
        </avue-form>
    </el-dialog>
</template>

<script>
    import { openAccountCorporationOption, openAccountRetailerOption } from '@/const/crud/core/coreorganinfo'
    import { getOpenWindowData } from "@/api/core/coreorganexpandinfo"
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
                idCardFaceUrl: '',
                idCardTnaUrl: '',
                unifiedSocialCreditImageUrl: '',
                approvalImageUrl: '',
                // 个体
                retailerLicenseImgUrl: '',
                idCardFaceUrl: '',
                idCardTnaUrl: '',
            }
        },
        methods: {
            async init(row) {
                await getOpenWindowData(row.organId).then(res=>{
                    this.resolutionData(res.data.data)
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
                }).catch((err)=>{
                    console.log(err)
                })
            },
            // 解析返回的数据
            resolutionData(data){
                if(data.length>0){
                    data.forEach(item=>{
                        let items = JSON.parse(item.paramValue)
                        Object.keys(items).forEach(key=>{
                            // 缺少解析图片的代码
                            // 普通数据赋值
                            if(key=='unifiedSocialCreditImage'||key=='approvalImage'||key=='idCardFace'||key=='idCardTna'||key=='retailerLicenseImgUrl'){
                                this[`${key}Url`] = items[key].url
                            }
                            this.formDataOpenAccount[key] = items[key]
                        })
                    })
                }
            },
            // 图片上传
            handleUploadSuccess([res, file], type) {
                if(res.code==0){
                    console.log(res.data)
                    this.formDataOpenAccount[type] = res.data
                    this.formDataOpenAccount[type].ImageContent = res.data.id
                    this[`${type}Url`] = URL.createObjectURL(file.raw);
                }else{
                    this.$message.warning('图片上传失败:' + res.msg)
                }
            },
            // tab切换
            handleTabClick(tabs,event){
                console.log('11',tabs)
            },
            /**
             * 提交按钮
             **/
            handleSubmit(formName) {
                console.log(formName, this[formName])
            },
            close() {
                this.$refs.formDataOpenAccount.resetFields()
                this.unifiedSocialCreditImageUrl = ''
                this.approvalImageUrl = ''
                this.idCardFaceUrl = ''
                this.idCardTnaUrl = ''    
                this.retailerLicenseImgUrl = ''
                this.openVisible = false
            }
        }
    }
</script>