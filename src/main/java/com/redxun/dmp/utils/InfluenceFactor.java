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

    /**
     * 合并两个InfluenceFactor对象
     *
     * @param other 要合并的InfluenceFactor对象
     */
    public void merge(InfluenceFactor other) {
        // 遍历other的rowChange，并将其key加入到当前对象的rowChange中
        for (DataSet key : other.rowChange.keySet()) {
            this.rowChange.put(key, true);
        }
        // 遍历other的colChange，并将其key加入到当前对象的colChange中
        for (DataSet key : other.colChange.keySet()) {
            // 如果当前colChange中不存在该key，则创建一个新的ConcurrentHashMap
            this.colChange.putIfAbsent(key, new ConcurrentHashMap<>(16));
            // 遍历other的colChange中的key，并将其加入到当前对象的colChange中
            for (String col : other.colChange.get(key).keySet()) {
                this.colChange.get(key).put(col, true);
            }
        }
        // 遍历other的valueChange，并将其key加入到当前对象的valueChange中
        for (DataValue key : other.valueChange.keySet()) {
            this.valueChange.put(key, true);
        }
    }

}
