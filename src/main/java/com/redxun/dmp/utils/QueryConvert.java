package com.redxun.dmp.utils;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.redxun.dmp.constant.BaseDecConstant;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author abao
 * @since 2023/7/24
 * 查询语句转换类
 */
public class QueryConvert {

    /**
     * 解析查询条件
     *
     * @param param
     * @param queryJson
     * @param type
     */
    public static void parseQuery(JSONObject param, JSONObject queryJson, String type) {
        JSONObject criteria = new JSONObject((Map<String, Object>) param.get(BaseDecConstant.CRITERIA_2));
        QueryConvert.parseCriteria(criteria, queryJson, type);
        if (param.containsKey("onlyCount") && param.get("onlyCount").equals(true)) {
            JSONObject aggregation = new JSONObject();
            aggregation.put("Function", "count");
            queryJson.put("Aggregation", aggregation);
        } else {
            if (param.containsKey("orders")) {
                JSONArray orderBy = new JSONArray();
                JSONArray orders = param.getJSONArray("orders");
                for (int i = 0; i < orders.size(); i++) {
                    JSONObject order = orders.getJSONObject(i);
                    JSONObject orderByItem = new JSONObject();
                    orderByItem.put("Column", order.get("column"));
                    orderByItem.put("Asc", order.getOrDefault("asc", true));
                    orderBy.add(orderByItem);
                }
                queryJson.put("OrderBy", orderBy);
            }
            if (param.containsKey("size")) {
                JSONObject limit = new JSONObject();
                int size = param.getInteger("size");
                limit.put("Count", size);
                if (param.containsKey("page")) {
                    int page = param.getInteger("page");
                    limit.put("Skip", (page - 1) * size);
                } else {
                    limit.put("Skip", 0);
                }
                queryJson.put("Limit", limit);
            }
            if (param.containsKey("withColumns")) {
                JSONArray withColumns = param.getJSONArray("withColumns");
                Map<String, Boolean> columnMap = new ConcurrentHashMap<String, Boolean>();
                for (int i = 0; i < withColumns.size(); i++) {
                    String column = withColumns.getString(i);
                    columnMap.put(column, true);
                }
                //默认显示的字段
                String[] needs = {"id", "name", "localId", "localName", "projectId", "classCode", "objType", "valid", "grouping"};
                for (String need : needs) {
                    if (!columnMap.containsKey(need)) {
                        withColumns.add(need);
                    }
                }
                queryJson.put("ReturnColumns", withColumns);
            }
        }
    }

