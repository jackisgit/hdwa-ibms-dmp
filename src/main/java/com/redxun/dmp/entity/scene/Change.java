package com.redxun.dmp.entity.scene;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author abao
 * @since 2023/7/25
 */
public class Change {
    public boolean row_change = false;
    public Map<String, Boolean> colChangeMap = new ConcurrentHashMap<String, Boolean>();

    @Override
    public String toString() {
        return "" + row_change + "\t" + colChangeMap;
    }
}
