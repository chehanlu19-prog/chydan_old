//package com.sunyard.woopay.exchange.config;
//
//import com.alibaba.fastjson.serializer.SerializerFeature;
//import com.alibaba.fastjson.support.config.FastJsonConfig;
//import com.alibaba.fastjson.support.spring.FastJsonHttpMessageConverter;
//import org.springframework.boot.autoconfigure.http.HttpMessageConverters;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.http.MediaType;
//import org.springframework.http.converter.HttpMessageConverter;
//import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
//
//import java.util.ArrayList;
//import java.util.List;
//
///**
// * @version 1.0
// * @Description
// * @Author: lvzhen
// * @Date: 2022/9/21 16:46
// */
//@Configuration
//public class FastJsonConfiguration implements WebMvcConfigurer {
//
//	@Bean
//	public HttpMessageConverters fastJsonHttpMessageConverters() {
//		//1、定义一个convert转换消息的对象
//		FastJsonHttpMessageConverter fastConverter = new FastJsonHttpMessageConverter();
//		//2、添加fastjson的配置信息
//		FastJsonConfig fastJsonConfig = new FastJsonConfig();
//		fastJsonConfig.setSerializerFeatures(SerializerFeature.PrettyFormat);
//		//3、在convert中添加配置信息
//		fastConverter.setFastJsonConfig(fastJsonConfig);
//		//4、将convert添加到converters中
//		HttpMessageConverter<?> converter = fastConverter;
//		return new HttpMessageConverters(converter);
//	}
//
//	@Override
//	public void configureMessageConverters(List<HttpMessageConverter<?>> converters) {
//
//		//1、定义一个convert转换消息的对象
//		FastJsonHttpMessageConverter fastConverter = new FastJsonHttpMessageConverter();
//
//		//升级最新版本需加=============================================================
//		List<MediaType> supportedMediaTypes = new ArrayList<>();
//		supportedMediaTypes.add(MediaType.APPLICATION_JSON);
//		supportedMediaTypes.add(MediaType.APPLICATION_ATOM_XML);
//		supportedMediaTypes.add(MediaType.APPLICATION_FORM_URLENCODED);
//		supportedMediaTypes.add(MediaType.APPLICATION_OCTET_STREAM);
//		supportedMediaTypes.add(MediaType.APPLICATION_PDF);
//		supportedMediaTypes.add(MediaType.APPLICATION_RSS_XML);
//		supportedMediaTypes.add(MediaType.APPLICATION_XHTML_XML);
//		supportedMediaTypes.add(MediaType.APPLICATION_XML);
//		supportedMediaTypes.add(MediaType.IMAGE_GIF);
//		supportedMediaTypes.add(MediaType.IMAGE_JPEG);
//		supportedMediaTypes.add(MediaType.IMAGE_PNG);
//		supportedMediaTypes.add(MediaType.TEXT_EVENT_STREAM);
//		supportedMediaTypes.add(MediaType.TEXT_HTML);
//		supportedMediaTypes.add(MediaType.TEXT_MARKDOWN);
//		supportedMediaTypes.add(MediaType.TEXT_PLAIN);
//		supportedMediaTypes.add(MediaType.TEXT_XML);
//		fastConverter.setSupportedMediaTypes(supportedMediaTypes);
//
//		//2、添加fastjson的配置信息
//		FastJsonConfig fastJsonConfig = new FastJsonConfig();
//		fastJsonConfig.setSerializerFeatures(SerializerFeature.PrettyFormat);
//		//3、在convert中添加配置信息
//		fastConverter.setFastJsonConfig(fastJsonConfig);
//		//4、将convert添加到converters中
//		List<MediaType> mediaTypes = new ArrayList<>(16);
//		mediaTypes.add(MediaType.APPLICATION_ATOM_XML);
//		mediaTypes.add(MediaType.APPLICATION_CBOR);
//		mediaTypes.add(MediaType.APPLICATION_FORM_URLENCODED);
//		mediaTypes.add(MediaType.APPLICATION_JSON);
//		mediaTypes.add(MediaType.APPLICATION_OCTET_STREAM);
//		fastConverter.setSupportedMediaTypes(mediaTypes);
//
//		converters.add(fastConverter);
//	}
//}
