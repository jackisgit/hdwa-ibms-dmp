package com.redxun.dmp.utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.redxun.dmp.entity.repository.RepositoryBase;
import com.redxun.dmp.entity.scene.DataObjectBase;
import com.redxun.dmp.entity.scene.DataProperty;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * @author abao
 * @since 2023/7/24
 */
public class CheckUtil {

    /**
     * 向结果列表中添加一个数据属性
     *
     * @param result 结果列表
     * @param item   待添加的数据属性
     */
    private static void add(List<DataProperty> result, DataProperty item) {
        boolean exist = false;
        for (DataProperty sp : result) {
            if (sp.equals(item)) {
                exist = true;
                break;
            }
        }
        if (!exist) {
            result.add(item);
        }
    }


    /**
     * 向结果列表中添加所有数据属性
     *
     * @param result
     * @param itemList
     */
    private static void addAll(List<DataProperty> result, List<DataProperty> itemList) {
        // 遍历待添加的数据属性列表
        for (DataProperty sp : itemList) {
            // 调用add方法向结果列表中添加数据属性
            add(result, sp);
        }
    }


    /**
     * 获取指定 Repository 中指定 DataProperty 之前的属性列表
     *
     * @param Repository   Repository 对象
     * @param dataProperty DataProperty 对象
     * @return 包含指定 DataProperty 之前的所有属性的列表
     * @throws Exception 如果发生异常
     */
    public static List<DataProperty> getPropertyBefore(RepositoryBase Repository, DataProperty dataProperty) throws Exception {
        List<DataProperty> result = new CopyOnWriteArrayList<>();
        DataProperty parentTmp = dataProperty;
        while (true) {
            if (Repository.attachPropertyToHost.containsKey(parentTmp)) {
                parentTmp = Repository.attachPropertyToHost.get(parentTmp);
            } else if (Repository.propertyToCustomObject.containsKey(parentTmp)) {
                parentTmp = Repository.customObjectToHost.get(Repository.propertyToCustomObject.get(parentTmp));
            } else if (Repository.propertyToStaticObject.containsKey(parentTmp)) {
                parentTmp = Repository.staticObjectToHost.get(Repository.propertyToStaticObject.get(parentTmp));
            } else {
                parentTmp = null;
            }

            if (parentTmp == null) {
                break;
            }

            if ("query".equals(parentTmp.propertyValueType)) {
                add(result, parentTmp);
                break;
            }
        }

        if ("static".equals(dataProperty.propertyValueType)) {
            if (!"JSONArray".equals(dataProperty.propertyValueSchema)) {
                if (Repository.attachPropertyToHost.containsKey(dataProperty)) {
                    add(result, Repository.attachPropertyToHost.get(dataProperty));
                }
            }
        } else {
            getPropertyBefore_query(Repository, dataProperty, result);
        }
        return result;
    }


