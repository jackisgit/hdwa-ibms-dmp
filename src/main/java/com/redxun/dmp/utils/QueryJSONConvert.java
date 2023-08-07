package com.redxun.dmp.utils;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.redxun.dmp.constant.BaseDecConstant;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 查询语句转换类
 */
public class QueryJSONConvert {

    /**
     * 解析查询条件
     *
     * @param param
     * @param queryJson
     * @param type
     */
    public static void parseQuery(JSONObject param, JSONObject queryJson, String type) {
        JSONObject criteria = new JSONObject((Map<String, Object>) param.get(BaseDecConstant.CRITERIA_2));
        QueryJSONConvert.Parse_criteria(criteria, queryJson, type);
        if (param.containsKey("onlyCount") && param.get("onlyCount").equals(true)) {
            JSONObject aggregation = new JSONObject();
            aggregation.put("Function", "count");
            queryJson.put("Aggregation", aggregation);
        } else {
            // TODO: 2023/8/7 其它条件不生效 
            if (param.containsKey("orders")) {
                JSONArray OrderBy = new JSONArray();
                JSONArray orders = param.getJSONArray("orders");
                for (int i = 0; i < orders.size(); i++) {
                    JSONObject order = orders.getJSONObject(i);
                    JSONObject OrderByItem = new JSONObject();
                    OrderByItem.put("Column", order.get("column"));
                    if (!order.containsKey("asc")) {
                        OrderByItem.put("Asc", true);
                    } else {
                        OrderByItem.put("Asc", order.get("asc"));
                    }
                    OrderBy.add(OrderByItem);
                }
                queryJson.put("OrderBy", OrderBy);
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
                String[] needs = {"id", "name", "localId", "localName", "projectId", "classCode", "objType", "valid", "createTime", "createApp",
                        "updateTime", "updateApp", "grouping", "virtualInfoCodes"};
                for (String need : needs) {
                    if (!columnMap.containsKey(need)) {
                        withColumns.add(need);
                    }
                }
                queryJson.put("ReturnColumns", withColumns);
            }
        }
    }

