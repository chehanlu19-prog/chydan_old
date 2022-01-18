package com.sunyard.woopay.service.core.dto.req;

import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import com.sunyard.woopay.service.core.dto.DevcInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description:用户授信信息查询
 * @Auther: li.xiang
 * @create: 2021/11/22
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "用户授信信息查询")
public class CoreCreditQuotaQueryReqDto implements ApiReqContentDto {

    @NotNull
    @ApiModelProperty(value = "查询类型")
    private String queryType;

    @NotNull
    @ApiModelProperty(value = "用户号")
    private String userId;

	@ApiModelProperty(value = "订单号")
	private String orderId;

    @NotNull
	@ApiModelProperty(value = "ip及其他设备信息")
	private DevcInfo devcInfo;

    @Override
    public void validateParam() {
		ParamValidateUtils.validate(this);
    }

    public static CoreCreditQuotaQueryReqDto build(String queryType, String userId, String orderId, DevcInfo devcInfo) {
        return new CoreCreditQuotaQueryReqDto(queryType, userId,orderId,devcInfo);
    }
}
