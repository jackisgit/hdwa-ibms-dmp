package com.redxun.dmp.constant;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author abao
 * @since 2023/7/24
 * 动态接口常量类
 */
public class BaseDecConstant {

    /**
     * 验证头属性值
     */
    public static final String AUTHORIZATION = "Authorization";

    /**
     * 测试token
     */
    public static final String TOKEN = "9be2851574aee0e310b093bff0e115188a3d020255fa57866cd0b8ca2eca140b.DS865SDFGVX5GN8GE8RDV2B4XB5D8B5";


    /**
     * 类型编码string
     */
    public static final String CLASS_CODE = "classCode";

    /**
     * MechCtrl string
     */
    public static final String MECH_CTRL = "MechCtrl";

    /**
     * EqCtrl string
     */
    public static final String EQ_CTRL = "EqCtrl";

    /**
     * 所属控制模块对象 string
     */
    public static final String OWNING_CONTROL_MODULE_OBJECT = "owningControlModuleObject";

    /**
     * 所属配电箱对象 string
     */
    public static final String OWNING_POWER_DISTRIBUTION_BOX_OBJECTS = "owningPowerDistributionBoxObjects";


    /**
     * 所属电井对象 string
     */
    public static final String OWNING_ELECTRIC_WELL_OBJECT = "owningElectricWellObject";


    /**
     * 属性不存在 string
     */
    public static final String ATTRIBUTE_NOT_PRESENT = "：属性不存在";

    /**
     * 参数不能为空 string
     */
    public static final String THE_PARAMETER_CANNOT_BE_NULL = "：参数不能为空";

    /**
     * 参数不能为空jsonObject string
     */
    public static final String THE_PARAMETER_CANNOT_BE_AN_EMPTY_JSON_OBJECT = "：参数不能为空jsonObject";


    /**
     * EqNormal string
     */
    public static final String EQ_NORMAL = "EqNormal";

    /**
     * Eq2Sp string
     */
    public static final String EQ_SP = "Eq2Sp";


    /**
     * MechPower string
     */
    public static final String MECH_POWER = "MechPower";


    /**
     * localId string
     */
    public static final String LOCAL_ID = "localId";

    /**
     * localName string
     */
    public static final String LOCAL_NAME = "localName";

    /**
     * wdCode string
     */
    public static final String WD_CODE = "wdCode";

    /**
     * grouping string
     */
    public static final String GROUPING = "grouping";

    /**
     * wD_huiyunbendibianma string
     */
    public static final String WD_HUIYUNBENDIBIANMA = "wD_huiyunbendibianma";


    /**
     * wD_huiyunbendimingcheng string
     */
    public static final String WD_HUIYUNBENDIMINGCHENG = "wD_huiyunbendimingcheng";


    /**
     * 图类型编码string
     */
    public static final String GRAPH_CODE = "graphCode";

    /**
     * 关系编码string
     */
    public static final String REL_CODE = "relCode";

    /**
     * 类型编码string
     */
    public static final String CODE = "code";


    /**
     * 对象类型string
     */
    public static final String OBJ_TYPE = "objType";

    /**
     * floor
     */
    public static final String FLOOR = "floor";


    /**
     * building
     */
    public static final String BUILDING = "building";

    /**
     * project
     */
    public static final String PROJECT = "project";


    /**
     * system
     */
    public static final String SYSTEM = "system";

    /**
     * floorId
     */
    public static final String FLOOR_ID = "floorId";


    /**
     * SN
     */
    public static final String SN = "SN";


    /**
     * 名称string
     */
    public static final String NAME = "name";


    /**
     * 有效状态 string
     */
    public static final String VALID = "valid";

    public static final String STATUS = "status";


    /**
     * 返回值数据string
     */
    public static final String DATA = "data";


    /**
     * dataSource
     */
    public static final String DATA_SOURCE = "dataSource";


    /**
     * 测试 查询类型定义接口
     */
    public static final String LOAD_CLASS_URL = "http://10.199.87.73:9930/rwd/def/class?";


    /**
     * 测试 查询点位定义接口
     */
    public static final String LOAD_POINT_URL = "http://10.199.87.73:9930/rwd/def/funcid?";

    /**
     * 测试 查询对象数据接口
     */
    public static final String LOAD_OBJECT_URL = "http://10.199.87.73:9930/rwd/instance/object/query?";


