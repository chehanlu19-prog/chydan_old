package com.sunyard.woopay.credit.dto.resp;

import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @Description:用户授信信息查询
 * @Auther: li.xiang
 * @create: 2021/11/22
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreditQuotaQueryRespDto extends ApiRespContentDto implements Serializable {

	@ApiModelProperty(value="默认授信额度")
	private String defaultQuota;

//	@ApiModelProperty(value="指定授信额度")
//	private String specifyQuota;

	@ApiModelProperty(value="可用额度")
	private String usableQuota;

	/*@ApiModelProperty(value="是否可分期")
	private String canStage;*/


//	@ApiModelProperty(value="可透支额度")
//	private String overQuota;
//
//	@ApiModelProperty(value="授信时间")
//	private String creditTime;

	/**
	 * 00 待授信
	 * 01 授信中
	 * 02 授信成功通知资金方失败
	 * 03 已授信
	 * 04 授信失败
	 */
//	@ApiModelProperty(value="授信状态")
//	private String creditStatus;

	/**
	 * 00 正常
	 * 01 注销
	 */
//	@ApiModelProperty(value="状态")
//	private String status;
//
//	@ApiModelProperty(value="顺序号")
//	private String seqNo;
//
//	@ApiModelProperty(value="生效时间")
//	private String effectTime;
//
//	@ApiModelProperty(value="失效时间")
//	private String invalidTime;
//
//	@ApiModelProperty(value="创建时间")
//	private String createdTime;
//
//	@ApiModelProperty(value="修改时间")
//	private String updatedTime;
}
