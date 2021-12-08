package com.sunyard.woopay.service.core.dto.resp;

import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author jiy.fang
 * @description
 * @date 2021/12/8 13:57
 */

@Data
@ApiModel("机构业务配置信息返回")
public class OrganBizConfResultDto {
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
	 * 收单通道编号
	 */
	@ApiModelProperty(value="收单通道编号")
	private String galleryId;
	/**
	 * 支付渠道
	 */
	@ApiModelProperty(value="支付渠道")
	private String bizChannel;
	/**
	 * 支付方式编号
	 */
	@ApiModelProperty(value="支付方式编号")
	private String payMethId;
	/**
	 * 优先顺序
	 */
	@ApiModelProperty(value="优先顺序")
	private String sort;
	/**
	 * 状态
	 */
	@ApiModelProperty(value="状态")
	private String status;
	/**
	 * 删除标记
	 */
	@ApiModelProperty(value="删除标记")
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
	private LocalDateTime uodatedTime;
}
