package com.redxun.dmp.Entity.repository;

import com.alibaba.fastjson.JSONObject;
import com.redxun.dmp.Entity.scene.SceneDataObject;
import com.redxun.dmp.Entity.scene.SceneDataSet;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class RepositoryImpl extends RepositoryBase {
    public SceneDataSet classArray = new SceneDataSet(false);
    public Map<String, JSONObject> classMap = new ConcurrentHashMap<String, JSONObject>();
    // 对象类型，true表示有二级类型
    public Map<String, Boolean> objTypeMap = new ConcurrentHashMap<String, Boolean>();
    public Map<String, String> classCode2NameMap = new ConcurrentHashMap<String, String>();
    // classCode到objType
    public Map<String, String> code2objTypeMap = new ConcurrentHashMap<String, String>();
    // 对象类型下属信息点
    public Map<String, SceneDataSet> infoArrayDic = new ConcurrentHashMap<String, SceneDataSet>();
    // 对象类型到对象实例清单
    public Map<String, SceneDataSet> objectArrayDic = new ConcurrentHashMap<String, SceneDataSet>();
    // 所有对象实例清单
    public SceneDataSet objectArrayAll = new SceneDataSet(false);
    public ConcurrentHashMap<String, ConcurrentHashMap<String, String>> info2point = new ConcurrentHashMap<String, ConcurrentHashMap<String, String>>();
    // 对象类型到map，map里面是id到对象值。只有关联表里面的对象才有
    public Map<String, Map<String, SceneDataObject>> objType2id2Value = new ConcurrentHashMap<String, Map<String, SceneDataObject>>();
    // 图类型到边类型到变实例清单
    public Map<String, Map<String, SceneDataSet>> relationArrayDic = new ConcurrentHashMap<String, Map<String, SceneDataSet>>();
    public Map<String, SceneDataSet> graphCodeDic = new ConcurrentHashMap<String, SceneDataSet>();
    public Map<String, SceneDataSet> relCodeDic = new ConcurrentHashMap<String, SceneDataSet>();
    public SceneDataSet relationAll = new SceneDataSet(false);
    // 对象id到JSONObject
    public Map<String, JSONObject> id2object = new ConcurrentHashMap<String, JSONObject>();
    // 对象id到SceneDataValue
    public Map<String, SceneDataObject> id2sdv = new ConcurrentHashMap<String, SceneDataObject>();
    // 黑名单
    public JSONObject blacklistJSON = new JSONObject();
    RepositoryProject RepositoryProject;

    public RepositoryImpl(RepositoryProject RepositoryProject, boolean use_thread, boolean enable_factor, int thread_count,
                          long interval_between_compute) {
        super(use_thread, enable_factor, thread_count, interval_between_compute);
        this.RepositoryProject = RepositoryProject;
    }

    public SceneDataSet ParseSource(JSONObject descSet, String Source) {
        SceneDataSet result = null;
        if (Source.equals("rwd")) {
            String rwd = (descSet.get("rwd")).toString();
            if (rwd.equals("class")) {
                result = this.classArray;
            } else if (rwd.equals("object")) {
                if (descSet.containsKey("objType")) {
                    String objType = (descSet.get("objType")).toString();
                    if (objType.equals("equipment") || objType.equals("system") || objType.equals("space")) {
                        if (descSet.containsKey("classCode")) {
                            String classCode = (descSet.get("classCode")).toString();
                            result = this.objectArrayDic.get(classCode);
                        } else {
                            result = this.objectArrayDic.get(objType);
                        }
                    } else {
                        result = this.objectArrayDic.get(objType);
                    }
                } else if (descSet.containsKey("classCode")) {
                    String classCode = (descSet.get("classCode")).toString();
                    result = this.objectArrayDic.get(classCode);
                } else {
                    result = this.objectArrayAll;
                }
            } else if (rwd.equals("info")) {
                String classCode = (descSet.get("classCode")).toString();
                result = this.infoArrayDic.get(classCode);
            } else if (rwd.equals("relation")) {
                if (descSet.get("graphCode") != null && descSet.get("relCode") != null) {
                    String graphCode = (descSet.get("graphCode")).toString();
                    String relCode = (descSet.get("relCode")).toString();
                    result = this.relationArrayDic.get(graphCode).get(relCode);
                } else if (descSet.get("graphCode") != null) {
                    String graphCode = (descSet.get("graphCode")).toString();
                    result = this.graphCodeDic.get(graphCode);
                } else if (descSet.get("relCode") != null) {
                    String relCode = (descSet.get("relCode")).toString();
                    result = this.relCodeDic.get(relCode);
                } else {
                    result = this.relationAll;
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
