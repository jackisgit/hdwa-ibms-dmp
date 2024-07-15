#-------------------------模块与系统的项目配置表：hdwa_ibms_config.w_config_sys_module，执行语句时更换project_id
# 创建临时表
create table hdwa_ibms_config.w_config_sys_module_temp
select *
from hdwa_ibms_config.w_config_sys_module_init;
# 修改id和项目id
update hdwa_ibms_config.w_config_sys_module_temp
set ID_=uuid(),
    PROJECT_ID_='Pj1407020070';
# 删除多余的冷源、热源、给水 根据实际情况删除
# delete from hdwa_ibms_config.w_config_sys_module_temp where SCENE_CODE_ in ('lyxt2','lyxt3','ryxt1','ryxt2','ryxt3','jsxt2');
# delete from hdwa_ibms_config.w_config_sys_module_temp where SCENE_CODE_ in ('lyxt3','ryxt1','ryxt2','ryxt3','jsxt2');
delete
from hdwa_ibms_config.w_config_sys_module_temp
where SCENE_CODE_ in ('lyxt2', 'lyxt3', 'ryxt2', 'ryxt3', 'jsxt2');
# delete from hdwa_ibms_config.w_config_sys_module_temp where SCENE_CODE_ in ('lyxt2','lyxt3','ryxt1','ryxt2','ryxt3');
# delete from hdwa_ibms_config.w_config_sys_module_temp where SCENE_CODE_ in ('lyxt2','lyxt3','ryxt2','ryxt3');
# delete from hdwa_ibms_config.w_config_sys_module_temp where SCENE_CODE_ in ('lyxt3','ryxt2','ryxt3','jsxt2');
# delete from hdwa_ibms_config.w_config_sys_module_temp where SCENE_CODE_ in ('lyxt3','ryxt1','ryxt2','ryxt3');
# delete from hdwa_ibms_config.w_config_sys_module_temp where SCENE_CODE_ in ('lyxt2','lyxt3','ryxt3','jsxt2');
# delete from hdwa_ibms_config.w_config_sys_module_temp where SCENE_CODE_ in ('lyxt2','lyxt3','ryxt3');
# delete from hdwa_ibms_config.w_config_sys_module_temp where SCENE_CODE_ in ('lyxt3','ryxt2','ryxt3');
# delete from hdwa_ibms_config.w_config_sys_module_temp where SCENE_CODE_ in ('lyxt2','lyxt3','ryxt3');
# delete from hdwa_ibms_config.w_config_sys_module_temp where SCENE_CODE_ in ('lyxt3','ryxt3','jsxt2');
# delete from hdwa_ibms_config.w_config_sys_module_temp where SCENE_CODE_ in ('lyxt3','ryxt3');
# 插入到表
insert into hdwa_ibms_config.w_config_sys_module
select *
from hdwa_ibms_config.w_config_sys_module_temp;
# 删除临时表
drop table hdwa_ibms_config.w_config_sys_module_temp;

#-------------------------点位数据表：hdwa_ibms_config.w_config_point，执行语句时更换project_id
# 创建临时表
create table hdwa_ibms_config.w_config_point_temp
select *
from hdwa_ibms_config.w_config_point_init;
# 修改id和项目id
update hdwa_ibms_config.w_config_point_temp
set ID_=uuid(),
    PROJECT_ID_='Pj1407020070';
# 删除多余的冷源、热源、给水 根据实际情况删除
# delete from hdwa_ibms_config.w_config_point_temp where SCENE_CODE_ in ('lyxt2','lyxt3','ryxt1','ryxt2','ryxt3','jsxt2');
# delete from hdwa_ibms_config.w_config_point_temp where SCENE_CODE_ in ('lyxt3','ryxt1','ryxt2','ryxt3','jsxt2');
delete
from hdwa_ibms_config.w_config_point_temp
where SCENE_CODE_ in ('lyxt2', 'lyxt3', 'ryxt2', 'ryxt3', 'jsxt2');
# delete from hdwa_ibms_config.w_config_point_temp where SCENE_CODE_ in ('lyxt2','lyxt3','ryxt1','ryxt2','ryxt3');
# delete from hdwa_ibms_config.w_config_point_temp where SCENE_CODE_ in ('lyxt2','lyxt3','ryxt3','jsxt2');
# delete from hdwa_ibms_config.w_config_point_temp where SCENE_CODE_ in ('lyxt2','lyxt3','ryxt2','ryxt3');
# delete from hdwa_ibms_config.w_config_point_temp where SCENE_CODE_ in ('lyxt3','ryxt2','ryxt3','jsxt2');
# delete from hdwa_ibms_config.w_config_point_temp where SCENE_CODE_ in ('lyxt3','ryxt1','ryxt2','ryxt3');
# delete from hdwa_ibms_config.w_config_point_temp where SCENE_CODE_ in ('lyxt2','lyxt3','ryxt3');
# delete from hdwa_ibms_config.w_config_point_temp where SCENE_CODE_ in ('lyxt3','ryxt2','ryxt3');
# delete from hdwa_ibms_config.w_config_point_temp where SCENE_CODE_ in ('lyxt3','ryxt3','jsxt2');
# delete from hdwa_ibms_config.w_config_point_temp where SCENE_CODE_ in ('lyxt2','lyxt3','ryxt3');
# delete from hdwa_ibms_config.w_config_point_temp where SCENE_CODE_ in ('lyxt3','ryxt3');
# 插入到表
insert into hdwa_ibms_config.w_config_point
select *
from hdwa_ibms_config.w_config_point_temp;
# 删除临时表
drop table hdwa_ibms_config.w_config_point_temp;


