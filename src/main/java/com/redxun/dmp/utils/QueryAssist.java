package com.redxun.dmp.utils;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author abao
 * @since 2023/7/24
 */
public class QueryAssist {
    public boolean rowChangeNeed = false;
    public Map<String, Boolean> colChangeNeed = new ConcurrentHashMap<>(16);

    public InfluenceFactor rowFactor = new InfluenceFactor();
    public Map<String, InfluenceFactor> colFactorMap = new ConcurrentHashMap<>(16);

    public QueryAssist() {

    }

    public QueryAssist(boolean rowChangeNeed) {
        this.rowChangeNeed = rowChangeNeed;
    }

    public void merge(QueryAssist QueryAssistInner) {
        this.rowFactor.merge(QueryAssistInner.rowFactor);
        for (String key : QueryAssistInner.colFactorMap.keySet()) {
            InfluenceFactor InfluenceFactor = QueryAssistInner.colFactorMap.get(key);
            this.colFactorMap.putIfAbsent(key, new InfluenceFactor());
            this.colFactorMap.get(key).merge(InfluenceFactor);
        }
    }
}
