package com.sunyard.woopay.credit.dto.req;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.credit.exception.IntoException;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * @Description:用户授信信息查询
 * @Auther: li.xiang
 * @create: 2021/11/22
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "用户授信信息查询")
public class CreditQuotaQueryReqDto implements ApiReqContentDto {

    @NotNull(message = "查询类型不能为空")
    @ApiModelProperty(value = "查询类型")
    private String queryType;

    @ApiModelProperty(value = "用户号")
    private String userId;

	@ApiModelProperty(value = "订单号")
	private String orderId;

	@ApiModelProperty(value = "ip及其他设备信息")
	private DevcInfo devcInfo;

    @Override
    public void validateParam() {
        IntoException.isEmpty("查询类型", queryType);
        IntoException.isEmpty("用户号", userId);
    }

    public static CreditQuotaQueryReqDto build(String queryType, String userId,String orderId,DevcInfo devcInfo) {
        return new CreditQuotaQueryReqDto(queryType, userId,orderId,devcInfo);
    }
}
