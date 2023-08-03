package com.redxun.dmp.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.nacos.common.http.param.MediaType;
import com.redxun.dmp.clinet.TestRwdApi;
import com.redxun.dmp.entity.param.ClassDefinerParam;
import com.redxun.dmp.entity.param.PointDefinerParam;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * @author abao
 * @since 2023/7/19
 * 加载点位定义数据
 */
@Service
public class PointDefinerService {

    @Autowired
    private ClassDefinerService classDefinerService;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    /**
     * 加载点位定义数据
     *
     * @param pointDefinerParam
     * @return
     */
    public Map<String, JSONArray> loadPointDefinerData(PointDefinerParam pointDefinerParam) {

        try {
            //加载类型定义数据
            JSONArray classArray = classDefinerService.loadClassDefinerData(new ClassDefinerParam(pointDefinerParam.getGroupCode(), pointDefinerParam.getProjectId()));

            //存放点位集合，key为class类型---value为该类型可用的point点位数组
            Map<String, JSONArray> classToPointMap = new HashMap<>(16);

            int fla = 0;
            //根据类型定义数据查询出可使用的点位定义数据
            JSONObject requestBody;
            OkHttpClient httpClient = new OkHttpClient();
            // 步骤开始时间
            long startTime = System.currentTimeMillis();

            for (Object object : classArray) {
                JSONObject temp = (JSONObject) object;
                String code = temp.getString("code");
                JSONObject param = new JSONObject();
                param.put(TestRwdApi.CLASS_CODE, code);
                requestBody = new JSONObject();
                requestBody.put(TestRwdApi.CRITERIA, param);

                RequestBody res = RequestBody.create(okhttp3.MediaType.parse(MediaType.APPLICATION_JSON), requestBody.toJSONString());
                // 创建 POST 请求
                Request request = new Request.Builder()
                        .url(TestRwdApi.LOAD_POINT_URL)
                        .post(res)
                        .header(TestRwdApi.AUTHORIZATION, TestRwdApi.TOKEN)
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

                // TODO: 2023/7/26  写入一部分数据测试
               /* fla++;
                if (fla == 10) {
                    //写入缓存
                    redisTemplate.opsForValue().set("WD_Pj3413020010_pointDefiner", JSON.toJSONString(classToPointMap));
                }*/
            }
            //写入缓存
            redisTemplate.opsForValue().set("WD_Pj3413020010_pointDefiner", JSON.toJSONString(classToPointMap));
            // 输出步骤所用的时间
            System.out.println("步骤所用时间：" + (System.currentTimeMillis() - startTime) / 1000 + " 秒");

            return null;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
