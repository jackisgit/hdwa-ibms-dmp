package com.redxun.dmp.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.nacos.common.http.param.MediaType;
import com.redxun.dmp.Entity.param.ClassDefinerParam;
import com.redxun.dmp.clinet.TestRwdApi;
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
 * 加载类型定义数据
 */
@Service
public class LoadClassDefinerService {

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    /**
     * 查询类型定义数据
     *
     * @param classDefinerParam
     * @return
     */
    public JSONArray loadClassDefinerData(ClassDefinerParam classDefinerParam) {
        try {
            JSONObject requestBody = new JSONObject();
            requestBody.put(TestRwdApi.CRITERIA, new JSONObject());
            OkHttpClient httpClient = new OkHttpClient();
            RequestBody res = RequestBody.create(okhttp3.MediaType.parse(MediaType.APPLICATION_JSON), requestBody.toJSONString());
            // 创建 POST 请求
            Request request = new Request.Builder()
                    .url(TestRwdApi.LOAD_CLASS_URL)
                    .post(res)
                    .header(TestRwdApi.AUTHORIZATION, TestRwdApi.TOKEN)
                    .build();
            // 执行 POST 请求并接收响应
            Response response = httpClient.newCall(request).execute();
            // 获取响应状态码和响应数据
            int statusCode = response.code();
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

            // 输出响应结果
            System.out.println("Status Code: " + statusCode);
            // 关闭连接
            response.close();

            //写入缓存
            redisTemplate.opsForValue().set("WD_Pj3413020010_classDefiner", jsonArray.toJSONString());

            return jsonArray;
        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }
}
