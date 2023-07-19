package com.sunyard.woopay.service.core.dto.resp;

import com.sunyard.woopay.common.core.annotation.MaxLength;
import com.sunyard.woopay.common.core.annotation.Pattern;
import com.sunyard.woopay.common.core.annotation.RangeLength;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Description:机构信息返回参数
 * User: li.xiang
 * Date:2023/5/12 17:01
 */
@Data
public class CoreOrganInfoRespDto {
	/**
	 * 编号
	 */
	@ApiModelProperty(value="编号")
	private String organId;
	/**
	 * 类型
	 */
	@ApiModelProperty(value="类型 M-商户 P-平台 F-资方")
	private String type;
	/**
	 * 名称
	 */
	@ApiModelProperty(value="名称")
	@MaxLength(128)
	private String name;
	/**
	 * 级别
	 */
	@ApiModelProperty(value="级别")
	private String level;
	/**
	 * 星级
	 */
	@ApiModelProperty(value="星级")
	private String starLevel;
	/**
	 * 唯一识别号
	 */
	@ApiModelProperty(value="唯一识别号")
	@RangeLength(min = 32,max = 32)
	private String uniqueId;
	/**
	 * 联系人
	 */
	@ApiModelProperty(value="联系人")
	@MaxLength(50)
	private String contactPerson;
	/**
	 * 联系人手机号
	 */
	@ApiModelProperty(value="联系人手机号")
	@RangeLength(min = 11, max = 11)
	@Pattern(regexp = "^[1][3,4,5,6,7,8,9][0-9]{9}$", message = "手机号格式有误")
	private String contactPersonPhone;
	/**
	 * 状态
	 */
	@ApiModelProperty(value="状态")
	private String status;

	/**
	 * 开户状态
	 */
	@ApiModelProperty(value="开户状态 0-未开户，1-已开户")
	private String acctStatus;
	/**
	 * 删除标记
	 */
	@ApiModelProperty(value="删除标记 0-未删除，1-删除")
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
	 * 用户类型
	 */
	@ApiModelProperty(value="用户类型：01-个体工商户 00-企业用户")
	private String userType;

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
