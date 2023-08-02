package com.redxun.dmp.control;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.redxun.dmp.Entity.repository.RepositoryContainer;
import com.redxun.dmp.Entity.repository.RepositoryImpl;
import com.redxun.dmp.utils.LogUtil;
import com.redxun.dmp.utils.RecursiveUtil;
import com.redxun.dmp.utils.fresh.CalculateApiJsonUtil;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class RestUtil {


	public static Object post(String projectId, String param) {
		JSONArray path = JSON.parseArray(param);
		Object result = RestUtil.post(projectId, path);
		return result;
	}

	public static Object post(String projectId, JSONArray valuePath) {
		RepositoryImpl Repository = RepositoryContainer.projectMap.get(projectId);
		if (valuePath.size() == 0) {
			Object valueJSON = Repository.objectData.toJSON(1);
			return valueJSON;
		}
		try {
			Object valueObject = CalculateApiJsonUtil.getValueObject(Repository, valuePath);
			// TODO: 2023/8/2  
			if (!Repository.enable_factor) {
				RecursiveUtil.refreshObject(Repository, valueObject);
			}
			return CalculateApiJsonUtil.getValueJson(valueObject);
		} catch (Exception e) {
			e.printStackTrace();
			String message = LogUtil.GetExceptionStackTrace(e);
			log.error(message);
			return message;
		}
	}

}
