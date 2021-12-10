package com.sunyard.woopay.service.core.dto.req;

import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.Validate;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author jiy.fang
 * @description
 * @date 2021/12/6 10:39
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "机构名称查询")
public class OrganInfoQueryDto implements Validate {

    /**
     * 机构类型
     */
    @NotNull
    @ApiModelProperty(value = "结构类型", required = true)
    private String type;

    @NotNull
    @ApiModelProperty(value = "机构号", required = true)
    private String organId;

	@ApiModelProperty(value = "删除标记")
	private String deletedFlag;

    public static OrganInfoQueryDto build(String type, String organId, String deletedFlag) {
		return new OrganInfoQueryDto(type, organId, deletedFlag);
    }

	@Override
	public void validateParam() {
		ParamValidateUtils.validate(this);
	}
}
