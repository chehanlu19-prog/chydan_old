package com.sunyard.woopay.service.channel.dto.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;

/**
 * @ClassName BankAccountBindQueryResDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.response
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/25 16:25
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "绑定银行账户查询响应参数")
public class BankAccountBindQueryResDto {

    @ApiModelProperty(value = "用户 ID")
    private String userID;
    @ApiModelProperty(value = "银卡账户列表，出现0…n 次")
    private ArrayList<BankAccount> BankAccountList;
}
