package com.redxun.dmp.service;

import cn.hutool.core.io.resource.ClassPathResource;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.nacos.common.http.param.MediaType;
import com.redxun.dmp.Entity.param.RelationParam;
import com.redxun.dmp.constant.BaseDecConstant;
import com.redxun.dmp.utils.fresh.ExcelDisposeUtil;
import com.redxun.dmp.clinet.TestRwdApi;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author abao
 * @since 2023/7/24
 * 加载关系数据
 */
@Service
public class LoadRelationService {


    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    /**
     * 加载关系数据
     *
     * @return
     */
    public Map<String, JSONArray> loadRelationData(RelationParam relationParam) {
        try {
            OkHttpClient httpClient = new OkHttpClient();
            //存放关系数据集合，key为关系编码---value为此关系的数据
            Map<String, JSONArray> relCodeToRelDataMap = new HashMap<>(16);
            // 步骤开始时间
            long startTime = System.currentTimeMillis();
            for (Map<String, String> map : loadRelModel()) {
                //类型
                String type = map.get(BaseDecConstant.TYPE);
                //关系编码
                String relCode = map.get(BaseDecConstant.REL_CODE);
                //查询数据
                JSONObject param = new JSONObject();
                param.put(TestRwdApi.GRAPH_CODE, type);
                param.put(TestRwdApi.REL_CODE, relCode);

                JSONObject requestBody = new JSONObject();
                requestBody.put(TestRwdApi.CRITERIA, param);

                RequestBody res = RequestBody.create(okhttp3.MediaType.parse(MediaType.APPLICATION_JSON), requestBody.toJSONString());
                // 创建 POST 请求
                Request request = new Request.Builder()
                        .url(TestRwdApi.LOAD_RELATION_URL)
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
                relCodeToRelDataMap.put(relCode, pointArray);
            }

            //写入缓存
            redisTemplate.opsForValue().set("WD_Pj3413020010_relation", JSON.toJSONString(relCodeToRelDataMap));
            // 输出步骤所用的时间
            System.out.println("步骤所用时间：" + (System.currentTimeMillis() - startTime) /1000+ " 秒");
            return relCodeToRelDataMap;
        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }


    /**
     * 加载关系模版
     */
    public List<Map<String, String>> loadRelModel() {
        ClassPathResource resource = new ClassPathResource("config/object_relation_model.xlsx");
        return ExcelDisposeUtil.parseExcelToList(resource.getAbsolutePath());
    }
}
