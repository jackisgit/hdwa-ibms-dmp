package com.redxun.dmp.utils;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.redxun.dmp.entity.scene.DataObject;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Comparator;

/**
 * @author abao
 * @since 2023/7/25
 */
public class ComparatorSceneDataObject implements Comparator<DataObject> {
    JSONArray orderBy;

    public ComparatorSceneDataObject(JSONArray orderBy) {
        this.orderBy = orderBy;
    }

    /**
     * 根据排序条件对DataObject对象进行比较
     *
     * @param o1 第一个DataObject对象
     * @param o2 第二个DataObject对象
     * @return 返回比较结果，如果o1小于o2，返回负数；如果o1大于o2，返回正数；如果o1等于o2，返回0
     */
    public int compare(DataObject o1, DataObject o2) {
        for (Object o : orderBy) {
            JSONObject item = (JSONObject) o;
            String column = (String) item.get("Column");
            Boolean asc = (Boolean) item.get("Asc");
            Object v1 = null;
            if (o1.get(column) != null && o1.get(column).valuePrim != null) {
                v1 = o1.get(column).valuePrim.value;
            }
            Object v2 = null;
            if (o2.get(column) != null && o2.get(column).valuePrim != null) {
                v2 = o2.get(column).valuePrim.value;
            }
            if (v1 == null && v2 != null) {
                if (asc) {
                    return -1;
                } else {
                    return 1;
                }
            } else if (v1 != null && v2 == null) {
                if (asc) {
                    return 1;
                } else {
                    return -1;
                }
            } else if (v1 == null) {
                continue;
            } else {
                int cmp;
                if (v1 instanceof String && v2 instanceof String) {
                    cmp = ((String) v1).compareTo((String) v2);
                } else if (v1 instanceof Integer && v2 instanceof Integer) {
                    cmp = ((Integer) v1).compareTo((Integer) v2);
                } else if (v1 instanceof Long && v2 instanceof Long) {
                    cmp = ((Long) v1).compareTo((Long) v2);
                } else if (v1 instanceof BigInteger && v2 instanceof BigInteger) {
                    cmp = ((BigInteger) v1).compareTo((BigInteger) v2);
                } else if (v1 instanceof Float && v2 instanceof Float) {
                    cmp = ((Float) v1).compareTo((Float) v2);
                } else if (v1 instanceof Double && v2 instanceof Double) {
                    cmp = ((Double) v1).compareTo((Double) v2);
                } else if (v1 instanceof BigDecimal && v2 instanceof BigDecimal) {
                    cmp = ((BigDecimal) v1).compareTo((BigDecimal) v2);
                } else if (v1 instanceof Boolean && v2 instanceof Boolean) {
                    cmp = ((Boolean) v1).compareTo((Boolean) v2);
                } else {
                    continue;
                }
                if (cmp == 0) {
                    continue;
                } else {
                    if (asc) {
                        return cmp;
                    } else {
                        return -cmp;
                    }
                }
            }
        }
        return 0;
    }
}
