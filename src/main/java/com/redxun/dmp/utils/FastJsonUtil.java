package com.redxun.dmp.utils;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.text.SimpleDateFormat;


/**
 * @author abao
 * @since 2023/7/24
 */
public class FastJsonUtil {

    public static String toString(Object value) {
        return toStringInner(value, false);
    }

    /**
     * 将对象转换为字符串形式的方法
     *
     * @param value    要转换的对象
     * @param hasEnter 是否在每个嵌套对象的字符串中添加换行符
     * @return 转换后的字符串
     */
    private static String toStringInner(Object value, boolean hasEnter) {
        if (value == null) {
            return "null";
        }

        if (value instanceof String) {
            // 如果对象是字符串类型
            StringBuffer sb = new StringBuffer();
            escape((String) value, sb);
            return "\"" + sb + "\"";
        }

        if (value instanceof Double) {
            // 如果对象是双精度浮点类型
            if (((Double) value).isInfinite() || ((Double) value).isNaN()) {
                return "null";
            } else {
                return value.toString();
            }
        }

        if (value instanceof Float) {
            // 如果对象是单精度浮点类型
            if (((Float) value).isInfinite() || ((Float) value).isNaN()) {
                return "null";
            } else {
                return value.toString();
            }
        }

        if (value instanceof Number) {
            // 如果对象是数字类型
            return value.toString();
        }

        if (value instanceof Boolean) {
            // 如果对象是布尔类型
            return value.toString();
        }

        if (value instanceof JSONObject) {
            // 如果对象是JSON对象类型
            JSONObject valueJson = (JSONObject) value;
            StringBuffer sb = new StringBuffer();
            boolean first = true;

            sb.append('{');
            for (String key : valueJson.keySet()) {
                if (first) {
                    first = false;
                } else {
                    sb.append(',');
                }

                if (hasEnter) {
                    sb.append("\r\n\t");
                }

                sb.append('\"');
                escape(key, sb);
                sb.append('\"').append(':');
                String valueString = toStringInner(valueJson.get(key), hasEnter);
                sb.append(valueString.replaceAll("\r\n", "\r\n\t"));
            }

            if (hasEnter) {
                sb.append("\r\n");
            }

            sb.append('}');
            return sb.toString();
        }

        if (value instanceof JSONArray) {
            JSONArray valueJson = (JSONArray) value;
            boolean first = true;
            StringBuilder sb = new StringBuilder();

            sb.append('[');
            for (Object o : valueJson) {
                if (first) {
                    first = false;
                } else {
                    sb.append(',');
                }

                if (hasEnter) {
                    sb.append("\r\n\t");
                }

                if (o == null) {
                    sb.append("null");
                    continue;
                }
                String valueString = toStringInner(o, hasEnter);
                sb.append(valueString.replaceAll("\r\n", "\r\n\t"));
            }

            if (hasEnter) {
                sb.append("\r\n");
            }

            sb.append(']');
            return sb.toString();
        }

        return value.toString();
    }


