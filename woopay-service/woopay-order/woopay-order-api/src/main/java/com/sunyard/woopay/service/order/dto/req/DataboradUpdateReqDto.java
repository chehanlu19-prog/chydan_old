package com.sunyard.woopay.service.order.dto.req;

import com.sunyard.woopay.common.core.dto.BaseReqContentDto;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.data.entity.DataboardCusum;
import com.sunyard.woopay.data.entity.DataboardFinanceControl;
import com.sunyard.woopay.data.entity.DataboardMchDetail;
import com.sunyard.woopay.service.order.exception.OrderException;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Description:更新看板信息DTO
 * @Auther: ali.lv
 * @create: 2022/05/05
 */
@Data
@ApiModel
public class DataboradUpdateReqDto implements BaseReqContentDto {

	@ApiModelProperty(value="金融监控数据")
	private List<DataboardFinanceControl> financeControlList;

	@ApiModelProperty(value="商户数据")
	private List<DataboardMchDetail>  databoardMchDetail;

	@ApiModelProperty(value="累计数据")
	private DataboardCusum databoardCusum;

	@Override
	public void validateParam() {

	}
}
