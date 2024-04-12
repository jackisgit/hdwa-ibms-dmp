package com.redxun.dmp.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.dmp.constant.BaseDecConstant;
import com.redxun.dmp.constant.CacheConstant;
import com.redxun.dmp.entity.param.ClassDefinerParam;
import com.redxun.dmp.entity.param.ObjectParam;
import com.redxun.dmp.entity.param.RelationParam;
import com.redxun.dmp.entity.repository.PathDataContainer;
import com.redxun.dmp.entity.repository.RepositoryImpl;
import com.redxun.dmp.entity.scene.DataObject;
import com.redxun.dmp.entity.scene.DataValue;
import com.redxun.dmp.feign.DonstructionClient;
import com.redxun.dmp.utils.QueryConvert;
import com.redxun.dmp.utils.fresh.BaseApiUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigInteger;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author abao
 * @since 2023/7/18
 * 加载对象数据包括：建筑、系统、楼层、设备、空间
 */
@Slf4j
@Service
public class ObjectDataService {

    @Autowired
    private ClassDefinerService classDefinerService;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private PathApiService pathApiService;

    @Autowired
    private DonstructionClient donstructionClient;

    @Autowired
    private RelationService relationService;

    /**
     * 加载对象数据
     *
     * @param param
     * @return
     */
    public boolean loadObjectData(ObjectParam param) {
        long startTime = System.currentTimeMillis();
        log.warn(param.getProjectId() + "*****开始下载-对象数据");
        try {
            //先读取类型定义数据
            if (Boolean.FALSE.equals(redisTemplate.hasKey(param.getGroupCode() + "_" + param.getProjectId() + "_" + CacheConstant.CLASS_DEFINER))) {
                classDefinerService.loadClassDefinerData(new ClassDefinerParam(param.getGroupCode(), param.getProjectId()));
            }
            JSONArray classArray = JSONArray.parseArray(redisTemplate.opsForValue().get(param.getGroupCode() + "_" + param.getProjectId() + "_" + CacheConstant.CLASS_DEFINER));
            //存放点位集合，key为class类型---value为该类型下的对象数据
            Map<String, JSONArray> classToObjectMap = new HashMap<>(16);

            //查询项目构建机电对象列表
            JsonResult jsonResult = donstructionClient.getObjectListByProjectId(param.getProjectId());

            JSONArray objectArray;
            if (jsonResult.isSuccess()) {
                objectArray = JSONArray.parseArray(JSON.toJSONString(jsonResult.getData()));
                if (objectArray.size() < 1) {
                    log.error(param.getProjectId() + "：构建平台未查询到数据");
                    return false;
                }
            } else {
                log.error(param.getProjectId() + "：查询构建平台数据异常：" + jsonResult);
                return false;
            }

            //需要过滤的对象
            JSONArray deleteArray = new JSONArray();
            JSONArray floorArray = new JSONArray();
            JSONArray buildingArray = new JSONArray();
            JSONArray projectArray = new JSONArray();
            JSONArray systemArray = new JSONArray();

            //JSONObject jsonObject1= OkHttpClientUtil.httpGet("http://10.199.208.69:32050/construction-jidian/constructionJidian/core/basicObject/listObjectByProjectId?projectId=Pj2102110210","Bearer 041fea68-1e5a-47d3-8f11-15b0467f12b9");
            //JSONObject jsonObject1 = OkHttpClientUtil.httpGet("https://wzt.wanda.cn/api/api-construction-jidian/constructionJidian/core/basicObject/listObjectByProjectId?projectId=Pj3505030030", "Bearer 9e990ed4-fdc7-4ced-a040-acbe948a7b13");
            //JSONArray objectArray = JSONArray.parseArray(JSON.toJSONString(jsonObject1.getJSONArray("data")));

            //添加属性
            for (Object o : objectArray) {
                JSONObject jsonObject = (JSONObject) o;
                //classCode为空就是大类型
                if (jsonObject.getString(BaseDecConstant.CLASS_CODE) == null || "null".equals(jsonObject.getString(BaseDecConstant.CLASS_CODE))) {
                    jsonObject.put(BaseDecConstant.CLASS_CODE, jsonObject.getString(BaseDecConstant.OBJ_TYPE));
                } else {
                    jsonObject.put(BaseDecConstant.WD_CODE, jsonObject.getString(BaseDecConstant.CLASS_CODE));
                }
                jsonObject.put(BaseDecConstant.VALID, BigInteger.ONE);
                jsonObject.put(BaseDecConstant.GROUPING, BigInteger.ONE);
                //生成的多余一个空间对象数据
                if (jsonObject.getString(BaseDecConstant.CLASS_CODE).equals(BaseDecConstant.GENERAL_ZONE) || jsonObject.getString(BaseDecConstant.CLASS_CODE).equals(BaseDecConstant.POWER_SUPPLY_ZONE) || jsonObject.getString(BaseDecConstant.CLASS_CODE).equals(BaseDecConstant.SECURITY_ZONE)) {
                    if ("1".equals(jsonObject.getString(BaseDecConstant.IS_SPECIAL))) {
                        deleteArray.add(o);
                    }
                }

                String objType = jsonObject.getString(BaseDecConstant.OBJ_TYPE);
                switch (objType) {
                    //楼层数据
                    case BaseDecConstant.FLOOR:
                        floorArray.add(o);
                        break;
                    //建筑数据
                    case BaseDecConstant.BUILDING:
                        buildingArray.add(o);
                        break;
                    //项目数据
                    case BaseDecConstant.PROJECT:
                        projectArray.add(o);
                        break;
                    //子系统数据
                    case BaseDecConstant.SYSTEM:
                        systemArray.add(o);
                        break;
                    default:
                }
            }

            if (projectArray.size() == 0 || systemArray.size() == 0 || buildingArray.size() == 0 || floorArray.size() == 0) {
                log.error(param.getProjectId() + "================基础数据缺失，本次同步程序不执行===============");
                log.error("***project：" + projectArray.size() + "---system：" + systemArray.size() + "---building：" + buildingArray.size() + "---floor：" + floorArray.size());
                return false;
            }

            // //单建筑和多建筑和楼层的排序处理
            if (buildingArray.size() > 1) {
                //按localId 排序
                buildingArray = BaseApiUtil.jsonArraySort(buildingArray, BaseDecConstant.LOCAL_ID);
                for (int i = 0; i < buildingArray.size(); i++) {
                    //给建筑排序
                    JSONObject building = (JSONObject) buildingArray.get(i);
                    building.put(BaseDecConstant.sort + "1", Integer.valueOf(i + 1 + "000"));

                    //楼层排序属性SN加上建筑的排序值
                    for (Object o : floorArray) {
                        JSONObject floor = (JSONObject) o;
                        if (building.getString(BaseDecConstant.ID).equals(floor.getString(BaseDecConstant.BUILDING_ID))) {
                            floor.put(BaseDecConstant.SN, Integer.parseInt(i + 1 + "000") + floor.getIntValue(BaseDecConstant.SN_MINI));
                        }
                    }
                }
            } else {
                for (Object o : floorArray) {
                    JSONObject floor = (JSONObject) o;
                    floor.put(BaseDecConstant.SN, floor.getIntValue(BaseDecConstant.SN_MINI));
                }
            }

            //设备的排序处理
            for (Object o : objectArray) {
                JSONObject jsonObject = (JSONObject) o;
                String objType = jsonObject.getString(BaseDecConstant.OBJ_TYPE);
                //解析排序字段localId，只拆解设备类，按-拆分，拆分为多个排序字段 需要最后一个元素
                if (objType.equals(BaseDecConstant.EQUIPMENT)) {
                    //取出楼层排序字段SN
                    JSONArray any = floorArray.stream().filter(o1 -> jsonObject.getString(BaseDecConstant.FLOOR_ID).equals(((JSONObject) o1).getString(BaseDecConstant.ID))).collect(Collectors.toCollection(JSONArray::new));
                    if (any.size() < 1) {
                        log.warn("***该设备楼层匹配失败，id：" + jsonObject.getString(BaseDecConstant.ID) + "，floorId：" + jsonObject.getString(BaseDecConstant.FLOOR_ID));
                        continue;
                    }
                    String[] s = jsonObject.getString(BaseDecConstant.LOCAL_ID).split("-");
                    jsonObject.put(BaseDecConstant.sort + "1", ((JSONObject) any.get(0)).getIntValue(BaseDecConstant.SN));
                    try {
                        jsonObject.put(BaseDecConstant.sort + "2", Integer.valueOf(s[s.length - 1]));
                    } catch (NumberFormatException e) {
                        jsonObject.put(BaseDecConstant.sort + "2", 9999);
                        log.warn("***设备排序字段错误，id：" + jsonObject.getString(BaseDecConstant.ID));
                    }
                }
            }

            //过滤数据
            objectArray.removeAll(deleteArray);

            //筛选对象类型集合
            for (Object object : classArray) {
                JSONObject temp = (JSONObject) object;
                String code = temp.getString(BaseDecConstant.CODE);
                JSONArray newJsonArray = objectArray.stream().filter(item -> code.equals(JSONObject.parseObject(item.toString()).getString(BaseDecConstant.CLASS_CODE))).collect(Collectors.toCollection(JSONArray::new));
                //增加类型
                if (code.equals(BaseDecConstant.SYSTEM)) {
                    newJsonArray.addAll(objectArray.stream().filter(item -> code.equals(JSONObject.parseObject(item.toString()).getString(BaseDecConstant.OBJ_TYPE))).collect(Collectors.toCollection(JSONArray::new)));
                }
                if (newJsonArray.size() < 1) {
                    continue;
                }
                //添加场景类型属性
                newJsonArray.forEach(item -> {
                    ((JSONObject) item).put(BaseDecConstant.BUSINESS_UNIT, temp.get(BaseDecConstant.BUSINESS_UNIT));
                });

                classToObjectMap.put(code, newJsonArray);
            }
            //检查最终数据，如果没有 项目 系统 楼层 这些类型 就终止
            if (!classToObjectMap.containsKey(BaseDecConstant.BUILDING) || !classToObjectMap.containsKey(BaseDecConstant.PROJECT) || !classToObjectMap.containsKey(BaseDecConstant.SYSTEM) || !classToObjectMap.containsKey(BaseDecConstant.FLOOR)) {
                log.error(param.getProjectId() + "================基础数据缺失，本次同步程序不执行===============");
                return false;
            }
            redisTemplate.opsForValue().set(param.getGroupCode() + "_" + param.getProjectId() + "_" + CacheConstant.OBJECT, JSON.toJSONString(classToObjectMap));
            log.warn(param.getProjectId() + "*****结束下载-对象数据-用时：" + (System.currentTimeMillis() - startTime) / 1000 + " 秒");
            return true;
        } catch (Exception e) {
            log.error(param.getProjectId() + "***下载对象数据异常", e);
            return false;
        }
    }

