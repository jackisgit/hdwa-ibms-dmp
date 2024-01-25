package com.redxun.dmp.utils;

import java.lang.reflect.Method;


/**
 * @author abao
 * @since 2023/7/24
 */
public class FunctionUtil {

    /**
     * 返回一个常量ValueObject对象
     *
     * @param constant 常量名称
     * @return 生成的常量ValueObject对象
     */
    public static ValueObject constant(String constant) {
        ValueObject result = new ValueObject();
        result.type = 1;
        if ("PI".equals(constant)) {
            result.doubleValue = Math.PI;
        } else if ("E".equals(constant)) {
            result.doubleValue = Math.E;
        }
        return result;
    }


    /**
     * 根据指定的函数名称计算并返回一个ValueObject对象。
     *
     * @param function 函数名称
     * @return 计算结果的ValueObject对象
     */
    public static ValueObject compute(String function) {
        ValueObject result = new ValueObject();
        result.type = 1;
        Class<?> mathClass = Math.class;
        try {
            Method method = mathClass.getMethod(function);
            result.doubleValue = (Double) method.invoke(mathClass, new Object[]{});
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }


    /**
     * 根据给定的函数和数值计算值对象的值
     *
     * @param function 函数名称
     * @param a        数值对象
     * @return 计算后的值对象
     */
    public static ValueObject compute(String function, ValueObject a) {
        if (a.is_null()) {
            return new ValueObject(null);
        }

        ValueObject result = new ValueObject();
        result.type = 1;
        double valuea;
        if (a.type == 0) {
            valuea = a.intValue;
        } else {
            valuea = a.doubleValue;
        }
        Class<?> mathClass = Math.class;
        try {
            Method method = mathClass.getMethod(function, double.class);
            result.doubleValue = (Double) method.invoke(mathClass, new Object[]{valuea});
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 计算两个数值对象的值，根据指定的数学函数
     *
     * @param function 数学函数名称
     * @param a        第一个数值对象
     * @param b        第二个数值对象
     * @return 计算结果的值对象
     */
    public static ValueObject compute(String function, ValueObject a, ValueObject b) {
        if (a.is_null() || b.is_null()) {
            return new ValueObject(null);
        }

        ValueObject result = new ValueObject();
        result.type = 1;
        double valueA;
        if (a.type == 0) {
            valueA = a.intValue;
        } else {
            valueA = a.doubleValue;
        }
        double valueB;
        if (b.type == 0) {
            valueB = b.intValue;
        } else {
            valueB = b.doubleValue;
        }
        Class<?> mathClass = Math.class;
        try {
            Method method = mathClass.getMethod(function, double.class, double.class);
            result.doubleValue = (Double) method.invoke(mathClass, new Object[]{valueA, valueB});
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

}
