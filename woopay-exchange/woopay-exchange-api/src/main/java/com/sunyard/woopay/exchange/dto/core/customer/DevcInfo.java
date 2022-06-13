package com.sunyard.woopay.exchange.dto.core.customer;

import com.sunyard.woopay.common.core.annotation.NotContainChinese;
import com.sunyard.woopay.common.core.annotation.RangeValues;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.StringUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @version 1.0
 * @Description 设备信息
 * @Author: lvzhen
 * @Date: 2022/6/13 13:52
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "设备信息")
public class DevcInfo implements ApiReqContentDto {

    /**
     * IMEI设备识别码
     */
    @ApiModelProperty(value = "IMEI设备识别码")
    private String imei;

    /**
     * 用户IP地址
     */
    @NotContainChinese
    @ApiModelProperty(value = "用户IP地址")
    private String ip;

    /**
     * GPS经度
     */
    @NotContainChinese
    @ApiModelProperty(value = "GPS经度")
    private String gpsLongitude;

    /**
     * GPS纬度
     */
    @NotContainChinese
    @ApiModelProperty(value = "GPS纬度")
    private String gpsLatitude;

    /**
     * 设备操作系统
     */
    @RangeValues(value = {"0","1","2"})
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
    @RangeValues(value = {"0","1","2","3","9"})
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

	@Override
	public void validateParam() {
		if (StringUtils.isEmpty(this.ip)) {
			throw new ParamValidateMissException("MISSING PARAM IP ","ip信息不能为空");
		}
	}
}
