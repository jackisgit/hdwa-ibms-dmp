package com.redxun.dmp.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.redxun.dmp.constant.BaseDecConstant;
import com.redxun.dmp.constant.CacheConstant;
import com.redxun.dmp.entity.enums.RelationModel;
import com.redxun.dmp.entity.param.*;
import com.redxun.dmp.entity.repository.RepositoryImpl;
import com.redxun.dmp.entity.scene.DataObject;
import com.redxun.dmp.entity.scene.DataPrimitive;
import com.redxun.dmp.entity.scene.DataSet;
import com.redxun.dmp.entity.scene.DataValue;
import com.redxun.dmp.utils.fresh.BaseApiUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigInteger;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * @author abao
 * @since 2023/7/25
 * 加载物理世界数据
 */
@Slf4j
@Service
public class PhysicalWorldService {

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private ClassDefinerService classDefinerService;

    @Autowired
    private ObjectDataService objectDataService;

    @Autowired
    private PointDefinerService pointDefinerService;

    @Autowired
    private RelationService relationService;

    /**
     * 下载物理世界数据
     *
     * @param param
     * @return
     */
    public boolean downLoadPhysicalWorld(PhysicalParam param) {
        boolean flag;
        log.warn(param.getProjectId() + "*******开始下载数据库数据到redis****");
        flag = classDefinerService.loadClassDefinerData(new ClassDefinerParam(param.getGroupCode(), param.getProjectId()));
        if (!flag) {
            return false;
        }
        flag = objectDataService.loadObjectData(new ObjectParam(param.getGroupCode(), param.getProjectId()));
        if (!flag) {
            return false;
        }
        flag = pointDefinerService.loadPointDefiner(new PointDefinerParam(param.getGroupCode(), param.getProjectId()));
        if (!flag) {
            return false;
        }
        flag = relationService.loadRelationData(new RelationParam(param.getGroupCode(), param.getProjectId()));
        if (!flag) {
            return false;
        }
        log.warn(param.getProjectId() + "*******结束下载数据库数据到redis****");
        return true;

    }

    /**
     * 加载物理世界数据
     */
    public boolean loadPhysicalWorld(PhysicalParam param) {
        log.warn(param.getProjectId() + "*******开始加载物理世界数据****");
        boolean flag;
        flag = loadClassArray(param);
        if (!flag) {
            return false;
        }
        flag = loadPintArray(param);
        if (!flag) {
            return false;
        }
        flag = loadObjectArray(param);
        if (!flag) {
            return false;
        }
        flag = loadRelationConfig(param);
        if (!flag) {
            return false;
        }
        flag = loadRelationArray(param);
        if (!flag) {
            return false;
        }
        flag = loadRelationRef(param);
        if (!flag) {
            return false;
        }
        log.warn(param.getProjectId() + "*******结束加载物理世界数据****");
        return true;
    }

