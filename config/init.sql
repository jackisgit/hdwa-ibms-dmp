#--------------------环境品质
#--------环境品质设备类型
#温度探测器
select *
from rwd_def_class_wd
where code = 'OTSETP';
#湿度度探测器
select *
from rwd_def_class_wd
where code = 'OTSERH';
#照度探测器
select *
from rwd_def_class_wd
where code = 'OTSEIL';
#CO探测器
select *
from rwd_def_class_wd
where code = 'OTSECT'
  and alias_code = 'COS';
#CO2探测器
select *
from rwd_def_class_wd
where code = 'OTSECT'
  and alias_code = 'CO2S';

select *
from rwd_def_funcid_wd
where id = '8968250040c841ea9cca9d32fa1c7fc3';
select *
from rwd_def_funcid_wd
where class_code = 'floor'
select *
from rwd_def_funcid_wd
where class_code = 'space'

select *
from rwd_def_funcid_wd
where code like '%FlowRegime%'


select *
from rwd_def_funcid_wd
where code in ('runMode');

select *
from rwd_def_funcid_wd
where id = '7f152e6a53e54a9885862d01522af269';


#--------环境品质设备
#温度探测器
select *
from rwd_object_wd_pj1663314013031
where class_code = 'OTSETP';
#湿度探测器
select *
from rwd_object_wd_pj1663314013031
where class_code = 'OTSERH';

#--------强电井
select *
from rwd_object_wd_pj1663314013031
where class_code = 'GeneralZone';
#--------照明控制模块
select *
from rwd_object_wd_pj1663314013031
where class_code = 'SELTCU';
#--------照明回路
select *
from rwd_object_wd_pj1663314013031
where class_code = 'SELTCC';

#--------------------关系
#--------设备-设备 EqCtrl 根据回路查询模块
select obj_from
from rwd_relation_wd_pj1101050001
where rel_code = 'EqCtrl'
  and obj_to = 'Eq1101050001053c573cfbb34cebac9502fc5a263231';
select obj_from
from rwd_relation_wd_pj1663314013031
where rel_code = 'EqCtrl'
  and obj_to = 'Eq1663314013031d0303457a94248fda091d6816f7cd048';
#--------模块绑定的所有回路
select obj_from
from rwd_relation_wd_pj1663314013031
where rel_code = 'EqCtrl'
  and obj_from = 'Sp1663314013031c1af6c64ad0d4359a35c4b259d9ae672';

#--------设备-设备 EqNormal 根据模块查询配电箱
select obj_from
from rwd_relation_wd_pj1663314013031
where rel_code = 'EqNormal'
  and obj_to = 'Eq166331401303171c00c3a806f45c88a241ea74164e316';

#--------配电箱绑定的所有模块
select *
from rwd_relation_wd_pj1663314013031
where rel_code = 'EqNormal'
  and obj_from = 'Eq1663314013031437872b7b5cc4b3197e5d3c0133fea37';
select *
from rwd_relation_wd_pj1663314013031
where obj_from = 'Eq166331401303177115c0bef1a488f8e4529deeb51d400'
#--------设备所在空间 Eq2Sp 根据配电箱查询电井
select obj_to
from rwd_relation_wd_pj1101050001
where rel_code = 'Eq2Sp'
  and obj_from = 'Eq11010500011715a1171daf4caeaf8ddf32dc8cf473';
select obj_to
from rwd_relation_wd_pj1663314013031
where rel_code = 'Eq2Sp'
  and obj_from = 'Eq1663314013031437872b7b5cc4b3197e5d3c0133fea37';

#--------电井下的所有的配电箱
select obj_to
from rwd_relation_wd_pj1663314013031
where rel_code = 'Eq2Sp'
  and obj_to = 'Sp1663314013031c1af6c64ad0d4359a35c4b259d9ae672';


#--------------------开闭店时间

#当日开店时间
select *
from work_calendar_date
where WORK_DATE = '20230319'
  and PROJECT_ID = 'Pj1101050001';
