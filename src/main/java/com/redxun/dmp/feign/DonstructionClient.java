package com.redxun.dmp.feign;

import com.redxun.common.base.entity.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author cgd
 * @Description:项目构建接口
 * @date 2023/8/11 8:31 AM
 */
@FeignClient(name = "construction-jidian")
public interface DonstructionClient {

    /***
     * @description:查询类型定义数据
     * @return
     */
    @GetMapping(value = "constructionJidian/core/systemEquipmentType/getAll")
    JsonResult getAllclassDefiner();

    /***
     * @description:查询点位位定义数据
     * @param projectId
     * @param classCode
     * @return
     */
    @PostMapping(value = "constructionJidian/core/infopoint/listByParamHuiyun")
    JsonResult getDevicePointByClassCode(@RequestParam String projectId, @RequestParam String classCode);


    /**
     * @param projectId
     * @Description:获取对象数据
     * @author cgd
     * @date 2023/8/30 2:53 PM
     */
    @PostMapping(value = "constructionJidian/core/basicObject/listObjectByProjectId")
    JsonResult getObjectListByProjectId(@RequestParam String projectId);


    /**
     * @param projectId
     * @Description:获取关系数据
     * @author cgd
     * @date 2023/8/30 2:53 PM
     */
    @PostMapping(value = "/constructionJidian/core/basicRelation/listRelationByProjectId")
    JsonResult getRelationListByProjectId(@RequestParam String projectId);

}

