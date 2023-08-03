package com.redxun.dmp.control;

import com.redxun.dmp.service.PathApiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * @author abao
 * @since 2023/8/2
 * 路径接口方式查询控制器
 */
@RequestMapping("/pathApi")
@RestController
public class PathApiControl {

    @Autowired
    private PathApiService pathApiService;


    /**
     * @param param
     * @return
     */
    @PostMapping(path = {"/post"})
    public Object post(@RequestBody Map<String, String> param) {
        String path = param.get("path");
        String projectId = param.get("projectId");
        //return JSONObject.toJSONString(pathApiService.post(projectId, path), SerializerFeature.WriteMapNullValue);
        return pathApiService.post(projectId, path);
    }


}
