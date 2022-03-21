package com.sunyard.woopay.data.entity;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderLogGalleryRemark {

	private String splitTxSN;

	private BigDecimal splitAmount;

	private String splitUserID;

	private String splitAccountNumber;
}
