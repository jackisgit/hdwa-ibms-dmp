package com.redxun.dmp.service;

import com.alibaba.fastjson.JSONArray;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

/**
 * @author abao
 * @since 2023/7/25
 * 加载物理世界数据
 */
@Service
public class LoadPhysicalWorldService {

    @Autowired
    private RedisTemplate<String, String> redisTemplate;


    /**
     * 加载物理世界
     */
    public Object loadPhysicalWorld() {

        //类型定义列表
        JSONArray classArray = JSONArray.parseArray(redisTemplate.opsForValue().get("WD_Pj3413020010_classDefiner"));
        if (classArray == null) {
            return null;
        }

    /*    PhysicalWorldStorage physicalWorldStorage = new PhysicalWorldStorage();
        Map<String, JSONObject> tempClassMap = new HashMap<>(16);
        for (Object object : classArray) {
            JSONObject temp = (JSONObject) object;
            String code = temp.getString(TestRwdApi.CODE);
            String objType = temp.getString(TestRwdApi.OBJ_TYPE);
            String name = temp.getString(TestRwdApi.NAME);
            //区分类型定义
            if (code.equals(objType)) {
                physicalWorldStorage.getObjTypeFlag().put(objType, false);
            } else {
                physicalWorldStorage.getObjTypeFlag().put(objType, true);
                //存储数据
                physicalWorldStorage.getCodeToObjType().put(code, objType);
            }
            physicalWorldStorage.getCodeToName().put(code, name);
            tempClassMap.put(code, temp);
        }

        physicalWorldStorage.getCodeToName().forEach((s, s2) -> {
            System.out.println(s + "-----" + s2);
        });*/


        return classArray;

    }

}
