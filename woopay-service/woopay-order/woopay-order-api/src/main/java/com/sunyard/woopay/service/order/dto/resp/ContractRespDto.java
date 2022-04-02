package com.sunyard.woopay.service.order.dto.resp;

import lombok.Data;

import java.io.OutputStream;

/**
 * @author ：hwx
 * @date ：Created in 2022/3/31 10:10
 * @description：合同下载返回参数
 * @modified By：
 * @version:
 */

@Data
public class ContractRespDto {
    private String result;

    private String resultMsg;

    private String fileName;

    private String pdfBase;

}