    /**
     * 在查询目标中的引用为true，其他引用为false的情况下，获取属性before_query
     *
     * @param Repository   数据库实体
     * @param dataProperty 数据属性
     * @param result       结果列表
     * @throws Exception 异常
     */
    private static void getPropertyBefore_query(RepositoryBase Repository, DataProperty dataProperty, List<DataProperty> result) throws Exception {
        JSONObject sql_json = JSON.parseObject(dataProperty.querySql);

        Map<String, Map<String, Boolean>> refList = new ConcurrentHashMap<>();
        query(sql_json, refList);
        // 查询目标中的引用为true，其他引用为false
        for (String refString : refList.keySet()) {
            Map<String, Boolean> columns = refList.get(refString);
            String[] splits = refString.split("'");
            Object parentData;
            if (splits[0].startsWith("ancestor_")) {
                int generate = Integer.parseInt(splits[0].substring("ancestor_".length()));
                parentData = dataProperty;
                while (generate > 0) {
                    if (parentData instanceof DataProperty) {
                        DataProperty tmpProperty = (DataProperty) parentData;
                        if (Repository.attachPropertyToHost.containsKey(tmpProperty)) {
                            parentData = Repository.attachPropertyToHost.get(tmpProperty);
                            generate = generate - 2;
                        } else if (Repository.propertyToCustomObject.containsKey(tmpProperty)) {
                            parentData = Repository.customObjectToHost.get(Repository.propertyToCustomObject.get(tmpProperty));
                            generate--;
                        } else if (Repository.propertyToStaticObject.containsKey(tmpProperty)) {
                            parentData = Repository.propertyToStaticObject.get(tmpProperty);
                            generate--;
                        } else {
                            throw new Exception("refString ancestor error: " + refString);
                        }
                    } else {
                        DataObjectBase tmpObject = (DataObjectBase) parentData;
                        if (Repository.staticObjectToHost.containsKey(tmpObject)) {
                            parentData = Repository.staticObjectToHost.get(tmpObject);
                            generate--;
                        } else {
                            throw new Exception("refString ancestor error: " + refString);
                        }
                    }
                }
            } else {
                DataProperty equalSP = null;
                for (DataProperty DataProperty : Repository.dataObjectBase.propertyList) {
                    if (DataProperty.propertyName.equals(splits[0])) {
                        equalSP = DataProperty;
                        break;
                    }
                }
                parentData = equalSP;
            }

            List<DataProperty> spList;
            if (parentData instanceof DataProperty) {
                DataProperty tmpProperty = (DataProperty) parentData;
                spList = getProperty(Repository, tmpProperty, splits, 1);
            } else {
                DataObjectBase tmpObject = (DataObjectBase) parentData;
                spList = getProperty(Repository, tmpObject, splits, 1);
            }
            addAll(result, spList);
            // 查询中引用集合的关联依赖属性
            if (columns != null) {
                List<DataProperty> tmpList = new CopyOnWriteArrayList<>();
                for (String column : columns.keySet()) {
                    List<DataProperty> attachedInner = getAttached(Repository, spList, column);
                    tmpList.addAll(attachedInner);
                }
                result.addAll(tmpList);
            }
        }
    }

    /**
     * 沿著引用集合往下找
     *
     * @param repository
     * @param parentData
     * @param splits
     * @param splits_index
     * @return
     * @throws Exception
     */
    private static List<DataProperty> getProperty(RepositoryBase repository, DataObjectBase parentData, String[] splits, int splits_index) throws Exception {
        // 获取要查找的属性名
        String name = splits[splits_index];
        // 用于保存找到的属性
        DataProperty findSP = null;
        // 遍历父对象的属性列表
        for (DataProperty spInner : parentData.propertyList) {
            // 如果属性名与要查找的属性名相等，则将该属性保存到findSP
            if (spInner.propertyName.equals(name)) {
                findSP = spInner;
                break;
            }
        }

        // 如果找到了属性
        if (findSP != null) {
            // 继续沿着属性的引用集合往下找
            return getProperty(repository, findSP, splits, splits_index + 1);
        } else {
            // 如果没有找到属性，则抛出异常
            throw new Exception("don't contain " + name);
        }
    }


