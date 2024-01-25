package com.redxun.dmp.utils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * @author abao
 * @since 2023/7/24
 * 属性过滤
 */
public class AttributeFilteringUtil {
    public static Map<String, Boolean> keyWordMap = new HashMap<>(16);
    public static Map<String, Boolean> prefixMap = new HashMap<>(16);
    public static Map<String, Boolean> suffixMap = new HashMap<>(16);
    public static List<String> keyProperty = new CopyOnWriteArrayList<>();

    static {
        keyProperty.add("id");
        keyProperty.add("名称");

        keyWordMap.put("所在建筑", true);
        keyWordMap.put("所属建筑", true);
        keyWordMap.put("所在楼层", true);
        keyWordMap.put("所属楼层", true);
        keyWordMap.put("所在空间", true);
        keyWordMap.put("被设备控制", true);
        keyWordMap.put("控制设备", true);
        keyWordMap.put("被设备供电", true);
        keyWordMap.put("所属系统", true);
        keyWordMap.put("给设备供电", true);
        keyWordMap.put("关联系统", true);
    }

    /**
     * 判断给定的key是否存在于keyWordMap中或者以prefixMap中的前缀开头，或者以suffixMap中的后缀结尾
     *
     * @param key 待判断的key
     * @return 如果key存在则返回true，否则返回false
     */
    public static boolean containsKey(String key) {
        if (keyWordMap.containsKey(key)) {
            return true;
        }
        if (prefixMap != null) {
            for (String prefix : prefixMap.keySet()) {
                if (key.startsWith(prefix)) {
                    return true;
                }
            }
        }
        if (suffixMap != null) {
            for (String suffix : suffixMap.keySet()) {
                if (key.endsWith(suffix)) {
                    return true;
                }
            }
        }
        return false;
    }


    /**
     * 获取默认的键值
     *
     * @return 键值
     */
    public static String keyDefault() {
        return keyProperty.get(0);
    }

}