    /**
     * 测试 查询关系数据接口
     */
    public static final String LOAD_RELATION_URL = "http://10.199.87.73:9930/rwd/instance/relation/query?";

    /**
     * 基础String
     */
    public static final String BASE = "基础";

    /**
     * GeneralZone
     */
    public static final String GENERAL_ZONE = "GeneralZone";

    /**
     * PowerSupplyZone
     */
    public static final String POWER_SUPPLY_ZONE = "PowerSupplyZone";

    /**
     * SecurityZone
     */
    public static final String SECURITY_ZONE = "SecurityZone";

    /**
     * isSpecial
     */
    public static final String IS_SPECIAL = "isSpecial";


    /**
     * CBD接口路径 String
     */
    public static final String CBD_API_JSON = "BJCBD_API";

    /**
     * CBD项目id String
     */
    public static final String CBD_PROJECT_ID = "Pj1101050001";

    /**
     * 增城项目id String
     */
    public static final String ZNEG_CHENG_PROJECT_ID = "Pj4401830001";

    /**
     * 浦西项目id String
     */
    public static final String PU_XI_PROJECT_ID = "Pj3505030030";

    /**
     * 增城接口路径 String
     */
    public static final String ZENG_CHENG_API_JSON = "GZZC_API";

    /**
     * 浦西接口路径 String
     */
    public static final String PU_XI_API_JSON = "QZPX_API";

    /**
     * 其它接口路径 String
     */
    public static final String BASE_API_JSON = "BASE_API";

    /**
     * 接口json路径 String
     */
    public static final String JSON_PATH = "config/";


    /**
     * 产品模块String
     */
    public static final String PRODUCT_MODULE = "产品模块";


    /**
     * 关系信息 String
     */
    public static final String INFO_REPLACE = "info_replace";


    /**
     * 管理对象String
     */
    public static final String MANAGED_OBJECT = "管理对象";

    /**
     * 字典编码 String
     */
    public static final String DICTIONARY_ENCODING = "字典编码";

    /**
     * idString
     */
    public static final String ID = "id";

    /**
     * ids String
     */
    public static final String IDS = "ids";

    /**
     * buildingId String
     */
    public static final String BUILDING_ID = "buildingId";

    /**
     * aliasName String
     */
    public static final String ALIAS_NAME = "aliasName";
    /**
     * ibms String
     */
    public static final String IBMS = "ibms";
    /**
     * ibmsSceneCode String
     */
    public static final String IBMS_SCENE_CODE = "ibmsSceneCode";
    /**
     * ibmsClassCode String
     */
    public static final String IBMS_CLASS_CODE = "ibmsClassCode";
    /**
     * -id string
     */
    public static final String ID2 = "-id";


    /**
     * firstTag String
     */
    public static final String FIRST_TAG = "firstTag";

    /**
     * 类型string
     */
    public static final String TYPE = "type";


    /**
     * typeName string
     */
    public static final String TYPE_NAME = "typeName";

    /**
     * from string
     */
    public static final String FROM = "from";


    /**
     * to string
     */
    public static final String TO = "to";


    /**
     * 主对象 string
     */
    public static final String OBJ_FROM = "objFrom";


    /**
     * 从对象 string
     */
    public static final String OBJ_TO = "objTo";


    /**
     * secondTag String
     */
    public static final String SECOND_TAG = "secondTag";

    /**
     * 运行参数 String
     */
    public static final String RUN_PARAM = "运行参数";


    /**
     * 事件记录 String
     */
    public static final String EVENT_RECORD = "事件记录";

    /**
     * 报警消息 String
     */
    public static final String ALARM_MES = "报警消息";


    /**
     * 设定参数 String
     */
    public static final String SET_PARAM = "设定参数";

    /**
     * 设定反馈值 String
     */
    public static final String SET_FEEDBACK_VALUE = "设定反馈值";

    /**
     * 清单String
     */
    public static final String DETAILED_LIST = "清单";

    /**
     * 逻辑运算符String
     */
    public static final String LOGIC_OPERATOR = "LogicOperator";


    /**
     * and String
     */
    public static final String AND = "and";

    /**
     * 标准首字母大写 String
     */
    public static final String CRITERIA = "Criteria";

    /**
     * condition String
     */
    public static final String CONDITION = "condition";
    /**
     * criteria String
     */
    public static final String CRITERIA_2 = "criteria";