    /**
     * 根据当前所处parent级别获取依赖属性
     *
     * @param Repository
     * @param parentData
     * @param splits
     * @param splits_index
     * @return
     * @throws Exception
     */
    private static List<DataProperty> getProperty(RepositoryBase Repository, DataProperty parentData, String[] splits, int splits_index)
            throws Exception {
        List<DataProperty> result = new CopyOnWriteArrayList<>();
        if ("deamon".equals(parentData.propertyValueType)) {
            throw new Exception("ref path cant be deamon");
        }
        if (splits_index == splits.length) {
            result.add(parentData);
        } else if ("static".equals(parentData.propertyValueType) && "JSONArray".equals(parentData.propertyValueSchema)) {
            // 静态数组根据是否有匹配，找下一级Object的对应属性
            String split = splits[splits_index];
            int index_ = split.indexOf('=');
            if (index_ != -1) {
                String propertyName = split.substring(0, index_);
                String propertyValue = split.substring(index_ + 1);
                for (DataObjectBase soInner : parentData.staticArray) {
                    boolean matchInner = false;
                    for (DataProperty spInner : soInner.propertyList) {
                        if (spInner.propertyName.equals(propertyName)) {
                            if ("static".equals(spInner.propertyValueType)) {
                                matchInner = propertyValue.equals(spInner.staticValue);
                            } else {
                                matchInner = true;
                            }
                        }
                    }
                    if (matchInner) {
                        List<DataProperty> resultInner = getProperty(Repository, soInner, splits, splits_index + 1);
                        result.addAll(resultInner);
                    }
                }
            } else {
                for (DataObjectBase soInner : parentData.staticArray) {
                    DataProperty sp_attach = null;
                    for (DataProperty spInner : soInner.propertyList) {
                        if (spInner.propertyName.equals(splits[splits_index])) {
                            sp_attach = spInner;
                            break;
                        }
                    }
                    if (sp_attach != null) {
                        List<DataProperty> resultInner = getProperty(Repository, soInner, splits, splits_index);
                        result.addAll(resultInner);
                    }
                }
            }
        } else {
            String name = splits[splits_index];
            DataProperty sp_attach = null;
            if (parentData.queryAttached != null) {
                for (DataProperty spInner : parentData.queryAttached) {
                    if (spInner.propertyName.equals(name)) {
                        sp_attach = spInner;
                        break;
                    }
                }
            }
            if (sp_attach != null) {
                result = getProperty(Repository, sp_attach, splits, splits_index + 1);
            } else {
                DataProperty sp_custom = null;
                if (parentData.customObject != null) {
                    for (DataProperty spInner : parentData.customObject.propertyList) {
                        if (spInner.propertyName.equals(name)) {
                            sp_custom = spInner;
                            break;
                        }
                    }
                }
                if (sp_custom != null) {
                    result = getProperty(Repository, sp_custom, splits, splits_index + 1);
                } else if ("query".equals(parentData.propertyValueType) && splits_index == splits.length - 1) {
                    result.add(parentData);
                }
            }
        }
        return result;
    }

    /**
     * 获取指定列所关联的数据属性
     *
     * @param Repository
     * @param startList
     * @param column
     * @return
     * @throws Exception
     */
    private static List<DataProperty> getAttached(RepositoryBase Repository, List<DataProperty> startList, String column) throws Exception {
        List<DataProperty> result = new CopyOnWriteArrayList<>();
        for (DataProperty spTmp : startList) {
            DataProperty attach_column = null;
            if (spTmp.queryAttached != null) {
                for (DataProperty spTmp2 : spTmp.queryAttached) {
                    if (column.equals(spTmp2.propertyName)) {
                        if ("query".equals(spTmp2.propertyValueType)
                                && (!"JSONObject".equals(spTmp2.propertyValueSchema) && !"JSONArray".equals(spTmp2.propertyValueSchema))) {
                            attach_column = spTmp2;
                        } else if ("static".equals(spTmp2.propertyValueType)
                                && (!"JSONObject".equals(spTmp2.propertyValueSchema) && !"JSONArray".equals(spTmp2.propertyValueSchema))) {
                            attach_column = spTmp2;
                        } else {
                            throw new Exception("getAttached error: " + "propertyValueType: " + spTmp2.propertyValueType + "\t"
                                    + "propertyValueSchema: " + spTmp2.propertyValueSchema);
                        }
                        break;
                    }
                }
            }
            if (attach_column != null) {
                result.add(attach_column);
            } else {
                // 往前递归
                List<DataProperty> parent_ref_Set = getParentRefSet(Repository, spTmp);
                List<DataProperty> resultInner = getAttached(Repository, parent_ref_Set, column);
                result.addAll(resultInner);
            }
        }
        return result;
    }

