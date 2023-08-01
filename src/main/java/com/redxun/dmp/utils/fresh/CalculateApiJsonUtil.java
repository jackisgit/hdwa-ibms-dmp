package com.redxun.dmp.utils.fresh;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.redxun.dmp.Entity.repository.RepositoryBase;
import com.redxun.dmp.Entity.scene.*;
import com.redxun.dmp.constant.BaseDecConstant;
import com.redxun.dmp.exception.ExceptionItem;
import com.redxun.dmp.utils.*;
import lombok.extern.slf4j.Slf4j;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.*;

/**
 * @author abao
 * @since 2023/8/1
 * 计算接口对象和属性
 */
@Slf4j
public class CalculateApiJsonUtil {

    /**
     * 定义一个线程
     */
    private static ThreadPoolExecutor executor = new ThreadPoolExecutor(8, 16, 1L, TimeUnit.SECONDS, new LinkedBlockingQueue<>());


    /**
     * 计算属性
     *
     * @param repositoryBase
     * @return
     * @throws Exception
     */
    public static List<List<SceneProperty>> calculateProperty(RepositoryBase repositoryBase) throws Exception {
        // 排序
        List<SceneProperty> properties = BaseApiUtil.getPropertyListBy(repositoryBase.sceneObject);
        // 声明一个异常集合
        List<ExceptionItem> exceptionList = new CopyOnWriteArrayList<>();

        //检查sql
        properties.stream()
                .filter(property -> property.getPropertyValueType().equals(BaseDecConstant.QUERY))
                .forEach(property -> {
                    JSONObject sqlJson = null;
                    //这里如果有异常就代表json格式错误
                    try {
                        sqlJson = JSON.parseObject(property.query_sql);
                    } catch (Exception e) {
                        ExceptionItem exceptionItem = null;
                        try {
                            exceptionItem = new ExceptionItem(PathUtil.getPropertyPath(repositoryBase, property), "Json格式错误", property.query_sql);
                        } catch (Exception e2) {
                            log.error("检查：" + BaseDecConstant.QUERY + "---出现异常");
                        }
                        exceptionList.add(exceptionItem);
                    }

                    //检查表达式格式
                    if (sqlJson != null) {
                        String queryType = (String) sqlJson.get(BaseDecConstant.QUERY_TYPE);
                        if (queryType != null) {
                            if (queryType.equals(BaseDecConstant.EXPRESSION)) {
                                String expression = (String) sqlJson.get(BaseDecConstant.EXPRESSION);
                                JSONObject criteriaObject = (JSONObject) sqlJson.get(BaseDecConstant.CRITERIA);
                                try {
                                    List<ExceptionItem> exceptionListInner = ExpressionUtil.buildAndPut(repositoryBase, property, expression, criteriaObject);
                                    exceptionList.addAll(exceptionListInner);
                                } catch (Exception e) {
                                    ExceptionItem exceptionItem = null;
                                    try {
                                        exceptionItem = new ExceptionItem(PathUtil.getPropertyPath(repositoryBase, property), "表达式格式错误", expression);
                                    } catch (Exception e2) {
                                        log.error("检查：" + BaseDecConstant.EXPRESSION + "---出现异常");
                                    }
                                    exceptionList.add(exceptionItem);
                                }
                            }
                        }
                    }
                });

        //检查deamon
        properties.stream()
                .filter(property -> property.getPropertyValueType().equals(BaseDecConstant.DEAMON))
                .forEach(property -> {
                    //转换失败代表格式错误
                    try {
                        JSON.parseObject(property.query_sql);
                    } catch (Exception e) {
                        ExceptionItem exceptionItem = null;
                        try {
                            exceptionItem = new ExceptionItem(PathUtil.getPropertyPath(repositoryBase, property), "Json格式错误", property.query_sql);
                        } catch (Exception e2) {
                            log.error("检查：" + BaseDecConstant.DEAMON + "---出现异常");
                        }
                        exceptionList.add(exceptionItem);
                    }
                });


        //检查static
        properties.stream()
                .filter(property -> property.getPropertyValueType().equals(BaseDecConstant.STATIC))
                .filter(property -> !property.propertyValueSchema.equals(BaseDecConstant.JSONARRAY) && !property.propertyValueSchema.equals(BaseDecConstant.JSONOBJECT))
                .filter(property -> repositoryBase.check_static_value_basic)
                .filter(property -> property.static_value == null || property.static_value.length() == 0)
                .forEach(property -> {
                    ExceptionItem exceptionItem = null;
                    try {
                        exceptionItem = new ExceptionItem(PathUtil.getPropertyPath(repositoryBase, property), "静态属性错误", property.static_value);
                    } catch (Exception e) {
                        log.error("检查：" + BaseDecConstant.STATIC + "---出现异常");
                    }
                    exceptionList.add(exceptionItem);
                });


        //有异常
        if (exceptionList.size() > 0) {
            throw new ExceptionWrapper(exceptionList);
        }

        //所有属性
        properties.forEach(property -> {
            try {
                //全部路径
                // TODO: 2023/8/1 优化
                //log.warn(PathUtil.getPropertyPath(repositoryBase, property));
                // TODO: 2023/8/1 优化
                List<SceneProperty> beforeList = CheckUtil.getPropertyBefore(repositoryBase, property);
                repositoryBase.beforeDic.put(property, beforeList);

                // TODO: 2023/8/1 打印
               /* for (SceneProperty temp : beforeList) {
                    log.warn(PathUtil.getPropertyPath(repositoryBase, temp));
                }*/

            } catch (ExceptionItem e) {
                exceptionList.add(e);
            } catch (ExceptionWrapper e) {
                exceptionList.addAll(e.itemList);
            } catch (Exception e) {
                log.error(e.getMessage(), e);
                try {
                    exceptionList.add(new ExceptionItem(PathUtil.getPropertyPath(repositoryBase, property), e.getMessage(), null));
                } catch (ExceptionItem ex) {
                    ex.printStackTrace();
                }
            }
        });

        //有异常
        if (exceptionList.size() > 0) {
            throw new ExceptionWrapper(exceptionList);
        }

        Map<SceneProperty, Boolean> processedDic = new ConcurrentHashMap<>(16);
        List<List<SceneProperty>> spListList = new CopyOnWriteArrayList<>();

        while (true) {
            int count = 0;
            List<SceneProperty> spInnerList = new CopyOnWriteArrayList<>();
            for (SceneProperty spInner : properties) {
                if (processedDic.containsKey(spInner)) {
                    continue;
                }
                List<SceneProperty> beforeList = repositoryBase.beforeDic.get(spInner);
                boolean allFinish = true;
                for (SceneProperty property : beforeList) {
                    if (!processedDic.containsKey(property)) {
                        allFinish = false;
                        break;
                    }
                }
                if (allFinish) {
                    count++;
                    spInnerList.add(spInner);
                }
            }
            if (count == 0) {
                break;
            }
            spListList.add(spInnerList);
            for (SceneProperty spInner : spInnerList) {
                processedDic.put(spInner, true);
            }
        }

        for (List<SceneProperty> spInnerList : spListList) {
            for (SceneProperty spInner2 : spInnerList) {
                // TODO: 2023/8/1 打印
                //log.warn(PathUtil.getPropertyPath(repositoryBase, spInner2));
                if (!repositoryBase.property2SDV.containsKey(spInner2)) {
                    repositoryBase.property2SDV.put(spInner2, new CopyOnWriteArrayList<>());
                }
            }
        }

        return spListList;
    }