#-------------------------字典数据：hdwa_ibms_config.w_config_dictionary，执行语句时更换project_id，（实施过的广场已有数据）
select *
from hdwa_ibms_config.w_config_dictionary
where PROJECT_ID_ = 'Pj1407020070';

delete
from hdwa_ibms_config.w_config_dictionary
where PROJECT_ID_ = 'Pj1407020070';

# 创建临时表
create table hdwa_ibms_config.w_config_dictionary_temp
select *
from hdwa_ibms_config.w_config_dictionary_init;
# 修改id和项目id
update hdwa_ibms_config.w_config_dictionary_temp
set ID_=uuid(),
    PROJECT_ID_='Pj1407020070';
# 插入到表
insert into hdwa_ibms_config.w_config_dictionary
select *
from hdwa_ibms_config.w_config_dictionary_temp;
# 删除临时表
drop table hdwa_ibms_config.w_config_dictionary_temp;

#-------------------------万达项目和慧云项目关联数据：hdwa_ibms_config.w_project_relation，执行语句时更换project_id（实施过的广场插入，新实施的广场需要手动录入）
select *
from hdwa_ibms_config.w_project_relation
where project_id = 'Pj1407020070';
# 插入到表
INSERT INTO hdwa_ibms_config.w_project_relation (project_id, wd_projectid, wd_plazaid, is_push, square_name)
VALUES ('Pj1407020070', '1000704', 'S1087', 1, '银川西夏');
# 查询wd_projectid、wd_plazaid
select *
from hdwa_ibms_monitor.xjwbwot_data
where plazaname like CONCAT('%', '茂名', '%')
group by plazaid;
select *
from hdwa_ibms_monitor.plaza_project
where project_name like '%茂名%';
# 新实施广场需要手动录入
# INSERT INTO hdwa_ibms_config.hdwa_ibms_config.w_project_relation_init (project_id, wd_projectid, wd_plazaid, is_push, square_name,
#                                                       TENANT_ID_, COMPANY_ID_, CREATE_BY_, CREATE_DEP_ID_, UPDATE_BY_,
#                                                       CREATE_TIME_, UPDATE_TIME_)
# VALUES ('Pj1407020070', '1001067', 'S1001', 1, '北京CBD', null, null, null, null, null, '2024-01-01 00:00:01',
#         '2024-01-01 00:00:01');

#-------------------------模式管理标签（实施过的广场有数据）,要删除多余的冷源
select *
from hdwa_ibms_control.w_system_tab
where PROJECT_ID_ = 'Pj1407020070';

# 创建临时表
create table hdwa_ibms_control.w_system_tab_temp
select *
from hdwa_ibms_control.w_system_tab_init;
# 修改id和项目id
update hdwa_ibms_control.w_system_tab_temp
set PROJECT_ID_='Pj1407020070';
# 插入到表
insert into hdwa_ibms_control.w_system_tab
select null,
       GROUP_CODE_,
       PROJECT_ID_,
       TAB_ID_,
       PARENT_TAB_ID_,
       NAME_,
       IS_MANUAL_,
       IS_AUTO_,
       IS_GROUP_,
       TAB_ORDER_,
       CREATE_TIME_,
       UPDATE_TIME_,
       CLASS_CODE_,
       PARENT_ID_,
       TENANT_ID_,
       COMPANY_ID_,
       CREATE_BY_,
       CREATE_DEP_ID_,
       DELETED_,
       UPDATE_BY_
from hdwa_ibms_control.w_system_tab_temp;
# 删除临时表
drop table hdwa_ibms_control.w_system_tab_temp;

