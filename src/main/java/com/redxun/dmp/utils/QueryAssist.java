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
     * 合并指定的QueryAssist对象的行因子和列因子。
     *
     * @param queryAssistInner 要合并的QueryAssist对象
     */
    public void merge(QueryAssist queryAssistInner) {
        // 合并行因子
        this.rowFactor.merge(queryAssistInner.rowFactor);

        // 遍历指定的QueryAssist对象的列因子Map
        for (String key : queryAssistInner.colFactorMap.keySet()) {
            // 获取指定Key的列因子
            InfluenceFactor influenceFactor = queryAssistInner.colFactorMap.get(key);

            // 在当前对象的列因子Map中，如果不存在以指定Key为key的元素，则插入一个新的InfluenceFactor对象
            this.colFactorMap.putIfAbsent(key, new InfluenceFactor());

            // 合并列因子
            this.colFactorMap.get(key).merge(influenceFactor);
        }
    }

}
