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
            //存放对象类型集合
            Map<String, Boolean> objTypeMap = new HashMap<>(16);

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
            //JSONObject jsonObject1= OkHttpClientUtil.httpGet("https://wzt.wanda.cn/api/api-construction-jidian/constructionJidian/core/basicObject/listObjectByProjectId?projectId=Pj2102110210","Bearer 3dff1bf2-3aee-4caa-a57c-5124360afc451");
            //JSONArray objectArray = JSONArray.parseArray(JSON.toJSONString(jsonObject1.getJSONArray("data")));

            //添加属性
            for (Object o : objectArray) {
                JSONObject jsonObject = (JSONObject) o;
                //classCode为空就是大类型
                if (jsonObject.getString(BaseDecConstant.CLASS_CODE) == null || jsonObject.getString(BaseDecConstant.CLASS_CODE).equals("null")) {
                    jsonObject.put(BaseDecConstant.CLASS_CODE, jsonObject.getString(BaseDecConstant.OBJ_TYPE));
                } else {
                    jsonObject.put(BaseDecConstant.WD_CODE, jsonObject.getString(BaseDecConstant.CLASS_CODE));
                }
                jsonObject.put(BaseDecConstant.VALID, BigInteger.ONE);
                jsonObject.put(BaseDecConstant.GROUPING, BigInteger.ONE);
                //jsonObject.put(BaseDecConstant.WD_HUIYUNBENDIBIANMA, jsonObject.getString(BaseDecConstant.LOCAL_ID));
                //jsonObject.put(BaseDecConstant.WD_HUIYUNBENDIMINGCHENG, jsonObject.getString(BaseDecConstant.LOCAL_NAME));

                String objType = jsonObject.getString(BaseDecConstant.OBJ_TYPE);
                if (jsonObject.get(BaseDecConstant.CLASS_CODE).equals(objType)) {
                    objTypeMap.put(objType, false);
                } else {
                    objTypeMap.put(objType, true);
                }

                //生成的多余一个空间对象数据
                if (jsonObject.getString(BaseDecConstant.CLASS_CODE).equals(BaseDecConstant.GENERAL_ZONE) || jsonObject.getString(BaseDecConstant.CLASS_CODE).equals(BaseDecConstant.POWER_SUPPLY_ZONE) || jsonObject.getString(BaseDecConstant.CLASS_CODE).equals(BaseDecConstant.SECURITY_ZONE)) {
                    if ("1".equals(jsonObject.getString(BaseDecConstant.IS_SPECIAL))) {
                        deleteArray.add(o);
                    }
                }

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
                }
            }

            if (projectArray.size() == 0 || systemArray.size() == 0 || buildingArray.size() == 0 || floorArray.size() == 0) {
                log.error(param.getProjectId() + "================基础数据缺失，本次同步程序不执行===============");
                return false;
            }

            //建筑和楼层的排序处理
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
                            floor.put(BaseDecConstant.SN, Integer.parseInt(i + 1 + "000") + floor.getIntValue(BaseDecConstant.SN));
                        }
                    }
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
                    String[] s = jsonObject.getString(BaseDecConstant.LOCAL_ID).split("-");
                    jsonObject.put(BaseDecConstant.sort + "1", ((JSONObject) any.get(0)).getIntValue(BaseDecConstant.SN));
                    try {
                        jsonObject.put(BaseDecConstant.sort + "2", Integer.valueOf(s[s.length - 1]));
                    } catch (NumberFormatException e) {
                        jsonObject.put(BaseDecConstant.sort + "2", 9999);
                        log.error("***设备排序字段错误，id：" + jsonObject.getString(BaseDecConstant.ID));
                    }
                }
            }

            //过滤数据
            objectArray.removeAll(deleteArray);

            //筛选对象类型集合
            for (Object object : classArray) {
                JSONObject temp = (JSONObject) object;
                String code = temp.getString(BaseDecConstant.CODE);

                //筛选类型
                //if (objTypeMap.containsKey(code) && objTypeMap.get(code)) {
                //    continue;
                //}
                JSONArray newJSONArray = objectArray.stream().filter(item -> code.equals(JSONObject.parseObject(item.toString()).getString(BaseDecConstant.CLASS_CODE))).collect(Collectors.toCollection(JSONArray::new));

                //增加类型
                if (code.equals(BaseDecConstant.SYSTEM)) {
                    newJSONArray.addAll(objectArray.stream().filter(item -> code.equals(JSONObject.parseObject(item.toString()).getString(BaseDecConstant.OBJ_TYPE))).collect(Collectors.toCollection(JSONArray::new)));
                }

                if (newJSONArray.size() < 1) {
                    continue;
                }
                classToObjectMap.put(code, newJSONArray);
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
     * 加载对象数据（老接口）
     *
     * @param param
     * @return
     */
    /*public Map<String, JSONArray> loadObjectData(ObjectParam param) {
        long startTime = System.currentTimeMillis();
        log.warn(param.getProjectId() + "*****开始下载-对象数据");
        try {
            //先读取类型定义数据
            if (Boolean.FALSE.equals(redisTemplate.hasKey(param.getGroupCode() + "_" + param.getProjectId() + "_" + CacheConstant.CLASS_DEFINER))) {
                classDefinerService.loadClassDefinerData(new ClassDefinerParam(param.getGroupCode(), param.getProjectId()));
            }
            JSONArray classArray = JSONArray.parseArray(redisTemplate.opsForValue().get(param.getGroupCode() + "_" + param.getProjectId() + "_" + CacheConstant.CLASS_DEFINER));

            //根据类型定义数据查询出可使用的点位定义数据
            JSONObject requestBody;
            OkHttpClient httpClient = new OkHttpClient();

            //存放点位集合，key为class类型---value为该类型下的对象数据
            Map<String, JSONArray> classToObjectMap = new HashMap<>(16);

            //存放对象类型集合
            Map<String, Boolean> objTypeMap = new HashMap<>(16);

            //筛选对象类型集合
            for (Object object : classArray) {
                JSONObject temp = (JSONObject) object;
                String code = temp.getString(BaseDecConstant.CODE);
                String objType = temp.getString(BaseDecConstant.OBJ_TYPE);
                if (code.equals(objType)) {
                    objTypeMap.put(objType, false);
                } else {
                    objTypeMap.put(objType, true);
                }
            }

            for (Object object : classArray) {
                JSONObject temp = (JSONObject) object;
                String code = temp.getString(BaseDecConstant.CODE);
                String objType = temp.getString(BaseDecConstant.OBJ_TYPE);

                //筛选类型
                if (objTypeMap.containsKey(code) && objTypeMap.get(code)) {
                    continue;
                }

                JSONObject paramTemp = new JSONObject();
                paramTemp.put(BaseDecConstant.CLASS_CODE, code);
                paramTemp.put(BaseDecConstant.OBJ_TYPE, objType);
                paramTemp.put(BaseDecConstant.VALID, BigInteger.ONE);
                requestBody = new JSONObject();
                requestBody.put(BaseDecConstant.CRITERIA, paramTemp);
                //url的拼接参数
                String urlParam = "projectId=" + param.getProjectId() + "&groupCode=" + param.getGroupCode();
                RequestBody res = RequestBody.create(okhttp3.MediaType.parse(com.alibaba.nacos.common.http.param.MediaType.APPLICATION_JSON), requestBody.toJSONString());
                // 创建 POST 请求
                Request request = new Request.Builder()
                        .url(BaseDecConstant.LOAD_OBJECT_URL + urlParam)
                        .post(res)
                        .header(BaseDecConstant.AUTHORIZATION, BaseDecConstant.TOKEN)
                        .build();
                // 执行 POST 请求并接收响应
                Response response = httpClient.newCall(request).execute();

                // 获取响应状态码和响应数据
                if (response.code() != 200) {
                    return null;
                }

                String responseBody = null;
                if (response.body() != null) {
                    responseBody = response.body().string();
                }
                JSONArray pointArray = JSONObject.parseObject(responseBody).getJSONArray("data");
                //添加到集合
                classToObjectMap.put(code, pointArray);
                response.close();
            }

            redisTemplate.opsForValue().set(param.getGroupCode() + "_" + param.getProjectId() + "_" + CacheConstant.OBJECT, JSON.toJSONString(classToObjectMap));

            log.warn(param.getProjectId() + "*****结束加载-对象数据-用时：" + (System.currentTimeMillis() - startTime) / 1000 + " 秒");
            return classToObjectMap;
        } catch (Exception e) {
            log.error(param.getProjectId() + "加载对象数据异常", e);
        }
        return null;
    }*/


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
     * @param param
     * @param criteriaMap
     * @return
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
        return new HashMap<>();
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
