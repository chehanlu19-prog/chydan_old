package com.sunyard.woopay.service.message.dto;

import com.sunyard.woopay.service.message.constant.enums.SmsRespCodeEnum;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author wd
 * @program: woopay
 * @description: 短信发送响应参数
 * @date 2022-01-12 10:08:31
 * @Version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "短信发送响应参数")
public class SmsRespDto {
     private String code;

     private String task_no;

}
