package com.redxun.dmp.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.redxun.dmp.Entity.enums.RelationModel;
import com.redxun.dmp.Entity.repository.RepositoryImpl;
import com.redxun.dmp.Entity.scene.SceneDataObject;
import com.redxun.dmp.Entity.scene.SceneDataPrimitive;
import com.redxun.dmp.Entity.scene.SceneDataSet;
import com.redxun.dmp.Entity.scene.SceneDataValue;
import com.redxun.dmp.clinet.TestRwdApi;
import com.redxun.dmp.constant.BaseDecConstant;
import com.redxun.dmp.utils.RWDUtil;
import com.redxun.dmp.utils.fresh.BaseSecUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * @author abao
 * @since 2023/7/25
 * 加载物理世界数据
 */
@Slf4j
@Service
public class LoadPhysicalWorldService {

    @Autowired
    private RedisTemplate<String, String> redisTemplate;


    private final String redisClassKey = "WD_Pj3413020010_classDefiner";
    private final String redisPointKey = "WD_Pj3413020010_pointDefiner";
    private final String redisObjectKey = "WD_Pj3413020010_object";
    private final String redisRelationKey = "WD_Pj3413020010_relation";


    /**
     * 加载物理世界
     */
    public Object loadPhysicalWorld(RepositoryImpl repository) {
        loadClassArray(repository);
        loadPintArray(repository);
        loadObjectArray(repository);
        loadRelationConfig(repository);
        loadRelationArray(repository);
        loadRelationRef(repository);
        return "物理世界数据加载完成";
    }

    /**
     * 加载类型定义数据
     *
     * @param repository
     */
    private void loadClassArray(RepositoryImpl repository) {
        long startTime = System.currentTimeMillis();
        log.warn("*****开始加载-物理世界-类型定义数据");
        try {
            JSONArray classArray = JSONArray.parseArray(redisTemplate.opsForValue().get(redisClassKey));
            Map<String, JSONObject> tempClassMap = new HashMap<>(16);
            for (Object object : classArray) {
                JSONObject temp = (JSONObject) object;
                String code = temp.getString(TestRwdApi.CODE);
                String objType = temp.getString(TestRwdApi.OBJ_TYPE);
                String name = temp.getString(TestRwdApi.NAME);
                //区分类型定义
                if (code.equals(objType)) {
                    repository.objTypeMap.put(objType, false);
                } else {
                    repository.objTypeMap.put(objType, true);
                    //存储数据
                    repository.code2objTypeMap.put(code, objType);
                }
                repository.classCode2NameMap.put(code, name);
                tempClassMap.put(code, temp);
            }
            repository.classArray.set = RWDUtil.array2SDOList(classArray);
            repository.classMap = tempClassMap;
        } catch (Exception e) {
            log.error("加载-物理世界-类型定义数据-出现错误", e);
        }

        log.warn("*****结束加载-物理世界-类型定义数据-用时：" + (System.currentTimeMillis() - startTime) / 1000 + " 秒");
    }

    /**
     * 加载点位定义数据
     *
     * @param repository
     */
    private void loadPintArray(RepositoryImpl repository) {
        long startTime = System.currentTimeMillis();
        log.warn("*****开始加载-物理世界-点位定义数据");
        try {
            JSONObject pointMap = JSON.parseObject(redisTemplate.opsForValue().get(redisPointKey));
            Map<String, SceneDataSet> infoArrayDic = new ConcurrentHashMap<>(16);
            pointMap.forEach((o, o2) -> {
                SceneDataSet sds = new SceneDataSet(false);
                sds.set = RWDUtil.array2SDOList((JSONArray) o2);
                infoArrayDic.put(o, sds);
            });
            repository.infoArrayDic = infoArrayDic;
        } catch (Exception e) {
            log.error("加载-物理世界-点位定义数据-出现错误", e);
        }
        log.warn("*****结束加载-物理世界-点位定义数据-用时：" + (System.currentTimeMillis() - startTime) / 1000 + " 秒");
    }

