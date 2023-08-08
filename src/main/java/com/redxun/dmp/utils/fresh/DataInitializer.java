package com.redxun.dmp.utils.fresh;

import cn.hutool.core.io.resource.ClassPathResource;
import com.redxun.dmp.constant.BaseDecConstant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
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
@Component
public class DataInitializer implements CommandLineRunner {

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

    }
}
