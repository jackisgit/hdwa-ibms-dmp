package com.redxun.dmp.service;

import cn.hutool.core.io.resource.ClassPathResource;
import com.redxun.dmp.constant.BaseDecConstant;
import com.redxun.dmp.constant.CacheConstant;
import com.redxun.dmp.entity.param.InterfaceParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.core.task.TaskExecutor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

/**
 * @author abao
 * @since 2023/8/8
 * 项目启动时的操作
 */
@Slf4j
@Order(0)
@Component
public class DataInitializerService implements CommandLineRunner {

    @Value("${projectIds}")
    private String projectIds;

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
        // 创建文件夹
        File tempFile = new File(BaseDecConstant.WD + "/" + BaseDecConstant.JSON_PATH);
        if (tempFile.exists()) {
            log.warn("******配置文件夹已存在");
        } else {
            try {
                log.warn("******创建配置文件夹");
                log.warn(tempFile.getAbsolutePath());
                Files.createDirectories(tempFile.toPath());

                //配置所在文件夹
                ClassPathResource resource = new ClassPathResource(BaseDecConstant.JSON_PATH);
                Path sourcePath = Paths.get(resource.getAbsolutePath());
                log.warn("******配置文件所在路径：" + resource.getAbsolutePath());
                System.out.println();
                Files.walk(sourcePath)
                        .forEach(source -> {
                            Path target = tempFile.toPath().resolve(sourcePath.relativize(source));
                            try {
                                Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
                            } catch (IOException e) {
                                log.error("拷贝配置文件异常: " + e.getMessage());
                            }
                        });
            } catch (Exception e) {
                log.warn("创建接口文件夹失败");
            }
        }
        loadData();
    }

    /**
     * 加载项目数据
     */
    private void loadData() {
        log.warn("========加载数据操作=====");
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
            //先下载后融合
            if (flag) {
                task = () -> fuseDataAndInterfaceService.fuseDataAndApi(new InterfaceParam(BaseDecConstant.WD, project));
            }
            //有缓存数据就直接融合
            else {
                task = () -> fuseDataAndInterfaceService.allMain(new InterfaceParam(BaseDecConstant.WD, project));
            }
            taskExecutor.execute(task);
        }
    }
}
