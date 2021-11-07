package com.sunyard.woopay.common.core.constant.enums;


/**
 * @author wd
 * @program: woopay
 * @description: 应用类型与终端类型的绑定关系
 * @date 2021-04-19 09:17:03
 * @Version 1.0
 */
public enum TerminalAndAppTypeEnum{

	//应用类型与终端类型的绑定关系
	PC_WEB("05", "A"),
	MB_APP("01", "B"),
	MB_PUB("02", "B"),
	MB_MINI("03", "B"),
	MB_LIFE("04", "B"),
	MB_WAP("06", "B"),
	IPAD_APP("01", "C"),
	IPAD_PUB("02", "C"),
	IPAD_MINI("03", "C"),
	IPAD_LIFE("04", "C"),
	IPAD_WAP("06", "C");

    private String appType;
    private String terminalType;


    TerminalAndAppTypeEnum(String appType, String terminalType) {
        this.appType = appType;
        this.terminalType = terminalType;
    }


	public String getAppType() {
		return appType;
	}

	public void setAppType(String appType) {
		this.appType = appType;
	}

	public String getTerminalType() {
		return terminalType;
	}

	public void setTerminalType(String terminalType) {
		this.terminalType = terminalType;
	}


	public static boolean viladateTerminalAndAppType(String appType, String terminalType){
    	boolean result = false;
    	for(TerminalAndAppTypeEnum terminalAndAppType : TerminalAndAppTypeEnum.values()){
    		if(terminalAndAppType.getAppType().equals(appType) && terminalAndAppType.getTerminalType().equals(terminalType)){
				result =  true;
				break;
			}
		}
    	return result;
	}
}
