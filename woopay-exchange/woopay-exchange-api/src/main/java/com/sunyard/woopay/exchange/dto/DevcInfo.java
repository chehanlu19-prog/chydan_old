package com.sunyard.woopay.exchange.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author Nemo
 * @description 设备信息
 * @createTime 2021/12/7 20:16
 */
@Data
@ApiModel(value = "设备信息")
public class DevcInfo {

    /**
     * IMEI设备识别码
     */
    @ApiModelProperty(value = "IMEI设备识别码")
    private String imei;

    /**
     * 用户IP地址
     */
    @ApiModelProperty(value = "用户IP地址")
    private String ip;

    /**
     * GPS经度
     */
    @ApiModelProperty(value = "GPS经度")
    private String gpsLongitude;

    /**
     * GPS纬度
     */
    @ApiModelProperty(value = "GPS纬度")
    private String gpsLatitude;

    /**
     * 设备操作系统
     */
    @ApiModelProperty(value = "设备操作系统")
    private String deviceType;

    /**
     * 设备型号
     */
    @ApiModelProperty(value = "设备型号")
    private String deviceName;

    /**
     * 网络类型
     */
    @ApiModelProperty(value = "网络类型")
    private String networkType;

    /**
     * MAC值
     */
    @ApiModelProperty(value = "MAC值")
    private String wifiMac;

    /**
     * SSID号
     */
    @ApiModelProperty(value = "SSID号")
    private String wifiSsid;

    /**
     * WIFI名称
     */
    @ApiModelProperty(value = "WIFI名称")
    private String wifiName;
}
