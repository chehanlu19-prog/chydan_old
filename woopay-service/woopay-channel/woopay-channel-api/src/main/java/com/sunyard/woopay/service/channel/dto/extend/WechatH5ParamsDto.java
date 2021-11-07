package com.sunyard.woopay.service.channel.dto.extend;/**
 * Created by L470 on 2019/2/24.
 */

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @Description 微信H5支付扩展字段
 * @Author caodaoqiang
 * @Date 2019/2/24 10:37
 * @Version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class WechatH5ParamsDto implements Serializable {

    //场景类型
    private String type;

    //WAP网站URL地址
    private String wap_url;

    //WAP 网站名
    private String wap_name;

}
