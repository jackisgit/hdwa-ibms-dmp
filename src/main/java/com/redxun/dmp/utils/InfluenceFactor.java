package com.redxun.dmp.utils;

import com.redxun.dmp.entity.scene.DataSet;
import com.redxun.dmp.entity.scene.DataValue;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author abao
 * @since 2023/7/24
 */
public class InfluenceFactor {

    public Map<DataSet, Boolean> rowChange = new ConcurrentHashMap<>(16);
    public Map<DataSet, Map<String, Boolean>> colChange = new ConcurrentHashMap<>(16);
    public Map<DataValue, Boolean> valueChange = new ConcurrentHashMap<>(16);

    public void merge(InfluenceFactor other) {
        for (DataSet key : other.rowChange.keySet()) {
            this.rowChange.put(key, true);
        }
        for (DataSet key : other.colChange.keySet()) {
            this.colChange.putIfAbsent(key, new ConcurrentHashMap<>(16));
            for (String col : other.colChange.get(key).keySet()) {
                this.colChange.get(key).put(col, true);
            }
        }
        for (DataValue key : other.valueChange.keySet()) {
            this.valueChange.put(key, true);
        }
    }
}
