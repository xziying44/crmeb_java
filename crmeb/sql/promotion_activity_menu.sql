-- 促销活动菜单与权限示例 SQL
-- 请根据当前系统菜单ID实际情况调整 pid、path 与 sort

INSERT INTO `eb_system_menu` (`pid`, `icon`, `menu_name`, `type`, `sort`, `path`, `component`, `is_show`, `is_keep_alive`, `menu_type`, `permission`, `create_time`, `update_time`)
VALUES
(0, 'clipboard', '活动管理', 1, 30, '/marketing/promotion/activity', 'marketing/promotion/activity/index', 1, 0, 1, '', NOW(), NOW());

INSERT INTO `eb_system_menu` (`pid`, `icon`, `menu_name`, `type`, `sort`, `path`, `component`, `is_show`, `is_keep_alive`, `menu_type`, `permission`, `create_time`, `update_time`)
SELECT id, '', '活动列表', 2, 1, '', '', 1, 0, 2, 'admin:promotion:activity:list', NOW(), NOW() FROM `eb_system_menu` WHERE `path` = '/marketing/promotion/activity' LIMIT 1;

INSERT INTO `eb_system_menu` (`pid`, `icon`, `menu_name`, `type`, `sort`, `path`, `component`, `is_show`, `is_keep_alive`, `menu_type`, `permission`, `create_time`, `update_time`)
SELECT id, '', '活动详情', 2, 2, '', '', 1, 0, 2, 'admin:promotion:activity:info', NOW(), NOW() FROM `eb_system_menu` WHERE `path` = '/marketing/promotion/activity' LIMIT 1;

INSERT INTO `eb_system_menu` (`pid`, `icon`, `menu_name`, `type`, `sort`, `path`, `component`, `is_show`, `is_keep_alive`, `menu_type`, `permission`, `create_time`, `update_time`)
SELECT id, '', '活动新增', 2, 3, '', '', 1, 0, 2, 'admin:promotion:activity:save', NOW(), NOW() FROM `eb_system_menu` WHERE `path` = '/marketing/promotion/activity' LIMIT 1;

INSERT INTO `eb_system_menu` (`pid`, `icon`, `menu_name`, `type`, `sort`, `path`, `component`, `is_show`, `is_keep_alive`, `menu_type`, `permission`, `create_time`, `update_time`)
SELECT id, '', '活动编辑', 2, 4, '', '', 1, 0, 2, 'admin:promotion:activity:update', NOW(), NOW() FROM `eb_system_menu` WHERE `path` = '/marketing/promotion/activity' LIMIT 1;

INSERT INTO `eb_system_menu` (`pid`, `icon`, `menu_name`, `type`, `sort`, `path`, `component`, `is_show`, `is_keep_alive`, `menu_type`, `permission`, `create_time`, `update_time`)
SELECT id, '', '活动删除', 2, 5, '', '', 1, 0, 2, 'admin:promotion:activity:delete', NOW(), NOW() FROM `eb_system_menu` WHERE `path` = '/marketing/promotion/activity' LIMIT 1;

INSERT INTO `eb_system_menu` (`pid`, `icon`, `menu_name`, `type`, `sort`, `path`, `component`, `is_show`, `is_keep_alive`, `menu_type`, `permission`, `create_time`, `update_time`)
SELECT id, '', '活动商品', 2, 6, '', '', 1, 0, 2, 'admin:promotion:activity:product', NOW(), NOW() FROM `eb_system_menu` WHERE `path` = '/marketing/promotion/activity' LIMIT 1;
