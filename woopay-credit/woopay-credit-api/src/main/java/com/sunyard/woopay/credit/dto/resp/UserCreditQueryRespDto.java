package com.sunyard.woopay.credit.dto.resp;

import com.baomidou.mybatisplus.annotation.TableId;
import com.sunyard.woopay.common.core.annotation.MaxLength;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @description:用户授信信息查询出参数
 * @author: ali.lv
 * @create: 2022/4/28 3:38 下午
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserCreditQueryRespDto{

	@ApiModelProperty(value="客户号")
	private String customerId;

	@ApiModelProperty(value="客户名")
	private String customerName;

	@ApiModelProperty(value="商户编号")
	private String merchantId;

	@ApiModelProperty(value="商户名称")
	private String merchantName;

	@ApiModelProperty(value="资方编号")
	private String funderId;

	@ApiModelProperty(value="资方名称")
	private String funderName;

	@ApiModelProperty(value="支付场景")
	private String payScenes;

	@ApiModelProperty(value="业务渠道")
	private String bizChannel;

	@ApiModelProperty(value="默认授信额度")
	private BigDecimal defaultQuota;

	@ApiModelProperty(value="指定授信额度")
	private BigDecimal specifyQuota;

	@ApiModelProperty(value="可用额度")
	private BigDecimal usableQuota;

	@ApiModelProperty(value="冻结额度")
	private BigDecimal freezeQuota;

	@ApiModelProperty(value="可透支额度")
	private BigDecimal overQuota;

	@ApiModelProperty(value="授信时间")
	private LocalDateTime creditTime;

	@ApiModelProperty(value="授信状态")
	private String creditStatus;

	@ApiModelProperty(value="状态")
	private String status;

	@ApiModelProperty(value="生效时间")
	private LocalDateTime effectTime;

	@ApiModelProperty(value="失效时间")
	private LocalDateTime invalidTime;

	@ApiModelProperty(value="顺序号")
	private String seqNo;

	@ApiModelProperty(value="拓展字段")
	private Object extendField;

	@ApiModelProperty(value="星级")
	private String starLevel;

	@ApiModelProperty(value="创建时间")
	private LocalDateTime createdTime;

	@ApiModelProperty(value="修改时间")
	private LocalDateTime updatedTime;
}