    /**
     * 寻找集合依赖的集合
     *
     * @param Repository
     * @param dataProperty
     * @return
     * @throws Exception
     */
    private static List<DataProperty> getParentRefSet(RepositoryBase Repository, DataProperty dataProperty) throws Exception {
        List<DataProperty> result = new CopyOnWriteArrayList<>();
        if (!"query".equals(dataProperty.propertyValueType)) {
            return result;
        }

        JSONObject sql_json = JSON.parseObject(dataProperty.querySql);
        Map<String, Boolean> refMap = getParentRef(sql_json);
        for (String refString : refMap.keySet()) {
            String[] splits = refString.split("'");
            Object parentData;
            if (splits[0].startsWith("ancestor_")) {
                int generate = Integer.parseInt(splits[0].substring("ancestor_".length()));
                parentData = dataProperty;
                while (generate > 0) {
                    if (parentData instanceof DataProperty) {
                        DataProperty tmpProperty = (DataProperty) parentData;
                        if (Repository.attachPropertyToHost.containsKey(tmpProperty)) {
                            parentData = Repository.attachPropertyToHost.get(tmpProperty);
                            generate = generate - 2;
                        } else if (Repository.propertyToCustomObject.containsKey(tmpProperty)) {
                            parentData = Repository.customObjectToHost.get(Repository.propertyToCustomObject.get(tmpProperty));
                            generate--;
                        } else if (Repository.propertyToStaticObject.containsKey(tmpProperty)) {
                            parentData = Repository.propertyToStaticObject.get(tmpProperty);
                            generate--;
                        } else {
                            throw new Exception("refString error: " + refString);
                        }
                    } else {
                        DataObjectBase tmpObject = (DataObjectBase) parentData;
                        if (Repository.staticObjectToHost.containsKey(tmpObject)) {
                            parentData = Repository.staticObjectToHost.get(tmpObject);
                            generate--;
                        } else {
                            throw new Exception("refString error: " + refString);
                        }
                    }
                }
            } else {
                DataProperty equalSp = null;
                for (DataProperty dataPropertyTemp : Repository.dataObjectBase.propertyList) {
                    if (dataPropertyTemp.propertyName.equals(splits[0])) {
                        equalSp = dataPropertyTemp;
                        break;
                    }
                }
                parentData = equalSp;
            }

            int splitsIndex = 1;
            List<Object> tmpList = new CopyOnWriteArrayList<>();
            tmpList.add(parentData);
            for (int i = splitsIndex; i < splits.length; i++) {
                List<Object> tmpListInner = new CopyOnWriteArrayList<>();
                String split = splits[i];
                int index_ = split.indexOf('=');
                if (index_ != -1) {
                    for (Object tmpObj : tmpList) {
                        DataProperty tmpSP = (DataProperty) tmpObj;
                        if ("static".equals(tmpSP.propertyValueType) && "JSONArray".equals(tmpSP.propertyValueSchema)) {
                            String propertyName = split.substring(0, index_);
                            String propertyValue = split.substring(index_ + 1);
                            for (DataObjectBase soInner : tmpSP.staticArray) {
                                boolean matchInner = false;
                                for (DataProperty spInner : soInner.propertyList) {
                                    if (spInner.propertyName.equals(propertyName)) {
                                        if ("static".equals(spInner.propertyValueType)) {
                                            matchInner = propertyValue.equals(spInner.staticValue);
                                        } else {
                                            matchInner = true;
                                        }
                                    }
                                }
                                if (matchInner) {
                                    tmpListInner.add(soInner);
                                }
                            }

                        } else if ("query".equals(tmpSP.propertyValueType) && "JSONArray".equals(tmpSP.propertyValueSchema)) {
                            tmpListInner.add(tmpSP);
                        } else {
                            throw new Exception("getParentRefSet error: " + "propertyValueType: " + tmpSP.propertyValueType + "\t"
                                    + "propertyValueSchema: " + tmpSP.propertyValueSchema);
                        }
                    }
                } else {
                    for (Object tmpObj : tmpList) {
                        if (tmpObj instanceof DataProperty) {
                            DataProperty tmpProperty = (DataProperty) tmpObj;
                            if ("custom".equals(tmpProperty.propertyValueType)) {
                                for (DataProperty spInner : tmpProperty.customObject.propertyList) {
                                    if (spInner.propertyName.equals(split)) {
                                        tmpListInner.add(spInner);
                                    }
                                }
                            } else if ("query".equals(tmpProperty.propertyValueType) && ("JSONObject".equals(tmpProperty.propertyValueSchema)
                                    || "JSONArray".equals(tmpProperty.propertyValueSchema))) {
                                for (DataProperty spInner : tmpProperty.queryAttached) {
                                    if (spInner.propertyName.equals(split)) {
                                        tmpListInner.add(spInner);
                                    }
                                }
                            } else if ("static".equals(tmpProperty.propertyValueType) && "JSONArray".equals(tmpProperty.propertyValueSchema)) {
                                if (tmpProperty.queryAttached != null) {
                                    for (DataProperty spInner : tmpProperty.queryAttached) {
                                        if (spInner.propertyName.equals(split)) {
                                            tmpListInner.add(spInner);
                                        }
                                    }
                                }
                                for (DataObjectBase soInner : tmpProperty.staticArray) {
                                    for (DataProperty spInner : soInner.propertyList) {
                                        if (spInner.propertyName.equals(split)) {
                                            tmpListInner.add(spInner);
                                        }
                                    }
                                }
                            } else {
                                throw new Exception("getParentRefSet error: " + "propertyValueType: " + tmpProperty.propertyValueType + "\t"
                                        + "propertyValueSchema: " + tmpProperty.propertyValueSchema);
                            }
                        } else {
                            DataObjectBase tmpObject = (DataObjectBase) tmpObj;
                            for (DataProperty spInner : tmpObject.propertyList) {
                                if (spInner.propertyName.equals(split)) {
                                    tmpListInner.add(spInner);
                                }
                            }
                        }
                    }
                }
                tmpList = tmpListInner;
            }
            for (Object objInner : tmpList) {
                DataProperty spInner = (DataProperty) objInner;
                result.add(spInner);
            }
        }
        return result;
    }

