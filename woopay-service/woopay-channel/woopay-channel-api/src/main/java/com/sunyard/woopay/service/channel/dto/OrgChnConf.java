package com.sunyard.woopay.service.channel.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 网关渠道配置
 * @date 2021-03-29 17:24:38
 * @Version 1.0
 */
@Data
public class OrgChnConf {


	/**
	 * 公共部分
	 */
	@ApiModelProperty(value="商户的appId")
	private String appId;

	@ApiModelProperty(value="签名方式")
	private String signType;

	@ApiModelProperty(value="通知地址")
	private String notifyUrl;

	@ApiModelProperty(value="系统编号")
	private String bizSysId;

	@ApiModelProperty(value="渠道编号")
	private String gateChnId;



	/**
	 * 微信部分
	 */
	@ApiModelProperty(value="模式：A-普通商户 B-服务商")
	private String modeType;

	@ApiModelProperty(value="服务商商户号")
	private String chnMchId;

	@ApiModelProperty(value="普通商户号（二级商户号）")
	private String wxMchId;

	@ApiModelProperty(value="密钥因子")
	private String certKey;

	@ApiModelProperty(value="证书存储目录")
	private String certPath;

	@ApiModelProperty(value="系统商编号")
	private String sysProviderId;

	/**
	 * 支付宝部分
	 */
	@ApiModelProperty(value="渠道公钥")
	private String chnPubKey;

	@ApiModelProperty(value="系统私钥")
	private String ourPriKey;

	@ApiModelProperty(value="公用回传参数")
	private String passbackParams;

	@ApiModelProperty(value="应用类型：A-三方应用 B-自研型应用")
	private String appType;

	@ApiModelProperty(value="应用授权码")
	private String appAuthToken;







}
