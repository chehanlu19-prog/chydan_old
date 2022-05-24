package com.sunyard.woopay.credit.dto.req;

import com.baomidou.mybatisplus.annotation.TableId;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author taoye
 * @version 1.0
 * @desc 资方计费规则
 * @date 2022/5/22 20:23
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "资方计费规则")
public class CrFunderCntFeeRuleDto implements ApiReqContentDto {

	/**
	 * 当前页数
	 */
	@ApiModelProperty(value="当前页数")
	private Long current;

	/**
	 * 页面大小
	 */
	@ApiModelProperty(value="页面大小")
	private Long size;


	/**
	 * 主键
	 */
	@ApiModelProperty(value="主键")
	private Long id;

	/**
	 * 逻辑删除，0未删除，1已删除
	 */
	@ApiModelProperty(value="逻辑删除，0未删除，1已删除")
	private String deletedFlag;

	/**
	 * 资方编号
	 */
	@ApiModelProperty(value="资方编号")
	private String funderId;

	/**
	 * 资方名称
	 */
	@ApiModelProperty(value="资方名称")
	private String funderName;

	/**
	 * 拆蛋出资比例
	 */
	@ApiModelProperty(value="拆蛋出资比例")
	private BigDecimal depositRatio;

	/**
	 * 保证金预留比例
	 */
	@ApiModelProperty(value="保证金预留比例")
	private BigDecimal depositPrerevRatio;

	/**
	 * 资金充足率
	 */
	@ApiModelProperty(value="资金充足率")
	private BigDecimal depositAdequateRatio;

	/**
	 * 可用金额下限
	 */
	@ApiModelProperty(value="可用金额下限")
	private BigDecimal minUsableAmt;

	/**
	 * 息费费率
	 */
	@ApiModelProperty(value="息费费率")
	private BigDecimal interestRatio;

	/**
	 * 息费计费规则
	 */
	@ApiModelProperty(value="息费计费规则")
	private String interestRatioRule;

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

	@Override
	public void validateParam() {

	}
}