#-------------------------模式类型（实施过的广场有数据）,要删除多余的冷源
select *
from hdwa_ibms_control.w_tab_equip_type
where PROJECT_ID_ = 'Pj1407020070';

# 创建临时表
create table w_tab_equip_type_temp
select *
from hdwa_ibms_control.w_tab_equip_type_init;
# 修改id和项目id
update w_tab_equip_type_temp
set PROJECT_ID_='Pj1407020070';
# 插入到表
insert into hdwa_ibms_control.w_tab_equip_type
select null,
       GROUP_CODE_,
       PROJECT_ID_,
       CLASS_CODE_,
       IBMS_SCENE_CODE_,
       IBMS_CLASS_CODE_,
       NAME_,
       TAB_ID_,
       IS_MANUAL_,
       IS_AUTO_,
       IS_GROUP_,
       EQUIP_TYPE_ORDER_,
       CREATE_TIME_,
       UPDATE_TIME_,
       PARENT_ID_,
       TENANT_ID_,
       COMPANY_ID_,
       CREATE_BY_,
       CREATE_DEP_ID_,
       DELETED_,
       UPDATE_BY_
from w_tab_equip_type_temp;
# 删除临时表
drop table w_tab_equip_type_temp;

#-------------------------模式的设备类型自动控制信息点表（实施过的广场有数据）
select *
from hdwa_ibms_control.w_tab_equip_type_info
where PROJECT_ID_ = 'Pj1407020070';
# 创建临时表
create table w_tab_equip_type_info_temp
select *
from hdwa_ibms_control.w_tab_equip_type_info_init;
# 修改id和项目id
update w_tab_equip_type_info_temp
set PROJECT_ID_='Pj1407020070';
# 插入到表
insert into hdwa_ibms_control.w_tab_equip_type_info
select null,
       GROUP_CODE_,
       PROJECT_ID_,
       CLASS_CODE_,
       IBMS_SCENE_CODE_,
       IBMS_CLASS_CODE_,
       INFO_CODE_,
       IS_VIRTUAL_,
       IS_SHOW_,
       CREATE_TIME_,
       UPDATE_TIME_,
       PARENT_ID_,
       TENANT_ID_,
       COMPANY_ID_,
       CREATE_BY_,
       CREATE_DEP_ID_,
       DELETED_,
       UPDATE_BY_
from w_tab_equip_type_info_temp;
# 删除临时表
drop table w_tab_equip_type_info_temp;


#-------------------------添加开闭店自检面板数据：ocssi_panel_ctrl，（实施过的广场有数据）
select *
from hdwa_ibms_control.w_ocssi_panel_ctrl
where PROJECT_ID_ = 'Pj1407020070';
# 创建临时表
create table hdwa_ibms_control.w_ocssi_panel_ctrl_temp
select *
from hdwa_ibms_control.w_ocssi_panel_ctrl_init;
# 修改id和项目id
update hdwa_ibms_control.w_ocssi_panel_ctrl_temp
set ID_=uuid(),
    PROJECT_ID_='Pj1407020070';
# 插入到表
insert into hdwa_ibms_control.w_ocssi_panel_ctrl
select *
from hdwa_ibms_control.w_ocssi_panel_ctrl_temp;
# 删除临时表
drop table hdwa_ibms_control.w_ocssi_panel_ctrl_temp;

#-------------------------添加开闭店自检环境品质配置数据：ocssi_configenvi，（实施过的广场有数据）
select *
from hdwa_ibms_control.w_ocssi_configenvi
where PROJECT_ID_ = 'Pj1407020070';

# 创建临时表
create table hdwa_ibms_control.w_ocssi_configenvi_temp
select *
from hdwa_ibms_control.w_ocssi_configenvi_init;
# 修改id和项目id
update hdwa_ibms_control.w_ocssi_configenvi_temp
set ID_=uuid(),
    PROJECT_ID_='Pj1407020070';
# 插入到表
insert into hdwa_ibms_control.w_ocssi_configenvi
select *
from hdwa_ibms_control.w_ocssi_configenvi_temp;
# 删除临时表
drop table hdwa_ibms_control.w_ocssi_configenvi_temp;

#-------------------------添加工作历主表：work_calendar，执行语句时更换project_id（实施过的广场有数据）
select *
from hdwa_ibms_control.w_work_calendar
where PROJECT_ID_ = 'Pj1407020070';