    /**
     * 加载对象数据
     *
     * @param repository
     */
    private void loadObjectArray(RepositoryImpl repository) {
        long startTime = System.currentTimeMillis();
        log.warn("*****开始加载-物理世界-对象数据");
        try {
            JSONObject objectMap = JSON.parseObject(redisTemplate.opsForValue().get(redisObjectKey));
            Map<String, SceneDataSet> objectArray = new ConcurrentHashMap<>(16);

            for (Object temp : objectMap.keySet()) {
                String code = temp.toString();
                //对象的点位列表
                JSONArray objArray = (JSONArray) objectMap.get(code);
                //筛选
                if (repository.objTypeMap.containsKey(code) && repository.objTypeMap.get(code)) {
                    continue;
                }
                //保存对象数据
                for (Object tempObj : objArray) {
                    repository.id2object.put(((JSONObject) tempObj).get(BaseDecConstant.ID).toString(), (JSONObject) tempObj);
                }

                //点位数据
                SceneDataSet infoArray = repository.infoArrayDic.get(code);
                SceneDataSet sceneDataSet = new SceneDataSet(false);
                infoArray.set.forEach(tempInfo -> {
                    //查看类型
                    if (BaseSecUtil.getInfoTypeByTag(tempInfo) != 0) {
                        sceneDataSet.setColChange(tempInfo.get(BaseDecConstant.CODE).value_prim.value.toString());
                    }
                });

                sceneDataSet.set = RWDUtil.array2SDOList(objArray);
                repository.objectArrayAll.set.addAll(sceneDataSet.set);

                for (SceneDataObject sdo : sceneDataSet.set) {
                    repository.id2sdv.put((String) sdo.value_object.get(BaseDecConstant.ID).value_prim.value, sdo);
                }

                objectArray.put(code, sceneDataSet);
                String objType = repository.code2objTypeMap.get(code);
                if (objType != null) {
                    if (!objectArray.containsKey(objType)) {
                        objectArray.put(objType, new SceneDataSet(false));
                    }
                    objectArray.get(objType).set.addAll(sceneDataSet.set);
                    for (String col : sceneDataSet.getColChange().keySet()) {
                        objectArray.get(objType).setColChange(col);
                    }
                }
            }
            repository.objectArrayDic = objectArray;
        } catch (Exception e) {
            log.error("加载-物理世界-对象数据-出现错误", e);
        }
        log.warn("*****结束加载-物理世界-对象数据-用时：" + (System.currentTimeMillis() - startTime) / 1000 + " 秒");
    }

    /**
     * 加载关系配置
     * 根据关系枚举匹配对象类型和对象数据
     *
     * @param repository
     */
    public void loadRelationConfig(RepositoryImpl repository) {
        //根据关系枚举匹配对象类型和对象数据
        Map<String, Map<String, SceneDataObject>> objType2id2Value = new ConcurrentHashMap<>(16);
        RelationModel.listObjType().forEach(objType -> {
            //对象类型-->对象列表
            SceneDataSet sdvList = repository.objectArrayDic.get(objType);
            //对象id-->对象值
            Map<String, SceneDataObject> id2Value = new ConcurrentHashMap<>(16);
            for (SceneDataObject sdv : sdvList.set) {
                id2Value.put(sdv.value_object.get(BaseDecConstant.ID).value_prim.value.toString(), sdv);
            }
            objType2id2Value.put(objType, id2Value);
        });
        repository.objType2id2Value = objType2id2Value;
    }

    /**
     * 加载关系数据
     *
     * @param repository
     */
    public void loadRelationArray(RepositoryImpl repository) {
        long startTime = System.currentTimeMillis();
        log.warn("*****开始加载-物理世界-关系数据");
        try {
            JSONObject relationArray = JSONArray.parseObject(redisTemplate.opsForValue().get(redisRelationKey));
            Map<String, Map<String, SceneDataSet>> relationArrayDic = new ConcurrentHashMap<>(16);
            Map<String, SceneDataSet> graphCodeDic = new ConcurrentHashMap<>(16);
            Map<String, SceneDataSet> relCodeDic = new ConcurrentHashMap<>(16);
            //解析保存数据
            relationArray.forEach((relCode, data) -> {
                SceneDataSet sceneDataSet = new SceneDataSet(false);
                Map<String, SceneDataSet> tempMap = new HashMap<>(16);
                sceneDataSet.set = RWDUtil.array2SDOList((JSONArray) data);
                tempMap.put(relCode, sceneDataSet);
                //取得图例编码
                String graphCode = RelationModel.getRelation(relCode).getGraphCode();
                relationArrayDic.put(graphCode, tempMap);
                graphCodeDic.put(graphCode, sceneDataSet);

                //不存在先实例避免报错
                if (!relCodeDic.containsKey(relCode)) {
                    relCodeDic.put(relCode, new SceneDataSet(false));
                }
                relCodeDic.get(relCode).set.addAll(sceneDataSet.set);
                repository.relationAll.set.addAll(sceneDataSet.set);
            });

            repository.relationArrayDic = relationArrayDic;
            repository.graphCodeDic = graphCodeDic;
            repository.relCodeDic = relCodeDic;

            //处理手自动点位manualAutoSet
            repository.objectArrayDic.forEach((code, sds) -> {
                //筛选掉code=objType类型的数据
                if (repository.objTypeMap.containsKey(code)) {
                    return;
                }
                //类型对应的点位定义数据
                SceneDataSet infoArray = repository.infoArrayDic.get(code);
                infoArray.set.stream()
                        //筛选手自动点位
                        .filter(sdo -> sdo.get(BaseDecConstant.CODE).value_prim.value.toString().equals(BaseDecConstant.MANUAL_AUTO_SET))
                        //筛选后的处理
                        .forEach(sdo -> {
                            //code对应的对象数据列表
                            SceneDataSet tempSds = repository.objectArrayDic.get(code);
                            tempSds.set.forEach(obj -> {
                                //对象id
                                String objId = (String) obj.get(BaseDecConstant.ID).value_prim.value;
                                //存在手自动点位的对象数据
                                SceneDataValue isExist = null;
                                for (String key : obj.keySet()) {
                                    if (key.equals(BaseDecConstant.MANUAL_AUTO_SET)) {
                                        isExist = obj.get(key);
                                        break;
                                    }
                                }
                                //不存在的加入点
                                if (isExist == null) {
                                    isExist = new SceneDataValue();
                                    isExist.value_prim = new SceneDataPrimitive();
                                    obj.put("manualAutoSet", isExist);
                                }
                                //重写手自动点位值
                                isExist.value_prim.value = "manualAutoSet" + "_" + code + "_" + objId.substring(objId.length() - 8) + "-" + 903;
                            });

                        });
            });
        } catch (Exception e) {
            log.error("加载-物理世界-关系数据-出现错误", e);
        }
        log.warn("*****结束加载-物理世界-关系数据-用时：" + (System.currentTimeMillis() - startTime) / 1000 + " 秒");
    }