    /**
     * 解析查询条件
     *
     * @param criteriaFrom
     * @param sdkQueryJson
     * @param type
     */
    public static void parseCriteria(JSONObject criteriaFrom, JSONObject sdkQueryJson, String type) {
        JSONObject target = new JSONObject();
        JSONArray criterias = new JSONArray();
        JSONObject criteriaLeft = new JSONObject();
        if ("relation_object".equals(type)) {
            JSONObject relationFrom = (JSONObject) criteriaFrom.get("objectCriteria");
            JSONObject sdkQueryJson1 = new JSONObject();
            parseCriteria(relationFrom, sdkQueryJson1, "object");

            String graphCode = criteriaFrom.getString("graphCode");
            String relCode = criteriaFrom.getString("relCode");
            target.put("Source", "rwd");
            target.put("rwd", "relation");
            if (graphCode != null) {
                target.put("graphCode", graphCode);
            }
            if (relCode != null) {
                target.put("relCode", relCode);
            }

            for (String key : criteriaFrom.keySet()) {
                if ("projectId".equals(key) || "groupCode".equals(key) || "graphCode".equals(key) || "relCode".equals(key)
                        || "objectCriteria".equals(key)) {
                    continue;
                }
                criteriaLeft.put(key, criteriaFrom.get(key));
            }

            JSONObject sdkQueryJsonIn = new JSONObject();
            sdkQueryJsonIn.put("Target", target);
            JSONObject otherCriteria = parseCriteriaInner(criteriaLeft);
            if (criteriaLeft.containsKey("objFrom")) {
                sdkQueryJsonIn.put("UniqueReturnColumn", "objTo");
            } else {
                sdkQueryJsonIn.put("UniqueReturnColumn", "objFrom");
            }
            sdkQueryJsonIn.put("Criteria", otherCriteria);
            sdkQueryJsonIn.put("QueryType", "select");

            JSONObject criteriaInner = sdkQueryJson1.getJSONObject("Criteria");
            JSONObject criteriaMerge;
            JSONObject in = new JSONObject();
            in.put("in", sdkQueryJsonIn);
            JSONObject idIn = new JSONObject();
            idIn.put("id", in);
            if (criteriaInner.containsKey("LogicOperator")) {
                if ("and".equals(criteriaInner.getString("LogicOperator"))) {
                    JSONArray criteriasInner = criteriaInner.getJSONArray("Criterias");
                    criteriasInner.add(idIn);
                    criteriaMerge = criteriaInner;
                } else {
                    criteriaMerge = new JSONObject();
                    criteriaMerge.put("LogicOperator", "and");
                    JSONArray criteriasInner = new JSONArray();
                    criteriasInner.add(criteriaInner);
                    criteriasInner.add(idIn);
                    criteriaMerge.put("Criterias", criteriasInner);
                }
            } else {
                criteriaInner.put("id", in);
                criteriaMerge = criteriaInner;
            }
            sdkQueryJson.put("Target", sdkQueryJson1.get("Target"));
            sdkQueryJson.put("Criteria", criteriaMerge);
            sdkQueryJson.put("QueryType", "select");
            return;
        }

        if ("object".equals(type)) {
            String sceneCode = criteriaFrom.getString("ibmsSceneCode");
            if (sceneCode != null) {
                String ibmsClassCode = criteriaFrom.getString("ibmsClassCode");
                target.put("Source", "ref");
                target.put("ref", "基础'产品模块'id=" + sceneCode + "'管理对象'id=" + ibmsClassCode + "'清单");

                for (String key : criteriaFrom.keySet()) {
                    if ("projectId".equals(key) || "groupCode".equals(key) || "objType".equals(key) || "classCode".equals(key)
                            || "ibmsSceneCode".equals(key) || "ibmsClassCode".equals(key)) {
                        continue;
                    }
                    criteriaLeft.put(key, criteriaFrom.get(key));
                }
            } else {
                target.put("Source", "rwd");
                target.put("rwd", "object");
                String objType = criteriaFrom.getString("objType");
                if (objType != null) {
                    target.put("objType", objType);
                }
                if (criteriaFrom.containsKey("classCode")) {
                    Object classCodeOri = criteriaFrom.get("classCode");
                    String classCodeOne = null;
                    JSONArray classCodeArray = null;
                    if (classCodeOri instanceof String) {
                        classCodeOne = criteriaFrom.getString("classCode");
                    } else if (classCodeOri instanceof JSONArray) {
                        classCodeArray = (JSONArray) classCodeOri;
                        if (classCodeArray.size() == 1) {
                            classCodeOne = classCodeArray.getString(0);
                        }
                    }
                    if (classCodeOne != null) {
                        if (classCodeOne.indexOf('&') == -1) {
                            target.put("classCode", classCodeOne);
                        } else {
                            String[] splits = classCodeOne.split("&");
                            target.put("classCode", splits[0]);
                            JSONObject citeriaInner = new JSONObject();
                            for (int i = 1; i < splits.length; i++) {
                                String split = splits[i];
                                int index = split.indexOf('=');
                                String infoCode = split.substring(0, index);
                                String infoValue = split.substring(index + 1);
                                citeriaInner.put(infoCode, infoValue);
                            }
                            criterias.add(citeriaInner);
                        }
                    } else {
                        JSONArray criteriasInner = new JSONArray();
                        if (classCodeArray != null) {
                            for (int ii = 0; ii < classCodeArray.size(); ii++) {
                                String classCode = classCodeArray.getString(ii);
                                JSONObject criteriaInner = new JSONObject();
                                if (classCode.indexOf('&') == -1) {
                                    criteriaInner.put("classCode", classCode);
                                } else {
                                    String[] splits = classCode.split("&");
                                    criteriaInner.put("classCode", splits[0]);
                                    for (int i = 1; i < splits.length; i++) {
                                        String split = splits[i];
                                        int index = split.indexOf('=');
                                        String infoCode = split.substring(0, index);
                                        String infoValue = split.substring(index + 1);
                                        criteriaInner.put(infoCode, infoValue);
                                    }
                                }
                                criteriasInner.add(criteriaInner);
                            }
                        }
                        JSONObject criteriaOr = new JSONObject();
                        criteriaOr.put("LogicOperator", "or");
                        criteriaOr.put("Criterias", criteriasInner);
                        criterias.add(criteriaOr);
                    }
                }
                if (criteriaFrom.containsKey("relationFrom")) {
                    JSONObject relationFrom = (JSONObject) criteriaFrom.get("relationFrom");
                    JSONObject criteriaInner = parseRelation(relationFrom, true);
                    criterias.add(criteriaInner);
                }
                if (criteriaFrom.containsKey("relationTo")) {
                    JSONObject relationFrom = (JSONObject) criteriaFrom.get("relationTo");
                    JSONObject criteriaInner = parseRelation(relationFrom, false);
                    criterias.add(criteriaInner);
                }

                for (String key : criteriaFrom.keySet()) {
                    if ("projectId".equals(key) || "groupCode".equals(key) || "objType".equals(key) || "classCode".equals(key)
                            || "relationFrom".equals(key) || "relationTo".equals(key)) {
                        continue;
                    }
                    criteriaLeft.put(key, criteriaFrom.get(key));
                }
            }
        } else if ("relation".equals(type)) {
            String graphCode = criteriaFrom.getString("graphCode");
            String relCode = criteriaFrom.getString("relCode");
            target.put("Source", "rwd");
            target.put("rwd", "relation");
            if (graphCode != null) {
                target.put("graphCode", graphCode);
            }
            if (relCode != null) {
                target.put("relCode", relCode);
            }

            for (String key : criteriaFrom.keySet()) {
                if ("projectId".equals(key) || "groupCode".equals(key) || "graphCode".equals(key) || "relCode".equals(key)) {
                    continue;
                }
                criteriaLeft.put(key, criteriaFrom.get(key));
            }
        }
        sdkQueryJson.put("Target", target);

        JSONObject otherCriteria = parseCriteriaInner(criteriaLeft);

        JSONObject criteria;
        if (criterias.size() > 0) {
            criterias.add(otherCriteria);
            criteria = new JSONObject();
            criteria.put("LogicOperator", "and");
            criteria.put("Criterias", criterias);
        } else {
            criteria = otherCriteria;
        }
        sdkQueryJson.put("Criteria", criteria);
        sdkQueryJson.put("QueryType", "select");
    }

