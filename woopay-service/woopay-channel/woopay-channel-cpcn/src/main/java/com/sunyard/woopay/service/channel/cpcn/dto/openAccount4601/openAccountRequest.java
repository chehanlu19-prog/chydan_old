package com.sunyard.woopay.service.channel.cpcn.dto.openAccount4601;

import com.sunyard.woopay.service.channel.cpcn.dto.BaseRequest;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @ClassName openAccountRequest
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.cpcn.dto.openAccount4601
 * @Description: 开户请求传参
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/21 14:14
 * @Version: V1.0
 */
@Data
@XStreamAlias("Request")
public class openAccountRequest extends BaseRequest {
    /**
     * 报文体
     */
    @XStreamAlias("Body")
    private openAccountReqBody openAccountReqBody;

    public openAccountRequest(openAccountReqBody openAccountReqBody,String url){
        super("4601", url);
        this.openAccountReqBody = openAccountReqBody;
    }
}