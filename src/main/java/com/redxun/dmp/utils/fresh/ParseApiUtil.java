package com.redxun.dmp.utils.fresh;

import com.alibaba.fastjson.JSONObject;
import com.redxun.dmp.Entity.repository.RepositoryImpl;
import com.redxun.dmp.Entity.scene.SceneDataSet;

/**
 * @author abao
 * @since 2023/8/1
 * 解析工具
 */
public class ParseApiUtil {

    public static SceneDataSet parseSource(RepositoryImpl repository, JSONObject descSet, String source) {
        SceneDataSet result = null;
        if (source.equals("rwd")) {
            String rwd = (descSet.get("rwd")).toString();
            if (rwd.equals("class")) {
                result = repository.classArray;
            } else if (rwd.equals("object")) {
                if (descSet.containsKey("objType")) {
                    String objType = (descSet.get("objType")).toString();
                    if (objType.equals("equipment") || objType.equals("system") || objType.equals("space")) {
                        if (descSet.containsKey("classCode")) {
                            String classCode = (descSet.get("classCode")).toString();
                            result = repository.objectArrayDic.get(classCode);
                        } else {
                            result = repository.objectArrayDic.get(objType);
                        }
                    } else {
                        result = repository.objectArrayDic.get(objType);
                    }
                } else if (descSet.containsKey("classCode")) {
                    String classCode = (descSet.get("classCode")).toString();
                    result = repository.objectArrayDic.get(classCode);
                } else {
                    result = repository.objectArrayAll;
                }
            } else if (rwd.equals("info")) {
                String classCode = (descSet.get("classCode")).toString();
                result = repository.infoArrayDic.get(classCode);
            } else if (rwd.equals("relation")) {
                if (descSet.get("graphCode") != null && descSet.get("relCode") != null) {
                    String graphCode = (descSet.get("graphCode")).toString();
                    String relCode = (descSet.get("relCode")).toString();
                    result = repository.relationArrayDic.get(graphCode).get(relCode);
                } else if (descSet.get("graphCode") != null) {
                    String graphCode = (descSet.get("graphCode")).toString();
                    result = repository.graphCodeDic.get(graphCode);
                } else if (descSet.get("relCode") != null) {
                    String relCode = (descSet.get("relCode")).toString();
                    result = repository.relCodeDic.get(relCode);
                } else {
                    result = repository.relationAll;
                }
            }
            if (result == null) {
                result = new SceneDataSet(false);
                result.setRowChange(false);
            }
        }
        return result;
    }
}
