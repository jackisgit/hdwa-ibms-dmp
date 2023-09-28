package com.redxun.dmp.utils;

import com.redxun.dmp.entity.scene.SceneDataSet;
import com.redxun.dmp.entity.scene.SceneDataValue;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author abao
 * @since 2023/7/24
 */
public class InfluenceFactor {

    public Map<SceneDataSet, Boolean> rowChange = new ConcurrentHashMap<>(16);
    public Map<SceneDataSet, Map<String, Boolean>> colChange = new ConcurrentHashMap<>(16);
    public Map<SceneDataValue, Boolean> valueChange = new ConcurrentHashMap<>(16);

    public void merge(InfluenceFactor other) {
        for (SceneDataSet key : other.rowChange.keySet()) {
            this.rowChange.put(key, true);
        }
        for (SceneDataSet key : other.colChange.keySet()) {
            this.colChange.putIfAbsent(key, new ConcurrentHashMap<>(16));
            for (String col : other.colChange.get(key).keySet()) {
                this.colChange.get(key).put(col, true);
            }
        }
        for (SceneDataValue key : other.valueChange.keySet()) {
            this.valueChange.put(key, true);
        }
    }
}