    /**
     * 根据id查询对象数据Feign
     *
     * @param param
     * @return
     */
    public JSONObject getObjectDataByIdFeign(ObjectParam param) {
        //参数
        JSONObject criteria = new JSONObject();
        criteria.put(BaseDecConstant.ID, param.getId());
        param.getCondition().put(BaseDecConstant.CRITERIA_2, criteria);
        return getObjectData(param);
    }

    /**
     * 根据id集合查询对象数据
     *
     * @param param
     * @return
     */
    public Map<String, Object> listObjectDataByIdsFeign(ObjectParam param) {
        JSONObject criteria = new JSONObject();
        JSONArray jsonArray = new JSONArray();
        for (String id : param.getIds()) {
            criteria.put(BaseDecConstant.ID, id);
            param.getCondition().put(BaseDecConstant.CRITERIA_2, criteria);
            JSONObject data = getObjectData(param);
            if (data != null) {
                jsonArray.add(data);
            }
        }
        Map<String, Object> map = new HashMap<>(16);
        map.put(BaseDecConstant.DATA, jsonArray);
        map.put(BaseDecConstant.COUNT, jsonArray.size());
        return map;
    }

    /**
     * 根据关系查询对象
     *
     * @param param       查询参数对象
     * @param criteriaMap 过滤条件参数对象
     * @return 查询结果对象
     */
    public Map<String, Object> listObjectDataByRelationFeign(ObjectParam param, Map criteriaMap) {
        RelationParam relationParam = new RelationParam();
        BeanUtils.copyProperties(param, relationParam);
        Map<String, Object> resultMap = relationService.listRelationData(relationParam);
        //查询对象数据
        JSONObject criteria = new JSONObject();
        JSONArray jsonArray = new JSONArray();
        param.setCondition(new JSONObject());
        for (Object o : (JSONArray) resultMap.get(BaseDecConstant.DATA)) {
            if (criteriaMap.containsKey(BaseDecConstant.OBJ_FROM)) {
                criteria.put(BaseDecConstant.ID, ((JSONObject) o).get(BaseDecConstant.OBJ_TO));
            } else {
                criteria.put(BaseDecConstant.ID, ((JSONObject) o).get(BaseDecConstant.OBJ_FROM));
            }
            param.getCondition().put(BaseDecConstant.CRITERIA_2, criteria);
            JSONObject data = getObjectData(param);
            if (data != null) {
                jsonArray.add(data);
            }
        }
        Map<String, Object> map = new HashMap<>(16);
        map.put(BaseDecConstant.DATA, jsonArray);
        map.put(BaseDecConstant.COUNT, jsonArray.size());
        return map;
    }

