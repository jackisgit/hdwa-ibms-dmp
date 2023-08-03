package com.redxun.dmp.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.nacos.common.http.param.MediaType;
import com.redxun.dmp.clinet.TestRwdApi;
import com.redxun.dmp.constant.BaseDecConstant;
import com.redxun.dmp.constant.CacheConstant;
import com.redxun.dmp.entity.param.ClassDefinerParam;
import com.redxun.dmp.entity.param.PathApiParam;
import com.redxun.dmp.entity.repository.PathDataContainer;
import com.redxun.dmp.entity.repository.RepositoryImpl;
import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Iterator;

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

    /**
     * 加载类型定义数据
     *
     * @param param
     * @return
     */
    public JSONArray loadClassDefinerData(ClassDefinerParam param) {
        try {
            JSONObject requestBody = new JSONObject();
            requestBody.put(TestRwdApi.CRITERIA, new JSONObject());
            OkHttpClient httpClient = new OkHttpClient();
            RequestBody res = RequestBody.create(okhttp3.MediaType.parse(MediaType.APPLICATION_JSON), requestBody.toJSONString());
            //url的拼接参数
            String urlParam = "projectId=" + param.getProjectId() + "&groupCode=" + param.getGroupCode();
            // 创建 POST 请求
            Request request = new Request.Builder()
                    .url(TestRwdApi.LOAD_CLASS_URL + urlParam)
                    .post(res)
                    .header(TestRwdApi.AUTHORIZATION, TestRwdApi.TOKEN)
                    .build();
            // 执行 POST 请求并接收响应
            Response response = httpClient.newCall(request).execute();

            String responseBody = null;
            if (response.body() != null) {
                responseBody = response.body().string();
            }
            JSONArray jsonArray = JSONObject.parseObject(responseBody).getJSONArray(TestRwdApi.DATA);

            //过滤某些无需的类型
            Iterator<Object> iterator = jsonArray.iterator();
            while (iterator.hasNext()) {
                JSONObject jsonObject = (JSONObject) iterator.next();
                String code = jsonObject.getString(TestRwdApi.CODE);
                if (code.length() == 8 && code.equals(code.toUpperCase())) {
                    iterator.remove();
                }
            }
            // 关闭连接
            response.close();

            //写入缓存
            redisTemplate.opsForValue().set(param.getGroupCode() + "_" + param.getProjectId() + "_" + CacheConstant.CLASS_DEFINER, jsonArray.toJSONString());

            return jsonArray;
        } catch (Exception e) {
            log.error("加载类型定义数据异常", e);
        }
        return null;
    }

    /**
     * 查询类型定义数据
     *
     * @param param
     * @return
     */
    public JSONArray listClassDefiner(ClassDefinerParam param) {
        try {
            if (param.getCondition().containsKey(BaseDecConstant.IBMS) || param.getCondition().containsKey(BaseDecConstant.IBMS_SCENE_CODE) || param.getCondition().containsKey(BaseDecConstant.IBMS_CLASS_CODE)) {
                RepositoryImpl repository = PathDataContainer.projectMap.get(param.getProjectId());
                //路径数组
                JSONArray pathArray = new JSONArray();
                pathArray.addAll(Arrays.asList(BaseDecConstant.BASE, BaseDecConstant.PRODUCT_MODULE));
                //基础数据列表{"别名","名称","id","管理对象"}
                JSONArray sceneArray = (JSONArray) pathApiService.post(new PathApiParam(param.getProjectId(),pathArray));
                return sceneArray;
            }

            //原始缓存数据
            //JSONArray classArray = JSONArray.parseArray(redisTemplate.opsForValue().get(param.getGroupCode() + "_" + param.getProjectId() + "_" + CacheConstant.CLASS_DEFINER));
            return null;
        } catch (Exception e) {
            log.error("查询类型定义数据异常", e);
        }
        return null;
    }

}
