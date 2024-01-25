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
     * 合并另一个InfluenceFactor对象
     *
     * @param other 要合并的InfluenceFactor对象
     */
    public void merge(InfluenceFactor other) {
        // 遍历other对象的rowChange映射表，将键加入到this对象的rowChange映射表中
        for (DataSet key : other.rowChange.keySet()) {
            this.rowChange.put(key, true);
        }
        // 遍历other对象的colChange映射表，如果键在this对象的colChange映射表中不存在则添加键，否则跳过；
        // 然后将键对应的映射表中的列名加入到该键的映射表中
        for (DataSet key : other.colChange.keySet()) {
            this.colChange.putIfAbsent(key, new ConcurrentHashMap<>(16));
            for (String col : other.colChange.get(key).keySet()) {
                this.colChange.get(key).put(col, true);
            }
        }
        // 遍历other对象的valueChange映射表，将键加入到this对象的valueChange映射表中
        for (DataValue key : other.valueChange.keySet()) {
            this.valueChange.put(key, true);
        }
    }

}
