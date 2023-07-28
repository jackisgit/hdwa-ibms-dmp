package com.redxun.dmp.clinet;

/**
 * @author abao
 * @since 2023/7/18
 * 测试使用的云端服务接口
 */
public class TestRwdApi {

    /**
     * 验证头属性值
     */
    public static final String AUTHORIZATION = "Authorization";

    /**
     * 测试token
     */
    public static final String TOKEN = "9be2851574aee0e310b093bff0e115188a3d020255fa57866cd0b8ca2eca140b.DS865SDFGVX5GN8GE8RDV2B4XB5D8B5";


    /**
     * 测试请求参数
     */
    public static final String CRITERIA = "criteria";


    /**
     * 类型编码string
     */
    public static final String CLASS_CODE = "classCode";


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
     * 名称string
     */
    public static final String NAME = "name";


    /**
     * 有效状态 string
     */
    public static final String VALID = "valid";



    /**
     * 返回值数据string
     */
    public static final String DATA = "data";


    /**
     * 测试 查询类型定义接口
     */
    public static final String LOAD_CLASS_URL = "http://10.199.87.73:9930/rwd/def/class?projectId=Pj3413020010&groupCode=WD";


    /**
     * 测试 查询点位定义接口
     */
    public static final String LOAD_POINT_URL = "http://10.199.87.73:9930/rwd/def/funcid?projectId=Pj3413020010&groupCode=WD";

    /**
     * 测试 查询对象数据接口
     */
    public static final String LOAD_OBJECT_URL = "http://10.199.87.73:9930/rwd/instance/object/query?projectId=Pj3413020010&groupCode=WD";


    /**
     * 测试 查询关系数据接口
     */
    public static final String LOAD_RELATION_URL = "http://10.199.87.73:9930/rwd/instance/relation/query?projectId=Pj3413020010&groupCode=WD";
}