    /**
     * 解析查询关系
     *
     * @param relationFrom
     * @param isFrom
     * @return
     */
    public static JSONObject parseRelation(JSONObject relationFrom, boolean isFrom) {
        JSONObject queryInner = new JSONObject();
        queryInner.put("QueryType", "select");
        if (isFrom) {
            queryInner.put("UniqueReturnColumn", "objFrom");
        } else {
            queryInner.put("UniqueReturnColumn", "objTo");
        }
        JSONObject targetInner = new JSONObject();
        targetInner.put("Source", "rwd");
        targetInner.put("rwd", "relation");
        if (relationFrom.containsKey("graphCode")) {
            targetInner.put("graphCode", relationFrom.get("graphCode"));
        }
        if (relationFrom.containsKey("relCode")) {
            targetInner.put("relCode", relationFrom.get("relCode"));
        }
        queryInner.put("Target", targetInner);
        JSONObject criteria = new JSONObject();
        for (String key : relationFrom.keySet()) {
            if ("graphCode".equals(key) || "relCode".equals(key)) {
                continue;
            }
            criteria.put(key, relationFrom.get(key));
        }
        queryInner.put("Criteria", criteria);
        JSONObject in = new JSONObject();
        in.put("in", queryInner);
        JSONObject result = new JSONObject();
        result.put("id", in);
        return result;
    }

    /**
     * 解析表达式
     *
     * @param criteriaLeft
     * @return
     */
    public static JSONObject parseCriteriaInner(JSONObject criteriaLeft) {
        JSONObject criteria = new JSONObject();
        if (criteriaLeft.containsKey("$andornot")) {
            String setOp = (String) criteriaLeft.get("$andornot");
            if ("$and".equals(setOp) || "$or".equals(setOp)) {
                JSONArray criterias = new JSONArray();
                if ("$and".equals(setOp)) {
                    criteria.put("LogicOperator", "and");
                } else {
                    criteria.put("LogicOperator", "or");
                }
                JSONArray conditions = (JSONArray) criteriaLeft.get("$criterias");
                for (int i = 0; i < conditions.size(); i++) {
                    JSONObject condition = conditions.getJSONObject(i);
                    JSONObject resultCriteria = parseCriteriaInner(condition);
                    criterias.add(resultCriteria);
                }
                criteria.put("Criterias", criterias);
            } else if ("$not".equals(setOp)) {
                criteria.put("LogicOperator", "not");
                JSONObject condition = (JSONObject) criteriaLeft.get("$criteria");
                JSONObject resultCriteria = parseCriteriaInner(condition);
                criteria.put("Criteria", resultCriteria);
            }
        } else {
            for (String itemKey : criteriaLeft.keySet()) {
                Object itemValue = criteriaLeft.get(itemKey);
                if (itemValue instanceof JSONObject) {
                    JSONObject valueInner = (JSONObject) itemValue;
                    JSONObject matchItem = new JSONObject();
                    for (String itemKeyInner : valueInner.keySet()) {
                        Object itemValueInner = valueInner.get(itemKeyInner);
                        switch (itemKeyInner) {
                            case "$e":
                            case "$ne":
                            case "$gt":
                            case "$gte":
                            case "$lt":
                            case "$lte":
                            case "$in":
                            case "$notin":
                                matchItem.put(itemKeyInner.substring(1), itemValueInner);
                                break;
                            case "$like":
                            case "$notlike":
                                break;
                            case "$null":
                                if (itemValueInner.equals(true)) {
                                    matchItem.put("e", null);
                                } else {
                                    matchItem.put("ne", null);
                                }
                                break;
                            default:
                        }
                    }
                    criteria.put(itemKey, matchItem);
                } else if (itemValue instanceof JSONArray) {
                    JSONObject in = new JSONObject();
                    in.put("in", itemValue);
                    criteria.put(itemKey, in);
                } else {
                    criteria.put(itemKey, itemValue);
                }
            }
        }
        return criteria;
    }
}
