package com.sunyard.woopay.service.account.dto.detail;

import com.sunyard.woopay.service.account.dto.detail.info.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.Arrays;

/**
 * 进件请求详细数据
 *
 * @author daoq.c
 * @date 2021-03-20 19:57:58
 */
@Getter
@Setter
@ApiModel(value = "用户进件数据")
public class UserApplyDetailData {

    /**
     *  主体类型
     */
    @ApiModelProperty(value = "主体类型:个体工商和企业")
    private String organizationType;

    /**
     * 商户简称
     */
    @ApiModelProperty(value = "商户简称")
    private String shortName;

    /**
     * 营业执照信息
     */
    @ApiModelProperty(value = "营业执照信息")
    private BusinessLicenseInfo businessLicenseInfo;

    /**
     * 组织机构代码证
     */
    @ApiModelProperty(value = "组织机构代码证")
    private OrganizationCertInfo organizationCertInfo;

    /**
     * 税务登记证
     */
    @ApiModelProperty(value = "税务登记证")
    private TaxRegistrationCertInfo taxRegistrationCertInfo;

    /**
     * 绑定账户信息
     */
    @ApiModelProperty(value = "绑定账户信息")
    private SettleAcctInfo settleAcctInfo;

    /**
     * 法人证件信息
     */
    @ApiModelProperty(value = "法人证件信息")
    private LegalPersonIdCardInfo legalPersonIdCardInfo;

    /**
     * 联系人证件信息
     */
    @ApiModelProperty(value = "联系人证件信息")
    private ContactIdCardInfo contactIdCardInfo;

    /**
     * 企业信息
     */
    @ApiModelProperty(value = "企业信息")
    private BusinessInfo businessInfo;

    /**
     * 实际控制企业信息
     */
    @ApiModelProperty(value = "实际控制企业信息")
    private HoldingCompanyInfo holdingCompanyInfo;

    /**
     * 法人手机号
     */
    @ApiModelProperty(value = "法人手机号")
    private String legalPersonMobileMumber;

    /**
     * 联系人手机号
     */
    @ApiModelProperty(value = "联系人手机号")
    private String contactMobileNumber;

    /**
     * 联系人邮箱
     */
    @ApiModelProperty(value = "联系人邮箱")
    private String contactEmail;

    /**
     * 短信验证码
     */
    @ApiModelProperty(value = "短信验证码")
    private String smsCode;

    /**
     * 交易授权码
     */
    @ApiModelProperty(value = "交易授权码")
    private String password;

    /**
     * 自定义参数
     */
    @ApiModelProperty(value = "自定义参数")
    private String metadata;

    /**
     * 补充说明图片:最多可上传 5 张照片
     */
    @ApiModelProperty(value = "补充说明图片")
    private Arrays additionImgs;

    /**
     * 补充说明文字
     */
    @ApiModelProperty(value = "补充说明文字")
    private String additionDesc;

    /**
     * 手机号码
     */
    @ApiModelProperty(value = "手机号码")
    private String mobileNumber;

    /**
     * 证件信息
     */
    @ApiModelProperty(value = "证件信息")
    private IdCardInfo idCardInfo;
}
