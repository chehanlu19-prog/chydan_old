//package com.sunyard.woopay.service.channel.factory;
//
//import com.sunyard.woopay.common.core.constant.enums.GateChnTypeEnum;
//import com.sunyard.woopay.service.channel.feign.ChannelFeign;
//import lombok.AllArgsConstructor;
//import lombok.NoArgsConstructor;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Qualifier;
//import org.springframework.stereotype.Service;
//
//import java.util.Map;
//
///**
// * @author Nemo
// * @description TODO
// * @createTime 2021/7/10 17:09
// */
//@Service
//@AllArgsConstructor
//@NoArgsConstructor
//public class ChannelFeignFactory {
//
//    @Autowired
//    @Qualifier
//    private Map<String, ChannelFeign> channelFeignMap;
//
//    public ChannelFeign getFeign(String gateChnId) {
//        GateChnTypeEnum gateChnTypeEnum = GateChnTypeEnum.get(gateChnId);
//        switch (gateChnTypeEnum) {
//            case ALIPAY:
//                return channelFeignMap.get("com.sunyard.woopay.service.channel.feign.AlipayServiceFeign");
//            case WXPAY:
//                return channelFeignMap.get("com.sunyard.woopay.service.channel.feign.WechatServiceFeign");
//            case ZJB2B:
//                return channelFeignMap.get("com.sunyard.woopay.service.channel.feign.ZjB2BServiceFeign");
//			case ZJB2C:
//				return channelFeignMap.get("com.sunyard.woopay.service.channel.feign.CpcnServiceFeign");
//            default:
//                return null;
//        }
//    }
//}
