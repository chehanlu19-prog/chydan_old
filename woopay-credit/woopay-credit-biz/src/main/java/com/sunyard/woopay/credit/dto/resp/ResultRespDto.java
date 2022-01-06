package com.sunyard.woopay.credit.dto.resp;

import com.sunyard.woopay.credit.sendFunder.FunderResponseContent;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @description:
 * @author: ali.lv
 * @create: 2021/12/9 2:14 下午
 **/
@Data
public class ResultRespDto  extends FunderResponseContent {

	//S-处理成功 F-处理失败
	@ApiModelProperty(value = "处理结果")
	private String result;

	@ApiModelProperty(value = "结果描述")
	private String resultMsg;
}
