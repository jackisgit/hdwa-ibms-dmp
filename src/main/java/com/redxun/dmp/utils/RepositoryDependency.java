package com.redxun.dmp.utils;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.redxun.dmp.Entity.repository.RepositoryBase;
import com.redxun.dmp.Entity.scene.SceneDataObject;
import com.redxun.dmp.Entity.scene.SceneDataPrimitive;
import com.redxun.dmp.Entity.scene.SceneDataSet;
import com.redxun.dmp.Entity.scene.SceneDataValue;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class RepositoryDependency {
    public Map<SceneDataValue, Map<SceneDataValue, Boolean>> sdv2sdv = new ConcurrentHashMap<SceneDataValue, Map<SceneDataValue, Boolean>>();
    public Map<SceneDataValue, Map<SceneDataSet, Map<String, Boolean>>> sdv2SetColumn = new ConcurrentHashMap<SceneDataValue, Map<SceneDataSet, Map<String, Boolean>>>();
    public Map<SceneDataSet, Map<SceneDataValue, Boolean>> SetRow2sdv = new ConcurrentHashMap<SceneDataSet, Map<SceneDataValue, Boolean>>();
    public Map<SceneDataSet, Map<String, Map<SceneDataValue, Boolean>>> SetColumn2sdv = new ConcurrentHashMap<SceneDataSet, Map<String, Map<SceneDataValue, Boolean>>>();

    private Map<SceneDataObject, Map<SceneDataObject, Boolean>> sdv2Children = new ConcurrentHashMap<SceneDataObject, Map<SceneDataObject, Boolean>>();
    private Map<SceneDataObject, SceneDataObject> sdv2Father = new ConcurrentHashMap<SceneDataObject, SceneDataObject>();

    public void clear() {
        sdv2sdv = new ConcurrentHashMap<SceneDataValue, Map<SceneDataValue, Boolean>>();
        sdv2SetColumn = new ConcurrentHashMap<SceneDataValue, Map<SceneDataSet, Map<String, Boolean>>>();
        SetRow2sdv = new ConcurrentHashMap<SceneDataSet, Map<SceneDataValue, Boolean>>();
        SetColumn2sdv = new ConcurrentHashMap<SceneDataSet, Map<String, Map<SceneDataValue, Boolean>>>();

        sdv2Children.clear();
        sdv2Father.clear();
    }

    public String dependency_size() {
        StringBuffer sb = new StringBuffer();
        {
            long count = 0;
            for (SceneDataValue key : sdv2sdv.keySet()) {
                count += sdv2sdv.get(key).size();
            }
            sb.append(" ,sdv2sdv size: " + count);
        }
        {
            long count = 0;
            for (SceneDataValue key : sdv2SetColumn.keySet()) {
                Map<SceneDataSet, Map<String, Boolean>> mapInner = sdv2SetColumn.get(key);
                for (SceneDataSet keyInner : mapInner.keySet()) {
                    count += mapInner.get(keyInner).size();
                }
            }
            sb.append(" ,sdv2SetColumn size: " + count);
        }
        {
            long count = 0;
            for (SceneDataSet key : SetRow2sdv.keySet()) {
                count += SetRow2sdv.get(key).size();
            }
            sb.append(" ,SetRow2sdv size: " + count);
        }
        {
            long count = 0;
            for (SceneDataSet key : SetColumn2sdv.keySet()) {
                Map<String, Map<SceneDataValue, Boolean>> mapInner = SetColumn2sdv.get(key);
                for (String keyInner : mapInner.keySet()) {
                    count += mapInner.get(keyInner).size();
                }
            }
            sb.append(" ,SetColumn2sdv size: " + count);
        }
        return sb.toString();
    }

    public void add_sdv2SetColumn(SceneDataValue point_value, SceneDataSet objectArray, String Column) {
        sdv2SetColumn.putIfAbsent(point_value, new ConcurrentHashMap<SceneDataSet, Map<String, Boolean>>());
        sdv2SetColumn.get(point_value).putIfAbsent(objectArray, new ConcurrentHashMap<String, Boolean>());
        sdv2SetColumn.get(point_value).get(objectArray).putIfAbsent(Column, true);
    }

    public void add_compute(SceneDataValue sdv) {
        InfluenceFactor other = sdv.rowFactor;
        for (SceneDataSet key : other.rowChange.keySet()) {
            SetRow2sdv.putIfAbsent(key, new ConcurrentHashMap<SceneDataValue, Boolean>());
            SetRow2sdv.get(key).putIfAbsent(sdv, true);
        }
        for (SceneDataSet key : other.colChange.keySet()) {
            SetColumn2sdv.putIfAbsent(key, new ConcurrentHashMap<String, Map<SceneDataValue, Boolean>>());
            for (String col : other.colChange.get(key).keySet()) {
                SetColumn2sdv.get(key).putIfAbsent(col, new ConcurrentHashMap<SceneDataValue, Boolean>());
                SetColumn2sdv.get(key).get(col).putIfAbsent(sdv, true);
            }
        }
        for (SceneDataValue key : other.valueChange.keySet()) {
            sdv2sdv.putIfAbsent(key, new ConcurrentHashMap<SceneDataValue, Boolean>());
            sdv2sdv.get(key).putIfAbsent(sdv, true);
        }
        // 考虑附加属性
        if (sdv.parentObjectData.parentArrayData != null && sdv.parentObjectData.parentArrayData.rel_property.propertyValueType.equals("query")) {
            sdv2SetColumn.putIfAbsent(sdv, new ConcurrentHashMap<SceneDataSet, Map<String, Boolean>>());
            sdv2SetColumn.get(sdv).putIfAbsent(sdv.parentObjectData.parentArrayData.value_array, new ConcurrentHashMap<String, Boolean>());
            sdv2SetColumn.get(sdv).get(sdv.parentObjectData.parentArrayData.value_array).putIfAbsent(sdv.myPropertyName, true);
        }
    }

    public JSONObject get_before(RepositoryBase Repository, SceneDataValue sdv) throws Exception {
        JSONObject result = new JSONObject();
        InfluenceFactor other = sdv.rowFactor;
        {
            JSONArray resultItem = new JSONArray();
            for (SceneDataSet key : other.rowChange.keySet()) {
                resultItem.add(key.path);
            }
            result.put("RowAffect", resultItem);
        }
        {
            JSONArray resultItem = new JSONArray();
            for (SceneDataSet key : other.colChange.keySet()) {
                JSONObject itemInner = new JSONObject();
                itemInner.put("path", key.path);
                JSONArray arrayInner = new JSONArray();
                for (String col : other.colChange.get(key).keySet()) {
                    arrayInner.add(col);
                }
                itemInner.put("cols", arrayInner);
                resultItem.add(itemInner);
            }
            result.put("ColumnAffect", resultItem);
        }
        {
            JSONArray resultItem = new JSONArray();
            for (SceneDataValue key : other.valueChange.keySet()) {
                String path = PathUtil.getDataPath(key);
                if (path == null || path.length() == 0) {
                    ConcurrentHashMap<SceneDataPrimitive, String> sdv2point = Repository.sdv2point();
                    ConcurrentHashMap<SceneDataPrimitive, String> sdv2set = Repository.sdv2set();
                    if (sdv2point.containsKey(key.value_prim)) {
                        resultItem.add("point: " + sdv2point.get(key.value_prim));
                    } else if (sdv2set.containsKey(key.value_prim)) {
                        resultItem.add("set: " + sdv2set.get(key.value_prim));
                    }
                } else {
                    resultItem.add(path);
                }
            }
            result.put("ValueAffect", resultItem);
        }
        return result;
    }

    public void get_after_value_array(SceneDataSet value_array, List<SceneDataValue> sdvAffectList, JSONObject result) throws Exception {
        if (SetRow2sdv.containsKey(value_array)) {
            Map<SceneDataValue, Boolean> afterList = SetRow2sdv.get(value_array);
            JSONArray resultItem = new JSONArray();
            for (SceneDataValue sdvInner : afterList.keySet()) {
                resultItem.add(PathUtil.getDataPath(sdvInner));
                sdvAffectList.add(sdvInner);
            }
            result.put("RowAffect", resultItem);
        }
        if (SetColumn2sdv.containsKey(value_array)) {
            Map<String, Map<SceneDataValue, Boolean>> column_afterList = SetColumn2sdv.get(value_array);
            JSONArray resultItem = new JSONArray();
            for (String Column : column_afterList.keySet()) {
                JSONObject columnItem = new JSONObject();
                columnItem.put("Column", Column);
                Map<SceneDataValue, Boolean> afterList = column_afterList.get(Column);
                JSONArray itemInner = new JSONArray();
                for (SceneDataValue sdvInner : afterList.keySet()) {
                    itemInner.add(PathUtil.getDataPath(sdvInner));
                    // sdvAffectList.add(sdvInner);
                }
                columnItem.put("sdvList", itemInner);
                resultItem.add(columnItem);
            }
            result.put("ColumnAffect", resultItem);
        }
    }

    public void get_after_value_prim(RepositoryBase Repository, SceneDataValue sdv, List<SceneDataValue> sdvAffectList, JSONObject result)
            throws Exception {
        List<String> sdvList = new CopyOnWriteArrayList<String>();
        if (sdv2sdv.containsKey(sdv)) {
            Map<SceneDataValue, Boolean> afterList = sdv2sdv.get(sdv);
            for (SceneDataValue sdvInner : afterList.keySet()) {
                sdvList.add(PathUtil.getDataPath(sdvInner));
                sdvAffectList.add(sdvInner);
            }
        }
        Map<String, Boolean> SetColumnList = new ConcurrentHashMap<String, Boolean>();
        Map<String, JSONObject> SetColumnMap = new ConcurrentHashMap<String, JSONObject>();
        if (sdv2SetColumn.containsKey(sdv)) {
            Map<SceneDataSet, Map<String, Boolean>> afterList = sdv2SetColumn.get(sdv);
            for (SceneDataSet sdvInner : afterList.keySet()) {
                Map<String, Boolean> columnMap = afterList.get(sdvInner);
                for (String column : columnMap.keySet()) {
                    SetColumnList.put(sdvInner.path + " : " + column, true);
                }
            }
        }
        // 根据上级object间接关联
        if (sdv.parentObjectData != null) {
            Queue<SceneDataObject> queue = new LinkedList<SceneDataObject>();
            queue.offer(sdv.parentObjectData);
            while (queue.size() > 0) {
                SceneDataObject sdoTmp = queue.poll();
                if (!sdoTmp.containsKey(sdv.myPropertyName)) {
                    continue;
                }
                if (sdv2Children.containsKey(sdoTmp)) {
                    for (SceneDataObject child : sdv2Children.get(sdoTmp).keySet()) {
                        queue.offer(child);
                    }
                }
                SceneDataValue parentSet = sdoTmp.parentArrayData;
                if (parentSet == null) {
                    continue;
                }
                String path = PathUtil.getDataPath(parentSet);
                if (path == null || path.length() == 0) {
                    path = parentSet.value_array.path;
                }
                JSONObject SetColumnJSON = new JSONObject();
                SetColumnJSON.put("SetColumn", path + " : " + sdv.myPropertyName);
                SetColumnList.put(path + " : " + sdv.myPropertyName, true);
                List<String> otherList = new CopyOnWriteArrayList<String>();
                if (SetColumn2sdv.containsKey(parentSet.value_array)) {
                    Map<String, Map<SceneDataValue, Boolean>> Column2sdv = SetColumn2sdv.get(parentSet.value_array);
                    if (Column2sdv.containsKey(sdv.myPropertyName)) {
                        Map<SceneDataValue, Boolean> sdvListInner = Column2sdv.get(sdv.myPropertyName);
                        for (SceneDataValue sdvInner : sdvListInner.keySet()) {
                            otherList.add(PathUtil.getDataPath(sdvInner));
                            sdvAffectList.add(sdvInner);
                        }
                    }
                }
                Collections.sort(otherList);
                SetColumnJSON.put("otherList", otherList);
                SetColumnMap.put(path + " : " + sdv.myPropertyName, SetColumnJSON);
            }
        }
        Collections.sort(sdvList);
        String[] SetColumnListArray = SetColumnList.keySet().toArray(new String[0]);
        Arrays.sort(SetColumnListArray);
        result.put("sdvList", sdvList);
        JSONArray SetColumnArray = new JSONArray();
        for (String SetColumn : SetColumnListArray) {
            if (SetColumnMap.containsKey(SetColumn)) {
                SetColumnArray.add(SetColumnMap.get(SetColumn));
            } else {
                SetColumnArray.add(SetColumn);
            }
        }
        result.put("SetColumnList", SetColumnArray);

    }

    public JSONObject get_after(RepositoryBase Repository, SceneDataValue sdv, List<SceneDataValue> sdvAffectList) throws Exception {
        JSONObject result = new JSONObject();

        if (sdv.value_array != null) {
            this.get_after_value_array(sdv.value_array, sdvAffectList, result);
        } else if (sdv.value_prim != null) {
            this.get_after_value_prim(Repository, sdv, sdvAffectList, result);
        }
        return result;
    }

    public String membership_size() {
        StringBuffer sb = new StringBuffer();
        sb.append(" ,sdv2Father size: " + this.sdv2Father.size());
        {
            long count = 0;
            for (SceneDataObject key : sdv2Children.keySet()) {
                count += sdv2Children.get(key).size();
            }
            sb.append(" ,sdv2Children size: " + count);
        }
        return sb.toString();
    }

    public void membership_add(SceneDataObject arrayItemTmp, SceneDataObject sod) {
        if (this.sdv2Father.containsKey(sod)) {
            System.out.println();
        }
        this.sdv2Children.putIfAbsent(arrayItemTmp, new ConcurrentHashMap<SceneDataObject, Boolean>());
        this.sdv2Children.get(arrayItemTmp).put(sod, true);
        this.sdv2Father.put(sod, arrayItemTmp);
    }

    public void membership_delete(SceneDataObject sod) {
        if (!this.sdv2Father.containsKey(sod)) {
            System.out.println();
        }
        SceneDataObject arrayItemTmp = this.sdv2Father.get(sod);
        Map<SceneDataObject, Boolean> children = this.sdv2Children.get(arrayItemTmp);
        children.remove(sod);
        this.sdv2Father.remove(sod);
    }
}
