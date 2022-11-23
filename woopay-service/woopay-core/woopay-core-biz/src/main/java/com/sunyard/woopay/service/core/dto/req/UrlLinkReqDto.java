package com.sunyard.woopay.service.core.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @description:微信获取access_token请求参数
 * @author: ali.lv
 * @create: 2022/03/10 3:01 下午
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UrlLinkReqDto {

	@ApiModelProperty(value="接口调用凭证")
	private String access_token;

	@ApiModelProperty(value="小程序首页路径")
	private String path;

	@ApiModelProperty(value="通过 URL Link 进入小程序时的query")
	private String query;

	//正式版为 "release"，体验版为"trial"，开发版为"develop"，仅在微信外打开时生效。
	@ApiModelProperty(value="要打开的小程序版本")
	private String env_version;

	@ApiModelProperty(value="小程序 URL Link 失效类型")
	private int expire_type;

	//到期失效的 URL Link 的失效时间，为 Unix 时间戳。生成的到期失效 URL Link 在该时间前有效。最长有效期为30天。expire_type 为 0 必填
	@ApiModelProperty(value="到期失效的 URL Link 的失效时间")
	private int expire_time;

	//到期失效的URL Link的失效间隔天数。生成的到期失效URL Link在该间隔时间到达前有效。最长间隔天数为30天。expire_type 为 1 必填
	@ApiModelProperty(value="到期失效的URL Link的失效间隔天数")
	private String expire_interval;

	//云开发静态网站自定义 H5 配置参数，可配置中转的云开发 H5 页面。不填默认用官方 H5 页面
	@ApiModelProperty(value="云开发静态网站自定义 H5 配置参数")
	private CloudBase cloud_base;

	@Data
	public static class CloudBase{

		@ApiModelProperty(value="云开发环境")
		private String env;

		@ApiModelProperty(value="静态网站自定义域名，不填则使用默认域名")
		private String domain;

		@ApiModelProperty(value="云开发静态网站 H5 页面路径，不可携带 query")
		private String path;

		@ApiModelProperty(value="云开发静态网站 H5 页面 query 参数，最大 1024 个字符，只支持数字，大小写英文以及部分特殊字符：`!#$&'()*+,/:;=?@-._~%``")
		private String query;

		@ApiModelProperty(value="第三方批量代云开发时必填，表示创建该 env 的 appid （小程序/第三方平台）")
		private String resource_appid;
	}

}