#INSERT INTO `work_calendar_date` (`ID`, `RULE_ID`, `CALENDAR_ID`, `PROJECT_ID`, `CALENDAR_NAME`, `CALENDAR_DESC`, `DICT_TYPE`, `DICT_CODE`, `WORK_DATE_START`, `WORK_DATE_END`, `WORK_DATE`, `WORK_TIME`, `CREATE_TIME`, `UPDATE_TIME`, `UPDATE_USER`, `CUSTOM_FLAG`, `GROUP_CODE`) VALUES ('WD158168388920195484', 'WR1571357807240232961','WC1571357806661419010', 'Pj1101050001', '开闭店日历', '开闭店日历', 'shop', '2', '20000101', '20991231', '20221023', '100000', '20221017003000', '20221017003000', 'huangning18', '0', 'WD');
#INSERT INTO `work_calendar_date` (`ID`, `RULE_ID`, `CALENDAR_ID`, `PROJECT_ID`, `CALENDAR_NAME`, `CALENDAR_DESC`, `DICT_TYPE`, `DICT_CODE`, `WORK_DATE_START`, `WORK_DATE_END`, `WORK_DATE`, `WORK_TIME`, `CREATE_TIME`, `UPDATE_TIME`, `UPDATE_USER`, `CUSTOM_FLAG`, `GROUP_CODE`) VALUES ('WD1581683889210343424', 'WR1571357807269593089', 'WC1571357806661419010', 'Pj1101050001', '开闭店日历', '开闭店日历', 'shop', '3', '20000101', '20991231', '20221023', '220000', '20221017003000', '20221017003000', 'huangning18', '0', 'WD');
#INSERT INTO `work_calendar_date` (`ID`, `RULE_ID`, `CALENDAR_ID`, `PROJECT_ID`, `CALENDAR_NAME`, `CALENDAR_DESC`, `DICT_TYPE`, `DICT_CODE`, `WORK_DATE_START`, `WORK_DATE_END`, `WORK_DATE`, `WORK_TIME`, `CREATE_TIME`, `UPDATE_TIME`, `UPDATE_USER`, `CUSTOM_FLAG`, `GROUP_CODE`) VALUES ('WD1581683889218732034', 'WR1571357807277981697', 'WC1571357806661419010', 'Pj1101050001', '开闭店日历', '开闭店日历', 'shop', '4', '20000101', '20991231', '20221023', '235900', '20221017003000', '20221017003000', 'huangning18', '0', 'WD');

select *
from work_calendar_dict;
select *
from work_calendar_label;
select *
from work_calendar_object;
select *
from work_calendar_rule
where PROJECT_ID = 'Pj1663314013031';
select *
from work_calendar;

UPDATE work_calendar_date
SET group_code='WD',
    calendar_id='WC1385080029011980281',
    project_id='Pj3101150010',
    calendar_name='临港万达的工作历',
    calendar_desc='临港万达的工作历',
    dict_type='shop',
    dict_code='4',
    work_date='20221208',
    work_time='235900',
    update_user='huangning18',
    custom_flag='1'
WHERE id = 'WD1600027962848083970';


#--------------------报警
#报警记录
select *
from alarm_record
where project_id = '';
#--------报警广场配置-kafka消费数据条件
SELECT *
FROM group_project_rel;

#--------报警定义
select *
from alarm_config
where PROJECT_ID = 'Pj3101150010';
select *
from alarm_item
where PROJECT_ID = 'Pj3101150010';
select *
from alarm_item
where PROJECT_ID = 'Pj1101050001';
select *
from alarm_item
where id = '1509262414355517441';
select *
from alarm_advice_trigger;
select *
from alarm_category;
select *
from alarm_category_project;
select *
from alarm_status;
select *
from alarm_isolation;
select *
from config_module_sys;
#--------报警转工单
select *
from alarm_order;
select *
from alarm_target;
select *
from config_obj_infopoint;
select *
from alarm_record
where PROJECT_ID = 'Pj1101050001';
select *
from alarm_record
where id = '1592768657312825346';
select *
from alarm_item
where id = '1592017175080714242';
select *
from operation_log
order by log_id desc;

select *
from rwd_object_wd_pj3101150010
where id like 'Sy%';


#--------------------报警转工单
select *
from worker_order_config
where PROJECT_ID = 'Pj3101150010';


#--------------------设备点位
select *
FROM rwd_def_funcid_wd
where class_code = 'ACATAH'
  and name like '%回风温度设定%';

#冷源
select *
from rwd_def_funcid_wd
where (alias_name in ('冷却水供水总管压力') or name in ('冷却水供水总管压力'))
  and class_code = 'ACCC';
update rwd_def_funcid_wd
set unit='Kpa'
where (alias_name in ('冷却水供水总管压力') or name in ('冷却水供水总管压力'))
  and class_code = 'ACCC';

#修改单位
select *
from rwd_def_funcid_wd
where (alias_name in ('水泵进口压力', '水泵出口压力') or name in ('水泵进口压力', '水泵出口压力'))
  and class_code = 'ACCCCP';
