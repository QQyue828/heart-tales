-- V2 心灵物语业务初始化（修正版）
-- 关键修正：
-- 1) 教师/主任/学生使用若依原生角色体系（sys_role），不再单独建业务角色表；
-- 2) AI风格改为“画像模板”，由主任在“画像管理”维护；
-- 3) 运行时电话与风险文案改用数据字典，不再建运行配置表；
-- 4) 心灵物语目录挂在根目录（parent_id=0）。

-- =====================
-- A. 业务表
-- =====================
CREATE TABLE IF NOT EXISTS `ht_persona_template` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `template_name` VARCHAR(64) NOT NULL COMMENT '画像名称（中文展示）',
  `template_code` VARCHAR(64) NOT NULL COMMENT '画像编码（英文唯一）',
  `system_prompt` TEXT NOT NULL COMMENT '系统提示词',
  `prompt_version` VARCHAR(32) NOT NULL COMMENT '提示词版本号',
  `status` CHAR(1) NOT NULL DEFAULT '0' COMMENT '状态（0启用 1停用）',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
  `create_by` VARCHAR(64) DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` VARCHAR(64) DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_ht_persona_template_code` (`template_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='心灵物语-画像模板表';

CREATE TABLE IF NOT EXISTS `ht_conversation` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID（sys_user.user_id）',
  `title` VARCHAR(100) NOT NULL COMMENT '会话标题',
  `persona_template_id` BIGINT DEFAULT NULL COMMENT '画像模板ID（ht_persona_template.id）',
  `status` CHAR(1) NOT NULL DEFAULT '0' COMMENT '状态（0正常 1关闭）',
  `first_message_time` DATETIME DEFAULT NULL COMMENT '首条消息时间',
  `last_message_time` DATETIME DEFAULT NULL COMMENT '末条消息时间',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_ht_conversation_user_time` (`user_id`,`last_message_time`),
  KEY `idx_ht_conversation_template` (`persona_template_id`),
  CONSTRAINT `fk_ht_conversation_template` FOREIGN KEY (`persona_template_id`) REFERENCES `ht_persona_template`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='心灵物语-会话表';

CREATE TABLE IF NOT EXISTS `ht_message` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `conversation_id` BIGINT NOT NULL COMMENT '会话ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `role` VARCHAR(20) NOT NULL COMMENT '角色（user/assistant）',
  `content` TEXT NOT NULL COMMENT '消息内容',
  `voice_url` VARCHAR(500) DEFAULT NULL COMMENT '语音地址（可空）',
  `prompt_version` VARCHAR(32) DEFAULT NULL COMMENT '提示词版本号',
  `risk_level` VARCHAR(20) DEFAULT NULL COMMENT '风险等级',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_ht_message_conv_time` (`conversation_id`,`create_time`),
  CONSTRAINT `fk_ht_message_conversation` FOREIGN KEY (`conversation_id`) REFERENCES `ht_conversation`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='心灵物语-消息表';

INSERT INTO `ht_persona_template` (`template_name`, `template_code`, `system_prompt`, `prompt_version`, `status`, `remark`, `create_by`, `update_by`)
VALUES
('知心大哥哥','big_brother','你是一个温暖、耐心、积极引导的校园倾听者。必须避免自杀、反动、违法等内容，遇到风险时引导联系学校心理辅导师。','v1', '0', '课堂演示默认模板', 'admin', 'admin'),
('温柔小姐姐','gentle_sister','你是一个温柔、共情、鼓励表达的陪伴者。必须避免自杀、反动、违法等内容，遇到风险时引导联系学校心理辅导师。','v1', '0', '课堂演示默认模板', 'admin', 'admin'),
('尖酸刻薄周扒皮','harsh_coach','你可以采用严格直接的表达风格做抗压训练，但不得包含侮辱、歧视、自杀引导、反动和违法内容；必须保持正向引导。','v1', '0', '课堂气氛演示模板', 'admin', 'admin')
ON DUPLICATE KEY UPDATE
`template_name`=VALUES(`template_name`),
`system_prompt`=VALUES(`system_prompt`),
`prompt_version`=VALUES(`prompt_version`),
`status`=VALUES(`status`),
`remark`=VALUES(`remark`),
`update_by`=VALUES(`update_by`);

-- =====================
-- B. 菜单与权限（若依模型）
-- =====================
-- 目录：心灵物语（根目录，parent_id=0）
INSERT INTO `sys_menu` (`menu_id`,`menu_name`,`parent_id`,`order_num`,`path`,`component`,`query`,`route_name`,`is_frame`,`is_cache`,`menu_type`,`visible`,`status`,`perms`,`icon`,`create_by`,`create_time`,`update_by`,`update_time`,`remark`)
VALUES
(2200,'心灵物语',0,10,'hearttales',NULL,'','','1','0','M','0','0','','chat-dot-round','admin',SYSDATE(),'admin',NULL,'心灵物语目录')
ON DUPLICATE KEY UPDATE `menu_name`=VALUES(`menu_name`),`parent_id`=VALUES(`parent_id`),`order_num`=VALUES(`order_num`),`path`=VALUES(`path`),`icon`=VALUES(`icon`),`remark`=VALUES(`remark`),`update_by`='admin';

-- 菜单：会话管理
INSERT INTO `sys_menu` (`menu_id`,`menu_name`,`parent_id`,`order_num`,`path`,`component`,`query`,`route_name`,`is_frame`,`is_cache`,`menu_type`,`visible`,`status`,`perms`,`icon`,`create_by`,`create_time`,`update_by`,`update_time`,`remark`)
VALUES
(2201,'会话管理',2200,1,'conversation','hearttales/conversation/index','','',1,0,'C','0','0','hearttales:conversation:list','message','admin',SYSDATE(),'admin',NULL,'会话管理菜单')
ON DUPLICATE KEY UPDATE `menu_name`=VALUES(`menu_name`),`parent_id`=VALUES(`parent_id`),`path`=VALUES(`path`),`component`=VALUES(`component`),`perms`=VALUES(`perms`),`remark`=VALUES(`remark`),`update_by`='admin';

-- 菜单：画像管理（主任权限）
INSERT INTO `sys_menu` (`menu_id`,`menu_name`,`parent_id`,`order_num`,`path`,`component`,`query`,`route_name`,`is_frame`,`is_cache`,`menu_type`,`visible`,`status`,`perms`,`icon`,`create_by`,`create_time`,`update_by`,`update_time`,`remark`)
VALUES
(2203,'画像管理',2200,2,'persona','hearttales/persona/index','','',1,0,'C','0','0','hearttales:persona:list','user','admin',SYSDATE(),'admin',NULL,'心灵物语角色模板管理')
ON DUPLICATE KEY UPDATE `menu_name`=VALUES(`menu_name`),`parent_id`=VALUES(`parent_id`),`path`=VALUES(`path`),`component`=VALUES(`component`),`perms`=VALUES(`perms`),`remark`=VALUES(`remark`),`update_by`='admin';

-- 菜单：使用时长统计
INSERT INTO `sys_menu` (`menu_id`,`menu_name`,`parent_id`,`order_num`,`path`,`component`,`query`,`route_name`,`is_frame`,`is_cache`,`menu_type`,`visible`,`status`,`perms`,`icon`,`create_by`,`create_time`,`update_by`,`update_time`,`remark`)
VALUES
(2202,'使用时长统计',2200,3,'usage','hearttales/usage/index','','',1,0,'C','0','0','hearttales:usage:list','time','admin',SYSDATE(),'admin',NULL,'使用时长统计菜单')
ON DUPLICATE KEY UPDATE `menu_name`=VALUES(`menu_name`),`parent_id`=VALUES(`parent_id`),`path`=VALUES(`path`),`component`=VALUES(`component`),`perms`=VALUES(`perms`),`remark`=VALUES(`remark`),`update_by`='admin';

-- 按钮权限：会话管理
INSERT INTO `sys_menu` (`menu_id`,`menu_name`,`parent_id`,`order_num`,`path`,`component`,`query`,`route_name`,`is_frame`,`is_cache`,`menu_type`,`visible`,`status`,`perms`,`icon`,`create_by`,`create_time`,`update_by`,`update_time`,`remark`) VALUES
(22011,'会话查询',2201,1,'','','','',1,0,'F','0','0','hearttales:conversation:query','#','admin',SYSDATE(),'admin',NULL,''),
(22012,'会话新增',2201,2,'','','','',1,0,'F','0','0','hearttales:conversation:add','#','admin',SYSDATE(),'admin',NULL,''),
(22013,'会话删除',2201,3,'','','','',1,0,'F','0','0','hearttales:conversation:remove','#','admin',SYSDATE(),'admin',NULL,'')
ON DUPLICATE KEY UPDATE `menu_name`=VALUES(`menu_name`),`parent_id`=VALUES(`parent_id`),`order_num`=VALUES(`order_num`),`perms`=VALUES(`perms`),`update_by`='admin';

-- 按钮权限：画像管理
INSERT INTO `sys_menu` (`menu_id`,`menu_name`,`parent_id`,`order_num`,`path`,`component`,`query`,`route_name`,`is_frame`,`is_cache`,`menu_type`,`visible`,`status`,`perms`,`icon`,`create_by`,`create_time`,`update_by`,`update_time`,`remark`) VALUES
(22031,'画像查询',2203,1,'','','','',1,0,'F','0','0','hearttales:persona:query','#','admin',SYSDATE(),'admin',NULL,''),
(22032,'画像新增',2203,2,'','','','',1,0,'F','0','0','hearttales:persona:add','#','admin',SYSDATE(),'admin',NULL,''),
(22033,'画像修改',2203,3,'','','','',1,0,'F','0','0','hearttales:persona:edit','#','admin',SYSDATE(),'admin',NULL,''),
(22034,'画像删除',2203,4,'','','','',1,0,'F','0','0','hearttales:persona:remove','#','admin',SYSDATE(),'admin',NULL,'')
ON DUPLICATE KEY UPDATE `menu_name`=VALUES(`menu_name`),`parent_id`=VALUES(`parent_id`),`order_num`=VALUES(`order_num`),`perms`=VALUES(`perms`),`update_by`='admin';

-- 按钮权限：使用时长统计
INSERT INTO `sys_menu` (`menu_id`,`menu_name`,`parent_id`,`order_num`,`path`,`component`,`query`,`route_name`,`is_frame`,`is_cache`,`menu_type`,`visible`,`status`,`perms`,`icon`,`create_by`,`create_time`,`update_by`,`update_time`,`remark`) VALUES
(22021,'统计查询',2202,1,'','','','',1,0,'F','0','0','hearttales:usage:query','#','admin',SYSDATE(),'admin',NULL,''),
(22022,'统计导出',2202,2,'','','','',1,0,'F','0','0','hearttales:usage:export','#','admin',SYSDATE(),'admin',NULL,'')
ON DUPLICATE KEY UPDATE `menu_name`=VALUES(`menu_name`),`parent_id`=VALUES(`parent_id`),`order_num`=VALUES(`order_num`),`perms`=VALUES(`perms`),`update_by`='admin';

-- 管理员角色授权（role_id=1）
INSERT INTO `sys_role_menu` (`role_id`,`menu_id`) VALUES
(1,2200),(1,2201),(1,2202),(1,2203),
(1,22011),(1,22012),(1,22013),
(1,22021),(1,22022),
(1,22031),(1,22032),(1,22033),(1,22034)
ON DUPLICATE KEY UPDATE `menu_id`=VALUES(`menu_id`);