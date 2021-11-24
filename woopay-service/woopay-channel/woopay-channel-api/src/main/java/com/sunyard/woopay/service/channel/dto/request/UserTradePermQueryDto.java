package com.sunyard.woopay.service.channel.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName UserTradePermQueryDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.request
 * @Description: 用户交易权限查询请求参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/24 11:20
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserTradePermQueryDto {

    private String institutionID;
    private String userID;
    private String authType;
}