    /**
     * 对字符串进行转义，并将转义后的字符串存入指定的StringBuffer中
     *
     * @param s  需要转义的字符串
     * @param sb 存放转义后字符串的StringBuffer
     */
    public static void escape(String s, StringBuffer sb) {
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            switch (ch) {
                case '"':
                    sb.append("\\\"");
                    break;
                case '\\':
                    sb.append("\\\\");
                    break;
                case '\b':
                    sb.append("\\b");
                    break;
                case '\f':
                    sb.append("\\f");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                case '\t':
                    sb.append("\\t");
                    break;
                case '/':
                    sb.append("\\/");
                    break;
                default:
                    if (ch <= '\u001F' || ch >= '\u007F' && ch <= '\u009F' || ch >= '\u2000' && ch <= '\u20FF') {
                        String ss = Integer.toHexString(ch);
                        sb.append("\\u");
                        for (int k = 0; k < 4 - ss.length(); k++) {
                            sb.append('0');
                        }
                        sb.append(ss.toUpperCase());
                    } else {
                        sb.append(ch);
                    }
            }
        }
    }


    /**
     * 设置Java对象的属性值
     *
     * @param json   JSON对象
     * @param entity Java对象
     * @throws Exception
     */
    public static void setJavaObject(JSONObject json, Object entity) throws Exception {
        // 获取对象的类
        Class<?> targetClass = entity.getClass();

        // 如果JSON对象为空，则直接返回
        if (json == null) {
            return;
        }

        // 获取对象的所有方法
        Method[] targetMethodArray = targetClass.getMethods();

        // 遍历对象的方法
        for (Method method : targetMethodArray) {
            // 获取方法的修饰符、名称
            int modifiers = method.getModifiers();
            String methodName = method.getName();

            // 判断方法是否为设置方法，即是否有public修饰且以set开头
            if (modifiers == 1 && methodName.startsWith("set")) {
                // 获取方法的参数类型
                Class<?>[] parameterTypes = method.getParameterTypes();

                // 如果方法只有一个参数
                if (parameterTypes.length == 1) {
                    // 自适应大小写
                    {
                        // 获取属性名
                        String fieldName = methodName.substring(3);
                        fieldName = fieldName.substring(0, 1).toLowerCase() + fieldName.substring(1);

                        // 获取参数类
                        Class<?> paramClass = parameterTypes[0];

                        // 如果JSON对象中包含该属性
                        if (json.containsKey(fieldName)) {
                            // 获取属性值
                            Object sourceFieldValue = json.get(fieldName);
                            // 将JSON对象转换为Java对象
                            Object targetFieldValue = toJavaObject(sourceFieldValue, paramClass);

                            // 调用方法设置属性值
                            method.invoke(entity, targetFieldValue);
                        }
                    }

                    // 再次获取属性名和参数类，用于其他情况
                    String fieldName = methodName.substring(3);
                    Class<?> paramClass = parameterTypes[0];

                    // 如果JSON对象中包含该属性
                    if (json.containsKey(fieldName)) {
                        // 获取属性值
                        Object sourceFieldValue = json.get(fieldName);
                        // 将JSON对象转换为Java对象
                        Object targetFieldValue = toJavaObject(sourceFieldValue, paramClass);

                        // 调用方法设置属性值
                        method.invoke(entity, targetFieldValue);
                    }
                }
            }
        }
    }

    /**
     * 将JSON对象转换为Java对象
     *
     * @param json        JSON对象
     * @param entityClass Java对象类名
     * @return 转换后的Java对象
     * @throws Exception 转换异常
     */
    public static Object toJavaObject(Object json, Class<?> entityClass) throws Exception {
        if (json == null) {
            return null;
        }

        String targetClassName = entityClass.getName();
        if (json instanceof JSONArray && entityClass.isArray()) {
            JSONArray sourceEntity = (JSONArray) json;
            int sourceLength = sourceEntity.size();

            Class<?> targetComponentType = entityClass.getComponentType();
            Object targetObjectArray = Array.newInstance(targetComponentType, sourceLength);

            for (int i = 0; i < sourceLength; i++) {
                Object sourceObject = sourceEntity.get(i);

                Object targetObject = toJavaObject(sourceObject, targetComponentType);
                Array.set(targetObjectArray, i, targetObject);
            }

            return targetObjectArray;
        } else if (json instanceof JSONObject) {
            JSONObject sourceEntity = (JSONObject) json;

            Constructor<?> constructorMethod = entityClass.getConstructor();
            Object targetObject = constructorMethod.newInstance();
            Method[] methodArray = entityClass.getMethods();
            for (Method method : methodArray) {
                int modifiers = method.getModifiers();
                String methodName = method.getName();
                if (modifiers == 1 && methodName.startsWith("set")) {
                    Class<?>[] parameterTypes = method.getParameterTypes();
                    if (parameterTypes.length == 1) {
                        {
                            String fieldName = methodName.substring(3);
                            fieldName = fieldName.substring(0, 1).toLowerCase() + fieldName.substring(1);
                            Class<?> paramClass = parameterTypes[0];
                            if (sourceEntity.containsKey(fieldName)) {
                                Object sourceFieldValue = sourceEntity.get(fieldName);
                                Object targetFieldValue = toJavaObject(sourceFieldValue, paramClass);

                                method.invoke(targetObject, targetFieldValue);
                            }
                        }
                        {
                            String fieldName = methodName.substring(3);
                            Class<?> paramClass = parameterTypes[0];
                            if (sourceEntity.containsKey(fieldName)) {
                                Object sourceFieldValue = sourceEntity.get(fieldName);
                                Object targetFieldValue = toJavaObject(sourceFieldValue, paramClass);

                                method.invoke(targetObject, targetFieldValue);
                            }
                        }
                    }
                }
            }

            return targetObject;
        } else if (json instanceof String && "java.lang.String".equals(targetClassName)) {
            return json;
        } else if (json instanceof String && "java.util.Date".equals(targetClassName)) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
            return sdf.parse((String) json);
        } else if ("java.lang.Long".equals(targetClassName) || "long".equals(targetClassName)) {
            if (json instanceof String) {
                return Long.parseLong((String) json);
            } else if (json instanceof Integer) {
                return ((Integer) json).longValue();
            } else if (json instanceof Long) {
                return json;
            } else if (json instanceof BigInteger) {
                return ((BigInteger) json).longValue();
            } else {
                return null;
            }
        } else if ("java.lang.Double".equals(targetClassName) || "double".equals(targetClassName)) {
            if (json instanceof String) {
                return Double.parseDouble((String) json);
            } else if (json instanceof Integer) {
                return ((Integer) json).doubleValue();
            } else if (json instanceof Long) {
                return ((Long) json).doubleValue();
            } else if (json instanceof BigInteger) {
                return ((BigInteger) json).doubleValue();
            } else if (json instanceof Float) {
                return ((Float) json).doubleValue();
            } else if (json instanceof Double) {
                return json;
            } else if (json instanceof BigDecimal) {
                return ((BigDecimal) json).doubleValue();
            } else {
                return null;
            }
        } else if ("java.lang.Boolean".equals(targetClassName) || targetClassName.equals("boolean")) {
            if (json instanceof String) {
                return "true".equalsIgnoreCase((String) json);
            } else if (json instanceof Boolean) {
                return json;
            } else {
                return null;
            }
        } else {
            return null;
        }
    }

    /**
     * 复制JSON对象
     *
     * @param source JSON对象
     * @return 复制后的JSON对象
     */
    public static Object cloneJson(Object source) {
        // 判断source是否为JSONObject类型
        if (source instanceof JSONObject) {
            JSONObject result = new JSONObject();
            JSONObject sourceJson = (JSONObject) source;
            // 遍历sourceJson中的所有键值对
            for (String key : sourceJson.keySet()) {
                // 获取当前键值对的值
                Object value = sourceJson.get(key);
                // 递归调用cloneJson方法复制值，并将结果放入result中
                result.put(key, cloneJson(value));
            }
            return result;
        } else if (source instanceof JSONArray) {
            JSONArray result = new JSONArray();
            JSONArray sourceJson = (JSONArray) source;
            // 遍历sourceJson中的所有元素
            for (Object o : sourceJson) {
                // 递归调用cloneJson方法复制元素，并将结果添加到result中
                result.add(cloneJson(o));
            }
            return result;
        } else if (source instanceof String) {
            return source;
        } else if (source instanceof Double) {
            return source;
        } else if (source instanceof Long) {
            return source;
        } else if (source instanceof Boolean) {
            return source;
        }

        return null;
    }

}
