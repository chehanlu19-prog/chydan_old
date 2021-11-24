package com.sunyard.woopay.service.channel.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName BankAccountBindQueryDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.request
 * @Description: 绑定银行账户查询请求参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/24 10:49
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BankAccountBindQueryDto {

    private String institutionID;
    private String userID;
}
