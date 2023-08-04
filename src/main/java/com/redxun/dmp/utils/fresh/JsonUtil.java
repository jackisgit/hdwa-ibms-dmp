package com.redxun.dmp.utils.fresh;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONReader;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * @author abao
 * @since 2023/7/24
 * Json相关工具类
 */
public class JsonUtil {

    /**
     * 加载json文件为jsonObject
     *
     * @param path 文件绝对路径
     * @return
     */
    public static JSONObject loadJsonFileToJsonObject(String path) {
        try {
            Reader reader = new InputStreamReader(Files.newInputStream(Paths.get(path)), StandardCharsets.UTF_8);
            return (JSONObject) new JSONReader(reader).readObject();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
}
