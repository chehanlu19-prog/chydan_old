package com.sunyard.woopay.service.core.dto.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Description:
 * User: li.xiang
 * Date:2023/5/12 14:40
 */
@Data
public class CoreStoreInfoRespDto {

	/**
	 * 编号
	 */
	@ApiModelProperty(value="编号")
	private String id;

	/**
	 * 机构编号
	 */
	@ApiModelProperty(value="机构编号")
	private String organId;

	/**
	 * 部门编号
	 */
	@ApiModelProperty(value="部门编号")
	private String deptId;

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
	 * 门店地址
	 */
	@ApiModelProperty(value="门店地址")
	private String storeAddr;

	/**
	 * 门店电话
	 */
	@ApiModelProperty(value="门店电话")
	private String storePhone;

	/**
	 * 门店联系人
	 */
	@ApiModelProperty(value="门店联系人")
	private String contactPerson;

	/**
	 * 门店联系人手机号
	 */
	@ApiModelProperty(value="门店联系人手机号")
	private String contactPersonPhone;

	/**
	 * 状态：00-正常 01-关闭
	 */
	@ApiModelProperty(value="状态：00-正常 01-关闭")
	private String status;

	/**
	 * 删除标记：0 正常 1 删除
	 */
	@ApiModelProperty(value="删除标记：0 正常 1 删除")
	private String deletedFlag;

	/**
	 * 创建时间
	 */
	@ApiModelProperty(value="创建时间")
	private LocalDateTime createdTime;

	/**
	 * 更新时间
	 */
	@ApiModelProperty(value="更新时间")
	private LocalDateTime updatedTime;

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
