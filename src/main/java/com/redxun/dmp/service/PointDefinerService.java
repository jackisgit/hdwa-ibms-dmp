package com.redxun.dmp.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.dmp.constant.BaseDecConstant;
import com.redxun.dmp.constant.CacheConstant;
import com.redxun.dmp.entity.param.PathApiParam;
import com.redxun.dmp.entity.param.PointDefinerParam;
import com.redxun.dmp.feign.DonstructionClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * @author abao
 * @since 2023/7/19
 * 加载点位定义数据
 */
@Slf4j
@Service
public class PointDefinerService {

    @Autowired
    private ClassDefinerService classDefinerService;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private PathApiService pathApiService;

    @Autowired
    private DonstructionClient donstructionClient;

    /**
     * 加载点位定义数据
     *
     * @param param
     * @return
     */
    public Map<String, JSONArray> loadPointDefiner(PointDefinerParam param) {
        try {
            long startTime = System.currentTimeMillis();
            log.warn(param.getProjectId() + "*****开始查询-点位定义数据");
            //先读取类型定义数据
            JSONArray classArray = JSONArray.parseArray(redisTemplate.opsForValue().get(param.getGroupCode() + "_" + param.getProjectId() + "_" + CacheConstant.CLASS_DEFINER));
            //存放点位集合，key为class类型---value为该类型可用的point点位数组
            Map<String, JSONArray> classToPointMap = new HashMap<>(16);
            //根据类型定义数据查询出可使用的点位定义数据
            for (Object object : classArray) {
                JSONObject temp = (JSONObject) object;
                String code = temp.getString(BaseDecConstant.CLASS_CODE);
                JsonResult jsonResult = donstructionClient.getDevicePointByClassCode(param.getProjectId(), code);
                if (jsonResult.isSuccess()) {
                    JSONArray pointArray = JSONArray.parseArray(JSON.toJSONString(jsonResult.getData()));
                    //添加属性
                    for (Object o : pointArray) {
                        JSONObject jsonObject = (JSONObject) o;
                        jsonObject.put(BaseDecConstant.FIRST_TAG, jsonObject.get(BaseDecConstant.TYPE_NAME));

                        //处理dataSource去除转义
                        String dataSource = jsonObject.getString(BaseDecConstant.DATA_SOURCE);
                        if (dataSource != null) {
                            jsonObject.put(BaseDecConstant.DATA_SOURCE, JSONArray.parseArray(dataSource));
                        }
                    }
                    if (pointArray.size() > 0) {
                        classToPointMap.put(code, pointArray);
                    }
                } else {
                    throw new RuntimeException("查询构建平台数据异常：" + jsonResult);
                }
            }
            //加入缺少的大类型定义
            classToPointMap.putAll(BaseDecConstant.POINT_DEF);
            //写入缓存
            redisTemplate.opsForValue().set(param.getGroupCode() + "_" + param.getProjectId() + "_" + CacheConstant.POINT_DEFINER, JSON.toJSONString(classToPointMap));
            log.warn(param.getProjectId() + "*****结束查询-点位定义数据-用时：" + (System.currentTimeMillis() - startTime) / 1000 + " 秒");
            return classToPointMap;
        } catch (Exception e) {
            log.error(param.getProjectId() + "查询点位定义数据异常", e);
            throw e;
        }
    }