    /**
     * 加载关系引用数据
     *
     * @param repository
     */
    public void loadRelationRef(RepositoryImpl repository) {
        long startTime = System.currentTimeMillis();
        log.warn("*****开始加载-物理世界-关系引用数据");

        try {
            //添加关系属性名称
            RelationModel.listRelation().forEach(rel -> {
                //主对象数据
                Map<String, SceneDataObject> fromObjectMap = repository.objType2id2Value.get(rel.getObjFrom());
                //从对象数据
                Map<String, SceneDataObject> toObjectMap = repository.objType2id2Value.get(rel.getObjTo());
                //主对象角度有数据，添加属性名称
                if (StringUtils.isNotEmpty(rel.getFromName())) {
                    fromObjectMap.forEach((s, sdo) -> {
                        //加入属性
                        if (!sdo.value_object.containsKey(rel.getFromName())) {
                            SceneDataValue tempSdv = new SceneDataValue(repository, sdo, rel.getFromName(), null);
                            tempSdv.value_array = new SceneDataSet(false);
                            tempSdv.value_array.set = new CopyOnWriteArrayList<>();

                            sdo.value_object.put(rel.getFromName(), tempSdv);
                        }
                    });
                }
                //从对象角度有数据，添加属性名称
                if (StringUtils.isNotEmpty(rel.getToName())) {
                    toObjectMap.forEach((s, sdo) -> {
                        //加入属性
                        if (!sdo.value_object.containsKey(rel.getToName())) {
                            SceneDataValue tempSdv = new SceneDataValue(repository, sdo, rel.getToName(), null);
                            tempSdv.value_array = new SceneDataSet(false);
                            tempSdv.value_array.set = new CopyOnWriteArrayList<>();

                            sdo.value_object.put(rel.getToName(), tempSdv);
                        }
                    });
                }
            });

            // TODO: 2023/7/28  relValue 原来只有两个空间有数据，现在取消了次字段，目前是进不去的，先注释
           /* RelationModel.listRelation().stream()
                    //筛选有数据的
                    .filter(rel -> repository.relationArrayDic.containsKey(rel.getGraphCode()))
                    .filter(rel -> repository.relationArrayDic.get(rel.getGraphCode()).containsKey(rel.getRelCode()))
                    .forEach(rel -> {
                        //图例--relCode--object
                        List<SceneDataObject> sdoList = repository.relationArrayDic.get(rel.getGraphCode()).get(rel.getRelCode()).set;
                        //主对象数据
                        Map<String, SceneDataObject> fromObjectMap = repository.objType2id2Value.get(rel.getObjFrom());
                        //从对象数据
                        Map<String, SceneDataObject> toObjectMap = repository.objType2id2Value.get(rel.getObjTo());
                    });*/

        } catch (Exception e) {
            log.error("加载-物理世界-关系引用数据-出现错误", e);
        }
        log.warn("*****结束加载-物理世界-关系引用数据-用时：" + (System.currentTimeMillis() - startTime) / 1000 + " 秒");
    }
}
