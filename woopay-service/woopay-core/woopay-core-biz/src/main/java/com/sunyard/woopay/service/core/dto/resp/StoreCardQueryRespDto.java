package com.sunyard.woopay.service.core.dto.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Description:查询门店卡片信息返回参数
 * User: li.xiang
 * Date:2023/5/12 14:40
 */
@Data
public class StoreCardQueryRespDto {

	/**
	 * 编号
	 */
	@ApiModelProperty(value="编号")
	private String id;

	/**
	 * 机构编号
	 */
	@ApiModelProperty(value="机构编号")
	private String merchantId;

	/**
	 * 机构名称
	 */
	@ApiModelProperty(value="机构名称")
	private String merchantName;

	/**
	 * 门店编号
	 */
	@ApiModelProperty(value="门店编号")
	private String storeId;

	/**
	 * 门店名称
	 */
	@ApiModelProperty(value="门店名称")
	private String storeName;

	/**
	 * 门店电话
	 */
	@ApiModelProperty(value="门店电话")
	private String storePhone;

	/**
	 * 状态：00-正常 01-关闭
	 */
	@ApiModelProperty(value="状态：00-正常 01-关闭")
	private String status;

	/**
	 * 静态码标记 0-未生成 1-已生成
	 */
	@ApiModelProperty(value = "静态码标记 0-未生成 1-已生成")
	private String staticCodeFlag;

	/**
	 * 卡片编号
	 */
	@ApiModelProperty(value="卡片编号")
	private Long cardId;

	/**
	 * 卡片名称
	 */
	@ApiModelProperty(value="卡片名称")
	private String cardName;

	/**
	 * 内容库编号
	 */
	@ApiModelProperty(value="内容库编号")
	private Long contentLibraryId;

	/**
	 * 内容库名称
	 */
	@ApiModelProperty(value="内容库名称")
	private String contentLibraryName;

	/**
	 * 静态二维码路径
	 */
	@ApiModelProperty(value="静态二维码路径")
	private String staticCodeUrl;
}
