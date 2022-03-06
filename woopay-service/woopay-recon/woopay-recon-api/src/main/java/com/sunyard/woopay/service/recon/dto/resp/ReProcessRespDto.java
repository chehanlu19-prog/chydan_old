package com.sunyard.woopay.service.recon.dto.resp;

import com.sunyard.woopay.service.recon.entity.ReProcessLog;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 对账流程响应参数
 * @date 2022-03-04 16:39:02
 * @Version 1.0
 */
@Data
public class ReProcessRespDto extends ReProcessLog {

	private String errorMsg;
}
