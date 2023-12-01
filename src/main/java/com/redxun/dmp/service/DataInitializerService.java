package com.redxun.dmp.service;

import com.redxun.dmp.constant.BaseDecConstant;
import com.redxun.dmp.constant.CacheConstant;
import com.redxun.dmp.entity.param.InterfaceParam;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.core.task.TaskExecutor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

/**
 * @author abao
 * @since 2023/8/8
 * 项目启动时的操作
 */
@Slf4j
@Order(0)
@Component
public class DataInitializerService implements CommandLineRunner {

    @Qualifier("loadDataExecutor")
    @Autowired
    private TaskExecutor taskExecutor;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private FuseDataAndInterfaceService fuseDataAndInterfaceService;

    @Override
    public void run(String... args) {
        log.warn("========初始化操作=====");
        loadData();
    }

    /**
     * 加载项目数据
     */
    private void loadData() {
        String projectIds = redisTemplate.opsForValue().get(CacheConstant.WD_PROJECT_IDS);
        if (StringUtils.isEmpty(projectIds)) {
            log.error("==============项目id配置不存在=============");
            return;
        }
        String[] projects = projectIds.split(",");
        for (String project : projects) {
            //先查询缓存没数据就需要走全流程先下载数据在融合
            boolean flag = true;
            if (Boolean.FALSE.equals(redisTemplate.hasKey(BaseDecConstant.WD + "_" + project + "_" + CacheConstant.CLASS_DEFINER))) {
                flag = false;
            }
            if (Boolean.FALSE.equals(redisTemplate.hasKey(BaseDecConstant.WD + "_" + project + "_" + CacheConstant.POINT_DEFINER))) {
                flag = false;
            }
            if (Boolean.FALSE.equals(redisTemplate.hasKey(BaseDecConstant.WD + "_" + project + "_" + CacheConstant.OBJECT))) {
                flag = false;
            }
            if (Boolean.FALSE.equals(redisTemplate.hasKey(BaseDecConstant.WD + "_" + project + "_" + CacheConstant.RELATION))) {
                flag = false;
            }

            Runnable task;
            //有缓存数据就直接融合
            if (flag) {
                task = () -> {
                    boolean flag2 = fuseDataAndInterfaceService.fuseDataAndApi(new InterfaceParam(BaseDecConstant.WD, project));
                    if (!flag2) {
                        log.error("==============" + project + "：初始化-融合数据失败=============");
                    }
                };
            }
            //先下载后融合
            else {
                task = () -> {
                    boolean flag2 = fuseDataAndInterfaceService.allMain(new InterfaceParam(BaseDecConstant.WD, project));
                    if (!flag2) {
                        log.error("==============" + project + "：初始化-全流程失败=============");
                    }
                };
            }
            taskExecutor.execute(task);
        }
    }
}
