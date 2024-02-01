package com.redxun.dmp.utils;

import com.redxun.dmp.entity.scene.DataObject;
import com.redxun.dmp.entity.scene.DataSet;
import com.redxun.dmp.entity.scene.DataValue;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author abao
 * @since 2023/7/24
 */
public class RepositoryDependency {

    public Map<DataValue, Map<DataValue, Boolean>> sdv2sdv = new ConcurrentHashMap<>(16);
    public Map<DataValue, Map<DataSet, Map<String, Boolean>>> sdv2SetColumn = new ConcurrentHashMap<>(16);
    public Map<DataSet, Map<DataValue, Boolean>> setRow2sdv = new ConcurrentHashMap<>(16);
    public Map<DataSet, Map<String, Map<DataValue, Boolean>>> setColumn2sdv = new ConcurrentHashMap<>(16);

    private Map<DataObject, Map<DataObject, Boolean>> sdv2Children = new ConcurrentHashMap<>(16);
    private Map<DataObject, DataObject> sdv2Father = new ConcurrentHashMap<>(16);


    /**
     * 向当前对象的计算中添加一个DataValue对象
     *
     * @param sdv 要添加的DataValue对象
     */
    public void addCompute(DataValue sdv) {
        InfluenceFactor other = sdv.rowFactor;
        // 遍历other的rowChange，并将其添加到当前对象的SetRow2sdv中
        for (DataSet key : other.rowChange.keySet()) {
            setRow2sdv.putIfAbsent(key, new ConcurrentHashMap<>());
            setRow2sdv.get(key).putIfAbsent(sdv, true);
        }
        // 遍历other的colChange，并将其添加到当前对象的SetColumn2sdv中
        for (DataSet key : other.colChange.keySet()) {
            setColumn2sdv.putIfAbsent(key, new ConcurrentHashMap<>(16));
            for (String col : other.colChange.get(key).keySet()) {
                setColumn2sdv.get(key).putIfAbsent(col, new ConcurrentHashMap<>(16));
                setColumn2sdv.get(key).get(col).putIfAbsent(sdv, true);
            }
        }
        // 遍历other的valueChange，并将其添加到当前对象的sdv2sdv中
        for (DataValue key : other.valueChange.keySet()) {
            sdv2sdv.putIfAbsent(key, new ConcurrentHashMap<>(16));
            sdv2sdv.get(key).putIfAbsent(sdv, true);
        }
        // 考虑附加属性
        if (sdv.parentObjectData.parentArrayData != null && "query".equals(sdv.parentObjectData.parentArrayData.relProperty.propertyValueType)) {
            sdv2SetColumn.putIfAbsent(sdv, new ConcurrentHashMap<>(16));
            sdv2SetColumn.get(sdv).putIfAbsent(sdv.parentObjectData.parentArrayData.valueArray, new ConcurrentHashMap<>(16));
            sdv2SetColumn.get(sdv).get(sdv.parentObjectData.parentArrayData.valueArray).putIfAbsent(sdv.myPropertyName, true);
        }
    }

    /**
     * 向当前对象的sdv2Children中添加一个DataObject对象
     *
     * @param arrayItemTmp 要添加的DataObject对象
     * @param sod          要添加的DataObject对象
     */
    public void membershipAdd(DataObject arrayItemTmp, DataObject sod) {
        this.sdv2Children.putIfAbsent(arrayItemTmp, new ConcurrentHashMap<>());
        this.sdv2Children.get(arrayItemTmp).put(sod, true);
        this.sdv2Father.put(sod, arrayItemTmp);
    }

    /**
     * 从当前对象的sdv2Children中删除一个DataObject对象
     *
     * @param sod 要删除的DataObject对象
     */
    public void membershipDelete(DataObject sod) {
        DataObject arrayItemTmp = this.sdv2Father.get(sod);
        Map<DataObject, Boolean> children = this.sdv2Children.get(arrayItemTmp);
        children.remove(sod);
        this.sdv2Father.remove(sod);
    }
}
