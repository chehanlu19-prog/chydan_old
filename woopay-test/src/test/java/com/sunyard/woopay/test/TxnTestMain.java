package com.sunyard.woopay.test;

import org.junit.runner.JUnitCore;
import org.junit.runner.Result;

public class TxnTestMain {

	public static void main(String[] args) {
		Result result=JUnitCore.runClasses(Txn2104Demo.class);
		System.out.println(result);
	}
}
