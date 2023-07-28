package com.redxun.dmp.Entity.repository;

import com.alibaba.fastjson.JSONObject;
import com.redxun.dmp.Entity.scene.SceneDataObject;
import com.redxun.dmp.Entity.scene.SceneDataSet;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author abao
 * @since 2023/7/26
 * 数据仓库
 */
public class RepositoryImpl extends RepositoryBase {

    /**
     * <p>类型定义-全量数据</p>
     * <p>数据来源classArray</p>
     */
    public SceneDataSet classArray = new SceneDataSet(false);

    /**
     * <p>类型定义-全量数据</p>
     * <p>code--->object</p>
     * <p>数据来源classArray</p>
     */
    public Map<String, JSONObject> classMap = new ConcurrentHashMap<>(16);

    /**
     * <p>类型定义数据--类型标记</p>
     * <p>objType--->boolean </p>
     * <p>true：code=objType</p>
     * <p>false：code!=objType</p>
     * <p>数据来源classArray</p>
     */
    public Map<String, Boolean> objTypeMap = new ConcurrentHashMap<>(16);

    /**
     * <p>类型定义数据--code-类型名称</p>
     * <p>code--->name</p>
     * <p>数据来源classArray</p>
     */
    public Map<String, String> classCode2NameMap = new ConcurrentHashMap<>(16);

    /**
     * <p>类型定义数据--code-对象类型</p>
     * <p>code--->objType</p>
     * <p>数据来源classArray</p>
     */
    public Map<String, String> code2objTypeMap = new ConcurrentHashMap<>(16);

    /**
     * <p>点位定义数据--code-对象类型列表</p>
     * <p>code--->sds</p>
     * <p>数据来源pointArray</p>
     */
    public Map<String, SceneDataSet> infoArrayDic = new ConcurrentHashMap<>(16);


    /**
     * <p>对象数据--id-object</p>
     * <p>id--->object</p>
     * <p>数据来源objectArray</p>
     */
    public Map<String, JSONObject> id2object = new ConcurrentHashMap<>(16);

    /**
     * <p>对象数据--所有对象数据</p>
     * <p>数据来源objectArray</p>
     */
    public SceneDataSet objectArrayAll = new SceneDataSet(false);

    /**
     * <p>对象数据--id-sdo</p>
     * * <p>id--->sdo</p>
     * <p>数据来源objectArray</p>
     */
    public Map<String, SceneDataObject> id2sdv = new ConcurrentHashMap<>(16);

    /**
     * <p>对象数据--code-对象列表</p>
     * * <p>code--->sds</p>
     * <p>数据来源objectArray</p>
     */
    public Map<String, SceneDataSet> objectArrayDic = new ConcurrentHashMap<>(16);

    /**
     * <p>对象数据--objType-（id-对象数据）</p>
     * <p>objType--->（id-->sdo）</p>
     * <p>数据来源objectArray</p>
     */
    public Map<String, Map<String, SceneDataObject>> objType2id2Value = new ConcurrentHashMap<>(16);

    /**
     * <p>关系数据--graphCode-（relCode-关系数据）</p>
     * <p>graphCode 图例编码--->（relCode-->sds）</p>
     * <p>数据来源relationArray</p>
     */
    public Map<String, Map<String, SceneDataSet>> relationArrayDic = new ConcurrentHashMap<>(16);

    /**
     * <p>关系数据--graphCode-关系数据</p>
     * <p>graphCode 图例编码--->sds</p>
     * <p>数据来源relationArray</p>
     */
    public Map<String, SceneDataSet> graphCodeDic = new ConcurrentHashMap<>(16);

    /**
     * <p>关系数据--relCode-关系数据</p>
     * <p>relCode 关系编码--->sds</p>
     * <p>数据来源relationArray</p>
     */
    public Map<String, SceneDataSet> relCodeDic = new ConcurrentHashMap<>(16);

    /**
     * <p>关系数据--全量数据</p>
     * <p>sds</p>
     * <p>数据来源relationArray</p>
     */
    public SceneDataSet relationAll = new SceneDataSet(false);


    public ConcurrentHashMap<String, ConcurrentHashMap<String, String>> info2point = new ConcurrentHashMap<String, ConcurrentHashMap<String, String>>();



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
