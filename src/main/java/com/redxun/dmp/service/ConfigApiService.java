package com.redxun.dmp.service;

import com.alibaba.fastjson.JSONObject;
import com.redxun.dmp.constant.BaseDecConstant;
import com.redxun.dmp.constant.CacheConstant;
import com.redxun.dmp.entity.param.ConfigApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

/**
 * @author abao
 * @since 2024/1/3
 * 接口服务
 */
@Slf4j
@Service
public class ConfigApiService {

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    /**
     * sdk接口数据
     *
     * @param param
     */
    public Object getConfigApi(ConfigApiParam param) {
        long startTime = System.currentTimeMillis();
        log.warn(param.getProjectId() + "*****开始-读取sdk接口数据");
        try {
            JSONObject api = JSONObject.parseObject(redisTemplate.opsForValue().get(BaseDecConstant.WD + "_" + CacheConstant.BASE_API_JSON));
            log.warn(param.getProjectId() + "*****结束-读取sdk接口数据-用时：" + (System.currentTimeMillis() - startTime) / 1000 + " 秒");
            return api;
        } catch (Exception e) {
            log.error(param.getProjectId() + "*****读取sdk接口数据-出现错误", e);
            return "";
        }
    }
}