    /**
     * 标准复数 String
     */
    public static final String CRITERIAS = "Criterias";

    /**
     * 静态的 String
     */
    public static final String STATIC = "static";

    /**
     * JSONArray String
     */
    public static final String JSONARRAY = "JSONArray";

    /**
     * JSONObject String
     */
    public static final String JSONOBJECT = "JSONObject";

    /**
     * QUERY String
     */
    public static final String QUERY = "query";

    /**
     * DEAMON String
     */
    public static final String DEAMON = "deamon";

    /**
     * 自定义 String
     */
    public static final String CUSTOM = "custom";

    /**
     * 手自动点位 String
     */
    public static final String MANUAL_AUTO_SET = "manualAutoSet";

    /**
     * one String
     */
    public static final String ONE = "one";

    /**
     * QueryType String
     */
    public static final String QUERY_TYPE = "QueryType";

    /**
     * select String
     */
    public static final String SELECT = "select";
    /**
     * expression String
     */
    public static final String EXPRESSION = "expression";
    /**
     * trend String
     */
    public static final String TREND = "trend";

    /**
     * curve String
     */
    public static final String CURVE = "curve";
    /**
     * ref String
     */
    public static final String REF = "ref";

    /**
     * int String
     */
    public static final String INT = "int";
    /**
     * double String
     */
    public static final String DOUBLE = "double";


    /**
     * rwd String
     */
    public static final String RWD = "rwd";

    /**
     * WD String
     */
    public static final String WD = "WD";

    /**
     * class String
     */
    public static final String CLASS = "class";

    /**
     * dmp_lock String
     */
    public static final String DMP_LOCK = "dmp_lock";


    /**
     * object String
     */
    public static final String OBJECT = "object";


    /**
     * equipment String
     */
    public static final String EQUIPMENT = "equipment";


    /**
     * sort String
     */
    public static final String sort = "sort";

    /**
     * space String
     */
    public static final String SPACE = "space";


    /**
     * 所在空间-id String
     */
    public static final String LOCATION_SPACE_ID = "所在空间-id";

    /**
     * info String
     */
    public static final String INFO = "info";


    /**
     * relation String
     */
    public static final String RELATION = "relation";


    /**
     * groupCode String
     */
    public static final String GROUP_CODE = "groupCode";

    /**
     * projectId String
     */
    public static final String PROJECT_ID = "projectId";

    /**
     * parentId String
     */
    public static final String PARENT_ID = "parentId";


    /**
     * readLevel String
     */
    public static final String READ_LEVEL = "readLevel";


    /**
     * result String
     */
    public static final String RESULT = "result";


    /**
     * count String
     */
    public static final String COUNT = "count";

    /**
     * config String
     */
    public static final String CONFIG = "config";

    /**
     * Source String
     */
    public static final String SOURCE = "Source";


    /**
     * Target String
     */
    public static final String TARGET = "Target";


    /**
     * success String
     */
    public static final String SUCCESS = "success";


    /**
     * onlyCount String
     */
    public static final String ONLY_COUNT = "onlyCount";

    /**
     * 添加的对象的关系属性数据
     */
    public static final List<String> ADD_ATTRIBUTE = new ArrayList<>();

    /**
     * 大类型定义
     */
    public static final JSONArray TYPE_DEF = new JSONArray();

    /**
     * 缺少的大类点位
     */
    public static final Map<String, JSONArray> POINT_DEF = new HashMap<>(16);

    /**
     * 公共照明回路classCode集合
     */
    public static final List<String> PUBLIC_LIGHTING_TYPE = new ArrayList<>();

    /**
     * 夜景照明回路classCode集合
     */
    public static final List<String> NOCTURNE_LIGHTING_TYPE = new ArrayList<>();

    static {
        ADD_ATTRIBUTE.add("Eq2Sp");
        ADD_ATTRIBUTE.add("Sy2Eq");
        ADD_ATTRIBUTE.add("Eq2Fl");
        ADD_ATTRIBUTE.add("Eq2Bd");
        ADD_ATTRIBUTE.add("Bd2Fl");
        ADD_ATTRIBUTE.add("Fl2Sp");
        ADD_ATTRIBUTE.add("Eq2Ca");
        ADD_ATTRIBUTE.add("Sp2Ca");
        ADD_ATTRIBUTE.add("Sy2Ca");
        ADD_ATTRIBUTE.add("Sws2Swp");

        PUBLIC_LIGHTING_TYPE.add("PSPLLP");
        PUBLIC_LIGHTING_TYPE.add("PKPLLP");
        PUBLIC_LIGHTING_TYPE.add("GSPLLP");

        NOCTURNE_LIGHTING_TYPE.add("BDNTLP");
        NOCTURNE_LIGHTING_TYPE.add("LSNTLP");
        NOCTURNE_LIGHTING_TYPE.add("SPNTLP");
    }

