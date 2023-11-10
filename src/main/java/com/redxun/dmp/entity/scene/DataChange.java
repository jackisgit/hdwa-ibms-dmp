package com.redxun.dmp.entity.scene;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author abao
 * @since 2023/7/25
 */
public class DataChange {

    public boolean rowChange = false;

    public Map<String, Boolean> colChangeMap = new ConcurrentHashMap<>(16);

    @Override
    public String toString() {
        return "" + rowChange + "\t" + colChangeMap;
    }
}