    public static void Parse_criteria(JSONObject criteriaFrom, JSONObject sdk_query_json, String type) {
        JSONObject Target = new JSONObject();
        JSONArray Criterias = new JSONArray();
        JSONObject criteriaLeft = new JSONObject();
        if (type.equals("relation_object")) {
            JSONObject relationFrom = (JSONObject) criteriaFrom.get("objectCriteria");
            JSONObject sdk_query_json1 = new JSONObject();
            Parse_criteria(relationFrom, sdk_query_json1, "object");

            String graphCode = criteriaFrom.getString("graphCode");
            String relCode = criteriaFrom.getString("relCode");
            Target.put("Source", "rwd");
            Target.put("rwd", "relation");
            if (graphCode != null) {
                Target.put("graphCode", graphCode);
            }
            if (relCode != null) {
                Target.put("relCode", relCode);
            }

            for (String key : criteriaFrom.keySet()) {
                if (key.equals("projectId") || key.equals("groupCode") || key.equals("graphCode") || key.equals("relCode")
                        || key.equals("objectCriteria")) {
                    continue;
                }
                criteriaLeft.put(key, criteriaFrom.get(key));
            }

            JSONObject sdk_query_json_in = new JSONObject();
            sdk_query_json_in.put("Target", Target);
            JSONObject OtherCriteria = Parse_crieria_inner(criteriaLeft);
            if (criteriaLeft.containsKey("objFrom")) {
                sdk_query_json_in.put("UniqueReturnColumn", "objTo");
            } else {
                sdk_query_json_in.put("UniqueReturnColumn", "objFrom");
            }
            sdk_query_json_in.put("Criteria", OtherCriteria);
            sdk_query_json_in.put("QueryType", "select");

            JSONObject CriteriaInner = sdk_query_json1.getJSONObject("Criteria");
            JSONObject CriteriaMerge;
            JSONObject in = new JSONObject();
            in.put("in", sdk_query_json_in);
            JSONObject id_in = new JSONObject();
            id_in.put("id", in);
            if (CriteriaInner.containsKey("LogicOperator")) {
                if (CriteriaInner.getString("LogicOperator").equals("and")) {
                    JSONArray CriteriasInner = CriteriaInner.getJSONArray("Criterias");
                    CriteriasInner.add(id_in);
                    CriteriaMerge = CriteriaInner;
                } else {
                    CriteriaMerge = new JSONObject();
                    CriteriaMerge.put("LogicOperator", "and");
                    JSONArray CriteriasInner = new JSONArray();
                    CriteriasInner.add(CriteriaInner);
                    CriteriasInner.add(id_in);
                    CriteriaMerge.put("Criterias", CriteriasInner);
                }
            } else {
                CriteriaInner.put("id", in);
                CriteriaMerge = CriteriaInner;
            }
            sdk_query_json.put("Target", sdk_query_json1.get("Target"));
            sdk_query_json.put("Criteria", CriteriaMerge);
            sdk_query_json.put("QueryType", "select");
            return;
        }

        if (type.equals("object")) {
            String sceneCode = criteriaFrom.getString("ibmsSceneCode");
            if (sceneCode != null) {
                String ibmsClassCode = criteriaFrom.getString("ibmsClassCode");
                Target.put("Source", "ref");
                Target.put("ref", "基础'产品模块'id=" + sceneCode + "'管理对象'id=" + ibmsClassCode + "'清单");

                for (String key : criteriaFrom.keySet()) {
                    if (key.equals("projectId") || key.equals("groupCode") || key.equals("objType") || key.equals("classCode")
                            || key.equals("ibmsSceneCode") || key.equals("ibmsClassCode")) {
                        continue;
                    }
                    criteriaLeft.put(key, criteriaFrom.get(key));
                }
            } else {
                Target.put("Source", "rwd");
                Target.put("rwd", "object");
                String objType = criteriaFrom.getString("objType");
                if (objType != null) {
                    Target.put("objType", objType);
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
                        String classCode = classCodeOne;
                        if (classCode.indexOf('&') == -1) {
                            Target.put("classCode", classCode);
                        } else {
                            String[] splits = classCode.split("&");
                            Target.put("classCode", splits[0]);
                            JSONObject CriteriaInner = new JSONObject();
                            for (int i = 1; i < splits.length; i++) {
                                String split = splits[i];
                                int index__ = split.indexOf('=');
                                String infoCode = split.substring(0, index__);
                                String infoValue = split.substring(index__ + 1);
                                CriteriaInner.put(infoCode, infoValue);
                            }
                            Criterias.add(CriteriaInner);
                        }
                    } else {
                        JSONArray CriteriasInner = new JSONArray();
                        for (int ii = 0; ii < classCodeArray.size(); ii++) {
                            String classCode = classCodeArray.getString(ii);
                            JSONObject CriteriaInner = new JSONObject();
                            if (classCode.indexOf('&') == -1) {
                                CriteriaInner.put("classCode", classCode);
                            } else {
                                String[] splits = classCode.split("&");
                                CriteriaInner.put("classCode", splits[0]);
                                for (int i = 1; i < splits.length; i++) {
                                    String split = splits[i];
                                    int index__ = split.indexOf('=');
                                    String infoCode = split.substring(0, index__);
                                    String infoValue = split.substring(index__ + 1);
                                    CriteriaInner.put(infoCode, infoValue);
                                }
                            }
                            CriteriasInner.add(CriteriaInner);
                        }
                        JSONObject CriteriaOr = new JSONObject();
                        CriteriaOr.put("LogicOperator", "or");
                        CriteriaOr.put("Criterias", CriteriasInner);
                        Criterias.add(CriteriaOr);
                    }
                }
                if (criteriaFrom.containsKey("relationFrom")) {
                    JSONObject relationFrom = (JSONObject) criteriaFrom.get("relationFrom");
                    JSONObject CriteriaInner = Parse_relation(relationFrom, true);
                    Criterias.add(CriteriaInner);
                }
                if (criteriaFrom.containsKey("relationTo")) {
                    JSONObject relationFrom = (JSONObject) criteriaFrom.get("relationTo");
                    JSONObject CriteriaInner = Parse_relation(relationFrom, false);
                    Criterias.add(CriteriaInner);
                }

                for (String key : criteriaFrom.keySet()) {
                    if (key.equals("projectId") || key.equals("groupCode") || key.equals("objType") || key.equals("classCode")
                            || key.equals("relationFrom") || key.equals("relationTo")) {
                        continue;
                    }
                    criteriaLeft.put(key, criteriaFrom.get(key));
                }
            }
        } else if (type.equals("relation")) {
            String graphCode = criteriaFrom.getString("graphCode");
            String relCode = criteriaFrom.getString("relCode");
            Target.put("Source", "rwd");
            Target.put("rwd", "relation");
            if (graphCode != null) {
                Target.put("graphCode", graphCode);
            }
            if (relCode != null) {
                Target.put("relCode", relCode);
            }

            for (String key : criteriaFrom.keySet()) {
                if (key.equals("projectId") || key.equals("groupCode") || key.equals("graphCode") || key.equals("relCode")) {
                    continue;
                }
                criteriaLeft.put(key, criteriaFrom.get(key));
            }
        }
        sdk_query_json.put("Target", Target);

        JSONObject OtherCriteria = Parse_crieria_inner(criteriaLeft);

