package com.sunyard.woopay.service.account.dto.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.List;

/**
 * @author taoye
 * @version 1.0
 * @desc 获取收付款双方的账簿和卡信息
 * @date 2022/5/29 23:37
 */
@Data
public class BookAndCardRespDto {

	@ApiModelProperty(value = "页面展示的账簿和卡号信息")
	private List<String> bookAndCards;

	@ApiModelProperty(value = "卡号,类型，序号，名称")
	private List<PayeeAndPayeeRespDto> payeeAndPayeeDto;

}
