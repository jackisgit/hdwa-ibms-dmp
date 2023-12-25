package com.redxun.dmp.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.dmp.constant.BaseDecConstant;
import com.redxun.dmp.constant.CacheConstant;
import com.redxun.dmp.entity.param.ClassDefinerParam;
import com.redxun.dmp.entity.param.PathApiParam;
import com.redxun.dmp.entity.repository.PathDataContainer;
import com.redxun.dmp.entity.repository.RepositoryImpl;
import com.redxun.dmp.feign.DonstructionClient;
import com.redxun.dmp.utils.FastJsonCompareUtil;
import com.redxun.dmp.utils.QueryConvert;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * @author abao
 * @since 2023/7/18
 * 类型定义数据
 */
@Slf4j
@Service
public class ClassDefinerService {

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private PathApiService pathApiService;

    @Autowired
    private DonstructionClient donstructionClient;

    /**
     * 下载类型定义数据
     *
     * @param param
     * @return
     */
    public boolean loadClassDefinerData(ClassDefinerParam param) {
        long startTime = System.currentTimeMillis();
        log.warn(param.getProjectId() + "*****开始下载-类型定义数据");
        try {
            JsonResult jsonResult = donstructionClient.getAllclassDefiner();
            if (jsonResult.isSuccess()) {
                JSONArray jsonArray = JSONArray.parseArray(JSON.toJSONString(jsonResult.getData()));
                //添加大类型定义，建筑，项目，楼层，空间
                jsonArray.addAll(BaseDecConstant.TYPE_DEF);

                //数据处理
                JSONArray remove = new JSONArray();
                for (Object o : jsonArray) {
                    JSONObject jsonObject = (JSONObject) o;
                    //系统级设备定义
                    if (jsonObject.get(BaseDecConstant.CLASS_CODE).equals(jsonObject.get(BaseDecConstant.PARENT_ID))) {
                        remove.add(o);
                    }
                    //添加属性
                    jsonObject.put(BaseDecConstant.CODE, jsonObject.get(BaseDecConstant.CLASS_CODE));
                    jsonObject.put(BaseDecConstant.OBJ_TYPE, jsonObject.get(BaseDecConstant.TYPE));
                }
                //去除系统级设备定义
                jsonArray.removeAll(remove);

                //写入缓存
                redisTemplate.opsForValue().set(param.getGroupCode() + "_" + param.getProjectId() + "_" + CacheConstant.CLASS_DEFINER, jsonArray.toJSONString());
                log.warn(param.getProjectId() + "*****结束下载-类型定义数据-用时：" + (System.currentTimeMillis() - startTime) / 1000 + " 秒");
                return true;
            } else {
                log.error(param.getProjectId() + "***构建平台接口异常", jsonResult);
                return false;
            }
        } catch (Exception e) {
            log.error(param.getProjectId() + "***下载查询定义数据异常", e);
            return false;
        }
    }

    /**
     * 加载类型定义数据（老接口）
     *
     * @param param
     * @return
     */
    /*public JSONArray loadClassDefinerData(ClassDefinerParam param) {
        long startTime = System.currentTimeMillis();
        log.warn(param.getProjectId() + "*****开始下载-类型定义数据");
        try {
            JSONObject requestBody = new JSONObject();
            requestBody.put(BaseDecConstant.CRITERIA, new JSONObject());
            OkHttpClient httpClient = new OkHttpClient();
            RequestBody res = RequestBody.create(okhttp3.MediaType.parse(MediaType.APPLICATION_JSON), requestBody.toJSONString());
            //url的拼接参数
            String urlParam = "projectId=" + param.getProjectId() + "&groupCode=" + param.getGroupCode();
            // 创建 POST 请求
            Request request = new Request.Builder()
                    .url(BaseDecConstant.LOAD_CLASS_URL + urlParam)
                    .post(res)
                    .header(BaseDecConstant.AUTHORIZATION, BaseDecConstant.TOKEN)
                    .build();
            // 执行 POST 请求并接收响应
            Response response = httpClient.newCall(request).execute();

            String responseBody = null;
            if (response.body() != null) {
                responseBody = response.body().string();
            }
            JSONArray jsonArray = JSONObject.parseObject(responseBody).getJSONArray(BaseDecConstant.DATA);

            //过滤某些无需的类型
            Iterator<Object> iterator = jsonArray.iterator();
            while (iterator.hasNext()) {
                JSONObject jsonObject = (JSONObject) iterator.next();
                String code = jsonObject.getString(BaseDecConstant.CODE);
                if (code.length() == 8 && code.equals(code.toUpperCase())) {
                    iterator.remove();
                }
            }
            // 关闭连接
            response.close();

            //写入缓存
            redisTemplate.opsForValue().set(param.getGroupCode() + "_" + param.getProjectId() + "_" + CacheConstant.CLASS_DEFINER, jsonArray.toJSONString());

            log.warn(param.getProjectId() + "*****结束加载-类型定义数据-用时：" + (System.currentTimeMillis() - startTime) / 1000 + " 秒");
            return jsonArray;
        } catch (Exception e) {
            log.error(param.getProjectId() + "加载类型定义数据异常", e);
        }
        return null;
    }*/

