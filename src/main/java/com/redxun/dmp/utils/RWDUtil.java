package com.redxun.dmp.utils;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.redxun.dmp.entity.scene.SceneDataObject;
import com.redxun.dmp.entity.scene.SceneDataPrimitive;
import com.redxun.dmp.entity.scene.SceneDataSet;
import com.redxun.dmp.entity.scene.SceneDataValue;
import com.redxun.dmp.utils.fresh.BaseApiUtil;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class RWDUtil {

    public static boolean infoValue_is_point(String infoValue) {
        int index_ = infoValue.lastIndexOf('-');
        if (index_ == -1 || index_ == 0 || index_ == infoValue.length() - 1) {
            return false;
        }

        String funcid = infoValue.substring(index_ + 1);
        try {
            Integer.parseInt(funcid);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static SceneDataObject object2sod(JSONObject arrayItem) {
        SceneDataObject sod = new SceneDataObject(null, null, null, null, null, null, null);
        for (String kpKey : arrayItem.keySet()) {
            Object kpValue = arrayItem.get(kpKey);
            SceneDataValue svInner = new SceneDataValue(null, sod, kpKey, null);
            svInner.finish = true;
            svInner.value_prim = new SceneDataPrimitive();
            svInner.value_prim.value = kpValue;
            sod.put(kpKey, svInner);
        }
        return sod;
    }

    public static void array2SDV(JSONArray array, SceneDataValue sv) {
        sv.value_array = new SceneDataSet(false);
        sv.value_array.set = new CopyOnWriteArrayList<SceneDataObject>();
        for (int i = 0; i < array.size(); i++) {
            JSONObject arrayItem = (JSONObject) array.get(i);
            SceneDataObject sod = new SceneDataObject(null, null, null, null, null, null, null);
            for (String kpKey : arrayItem.keySet()) {
                Object kpValue = arrayItem.get(kpKey);
                SceneDataValue svInner = new SceneDataValue(null, sod, kpKey, null);
                svInner.finish = true;
                svInner.value_prim = new SceneDataPrimitive();
                svInner.value_prim.value = kpValue;
                sod.put(kpKey, svInner);
            }
            sv.value_array.set.add(sod);
        }
    }

    /**
     * json数组转list
     *
     * @param array
     * @return
     */
    public static List<SceneDataObject> array2SDOList(JSONArray array) {
        List<SceneDataObject> result = new CopyOnWriteArrayList<>();
        for (Object item : array) {
            JSONObject arrayItem = (JSONObject) item;
            SceneDataObject sceneDataObject = new SceneDataObject();
            for (String kpKey : arrayItem.keySet()) {
                Object kpValue = arrayItem.get(kpKey);
                SceneDataValue svInner = new SceneDataValue(null, sceneDataObject, kpKey, null);
                svInner.finish = true;
                svInner.value_prim = new SceneDataPrimitive();
                svInner.value_prim.value = kpValue;
                sceneDataObject.put(kpKey, svInner);
            }
            result.add(sceneDataObject);
        }
        return result;
    }

    public static List<SceneDataValue> array2SDVList(JSONArray array) {
        List<SceneDataValue> result = new CopyOnWriteArrayList<>();
        for (Object item : array) {
            SceneDataValue svInner = new SceneDataValue();
            svInner.finish = true;
            svInner.value_prim = new SceneDataPrimitive();
            svInner.value_prim.value = item;
            result.add(svInner);
        }
        return result;
    }



    public static boolean isRunParam(List<SceneDataObject> infoArray, String code) {
        for (int i = 0; i < infoArray.size(); i++) {
            SceneDataObject infoJSON = infoArray.get(i);
            if (!infoJSON.get("code").value_prim.value.equals(code)) {
                continue;
            }
            if (BaseApiUtil.getInfoTypeByTag(infoJSON) == 1) {
                return true;
            }
        }
        return false;
    }

    public static boolean isSetParam(List<SceneDataObject> infoArray, String code) {
        for (int i = 0; i < infoArray.size(); i++) {
            SceneDataObject infoJSON = infoArray.get(i);
            if (!infoJSON.get("code").value_prim.value.equals(code)) {
                continue;
            }
            if (BaseApiUtil.getInfoTypeByTag(infoJSON) == 2) {
                return true;
            }
        }
        return false;
    }
}
