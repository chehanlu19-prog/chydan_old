package com.sunyard.woopay.service.channel.dto.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName UserAccountQueryDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.request
 * @Description: 用户账户明细查询请求参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/24 10:43
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "用户账户明细查询请求参数")
public class UserAccountQueryDto {

    @ApiModelProperty(value = "机构编号")
    private String institutionID;
    @ApiModelProperty(value = "用户 ID")
    private String userID;
    @ApiModelProperty(value = "开始日期，格式：yyyyMMdd")
    private String startDate;
    @ApiModelProperty(value = "结束日期，格式：yyyyMMdd 注：开始日期和结束日期不得大于 7 个自然日")
    private String endDate;
    @ApiModelProperty(value = "分页号")
    private String pageIndex;
    @ApiModelProperty(value = "分页大小，注：最大 100 条")
    private String pageSize;
}
