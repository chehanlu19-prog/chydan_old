package com.sunyard.woopay.credit.dto.req;

import com.sunyard.woopay.common.core.annotation.NotContainChinese;
import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.annotation.RangeValues;
import com.sunyard.woopay.common.core.dto.Validate;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.StringUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author Nemo
 * @description 设备信息
 * @createTime 2021/12/7 20:16
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "设备信息")
public class DevcInfo implements Validate {

    /**
     * IMEI设备识别码
     */
    @ApiModelProperty(value = "IMEI设备识别码")
    private String imei;

    /**
     * 用户IP地址
     */
    @NotNull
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


	@ApiModelProperty("登录时间 格式: YYYY-MM-DD hh24:mm:ss")
	private String loginTime;

	@ApiModelProperty("当日密码错误次数")
	private String passwordErrorNum;

	@ApiModelProperty("当日验证码错误次数")
	private String msgErrorNum;

	@ApiModelProperty("当日验证码超时次数")
	private String msgTimeoutNum;

	@ApiModelProperty("当月因密码输入错误当日无法申请次数")
	private String passwordMonthErrorNum;

	@ApiModelProperty("当月因验证码输入错误当日无法申请次数")
	private String msgMonthErrorNum;

	@ApiModelProperty("当月因验证码超时当日无法申请次数")
	private String msgMonthTimeoutNum;


	@Override
	public void validateParam() {
		if (StringUtils.isEmpty(this.ip)) {
			throw new ParamValidateMissException("MISSING PARAM IP ","ip信息不能为空");
		}
		if (StringUtils.isEmpty(this.loginTime)) {
			throw new ParamValidateMissException("MISSING PARAM loginTime ","登录时间不能为空！");
		}
	}
}