INSERT INTO hdwa_ibms_control.w_work_calendar (ID_, PROJECT_ID_, CALENDAR_NAME_, CALENDAR_DESC_, CREATE_TIME_,
                                               UPDATE_TIME_, UPDATE_USER_, DEL_FLAG_, GROUP_CODE_, PARENT_ID_,
                                               TENANT_ID_, COMPANY_ID_, CREATE_BY_, CREATE_DEP_ID_, DELETED_,
                                               UPDATE_BY_)
VALUES (uuid(), 'Pj1407020070', '开闭店日历', '开闭店日历', '20240101000000', '20240101000000', '', '0', 'WD', null,
        null, null, null, null, 1, null);

#-------------------------添加工作历主表数据：work_calendar_rule，执行语句时更换project_id，CALENDAR_ID（work_calendar），修改id（实施过的广场有数据）
INSERT INTO hdwa_ibms_control.w_work_calendar_rule (ID_, CALENDAR_ID_, PROJECT_ID_, DICT_TYPE_, DICT_CODE_,
                                                    RULE_DATE_START_, RULE_DATE_END_, RULE_TIME_, CREATE_TIME_,
                                                    UPDATE_TIME_, UPDATE_USER_, DEL_FLAG_, RULE_FLAG_, VALUE_,
                                                    GROUP_CODE_, PARENT_ID_, TENANT_ID_, COMPANY_ID_, CREATE_BY_,
                                                    CREATE_DEP_ID_, DELETED_, UPDATE_BY_)
VALUES (uuid(), (select ID_ from hdwa_ibms_control.w_work_calendar where PROJECT_ID_ = 'Pj1407020070'), 'Pj1407020070',
        'shop', '2-dOfW', '20000101', '20991231', '100000', '20240101000000', '20240101000000', 'zhushunda', '0', '0',
        '["1","2","3","4","7"]', 'WD', null, null, null, null, null, 1, null);
INSERT INTO hdwa_ibms_control.w_work_calendar_rule (ID_, CALENDAR_ID_, PROJECT_ID_, DICT_TYPE_, DICT_CODE_,
                                                    RULE_DATE_START_, RULE_DATE_END_, RULE_TIME_, CREATE_TIME_,
                                                    UPDATE_TIME_, UPDATE_USER_, DEL_FLAG_, RULE_FLAG_, VALUE_,
                                                    GROUP_CODE_, PARENT_ID_, TENANT_ID_, COMPANY_ID_, CREATE_BY_,
                                                    CREATE_DEP_ID_, DELETED_, UPDATE_BY_)
VALUES (uuid(), (select ID_ from hdwa_ibms_control.w_work_calendar where PROJECT_ID_ = 'Pj1407020070'), 'Pj1407020070',
        'shop', '2-dOfW', '20000101', '20991231', '110000', '20240101000000', '20240101000000', 'zhushunda', '0', '0',
        '["5","6"]', 'WD', null, null, null, null, null, 1, null);
INSERT INTO hdwa_ibms_control.w_work_calendar_rule (ID_, CALENDAR_ID_, PROJECT_ID_, DICT_TYPE_, DICT_CODE_,
                                                    RULE_DATE_START_, RULE_DATE_END_, RULE_TIME_, CREATE_TIME_,
                                                    UPDATE_TIME_, UPDATE_USER_, DEL_FLAG_, RULE_FLAG_, VALUE_,
                                                    GROUP_CODE_, PARENT_ID_, TENANT_ID_, COMPANY_ID_, CREATE_BY_,
                                                    CREATE_DEP_ID_, DELETED_, UPDATE_BY_)
VALUES (uuid(), (select ID_ from hdwa_ibms_control.w_work_calendar where PROJECT_ID_ = 'Pj1407020070'), 'Pj1407020070',
        'shop', '3-dOfW', '20000101', '20991231', '220000', '20240101000000', '20240101000000', 'zhushunda', '0', '0',
        '["1","2","3","4","7"]', 'WD', null, null, null, null, null, 1, null);
INSERT INTO hdwa_ibms_control.w_work_calendar_rule (ID_, CALENDAR_ID_, PROJECT_ID_, DICT_TYPE_, DICT_CODE_,
                                                    RULE_DATE_START_, RULE_DATE_END_, RULE_TIME_, CREATE_TIME_,
                                                    UPDATE_TIME_, UPDATE_USER_, DEL_FLAG_, RULE_FLAG_, VALUE_,
                                                    GROUP_CODE_, PARENT_ID_, TENANT_ID_, COMPANY_ID_, CREATE_BY_,
                                                    CREATE_DEP_ID_, DELETED_, UPDATE_BY_)