    /**
     * 计算全部
     *
     * @param repositoryBase
     * @param propertyList
     * @throws Exception
     */
    public static void calculateAll(RepositoryBase repositoryBase, List<List<SceneProperty>> propertyList) throws Exception {
        repositoryBase.objectData = new SceneDataObject(repositoryBase, null, null, null, repositoryBase.sceneObject, null, null);
        repositoryBase.log_step_count(propertyList.size());
        final int[] step = {1};

        propertyList.forEach(sceneProperties -> {
            List<SceneDataValue> itemList = new CopyOnWriteArrayList<>();

            sceneProperties.forEach(property -> {
                List<SceneDataValue> sdvList = repositoryBase.property2SDV.get(property);

                if (repositoryBase.use_thread) {
                    itemList.addAll(sdvList);
                } else {
                    // TODO: 2023/8/1 打印
                   /* String path = null;
                    try {
                        path = PathUtil.getPropertyPath(repositoryBase, property);
                    } catch (ExceptionItem e) {
                        log.error(e.getMessage());
                    }
                    log.warn("ComputeOnce:" + path);*/

                    for (SceneDataValue sdv : sdvList) {
                        try {
                            calculateProperty(repositoryBase, sdv);
                        } catch (Exception e) {
                            log.error(e.getMessage(), e);

                            // TODO: 2023/8/1 打印
                            /*try {
                                String pathInner = PathUtil.getPropertyPath(repositoryBase, sdv.rel_property);
                                log.warn(pathInner + " ");
                            } catch (Exception e1) {
                                log.error(e.getMessage(), e);
                            }*/
                        }
                    }
                }
            });

            if (repositoryBase.use_thread) {
                repositoryBase.log_step_begin(step[0], sceneProperties.size(), itemList.size());
                //log.warn("ComputeStep:" + "\t" + (step[0]++) + "\t" + sceneProperties.size() + "\t" + itemList.size());
                CountDownLatch cdl = new CountDownLatch(itemList.size());
                for (SceneDataValue sdv : itemList) {
                    executor.execute(new ComputeThread(repositoryBase, sdv, cdl));
                }
                try {
                    cdl.await();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                try {
                    Thread.sleep(1000L);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                int count = 0;
                for (SceneDataValue sdv : itemList) {
                    if (sdv.last_compute_time != null) {
                        count++;
                    }
                }
                repositoryBase.log_step_end(step[0], count);
            }
        });
    }

    /**
     * 计算属性
     *
     * @param Repository
     * @param sv
     * @return
     * @throws Exception
     */
    public static boolean calculateProperty(RepositoryBase Repository, SceneDataValue sv) throws Exception {
        boolean computeValueChanged = false;
        String svPath = PathUtil.getDataPath(sv);
        //log.warn("calculateProperty: " + svPath);
        // if (svPath.equals("基础.产品模块.[ktmd].管理对象.[xinfengji].清单")) {
        // System.out.println();
        // }
        SceneDataObject objectData = sv.parentObjectData;
        SceneProperty sceneProperty = sv.rel_property;
        if (sceneProperty.propertyValueType.equals("static")) {
            if (sv.rel_property.propertyValueSchema.equals("JSONObject")) {
                sv.finish = true;
            } else if (sv.rel_property.propertyValueSchema.equals("JSONArray")) {
                boolean finish = true;
                for (SceneDataObject sdbInner : sv.value_array.set) {
                    if (sdbInner != null) {
                        SceneDataObject SODInner = (SceneDataObject) sdbInner;
                        for (String keySOD : SODInner.keySet()) {
                            SceneDataValue SVInner = SODInner.get(keySOD);
                            if (!SVInner.finish) {
                                finish = false;
                                break;
                            }
                        }
                        if (!finish) {
                            break;
                        }
                    }
                }
                if (finish) {
                    sv.finish = true;
                }
            } else {
                sv.value_prim = new SceneDataPrimitive();
                sv.value_prim.value = QueryUtil.parse_static(sceneProperty.propertyValueSchema, sceneProperty.static_value);
                sv.value_prim.change = false;
                sv.finish = true;
            }
        } else if (sceneProperty.propertyValueType.equals("query")) {
            sv.lock.lock();
            try {
                computeValueChanged = computeProperty_query(Repository, sceneProperty, sv);
            } finally {
                sv.lock.unlock();
            }
        } else if (sceneProperty.propertyValueType.equals("custom")) {
            if (sv.value_object == null) {
                sv.value_object = new SceneDataObject(Repository, objectData, sceneProperty.propertyName, null, sceneProperty.custom_object, null, null);
            }
        } else if (sceneProperty.propertyValueType.equals("deamon")) {
            JSONObject sql_json = (JSONObject) JSON.parse(sceneProperty.query_sql);
            String QueryType = (String) sql_json.get("QueryType");
            if (QueryType.endsWith("trend")) {
                if (sv.value_prim == null) {
                    sv.value_prim = new SceneDataPrimitive();
                    sv.value_prim.value = 0;
                    sv.value_prim.change = true;
                }
            } else if (QueryType.endsWith("curve")) {
                if (sv.value_array == null) {
                    sv.value_array = new SceneDataSet(false);
                    sv.value_array.setRowChange(true);
                }
            }
            JSONObject Criteria = (JSONObject) sql_json.get("Criteria");
            List<String> pointList = new CopyOnWriteArrayList<String>();
            for (String key : Criteria.keySet()) {
                JSONObject CriteriaItemValue = (JSONObject) Criteria.get(key);
                String refString = (String) CriteriaItemValue.get("ref");
                SceneDataSet sdvList = QueryUtil.parseSetRef(Repository, sv, refString, new QueryAssist(), false, true);
                for (SceneDataValue sdvInner : sdvList.singleValueSet) {
                    ConcurrentHashMap<SceneDataPrimitive, String> sdv2point = Repository.sdv2point();
                    if (sdvInner != null && sdv2point.containsKey(sdvInner.value_prim)) {
                        String point = sdv2point.get(sdvInner.value_prim);
                        pointList.add(point);
                    }
                }
            }
            Repository.deamon_sdv2pointList.put(sv, pointList);
        }
        sv.last_compute_time = new Date();

        // 检查可变性与附加属性
        boolean change = false;
        if (sv.value_array == null && sv.value_object == null && sv.value_prim == null) {
        } else if (sv.value_array != null && sv.value_object == null && sv.value_prim == null) {
            change = sv.value_array.getRowChange();
        } else if (sv.value_array == null && sv.value_object != null && sv.value_prim == null) {
            change = sv.value_object.getRowChange();
        } else if (sv.value_array == null && sv.value_object == null && sv.value_prim != null) {
            change = sv.value_prim.change;
        } else {
            throw new Exception(svPath + "\t" + "存在多种值");
        }
        if (change) {
            // 记录依赖项

            if (sv.rel_property.query_attached != null && sv.rel_property.query_attached.length > 0) {
                throw new Exception(svPath + "\t" + "是可变集合，不应该有附加属性");
            }
        }

        return computeValueChanged;
    }

    private static boolean computeProperty_query(RepositoryBase Repository, SceneProperty sceneProperty, SceneDataValue sv) throws Exception {
        SceneDataObject objectData = sv.parentObjectData;
        boolean computeValueChanged = false;
        Object valueBeforeCompute = null;
        if (Repository.enable_factor) {
            valueBeforeCompute = sv.toJSON(true, 1);
        }
        JSONObject sql_json = (JSONObject) JSON.parse(sceneProperty.query_sql);
        QueryAssist QueryAssist = new QueryAssist(Repository.enable_factor);
        Object queryResult = QueryUtil.query(Repository, sv, sql_json, QueryAssist);
        if (QueryAssist.rowChangeNeed) {
            sv.rowFactor = QueryAssist.rowFactor;
            sv.colFactorMap = QueryAssist.colFactorMap;
            Repository.dependency.add_compute(sv);
        }
        if (sceneProperty.propertyValueSchema.equals("JSONObject")) {
            // 清理Repository.dependency.sdv2Children
            if (sv.value_object != null) {
                SceneDataObject sod = sv.value_object;
                Repository.dependency.membership_delete(sod);
            }

            // 结果集的聚合选择等等
            SceneDataObject queryResultObject = null;
            if (queryResult instanceof SceneDataObject) {
                queryResultObject = (SceneDataObject) queryResult;
            } else if (queryResult instanceof SceneDataSet) {
                SceneDataSet queryResultArray = (SceneDataSet) queryResult;
                if (queryResultArray.set.size() == 0) {
                    // log.error(svPath + "\t" + "返回对象数量" + queryResultArray.set.size());
                } else if (queryResultArray.set.size() == 1) {
                    queryResultObject = queryResultArray.set.get(0);
                } else {
                    // log.error(svPath + "\t" + "返回对象数量" + queryResultArray.set.size() + "太多");
                }
            }
            if (queryResultObject != null) {
                // 往前找祖先
                SceneDataObject arrayItemTmp = queryResultObject;
                Map<String, Boolean> fatherReturnColumnMap = new ConcurrentHashMap<String, Boolean>();
                while (true) {
                    if (arrayItemTmp.parentArrayData != null || arrayItemTmp.parentObjectData != null) {
                        break;
                    }
                    if (arrayItemTmp.father == null) {
                        break;
                    }

                    if (arrayItemTmp.fatherReturnColumnMap != null) {
                        for (String frc : arrayItemTmp.fatherReturnColumnMap.keySet()) {
                            fatherReturnColumnMap.put(frc, true);
                        }
                    }
                    arrayItemTmp = arrayItemTmp.father;
                }
                SceneDataObject sod = new SceneDataObject(Repository, objectData, sceneProperty.propertyName, null, null, sceneProperty.query_attached, arrayItemTmp);
                if (fatherReturnColumnMap.size() > 0) {
                    sod.fatherReturnColumnMap = fatherReturnColumnMap;
                }
                Repository.dependency.membership_add(arrayItemTmp, sod);
                sv.value_object = sod;
            } else {
                sv.value_object = null;
            }
            if (sv.value_object != null) {
                if (queryResult instanceof SceneDataObject) {
                    queryResultObject = (SceneDataObject) queryResult;
                    sv.value_object.setRowChange(queryResultObject.getRowChange());
                    sv.value_object.setColChange(queryResultObject.getColChange());
                } else if (queryResult instanceof SceneDataSet) {
                    SceneDataSet queryResultArray = (SceneDataSet) queryResult;
                    sv.value_object.setRowChange(queryResultArray.getRowChange());
                    sv.value_object.setColChange(queryResultArray.getColChange());
                }
            }
        } else if (sceneProperty.propertyValueSchema.equals("JSONArray")) {
            // 清理Repository.dependency.sdv2Children
            if (sv.value_array != null && !sv.value_array.isSingleValueSet && sv.value_array.set != null) {
                for (int i = 0; i < sv.value_array.set.size(); i++) {
                    SceneDataObject sod = sv.value_array.set.get(i);
                    Repository.dependency.membership_delete(sod);
                }
            }

            SceneDataSet array = (SceneDataSet) queryResult;
            if (array.isSingleValueSet) {
                if (sv.value_array == null) {
                    sv.value_array = new SceneDataSet(true);
                }
                sv.value_array.singleValueSet.clear();
                for (int i = 0; i < array.singleValueSet.size(); i++) {
                    SceneDataValue arrayItem = array.singleValueSet.get(i);
                    SceneDataValue sod = new SceneDataValue(Repository, null, null, null);
                    sod.value_prim = new SceneDataPrimitive();
                    if (arrayItem == null || arrayItem.value_prim == null) {
                        sod.value_prim.value = null;
                    } else {
                        sod.value_prim.value = arrayItem.value_prim.value;
                    }
                    sv.value_array.singleValueSet.add(sod);
                }
            } else {
                if (sv.value_array == null) {
                    sv.value_array = new SceneDataSet(false);
                }
                sv.value_array.set.clear();
                for (int i = 0; i < array.set.size(); i++) {
                    SceneDataObject arrayItem = array.set.get(i);
                    // 往前找祖先
                    SceneDataObject arrayItemTmp = arrayItem;
                    Map<String, Boolean> fatherReturnColumnMap = new ConcurrentHashMap<String, Boolean>();
                    while (true) {
                        if (arrayItemTmp.parentArrayData != null || arrayItemTmp.parentObjectData != null) {
                            break;
                        }
                        if (arrayItemTmp.father == null) {
                            break;
                        }

                        if (arrayItemTmp.fatherReturnColumnMap != null) {
                            for (String frc : arrayItemTmp.fatherReturnColumnMap.keySet()) {
                                fatherReturnColumnMap.put(frc, true);
                            }
                        }
                        arrayItemTmp = arrayItemTmp.father;
                    }
                    SceneDataObject sod = new SceneDataObject(Repository, null, null, sv, null, sceneProperty.query_attached, arrayItemTmp);
                    if (fatherReturnColumnMap.size() > 0) {
                        sod.fatherReturnColumnMap = fatherReturnColumnMap;
                    }
                    Repository.dependency.membership_add(arrayItemTmp, sod);
                    boolean exist_key = false;
                    for (String keyName : KeywordUtil.keyProperty) {
                        if (sod.containsKey(keyName)) {
                            exist_key = true;
                            break;
                        }
                    }
                    // 自动生成键
                    if (!exist_key) {
                        String keyDefault = KeywordUtil.keyDefault();
                        SceneDataValue keySDV = new SceneDataValue(Repository, sod, keyDefault, null);
                        keySDV.value_prim = new SceneDataPrimitive();
                        keySDV.value_prim.value = UUID.randomUUID().toString().replaceAll("-", "");
                        keySDV.value_prim.change = false;
                        sod.put(keyDefault, keySDV);
                    }
                    sv.value_array.set.add(sod);
                }
            }
            sv.value_array.setRowChange(array.getRowChange());
            sv.value_array.setColChange(array.getColChange());
            //
            sv.value_array.path = "ref:" + PathUtil.getDataPath(sv);
        } else {
            if (sv.value_prim == null) {
                sv.value_prim = new SceneDataPrimitive();
            }
            // 计算并放入objectData中
            if (queryResult instanceof SceneDataSet) {
                SceneDataSet sdvListInner = (SceneDataSet) queryResult;
                if (sdvListInner.singleValueSet.size() == 0) {
                } else if (sdvListInner.singleValueSet.size() == 1) {
                    sv.value_prim.value = sdvListInner.singleValueSet.get(0).value_prim.value;
                } else {
                }
                sv.value_prim.change = sdvListInner.getRowChange();
            } else {
                SceneDataPrimitive sdp = (SceneDataPrimitive) queryResult;
                sv.value_prim.value = sdp.value;
                sv.value_prim.change = sdp.change;
            }
            if (sv.value_prim.change) {
                // 需要向上影响ColChange
                if (sv.parentObjectData.parentArrayData != null) {
                    if (!sv.parentObjectData.parentArrayData.value_array.getRowChange()) {
                        sv.parentObjectData.parentArrayData.value_array.setColChange(sv.myPropertyName);
                    }
                } else {
                    if (!sv.parentObjectData.getRowChange()) {
                        sv.parentObjectData.setColChange(sv.myPropertyName);
                    }
                }
            }
            if (sceneProperty.propertyValueSchema.equals("int")) {
                if (sv.value_prim.value != null) {
                    Object jt = sv.value_prim.value;
                    int jtValue;
                    if (jt instanceof Integer) {
                        jtValue = ((Integer) jt).intValue();
                    } else if (jt instanceof Long) {
                        jtValue = ((Long) jt).intValue();
                    } else if (jt instanceof Float) {
                        jtValue = ((Float) jt).intValue();
                    } else {
                        jtValue = ((Double) jt).intValue();
                    }
                    sv.value_prim.value = jtValue;
                }
            } else if (sceneProperty.propertyValueSchema.equals("double")) {
                if (sv.value_prim.value != null) {
                    Object jt = sv.value_prim.value;
                    double jtValue;
                    if (jt instanceof Integer) {
                        jtValue = ((Integer) jt).doubleValue();
                    } else if (jt instanceof Long) {
                        jtValue = ((Long) jt).doubleValue();
                    } else if (jt instanceof Float) {
                        jtValue = ((Float) jt).doubleValue();
                    } else {
                        jtValue = ((Double) jt).doubleValue();
                    }
                    sv.value_prim.value = jtValue;
                }
            }
        }
        sv.finish = true;
        Object valueAfterCompute = null;
        if (Repository.enable_factor) {
            valueAfterCompute = sv.toJSON(true, 1);
            computeValueChanged = !FastJsonCompareUtil.Instance().CompareObject(valueBeforeCompute, valueAfterCompute, true);
        }

        return computeValueChanged;
    }

    public static Object getValueObject(RepositoryBase Repository, JSONArray valuePath) {
        int index = 0;
        Object tmpData = Repository.objectData.get(valuePath.getString(index));
        index++;
        while (index < valuePath.size()) {
            if (tmpData instanceof SceneDataValue) {
                SceneDataValue currData = (SceneDataValue) tmpData;
                currData = currData.value_object.get(valuePath.getString(index));
                tmpData = currData;
                if (currData.value_array != null) {
                    if (index < valuePath.size() - 1) {
                        index++;
                        SceneDataObject matchItem = null;
                        for (String keyName : KeywordUtil.keyProperty) {
                            for (SceneDataObject sdbInner : currData.value_array.set) {
                                SceneDataObject sodInner = (SceneDataObject) sdbInner;
                                if (sodInner.containsKey(keyName) && sodInner.get(keyName).value_prim.value.equals(valuePath.getString(index))) {
                                    matchItem = sodInner;
                                    break;
                                }
                            }
                            if (matchItem != null) {
                                break;
                            }
                        }
                        tmpData = matchItem;
                    }
                }
            } else if (tmpData instanceof SceneDataObject) {
                SceneDataObject currSOD = (SceneDataObject) tmpData;
                SceneDataValue currData = currSOD.get(valuePath.getString(index));
                tmpData = currData;
                if (currData.value_array != null) {
                    if (index < valuePath.size() - 1) {
                        index++;
                        SceneDataObject matchItem = null;
                        for (String keyName : KeywordUtil.keyProperty) {
                            for (SceneDataObject sdbInner : currData.value_array.set) {
                                SceneDataObject sodInner = (SceneDataObject) sdbInner;
                                if (sodInner.containsKey(keyName) && sodInner.get(keyName).value_prim.value.equals(valuePath.getString(index))) {
                                    matchItem = sodInner;
                                    break;
                                }
                            }
                            if (matchItem != null) {
                                break;
                            }
                        }
                        tmpData = matchItem;
                    }
                }
            } else {
                break;
            }

            index++;
        }
        return tmpData;
    }

    public static Object getValueJSON(Object tmpData) {
        Object result;
        if (tmpData == null) {
            return null;
        }

        if (tmpData instanceof SceneDataValue) {
            SceneDataValue currData = (SceneDataValue) tmpData;
            int read_level = currData.rel_property == null ? 1 : Integer.parseInt(currData.rel_property.read_level);
            result = currData.toJSON(true, read_level == 0 ? -1 : read_level);
        } else {
            SceneDataObject currData = (SceneDataObject) tmpData;
            int read_level = (currData.parentArrayData != null && currData.parentArrayData.rel_property != null) ? Integer.parseInt(currData.parentArrayData.rel_property.read_level) : 1;
            result = currData.toJSON(read_level == 0 ? -1 : read_level);
        }

        return result;
    }

    public static Object getValueJSON(Object tmpData, int read_level) {
        Object result = getValueJSON(tmpData, read_level, false);
        return result;
    }

    public static Object getValueJSON(Object tmpData, int read_level, boolean with_change) {
        Object result;
        if (tmpData instanceof SceneDataValue) {
            SceneDataValue currData = (SceneDataValue) tmpData;
            result = currData.toJSON(true, read_level == 0 ? -1 : read_level, with_change);
        } else {
            SceneDataObject currData = (SceneDataObject) tmpData;
            result = currData.toJSON(read_level == 0 ? -1 : read_level, with_change);
        }

        return result;
    }
}
