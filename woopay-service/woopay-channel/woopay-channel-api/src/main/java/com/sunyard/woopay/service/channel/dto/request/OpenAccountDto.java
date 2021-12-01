package com.sunyard.woopay.service.channel.dto.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;

/**
 * @ClassName OpenAccountDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.request
 * @Description: 开户请求参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/24 9:40
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "开户请求参数")
public class OpenAccountDto {

    @ApiModelProperty(value = "机构编号")
    private String institutionID;
    @ApiModelProperty(value = "开户流水号")
    private String txSN;
    @ApiModelProperty(value = "用户 ID")
    private String userID;
    @ApiModelProperty(value = "归属父级用户 ID")
    private String parentUserID;
    @ApiModelProperty(value = "用户类型，11=个人用户，12=企业用户，13=个体工商用户")
    private String userType;
    @ApiModelProperty(value = "确权方式")
    private String acceptanceConfirmType;
    @ApiModelProperty(value = "账户层级,中金账户必填，层级分为1-10 级")
    private String accountLevel;
    @ApiModelProperty(value = "影印件采集交易流水号(4600 接口中的 TxSN)")
    private String imageCollectionTxSN;
    @ApiModelProperty(value = "后台通知地址")
    private String noticeURL;
    @ApiModelProperty(value = "业务类型，10=开户(默认)，20=开户并绑卡")
    private String businessType;
    /**
     * 个人开户选择域
     */
    @ApiModelProperty(value = "开户手机号码")
    private String phoneNumber;
    @ApiModelProperty(value = "用户姓名")
    private String userName;
    @ApiModelProperty(value = "证件类型，0-身份证，2-外国护照，5-港澳居民来往内地通行证，6-台湾居民来往大陆通行证")
    private String credentialType;
    @ApiModelProperty(value = "证件号码")
    private String credentialNumber;
    @ApiModelProperty(value = "证件发证日")
    private String issDate;
    @ApiModelProperty(value = "证件到期日")
    private String expiryDate;
    @ApiModelProperty(value = "联系地址")
    private String indAddress;
    @ApiModelProperty(value = "个人邮箱")
    private String indEmail;
    @ApiModelProperty(value = "身份证地址")
    private String credentialAddress;
	/**
	 * 职业：
	 * 1A=各类专业，技术人员
	 * 1B=国家机关，党群组织，企事业单位的负责人
	 * 1C=办事人员和有关人员, D=商业工作人员
	 * 1E=服务性工作人员, 1F=农林牧渔劳动者
	 * 1G=生产工作，运输工作和部分体力劳动者
	 * 1H=不便分类的其他劳动者
	 */
	@ApiModelProperty(value = "职业")
    private String occupation;

    /**
     * 企业开户选择域
     */
    @ApiModelProperty(value = "企业名称")
    private String corporationName;
    @ApiModelProperty(value = "客户简称")
    private String corporationShort;
    @ApiModelProperty(value = "分类类别")
    private String categoryType;
    @ApiModelProperty(value = "企业邮箱")
    private String corEmail;
    @ApiModelProperty(value = "企业地址")
    private String corAddress;
    @ApiModelProperty(value = "省份")
    private String province;
    @ApiModelProperty(value = "城市")
    private String city;
    @ApiModelProperty(value = "区/县")
    private String district;
    @ApiModelProperty(value = "行业代码")
    private String industryBelongType;
    @ApiModelProperty(value = "通用行业代码")
    private String industry;
    @ApiModelProperty(value = "企业规模，01=大型，02=中型，03=小型，04=微型，98=其他")
    private String scale;
    @ApiModelProperty(value = "企业银行账户")
    private String basicAcctNo;
    @ApiModelProperty(value = "开户许可证核准号")
    private String approvalNo;
    @ApiModelProperty(value = "企业类型，01=企业单位，02=民办非企业单位")
    private String corType;
    @ApiModelProperty(value = "统一社会信息证代码")
    private String unifiedSocialCreditCode;
    @ApiModelProperty(value = "统一社会信息证代码发证日")
    private String allLicenceIssDate;
    @ApiModelProperty(value = "统一社会信息证代码有效日")
    private String allLicenceExpiryDate;
    @ApiModelProperty(value = "法人姓名")
    private String legalPersonName;
    @ApiModelProperty(value = "法人证件类型,0-身份证，2-外国护照，5-港澳居民来往内地通行证，6-台湾居民来往大陆通行证")
    private String legalCredentialType;
    @ApiModelProperty(value = "法人证件号码")
    private String legalCredentialNumber;
    @ApiModelProperty(value = "法人证件发证日,格式：yyyyMMdd")
    private String legalPersonIssDate;
    @ApiModelProperty(value = "法人证件到期日")
    private String legalPersonExpiryDate;
    @ApiModelProperty(value = "法人联系电话")
    private String legalPersonContactNumber;
    @ApiModelProperty(value = "法人邮箱")
    private String legalPersonEmail;
    @ApiModelProperty(value = "控股股东")
    private String shareholder;
    @ApiModelProperty(value = "实际控制人")
    private String controller;
    @ApiModelProperty(value = "实际收益人")
    private String beneficiary;
    @ApiModelProperty(value = "经办人姓名")
    private String consigneeName;
    @ApiModelProperty(value = "经办人证件类型")
    private String consigneeCredentialType;
    @ApiModelProperty(value = "经办人证件号码")
    private String consigneeCredentialNumber;
    @ApiModelProperty(value = "经办人证件开始日期")
    private String consigneeIssDate;
    @ApiModelProperty(value = "经办人证件结束日期")
    private String consigneeExpiryDate;
    @ApiModelProperty(value = "经办人手机号码")
    private String consigneeContactNumber;
    @ApiModelProperty(value = "控股人域")
    private ArrayList<ShareholderPart> shareholderPartsList;

    /**
     * 个体户开户域
     */
    @ApiModelProperty(value = "经营者姓名")
    private String managerName;
    @ApiModelProperty(value = "经营者证件类型")
    private String managerCredentialType;
    @ApiModelProperty(value = "经营者证件号码")
    private String managerCredentialNumber;
    @ApiModelProperty(value = "经营者证件发证日,格式：yyyyMMdd")
    private String managerIssDate;
    @ApiModelProperty(value = "经营者证件到期日,格式：yyyyMMdd")
    private String managerExpiryDate;
    @ApiModelProperty(value = "经营者手机号码")
    private String managerContactNumber;
    @ApiModelProperty(value = "经营者邮箱")
    private String managerEmail;
    @ApiModelProperty(value = "经营者身份证地址")
    private String managerCredentialAddress;
    @ApiModelProperty(value = "经营者职业")
    private String managerOccupation;
    @ApiModelProperty(value = "个体工商注册号码")
    private String retailerRegNumber;
    @ApiModelProperty(value = "个体工商字号")
    private String retailerName;
    @ApiModelProperty(value = "个体工商执照发证日")
    private String retailerLicenseIssDate;
    @ApiModelProperty(value = "个体工商执照到期日")
    private String retailerLicenseExpiryDate;
    @ApiModelProperty(value = "组成形式，10=个人经营，20=家庭经营")
    private String retailerFormation;
	/**
	 * 注：银行存管模式必填；常驻信息包括（国家、省、市、县、详细地址 ）
	 * 若填写地址为网址时，需将以下指定字符做转换，转换规则如下：
	 * &(逻辑与) &amp;	<(小于) &lt;	>(大于) &gt;
	 * "(双引号) &quot;	'(单引号) &apos;
	 * 例如：
	 * http://www.taobao.com?username=admin&password=cfca
	 * 需转换成
	 * http://www.taobao.com?username=admin&amp;password=cfca
	 */
	@ApiModelProperty(value = "经营地址")
    private String retailerAddress;
    @ApiModelProperty(value = "省份")
    private String retailerProvince;
    @ApiModelProperty(value = "城市")
    private String retailerCity;
    @ApiModelProperty(value = "区/县")
    private String retailerDistrict;
    @ApiModelProperty(value = "经营范围")
    private String retailerBusinessScope;

    /**
     * 绑定银行账户域
     */
    @ApiModelProperty(value = "银行账户绑定流水号")
    private String bindingTxSN;
    @ApiModelProperty(value = "绑定银行 ID")
    private String bankID;
    @ApiModelProperty(value = "银行账户号码")
    private String bankAccountNumber;
    @ApiModelProperty(value = "银行卡预留手机号码")
    private String bankPhoneNumber;
    @ApiModelProperty(value = "人民银行联行号")
    private String cNAPSCode;
    @ApiModelProperty(value = "分支行名称")
    private String branchName;
    @ApiModelProperty(value = "省份")
    private String bankProvince;
    @ApiModelProperty(value = "城市")
    private String bankCity;
}
