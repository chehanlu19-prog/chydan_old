package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.annotation.Amount;
import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.annotation.Pattern;
import com.sunyard.woopay.common.core.annotation.RangeLength;
import com.sunyard.woopay.common.core.constant.regEx.Regulars;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author ：hwx
 * @date ：Created in 2022/4/27 15:08
 * @description：营销池资金释放请求业务参数
 * @modified By：
 * @version: 1.0
 */
@Data
@ApiModel(value = "营销池资金释放请求业务参数")
public class MktReleaseReqDto implements ApiReqContentDto {


    /**
     * 机构编号
     */
    @NotNull
    @Pattern(regexp = Regulars.regEx2)
    @RangeLength(max = 64)
    @ApiModelProperty(value="机构编号")
    private String organId;

    /**
     * 营销池id
     */
    @NotNull
    @Pattern(regexp = Regulars.regEx2)
    @RangeLength(max = 64)
    @ApiModelProperty(value="营销池id")
    private String mktId;

    /**
     * 申请额度
     */
    @NotNull
    @Amount
    @ApiModelProperty(value = "释放额度")
    private String releaseAmount;

    @Override
    public void validateParam() {
        ParamValidateUtils.validate(this);

    }
}
