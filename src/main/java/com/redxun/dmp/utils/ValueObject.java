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

    /**
     * 获取该对象的值。
     *
     * @return 返回该对象的值，根据对象的类型不同，值的类型也不同。
     * 如果对象类型为0，则返回整数值；
     * 如果对象类型为1，则返回双精度浮点数值；
     * 如果对象类型为2，则返回字符串值。
     */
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

    /**
     * 判断该对象是否为null。
     *
     * @return 如果该对象的类型为2且字符串值为null，则返回true；否则返回false。
     */
    public boolean isNull() {
        return this.type == 2 && this.stringValue == null;
    }
}