    /**
     * 根据语句寻找依赖集合
     *
     * @param obj
     * @return
     * @throws Exception
     */
    private static Map<String, Boolean> getParentRef(Object obj) throws Exception {
        Map<String, Boolean> columnMap = new ConcurrentHashMap<>(16);
        if (!(obj instanceof JSONObject)) {
            return columnMap;
        }

        JSONObject sqlJson = (JSONObject) obj;
        String queryType = (String) sqlJson.get("QueryType");
        if (queryType != null) {
            if ("select".equals(queryType)) {
                JSONObject targetObject = sqlJson.getJSONObject("Target");
                if (targetObject.containsKey("Source")) {
                    String Source = targetObject.getString("Source");
                    if ("ref".equals(Source)) {
                        String ref = targetObject.getString("ref");
                        columnMap.put(ref, true);
                    }
                } else if (targetObject.get("SetOperator") != null) {
                    columnMap = getParentRef(targetObject);
                }
            } else {
                throw new Exception("get_parent_ref QueryType error: " + queryType);
            }
        } else if (sqlJson.get("SetOperator") != null) {
            String SetOperator = (sqlJson.get("SetOperator")).toString();
            if ("add".equals(SetOperator) || "merge".equals(SetOperator) || "unite".equals(SetOperator)) {
                JSONArray SetArray = (JSONArray) sqlJson.get("SetArray");
                for (Object SetArrayItem : SetArray) {
                    Map<String, Boolean> tmpMap = getParentRef(SetArrayItem);
                    for (String key : tmpMap.keySet()) {
                        columnMap.put(key, true);
                    }
                }
            } else if ("sub".equals(SetOperator)) {
                {
                    Map<String, Boolean> tmpMap = getParentRef(sqlJson.get("Set1"));
                    for (String key : tmpMap.keySet()) {
                        columnMap.put(key, true);
                    }
                }
                {
                    Map<String, Boolean> tmpMap = getParentRef(sqlJson.get("Set2"));
                    for (String key : tmpMap.keySet()) {
                        columnMap.put(key, true);
                    }
                }
            }
        }
        return columnMap;
    }

