package com.redxun.dmp.utils;

import com.alibaba.fastjson.JSONArray;
import com.redxun.dmp.entity.repository.RepositoryBase;
import com.redxun.dmp.entity.scene.DataObject;
import com.redxun.dmp.entity.scene.DataObjectBase;
import com.redxun.dmp.entity.scene.DataProperty;
import com.redxun.dmp.entity.scene.DataValue;
import com.redxun.dmp.exception.ExceptionItem;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * @author abao
 * @since 2023/7/24
 */
public class PathUtil {

    /**
     * 属性路径
     *
     * @param Repository
     * @param spInner
     * @return
     * @throws ExceptionItem
     */
    public static String getPropertyPath(RepositoryBase Repository, Object spInner) throws ExceptionItem {
        if (spInner == null) {
            return null;
        }

        Object parentData = spInner;
        List<Object> tmpList = new CopyOnWriteArrayList<>();
        List<Integer> tmpIndexList = new CopyOnWriteArrayList<>();
        while (true) {
            if (parentData == null) {
                break;
            }
            tmpList.add(parentData);
            Integer soIndex = null;
            if (parentData instanceof DataProperty) {
                DataProperty tmpProperty = (DataProperty) parentData;
                if (Repository.attachproperty2host.containsKey(tmpProperty)) {
                    parentData = Repository.attachproperty2host.get(tmpProperty);
                } else if (Repository.property2customobject.containsKey(tmpProperty)) {
                    parentData = Repository.customobject2host.get(Repository.property2customobject.get(tmpProperty));
                } else if (Repository.property2staticobject.containsKey(tmpProperty)) {
                    parentData = Repository.property2staticobject.get(tmpProperty);
                } else {
                    throw new ExceptionItem(PathUtil.getPropertyPath(Repository, spInner), "getPropertyPath error", null);
                }
            } else if (parentData instanceof DataObjectBase) {
                DataObjectBase tmpObject = (DataObjectBase) parentData;
                if (Repository.staticobject2host.containsKey(tmpObject)) {
                    parentData = Repository.staticobject2host.get(tmpObject);
                    soIndex = Repository.staticobject2index.get(tmpObject);
                } else if (parentData == Repository.dataObjectBase) {
                    break;
                } else {
                    throw new ExceptionItem(PathUtil.getPropertyPath(Repository, spInner), "getPropertyPath error", null);
                }
            }
            tmpIndexList.add(soIndex);
        }

        StringBuilder sb = new StringBuilder();
        for (int i = tmpList.size() - 1; i >= 0; i--) {
            Object obj = tmpList.get(i);
            if (obj instanceof DataProperty) {
                DataProperty ss = (DataProperty) obj;
                if (sb.length() > 0) {
                    sb.append("-");
                }
                sb.append(ss.propertyName);
            } else if (obj instanceof DataObjectBase) {
                Integer soIndex = tmpIndexList.get(i);
                if (soIndex != null) {
                    sb.append("[").append(soIndex).append("]");
                }
            }
        }
        return sb.toString();
    }

    /**
     * 数据路径
     *
     * @param sv
     * @return
     * @throws Exception
     */
    public static String getDataPath(Object sv) throws Exception {
        return getDataPath(sv, new JSONArray());
    }

    /**
     * 数据路径
     *
     * @param sv
     * @param pathArray
     * @return
     * @throws Exception
     */
    public static String getDataPath(Object sv, JSONArray pathArray) throws Exception {
        List<Object> list = new CopyOnWriteArrayList<Object>();
        {
            Object tmp = sv;
            while (tmp != null) {
                list.add(0, tmp);
                if (tmp instanceof DataValue) {
                    DataValue tmpData = (DataValue) tmp;
                    tmp = tmpData.parentObjectData;
                } else if (tmp instanceof DataObject) {
                    DataObject tmpData = (DataObject) tmp;
                    tmp = tmpData.parentObjectData != null ? tmpData.parentObjectData : tmpData.parentArrayData;
                } else {
                    throw new Exception();
                }
            }
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i < list.size(); i++) {
            Object tmp = list.get(i);
            if (tmp instanceof DataValue) {
                DataValue tmpData = (DataValue) tmp;
                sb.append(sb.length() > 0 ? "." : "").append(tmpData.myPropertyName);
                pathArray.add(tmpData.myPropertyName);
            } else if (tmp instanceof DataObject) {
                DataObject tmpData = (DataObject) tmp;
                if (tmpData.myPropertyName == null) {
                    DataValue sdvInner = null;
                    for (String keyName : AttributeFilteringUtil.keyProperty) {
                        if (tmpData.get(keyName) != null) {
                            sdvInner = tmpData.get(keyName);
                            break;
                        }
                    }
                    if (sdvInner != null) {
                        sb.append(sb.length() > 0 ? "." : "").append("[").append(sdvInner.valuePrim == null ? "null" : sdvInner.valuePrim.value).append("]");
                        pathArray.add(sdvInner.valuePrim == null ? "null" : sdvInner.valuePrim.value);
                    }
                } else {
                    sb.append(sb.length() > 0 ? "." : "").append(tmpData.myPropertyName);
                    pathArray.add(tmpData.myPropertyName);
                }
            }
        }
        return sb.toString();
    }

}