    static {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("classCode", "building");
        jsonObject.put("name", "建筑");
        jsonObject.put("type", "building");
        TYPE_DEF.add(jsonObject);

        jsonObject = new JSONObject();
        jsonObject.put("classCode", "project");
        jsonObject.put("name", "项目");
        jsonObject.put("type", "project");
        TYPE_DEF.add(jsonObject);

        jsonObject = new JSONObject();
        jsonObject.put("classCode", "floor");
        jsonObject.put("name", "楼层");
        jsonObject.put("type", "floor");
        TYPE_DEF.add(jsonObject);

        jsonObject = new JSONObject();
        jsonObject.put("classCode", "system");
        jsonObject.put("name", "系统");
        jsonObject.put("type", "system");
        TYPE_DEF.add(jsonObject);

        jsonObject = new JSONObject();
        jsonObject.put("classCode", "space");
        jsonObject.put("name", "空间");
        jsonObject.put("type", "space");
        TYPE_DEF.add(jsonObject);

        jsonObject = new JSONObject();
        jsonObject.put("classCode", "SecurityZone");
        jsonObject.put("name", "安防分区");
        jsonObject.put("type", "space");
        TYPE_DEF.add(jsonObject);


        jsonObject = new JSONObject();
        jsonObject.put("classCode", "PowerSupplyZone");
        jsonObject.put("name", "供电分区");
        jsonObject.put("type", "space");
        TYPE_DEF.add(jsonObject);


        jsonObject = new JSONObject();
        jsonObject.put("classCode", "GeneralZone");
        jsonObject.put("name", "功能空间");
        jsonObject.put("type", "space");
        TYPE_DEF.add(jsonObject);

        jsonObject = new JSONObject();
        jsonObject.put("classCode", "equipment");
        jsonObject.put("name", "设备");
        jsonObject.put("type", "equipment");
        TYPE_DEF.add(jsonObject);

    }

    static {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("classCode", "project");
        jsonObject.put("code", "localId");
        jsonObject.put("name", "本地编码");
        jsonObject.put("dataType", "STRING");
        jsonObject.put("typeName", "静态参数");
        JSONArray jsonArray = new JSONArray();
        jsonArray.add(jsonObject);
        POINT_DEF.put("project", jsonArray);

        jsonObject = new JSONObject();
        jsonObject.put("classCode", "space");
        jsonObject.put("code", "localId");
        jsonObject.put("name", "本地编码");
        jsonObject.put("dataType", "STRING");
        jsonObject.put("typeName", "静态参数");
        jsonArray = new JSONArray();
        jsonArray.add(jsonObject);
        POINT_DEF.put("space", jsonArray);

        jsonObject = new JSONObject();
        jsonObject.put("classCode", "floor");
        jsonObject.put("code", "localId");
        jsonObject.put("name", "本地编码");
        jsonObject.put("dataType", "STRING");
        jsonObject.put("typeName", "静态参数");
        jsonArray = new JSONArray();
        jsonArray.add(jsonObject);
        POINT_DEF.put("floor", jsonArray);

        jsonObject = new JSONObject();
        jsonObject.put("classCode", "building");
        jsonObject.put("code", "localId");
        jsonObject.put("name", "本地编码");
        jsonObject.put("dataType", "STRING");
        jsonObject.put("typeName", "静态参数");
        jsonArray = new JSONArray();
        jsonArray.add(jsonObject);
        POINT_DEF.put("building", jsonArray);

        jsonObject = new JSONObject();
        jsonObject.put("classCode", "system");
        jsonObject.put("code", "localId");
        jsonObject.put("name", "本地编码");
        jsonObject.put("dataType", "STRING");
        jsonObject.put("typeName", "静态参数");
        jsonArray = new JSONArray();
        jsonArray.add(jsonObject);
        POINT_DEF.put("system", jsonArray);
    }
}