    /**
     * 查询依赖的ref集合，以及依赖哪些列
     *
     * @param sql_json
     * @param result
     * @throws Exception
     */
    public static void query(JSONObject sql_json, Map<String, Map<String, Boolean>> result) throws Exception {
        if (sql_json.containsKey("QueryType")) {
            String QueryType = (String) sql_json.get("QueryType");
            if ("select".equals(QueryType)) {
                // 查询条件和返回值中的所有列
                Map<String, Boolean> columnMap = new ConcurrentHashMap<>(16);
                if (sql_json.get("UniqueReturnColumn") != null || sql_json.get("ReturnColumns") != null) {
                    if (sql_json.get("UniqueReturnColumn") != null) {
                        Object UniqueReturnColumn = sql_json.get("UniqueReturnColumn");
                        {
                            columnMap.put((String) UniqueReturnColumn, true);
                        }
                    } else {
                        Object ReturnColumns = sql_json.get("ReturnColumns");
                        {
                            JSONArray ReturnColumnsArray = (JSONArray) ReturnColumns;
                            for (Object o : ReturnColumnsArray) {
                                String column = (String) o;
                                columnMap.put(column, true);
                            }
                        }
                    }
                }
                if (sql_json.get("GroupBy") != null) {
                    Object ReturnColumns = sql_json.get("GroupBy");
                    {
                        JSONArray ReturnColumnsArray = (JSONArray) ReturnColumns;
                        for (Object o : ReturnColumnsArray) {
                            String column = (String) o;
                            columnMap.put(column, true);
                        }
                    }
                }
                if (sql_json.get("OrderBy") != null) {
                    Object ReturnColumns = sql_json.get("OrderBy");
                    {
                        JSONArray ReturnColumnsArray = (JSONArray) ReturnColumns;
                        for (Object o : ReturnColumnsArray) {
                            JSONObject columnWrapper = (JSONObject) o;
                            Object ColumnObject = columnWrapper.get("Column");
                            String column = (String) ColumnObject;
                            columnMap.put(column, true);
                        }
                    }
                }
                {
                    JSONObject CriteriaObject = (JSONObject) sql_json.get("Criteria");
                    parseCriteriaColumn(CriteriaObject, columnMap);
                }
                // 扫描备选集合
                {
                    JSONObject Target = (JSONObject) sql_json.get("Target");
                    Map<String, Map<String, Boolean>> resultInner = parseTarget(Target, columnMap);
                    for (String refString : resultInner.keySet()) {
                        if (!result.containsKey(refString)) {
                            result.put(refString, new ConcurrentHashMap<>(16));
                        }
                        Map<String, Boolean> columnMapTmp = result.get(refString);
                        Map<String, Boolean> columnMapInner = resultInner.get(refString);
                        for (String tmp : columnMapInner.keySet()) {
                            columnMapTmp.put(tmp, true);
                        }
                    }
                }
            }

            // 扫描查询条件
            JSONObject criteriaObject = (JSONObject) sql_json.get("Criteria");
            {
                parseCriteria(criteriaObject, result);
            }
        } else if (sql_json.get("SetOperator") != null) {
            parseSet(sql_json, result);
        }
    }