VALUES (uuid(), (select ID_ from hdwa_ibms_control.w_work_calendar where PROJECT_ID_ = 'Pj1407020070'), 'Pj1407020070',
        'shop', '3-dOfW', '20000101', '20991231', '223500', '20240101000000', '20240101000000', 'zhushunda', '0', '0',
        '["5","6"]', 'WD', null, null, null, null, null, 1, null);
INSERT INTO hdwa_ibms_control.w_work_calendar_rule (ID_, CALENDAR_ID_, PROJECT_ID_, DICT_TYPE_, DICT_CODE_,
                                                    RULE_DATE_START_, RULE_DATE_END_, RULE_TIME_, CREATE_TIME_,
                                                    UPDATE_TIME_, UPDATE_USER_, DEL_FLAG_, RULE_FLAG_, VALUE_,
                                                    GROUP_CODE_, PARENT_ID_, TENANT_ID_, COMPANY_ID_, CREATE_BY_,
                                                    CREATE_DEP_ID_, DELETED_, UPDATE_BY_)
VALUES (uuid(), (select ID_ from hdwa_ibms_control.w_work_calendar where PROJECT_ID_ = 'Pj1407020070'), 'Pj1407020070',
        'shop', '4-dOfW', '20000101', '20991231', '235900', '20240101000000', '20240101000000', 'zhushunda', '0', '0',
        '["1","2","3","4","7"]', 'WD', null, null, null, null, null, 1, null);
INSERT INTO hdwa_ibms_control.w_work_calendar_rule (ID_, CALENDAR_ID_, PROJECT_ID_, DICT_TYPE_, DICT_CODE_,
                                                    RULE_DATE_START_, RULE_DATE_END_, RULE_TIME_, CREATE_TIME_,
                                                    UPDATE_TIME_, UPDATE_USER_, DEL_FLAG_, RULE_FLAG_, VALUE_,
                                                    GROUP_CODE_, PARENT_ID_, TENANT_ID_, COMPANY_ID_, CREATE_BY_,
                                                    CREATE_DEP_ID_, DELETED_, UPDATE_BY_)
VALUES (uuid(), (select ID_ from hdwa_ibms_control.w_work_calendar where PROJECT_ID_ = 'Pj1407020070'), 'Pj1407020070',
        'shop', '4-dOfW', '20000101', '20991231', '235900', '20240101000000', '20240101000000', 'zhushunda', '0', '0',
        '["5","6"]', 'WD', null, null, null, null, null, 1, null);

# 测试中 是否不需要
#-------------------------添加工作历和项目对象表数据：work_calendar_object，执行语句时更换project_id，CALENDAR_ID（work_calendar），OBJECT_ID不知道什么用处（实施过的广场有数据）
# INSERT INTO hdwa_ibms_control.w_work_calendar_object (GROUP_CODE_, CALENDAR_ID_, PROJECT_ID_, OBJECT_ID_, CREATE_TIME_, UPDATE_USER_, PARENT_ID_, TENANT_ID_, COMPANY_ID_, CREATE_BY_, CREATE_DEP_ID_, DELETED_, UPDATE_BY_) VALUES ('WD', (select ID_ from w_work_calendar where PROJECT_ID_='Pj1407020070'), 'Pj1407020070', 'Pj1663314013031', '', 'systemId', null, null, null, null, null, 1, null);

# 缺少的照明场景逻辑编组
# INSERT INTO hdwa_ibms_config.hdwa_ibms_config.w_config_dictionary (ID_, GROUP_CODE_, PROJECT_ID_, DICT_TYPE_, CODE_, PARENT_CODE_, NAME_, SORT_NUM_, OBJECT_DATA_, REMARK_, CREATE_TIME_, UPDATE_TIME_, DELETED_, PARENT_ID_, TENANT_ID_, COMPANY_ID_, CREATE_BY_, CREATE_DEP_ID_, UPDATE_BY_) VALUES (uuid(), 'WD', 'Pj3701030060', 'logicalGrouping', 'ggzm-zhaomingchangjing', 'ggzm', '公共照明场景', 2, '{"type": "class", "objType": "equipment", "classCode": "", "ibmsClassCode": "zhaomingchangjing", "ibmsSceneCode": "ggzm"}', null, '2021-12-07 14:19:16', '2021-12-07 14:19:16', 0, null, null, null, null, null, null);
# INSERT INTO hdwa_ibms_config.hdwa_ibms_config.w_config_dictionary (ID_, GROUP_CODE_, PROJECT_ID_, DICT_TYPE_, CODE_, PARENT_CODE_, NAME_, SORT_NUM_, OBJECT_DATA_, REMARK_, CREATE_TIME_, UPDATE_TIME_, DELETED_, PARENT_ID_, TENANT_ID_, COMPANY_ID_, CREATE_BY_, CREATE_DEP_ID_, UPDATE_BY_) VALUES (uuid(), 'WD', 'Pj3701030060', 'logicalGrouping', 'yjzm-zhaomingchangjing', 'yjzm', '夜景照明场景', 2, '{"type": "class", "objType": "equipment", "classCode": "SELTCC&LightLocate=？", "ibmsClassCode": "zhaomingchangjing", "ibmsSceneCode": "yjzm"}', null, '2021-12-07 14:19:16', '2021-12-07 14:19:16', 0, null, null, null, null, null, null);

