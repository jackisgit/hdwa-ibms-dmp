package com.redxun.dmp.Entity.repository;

import com.alibaba.fastjson.JSONObject;
import com.redxun.dmp.Entity.scene.*;
import com.redxun.dmp.utils.RepositoryDependency;
import com.redxun.dmp.utils.WaitItem;
import com.redxun.dmp.utils.WalkerList;
import lombok.Data;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * @author abao
 * @since 2023/7/25
 */
@Data
public class RepositoryBase {
    public boolean use_thread;
    public boolean enable_factor;

    public boolean check_static_value_basic = false;
    public boolean check_Criteria_useless_item = false;// expression quote trend curve


    /**
     * <p>接口数据--全量接口json</p>
     * <p>数据来源config.json</p>
     */
    public JSONObject sceneJSON = new JSONObject();

    /**
     * <p>接口数据--全量接口对象</p>
     * <p>数据来源config.json</p>
     */
    public SceneObject sceneObject = new SceneObject();

    /**
     * <p>接口数据--属性sdv是否启用</p>
     */
    public boolean property2SDV_enable = true;

    /**
     * <p>接口数据--属性-sdv</p>
     * <p>sp--list-sdv</p>
     * <p>数据来源config.json</p>
     */
    public Map<SceneProperty, CopyOnWriteArrayList<SceneDataValue>> property2SDV = new ConcurrentHashMap<>(16);

    /**
     * <p>接口数据--自定义--上级属性</p>
     * <p>自定义custom_object包含的对象-->上级属性</p>
     * <p>数据来源config.json</p>
     */
    public Map<SceneObject, SceneProperty> customobject2host = new ConcurrentHashMap<>(16);

    /**
     * <p>接口数据--静态--同级属性</p>
     * <p>静态static_array包含的对象-->上级属性</p>
     * <p>数据来源config.json</p>
     */
    public Map<SceneObject, SceneProperty> staticobject2host = new ConcurrentHashMap<>(16);

    /**
     * <p>接口数据--静态--所在下标</p>
     * <p>静态static_array包含的对象-->下标值0开始</p>
     * <p>数据来源config.json</p>
     */
    public Map<SceneObject, Integer> staticobject2index = new ConcurrentHashMap<>(16);

    /**
     * <p>接口数据--static_array下的属性--静态对象列表</p>
     * <p>静态static_array下的单个属性-->同级所有静态对象元素</p>
     * <p>数据来源config.json</p>
     */
    public Map<SceneProperty, SceneObject> property2staticobject = new ConcurrentHashMap<>(16);

    /**
     * <p>接口数据--custom_object下的属性--同级对象列表</p>
     * <p>custom_object下的单个属性-->同级所有元素对象</p>
     * <p>数据来源config.json</p>
     */
    public Map<SceneProperty, SceneObject> property2customobject = new ConcurrentHashMap<>(16);

    /**
     * <p>接口数据--单个附加查询属性--上级属性</p>
     * <p>单个附加查询属性-->上级属性</p>
     * <p>数据来源config.json</p>
     */
    public Map<SceneProperty, SceneProperty> attachproperty2host = new ConcurrentHashMap<>(16);

    /**
     * <p>接口数据--属性--属性列表</p>
     * <p>属性-->属性</p>
     * <p>数据来源config.json</p>
     */
    public Map<SceneProperty, List<SceneProperty>> beforeDic = new ConcurrentHashMap<>(16);


    // TODO: 2023/8/2 无用后期考虑删除 
    public Map<SceneDataValue, List<String>> deamon_sdv2pointList = new ConcurrentHashMap<SceneDataValue, List<String>>();


    public Map<SceneProperty, Map<String, Boolean>> p2varDict = new ConcurrentHashMap<SceneProperty, Map<String, Boolean>>();
    public Map<SceneProperty, Map<String, Boolean>> p2varStringDict = new ConcurrentHashMap<SceneProperty, Map<String, Boolean>>();
    public Map<SceneProperty, WalkerWrapper> p2walker1 = new ConcurrentHashMap<SceneProperty, WalkerWrapper>();
    public Map<SceneProperty, WalkerList> p2walker2 = new ConcurrentHashMap<SceneProperty, WalkerList>();

    // 结果数据
    public SceneDataObject objectData;
    public Map<String, SceneDataValue> base_value = new ConcurrentHashMap<String, SceneDataValue>();


    public RepositoryDependency dependency = new RepositoryDependency();

    public int thread_count;
    public List<RepositoryComputeThread> threadList = new CopyOnWriteArrayList<RepositoryComputeThread>();
    public WaitComputeQueue WaitCompute = new WaitComputeQueue();

    public RepositoryBase(boolean use_thread, boolean enable_factor, int thread_count, long interval_between_compute) {
        this.use_thread = use_thread;
        this.enable_factor = enable_factor;
        this.thread_count = thread_count;
        for (int i = 0; i < this.thread_count; i++) {
            RepositoryComputeThread thread = new RepositoryComputeThread(this, interval_between_compute);
            threadList.add(thread);
        }
    }

    public void threadStart() {
        for (RepositoryComputeThread thread : this.threadList) {
            thread.start();
        }
    }

    public void threadStop() {
        for (RepositoryComputeThread thread : this.threadList) {
            thread.requestStop();
        }
    }

    public ConcurrentHashMap<SceneDataPrimitive, String> sdv2point() {
        return new ConcurrentHashMap<SceneDataPrimitive, String>();
    }

    public ConcurrentHashMap<SceneDataPrimitive, String> sdv2set() {
        return new ConcurrentHashMap<SceneDataPrimitive, String>();
    }

    public SceneDataSet parseSource(JSONObject descSet, String source) {
        return null;
    }

    public int addWaitCompute(SceneDataSet set) {
        int add_count = 0;
        try {
            List<SceneDataValue> sdvAffectList = new CopyOnWriteArrayList<SceneDataValue>();
            JSONObject result = new JSONObject();
            this.dependency.get_after_value_array(set, sdvAffectList, result);
            for (SceneDataValue sdvAffect : sdvAffectList) {
                this.WaitCompute.offer(new WaitItem(sdvAffect, new Date()));
                add_count++;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return add_count;
    }

    public void addWaitCompute(SceneDataSet value_array, String col) {
        if (this.dependency.SetColumn2sdv.containsKey(value_array)) {
            Map<String, Map<SceneDataValue, Boolean>> Column2sdv = this.dependency.SetColumn2sdv.get(value_array);
            if (Column2sdv.containsKey(col)) {
                Map<SceneDataValue, Boolean> afterList = Column2sdv.get(col);
                for (SceneDataValue key : afterList.keySet()) {
                    this.WaitCompute.offer(new WaitItem(key, new Date()));
                }
            }
        }
    }

    public int addWaitCompute(SceneDataValue sdv) {
        int add_count = 0;
        try {
            List<SceneDataValue> sdvAffectList = new CopyOnWriteArrayList<SceneDataValue>();
            this.dependency.get_after(this, sdv, sdvAffectList);
            for (SceneDataValue sdvAffect : sdvAffectList) {
                this.WaitCompute.offer(new WaitItem(sdvAffect, new Date()));
                add_count++;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return add_count;
    }

    public void ComputeOccur(SceneDataValue sdv) {

    }

    public void log_step_count(int step_count) {

    }

    public void log_step_begin(int step, int property_count, int value_count) {

    }

    public void log_step_end(int step, int finish_count) {

    }

    public void log_error(String path, String message) {

    }
}
