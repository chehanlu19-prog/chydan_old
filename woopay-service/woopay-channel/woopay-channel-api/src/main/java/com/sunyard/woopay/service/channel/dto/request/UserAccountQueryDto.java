package com.sunyard.woopay.service.channel.dto.request;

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
public class UserAccountQueryDto {

    private String institutionID;
    private String userID;
    private String startDate;
    private String endDate;
    private String pageIndex;
    private String pageSize;
}