    /**
     * 加载点位定义数据（老接口）
     *
     * @param param
     * @return
     */
    /*public Map<String, JSONArray> loadPointDefiner(PointDefinerParam param) {
        try {
            long startTime = System.currentTimeMillis();
            log.warn(param.getProjectId() + "*****开始查询-点位定义数据");
            //先读取类型定义数据
            if (Boolean.FALSE.equals(redisTemplate.hasKey(param.getGroupCode() + "_" + param.getProjectId() + "_" + CacheConstant.CLASS_DEFINER))) {
                classDefinerService.loadClassDefinerData(new ClassDefinerParam(param.getGroupCode(), param.getProjectId()));
            }
            JSONArray classArray = JSONArray.parseArray(redisTemplate.opsForValue().get(param.getGroupCode() + "_" + param.getProjectId() + "_" + CacheConstant.CLASS_DEFINER));

            //存放点位集合，key为class类型---value为该类型可用的point点位数组
            Map<String, JSONArray> classToPointMap = new HashMap<>(16);
            //根据类型定义数据查询出可使用的点位定义数据
            JSONObject requestBody;
            OkHttpClient httpClient = new OkHttpClient();

            for (Object object : classArray) {
                JSONObject temp = (JSONObject) object;
                String code = temp.getString("code");
                JSONObject paramTemp = new JSONObject();
                paramTemp.put(BaseDecConstant.CLASS_CODE, code);
                requestBody = new JSONObject();
                requestBody.put(BaseDecConstant.CRITERIA, paramTemp);
                //url的拼接参数
                String urlParam = "projectId=" + param.getProjectId() + "&groupCode=" + param.getGroupCode();
                RequestBody res = RequestBody.create(okhttp3.MediaType.parse(MediaType.APPLICATION_JSON), requestBody.toJSONString());
                // 创建 POST 请求
                Request request = new Request.Builder()
                        .url(BaseDecConstant.LOAD_POINT_URL + urlParam)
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
                classToPointMap.put(code, pointArray);
                response.close();
            }
            //写入缓存
            redisTemplate.opsForValue().set(param.getGroupCode() + "_" + param.getProjectId() + "_" + CacheConstant.POINT_DEFINER, JSON.toJSONString(classToPointMap));
            log.warn(param.getProjectId() + "*****结束加载-点位定义数据-用时：" + (System.currentTimeMillis() - startTime) / 1000 + " 秒");
            return classToPointMap;
        } catch (Exception e) {
            log.error(param.getProjectId() + "加载点位定义数据异常", e);
        }
        return null;
    }*/


    /**
     * 查询点位定义数据
     *
     * @param param
     * @return
     */
    public Object listPointDefiner(PointDefinerParam param) {
        try {
            //条件筛选，满足查询rwd数据
            JSONObject criteria = new JSONObject();
            param.getCondition().forEach((s, o) -> {
                if (s.equals(BaseDecConstant.PROJECT_ID)
                        || s.equals(BaseDecConstant.GROUP_CODE)
                        || s.equals(BaseDecConstant.CLASS_CODE)
                        || s.equals(BaseDecConstant.IBMS_SCENE_CODE)
                        || s.equals(BaseDecConstant.IBMS_CLASS_CODE)) {
                    return;
                }
                criteria.put(s, o);
            });
            //类型编码
            String classCode = (String) param.getCondition().get(BaseDecConstant.CLASS_CODE);
            //查询ibms数据
            if (param.getCondition().containsKey(BaseDecConstant.IBMS_SCENE_CODE) || param.getCondition().containsKey(BaseDecConstant.IBMS_CLASS_CODE)) {
                //路径数组
                JSONArray pathArray = new JSONArray();
                pathArray.addAll(Arrays.asList(BaseDecConstant.BASE, BaseDecConstant.PRODUCT_MODULE, param.getCondition().get(BaseDecConstant.IBMS_SCENE_CODE), BaseDecConstant.MANAGED_OBJECT, param.getCondition().get(BaseDecConstant.IBMS_CLASS_CODE), BaseDecConstant.DICTIONARY_ENCODING));
                classCode = (String) pathApiService.post(new PathApiParam(param.getProjectId(), pathArray));
            }

            JSONObject querySql = new JSONObject();
            JSONObject target = new JSONObject();
            querySql.put(BaseDecConstant.QUERY_TYPE, BaseDecConstant.SELECT);
            target.put(BaseDecConstant.SOURCE, BaseDecConstant.RWD);
            target.put(BaseDecConstant.RWD, BaseDecConstant.INFO);
            target.put(BaseDecConstant.CLASS_CODE, classCode);
            querySql.put(BaseDecConstant.TARGET, target);
            querySql.put(BaseDecConstant.CRITERIA, criteria);
            querySql.put(BaseDecConstant.PROJECT_ID, param.getProjectId());
            return pathApiService.queryRwd(querySql);
        } catch (Exception e) {
            log.error("查询点位定义数据出现异常" + e);
            throw new RuntimeException(e);
        }
    }
}
