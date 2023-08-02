package com.redxun.dmp.control;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;

@RequestMapping("/api")
@RestController
public class RestApi {


    @PostMapping(path = {"/post"}, produces = "application/json;charset=UTF-8")
    public String post(@RequestBody String param, HttpServletRequest request) {
        JSONObject paramObject = JSON.parseObject(param);
        String projectId = request.getParameter("projectId");
        if (projectId == null) {
            projectId = paramObject.getString("projectId");
        }
        String path = paramObject.get("path").toString();
        Object Content = RestUtil.post(projectId, path);


		return JSONObject.toJSONString(Content, SerializerFeature.WriteMapNullValue);

    }


}
