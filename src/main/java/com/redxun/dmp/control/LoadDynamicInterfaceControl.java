package com.redxun.dmp.control;

import com.redxun.dmp.Entity.repository.RepositoryImpl;
import com.redxun.dmp.Entity.repository.RepositoryProject;
import com.redxun.dmp.service.LoadDynamicInterfaceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author abao
 * @since 2023/7/24
 */
@RequestMapping("/dynamicInterface")
@RestController
public class LoadDynamicInterfaceControl {

    @Autowired
    private LoadDynamicInterfaceService loadDynamicInterfaceService;

    /**
     * @return 加载接口
     */
    @PostMapping("/loadInterface")
    public Object loadInterface() {
        //项目信息
        RepositoryProject repositoryProject = new RepositoryProject("WD", "Pj3413020010");
        //数据仓库
        RepositoryImpl repository = new RepositoryImpl(repositoryProject, false, false, 1, 1L);

        return loadDynamicInterfaceService.loadInterface( repository);
    }
}
