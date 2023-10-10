package com.redxun.dmp.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.dmp.constant.BaseDecConstant;
import com.redxun.dmp.constant.CacheConstant;
import com.redxun.dmp.entity.param.ClassDefinerParam;
import com.redxun.dmp.entity.param.ObjectParam;
import com.redxun.dmp.feign.DonstructionClient;
import com.redxun.dmp.utils.QueryConvert;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigInteger;
import java.util.HashMap;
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

    /**
     * 加载对象数据
     *
     * @param param
     * @return
     */
    public Object loadObjectData(ObjectParam param) {
        long startTime = System.currentTimeMillis();
        log.warn(param.getProjectId() + "*****开始查询-对象数据");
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
                    return null;
                }
            } else {
                throw new RuntimeException("查询构建平台数据异常");
            }

            //需要过滤的对象
            JSONArray deleteArray = new JSONArray();
            JSONArray floorArray = new JSONArray();

            //添加属性
            for (Object o : objectArray) {
                JSONObject jsonObject = (JSONObject) o;
                //classCode为空就是大类型
                if (jsonObject.getString(BaseDecConstant.CLASS_CODE) == null) {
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

                //GeneralZone 生成的多余一个空间对象数据
                if (jsonObject.getString(BaseDecConstant.CLASS_CODE).equals(BaseDecConstant.GENERAL_ZONE)) {
                    if (jsonObject.getString(BaseDecConstant.IS_SPECIAL).equals("1")) {
                        deleteArray.add(o);
                    }
                }

                //楼层数据
                if (objType.equals(BaseDecConstant.floor)) {
                    floorArray.add(o);
                }
            }

            //数据处理
            for (Object o : objectArray) {
                JSONObject jsonObject = (JSONObject) o;
                String objType = jsonObject.getString(BaseDecConstant.OBJ_TYPE);
                //解析排序字段localId，只拆解设备类，按-拆分，拆分为多个排序字段 需要最后一个元素
                if (objType.equals(BaseDecConstant.EQUIPMENT)) {
                    //取出楼层排序字段
                    JSONArray any = floorArray.stream().filter(o1 -> jsonObject.getString(BaseDecConstant.FLOOR_ID).equals(((JSONObject) o1).getString(BaseDecConstant.ID))).collect(Collectors.toCollection(JSONArray::new));

                    String[] s = jsonObject.getString(BaseDecConstant.LOCAL_ID).split("-");
                    jsonObject.put(BaseDecConstant.sort + "1", ((JSONObject) any.get(0)).getIntValue(BaseDecConstant.SN));
                    jsonObject.put(BaseDecConstant.sort + "2", Integer.valueOf(s[s.length - 1]));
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
                JSONArray newJSONArray = objectArray.stream()
                        .filter(item -> code.equals(JSONObject.parseObject(item.toString()).getString(BaseDecConstant.CLASS_CODE)))
                        .collect(Collectors.toCollection(JSONArray::new));

                //增加类型
                if (code.equals(BaseDecConstant.SYSTEM)) {
                    newJSONArray.addAll(
                            objectArray.stream()
                                    .filter(item -> code.equals(JSONObject.parseObject(item.toString()).getString(BaseDecConstant.OBJ_TYPE)))
                                    .collect(Collectors.toCollection(JSONArray::new))
                    );
                }

                if (newJSONArray.size() < 1) {
                    continue;
                }
                classToObjectMap.put(code, newJSONArray);
            }
            redisTemplate.opsForValue().set(param.getGroupCode() + "_" + param.getProjectId() + "_" + CacheConstant.OBJECT, JSON.toJSONString(classToObjectMap));
            log.warn(param.getProjectId() + "*****结束查询-对象数据-用时：" + (System.currentTimeMillis() - startTime) / 1000 + " 秒");
            return classToObjectMap;
        } catch (Exception e) {
            log.error(param.getProjectId() + "***查询对象数据异常", e);
            throw e;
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
        log.warn(param.getProjectId() + "*****开始查询-对象数据");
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
            log.error("查询对象数据出现异常:{}", ExceptionUtils.getStackTrace(e));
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