    /**
     * 根据类型查询所有照明回路数据
     *
     * @param param
     * @param listClassCode 照明类型
     * @return
     */
    public Map<String, Object> listLightingCircuitByTypeFeign(ObjectParam param, List<String> listClassCode) {
        JSONArray jsonArray = new JSONArray();
        listClassCode.forEach(o -> {
            JSONObject criteria = new JSONObject();
            criteria.put(BaseDecConstant.CLASS_CODE, o);
            param.getCondition().put(BaseDecConstant.CRITERIA_2, criteria);
            JSONArray data = (JSONArray) listObjectData(param).get(BaseDecConstant.DATA);
            if (data.size() > 0) {
                jsonArray.addAll(data);
            }
        });

        Map<String, Object> map = new HashMap<>(16);
        map.put(BaseDecConstant.DATA, jsonArray);
        map.put(BaseDecConstant.COUNT, jsonArray.size());
        return map;
    }

    /**
     * 查询照明回路数据，附加配电箱和照明模块关系数据
     *
     * @param param
     * @return
     */
    public Map<String, Object> listLightingCircuitByIdsFeign(ObjectParam param) {
        JSONObject criteria = new JSONObject();
        JSONArray jsonArray = new JSONArray();

        for (String id : param.getIds()) {
            criteria.put(BaseDecConstant.ID, id);
            param.getCondition().put(BaseDecConstant.CRITERIA_2, criteria);
            //查询对象数据
            JSONObject lightingCircuit = getObjectData(param);
            if (lightingCircuit == null) {
                continue;
            }
            //属性都需要有
            lightingCircuit.put(BaseDecConstant.OWNING_CONTROL_MODULE_OBJECT, null);
            lightingCircuit.put(BaseDecConstant.OWNING_POWER_DISTRIBUTION_BOX_OBJECTS, null);
            lightingCircuit.put(BaseDecConstant.OWNING_ELECTRIC_WELL_OBJECT, null);

            //查询控制模块关系、对象
            RelationParam relationParam = new RelationParam();
            BeanUtils.copyProperties(param, relationParam);
            JSONObject temp = new JSONObject();
            temp.put(BaseDecConstant.OBJ_TO, id);
            temp.put(BaseDecConstant.REL_CODE, BaseDecConstant.EQ_CTRL);
            relationParam.getCondition().put(BaseDecConstant.CRITERIA_2, temp);
            JSONObject moduleRelation = relationService.getRelationData(relationParam);
            //objFrom为控制模块id
            if (moduleRelation != null) {
                param.setId(moduleRelation.getString(BaseDecConstant.OBJ_FROM));
                JSONObject module = getObjectDataByIdFeign(param);
                lightingCircuit.put(BaseDecConstant.OWNING_CONTROL_MODULE_OBJECT, module);
                //根据控制模块查询配电箱对象
                if (module != null) {
                    temp.put(BaseDecConstant.OBJ_TO, module.getString(BaseDecConstant.ID));
                    temp.put(BaseDecConstant.REL_CODE, BaseDecConstant.EQ_NORMAL);
                    relationParam.getCondition().put(BaseDecConstant.CRITERIA_2, temp);
                    JSONObject distributionBoxRelation = relationService.getRelationData(relationParam);
                    if (distributionBoxRelation != null) {
                        param.setId(distributionBoxRelation.getString(BaseDecConstant.OBJ_FROM));
                        lightingCircuit.put(BaseDecConstant.OWNING_POWER_DISTRIBUTION_BOX_OBJECTS, getObjectDataByIdFeign(param));
                    }
                }
            }
            //查询所属电井对象，因为回路和电井绑定了Eq2Sp关系，直接用所属楼层id就可以查
            if (lightingCircuit.get(BaseDecConstant.LOCATION_SPACE_ID) != null) {
                param.setId(lightingCircuit.getString(BaseDecConstant.LOCATION_SPACE_ID));
                lightingCircuit.put(BaseDecConstant.OWNING_ELECTRIC_WELL_OBJECT, getObjectDataByIdFeign(param));
            }

            jsonArray.add(lightingCircuit);
        }

        Map<String, Object> map = new HashMap<>(16);
        map.put(BaseDecConstant.DATA, jsonArray);
        map.put(BaseDecConstant.COUNT, jsonArray.size());
        return map;
    }

