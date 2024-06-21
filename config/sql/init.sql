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
