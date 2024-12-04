package com.redxun.dmp.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * @author cgd
 * @description: redis锁工具类
 * @date 2023-09-14 20:12
 */
@Component
@Slf4j
public class DmpRedisLock {

    private static StringRedisTemplate stringRedisTemplate;

    @Autowired
    private void setStringRedisTemplate(StringRedisTemplate stringRedisTemplate) {
        DmpRedisLock.stringRedisTemplate = stringRedisTemplate;
    }

    /**
     * 加锁 默认30秒过期
     *
     * @param key 自定义锁的key
     */
    public static boolean lock(String key) {
        Boolean b = stringRedisTemplate.opsForValue().setIfAbsent(key, "1", 30, TimeUnit.SECONDS);
        if (b) {
            return true;
        } else {
            log.info("lock err!");
        }
        return false;
    }

    /**
     * 加锁
     *
     * @param key     自定义锁的key
     * @param timeout 过期时间
     */
    public static boolean lock(String key, Integer timeout) {
        Boolean b = stringRedisTemplate.opsForValue().setIfAbsent(key, "1", timeout, TimeUnit.SECONDS);
        if (b) {
            return true;
        } else {
            log.info("lock err!");
        }
        return false;
    }

    /**
     * 释放锁
     *
     * @param key
     */
    public static void releaseLock(String key) {
        stringRedisTemplate.delete(key);
        log.info("releaseLock success!");
    }

}