# 模式广场
select *
from hdwa_ibms_control.w_group_project_relation
where PROJECT_ID_ = 'Pj1407020070';
INSERT INTO hdwa_ibms_control.w_group_project_relation (ID_, PROJECT_ID_, GROUP_CODE_, REMARK_, PARENT_ID_, TENANT_ID_,
                                                        COMPANY_ID_, CREATE_BY_, CREATE_DEP_ID_, DELETED_, UPDATE_BY_)
VALUES (null, 'Pj1407020070', 'WD', null, null, null, null, null, null, 1, null);


# monitor-逻辑编组 logical_grouping
select *
from hdwa_ibms_monitor.logical_grouping
where project_id in ('Pj1401050070');
select *
from hdwa_ibms_monitor.w_logical_grouping
where project_id_ in ('Pj1401050070');
# 插入
INSERT INTO hdwa_ibms_monitor.w_logical_grouping (logical_grouping_id_, group_code_, project_id_, parent_id_,
                                                  ibms_scene_code_, ibms_class_code_, logical_grouping_name_, remark_,
                                                  first_code_, second_code_, sequence_, obj_num_, create_time_,
                                                  update_time_, valid_, group_extra_, img_path_)
select logical_grouping_id,
       group_code,
       project_id,
       parent_id,
       ibms_scene_code,
       ibms_class_code,
       logical_grouping_name,
       remark,
       first_code,
       second_code,
       sequence,
       obj_num,
       create_time,
       update_time,
       valid,
       group_extra,
       img_path
from hdwa_ibms_monitor.logical_grouping;

# 逻辑编组 w_logical_objectinfo
select *
from hdwa_ibms_monitor.logical_object
where project_id in ('Pj1401050070');
select *
from hdwa_ibms_monitor.w_logical_objectinfo
where project_id_ in ('Pj1401050070');
# 插入
INSERT INTO hdwa_ibms_monitor.w_logical_objectinfo (id_, group_code_, project_id_, logical_grouping_id_, obj_id_,
                                                    obj_type_, obj_name_, create_time_, update_time_, group_extra_,
                                                    valid_, local_id_)
select id,
       group_code,
       project_id,
       logical_grouping_id,
       obj_id,
       obj_type,
       obj_name,
       create_time,
       update_time,
       group_extra,
       valid,
       local_id
from hdwa_ibms_monitor.logical_object;


# 删除数据
delete
from hdwa_ibms_monitor.w_logical_grouping
where project_id_ in ('Pj1401050070');
delete
from hdwa_ibms_monitor.w_logical_objectinfo
where project_id_ in ('Pj1401050070');

# control-模式 w_model
select *
from model
where project_id in ('Pj1401050070');
select *
from w_model
where PROJECT_ID_ in ('Pj1401050070');
# 插入
INSERT INTO w_model (ID_, NAME_, COLOR_, TAB_ID_, CREATE_TIME_, UPDATE_TIME_, PROJECT_ID_, MODEL_ORDER_, VALID_,
                     DATA_VERSION_)
select id,
       name,
       color,
       tab_id,
       create_time,
       update_time,
       project_id,
       model_order,
       valid,
       data_version
from model;

# control-计划
select *
from plan
where project_id in ('Pj1401050070');
select *
from w_plan
where PROJECT_ID_ in ('Pj1401050070');

INSERT INTO w_plan (ID_, NAME_, PROJECT_ID_, MODEL_ID_, EQUIP_TYPE_, IBMS_SCENE_CODE_, IBMS_CLASS_CODE_, PLAN_DESC_,
                    PLAN_EXPLAIN_, CREATE_TIME_, UPDATE_TIME_, PLAN_ORDER_, VALID_)
select id,
       name,
       project_id,
       model_id,
       equip_type,
       ibms_scene_code,
       ibms_class_code,
       plan_desc,
       plan_explain,
       create_time,
       update_time,
       plan_order,
       valid
from plan;


