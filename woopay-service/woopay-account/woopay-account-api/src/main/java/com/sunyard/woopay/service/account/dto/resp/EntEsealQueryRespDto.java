package com.sunyard.woopay.service.account.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description: 客户电子签章申请
 * @Auther: ali.lv
 * @create: 2022/03/28
 */
@Data
@ApiModel
public class EntEsealQueryRespDto {

	@ApiModelProperty("用户账号")
	private String account;

	@ApiModelProperty("姓名")
	private String userName;

	@ApiModelProperty("有效送达地址")
	private String address;

	@ApiModelProperty("电话")
	private String phoneNumber;

	@ApiModelProperty("统一社会信用代码")
	private String UnifiedSocialCreditCode;

	@ApiModelProperty("卖方收款⽅户名")
	private String acctName;

	@ApiModelProperty("分账账户收款⽅编号")
	private String acctNo;

	@ApiModelProperty("下载状态")
	private String downloadStatus;
}
