package com.redxun.dmp.Utils;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.redxun.dmp.Entity.scene.SceneObject;
import com.redxun.dmp.Entity.scene.SceneProperty;
import com.redxun.dmp.constant.BaseDecConstant;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * @author abao
 * @since 2023/7/24
 * 动态接口工具类
 */
public class BaseSecUtil {

    /**
     * 根据属性名称，基础对象 查询属性
     *
     * @param name
     * @param objectSec
     * @return
     */
    public static SceneProperty getPropertyByName(String name, SceneObject objectSec) {
        SceneProperty base = new SceneProperty();
        for (SceneProperty property : objectSec.getPropertyList()) {
            if (name.equals(property.getPropertyName())) {
                base = property;
                break;
            }
        }
        return base;
    }


    /**
     * 根据属性名称，基础属性 查询属性
     *
     * @param name
     * @param propertySec
     * @return
     */
    public static SceneProperty getPropertyByName(String name, SceneProperty propertySec) {
        SceneProperty SceneProperty = new SceneProperty();
        if (propertySec.getCustom_object() != null) {
            SceneProperty = getPropertyByName(name, propertySec.getCustom_object());
        }
        return SceneProperty;
    }

    /**
     * json转为string
     *
     * @param value
     * @return
     */
    public static String jsonObjectToString(Object value) {
        return toString(value, true);
    }

    /**
     * 字符串解析
     *
     * @param value
     * @param isEnter
     * @return
     */
    private static String toString(Object value, boolean isEnter) {
        //值为空
        if (value == null) {
            return "null";
        }
        //值是字符串类型
        if (value instanceof String) {
            StringBuffer sb = new StringBuffer();
            elude((String) value, sb);
            return "\"" + sb + "\"";
        }
        //值是双精度
        if (value instanceof Double) {
            if (((Double) value).isInfinite() || ((Double) value).isNaN()) {
                return "null";
            } else {
                return value.toString();
            }
        }
        //值是单精度
        if (value instanceof Float) {
            if (((Float) value).isInfinite() || ((Float) value).isNaN()) {
                return "null";
            } else {
                return value.toString();
            }
        }
        //值是数值,值是布尔
        if (value instanceof Number || value instanceof Boolean) {
            return value.toString();
        }
        //值是json对象
        if (value instanceof JSONObject) {
            JSONObject valueJson = (JSONObject) value;
            StringBuffer sb = new StringBuffer();
            boolean first = true;
            sb.append('{');
            for (String key : valueJson.keySet()) {
                if (first) {
                    first = false;
                } else {
                    sb.append(',');
                }
                if (isEnter) {
                    sb.append("\r\n\t");
                }
                sb.append('\"');
                elude(key, sb);
                sb.append('\"').append(':');
                //循环解析
                String valueString = toString(valueJson.get(key), isEnter);
                sb.append(valueString.replaceAll("\r\n", "\r\n\t"));
            }
            if (isEnter) {
                sb.append("\r\n");
            }
            sb.append('}');
            return sb.toString();
        }
        //值是json数组
        if (value instanceof JSONArray) {
            JSONArray valueJson = (JSONArray) value;
            boolean first = true;
            StringBuilder sb = new StringBuilder();

            sb.append('[');
            for (Object o : valueJson) {
                if (first) {
                    first = false;
                } else {
                    sb.append(',');
                }

                if (isEnter) {
                    sb.append("\r\n\t");
                }

                if (o == null) {
                    sb.append("null");
                    continue;
                }
                //许欢解析
                String valueString = toString(o, isEnter);
                sb.append(valueString.replaceAll("\r\n", "\r\n\t"));
            }
            if (isEnter) {
                sb.append("\r\n");
            }
            sb.append(']');
            return sb.toString();
        }
        return value.toString();
    }


    /**
     * 字符串转义
     *
     * @param str
     * @param stringBuffer
     */
    public static void elude(String str, StringBuffer stringBuffer) {
        for (int i = 0; i < str.length(); i++) {
            char ch = str.charAt(i);
            switch (ch) {
                case '"':
                    stringBuffer.append("\\\"");
                    break;
                case '\\':
                    stringBuffer.append("\\\\");
                    break;
                case '\b':
                    stringBuffer.append("\\b");
                    break;
                case '\f':
                    stringBuffer.append("\\f");
                    break;
                case '\n':
                    stringBuffer.append("\\n");
                    break;
                case '\r':
                    stringBuffer.append("\\r");
                    break;
                case '\t':
                    stringBuffer.append("\\t");
                    break;
                case '/':
                    stringBuffer.append("\\/");
                    break;
                default:
                    if ((ch >= '\u0000' && ch <= '\u001F') || (ch >= '\u007F' && ch <= '\u009F') || (ch >= '\u2000' && ch <= '\u20FF')) {
                        String ss = Integer.toHexString(ch);
                        stringBuffer.append("\\u");
                        for (int k = 0; k < 4 - ss.length(); k++) {
                            stringBuffer.append('0');
                        }
                        stringBuffer.append(ss.toUpperCase());
                    } else {
                        stringBuffer.append(ch);
                    }
            }
        }
    }