# update rwd_def_funcid_wd set unit='Kpa' where  (alias_name in ('水泵进口压力','水泵出口压力') or name in  ('水泵进口压力','水泵出口压力') ) and class_code='ACCCCP';

select *
from rwd_def_funcid_wd
where code = 'equipSwitchSet'
   or alias_code = 'equipSwitchSet';

#设置点位全局
select *
from rwd_def_funcid_wd
where (alias_name in ('慧云手自动') or name in ('慧云手自动'))
  and class_code = 'equipment';
# update rwd_def_funcid_wd set name='手自动状态',alias_name='手自动状态' where  (alias_name in ('慧云手自动') or name in  ('慧云手自动') ) and class_code='equipment';

#通用点位全局
select *
from rwd_def_funcid_wd
where code = 'manualAutoStatus'
  and class_code = 'equipment';
select *
from rwd_def_funcid_wd
where code = 'localRemoteStatus'
  and class_code = 'equipment';

#--------------------开闭店自检
#环境品质配置
select *
from ocssi_configenvi;
#设备在离线配置
select *
from ocssi_configequonline_status;
select *
from ocssi_configequonline_status_detail;
#计划设备开关
select *
from ocssi_configequplan;
#重点监控
select *
from ocssi_configfocus_monitor;
#面板
select *
from ocssi_panel_layout;
select *
from ocssi_panel_type;
select *
from ocssi_panel_ctrl;


#--------------------工作台代办事项
SELECT *
FROM todo_list;

do
#--------------------调度
select *
from xxl_job_qrtz_trigger_info;
select *
from xxl_job_qrtz_trigger_log;
select *
from xxl_job_qrtz_cron_triggers;

#--------------------模式
select *
from control_tab
where project_id = 'Pj1663314013031'
  and name = '冷源';
select *
from model
where project_id = 'Pj1663314013031'
  and tab_id = 5;
select *
from calendar_model
where project_id = 'Pj1663314013031'
  and tab_id = 5
  and date = '20221026';


#--------------------设备类型

select *
from rwd_def_class_wd;


#--------------------逻辑编组
select *
from logical_grouping
where project_id = 'Pj1663314013031'
  and logical_grouping_id = '1571705883935588353';
select *
from logical_object
where project_id = 'Pj1663314013031';

#--------公共照明一级逻辑编组
SELECT *
FROM logical_grouping
where ibms_Class_Code = 'zhaominghuilu'
  and ibms_Scene_Code = 'ggzm'
  and parent_Id = '0'
  and valid = 1
  and project_Id = 'Pj4403070003';

#--------公共照明二级逻辑编组
SELECT *
FROM logical_grouping
where ibms_Class_Code = 'zhaominghuilu'
  and ibms_Scene_Code = 'ggzm'
  and parent_Id = '1441036263062122498'
  and project_Id = 'Pj4403070003';

SELECT *
FROM logical_grouping
where ibms_Class_Code = 'zhaominghuilu'
  and ibms_Scene_Code = 'ggzm'
  and project_Id = 'Pj1663314013031';
SELECT *
FROM logical_grouping
where ibms_Class_Code = 'zhaominghuilu'
  and ibms_Scene_Code = 'ggzm'
  and project_Id = 'Pj1663314013031';

SELECT *
FROM logical_grouping
where logical_grouping_id = '1600051514322251777';

#--------逻辑编组下的对象
select *
from logical_object
where logical_grouping_id = '1572179117718061058';

select *
from logical_object
where logical_grouping_id = '1572179117718061058';


#--------------------模块与系统的项目配置表
select *
from config_module_sys;

#--------------------项目交付信息点版本维护表
select *
from config_project_version;

#--------------------计划详情
SELECT *
from plan_detail
where logical_grouping_id = '1441036285161910274'
  and name = '营业前准备';

#--------------------自动计划所用到的控制点位
select *
from control_tab_equip_type_info;

#--------------------日志
select *
from operation_log;

#--------------------用户表
select *
from org_user_lya
where id_number = 'hejunbao';
#--------------------用户角色关联表
select *
from zkt_user_role
where employee_id = '1000057241';
#--------------------角色表
select *
from zkt_role
where id = '1431235006721355778';

#--------------------交接班班次
select *
from shift_type;

#--------------------交接班
select *
from handover_shift;

#--------------------项目id表
select *
from org_project_wd;

#--------------------照明自动下发控制查询