    /**
     * 查询类型定义数据
     *
     * @param param
     * @return
     */
    public Map<String, Object> listClassDefiner(ClassDefinerParam param) {
        try {
            //按ibms查询
            if (param.getCondition().containsKey(BaseDecConstant.IBMS) || param.getCondition().containsKey(BaseDecConstant.IBMS_SCENE_CODE) || param.getCondition().containsKey(BaseDecConstant.IBMS_CLASS_CODE)) {
                JSONArray jsonArray = new JSONArray();
                RepositoryImpl repository = PathDataContainer.projectMap.get(param.getProjectId());
                //路径数组
                JSONArray pathArray = new JSONArray();
                pathArray.addAll(Arrays.asList(BaseDecConstant.BASE, BaseDecConstant.PRODUCT_MODULE));
                //基础数据列表{"别名","名称","id","管理对象"}
                JSONArray sceneArray = (JSONArray) pathApiService.post(new PathApiParam(param.getProjectId(), pathArray));
                sceneArray.forEach(temp -> {
                    JSONArray pathArray2 = new JSONArray();
                    pathArray2.addAll(Arrays.asList(BaseDecConstant.BASE, BaseDecConstant.PRODUCT_MODULE, ((JSONObject) temp).getString(BaseDecConstant.ID), BaseDecConstant.MANAGED_OBJECT));
                    JSONArray nextArray = (JSONArray) pathApiService.post(new PathApiParam(param.getProjectId(), pathArray2));

                    nextArray.forEach(o -> {
                        JSONObject queryItem = (JSONObject) o;
                        //查询类型定义参数
                        JSONObject classItem = repository.classMap.get(queryItem.getString(BaseDecConstant.DICTIONARY_ENCODING));
                        if (classItem == null) {
                            return;
                        }
                        //追加到属性中
                        classItem.forEach((s, o1) -> {
                            //基础属性除外
                            if (s.equals(BaseDecConstant.ID) || s.equals(BaseDecConstant.NAME) || s.equals(BaseDecConstant.ALIAS_NAME)) {
                                return;
                            }
                            queryItem.put(s, o1);
                        });
                    });
                    jsonArray.addAll(nextArray);
                });

                //条件
                JSONObject matchObject = new JSONObject();
                param.getCondition().forEach((s, o) -> {
                    if (s.equals(BaseDecConstant.IBMS)) {
                        return;
                    }
                    matchObject.put(s, o);
                });

                //匹配后的数据
                JSONArray matchArray = new JSONArray();
                jsonArray.forEach(o -> {
                    if (FastJsonCompareUtil.Instance().Contain((JSONObject) o, matchObject)) {
                        matchArray.add(o);
                    }
                });

                Map<String, Object> result = new HashMap<>(16);
                result.put(BaseDecConstant.DATA, matchArray);
                result.put(BaseDecConstant.COUNT, matchArray.size());
                return result;
            }
            //按sql查询
            else {
                JSONObject querySql = new JSONObject();
                JSONObject target = new JSONObject();
                querySql.put(BaseDecConstant.QUERY_TYPE, BaseDecConstant.SELECT);
                target.put(BaseDecConstant.SOURCE, BaseDecConstant.RWD);
                target.put(BaseDecConstant.RWD, BaseDecConstant.CLASS);
                querySql.put(BaseDecConstant.TARGET, target);
                querySql.put(BaseDecConstant.CRITERIA, QueryConvert.parseCriteriaInner(param.getCondition()));
                querySql.put(BaseDecConstant.PROJECT_ID, param.getProjectId());
                return pathApiService.queryRwd(querySql);
            }
        } catch (Exception e) {
            log.error("查询类型定义数据异常", e);
            throw new RuntimeException(e);
        }
    }

}
