export const required = {
    required: true, message: '必填', trigger: 'blur'
}
// 影印件
export const retailerPhotoRules = {
    confKey: [required],
    confKey1: [required],
}
// 绑卡信息
export const bankAccountRules = {
    BindingTxSN: [required],
    BankID: [required],
    BankAccountNumber: [required],
    BankPhoneNumber: [required],
    CNAPSCode: [required],
    BranchName: [required],
    BankProvince: [required],
    BankCity: [required],
    OperationFlag: [required]
}
// 个体
export const retailerRules = {
    BindingTxSN: [
        { required: true, message: '必填', trigger: 'blur' },
    ],
    confKey1: [
        { required: true, message: '必填', trigger: 'blur' },
    ],
}
// 企业
export const corporationRules = {
    confKey: [
        { required: true, message: '必填', trigger: 'blur' },
    ],
    confKey1: [
        { required: true, message: '必填', trigger: 'blur' },
    ],
}