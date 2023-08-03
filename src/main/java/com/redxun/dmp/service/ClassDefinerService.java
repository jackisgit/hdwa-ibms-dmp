package com.redxun.dmp.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.nacos.common.http.param.MediaType;
import com.redxun.dmp.clinet.TestRwdApi;
import com.redxun.dmp.constant.CacheConstant;
import com.redxun.dmp.entity.param.ClassDefinerParam;
import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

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
     * 查询缓存类型定义数据
     *
     * @param param
     * @return
     */
    public JSONArray listCacheClassDefiner(ClassDefinerParam param) {
        try {
            JSONArray classArray = JSONArray.parseArray(redisTemplate.opsForValue().get(param.getGroupCode() + "_" + param.getProjectId() + "_" + CacheConstant.CLASS_DEFINER));
            return classArray;
        } catch (Exception e) {
            log.error("查询缓存类型定义数据异常", e);
        }
        return null;
    }

}