    /**
     * 根据名称（localName）模糊查询设备数据（当前只返回id字段）
     *
     * @param param 对象参数
     * @return 返回对象数据的JsonResult
     */
    public JsonResult<?> listObjectDataByNameFeign(ObjectParam param) {
        // 获取项目对应的Repository
        RepositoryImpl repository = PathDataContainer.projectMap.get(param.getProjectId());
        JSONArray jsonArray = new JSONArray();
        // 判断Repository是否存在且不为空且设备数据不为空
        if (repository != null && repository.objectArrayDic.size() > 0 && repository.objectArrayDic.get(BaseDecConstant.EQUIPMENT).set.size() > 0) {
            // 获取设备数据
            List<DataObject> list = repository.objectArrayDic.get(BaseDecConstant.EQUIPMENT).set;
            // 遍历设备数据
            list.forEach(dataObject -> {
                Map<String, DataValue> map = dataObject.valueObject;
                // 获取设备的本地名称
                String localName = map.get(BaseDecConstant.LOCAL_NAME).valuePrim.value.toString();
                // 判断本地名称是否包含指定的名称
                if (localName.contains(param.getLocalName())) {
                    JSONObject jsonObject1 = new JSONObject();
                    jsonObject1.put(BaseDecConstant.ID, map.get(BaseDecConstant.ID).valuePrim.value.toString());
                    jsonObject1.put(BaseDecConstant.LOCAL_ID, map.get(BaseDecConstant.LOCAL_ID).valuePrim.value.toString());
                    jsonObject1.put(BaseDecConstant.LOCAL_NAME, map.get(BaseDecConstant.LOCAL_NAME).valuePrim.value.toString());
                    jsonObject1.put(BaseDecConstant.CLASS_CODE, map.get(BaseDecConstant.CLASS_CODE).valuePrim.value.toString());
                    //摄像机 的摄像头类型属性
                    if (map.get(BaseDecConstant.CAMERA_TYPE) != null) {
                        jsonObject1.put(BaseDecConstant.CAMERA_TYPE, map.get(BaseDecConstant.CAMERA_TYPE).valuePrim.value.toString());
                    }
                    jsonArray.add(jsonObject1);
                }
            });
        }

        // 创建JsonResult对象
        JsonResult<JSONArray> jsonResult = new JsonResult<>();
        // 设置JsonResult的success属性为true
        jsonResult.setSuccess(true);
        // 设置JsonResult的数据为JSONArray
        jsonResult.setData(jsonArray);
        // 返回JsonResult
        return jsonResult;
    }

    /**
     * 查询对象数据
     *
     * @param param
     * @return
     */
    public Map<String, Object> listObjectData(ObjectParam param) {
        try {
            JSONObject sqlJson = new JSONObject();
            sqlJson.put(BaseDecConstant.PROJECT_ID, param.getProjectId());
            QueryConvert.parseQuery(param.getCondition(), sqlJson, BaseDecConstant.OBJECT);
            return pathApiService.queryRwd(sqlJson);
        } catch (Exception e) {
            log.error("查询对象数据出现异常", e);
        }
        return new HashMap<>(16);
    }


    /**
     * 查询对象数据，查询一条
     *
     * @param param
     * @return
     */
    public JSONObject getObjectData(ObjectParam param) {
        try {
            JSONObject sqlJson = new JSONObject();
            sqlJson.put(BaseDecConstant.PROJECT_ID, param.getProjectId());
            QueryConvert.parseQuery(param.getCondition(), sqlJson, BaseDecConstant.OBJECT);
            return pathApiService.getQueryRwdOne(sqlJson);
        } catch (Exception e) {
            log.error("查询对象数据出现异常，查询一条", e);
        }
        return null;
    }
}
