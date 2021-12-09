package com.sunyard.woopay.service.core.dto.req;

import com.sunyard.woopay.common.core.dto.Validate;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.StringUtils;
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
public class AcqRuleQueryDto implements Validate {

    @ApiModelProperty(value = "机构编号", required = true)
    private String merchantId;

    @Override
    public void validateParam() {
        if (StringUtils.isEmpty(merchantId)) {
            throw new ParamValidateMissException("MISS_ORGAN_ID", "机构编号不能为空");
        }
    }

    public static AcqRuleQueryDto build(String merchantId) {
        return new AcqRuleQueryDto(merchantId);
    }
}
