-- 云泊车海增量初始化脚本（MySQL 5.7）
-- 基于 vehicle-cove-java73.sql 生成；仅新增缺失表和示例数据，不执行 DROP。
-- 执行前请确认已选中业务库：USE `vehicle`;
-- 本脚本可重复执行。若同名表已存在但字段不一致，请先备份后手工比对，不要依赖 CREATE TABLE IF NOT EXISTS 修复字段。

SET NAMES utf8mb4;

-- ============================================================
-- 1. Quartz 持久化调度表
-- ============================================================
CREATE TABLE IF NOT EXISTS `QRTZ_JOB_DETAILS` (
  `sched_name` varchar(120) NOT NULL,
  `job_name` varchar(200) NOT NULL,
  `job_group` varchar(200) NOT NULL,
  `description` varchar(250) DEFAULT NULL,
  `job_class_name` varchar(250) NOT NULL,
  `is_durable` varchar(1) NOT NULL,
  `is_nonconcurrent` varchar(1) NOT NULL,
  `is_update_data` varchar(1) NOT NULL,
  `requests_recovery` varchar(1) NOT NULL,
  `job_data` blob,
  PRIMARY KEY (`sched_name`, `job_name`, `job_group`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Quartz任务详情';

CREATE TABLE IF NOT EXISTS `QRTZ_TRIGGERS` (
  `sched_name` varchar(120) NOT NULL,
  `trigger_name` varchar(200) NOT NULL,
  `trigger_group` varchar(200) NOT NULL,
  `job_name` varchar(200) NOT NULL,
  `job_group` varchar(200) NOT NULL,
  `description` varchar(250) DEFAULT NULL,
  `next_fire_time` bigint(13) DEFAULT NULL,
  `prev_fire_time` bigint(13) DEFAULT NULL,
  `priority` int DEFAULT NULL,
  `trigger_state` varchar(16) NOT NULL,
  `trigger_type` varchar(8) NOT NULL,
  `start_time` bigint(13) NOT NULL,
  `end_time` bigint(13) DEFAULT NULL,
  `calendar_name` varchar(200) DEFAULT NULL,
  `misfire_instr` smallint(2) DEFAULT NULL,
  `job_data` blob,
  PRIMARY KEY (`sched_name`, `trigger_name`, `trigger_group`),
  CONSTRAINT `fk_qrtz_trigger_job` FOREIGN KEY (`sched_name`, `job_name`, `job_group`)
    REFERENCES `QRTZ_JOB_DETAILS` (`sched_name`, `job_name`, `job_group`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Quartz触发器详情';

CREATE TABLE IF NOT EXISTS `QRTZ_SIMPLE_TRIGGERS` (
  `sched_name` varchar(120) NOT NULL,
  `trigger_name` varchar(200) NOT NULL,
  `trigger_group` varchar(200) NOT NULL,
  `repeat_count` bigint(7) NOT NULL,
  `repeat_interval` bigint(12) NOT NULL,
  `times_triggered` bigint(10) NOT NULL,
  PRIMARY KEY (`sched_name`, `trigger_name`, `trigger_group`),
  CONSTRAINT `fk_qrtz_simple_trigger` FOREIGN KEY (`sched_name`, `trigger_name`, `trigger_group`)
    REFERENCES `QRTZ_TRIGGERS` (`sched_name`, `trigger_name`, `trigger_group`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Quartz简单触发器';

CREATE TABLE IF NOT EXISTS `QRTZ_CRON_TRIGGERS` (
  `sched_name` varchar(120) NOT NULL,
  `trigger_name` varchar(200) NOT NULL,
  `trigger_group` varchar(200) NOT NULL,
  `cron_expression` varchar(200) NOT NULL,
  `time_zone_id` varchar(80) DEFAULT NULL,
  PRIMARY KEY (`sched_name`, `trigger_name`, `trigger_group`),
  CONSTRAINT `fk_qrtz_cron_trigger` FOREIGN KEY (`sched_name`, `trigger_name`, `trigger_group`)
    REFERENCES `QRTZ_TRIGGERS` (`sched_name`, `trigger_name`, `trigger_group`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Quartz Cron触发器';

CREATE TABLE IF NOT EXISTS `QRTZ_BLOB_TRIGGERS` (
  `sched_name` varchar(120) NOT NULL,
  `trigger_name` varchar(200) NOT NULL,
  `trigger_group` varchar(200) NOT NULL,
  `blob_data` blob,
  PRIMARY KEY (`sched_name`, `trigger_name`, `trigger_group`),
  CONSTRAINT `fk_qrtz_blob_trigger` FOREIGN KEY (`sched_name`, `trigger_name`, `trigger_group`)
    REFERENCES `QRTZ_TRIGGERS` (`sched_name`, `trigger_name`, `trigger_group`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Quartz Blob触发器';

CREATE TABLE IF NOT EXISTS `QRTZ_CALENDARS` (
  `sched_name` varchar(120) NOT NULL,
  `calendar_name` varchar(200) NOT NULL,
  `calendar` blob NOT NULL,
  PRIMARY KEY (`sched_name`, `calendar_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Quartz日历';

CREATE TABLE IF NOT EXISTS `QRTZ_PAUSED_TRIGGER_GRPS` (
  `sched_name` varchar(120) NOT NULL,
  `trigger_group` varchar(200) NOT NULL,
  PRIMARY KEY (`sched_name`, `trigger_group`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Quartz暂停的触发器组';

CREATE TABLE IF NOT EXISTS `QRTZ_FIRED_TRIGGERS` (
  `sched_name` varchar(120) NOT NULL,
  `entry_id` varchar(95) NOT NULL,
  `trigger_name` varchar(200) NOT NULL,
  `trigger_group` varchar(200) NOT NULL,
  `instance_name` varchar(200) NOT NULL,
  `fired_time` bigint(13) NOT NULL,
  `sched_time` bigint(13) NOT NULL,
  `priority` int NOT NULL,
  `state` varchar(16) NOT NULL,
  `job_name` varchar(200) DEFAULT NULL,
  `job_group` varchar(200) DEFAULT NULL,
  `is_nonconcurrent` varchar(1) DEFAULT NULL,
  `requests_recovery` varchar(1) DEFAULT NULL,
  PRIMARY KEY (`sched_name`, `entry_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Quartz已触发任务';

CREATE TABLE IF NOT EXISTS `QRTZ_SCHEDULER_STATE` (
  `sched_name` varchar(120) NOT NULL,
  `instance_name` varchar(200) NOT NULL,
  `last_checkin_time` bigint(13) NOT NULL,
  `checkin_interval` bigint(13) NOT NULL,
  PRIMARY KEY (`sched_name`, `instance_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Quartz调度器状态';

CREATE TABLE IF NOT EXISTS `QRTZ_LOCKS` (
  `sched_name` varchar(120) NOT NULL,
  `lock_name` varchar(40) NOT NULL,
  PRIMARY KEY (`sched_name`, `lock_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Quartz锁';

CREATE TABLE IF NOT EXISTS `QRTZ_SIMPROP_TRIGGERS` (
  `sched_name` varchar(120) NOT NULL,
  `trigger_name` varchar(200) NOT NULL,
  `trigger_group` varchar(200) NOT NULL,
  `str_prop_1` varchar(512) DEFAULT NULL,
  `str_prop_2` varchar(512) DEFAULT NULL,
  `str_prop_3` varchar(512) DEFAULT NULL,
  `int_prop_1` int DEFAULT NULL,
  `int_prop_2` int DEFAULT NULL,
  `long_prop_1` bigint DEFAULT NULL,
  `long_prop_2` bigint DEFAULT NULL,
  `dec_prop_1` numeric(13,4) DEFAULT NULL,
  `dec_prop_2` numeric(13,4) DEFAULT NULL,
  `bool_prop_1` varchar(1) DEFAULT NULL,
  `bool_prop_2` varchar(1) DEFAULT NULL,
  PRIMARY KEY (`sched_name`, `trigger_name`, `trigger_group`),
  CONSTRAINT `fk_qrtz_simprop_trigger` FOREIGN KEY (`sched_name`, `trigger_name`, `trigger_group`)
    REFERENCES `QRTZ_TRIGGERS` (`sched_name`, `trigger_name`, `trigger_group`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Quartz属性触发器';

-- Quartz 的锁数据由运行时使用。当前项目的持久化调度配置已注释，预置标准调度器名称以便启用后直接使用。
INSERT INTO `QRTZ_LOCKS` (`sched_name`, `lock_name`)
SELECT 'VehiclecoveScheduler', 'TRIGGER_ACCESS'
WHERE NOT EXISTS (SELECT 1 FROM `QRTZ_LOCKS` WHERE `sched_name` = 'VehiclecoveScheduler' AND `lock_name` = 'TRIGGER_ACCESS');
INSERT INTO `QRTZ_LOCKS` (`sched_name`, `lock_name`)
SELECT 'VehiclecoveScheduler', 'JOB_ACCESS'
WHERE NOT EXISTS (SELECT 1 FROM `QRTZ_LOCKS` WHERE `sched_name` = 'VehiclecoveScheduler' AND `lock_name` = 'JOB_ACCESS');
INSERT INTO `QRTZ_LOCKS` (`sched_name`, `lock_name`)
SELECT 'VehiclecoveScheduler', 'STATE_ACCESS'
WHERE NOT EXISTS (SELECT 1 FROM `QRTZ_LOCKS` WHERE `sched_name` = 'VehiclecoveScheduler' AND `lock_name` = 'STATE_ACCESS');
INSERT INTO `QRTZ_LOCKS` (`sched_name`, `lock_name`)
SELECT 'VehiclecoveScheduler', 'MISFIRE_ACCESS'
WHERE NOT EXISTS (SELECT 1 FROM `QRTZ_LOCKS` WHERE `sched_name` = 'VehiclecoveScheduler' AND `lock_name` = 'MISFIRE_ACCESS');

-- ============================================================
-- 2. 云泊车海停车业务表
-- ============================================================
CREATE TABLE IF NOT EXISTS `bus_parking_garage` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '停车场ID',
  `garage_name` varchar(100) NOT NULL COMMENT '停车场名称',
  `address` varchar(255) DEFAULT NULL COMMENT '地址',
  `total_spots` int DEFAULT 0 COMMENT '总车位',
  `longitude` decimal(10,7) DEFAULT NULL COMMENT '经度',
  `latitude` decimal(10,7) DEFAULT NULL COMMENT '纬度',
  `status` char(1) DEFAULT '0' COMMENT '状态(0正常 1停用)',
  `is_delete` char(1) DEFAULT '0' COMMENT '逻辑删除',
  `create_by` varchar(64) DEFAULT '',
  `create_time` datetime DEFAULT NULL,
  `update_by` varchar(64) DEFAULT '',
  `update_time` datetime DEFAULT NULL,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='停车场表';

CREATE TABLE IF NOT EXISTS `bus_parking_area` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '区域ID',
  `garage_id` bigint NOT NULL COMMENT '停车场ID',
  `area_name` varchar(50) NOT NULL COMMENT '区域名称',
  `area_code` varchar(20) DEFAULT NULL COMMENT '区域编码',
  `total_spots` int DEFAULT 0,
  `floor` int DEFAULT 1,
  `is_delete` char(1) DEFAULT '0',
  `create_by` varchar(64) DEFAULT '',
  `create_time` datetime DEFAULT NULL,
  `update_by` varchar(64) DEFAULT '',
  `update_time` datetime DEFAULT NULL,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_garage_id` (`garage_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='停车区域表';

CREATE TABLE IF NOT EXISTS `bus_parking_spot` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '车位ID',
  `garage_id` bigint NOT NULL,
  `area_id` bigint NOT NULL,
  `spot_code` varchar(20) NOT NULL,
  `spot_type` char(1) DEFAULT '0' COMMENT '0普通 1VIP 2残疾人 3充电桩',
  `status` char(1) DEFAULT '0' COMMENT '0空闲 1占用 2维修 3预约',
  `sensor_id` bigint DEFAULT NULL,
  `plate_no` varchar(20) DEFAULT NULL,
  `entry_time` datetime DEFAULT NULL,
  `is_delete` char(1) DEFAULT '0',
  `create_by` varchar(64) DEFAULT '',
  `create_time` datetime DEFAULT NULL,
  `update_by` varchar(64) DEFAULT '',
  `update_time` datetime DEFAULT NULL,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_spot_code` (`spot_code`),
  KEY `idx_garage_id` (`garage_id`),
  KEY `idx_area_id` (`area_id`),
  KEY `idx_status` (`status`),
  KEY `idx_sensor_id` (`sensor_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='车位表';

CREATE TABLE IF NOT EXISTS `bus_sensor` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '传感器ID',
  `garage_id` bigint NOT NULL,
  `area_id` bigint DEFAULT NULL,
  `spot_id` bigint DEFAULT NULL,
  `sensor_name` varchar(50) NOT NULL,
  `sensor_type` char(2) NOT NULL COMMENT '01红外 02温湿度 03烟雾 04水位 05热成像 06摄像头',
  `device_code` varchar(50) DEFAULT NULL,
  `api_key` varchar(128) DEFAULT NULL,
  `location` varchar(100) DEFAULT NULL,
  `threshold_warn` decimal(10,2) DEFAULT NULL,
  `threshold_alarm` decimal(10,2) DEFAULT NULL,
  `status` char(1) DEFAULT '0',
  `last_report_time` datetime DEFAULT NULL,
  `is_delete` char(1) DEFAULT '0',
  `create_by` varchar(64) DEFAULT '',
  `create_time` datetime DEFAULT NULL,
  `update_by` varchar(64) DEFAULT '',
  `update_time` datetime DEFAULT NULL,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_garage_id` (`garage_id`),
  KEY `idx_sensor_type` (`sensor_type`),
  KEY `idx_device_code` (`device_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='传感器表';

CREATE TABLE IF NOT EXISTS `bus_sensor_data` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '数据ID',
  `sensor_id` bigint NOT NULL,
  `garage_id` bigint NOT NULL,
  `sensor_type` char(2) NOT NULL,
  `data_value` varchar(100) DEFAULT NULL,
  `extra_data` text,
  `alarm_level` char(1) DEFAULT '0' COMMENT '0正常 1预警 2报警 3紧急',
  `report_time` datetime NOT NULL,
  `create_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_sensor_id` (`sensor_id`),
  KEY `idx_garage_id` (`garage_id`),
  KEY `idx_report_time` (`report_time`),
  KEY `idx_alarm_level` (`alarm_level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='传感器数据表';

CREATE TABLE IF NOT EXISTS `bus_billing_rule` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '规则ID',
  `garage_id` bigint NOT NULL,
  `rule_name` varchar(50) NOT NULL,
  `free_minutes` int DEFAULT 15,
  `base_fee` decimal(10,2) DEFAULT 0.00,
  `base_hours` int DEFAULT 0,
  `hourly_rate` decimal(10,2) DEFAULT 0.00,
  `daily_max` decimal(10,2) DEFAULT 0.00,
  `night_rate` decimal(10,2) DEFAULT 0.00,
  `night_start` varchar(5) DEFAULT '22:00',
  `night_end` varchar(5) DEFAULT '06:00',
  `spot_type` char(1) DEFAULT '0',
  `status` char(1) DEFAULT '0',
  `is_delete` char(1) DEFAULT '0',
  `create_by` varchar(64) DEFAULT '',
  `create_time` datetime DEFAULT NULL,
  `update_by` varchar(64) DEFAULT '',
  `update_time` datetime DEFAULT NULL,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_garage_id` (`garage_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='停车计费规则表';

CREATE TABLE IF NOT EXISTS `bus_parking_order` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `order_no` varchar(32) NOT NULL,
  `garage_id` bigint NOT NULL,
  `spot_id` bigint NOT NULL,
  `plate_no` varchar(20) DEFAULT NULL,
  `entry_time` datetime NOT NULL,
  `exit_time` datetime DEFAULT NULL,
  `parking_duration` int DEFAULT 0,
  `rule_id` bigint DEFAULT NULL,
  `total_fee` decimal(10,2) DEFAULT 0.00,
  `paid_fee` decimal(10,2) DEFAULT 0.00,
  `pay_status` char(1) DEFAULT '0' COMMENT '0未付 1已付 2已退',
  `pay_time` datetime DEFAULT NULL,
  `pay_type` char(1) DEFAULT NULL COMMENT '1微信 2支付宝 3现金',
  `status` char(1) DEFAULT '0' COMMENT '0进行中 1已完成 2已取消',
  `is_delete` char(1) DEFAULT '0',
  `create_by` varchar(64) DEFAULT '',
  `create_time` datetime DEFAULT NULL,
  `update_by` varchar(64) DEFAULT '',
  `update_time` datetime DEFAULT NULL,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_garage_id` (`garage_id`),
  KEY `idx_spot_id` (`spot_id`),
  KEY `idx_plate_no` (`plate_no`),
  KEY `idx_status` (`status`),
  KEY `idx_entry_time` (`entry_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='停车订单表';

CREATE TABLE IF NOT EXISTS `bus_device` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '设备ID',
  `garage_id` bigint NOT NULL,
  `device_name` varchar(50) NOT NULL,
  `device_type` char(2) NOT NULL COMMENT '01摄像头 02排气扇 03水泵 04播报 05道闸 06消防栓',
  `device_code` varchar(50) DEFAULT NULL,
  `location` varchar(100) DEFAULT NULL,
  `ip_address` varchar(50) DEFAULT NULL,
  `status` char(1) DEFAULT '0',
  `install_date` date DEFAULT NULL,
  `warranty_date` date DEFAULT NULL,
  `last_maintenance` date DEFAULT NULL,
  `next_maintenance` date DEFAULT NULL,
  `is_delete` char(1) DEFAULT '0',
  `create_by` varchar(64) DEFAULT '',
  `create_time` datetime DEFAULT NULL,
  `update_by` varchar(64) DEFAULT '',
  `update_time` datetime DEFAULT NULL,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_garage_id` (`garage_id`),
  KEY `idx_device_type` (`device_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='停车设备表';

CREATE TABLE IF NOT EXISTS `bus_inspection_order` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '工单ID',
  `order_no` varchar(32) NOT NULL,
  `device_id` bigint NOT NULL,
  `garage_id` bigint NOT NULL,
  `inspection_type` char(1) DEFAULT '0' COMMENT '0日常 1维修 2保养',
  `priority` char(1) DEFAULT '0' COMMENT '0低 1中 2高 3紧急',
  `description` varchar(500) DEFAULT NULL,
  `assignee_id` bigint DEFAULT NULL,
  `assignee_name` varchar(64) DEFAULT NULL,
  `instance_id` varchar(64) DEFAULT NULL,
  `status` int DEFAULT 0 COMMENT '0待提交 1审核中 2通过 3拒绝 4撤销',
  `inspection_result` varchar(500) DEFAULT NULL,
  `is_delete` char(1) DEFAULT '0',
  `create_by` varchar(64) DEFAULT '',
  `create_time` datetime DEFAULT NULL,
  `update_by` varchar(64) DEFAULT '',
  `update_time` datetime DEFAULT NULL,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_device_id` (`device_id`),
  KEY `idx_garage_id` (`garage_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备巡检工单表';

CREATE TABLE IF NOT EXISTS `bus_parking_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `garage_id` bigint NOT NULL,
  `plate_no` varchar(20) DEFAULT NULL,
  `record_type` char(1) NOT NULL COMMENT '0入场 1出场',
  `spot_id` bigint DEFAULT NULL,
  `capture_time` datetime NOT NULL,
  `image_url` varchar(255) DEFAULT NULL,
  `confidence` decimal(5,2) DEFAULT NULL,
  `is_delete` char(1) DEFAULT '0',
  `create_by` varchar(64) DEFAULT '',
  `create_time` datetime DEFAULT NULL,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_garage_id` (`garage_id`),
  KEY `idx_plate_no` (`plate_no`),
  KEY `idx_capture_time` (`capture_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='车辆进出记录表';

-- ============================================================
-- 3. 当前业务代码直接依赖、但原导出中不存在的业务表
-- ============================================================
CREATE TABLE IF NOT EXISTS `bus_customer` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `customer_name` varchar(64) NOT NULL,
  `phone` varchar(20) DEFAULT NULL,
  `gender` char(1) DEFAULT '0',
  `car_series` varchar(100) DEFAULT NULL,
  `source` char(1) DEFAULT '0' COMMENT '0网站 1电话 2到店 3转介绍',
  `status` char(1) DEFAULT '0' COMMENT '0预约 1到店 2服务中 3完成 4取消',
  `salesman_id` bigint DEFAULT NULL,
  `salesman_name` varchar(64) DEFAULT NULL,
  `remark` varchar(500) DEFAULT NULL,
  `is_delete` char(1) DEFAULT '0',
  `appointment_time` datetime DEFAULT NULL,
  `actual_arrival_time` datetime DEFAULT NULL,
  `license_plate` varchar(20) DEFAULT NULL,
  `service_type` int DEFAULT NULL,
  `appointment_id` bigint DEFAULT NULL,
  `statement_id` bigint DEFAULT NULL,
  `pay_status` int DEFAULT 0 COMMENT '0未支付 1已支付',
  `create_by` varchar(64) DEFAULT '',
  `create_time` datetime DEFAULT NULL,
  `update_by` varchar(64) DEFAULT '',
  `update_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_phone` (`phone`),
  KEY `idx_status` (`status`),
  KEY `idx_salesman_id` (`salesman_id`),
  KEY `idx_appointment_id` (`appointment_id`),
  KEY `idx_statement_id` (`statement_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户及养修预约关联表';

CREATE TABLE IF NOT EXISTS `bus_sick_leave` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `user_name` varchar(64) NOT NULL,
  `start_date` date NOT NULL,
  `end_date` date NOT NULL,
  `days` int NOT NULL,
  `reason` varchar(500) DEFAULT NULL,
  `status` int DEFAULT 0 COMMENT '0初始 1审核中 2通过 3拒绝 4撤销 5免审',
  `is_delete` int DEFAULT 0,
  `create_by` varchar(64) DEFAULT '',
  `create_time` datetime DEFAULT NULL,
  `update_by` varchar(64) DEFAULT '',
  `update_time` datetime DEFAULT NULL,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_status` (`status`),
  KEY `idx_start_date` (`start_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='病假申请表';

CREATE TABLE IF NOT EXISTS `bus_sick_leave_audit` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `sick_leave_id` bigint NOT NULL,
  `sick_leave_no` varchar(64) NOT NULL,
  `instance_id` varchar(64) DEFAULT NULL,
  `status` int DEFAULT 0,
  `create_by` varchar(64) DEFAULT '',
  `create_time` datetime DEFAULT NULL,
  `update_by` varchar(64) DEFAULT '',
  `update_time` datetime DEFAULT NULL,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_sick_leave_id` (`sick_leave_id`),
  KEY `idx_instance_id` (`instance_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='病假审批流程关联表';

-- ============================================================
-- 4. 关联一致的示例数据
-- ============================================================
INSERT INTO `bus_parking_garage`
  (`id`,`garage_name`,`address`,`total_spots`,`longitude`,`latitude`,`status`,`is_delete`,`create_by`,`create_time`,`remark`)
SELECT 1, '云泊车海-中央广场停车场', '中央广场地下二层', 12, 116.3974280, 39.9092300, '0', '0', 'admin', NOW(), '系统初始化示例停车场'
WHERE NOT EXISTS (SELECT 1 FROM `bus_parking_garage` WHERE `id` = 1);

INSERT INTO `bus_parking_area`
  (`id`,`garage_id`,`area_name`,`area_code`,`total_spots`,`floor`,`is_delete`,`create_by`,`create_time`,`remark`)
SELECT 1, 1, 'A区', 'A', 4, 2, '0', 'admin', NOW(), '普通车位区'
WHERE NOT EXISTS (SELECT 1 FROM `bus_parking_area` WHERE `id` = 1);
INSERT INTO `bus_parking_area`
  (`id`,`garage_id`,`area_name`,`area_code`,`total_spots`,`floor`,`is_delete`,`create_by`,`create_time`,`remark`)
SELECT 2, 1, 'B区', 'B', 4, 2, '0', 'admin', NOW(), '普通车位区'
WHERE NOT EXISTS (SELECT 1 FROM `bus_parking_area` WHERE `id` = 2);
INSERT INTO `bus_parking_area`
  (`id`,`garage_id`,`area_name`,`area_code`,`total_spots`,`floor`,`is_delete`,`create_by`,`create_time`,`remark`)
SELECT 3, 1, 'VIP区', 'V', 2, 2, '0', 'admin', NOW(), 'VIP专属车位'
WHERE NOT EXISTS (SELECT 1 FROM `bus_parking_area` WHERE `id` = 3);
INSERT INTO `bus_parking_area`
  (`id`,`garage_id`,`area_name`,`area_code`,`total_spots`,`floor`,`is_delete`,`create_by`,`create_time`,`remark`)
SELECT 4, 1, '充电区', 'C', 2, 2, '0', 'admin', NOW(), '新能源充电车位'
WHERE NOT EXISTS (SELECT 1 FROM `bus_parking_area` WHERE `id` = 4);

INSERT INTO `bus_billing_rule`
  (`id`,`garage_id`,`rule_name`,`free_minutes`,`base_fee`,`base_hours`,`hourly_rate`,`daily_max`,`night_rate`,`night_start`,`night_end`,`spot_type`,`status`,`is_delete`,`create_by`,`create_time`,`remark`)
SELECT 1, 1, '普通计费', 15, 5.00, 2, 3.00, 50.00, 2.00, '22:00', '06:00', '0', '0', '0', 'admin', NOW(), '前15分钟免费，2小时内5元，日封顶50元'
WHERE NOT EXISTS (SELECT 1 FROM `bus_billing_rule` WHERE `id` = 1);
INSERT INTO `bus_billing_rule`
  (`id`,`garage_id`,`rule_name`,`free_minutes`,`base_fee`,`base_hours`,`hourly_rate`,`daily_max`,`night_rate`,`night_start`,`night_end`,`spot_type`,`status`,`is_delete`,`create_by`,`create_time`,`remark`)
SELECT 2, 1, 'VIP计费', 0, 10.00, 0, 5.00, 80.00, 0.00, '22:00', '06:00', '1', '0', '0', 'admin', NOW(), 'VIP专用计费规则'
WHERE NOT EXISTS (SELECT 1 FROM `bus_billing_rule` WHERE `id` = 2);
INSERT INTO `bus_billing_rule`
  (`id`,`garage_id`,`rule_name`,`free_minutes`,`base_fee`,`base_hours`,`hourly_rate`,`daily_max`,`night_rate`,`night_start`,`night_end`,`spot_type`,`status`,`is_delete`,`create_by`,`create_time`,`remark`)
SELECT 3, 1, '充电车位计费', 10, 0.00, 0, 4.00, 60.00, 3.00, '22:00', '06:00', '3', '0', '0', 'admin', NOW(), '充电车位专用规则'
WHERE NOT EXISTS (SELECT 1 FROM `bus_billing_rule` WHERE `id` = 3);

INSERT INTO `bus_parking_spot`
  (`id`,`garage_id`,`area_id`,`spot_code`,`spot_type`,`status`,`sensor_id`,`plate_no`,`entry_time`,`is_delete`,`create_by`,`create_time`,`remark`)
SELECT 1, 1, 1, 'A001', '0', '0', NULL, NULL, NULL, '0', 'admin', NOW(), '空闲普通车位'
WHERE NOT EXISTS (SELECT 1 FROM `bus_parking_spot` WHERE `id` = 1);
INSERT INTO `bus_parking_spot`
  (`id`,`garage_id`,`area_id`,`spot_code`,`spot_type`,`status`,`sensor_id`,`plate_no`,`entry_time`,`is_delete`,`create_by`,`create_time`,`remark`)
SELECT 2, 1, 1, 'A002', '0', '1', NULL, '辽A12345', DATE_SUB(NOW(), INTERVAL 90 MINUTE), '0', 'admin', NOW(), '示例在场车辆'
WHERE NOT EXISTS (SELECT 1 FROM `bus_parking_spot` WHERE `id` = 2);
INSERT INTO `bus_parking_spot`
  (`id`,`garage_id`,`area_id`,`spot_code`,`spot_type`,`status`,`sensor_id`,`plate_no`,`entry_time`,`is_delete`,`create_by`,`create_time`,`remark`)
SELECT 3, 1, 1, 'A003', '2', '0', NULL, NULL, NULL, '0', 'admin', NOW(), '无障碍车位'
WHERE NOT EXISTS (SELECT 1 FROM `bus_parking_spot` WHERE `id` = 3);
INSERT INTO `bus_parking_spot`
  (`id`,`garage_id`,`area_id`,`spot_code`,`spot_type`,`status`,`sensor_id`,`plate_no`,`entry_time`,`is_delete`,`create_by`,`create_time`,`remark`)
SELECT 4, 1, 1, 'A004', '0', '2', NULL, NULL, NULL, '0', 'admin', NOW(), '设备检修中'
WHERE NOT EXISTS (SELECT 1 FROM `bus_parking_spot` WHERE `id` = 4);
INSERT INTO `bus_parking_spot`
  (`id`,`garage_id`,`area_id`,`spot_code`,`spot_type`,`status`,`sensor_id`,`plate_no`,`entry_time`,`is_delete`,`create_by`,`create_time`,`remark`)
SELECT 5, 1, 2, 'B001', '0', '0', NULL, NULL, NULL, '0', 'admin', NOW(), NULL
WHERE NOT EXISTS (SELECT 1 FROM `bus_parking_spot` WHERE `id` = 5);
INSERT INTO `bus_parking_spot`
  (`id`,`garage_id`,`area_id`,`spot_code`,`spot_type`,`status`,`sensor_id`,`plate_no`,`entry_time`,`is_delete`,`create_by`,`create_time`,`remark`)
SELECT 6, 1, 3, 'V001', '1', '3', NULL, NULL, NULL, '0', 'admin', NOW(), '示例预约车位'
WHERE NOT EXISTS (SELECT 1 FROM `bus_parking_spot` WHERE `id` = 6);
INSERT INTO `bus_parking_spot`
  (`id`,`garage_id`,`area_id`,`spot_code`,`spot_type`,`status`,`sensor_id`,`plate_no`,`entry_time`,`is_delete`,`create_by`,`create_time`,`remark`)
SELECT 7, 1, 4, 'C001', '3', '0', NULL, NULL, NULL, '0', 'admin', NOW(), '充电车位'
WHERE NOT EXISTS (SELECT 1 FROM `bus_parking_spot` WHERE `id` = 7);

INSERT INTO `bus_sensor`
  (`id`,`garage_id`,`area_id`,`spot_id`,`sensor_name`,`sensor_type`,`device_code`,`api_key`,`location`,`threshold_warn`,`threshold_alarm`,`status`,`last_report_time`,`is_delete`,`create_by`,`create_time`,`remark`)
SELECT 1, 1, 1, 1, 'A001红外对管', '01', 'IR-A001', 'parking-demo-sensor-key-001', 'A区A001车位', NULL, NULL, '0', NOW(), '0', 'admin', NOW(), '硬件上报示例密钥'
WHERE NOT EXISTS (SELECT 1 FROM `bus_sensor` WHERE `id` = 1);
INSERT INTO `bus_sensor`
  (`id`,`garage_id`,`area_id`,`spot_id`,`sensor_name`,`sensor_type`,`device_code`,`api_key`,`location`,`threshold_warn`,`threshold_alarm`,`status`,`last_report_time`,`is_delete`,`create_by`,`create_time`,`remark`)
SELECT 2, 1, 1, 2, 'A002红外对管', '01', 'IR-A002', 'parking-demo-sensor-key-002', 'A区A002车位', NULL, NULL, '0', NOW(), '0', 'admin', NOW(), NULL
WHERE NOT EXISTS (SELECT 1 FROM `bus_sensor` WHERE `id` = 2);
INSERT INTO `bus_sensor`
  (`id`,`garage_id`,`area_id`,`spot_id`,`sensor_name`,`sensor_type`,`device_code`,`api_key`,`location`,`threshold_warn`,`threshold_alarm`,`status`,`last_report_time`,`is_delete`,`create_by`,`create_time`,`remark`)
SELECT 3, 1, 2, NULL, 'B区烟雾传感器', '03', 'SMOKE-B001', 'parking-demo-sensor-key-003', 'B区消防通道', 30.00, 50.00, '0', NOW(), '0', 'admin', NOW(), NULL
WHERE NOT EXISTS (SELECT 1 FROM `bus_sensor` WHERE `id` = 3);
INSERT INTO `bus_sensor`
  (`id`,`garage_id`,`area_id`,`spot_id`,`sensor_name`,`sensor_type`,`device_code`,`api_key`,`location`,`threshold_warn`,`threshold_alarm`,`status`,`last_report_time`,`is_delete`,`create_by`,`create_time`,`remark`)
SELECT 4, 1, 2, NULL, 'B区水位传感器', '04', 'WATER-B001', 'parking-demo-sensor-key-004', 'B区排水沟', 20.00, 40.00, '0', NOW(), '0', 'admin', NOW(), NULL
WHERE NOT EXISTS (SELECT 1 FROM `bus_sensor` WHERE `id` = 4);
UPDATE `bus_parking_spot` SET `sensor_id` = 1 WHERE `id` = 1 AND `sensor_id` IS NULL;
UPDATE `bus_parking_spot` SET `sensor_id` = 2 WHERE `id` = 2 AND `sensor_id` IS NULL;

INSERT INTO `bus_sensor_data` (`id`,`sensor_id`,`garage_id`,`sensor_type`,`data_value`,`extra_data`,`alarm_level`,`report_time`,`create_time`)
SELECT 1, 1, 1, '01', '0', '{"occupied":false}', '0', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM `bus_sensor_data` WHERE `id` = 1);
INSERT INTO `bus_sensor_data` (`id`,`sensor_id`,`garage_id`,`sensor_type`,`data_value`,`extra_data`,`alarm_level`,`report_time`,`create_time`)
SELECT 2, 2, 1, '01', '1', '{"occupied":true,"plateNo":"辽A12345"}', '0', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM `bus_sensor_data` WHERE `id` = 2);
INSERT INTO `bus_sensor_data` (`id`,`sensor_id`,`garage_id`,`sensor_type`,`data_value`,`extra_data`,`alarm_level`,`report_time`,`create_time`)
SELECT 3, 3, 1, '03', '12.50', '{"unit":"ppm"}', '0', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM `bus_sensor_data` WHERE `id` = 3);
INSERT INTO `bus_sensor_data` (`id`,`sensor_id`,`garage_id`,`sensor_type`,`data_value`,`extra_data`,`alarm_level`,`report_time`,`create_time`)
SELECT 4, 4, 1, '04', '18.00', '{"unit":"cm"}', '0', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM `bus_sensor_data` WHERE `id` = 4);

INSERT INTO `bus_device`
  (`id`,`garage_id`,`device_name`,`device_type`,`device_code`,`location`,`ip_address`,`status`,`install_date`,`warranty_date`,`last_maintenance`,`next_maintenance`,`is_delete`,`create_by`,`create_time`,`remark`)
SELECT 1, 1, '东入口车牌识别摄像机', '01', 'CAM-EAST-001', '东侧入口', '192.168.1.101', '0', CURDATE(), DATE_ADD(CURDATE(), INTERVAL 3 YEAR), CURDATE(), DATE_ADD(CURDATE(), INTERVAL 90 DAY), '0', 'admin', NOW(), NULL
WHERE NOT EXISTS (SELECT 1 FROM `bus_device` WHERE `id` = 1);
INSERT INTO `bus_device`
  (`id`,`garage_id`,`device_name`,`device_type`,`device_code`,`location`,`ip_address`,`status`,`install_date`,`warranty_date`,`last_maintenance`,`next_maintenance`,`is_delete`,`create_by`,`create_time`,`remark`)
SELECT 2, 1, 'B区排水泵', '03', 'PUMP-B-001', 'B区排水沟', '192.168.1.102', '0', CURDATE(), DATE_ADD(CURDATE(), INTERVAL 2 YEAR), CURDATE(), DATE_ADD(CURDATE(), INTERVAL 30 DAY), '0', 'admin', NOW(), NULL
WHERE NOT EXISTS (SELECT 1 FROM `bus_device` WHERE `id` = 2);

INSERT INTO `bus_parking_order`
  (`id`,`order_no`,`garage_id`,`spot_id`,`plate_no`,`entry_time`,`exit_time`,`parking_duration`,`rule_id`,`total_fee`,`paid_fee`,`pay_status`,`pay_time`,`pay_type`,`status`,`is_delete`,`create_by`,`create_time`,`remark`)
SELECT 1, 'P202608210001', 1, 2, '辽A12345', DATE_SUB(NOW(), INTERVAL 90 MINUTE), NULL, 90, 1, 5.00, 0.00, '0', NULL, NULL, '0', '0', 'admin', NOW(), '进行中的示例停车订单'
WHERE NOT EXISTS (SELECT 1 FROM `bus_parking_order` WHERE `id` = 1);
INSERT INTO `bus_parking_order`
  (`id`,`order_no`,`garage_id`,`spot_id`,`plate_no`,`entry_time`,`exit_time`,`parking_duration`,`rule_id`,`total_fee`,`paid_fee`,`pay_status`,`pay_time`,`pay_type`,`status`,`is_delete`,`create_by`,`create_time`,`remark`)
SELECT 2, 'P202608200001', 1, 5, '辽B67890', DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY) + INTERVAL 2 HOUR, 120, 1, 5.00, 5.00, '1', DATE_SUB(NOW(), INTERVAL 1 DAY) + INTERVAL 2 HOUR, '1', '1', '0', 'admin', NOW(), '已完成示例订单'
WHERE NOT EXISTS (SELECT 1 FROM `bus_parking_order` WHERE `id` = 2);

INSERT INTO `bus_parking_record`
  (`id`,`garage_id`,`plate_no`,`record_type`,`spot_id`,`capture_time`,`image_url`,`confidence`,`is_delete`,`create_by`,`create_time`,`remark`)
SELECT 1, 1, '辽A12345', '0', 2, DATE_SUB(NOW(), INTERVAL 90 MINUTE), NULL, 98.70, '0', 'admin', NOW(), '视觉识别入场示例'
WHERE NOT EXISTS (SELECT 1 FROM `bus_parking_record` WHERE `id` = 1);
INSERT INTO `bus_parking_record`
  (`id`,`garage_id`,`plate_no`,`record_type`,`spot_id`,`capture_time`,`image_url`,`confidence`,`is_delete`,`create_by`,`create_time`,`remark`)
SELECT 2, 1, '辽B67890', '1', 5, DATE_SUB(NOW(), INTERVAL 22 HOUR), NULL, 99.10, '0', 'admin', NOW(), '视觉识别出场示例'
WHERE NOT EXISTS (SELECT 1 FROM `bus_parking_record` WHERE `id` = 2);

INSERT INTO `bus_inspection_order`
  (`id`,`order_no`,`device_id`,`garage_id`,`inspection_type`,`priority`,`description`,`assignee_id`,`assignee_name`,`instance_id`,`status`,`inspection_result`,`is_delete`,`create_by`,`create_time`,`remark`)
SELECT 1, 'I202608210001', 2, 1, '0', '1', '检查B区排水泵运行状态', 1, '管理员', NULL, 0, NULL, '0', 'admin', NOW(), '待提交的示例巡检工单'
WHERE NOT EXISTS (SELECT 1 FROM `bus_inspection_order` WHERE `id` = 1);

INSERT INTO `bus_customer`
  (`id`,`customer_name`,`phone`,`gender`,`car_series`,`source`,`status`,`salesman_id`,`salesman_name`,`remark`,`is_delete`,`appointment_time`,`actual_arrival_time`,`license_plate`,`service_type`,`appointment_id`,`statement_id`,`pay_status`,`create_by`,`create_time`)
SELECT 1, '张晓东', '13800000001', '0', '比亚迪汉', '0', '0', 1, '管理员', '系统初始化客户', '0', DATE_ADD(NOW(), INTERVAL 1 DAY), NULL, '辽A12345', 1, NULL, NULL, 0, 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM `bus_customer` WHERE `id` = 1);
INSERT INTO `bus_customer`
  (`id`,`customer_name`,`phone`,`gender`,`car_series`,`source`,`status`,`salesman_id`,`salesman_name`,`remark`,`is_delete`,`appointment_time`,`actual_arrival_time`,`license_plate`,`service_type`,`appointment_id`,`statement_id`,`pay_status`,`create_by`,`create_time`)
SELECT 2, '李若彤', '13800000002', '1', '特斯拉Model 3', '2', '3', 1, '管理员', '已完成服务示例客户', '0', DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY), '辽B67890', 2, NULL, NULL, 1, 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM `bus_customer` WHERE `id` = 2);

INSERT INTO `bus_sick_leave`
  (`id`,`user_id`,`user_name`,`start_date`,`end_date`,`days`,`reason`,`status`,`is_delete`,`create_by`,`create_time`,`remark`)
SELECT 1, 1, '管理员', DATE_ADD(CURDATE(), INTERVAL 1 DAY), DATE_ADD(CURDATE(), INTERVAL 1 DAY), 1, '系统初始化的待提交病假申请', 0, 0, 'admin', NOW(), '未绑定流程实例，可从页面提交审批'
WHERE NOT EXISTS (SELECT 1 FROM `bus_sick_leave` WHERE `id` = 1);
INSERT INTO `bus_sick_leave`
  (`id`,`user_id`,`user_name`,`start_date`,`end_date`,`days`,`reason`,`status`,`is_delete`,`create_by`,`create_time`,`remark`)
SELECT 2, 1, '管理员', DATE_SUB(CURDATE(), INTERVAL 7 DAY), DATE_SUB(CURDATE(), INTERVAL 6 DAY), 2, '示例历史病假申请', 2, 0, 'admin', NOW(), '已通过的历史记录'
WHERE NOT EXISTS (SELECT 1 FROM `bus_sick_leave` WHERE `id` = 2);
INSERT INTO `bus_sick_leave_audit`
  (`id`,`sick_leave_id`,`sick_leave_no`,`instance_id`,`status`,`create_by`,`create_time`,`remark`)
SELECT 1, 2, 'SL202608210001', NULL, 2, 'admin', NOW(), '示例审批记录；无Activiti流程实例'
WHERE NOT EXISTS (SELECT 1 FROM `bus_sick_leave_audit` WHERE `id` = 1);

COMMIT;
