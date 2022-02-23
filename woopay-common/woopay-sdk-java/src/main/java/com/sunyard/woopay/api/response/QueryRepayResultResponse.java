package com.sunyard.woopay.api.response;

import com.sunyard.woopay.api.WoopayResponseContent;
import com.sunyard.woopay.api.dto.RepayOrderInfoDto;
import lombok.Data;

import java.util.List;

/**
 * @author ：hwx
 * @date ：Created in 2022/2/23
 * @description：还款结果查询（支持合并还款）响应参数
 * @modified By：
 * @version: 1.0
 */
@Data
public class QueryRepayResultResponse  extends WoopayResponseContent {

    /**
     * 处理结果
     */
    private String result;

    /**
     * 结果描述
     */
    private String resultMsg;

    private List<RepayOrderInfoDto> orderInfoList;
}
