package com.sunyard.woopay.service.core.dto.req;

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
public class OrganInfoQueryDto {

    /**
     * 机构类型
     */
    @ApiModelProperty(value = "结构类型", required = true)
    private String organType;

    @ApiModelProperty(value = "机构号", required = true)
    private String organId;

    public static OrganInfoQueryDto build(String organType, String organId) {
        return new OrganInfoQueryDto(organType, organId);
    }
}
