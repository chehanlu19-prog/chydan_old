package com.sunyard.woopay.service.channel.cpcn.dto.cardBind4613;

import com.sunyard.woopay.service.channel.cpcn.dto.BaseRequest;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @ClassName CardBindRequest
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.cpcn.dto.cardBind4611
 * @Description: 绑卡请求参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/21 15:27
 * @Version: V1.0
 */
@Data
@XStreamAlias(value = "Request")
public class CardBindConfRequest extends BaseRequest {
    /**
     * 报文体
     */
    @XStreamAlias("Body")
    private CardBindConfReqBody cardBindConfReqBody;

    public CardBindConfRequest(CardBindConfReqBody cardBindConfReqBody, String url){
        super("4613", url);
        this.cardBindConfReqBody = cardBindConfReqBody;
    }
}
