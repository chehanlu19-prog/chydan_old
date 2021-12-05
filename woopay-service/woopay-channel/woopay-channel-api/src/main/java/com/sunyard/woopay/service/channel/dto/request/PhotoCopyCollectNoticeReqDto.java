package com.sunyard.woopay.service.channel.dto.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName PhotoCopyCollectNoticeReqDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.request
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/5 9:44
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "影印件采集结果通知请求参数")
public class PhotoCopyCollectNoticeReqDto {

	@ApiModelProperty(value = "机构编号")
	private String institutionID;
	@ApiModelProperty(value = "原业务流水号")
	private String sourceTxSN;
	/**
	 * 交易编码：
	 * 4601=开户
	 * 4602=壹企付用户产品开通
	 * 4611=绑卡
	 * 4605=终端用户开用户
	 * 4606=终端用户开账户
	 * 4600=影印件审核结果通知
	 */
	@ApiModelProperty(value = "交易编码")
	private String sourceTxCode;
	@ApiModelProperty(value = "用户 ID")
	private String userID;
	/**
	 * 11=个人用户
	 * 12=企业用户
	 * 13=个体工商
	 */
	@ApiModelProperty(value = "用户类型")
	private String userType;
	@ApiModelProperty(value = "归属父级用户 ID")
	private String parentUserID;
	/**
	 * 18=被动已打款待验证
	 * 30=成功
	 * 40=失败
	 */
	@ApiModelProperty(value = "状态")
	private String status;
	/**
	 * 10=处理中
	 * 20=成功
	 * 30=失败
	 */
	@ApiModelProperty(value = "线下转账充值开通状态")
	private String transferChargeStatus;
	/**
	 * 10=处理中
	 * 20=成功
	 * 30=失败
	 */
	@ApiModelProperty(value = "绑卡状态")
	private String bindingStatus;
	@ApiModelProperty(value = "银行账户号码")
	private String bankAccountNumber;
	@ApiModelProperty(value = "银行存管")
	private String dBank;
	@ApiModelProperty(value = "电子账户名称")
	private String eAccountName;
	@ApiModelProperty(value = "电子账户号码")
	private String eAccountNumber;
	@ApiModelProperty(value = "银行账户绑定流水号")
	private String bindingTxSN;
	/**
	 * 驳回的影印件类型，以";"英文分号分隔；包含：
	 * 10=身份证人像面
	 * 11=身份证国徽面
	 * 20=统一社会信用代码证/营业执照
	 * 21=基本户开户证明
	 */
	@ApiModelProperty(value = "驳回的影印件类型")
	private String rejectImageType;
	/**
	 * 10=借记账户
	 * 20=贷记账户
	 */
	@ApiModelProperty(value = "实际卡类型")
	private String realCardType;
	@ApiModelProperty(value = "实际银行 ID")
	private String realBankID;
	@ApiModelProperty(value = "响应码")
	private String responseCode;
	@ApiModelProperty(value = "响应消息")
	private String responseMessage;

}
