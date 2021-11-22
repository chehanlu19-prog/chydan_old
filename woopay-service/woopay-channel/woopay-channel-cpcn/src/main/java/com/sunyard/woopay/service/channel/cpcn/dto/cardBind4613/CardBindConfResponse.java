package com.sunyard.woopay.service.channel.cpcn.dto.cardBind4613;

import com.sunyard.woopay.service.channel.cpcn.dto.CommonResHead;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @ClassName CardBindResponse
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.cpcn.dto.cardBind4611
 * @Description: 绑卡请求参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/21 15:37
 * @Version: V1.0
 */
@Data
@XStreamAlias(value = "Response")
public class CardBindConfResponse {

    @XStreamAlias("Head")
    private CommonResHead commonResHead;
    @XStreamAlias("Body")
    private CardBindConfResBody cardBindConfResBody;
}
