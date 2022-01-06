package com.sunyard.woopay.service.core.dto.req;

import com.sunyard.woopay.common.core.annotation.NotNull;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author jiy.fang
 * @description
 * @date 2021/12/8 16:11
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "通道编号查询")
public class AcqRuleQueryDto {

	@NotNull
    @ApiModelProperty(value = "机构编号", required = true)
    private String merchantId;

    public static AcqRuleQueryDto build(String merchantId) {
        return new AcqRuleQueryDto(merchantId);
    }
}
