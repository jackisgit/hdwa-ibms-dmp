package com.redxun.dmp.control;

import com.redxun.dmp.constant.BaseDecConstant;
import com.redxun.dmp.entity.param.PhysicalParam;
import com.redxun.dmp.entity.repository.RepositoryImpl;
import com.redxun.dmp.service.PhysicalWorldService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * @author abao
 * @since 2023/7/25
 * 加载物理世界
 */
@RequestMapping("/physicalWorld")
@RestController
public class PhysicalWorldControl {

    @Autowired
    private PhysicalWorldService physicalWorldService;

    /**
     * @return 下载物理世界数据
     */
    @PostMapping("/downLoadPhysicalWorld")
    public Object downLoadPhysicalWorld(@RequestBody Map<String, String> map) {
        PhysicalParam param = new PhysicalParam(map.get(BaseDecConstant.GROUP_CODE), map.get(BaseDecConstant.PROJECT_ID));
        param.setRepository(new RepositoryImpl(param.getGroupCode(), param.getProjectId()));
        return physicalWorldService.downLoadPhysicalWorld(param);
    }

    /**
     * @return 加载物理世界数据
     */
    @PostMapping("/loadPhysicalWorld")
    public Object loadPhysicalWorld(@RequestBody Map<String, String> map) {
        PhysicalParam param = new PhysicalParam(map.get(BaseDecConstant.GROUP_CODE), map.get(BaseDecConstant.PROJECT_ID));
        param.setRepository(new RepositoryImpl(param.getGroupCode(), param.getProjectId()));
        return physicalWorldService.loadPhysicalWorld(param);
    }
}
