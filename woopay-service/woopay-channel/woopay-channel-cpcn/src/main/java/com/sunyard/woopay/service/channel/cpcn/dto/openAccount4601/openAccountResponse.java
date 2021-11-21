package com.sunyard.woopay.service.channel.cpcn.dto.openAccount4601;

import com.sunyard.woopay.service.channel.cpcn.dto.CommonResHead;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @ClassName openAccountResponse
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.cpcn.dto.openAccount4601
 * @Description: TODO
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/21 15:12
 * @Version: V1.0
 */
@Data
@XStreamAlias(value = "Response")
public class openAccountResponse {

    @XStreamAlias("Head")
    private CommonResHead commonResHead;
    @XStreamAlias("Body")
    private openAccountResBody openAccountResBody;
}