    /**
     * 解析CriteriaObject中的条件，将条件存储到columnMap中
     *
     * @param CriteriaObject 包含条件的JSONObject对象
     * @param columnMap      存储条件的Map对象
     */
    private static void parseCriteriaColumn(JSONObject CriteriaObject, Map<String, Boolean> columnMap) {
        // 获取LogicOperator逻辑运算符
        Object LogicOperator = CriteriaObject.get("LogicOperator");

        if (LogicOperator != null) {
            // 将LogicOperator转换为字符串
            String LogicOperatorString = (LogicOperator).toString();

            if ("and".equals(LogicOperatorString) || "or".equals(LogicOperatorString)) {
                // 如果LogicOperator是and或or运算符，则继续解析Criterias条件数组
                JSONArray Criterias = (JSONArray) CriteriaObject.get("Criterias");

                for (Object criteria : Criterias) {
                    // 递归解析CriteriaObject中的子条件
                    JSONObject CriteriaObjectInner = (JSONObject) criteria;
                    parseCriteriaColumn(CriteriaObjectInner, columnMap);
                }
            } else if ("not".equals(LogicOperatorString)) {
                // 如果LogicOperator是not运算符，则继续解析Criteria条件
                JSONObject CriteriaObjectInner = (JSONObject) CriteriaObject.get("Criteria");
                parseCriteriaColumn(CriteriaObjectInner, columnMap);
            }
        } else {
            // 如果没有LogicOperator，则将CriteriaObject的所有key作为条件存储到columnMap中
            for (String itemKey : CriteriaObject.keySet()) {
                columnMap.put(itemKey, true);
            }
        }
    }


    /**
     * 解析查询条件
     *
     * @param CriteriaObject
     * @param result
     * @throws Exception
     */
    private static void parseCriteria(JSONObject CriteriaObject, Map<String, Map<String, Boolean>> result) throws Exception {
        // 获取逻辑运算符
        Object logicOperator = CriteriaObject.get("LogicOperator");
        if (logicOperator != null) {
            // 将逻辑运算符转换为字符串
            String LogicOperatorString = (logicOperator).toString();
            if ("and".equals(LogicOperatorString) || "or".equals(LogicOperatorString)) {
                // 获取条件列表
                JSONArray Criterias = (JSONArray) CriteriaObject.get("Criterias");
                for (Object criteria : Criterias) {
                    JSONObject CriteriaObjectInner = (JSONObject) criteria;
                    // 递归解析条件
                    parseCriteria(CriteriaObjectInner, result);
                }
            } else if ("not".equals(LogicOperatorString)) {
                // 获取单个条件
                JSONObject CriteriaObjectInner = (JSONObject) CriteriaObject.get("Criteria");
                // 递归解析条件
                parseCriteria(CriteriaObjectInner, result);
            }
        } else {
            // 遍历查询条件的键值对
            for (String itemKey : CriteriaObject.keySet()) {
                Object itemValue = CriteriaObject.get(itemKey);
                if (itemValue instanceof JSONObject) {
                    // 获取子条件
                    JSONObject valueInner = (JSONObject) itemValue;
                    // 遍历子条件的键值对
                    for (String itemKeyInner : valueInner.keySet()) {
                        Object itemValueInner = valueInner.get(itemKeyInner);
                        if ("ref".equals(itemKeyInner)) {
                            // 获取引用字符串
                            String refString = (itemValueInner).toString();
                            if (!result.containsKey(refString)) {
                                // 在结果中添加引用字符串对应的Map
                                result.put(refString, new ConcurrentHashMap<>(16));
                            }
                        } else if ("in".equals(itemKeyInner) || "notin".equals(itemKeyInner) || "array_e".equals(itemKeyInner)
                                || "array_ne".equals(itemKeyInner) || "array_include".equals(itemKeyInner) || "array_included".equals(itemKeyInner)
                                || "array_exclude".equals(itemKeyInner) || "array_intersect".equals(itemKeyInner)) {
                            // 解析集合操作
                            parseSet(itemValueInner, result);
                        }
                    }
                }
            }
        }
    }