    /**
     *
     * @param Repository
     *//*
    public static void RefreshRepository(RepositoryBase Repository) {
        Repository.customobject2host = new ConcurrentHashMap<SceneObject, SceneProperty>();
        Repository.attachproperty2host = new ConcurrentHashMap<SceneProperty, SceneProperty>();
        Repository.property2customobject = new ConcurrentHashMap<SceneProperty, SceneObject>();
        Repository.p2walker1 = new ConcurrentHashMap<SceneProperty, WalkerWrapper>();
        Repository.p2walker2 = new ConcurrentHashMap<SceneProperty, WalkerList>();
        RefreshObject(Repository, null, Repository.sceneObject, false, -1);
    }

    private static void RefreshObject(RepositoryBase Repository, SceneProperty parentSP, SceneObject so, boolean so_is_sai, int soIndex) {
        if (parentSP != null) {
            if (so_is_sai) {
                Repository.staticobject2host.put(so, parentSP);
                Repository.staticobject2index.put(so, soIndex);
            } else {
                Repository.customobject2host.put(so, parentSP);
            }
        }
        for (SceneProperty sp : so.propertyList) {
            RefreshProperty(Repository, so, null, sp, so_is_sai);
        }
    }

    private static void RefreshProperty(RepositoryBase Repository, SceneObject parentSO, SceneProperty parentSP, SceneProperty sp,
                                        boolean so_is_sai) {
        if (parentSO != null) {
            if (so_is_sai) {
                Repository.property2staticobject.put(sp, parentSO);
            } else {
                Repository.property2customobject.put(sp, parentSO);
            }
        }
        if (parentSP != null) {
            Repository.attachproperty2host.put(sp, parentSP);
        }
        if (sp.query_attached != null) {
            for (SceneProperty spInner : sp.query_attached) {
                RefreshProperty(Repository, null, sp, spInner, false);
            }
        }
        if (sp.custom_object != null) {
            RefreshObject(Repository, sp, sp.custom_object, false, -1);
        }
        if (sp.static_array != null) {
            for (int soIndex = 0; soIndex < sp.static_array.length; soIndex++) {
                SceneObject SO = sp.static_array[soIndex];
                RefreshObject(Repository, sp, SO, true, soIndex);
            }
        }
    }*/

