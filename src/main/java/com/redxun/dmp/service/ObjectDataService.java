package com.redxun.dmp.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.redxun.dmp.entity.param.ClassDefinerParam;
import com.redxun.dmp.entity.param.ObjectParam;
import com.redxun.dmp.clinet.TestRwdApi;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;

/**
 * @author abao
 * @since 2023/7/18
 * 加载对象数据包括：建筑、系统、楼层、设备、空间
 */
@Service
public class ObjectDataService {

    @Autowired
    private ClassDefinerService loadClassDataService;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    /**
     * 查询对象数据
     *
     * @param objectParam
     * @return
     */
    public Map<String, JSONArray> loadObjectData(ObjectParam objectParam) {

        try {
            //加载类型定义数据
            JSONArray classArray = loadClassDataService.loadClassDefinerData(new ClassDefinerParam(objectParam.getGroupCode(),objectParam.getProjectId()));

            int fla = 0;
            //根据类型定义数据查询出可使用的点位定义数据
            JSONObject requestBody;
            OkHttpClient httpClient = new OkHttpClient();
            // 步骤开始时间
            long startTime = System.currentTimeMillis();

            //存放点位集合，key为class类型---value为该类型下的对象数据
            Map<String, JSONArray> classToObjectMap = new HashMap<>(16);

            //存放对象类型集合
            Map<String, Boolean> objTypeMap = new HashMap<>(16);

            //筛选对象类型集合
            for (Object object : classArray) {
                JSONObject temp = (JSONObject) object;
                String code = temp.getString(TestRwdApi.CODE);
                String objType = temp.getString(TestRwdApi.OBJ_TYPE);
                if (code.equals(objType)) {
                    objTypeMap.put(objType, false);
                } else {
                    objTypeMap.put(objType, true);
                }
            }

            for (Object object : classArray) {
                JSONObject temp = (JSONObject) object;
                String code = temp.getString(TestRwdApi.CODE);
                String objType = temp.getString(TestRwdApi.OBJ_TYPE);

                //筛选类型
                if (objTypeMap.containsKey(code) && objTypeMap.get(code)) {
                    continue;
                }

                JSONObject param = new JSONObject();
                param.put(TestRwdApi.CLASS_CODE, code);
                param.put(TestRwdApi.OBJ_TYPE, objType);
                param.put(TestRwdApi.VALID, BigInteger.ONE);
                requestBody = new JSONObject();
                requestBody.put(TestRwdApi.CRITERIA, param);

                RequestBody res = RequestBody.create(okhttp3.MediaType.parse(com.alibaba.nacos.common.http.param.MediaType.APPLICATION_JSON), requestBody.toJSONString());
                // 创建 POST 请求
                Request request = new Request.Builder()
                        .url(TestRwdApi.LOAD_OBJECT_URL)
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
                classToObjectMap.put(code, pointArray);
                response.close();

                //返回几条条数据测试
                //fla++;
                //if (fla == 10) {
                //    return classToObjectMap;
                //}
            }

            redisTemplate.opsForValue().set("WD_Pj3413020010_object", JSON.toJSONString(classToObjectMap));
            // 输出步骤所用的时间
            System.out.println("步骤所用时间：" + (System.currentTimeMillis() - startTime) / 1000 + " 秒");

            return classToObjectMap;
        } catch (Exception e) {
            e.printStackTrace();
        }


        return null;
    }
}