    /**
     * 解析集合操作
     *
     * @param setDesc
     * @param result
     * @throws Exception
     */
    private static void parseSet(Object setDesc, Map<String, Map<String, Boolean>> result) throws Exception {
        if (setDesc instanceof JSONArray) {
            return;
        }
        JSONObject descSet = (JSONObject) setDesc;
        if (descSet.get("QueryType") != null) {
            query(descSet, result);
        } else if (descSet.get("SetOperator") != null) {
            String SetOperator = (descSet.get("SetOperator")).toString();
            if ("add".equals(SetOperator) || "merge".equals(SetOperator) || "unite".equals(SetOperator)) {
                // 对于集合的合并、添加、并集操作，遍历集合列表并递归解析每个集合
                JSONArray SetArray = (JSONArray) descSet.get("SetArray");
                for (Object SetArrayItem : SetArray) {
                    parseSet(SetArrayItem, result);
                }
            } else if ("sub".equals(SetOperator)) {
                // 对于集合的差集操作，分别解析两个集合并递归解析
                parseSet(descSet.get("Set1"), result);
                parseSet(descSet.get("Set2"), result);
            }
        } else {
            query(descSet, result);
        }
    }


    /**
     * 解析目标对象，返回包含目标对象引用字符串和对应列映射的Map
     *
     * @param SetDesc   目标对象
     * @param columnMap 列映射的Map
     * @return 包含目标对象引用字符串和对应列映射的Map
     * @throws Exception
     */
    private static Map<String, Map<String, Boolean>> parseTarget(JSONObject SetDesc, Map<String, Boolean> columnMap) throws Exception {
        Map<String, Map<String, Boolean>> result = new ConcurrentHashMap<>();

        // 如果SetDesc中包含"Source"字段
        if (SetDesc.containsKey("Source")) {
            String source = SetDesc.getString("Source");

            // 如果Source为"ref"
            if ("ref".equals(source)) {
                String refString = (SetDesc.get("ref")).toString();
                result.put(refString, new ConcurrentHashMap<>(16));
                Map<String, Boolean> columnMapTmp = result.get(refString);

                // 遍历columnMap并设置列映射
                for (String tmp : columnMap.keySet()) {
                    columnMapTmp.put(tmp, true);
                }
            }
        }
        // 如果SetDesc中包含"QueryType"字段
        else if (SetDesc.containsKey("QueryType")) {
            query(SetDesc, result);

            // 遍历result并设置列映射
            for (String key : result.keySet()) {
                Map<String, Boolean> columnMapTmp = result.get(key);

                for (String keyInner : columnMap.keySet()) {
                    columnMapTmp.put(keyInner, true);
                }
            }
        }
        // 如果SetDesc中包含"SetOperator"字段
        else if (SetDesc.containsKey("SetOperator")) {
            String SetOperator = SetDesc.getString("SetOperator");
            JSONArray children = new JSONArray();

            // 根据SetOperator设置children
            if ("add".equals(SetOperator) || "merge".equals(SetOperator) || "unite".equals(SetOperator)) {
                JSONArray SetArray = (JSONArray) SetDesc.get("SetArray");
                children.addAll(SetArray);
            } else if ("sub".equals(SetOperator)) {
                Object Set1 = SetDesc.get("Set1");
                Object Set2 = SetDesc.get("Set2");
                children.add(Set1);
                children.add(Set2);
            }

            // 遍历children
            for (Object child : children) {
                if (child instanceof JSONObject) {
                    JSONObject TargetInner = (JSONObject) child;

                    // 递归调用parseTarget方法
                    Map<String, Map<String, Boolean>> resultInner = parseTarget(TargetInner, columnMap);

                    // 遍历resultInner并设置列映射
                    for (String refString : resultInner.keySet()) {
                        if (!result.containsKey(refString)) {
                            result.put(refString, new ConcurrentHashMap<>());
                        }
                        Map<String, Boolean> columnMapTmp = result.get(refString);
                        Map<String, Boolean> columnMapInner = resultInner.get(refString);

                        for (String column : columnMapInner.keySet()) {
                            columnMapTmp.put(column, true);
                        }
                    }
                }
            }
        }

        return result;
    }

}
