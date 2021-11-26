package com.sunyard.woopay.service.channel.dto.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @ClassName UserAccountQueryResDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.response
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/25 16:13
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "用户账户明细查询响应参数")
public class UserAccountQueryResDto {

    @ApiModelProperty(value = "机构编号")
    private String institutionID;
    @ApiModelProperty(value = "用户 ID")
    private String userID;
    @ApiModelProperty(value = "姓名")
    private String userName;
    @ApiModelProperty(value = "用户类型：11=个人 12=企业 13 个体工商")
    private String userType;
    @ApiModelProperty(value = "电子账户号码")
    private String eAccountNumber;
    @ApiModelProperty(value = "记录总条数")
    private String totalCount;
    @ApiModelProperty(value = "记录总页数")
    private String totalPage;
    @ApiModelProperty(value = "当前页码")
    private String currentPage;
    private List<Item> itemList;
}