    /* *//**
     *
     * @param Repository
     * @return
     * @throws Exception
     *//*
    public static List<List<SceneProperty>> computePrepare(BaseStorage baseStorageContainer) throws Exception {
        // 调整顺序
        List<SceneProperty> propertySecs = getPropertySecAll(baseStorageContainer.getBaseObjectSec());
        // 检查语法
        List<JSONException> exceptionList = new CopyOnWriteArrayList<>();

        for (SceneProperty sec : propertySecs) {

            if (sec.getPropertyValueType().equals(BaseDecConstant.STATIC)) {
                JSONObject jsonSql = null;
                try {
                    jsonSql = JSON.parseObject(sec.getQuerySql());
                } catch (Exception e) {
                    JsonException jsonException = new JsonException(RequestPathUtil.getPropertyPath(baseStorageContainer, sec), "json查询语句出现",sec.getQuerySql());
                    exceptionList.add(jsonException);
                }
                if (jsonSql != null) {
                    String QueryType = (String) jsonSql.get("QueryType");
                    if (QueryType != null) {
                        if (QueryType.equals("expression")) {
                            String expression = (String) jsonSql.get("expression");
                            JSONObject CriteriaObject = (JSONObject) jsonSql.get("Criteria");
                            try {
                                List<JsonException> exceptionListInner = ExpressionUtil.buildAndPut(baseStorageContainer, sec, expression, CriteriaObject);
                                exceptionList.addAll(exceptionListInner);
                            } catch (Exception e) {
                                ExceptionItem MyException = new ExceptionItem(RequestPathUtil.getPropertyPath(baseStorageContainer, sec),
                                        "expression format error", expression);
                                exceptionList.add(MyException);
                            }
                        }
                    }
                }
            } else if (sec.propertyValueType.equals("deamon")) {
                JSONObject sql_json = null;
                try {
                    sql_json = JSON.parseObject(sec.query_sql);
                } catch (Exception e) {
                    ExceptionItem MyException = new ExceptionItem(RequestPathUtil.getPropertyPath(Repository, sec), "json format error",
                            sec.query_sql);
                    exceptionList.add(MyException);
                }
                if (sql_json != null) {
                }
            } else if (sec.propertyValueType.equals("static")) {
                if (sec.propertyValueSchema.equals("JSONObject")) {
                } else if (sec.propertyValueSchema.equals("JSONArray")) {
                } else {
                    if (Repository.check_static_value_basic && (sec.static_value == null || sec.static_value.length() == 0)) {
                        ExceptionItem MyException = new ExceptionItem(RequestPathUtil.getPropertyPath(Repository, sec), "static_value error",
                                sec.static_value);
                        exceptionList.add(MyException);
                    }
                }
            }
        }
        if (exceptionList.size() > 0) {
            throw new ExceptionWrapper(exceptionList);
        }
        log.debug("****************");
        for (SceneProperty spInner : propertySecs) {
            // 打印路径
            {
                String path = RequestPathUtil.getPropertyPath(Repository, spInner);
                log.debug("getPropertyBefore:" + path);
                // if (path.equals("基础对象-设备[2]-设备类型-状态统计[0]-数量")) {
                // System.out.println();
                // }
            }
            try {
                List<SceneProperty> beforeList = CheckUtil.getPropertyBefore(Repository, spInner);
                Repository.beforeDic.put(spInner, beforeList);
                for (SceneProperty spInner2 : beforeList) {
                    log.debug(RequestPathUtil.getPropertyPath(Repository, spInner2));
                }
            } catch (ExceptionItem e) {
                exceptionList.add(e);
            } catch (ExceptionWrapper e) {
                exceptionList.addAll(e.itemList);
            } catch (Exception e) {
                log.error(e.getMessage(), e);
                exceptionList.add(new ExceptionItem(RequestPathUtil.getPropertyPath(Repository, spInner), e.getMessage(), null));
            }
        }
        if (exceptionList.size() > 0) {
            throw new ExceptionWrapper(exceptionList);
        }

        Map<SceneProperty, Boolean> processedDic = new ConcurrentHashMap<SceneProperty, Boolean>();
        List<List<SceneProperty>> spListList = new CopyOnWriteArrayList<List<SceneProperty>>();
        while (true) {
            int count_curr = 0;
            List<SceneProperty> spInnerList = new CopyOnWriteArrayList<SceneProperty>();
            for (SceneProperty spInner : propertySecs) {
                if (processedDic.containsKey(spInner)) {
                    continue;
                }
                List<SceneProperty> beforeList = Repository.beforeDic.get(spInner);
                boolean all_finish = true;
                for (SceneProperty sp_before : beforeList) {
                    if (!processedDic.containsKey(sp_before)) {
                        all_finish = false;
                        break;
                    }
                }
                if (all_finish) {
                    count_curr++;
                    spInnerList.add(spInner);
                }
            }
            if (count_curr == 0) {
                break;
            }
            spListList.add(spInnerList);
            for (SceneProperty spInner : spInnerList) {
                processedDic.put(spInner, true);
            }
        }
        log.debug("****************************************************************");
        for (List<SceneProperty> spInnerList : spListList) {
            log.debug("********************************");
            for (SceneProperty spInner2 : spInnerList) {
                log.debug(RequestPathUtil.getPropertyPath(Repository, spInner2));
                if (!Repository.property2SDV.containsKey(spInner2)) {
                    Repository.property2SDV.put(spInner2, new CopyOnWriteArrayList<SceneDataValue>());
                }
            }
            log.debug("********************************");
        }
        log.debug("****************************************************************");

        return spListList;
    }*/


    /**
     * 获取下级所有非custom类型的SceneProperty
     *
     * @param baseObjectSec
     * @return
     */
    private static List<SceneProperty> getPropertySecAll(SceneObject baseObjectSec) {
        List<SceneProperty> result = new CopyOnWriteArrayList<>();
        for (SceneProperty sec : baseObjectSec.getPropertyList()) {
            result.addAll(getPropertySecAll(sec));
        }
        return result;
    }


    /**
     * 获取下级所有非custom类型的SceneProperty
     *
     * @param propertySec
     * @return
     */
    private static List<SceneProperty> getPropertySecAll(SceneProperty propertySec) {
        List<SceneProperty> result = new CopyOnWriteArrayList<>();
        switch (propertySec.getPropertyValueType()) {
            //静态类型
            case BaseDecConstant.STATIC:
                result.add(propertySec);
                if (propertySec.getPropertyValueSchema().equals(BaseDecConstant.JSONARRAY)) {
                    if (propertySec.getStatic_array() == null) {
                        propertySec.setStatic_array(new SceneObject[0]);
                    }
                    for (SceneObject baseObjectSec : propertySec.getStatic_array()) {
                        result.addAll(getPropertySecAll(baseObjectSec));
                    }
                    if (propertySec.getQuery_attached() != null) {
                        for (SceneProperty sec : propertySec.getQuery_attached()) {
                            result.addAll(getPropertySecAll(sec));
                        }
                    }
                }
                break;
            //查询类型
            case BaseDecConstant.QUERY:
                result.add(propertySec);
                if (propertySec.getQuery_attached() != null) {
                    for (SceneProperty sec : propertySec.getQuery_attached()) {
                        result.addAll(getPropertySecAll(sec));
                    }
                }
                break;
            //自定义类型
            case BaseDecConstant.CUSTOM:
                if (propertySec.getCustom_object() == null) {
                    propertySec.setCustom_object(new SceneObject());
                }
                result = getPropertySecAll(propertySec.getCustom_object());
                break;
            default:
        }
        return result;
    }
}
