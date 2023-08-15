package com.redxun.dmp.control;

import com.alibaba.fastjson.JSONObject;
import com.redxun.dmp.constant.BaseDecConstant;
import com.redxun.dmp.entity.param.PathApiParam;
import com.redxun.dmp.service.PathApiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
     * 路径查询接口
     *
     * @param param
     * @return
     */
    @PostMapping(path = {"/post"})
    public Object post(@RequestBody PathApiParam param) {
        //return JSONObject.toJSONString(pathApiService.post(projectId, path), SerializerFeature.WriteMapNullValue);
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(BaseDecConstant.DATA, pathApiService.post(param));
        return jsonObject;
    }


}
