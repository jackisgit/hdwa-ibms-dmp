package com.redxun.dmp.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.redxun.dmp.constant.BaseDecConstant;
import com.redxun.dmp.entity.param.InterfaceParam;
import com.redxun.dmp.entity.repository.PathDataContainer;
import com.redxun.dmp.entity.repository.RepositoryImpl;
import com.redxun.dmp.entity.scene.SceneDataSet;
import com.redxun.dmp.entity.scene.SceneDataValue;
import com.redxun.dmp.entity.scene.SceneObject;
import com.redxun.dmp.entity.scene.SceneProperty;
import com.redxun.dmp.utils.FastJsonUtil;
import com.redxun.dmp.utils.fresh.AnalysisApiJsonUtil;
import com.redxun.dmp.utils.fresh.BaseApiUtil;
import com.redxun.dmp.utils.fresh.CalculateApiJsonUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicReference;

/**
 * @author abao
 * @since 2023/7/24
 * 动态接口融合数据
 */
@Slf4j
@Service
public class DynamicInterfaceAndMergeDataService {

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    /**
     * 加载动态接口融合数据
     */
    public Object loadInterfaceAndMergeData(InterfaceParam param) {
        try {
            //加载配置数据
            JSONObject jsonObject = JSONObject.parseObject(redisTemplate.opsForValue().get(BaseDecConstant.WD + "_" + BaseDecConstant.BASE_API_JSON));
            //加载接口数据
            analysisConfig(param.getRepository(), jsonObject);
            //融合接口和数据
            boolean flag = analysisData(param.getRepository());
            //保存到数据容器
            if (flag) {
                PathDataContainer.projectMap.put(param.getProjectId(), param.getRepository());
            }
            return "ok";
        } catch (Exception e) {
            log.error("***加载动态接口融合数据异常", e);
            throw e;
        }
    }


    /**
     * 加载接口配置（接口配置文件合并，只留基础一个）
     *
     * @param param
     * @return
     */
    private JSONObject loadConfig(InterfaceParam param) {
        JSONObject jsonObject;
        //从redis读取配置数据
        switch (param.getProjectId()) {
            case BaseDecConstant.CBD_PROJECT_ID:
                jsonObject = JSONObject.parseObject(redisTemplate.opsForValue().get(BaseDecConstant.WD + "_" + BaseDecConstant.CBD_API_JSON));
                break;
            case BaseDecConstant.ZNEG_CHENG_PROJECT_ID:
                jsonObject = JSONObject.parseObject(redisTemplate.opsForValue().get(BaseDecConstant.WD + "_" + BaseDecConstant.ZENG_CHENG_API_JSON));
                break;
            case BaseDecConstant.PU_XI_PROJECT_ID:
                jsonObject = JSONObject.parseObject(redisTemplate.opsForValue().get(BaseDecConstant.WD + "_" + BaseDecConstant.PU_XI_API_JSON));
                break;
            default:
                jsonObject = JSONObject.parseObject(redisTemplate.opsForValue().get(BaseDecConstant.WD + "_" + BaseDecConstant.BASE_API_JSON));
                break;
        }
        return jsonObject;
    }

    /**
     * 解析对象和属性
     *
     * @param repository
     */
    private boolean analysisData(RepositoryImpl repository) {
        long startTime = System.currentTimeMillis();
        log.warn(repository.projectId + "*****开始-解析计算对象和属性****");
        try {
            repository.property2SDV_enable = true;
            repository.property2SDV.clear();
            AnalysisApiJsonUtil.analysisMain(repository);
            List<List<SceneProperty>> propertyList = CalculateApiJsonUtil.calculateProperty(repository);
            CalculateApiJsonUtil.calculateAll(repository, propertyList);
            repository.property2SDV_enable = false;
            repository.property2SDV.clear();
            //analysisInfo(repository);
            log.warn(repository.projectId + "*****结束-解析计算对象和属性****用时：" + (System.currentTimeMillis() - startTime) / 1000 + " 秒");
            return true;
        } catch (Exception e) {
            log.error(repository.projectId + "解析-解析计算对象和属性-出现错误", e);
            return false;
        }
    }

