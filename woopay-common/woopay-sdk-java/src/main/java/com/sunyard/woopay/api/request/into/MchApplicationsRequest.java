package com.sunyard.woopay.api.request.into;

import com.sunyard.woopay.api.WoopayRequestContent;
import com.sunyard.woopay.api.response.into.MchApplicationsResponse;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Arrays;

/**
 * @Description 二级商户进件
 * @Author : diao.w
 * @Date : 2021/1/19 14:20
 * @Version : 1.0
 */
@Data
public class MchApplicationsRequest implements WoopayRequestContent<MchApplicationsResponse> {

    /**
     * 请求唯一编号
     */
	private String reqApplyId;

	/**
	 * 主体类型
	 */
	private String organizationType;

	/**
	 * 商户简称
	 */
	private String shortName;

	/**
	 * 营业执照信息
	 */
	private BusinessLicense businessLicense;

	/**
	 * 组织机构代码证
	 */
	private OrganizationCert organizationCert;

	/**
	 * 税务登记证
	 */
	private TaxRegistrationCert taxRegistrationCert;

	/**
	 * 绑定账户信息
	 */
	private SettleAcct settleAcct;

	/**
	 * 法人证件信息
	 */
	private LegalPersonIdCard legalPersonIdCard;

	/**
	 * 联系人证件信息
	 */
	private ContactIdCard contactIdCard;

	/**
	 * 法人手机号
	 */
	private String legalPersonMobileNumber;

	/**
	 * 短信验证码
	 */
	private String smsCode;

	/**
	 * 联系人手机号
	 */
	private String contactMobileNumber;

	/**
	 * 联系人邮箱
	 */
	private String contactEmail;

	/**
	 * 企业信息
	 */
	private BusinessInfo businessInfo;

	/**
	 * 实际控制企业信息
	 */
	private HoldingCompany holdingCompany;

	/**
	 * 补充说明图片
	 */
	private Arrays additionImgs;


	private String additionDesc;

	/**
	 * 交易授权码
	 */
	private String password;

	/**
	 * 自定义参数
	 */
	private Object metadata;

	/**
	 * 系统Id
	 */
	private String bizSysId;

	/**
	 * 用户Id
	 */
	private String bizUserId;

	/**
	 * 是否设置为默认收款户
	 */
	private String defaultFlag;

	/**
	 * 账户路由编号
	 */
	private String accountRouteId;

    @Override
    public String getTxnCode() {
        return "AI0004";
    }

    @Override
    public String getUrl() {
        return "/into/mchApplications";
    }

    @Override
    public Class<MchApplicationsResponse> getResponseClass() {
        return MchApplicationsResponse.class;
    }

    @Override
    public void validateParam() {

    }

    @Data
	@AllArgsConstructor
	@NoArgsConstructor
    public static class IdCard {
		private String copy;
		private String national;
		private String name;
		private String number;
		private String validTime;
	}

	@Data
	@AllArgsConstructor
	@NoArgsConstructor
	public static class BusinessLicense {
		private String copy;
		private String number;
		private String companyName;
		private String companyAddress;
		private String validTime;
	}

	@Data
	@AllArgsConstructor
	@NoArgsConstructor
	public static class OrganizationCert {
		private String copy;
		private String number;
		private String validTime;
	}

	@Data
	@AllArgsConstructor
	@NoArgsConstructor
	public static class TaxRegistrationCert {
		private String copy;
		private String number;
	}

	@Data
	@AllArgsConstructor
	@NoArgsConstructor
	public static class LegalPersonIdCard {
		private String name;
		private String type;
		private String copy;
		private String national;
		private String number;
		private String validTime;
	}

	@Data
	@AllArgsConstructor
	@NoArgsConstructor
	public static class ContactIdCard {
		/**
		 *  联系人姓名
		 */
		private String name;

		/**
		 * 联系人证件类型
		 */
		private String type;

		/**
		 * 联系人证件人像面照片
		 */
		private String copy;

		/**
		 * 联系人证件国徽面照片
		 */
		private String national;

		/**
		 * 联系人证件号码
		 */
		private String number;

		/**
		 * 联系人证件有效期
		 */
		private String validTime;
	}

	@Data
	@AllArgsConstructor
	@NoArgsConstructor
	public static class BusinessInfo {
		private String type;
		private String subType;
		private String economy;
		private String scale;
	}

	@Data
	@AllArgsConstructor
	@NoArgsConstructor
	public static class HoldingCompany {
		/**
		 * 股东类型
		 */
		private String type;

		/**
		 * 实际控制企业名称
		 */
		private String name;

		/**
		 * 实际控制企业营业执照号
		 */
		private String licenseNumber;

		/**
		 * 实际控制企业营业期限
		 */
		private String licenseValidTime;
	}
}
