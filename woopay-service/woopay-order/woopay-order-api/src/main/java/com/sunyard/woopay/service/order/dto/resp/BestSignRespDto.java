package com.sunyard.woopay.service.order.dto.resp;

import com.sunyard.woopay.common.core.dto.BaseReqContentDto;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import org.apache.poi.ss.formula.functions.T;

/**
 * @Description: 上上签接口返回
 * @Auther: ali.lv
 * @create: 2022/03/28
 */
@Data
@ApiModel
public class BestSignRespDto implements BaseReqContentDto {


	private String errno;

	private String cost;

	private T data;

	private String errmsg;



	@Override
	public void validateParam() {

	}
}
