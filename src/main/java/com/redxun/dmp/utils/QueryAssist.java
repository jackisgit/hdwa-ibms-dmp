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

    /**
     * 合并两个QueryAssist对象
     *
     * @param queryAssistInner 要合并的QueryAssist对象
     */
    public void merge(QueryAssist queryAssistInner) {
        // 合并queryAssistInner的rowFactor到当前对象的rowFactor中
        this.rowFactor.merge(queryAssistInner.rowFactor);
        // 遍历queryAssistInner的colFactorMap，并将其key加入到当前对象的colFactorMap中
        for (String key : queryAssistInner.colFactorMap.keySet()) {
            // 从queryAssistInner的colFactorMap中获取InfluenceFactor对象
            InfluenceFactor influenceFactor = queryAssistInner.colFactorMap.get(key);
            // 如果当前colFactorMap中不存在该key，则创建一个新的InfluenceFactor对象
            this.colFactorMap.putIfAbsent(key, new InfluenceFactor());
            // 将influenceFactor合并到当前对象的colFactorMap中
            this.colFactorMap.get(key).merge(influenceFactor);
        }
    }

}
