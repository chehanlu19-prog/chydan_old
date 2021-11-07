package com.sunyard.woopay.service.channel.dto.extend;/**
 * Created by L470 on 2019/2/24.
 */

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @Description 支付宝扩展字段（返佣标识等）
 * @Author caodaoqiang
 * @Date 2019/2/24 10:37
 * @Version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AliPayExtendParamsDto implements Serializable {

    /**
     * 系统商编号
     * 该参数作为系统商返佣数据提取的依据，请填写系统商签约协议的PID
     */
    private String sys_service_provider_id;

    /**
     * 行业数据回流信息, 详见：地铁支付接口参数补充说明
     */
    private String industry_reflux_info;

    /**
     * 卡类型
     */
    private String card_type;

}
