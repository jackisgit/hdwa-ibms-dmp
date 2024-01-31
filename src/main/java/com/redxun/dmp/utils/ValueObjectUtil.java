package com.redxun.dmp.utils;

import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


/**
 * @author abao
 * @since 2023/7/24
 */
public class ValueObjectUtil {

    /**
     * 计算两个值对象的运算结果。
     *
     * @param operator 运算符，可以是"+"、"-"、"*"、"/"、"%"
     * @param a        第一个值对象
     * @param b        第二个值对象
     * @return 运算结果的值对象
     */
    public static ValueObject compute(String operator, ValueObject a, ValueObject b) {
        if (a.isNull() || b.isNull()) {
            return new ValueObject(null);
        }

        ValueObject result = new ValueObject();
        if (a.type == 0 && b.type == 0) {
            switch (operator) {
                case "+":
                    result.intValue = a.intValue + b.intValue;
                    break;
                case "-":
                    result.intValue = a.intValue - b.intValue;
                    break;
                case "*":
                    result.intValue = a.intValue * b.intValue;
                    break;
                case "/":
                    result.intValue = a.intValue / b.intValue;
                    break;
                case "%":
                    result.intValue = a.intValue % b.intValue;
                    break;
                default:
            }
        } else {
            result.type = 1;
            double valuea;
            if (a.type == 0) {
                valuea = a.intValue;
            } else {
                valuea = a.doubleValue;
            }
            double valueb;
            if (b.type == 0) {
                valueb = b.intValue;
            } else {
                valueb = b.doubleValue;
            }
            switch (operator) {
                case "+":
                    result.doubleValue = valuea + valueb;
                    break;
                case "-":
                    result.doubleValue = valuea - valueb;
                    break;
                case "*":
                    result.doubleValue = valuea * valueb;
                    break;
                case "/":
                    result.doubleValue = valuea / valueb;
                    break;
                case "%":
                    result.doubleValue = valuea % valueb;
                    break;
                default:
            }
        }
        return result;
    }

    /**
     * 比较两个字符串是否相等或不相等。
     *
     * @param operator 比较符，可以是"=="或"!="
     * @param b        第二个字符串值对象
     * @return 如果两个字符串相等或不相等，则返回true；否则返回false
     */
    public static boolean stringCompare(String operator, ValueObject b) {
        if ("==".equals(operator)) {
            return b.stringValue == null;
        } else if ("!=".equals(operator)) {
            return b.stringValue != null;
        }
        return true;
    }

    /**
     * 比较两个字符串值对象的大小或相等性。
     *
     * @param operator 比较符，可以是"<"、"<="、">"、">="、"=="或"!="
     * @param a        第一个字符串值对象
     * @param b        第二个字符串值对象
     * @return 如果两个字符串值对象满足比较条件，则返回true；否则返回false
     */
    public static boolean stringCompare(String operator, ValueObject a, ValueObject b) {
        if (a.isNull() && b.isNull()) {
            return "==".equals(operator);
        } else if (a.isNull()) {
            return "<".equals(operator) || "<=".equals(operator) || "!=".equals(operator);
        } else if (b.isNull()) {
            return ">".equals(operator) || ">=".equals(operator) || "!=".equals(operator);
        }

        if ("contains".equals(operator)) {
            return a.stringValue.contains(b.stringValue);
        } else if ("match".equals(operator)) {
            Pattern pattern = Pattern.compile(b.stringValue);
            Matcher matcher = pattern.matcher(a.stringValue);
            return matcher.matches();
        } else {
            int cmp = a.stringValue.compareTo(b.stringValue);
            switch (operator) {
                case "<":
                    return cmp < 0;
                case "<=":
                    return cmp <= 0;
                case ">":
                    return cmp > 0;
                case ">=":
                    return cmp >= 0;
                case "==":
                    return cmp == 0;
                case "!=":
                    return cmp != 0;
                default:
            }
        }
        return true;
    }

    /**
     * 比较字符串值对象是否与给定的比较符相等。
     *
     * @param operator 比较符，可以是"=="或"!="
     * @param b        字符串值对象
     * @return 如果字符串值对象与比较符相等，则返回true；否则返回false
     */
    public static boolean compare(String operator, ValueObject b) {
        if ("==".equals(operator)) {
            return b.stringValue == null;
        } else if ("!=".equals(operator)) {
            return b.stringValue != null;
        }
        return true;
    }

    /**
     * 比较两个值对象是否与给定的比较符相等。
     *
     * @param operator 比较符，可以是"<"、"<="、">"、">="、"=="或"!="
     * @param a        第一个值对象
     * @param b        第二个值对象
     * @return 如果值对象与比较符相等，则返回true；否则返回false
     */
    public static boolean compare(String operator, ValueObject a, ValueObject b) {
        if (a.isNull() && b.isNull()) {
            return "==".equals(operator);
        } else if (a.isNull()) {
            return "<".equals(operator) || "<=".equals(operator) || "!=".equals(operator);
        } else if (b.isNull()) {
            return ">".equals(operator) || ">=".equals(operator) || "!=".equals(operator);
        }

        if (a.type == 0 && b.type == 0) {
            switch (operator) {
                case "<":
                    return a.intValue < b.intValue;
                case "<=":
                    return a.intValue <= b.intValue;
                case ">":
                    return a.intValue > b.intValue;
                case ">=":
                    return a.intValue >= b.intValue;
                case "==":
                    return Objects.equals(a.intValue, b.intValue);
                case "!=":
                    return !Objects.equals(a.intValue, b.intValue);
                default:
            }
        } else {
            double valuea;
            if (a.type == 0) {
                valuea = a.intValue;
            } else {
                valuea = a.doubleValue;
            }
            double valueb;
            if (b.type == 0) {
                valueb = b.intValue;
            } else {
                valueb = b.doubleValue;
            }
            switch (operator) {
                case "<":
                    return valuea < valueb;
                case "<=":
                    return valuea <= valueb;
                case ">":
                    return valuea > valueb;
                case ">=":
                    return valuea >= valueb;
                case "==":
                    return Double.compare(valuea, valueb) == 0;
                case "!=":
                    return Double.compare(valuea, valueb) != 0;
                default:
            }
        }
        return true;
    }
}
