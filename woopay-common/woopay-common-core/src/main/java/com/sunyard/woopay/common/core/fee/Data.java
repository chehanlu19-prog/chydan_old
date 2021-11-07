package com.sunyard.woopay.common.core.fee;

/**
 * Created by glj on 2017/6/28.
 */
public class Data {
    private String type;

    private Object value;

    public Data(String type, Object value) {
        this.type = type;
        this.value = value;
    }

    public String getType() {
        return type;
    }

    public Object getValue() {
        return value;
    }
}