# 公共工照明用到的一级逻辑编组
SELECT *
FROM logical_grouping
where ibms_Class_Code = 'zhaominghuilu'
  and ibms_Scene_Code = 'yjzm'
  and parent_Id = '0'
  and project_Id = 'Pj1101050001';

# 公共工照明用到的二级逻辑编组，根据一级编组查询出二级编组
SELECT *
FROM logical_grouping
where ibms_Class_Code = 'zhaominghuilu'
  and ibms_Scene_Code = 'yjzm'
  and parent_Id = '1613701823548428289'
  and project_Id = 'Pj1101050001';

# 跟据一级编组和模式id查出对应的日程
SELECT *
from plan_detail
where logical_grouping_id = '1613701823548428289'
  and model_id = '838990c822284af08e6625568cae16a1';

#根据 二级编组 和 日程计划 查询使用的控制点位
SELECT *
from equip_plan_detail
where plan_detail_id = '8fb123874811424a95e18cf40eae13f4'
  and second_logical_id = '1613702047297769473';

# 根据二级编组查询下属的设备
SELECT *
FROM logical_object
where logical_grouping_id = '1613702047297769473';

#结果查询
select *
from command_result
where object_id in (SELECT object_id FROM logical_object where logical_grouping_id = '1613702047297769473')
  and project_Id = 'Pj1101050001'
  and (
    update_time between '2023-01-13 00:00:00' and '2023-01-13 23:59:59')
  and ibms_scene_code = 'yjzm';

#查询日历绑定模式
select *
from calendar_model
where model_id = '838990c822284af08e6625568cae16a1'
  and project_Id = 'Pj1101050001'
  and valid = 1
  and date = '20230113';

#--------------------根据模式和模式名称查询下发的计划和设备
#根据模式id查询场景名称列表，去除重复的
select DISTINCT name
from plan_detail
where model_id = '3523e21e1bf84c85a9772e5be18e0774'
  and project_id = 'Pj1101050001'
  and valid = 1
  and ibms_scene_code = 'ggzm'
  and ibms_class_code = 'zhaominghuilu';
# 模式
select *
from model
where project_id = 'Pj1101050001'
  and id = '3523e21e1bf84c85a9772e5be18e0774';
# 公共工照明用到的一级逻辑编组
SELECT *
FROM logical_grouping
where ibms_Class_Code = 'zhaominghuilu'
  and ibms_Scene_Code = 'ggzm'
  and parent_Id = '0'
  and project_Id = 'Pj1101050001';
# 公共工照明用到的二级逻辑编组，根据一级编组查询出二级编组
SELECT *
FROM logical_grouping
where ibms_Class_Code = 'zhaominghuilu'
  and ibms_Scene_Code = 'ggzm'
  and parent_Id = '1582330337768247297'
  and project_Id = 'Pj1101050001';
# 跟据一级编组和日程名称查出对应的日程，日程名称是前端选择的，一级编组需要遍历
SELECT *
from plan_detail
where logical_grouping_id = '1582330337768247297'
  and name = '营业前准备';
#根据 二级编组 和 日程计划 查询使用的控制点位
SELECT *
from equip_plan_detail
where plan_detail_id = '74c793d962a043efa1a3ef03c984bd5d'
  and second_logical_id = '1585256185823498241';
# 根据二级编组查询下属的设备
SELECT *
FROM logical_object
where logical_grouping_id = '1585256185823498241';

select *
from general_dictionary;

select *
from xjwbwot_data;

select *
from rwd_system_diagram
where project_id = 'Pj4419001220';


select *
from group_project_rel;

select *
from rwd_object_wd_pj1101050001
where obj_type != 'equipment'
  and valid = 1;

select *
from rwd_object_wd_pj1101050001
where obj_type != 'equipment'
  and valid = 1;

select *
from alarm_record
where project_id = 'Pj1101050001';


#update rwd_object_wd_Pj3506811020 set infos=json_set(infos,'$.cameraType','3')    where class_code='SPVSCM' and  infos->'$.cameraType'='半球机';
#update rwd_object_wd_Pj3506811020 set infos=json_set(infos,'$.cameraType','2')    where class_code='SPVSCM' and  infos->'$.cameraType'='球机';
#update rwd_object_wd_Pj3506811020 set infos=json_set(infos,'$.cameraType','1')    where class_code='SPVSCM' and  infos->'$.cameraType'='枪机';
# select id from equipment where project_id='Pj3503020030' and class_code='SELTCC' and infos::json->>'lightLocate'='标识'
# update rwd_object_wd_Pj3503020030 set infos=json_set(infos,'$.lightLocate','1')   where id in ()