    /**
     * 加载类型定义数据
     *
     * @param param
     */
    private boolean loadClassArray(PhysicalParam param) {
        long startTime = System.currentTimeMillis();
        RepositoryImpl repository = param.getRepository();
        log.warn(param.getProjectId() + "*****开始加载-物理世界-类型定义数据");
        try {
            JSONArray classArray = JSONArray.parseArray(redisTemplate.opsForValue().get(param.getGroupCode() + "_" + param.getProjectId() + "_" + CacheConstant.CLASS_DEFINER));
            Map<String, JSONObject> tempClassMap = new HashMap<>(16);
            for (Object object : classArray) {
                JSONObject temp = (JSONObject) object;
                String code = temp.getString(BaseDecConstant.CODE);
                String objType = temp.getString(BaseDecConstant.OBJ_TYPE);
                String name = temp.getString(BaseDecConstant.NAME);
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
            repository.classArray.set = BaseApiUtil.arrayToSdoList(classArray);
            repository.classMap = tempClassMap;
            log.warn(param.getProjectId() + "*****结束加载-物理世界-类型定义数据-用时：" + (System.currentTimeMillis() - startTime) / 1000 + " 秒");
            return true;
        } catch (Exception e) {
            log.error(param.getProjectId() + "*****加载-物理世界-类型定义数据-出现错误", e);
            return false;
        }
    }

    /**
     * 加载点位定义数据
     *
     * @param param
     */
    private boolean loadPintArray(PhysicalParam param) {
        long startTime = System.currentTimeMillis();
        RepositoryImpl repository = param.getRepository();
        log.warn(param.getProjectId() + "*****开始加载-物理世界-点位定义数据");
        try {
            JSONObject pointMap = JSON.parseObject(redisTemplate.opsForValue().get(param.getGroupCode() + "_" + param.getProjectId() + "_" + CacheConstant.POINT_DEFINER));
            Map<String, DataSet> infoArrayDic = new ConcurrentHashMap<>(16);
            pointMap.forEach((o, o2) -> {
                DataSet sds = new DataSet(false);
                sds.set = BaseApiUtil.arrayToSdoList((JSONArray) o2);
                infoArrayDic.put(o, sds);
            });
            repository.infoArrayDic = infoArrayDic;
            log.warn(param.getProjectId() + "*****结束加载-物理世界-点位定义数据-用时：" + (System.currentTimeMillis() - startTime) / 1000 + " 秒");
            return true;
        } catch (Exception e) {
            log.error(param.getProjectId() + "*****加载-物理世界-点位定义数据-出现错误", e);
            return false;
        }
    }

    /**
     * 加载对象数据
     *
     * @param param
     */
    private boolean loadObjectArray(PhysicalParam param) {
        long startTime = System.currentTimeMillis();
        RepositoryImpl repository = param.getRepository();
        log.warn(param.getProjectId() + "*****开始加载-物理世界-对象数据");
        try {
            JSONObject objectMap = JSON.parseObject(redisTemplate.opsForValue().get(param.getGroupCode() + "_" + param.getProjectId() + "_" + CacheConstant.OBJECT));
            Map<String, DataSet> objectArray = new ConcurrentHashMap<>(16);

            for (Object temp : objectMap.keySet()) {
                String code = temp.toString();
                //对象的点位列表
                JSONArray objArray = (JSONArray) objectMap.get(code);
                //筛选
                if (repository.objTypeMap.containsKey(code) && repository.objTypeMap.get(code)) {
                    continue;
                }
                if (code.equals(BaseDecConstant.SYSTEM)) {
                    continue;
                }
                //保存对象数据
                for (Object tempObj : objArray) {
                    repository.id2object.put(((JSONObject) tempObj).get(BaseDecConstant.ID).toString(), (JSONObject) tempObj);
                }
                DataSet dataSet = new DataSet(false);

                //点位数据
                DataSet infoArray = repository.infoArrayDic.get(code);
                if (infoArray != null) {
                    infoArray.set.forEach(tempInfo -> {
                        //查看类型
                        if (BaseApiUtil.getInfoTypeByTag(tempInfo) != 0) {
                            dataSet.setColChange(tempInfo.get(BaseDecConstant.CODE).valuePrim.value.toString());
                        }
                    });
                } else {
                    log.warn("***" + code + "：未查询到点位数据");
                }
                dataSet.set = BaseApiUtil.arrayToSdoList(objArray);
                repository.objectArrayAll.set.addAll(dataSet.set);

                for (DataObject sdo : dataSet.set) {
                    repository.id2sdv.put((String) sdo.valueObject.get(BaseDecConstant.ID).valuePrim.value, sdo);
                }

                objectArray.put(code, dataSet);
                String objType = repository.code2objTypeMap.get(code);
                if (objType != null) {
                    if (!objectArray.containsKey(objType)) {
                        objectArray.put(objType, new DataSet(false));
                    }
                    objectArray.get(objType).set.addAll(dataSet.set);
                    for (String col : dataSet.getColChange().keySet()) {
                        objectArray.get(objType).setColChange(col);
                    }
                }
            }
            repository.objectArrayDic = objectArray;
            log.warn(param.getProjectId() + "*****结束加载-物理世界-对象数据-用时：" + (System.currentTimeMillis() - startTime) / 1000 + " 秒");
            return true;
        } catch (Exception e) {
            log.error(param.getProjectId() + "*****加载-物理世界-对象数据-出现错误", e);
            return false;
        }
    }

    /**
     * 加载关系配置
     * 根据关系枚举匹配对象类型和对象数据
     *
     * @param param
     */
    public boolean loadRelationConfig(PhysicalParam param) {
        long startTime = System.currentTimeMillis();
        try {
            RepositoryImpl repository = param.getRepository();
            //根据关系枚举匹配对象类型和对象数据
            Map<String, Map<String, DataObject>> objType2id2Value = new ConcurrentHashMap<>(16);
            RelationModel.listObjType().forEach(objType -> {
                //对象类型-->对象列表
                DataSet sdvList = repository.objectArrayDic.get(objType);
                //对象id-->对象值
                Map<String, DataObject> id2Value = new ConcurrentHashMap<>(16);
                if (sdvList != null && sdvList.set != null) {
                    for (DataObject sdv : sdvList.set) {
                        id2Value.put(sdv.valueObject.get(BaseDecConstant.ID).valuePrim.value.toString(), sdv);
                    }
                }
                objType2id2Value.put(objType, id2Value);
            });
            repository.objType2id2Value = objType2id2Value;
            log.warn(param.getProjectId() + "*****结束加载-物理世界-加载关系配置-用时：" + (System.currentTimeMillis() - startTime) / 1000 + " 秒");
            return true;
        } catch (Exception e) {
            log.error(param.getProjectId() + "*****加载-物理世界-加载关系配置-出现错误", e);
            return false;
        }
    }

    /**
     * 加载关系数据
     *
     * @param param
     */
    public boolean loadRelationArray(PhysicalParam param) {
        long startTime = System.currentTimeMillis();
        log.warn(param.getProjectId() + "*****开始加载-物理世界-关系数据");
        RepositoryImpl repository = param.getRepository();
        try {
            JSONObject relationArray = JSONArray.parseObject(redisTemplate.opsForValue().get(param.getGroupCode() + "_" + param.getProjectId() + "_" + CacheConstant.RELATION));
            Map<String, Map<String, DataSet>> relationArrayDic = new ConcurrentHashMap<>(16);
            Map<String, DataSet> graphCodeDic = new ConcurrentHashMap<>(16);
            Map<String, DataSet> relCodeDic = new ConcurrentHashMap<>(16);
            //解析保存数据
            //外层图例
            RelationModel.listGraphCode().forEach(s -> {
                Map<String, DataSet> tempMap = new HashMap<>(16);
                DataSet graphCodeSet = new DataSet(false);
                //内存关系编码
                relationArray.forEach((relCode, data) -> {
                    if (!(Objects.requireNonNull(RelationModel.getRelation(relCode))).getGraphCode().equals(s)) {
                        return;
                    }

                    DataSet sds = new DataSet(false);
                    sds.set = BaseApiUtil.arrayToSdoList((JSONArray) data);

                    tempMap.put(relCode, sds);
                    graphCodeSet.set.addAll(sds.set);

                    //不存在先实例避免报错
                    if (!relCodeDic.containsKey(relCode)) {
                        relCodeDic.put(relCode, new DataSet(false));
                    }
                    relCodeDic.get(relCode).set.addAll(sds.set);
                    repository.relationAll.set.addAll(sds.set);
                });
                relationArrayDic.put(s, tempMap);
                graphCodeDic.put(s, graphCodeSet);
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
                DataSet infoArray = repository.infoArrayDic.get(code);
                if (infoArray != null) {
                    infoArray.set.stream()
                            //筛选手自动点位
                            .filter(sdo -> sdo.get(BaseDecConstant.CODE).valuePrim.value.toString().equals(BaseDecConstant.MANUAL_AUTO_SET))
                            //筛选后的处理
                            .forEach(sdo -> {
                                //code对应的对象数据列表
                                DataSet tempSds = repository.objectArrayDic.get(code);
                                tempSds.set.forEach(obj -> {
                                    //对象id
                                    String objId = (String) obj.get(BaseDecConstant.ID).valuePrim.value;
                                    //存在手自动点位的对象数据
                                    DataValue isExist = null;
                                    for (String key : obj.keySet()) {
                                        if (key.equals(BaseDecConstant.MANUAL_AUTO_SET)) {
                                            isExist = obj.get(key);
                                            break;
                                        }
                                    }
                                    //不存在的加入点
                                    if (isExist == null) {
                                        isExist = new DataValue();
                                        isExist.valuePrim = new DataPrimitive();
                                        obj.put(BaseDecConstant.MANUAL_AUTO_SET, isExist);
                                    }
                                    //重写手自动点位值
                                    isExist.valuePrim.value = BaseDecConstant.MANUAL_AUTO_SET + "_" + code + "_" + objId.substring(objId.length() - 8) + "-" + 903;
                                });

                            });
                }
            });
            log.warn(param.getProjectId() + "*****结束加载-物理世界-关系数据-用时：" + (System.currentTimeMillis() - startTime) / 1000 + " 秒");
            return true;
        } catch (Exception e) {
            log.error(param.getProjectId() + "*****加载-物理世界-关系数据-出现错误", e);
            return false;
        }
    }


    /**
     * 加载关系引用数据，追加关系属性数据
     *
     * @param param
     */
    public boolean loadRelationRef(PhysicalParam param) {
        long startTime = System.currentTimeMillis();
        log.warn(param.getProjectId() + "*****开始加载-物理世界-关系引用数据");
        RepositoryImpl repository = param.getRepository();
        try {
            addProperName(repository);
            addProperValue(repository);
            RelationModel.listRelation().forEach(rel -> {
                //需要追加的属性
                if (!BaseDecConstant.ADD_ATTRIBUTE.contains(rel.getRelCode())) {
                    return;
                }
                //主对象
                if (StringUtils.isNotBlank(rel.getFromName()) && StringUtils.isNotBlank(rel.getFromMultiple())) {
                    //主对象数据
                    Map<String, DataObject> fromObjectMap = repository.objType2id2Value.get(rel.getObjFrom());

                    fromObjectMap.forEach((s, sdo) -> {
                        //前面添加的属性名称
                        DataObject sdvFrom = fromObjectMap.get(s);
                        DataValue sdvFromItem = sdvFrom.valueObject.get(rel.getFromName());

                        if (sdvFromItem.valueArray != null) {
                            //主对象数据
                            DataValue tempSdv = new DataValue(repository, sdo, rel.getFromName() + BaseDecConstant.ID2, null);
                            tempSdv.valuePrim = new DataPrimitive();

                            //只有一条数据
                            if (sdvFromItem.valueArray.set.size() == 1) {
                                tempSdv.valuePrim.value = sdvFromItem.valueArray.set.get(BigInteger.ZERO.intValue()).get(BaseDecConstant.ID).valuePrim.value;
                            }
                            //多条数据
                            else if (sdvFromItem.valueArray.set.size() > 1) {
                                //从对象数据列表
                                sdvFromItem.valueArray.set.forEach(tempSdo -> {
                                    //赋值
                                    if (tempSdv.valuePrim.value == null) {
                                        tempSdv.valuePrim.value = tempSdo.get(BaseDecConstant.ID).valuePrim.value;
                                    } else {
                                        //说明有多个关系
                                        if (!tempSdv.valuePrim.value.equals(tempSdo.get(BaseDecConstant.ID).valuePrim.value)) {
                                            log.error(sdvFrom.valueObject.get(BaseDecConstant.ID) + "----" + rel.getGraphCode() + "----" + rel.getRelCode() + "----绑定了多个：" + tempSdv.valuePrim.value + "、" + tempSdo.get(BaseDecConstant.ID).valuePrim.value);
                                        }
                                    }
                                });
                            }
                            sdvFrom.valueObject.put(rel.getFromName() + "-id", tempSdv);
                        }
                    });
                }
                //从对象
                if (StringUtils.isNotBlank(rel.getToName()) && StringUtils.isNotBlank(rel.getToMultiple())) {
                    //主对象数据
                    Map<String, DataObject> toObjectMap = repository.objType2id2Value.get(rel.getObjTo());
                    toObjectMap.forEach((s, sdo) -> {
                        //前面添加的属性名称
                        DataObject sdvTo = toObjectMap.get(s);
                        DataValue sdvToItem = sdvTo.valueObject.get(rel.getToName());
                        if (sdvToItem.valueArray != null) {
                            //主对象数据
                            DataValue tempSdv = new DataValue(repository, sdo, rel.getToName() + BaseDecConstant.ID2, null);
                            tempSdv.valuePrim = new DataPrimitive();
                            //只有一条数据
                            if (sdvToItem.valueArray.set.size() == 1) {
                                tempSdv.valuePrim.value = sdvToItem.valueArray.set.get(BigInteger.ZERO.intValue()).get(BaseDecConstant.ID).valuePrim.value;
                            }
                            //多条数据
                            else if (sdvToItem.valueArray.set.size() > 1) {
                                //从对象数据列表
                                sdvToItem.valueArray.set.forEach(tempSdo -> {
                                    //赋值
                                    if (tempSdv.valuePrim.value == null) {
                                        tempSdv.valuePrim.value = tempSdo.get(BaseDecConstant.ID).valuePrim.value;
                                    } else {
                                        //说明有多个关系
                                        if (!tempSdv.valuePrim.value.equals(tempSdo.get(BaseDecConstant.ID).valuePrim.value)) {
                                            log.error(sdvTo.valueObject.get(BaseDecConstant.ID) + "----" + rel.getGraphCode() + "----" + rel.getRelCode() + "----绑定了多个：" + tempSdv.valuePrim.value + "、" + tempSdo.get(BaseDecConstant.ID).valuePrim.value);
                                        }
                                    }
                                });
                            }
                            sdvTo.valueObject.put(rel.getToName() + "-id", tempSdv);
                        }
                    });
                }
            });
            log.warn(param.getProjectId() + "*****结束加载-物理世界-关系引用数据-用时：" + (System.currentTimeMillis() - startTime) / 1000 + " 秒");
            return true;
        } catch (Exception e) {
            log.error(param.getProjectId() + "*****加载-物理世界-关系引用数据-出现错误", e);
            return false;
        }
    }


    /**
     * 添加关系属性名称
     *
     * @param repository
     */
    private void addProperName(RepositoryImpl repository) {
        //添加关系属性名称
        RelationModel.listRelation().forEach(rel -> {
            //需要追加的属性
            if (!BaseDecConstant.ADD_ATTRIBUTE.contains(rel.getRelCode())) {
                return;
            }
            //主对象数据
            Map<String, DataObject> fromObjectMap = repository.objType2id2Value.get(rel.getObjFrom());
            //从对象数据
            Map<String, DataObject> toObjectMap = repository.objType2id2Value.get(rel.getObjTo());
            //主对象角度有数据，添加属性名称
            if (StringUtils.isNotEmpty(rel.getFromName())) {

                //如果主对象限定了设备类型，只在此类型上加入关系
                if (rel.getFromClassCode().length > 0) {
                    Map<String, DataObject> fromObjectMapTemp = new HashMap<>(16);
                    fromObjectMap.forEach((s, sdo) -> {
                        if (Arrays.binarySearch(rel.getFromClassCode(), sdo.valueObject.get(BaseDecConstant.CLASS_CODE).valuePrim.value) >= 0) {
                            fromObjectMapTemp.put(s, sdo);
                        }
                    });
                    fromObjectMap = fromObjectMapTemp;
                }

                fromObjectMap.forEach((s, sdo) -> {
                    //加入属性
                    if (!sdo.valueObject.containsKey(rel.getFromName())) {
                        DataValue tempSdv = new DataValue(repository, sdo, rel.getFromName(), null);
                        tempSdv.valueArray = new DataSet(false);
                        tempSdv.valueArray.set = new CopyOnWriteArrayList<>();

                        sdo.valueObject.put(rel.getFromName(), tempSdv);
                    }
                });
            }
            //从对象角度有数据，添加属性名称
            if (StringUtils.isNotEmpty(rel.getToName())) {
                toObjectMap.forEach((s, sdo) -> {
                    //加入属性
                    if (!sdo.valueObject.containsKey(rel.getToName())) {
                        DataValue tempSdv = new DataValue(repository, sdo, rel.getToName(), null);
                        tempSdv.valueArray = new DataSet(false);
                        tempSdv.valueArray.set = new CopyOnWriteArrayList<>();

                        sdo.valueObject.put(rel.getToName(), tempSdv);
                    }
                });
            }
        });
    }

    /**
     * 添加关系属性值
     *
     * @param repository
     */
    private void addProperValue(RepositoryImpl repository) {
        RelationModel.listRelation().stream()
                //筛选有数据的
                .filter(rel -> repository.relationArrayDic.containsKey(rel.getGraphCode()))
                .filter(rel -> repository.relationArrayDic.get(rel.getGraphCode()).containsKey(rel.getRelCode()))
                .forEach(rel -> {
                    //需要追加的属性
                    if (!BaseDecConstant.ADD_ATTRIBUTE.contains(rel.getRelCode())) {
                        return;
                    }
                    //图例--relCode--object
                    List<DataObject> sdoList = repository.relationArrayDic.get(rel.getGraphCode()).get(rel.getRelCode()).set;
                    //主对象数据集合
                    Map<String, DataObject> fromObjectMap = repository.objType2id2Value.get(rel.getObjFrom());
                    //从对象数据集合
                    Map<String, DataObject> toObjectMap = repository.objType2id2Value.get(rel.getObjTo());

                    sdoList.forEach(tempSdo -> {
                        //根据主对象id查找主对象数据
                        DataObject objFrom = fromObjectMap.get(tempSdo.valueObject.get(BaseDecConstant.OBJ_FROM).valuePrim.value.toString());
                        //根据从对象id查找从对象数据
                        DataObject objTo = toObjectMap.get(tempSdo.valueObject.get(BaseDecConstant.OBJ_TO).valuePrim.value.toString());

                        if (objFrom == null || objTo == null) {
                            return;
                        }
                        //主对象属性添加从对象id
                        if (StringUtils.isNotEmpty(rel.getFromName())) {
                            DataValue tempSdv = objFrom.valueObject.get(rel.getFromName());
                            if (tempSdv != null) {
                                tempSdv.valueArray.set.add(objTo);
                            }
                        }

                        //从对象属性添加主对象id
                        if (StringUtils.isNotEmpty(rel.getToName())) {
                            DataValue tempSdv = objTo.valueObject.get(rel.getToName());
                            if (tempSdv != null) {
                                tempSdv.valueArray.set.add(objFrom);
                            }
                        }
                    });
                });
    }
}
