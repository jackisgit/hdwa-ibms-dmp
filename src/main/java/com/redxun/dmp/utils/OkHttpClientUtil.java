package com.redxun.dmp.utils;

import com.alibaba.fastjson.JSONObject;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.springframework.http.MediaType;

import java.util.concurrent.TimeUnit;

/**
 * @author abao
 * @since 2023/8/15
 * http请求
 */
public class OkHttpClientUtil {

    static OkHttpClient.Builder builder = new OkHttpClient.Builder();
    static OkHttpClient httpClient;

    static {
        builder.connectTimeout(600, TimeUnit.SECONDS);
        builder.readTimeout(600, TimeUnit.SECONDS);
        httpClient = builder.build();
    }

    /**
     * post 请求
     *
     * @param requestBody 请求参数
     * @param ur          请求路径
     * @return
     * @throws Exception
     */
    public static JSONObject httpPost(JSONObject requestBody, String ur) throws Exception {
        RequestBody res = RequestBody.create(okhttp3.MediaType.parse(MediaType.APPLICATION_JSON_VALUE), requestBody.toJSONString());
        // 创建 POST 请求
        Request request = new Request.Builder()
                .url(ur)
                .post(res)
                .build();
        // 执行 POST 请求并接收响应
        Response response = httpClient.newCall(request).execute();
        //转换成jsonObject
        JSONObject jsonObject = JSONObject.parseObject(response.body().string());
        //关闭连接
        response.close();
        return jsonObject;
    }


    /**
     * get 请求 验证token
     *
     * @param ur    请求路径
     * @param token token
     * @return
     * @throws Exception
     */
    public static JSONObject httpGet(String ur, String token) throws Exception {
        // 创建 GET 请求
        Request request = new Request.Builder()
                .url(ur)
                .get()
                .header("Authorization", token)
                .build();
        Response response = httpClient.newCall(request).execute();
        JSONObject jsonObject = JSONObject.parseObject(response.body().string());
        //关闭连接
        response.close();
        return jsonObject;
    }
}