        JSONObject Criteria;
        if (Criterias.size() > 0) {
            Criterias.add(OtherCriteria);
            Criteria = new JSONObject();
            Criteria.put("LogicOperator", "and");
            Criteria.put("Criterias", Criterias);
        } else {
            Criteria = OtherCriteria;
        }
        sdk_query_json.put("Criteria", Criteria);
        sdk_query_json.put("QueryType", "select");
    }

    public static JSONObject Parse_relation(JSONObject relationFrom, boolean isFrom) {
        JSONObject queryInner = new JSONObject();
        queryInner.put("QueryType", "select");
        if (isFrom) {
            queryInner.put("UniqueReturnColumn", "objFrom");
        } else {
            queryInner.put("UniqueReturnColumn", "objTo");
        }
        JSONObject TargetInner = new JSONObject();
        TargetInner.put("Source", "rwd");
        TargetInner.put("rwd", "relation");
        if (relationFrom.containsKey("graphCode")) {
            TargetInner.put("graphCode", relationFrom.get("graphCode"));
        }
        if (relationFrom.containsKey("relCode")) {
            TargetInner.put("relCode", relationFrom.get("relCode"));
        }
        queryInner.put("Target", TargetInner);
        JSONObject Criteria = new JSONObject();
        for (String key : relationFrom.keySet()) {
            if (key.equals("graphCode") || key.equals("relCode")) {
                continue;
            }
            Criteria.put(key, relationFrom.get(key));
        }
        queryInner.put("Criteria", Criteria);
        JSONObject in = new JSONObject();
        in.put("in", queryInner);
        JSONObject result = new JSONObject();
        result.put("id", in);
        return result;
    }

    public static JSONObject Parse_objectCriteria(JSONObject relationFrom, boolean isFrom) {
        JSONObject queryInner = new JSONObject();
        JSONObject param = new JSONObject();
        param.put("criteria", relationFrom);
        parseQuery(param, queryInner, "object");
        queryInner.put("UniqueReturnColumn", "id");
        JSONObject in = new JSONObject();
        in.put("in", queryInner);
        JSONObject result = new JSONObject();
        if (isFrom) {
            result.put("objFrom", in);
        } else {
            result.put("objTo", in);
        }
        return result;
    }

    public static JSONObject Parse_crieria_inner(JSONObject criteriaLeft) {
        JSONObject Criteria = new JSONObject();
        if (criteriaLeft.containsKey("$andornot")) {
            String setOp = (String) criteriaLeft.get("$andornot");
            if (setOp.equals("$and") || setOp.equals("$or")) {
                JSONArray Criterias = new JSONArray();
                if (setOp.equals("$and")) {
                    Criteria.put("LogicOperator", "and");
                } else {
                    Criteria.put("LogicOperator", "or");
                }
                JSONArray conditions = (JSONArray) criteriaLeft.get("$criterias");
                for (int i = 0; i < conditions.size(); i++) {
                    JSONObject condition = conditions.getJSONObject(i);
                    JSONObject resultCriteria = Parse_crieria_inner(condition);
                    Criterias.add(resultCriteria);
                }
                Criteria.put("Criterias", Criterias);
            } else if (setOp.equals("$not")) {
                Criteria.put("LogicOperator", "not");
                JSONObject condition = (JSONObject) criteriaLeft.get("$criteria");
                JSONObject resultCriteria = Parse_crieria_inner(condition);
                Criteria.put("Criteria", resultCriteria);
            }
        } else {
            for (String itemKey : criteriaLeft.keySet()) {
                Object itemValue = criteriaLeft.get(itemKey);
                if (itemValue instanceof JSONObject) {
                    JSONObject valueInner = (JSONObject) itemValue;
                    JSONObject matchItem = new JSONObject();
                    for (String itemKeyInner : valueInner.keySet()) {
                        Object itemValueInner = valueInner.get(itemKeyInner);
                        if (itemKeyInner.equals("$e") || itemKeyInner.equals("$ne") || itemKeyInner.equals("$gt") || itemKeyInner.equals("$gte")
                                || itemKeyInner.equals("$lt") || itemKeyInner.equals("$lte")) {
                            matchItem.put(itemKeyInner.substring(1), itemValueInner);
                        } else if (itemKeyInner.equals("$in") || itemKeyInner.equals("$notin")) {
                            matchItem.put(itemKeyInner.substring(1), itemValueInner);
                        } else if (itemKeyInner.equals("$like") || itemKeyInner.equals("$notlike")) {

                        } else if (itemKeyInner.equals("$null")) {
                            if (itemValueInner.equals(true)) {
                                matchItem.put("e", null);
                            } else {
                                matchItem.put("ne", null);
                            }
                        }
                    }
                    Criteria.put(itemKey, matchItem);
                } else if (itemValue instanceof JSONArray) {
                    JSONObject in = new JSONObject();
                    in.put("in", itemValue);
                    Criteria.put(itemKey, in);
                } else {
                    Criteria.put(itemKey, itemValue);
                }
            }
        }
        return Criteria;
    }
}
