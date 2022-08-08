package com.sunyard.woopay.service.core.sendFunder.dto;

import com.sunyard.woopay.service.core.sendFunder.FunderResponseContent;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @description:
 * @author: ali.lv
 * @create: 2021/12/9 1:43 下午
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CustInComeRespDto extends FunderResponseContent {

	@ApiModelProperty(value = "处理结果")
	private String result;

	@ApiModelProperty(value = "结果描述")
	private String resultMsg;

	@ApiModelProperty(value = "成功")
	private String success;

	//处理成功为空时默认使用chydan平台评估额度 处理成功有值时以该值为用户额度
	@ApiModelProperty(value = "授信额度")
	private String defaultQuota;
}