# control-计划详情
select *
from plan_detail
where project_id in ('Pj1401050070');
select *
from w_plan_detail
where PROJECT_ID_ in ('Pj1401050070');

INSERT INTO w_plan_detail (ID_, PLAN_ID_, MODEL_ID_, EQUIP_TYPE_, IBMS_SCENE_CODE_, IBMS_CLASS_CODE_, NAME_, TIME_TYPE_,
                           RELATIVE_TIME_, ABSOLUTE_TIME_, OFFSET_, ACTION_DESC_, POINT_ACTION_, DETAIL_ORDER_,
                           CREATE_TIME_, UPDATE_TIME_, PROJECT_ID_, VALID_, LOGICAL_GROUPING_ID_)
select id,
       plan_id,
       model_id,
       equip_type,
       ibms_scene_code,
       ibms_class_code,
       name,
       time_type,
       relative_time,
       absolute_time,
       offset,
       action_desc,
       point_action,
       detail_order,
       create_time,
       update_time,
       project_id,
       valid,
       logical_grouping_id
from plan_detail;


# control-设备计划
select *
from equip_plan
where project_id in ('Pj1401050070');
select *
from w_equip_plan
where PROJECT_ID_ in ('Pj1401050070');

INSERT INTO w_equip_plan (ID_, PROJECT_ID_, MODEL_ID_, PLAN_ID_, EQUIP_ID_, CREATE_TIME_, UPDATE_TIME_, VALID_)
select id,
       project_id,
       model_id,
       plan_id,
       equip_id,
       create_time,
       update_time,
       valid
from equip_plan;


# control-设备计划详情
select *
from equip_plan_detail
where project_id in ('Pj1401050070');
select *
from w_equip_plan_detail
where PROJECT_ID_ in ('Pj1401050070');

INSERT INTO w_equip_plan_detail (ID_, PROJECT_ID_, MODEL_ID_, EQUIP_ID_, PLAN_DETAIL_ID_, POINT_ACTION_, CREATE_TIME_,
                                 UPDATE_TIME_, VALID_, SECOND_LOGICAL_ID_)
select id,
       project_id,
       model_id,
       equip_id,
       plan_detail_id,
       point_action,
       create_time,
       update_time,
       valid,
       second_logical_id
from equip_plan_detail;

# control-模式日历
select *
from calendar_model
where project_id in ('Pj1401050070');
select *
from w_calendar_model_relation
where PROJECT_ID_ in ('Pj1401050070');

INSERT INTO w_calendar_model_relation (DATE_, PROJECT_ID_, TAB_ID_, MODEL_ID_, CREATE_TIME_, UPDATE_TIME_, VALID_,
                                       MODEL_DATA_VERSION_, MODEL_NAME_, MODEL_COLOR_)
select date,
       project_id,
       tab_id,
       model_id,
       create_time,
       update_time,
       valid,
       model_data_version,
       model_name,
       model_color
from calendar_model;

# monitor-逻辑编组 logical_grouping
select *
from hdwa_ibms_monitor.logical_grouping
where project_id in ('Pj1401050070');
select *
from hdwa_ibms_monitor.w_logical_grouping
where project_id_ in ('Pj1401050070');
# 插入
INSERT INTO hdwa_ibms_monitor.w_logical_grouping (logical_grouping_id_, group_code_, project_id_, parent_id_,
                                                  ibms_scene_code_, ibms_class_code_, logical_grouping_name_, remark_,
                                                  first_code_, second_code_, sequence_, obj_num_, create_time_,
                                                  update_time_, valid_, group_extra_, img_path_)
select logical_grouping_id,
       group_code,
       project_id,
       parent_id,
       ibms_scene_code,
       ibms_class_code,
       logical_grouping_name,
       remark,
       first_code,
       second_code,
       sequence,
       obj_num,
       create_time,
       update_time,
       valid,
       group_extra,
       img_path
from hdwa_ibms_monitor.logical_grouping;

# 逻辑编组 w_logical_objectinfo
select *
from hdwa_ibms_monitor.logical_object
where project_id in ('Pj1401050070');
select *
from hdwa_ibms_monitor.w_logical_objectinfo
where project_id_ in ('Pj1401050070');
# 插入
INSERT INTO hdwa_ibms_monitor.w_logical_objectinfo (id_, group_code_, project_id_, logical_grouping_id_, obj_id_,
                                                    obj_type_, obj_name_, create_time_, update_time_, group_extra_,
                                                    valid_, local_id_)
select id,
       group_code,
       project_id,
       logical_grouping_id,
       obj_id,
       obj_type,
       obj_name,
       create_time,
       update_time,
       group_extra,
       valid,
       local_id
