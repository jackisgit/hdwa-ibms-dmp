package com.redxun.dmp.entity.repository;

import com.alibaba.fastjson.JSONObject;
import com.redxun.dmp.entity.scene.SceneDataObject;
import com.redxun.dmp.entity.scene.SceneDataSet;
import com.redxun.dmp.constant.BaseDecConstant;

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


    /**
     * 解析不同的查询类型
     *
     * @param object
     * @param str
     * @return
     */
    public SceneDataSet parseSource(JSONObject object, String str) {
        SceneDataSet result = null;
        if (str.equals(BaseDecConstant.RWD)) {
            String rwd = (object.get(BaseDecConstant.RWD)).toString();
            switch (rwd) {
                case BaseDecConstant.CLASS:
                    result = this.classArray;
                    break;
                case BaseDecConstant.OBJECT:
                    if (object.containsKey(BaseDecConstant.OBJ_TYPE)) {
                        String objType = (object.get(BaseDecConstant.OBJ_TYPE)).toString();
                        if (objType.equals(BaseDecConstant.EQUIPMENT) || objType.equals(BaseDecConstant.SYSTEM) || objType.equals(BaseDecConstant.SPACE)) {
                            if (object.containsKey(BaseDecConstant.CLASS_CODE)) {
                                String classCode = (object.get(BaseDecConstant.CLASS_CODE)).toString();
                                result = this.objectArrayDic.get(classCode);
                            } else {
                                result = this.objectArrayDic.get(objType);
                            }
                        } else {
                            result = this.objectArrayDic.get(objType);
                        }
                    } else if (object.containsKey(BaseDecConstant.CLASS_CODE)) {
                        String classCode = (object.get(BaseDecConstant.CLASS_CODE)).toString();
                        result = this.objectArrayDic.get(classCode);
                    } else {
                        result = this.objectArrayAll;
                    }
                    break;
                case BaseDecConstant.INFO:
                    String classCode = (object.get(BaseDecConstant.CLASS_CODE)).toString();
                    result = this.infoArrayDic.get(classCode);
                    break;
                case BaseDecConstant.RELATION:
                    if (object.get(BaseDecConstant.GRAPH_CODE) != null && object.get(BaseDecConstant.REL_CODE) != null) {
                        String graphCode = (object.get(BaseDecConstant.GRAPH_CODE)).toString();
                        String relCode = (object.get(BaseDecConstant.REL_CODE)).toString();

                        //接口里有较多的图例关系，实际关系只启用了现在使用的
                        if (this.relationArrayDic.get(graphCode) != null) {
                            result = this.relationArrayDic.get(graphCode).get(relCode);
                        }
                    } else if (object.get(BaseDecConstant.GRAPH_CODE) != null) {
                        String graphCode = (object.get(BaseDecConstant.GRAPH_CODE)).toString();
                        result = this.graphCodeDic.get(graphCode);
                    } else if (object.get(BaseDecConstant.REL_CODE) != null) {
                        String relCode = (object.get(BaseDecConstant.REL_CODE)).toString();
                        result = this.relCodeDic.get(relCode);
                    } else {
                        result = this.relationAll;
                    }
                    break;
                default:
            }
            if (result == null) {
                result = new SceneDataSet(false);
                result.setRowChange(false);
            }
        }
        return result;
    }

}
