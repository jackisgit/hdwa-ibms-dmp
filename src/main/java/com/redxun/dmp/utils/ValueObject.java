package com.redxun.dmp.utils;


/**
 * @author abao
 * @since 2023/7/24
 */
public class ValueObject {

    public int type;
    public Long intValue;
    public Double doubleValue;
    public String stringValue;

    public ValueObject() {

    }

    public ValueObject(int type, Long value) {
        this.type = type;
        this.intValue = value;
    }

    public ValueObject(int type, Double value) {
        this.type = type;
        this.doubleValue = value;
    }

    public ValueObject(String value) {
        this.type = 2;
        this.stringValue = value;
    }

    public Object value() {
        Object result;
        if (this.type == 0) {
            result = this.intValue;
        } else if (this.type == 1) {
            result = this.doubleValue;
        } else {
            result = this.stringValue;
        }
        return result;
    }

    public boolean is_null() {
        return this.type == 2 && this.stringValue == null;
    }
}