from hdwa_ibms_monitor.logical_object;


# 删除数据
delete
from hdwa_ibms_monitor.w_logical_grouping
where project_id_ in ('Pj1401050070');
delete
from hdwa_ibms_monitor.w_logical_objectinfo
where project_id_ in ('Pj1401050070');

# control-模式 w_model
select *
from model
where project_id in ('Pj1401050070');
select *
from w_model
where PROJECT_ID_ in ('Pj1401050070');
# 插入
INSERT INTO w_model (ID_, NAME_, COLOR_, TAB_ID_, CREATE_TIME_, UPDATE_TIME_, PROJECT_ID_, MODEL_ORDER_, VALID_,
                     DATA_VERSION_)
select id,
       name,
       color,
       tab_id,
       create_time,
       update_time,
       project_id,
       model_order,
       valid,
       data_version
from model;

# control-计划
select *
from plan
where project_id in ('Pj1401050070');
select *
from w_plan
where PROJECT_ID_ in ('Pj1401050070');

INSERT INTO w_plan (ID_, NAME_, PROJECT_ID_, MODEL_ID_, EQUIP_TYPE_, IBMS_SCENE_CODE_, IBMS_CLASS_CODE_, PLAN_DESC_,
                    PLAN_EXPLAIN_, CREATE_TIME_, UPDATE_TIME_, PLAN_ORDER_, VALID_)
select id,
       name,
       project_id,
       model_id,
       equip_type,
       ibms_scene_code,
       ibms_class_code,
       plan_desc,
       plan_explain,
       create_time,
       update_time,
       plan_order,
       valid
from plan;


# control-计划详情
select *
from plan_detail
where project_id in ('Pj1401050070');
select *
from w_plan_detail
where PROJECT_ID_ in ('Pj1401050070');

INSERT INTO w_plan_detail (ID_, PLAN_ID_, MODEL_ID_, EQUIP_TYPE_, IBMS_SCENE_CODE_, IBMS_CLASS_CODE_, NAME_, TIME_TYPE_,
                           RELATIVE_TIME_, ABSOLUTE_TIME_, OFFSET_, ACTION_DESC_, POINT_ACTION_, DETAIL_ORDER_,
                           CREATE_TIME_, UPDATE_TIME_, PROJECT_ID_, VALID_, LOGICAL_GROUPING_ID_)
select id,
       plan_id,
       model_id,
       equip_type,
       ibms_scene_code,
       ibms_class_code,
       name,
       time_type,
       relative_time,
       absolute_time,
       offset,
       action_desc,
       point_action,
       detail_order,
       create_time,
       update_time,
       project_id,
       valid,
       logical_grouping_id
from plan_detail;


# control-设备计划
select *
from equip_plan
where project_id in ('Pj1401050070');
select *
from w_equip_plan
where PROJECT_ID_ in ('Pj1401050070');

INSERT INTO w_equip_plan (ID_, PROJECT_ID_, MODEL_ID_, PLAN_ID_, EQUIP_ID_, CREATE_TIME_, UPDATE_TIME_, VALID_)
select id,
       project_id,
       model_id,
       plan_id,
       equip_id,
       create_time,
       update_time,
       valid
from equip_plan;


# control-设备计划详情
select *
from equip_plan_detail
where project_id in ('Pj1401050070');
select *
from w_equip_plan_detail
where PROJECT_ID_ in ('Pj1401050070');

INSERT INTO w_equip_plan_detail (ID_, PROJECT_ID_, MODEL_ID_, EQUIP_ID_, PLAN_DETAIL_ID_, POINT_ACTION_, CREATE_TIME_,
                                 UPDATE_TIME_, VALID_, SECOND_LOGICAL_ID_)
select id,
       project_id,
       model_id,
       equip_id,
       plan_detail_id,
       point_action,
       create_time,
       update_time,
       valid,
       second_logical_id
from equip_plan_detail;

# control-模式日历
select *
from calendar_model
where project_id in ('Pj1401050070');
select *
from w_calendar_model_relation
where PROJECT_ID_ in ('Pj1401050070');

INSERT INTO w_calendar_model_relation (DATE_, PROJECT_ID_, TAB_ID_, MODEL_ID_, CREATE_TIME_, UPDATE_TIME_, VALID_,
                                       MODEL_DATA_VERSION_, MODEL_NAME_, MODEL_COLOR_)
select date,
       project_id,
       tab_id,
       model_id,
       create_time,
       update_time,
       valid,
       model_data_version,
       model_name,
       model_color
from calendar_model;

