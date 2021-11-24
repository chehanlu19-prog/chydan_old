package com.sunyard.woopay.service.channel.cpcn.dto.response;

import com.sunyard.woopay.service.channel.cpcn.dto.CommonResHead;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;
import payment.api.tx.gatheringaccredit.Tx2751Response;

/**
 * @ClassName Tx7704ResDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.cpcn.dto.response
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Version: V1.0
 */
@Data
@XStreamAlias("Response")
public class Tx2751ResDto {

    @XStreamAlias("Head")
    private CommonResHead commonResHead;
    @XStreamAlias("Body")
    private Tx2751Response tx2751Response;
}
