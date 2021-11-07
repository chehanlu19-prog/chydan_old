package com.sunyard.woopay.service.merchant.manager.dto.openAccount;

import lombok.Data;

@Data
public class IdCard {
	private String copy;
	private String national;
	private String number;
	private String name;
	private String validTime;
}
