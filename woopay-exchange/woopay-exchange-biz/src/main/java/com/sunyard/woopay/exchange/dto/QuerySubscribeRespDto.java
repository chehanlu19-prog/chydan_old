package com.sunyard.woopay.exchange.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;


/**
 * @Description 订阅通知查询
 * @Author : ali.lv
 * @Date : 2022/01/10 16:33
 * @Version : 1.0
 */
@Data
@ApiModel(value = "订阅通知查询请求业务参数")
public class QuerySubscribeRespDto {

	/**
	 * 处理结果
	 */
	@ApiModelProperty(value="处理结果")
	private String result;

	/**
	 * 结果描述
	 */
	@ApiModelProperty(value="结果描述")
	private String resultMsg;

	/**
	 * 订阅通知列表
	 */
	@ApiModelProperty(value="订阅通知列表")
	private List<SubscribeList> subscribeList;

	@Data
	@ApiModel
	public static class SubscribeList{
		/**
		 * 订阅类型 1-小程序  2-公众号
		 */
		@ApiModelProperty(value="订阅类型")
		private String subscribeType;

		/**
		 * 通知模板ID
		 */
		@ApiModelProperty(value="通知模板ID")
		private String templateId;

		/**
		 * 订阅状态 1-订阅 2-取消订阅
		 */
		@ApiModelProperty(value="订阅状态")
		private String subscribeStatus;
	}



}
