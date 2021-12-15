package com.sunyard.woopay.service.order.dto;

import com.sunyard.woopay.service.account.dto.req.BookBatchQueryReqDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description:
 * @Auther: li.xiang
 * @create: 2021/12/11
 */
@Data
@ApiModel
public class ElecBookDetail {

	@ApiModelProperty("商户收款户")
	private BookBatchQueryReqDto.ElecBookReqDto  mchRecvElecBook;

	@ApiModelProperty("商户退款备付金")
	private BookBatchQueryReqDto.ElecBookReqDto  mchRefundElecBook;

	@ApiModelProperty("平台收款账户")
	private BookBatchQueryReqDto.ElecBookReqDto  platRecvElecBook;

	@ApiModelProperty("资方账户")
	private BookBatchQueryReqDto.ElecBookReqDto  funderElecBook;

}