    /**
     * 解析接口
     *
     * @param repository
     * @param jsonObject
     */
    private void analysisConfig(RepositoryImpl repository, JSONObject jsonObject) {
        long startTime = System.currentTimeMillis();
        log.warn(repository.projectId + "*****开始-解析config.json");
        try {
            // 将 JSON 对象转换为 Java 实体类
            SceneObject baseObjectSec = new SceneObject();
            FastJsonUtil.Set_JavaObject(jsonObject, baseObjectSec);
            //基础
            SceneProperty basePropertySec = BaseApiUtil.getPropertyByName(BaseDecConstant.BASE, baseObjectSec);
            //产品模块
            SceneProperty productModuleSec = BaseApiUtil.getPropertyByName(BaseDecConstant.PRODUCT_MODULE, basePropertySec);
            for (SceneObject objSec : productModuleSec.getStatic_array()) {
                //管理对象
                SceneProperty managedObjectSec = BaseApiUtil.getPropertyByName(BaseDecConstant.MANAGED_OBJECT, objSec);
                for (SceneObject managed : managedObjectSec.getStatic_array()) {
                    //清单
                    SceneProperty detailSec = BaseApiUtil.getPropertyByName(BaseDecConstant.DETAILED_LIST, managed);
                    //清单-查询语句
                    JSONObject detailSql = JSON.parseObject(detailSec.getQuery_sql());
                    //查询条件
                    JSONObject newCriteria = new JSONObject();
                    newCriteria.put(BaseDecConstant.LOGIC_OPERATOR, BaseDecConstant.AND);
                    JSONArray newCriteriaArray = new JSONArray();

                    JSONObject criteria = detailSql.getJSONObject(BaseDecConstant.CRITERIA);
                    if (criteria.size() > 0) {
                        newCriteriaArray.add(criteria);
                    }
                    newCriteria.put(BaseDecConstant.CRITERIAS, newCriteriaArray);
                    detailSql.put(BaseDecConstant.CRITERIA, newCriteria);
                    detailSec.setQuery_sql(BaseApiUtil.jsonObjectToString(detailSql));
                }
            }
            repository.sceneJSON = jsonObject;
            repository.sceneObject = baseObjectSec;
        } catch (Exception e) {
            log.error(repository.projectId + "解析-config.json-出现错误", e);
        }
        log.warn(repository.projectId + "*****结束-解析config.json-用时：" + (System.currentTimeMillis() - startTime) / 1000 + " 秒");
    }


    /**
     * 解析基础下面的info，替换某些字段数据，ibmsxianshibianma这些
     *
     * @param repository
     */
    private void analysisInfo(RepositoryImpl repository) {
        Map<String, List<String[]>> infoReplaceMap = new ConcurrentHashMap<>(16);
        Arrays.stream(repository.sceneObject.propertyList)
                .filter(property -> property.propertyName.equals(BaseDecConstant.BASE))
                .forEach(property -> Arrays.stream(property.custom_object.propertyList)
                        .filter(property1 -> property1.propertyName.equals(BaseDecConstant.INFO_REPLACE))
                        .forEach(property1 -> Arrays.stream(property1.custom_object.propertyList).forEach(property2 -> {
                            String objType = property2.propertyName;
                            List<String[]> list = new CopyOnWriteArrayList<>();
                            Arrays.stream(property2.static_array).forEach(object -> {
                                AtomicReference<SceneProperty> from = new AtomicReference<>();
                                AtomicReference<SceneProperty> to = new AtomicReference<>();
                                Arrays.stream(object.propertyList).forEach(property3 -> {
                                    if (property3.propertyName.equals(BaseDecConstant.FROM)) {
                                        from.set(property3);
                                    }
                                    if (property3.propertyName.equals(BaseDecConstant.TO)) {
                                        to.set(property3);
                                    }
                                });

                                if (from.get() != null && to.get() != null) {
                                    String[] fromTo = new String[2];
                                    fromTo[0] = from.get().static_value;
                                    fromTo[1] = to.get().static_value;
                                    list.add(fromTo);
                                }
                            });
                            infoReplaceMap.put(objType, list);
                        })));

        repository.objectArrayDic.keySet().forEach(s -> {
            SceneDataSet sdv = repository.objectArrayDic.get(s);
            if (!repository.objTypeMap.containsKey(s)) {
                return;
            }
            if (!infoReplaceMap.containsKey(s)) {
                return;
            }
            List<String[]> oneList = infoReplaceMap.get(s);
            sdv.set.forEach(sdo -> {
                for (String[] fromTo : oneList) {
                    String from = fromTo[0];
                    String to = fromTo[1];
                    if (sdo.containsKey(from)) {
                        SceneDataValue infoValue1 = sdo.get(from);
                        SceneDataValue infoValue2 = new SceneDataValue(null, sdo, to, null);
                        infoValue2.value_prim = infoValue1.value_prim;
                        sdo.put(to, infoValue2);
                    }
                }
            });
        });
    }

}
