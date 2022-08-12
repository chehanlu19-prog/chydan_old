package com.sunyard.woopay.service.core.dto.resp;

import lombok.Data;

/**
 * @author ：hwx
 * @date ：Created in 2022/7/13 16:12
 * @description：
 * @modified By：
 * @version:
 */
@Data
public class EidTokenRespDto {

    private String eidToken;

    private String requestId;

    private String url;

//    private Error error;
}
//@Data
//class Error{
//    private String code;
//
//    private String message;
//}
