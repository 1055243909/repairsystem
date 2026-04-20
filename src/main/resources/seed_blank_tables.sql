-- 为“已有 users 数据、其余业务表为空”的场景准备的初始化脚本（MySQL 8+）
-- 用法：先确认已存在 ADMIN / RESIDENT / WORKER 用户，再执行本脚本。
-- 特点：仅在目标表为空时插入，重复执行不会重复灌入（按“表是否为空”控制）。

USE community_repair;

START TRANSACTION;

-- 1) 基于现有用户表选择种子用户
SET @admin_id := (
  SELECT id FROM users WHERE role = 'ADMIN' ORDER BY id LIMIT 1
);
SET @resident1_id := (
  SELECT id FROM users WHERE role = 'RESIDENT' ORDER BY id LIMIT 1
);
SET @resident2_id := (
  SELECT id FROM users WHERE role = 'RESIDENT' ORDER BY id LIMIT 1 OFFSET 1
);
SET @worker1_id := (
  SELECT id FROM users WHERE role = 'WORKER' ORDER BY id LIMIT 1
);
SET @worker2_id := (
  SELECT id FROM users WHERE role = 'WORKER' ORDER BY id LIMIT 1 OFFSET 1
);

-- 兜底：没有第二个居民/维修工时，复用第一个
SET @resident2_id := COALESCE(@resident2_id, @resident1_id);
SET @worker2_id := COALESCE(@worker2_id, @worker1_id);

-- 2) 公告 announcements（仅当表为空）
INSERT INTO announcements (title, content, create_time, update_time, is_active)
SELECT t.title, t.content, t.create_time, t.update_time, t.is_active
FROM (
  SELECT
    '小区四月公共区域维护计划' AS title,
    '本周将对楼道照明、消防器材、电梯按键进行集中巡检。请住户提前清理门口杂物，感谢配合。' AS content,
    NOW() - INTERVAL 7 DAY AS create_time,
    NOW() - INTERVAL 7 DAY AS update_time,
    1 AS is_active
  UNION ALL
  SELECT
    '雨季防漏提醒',
    '近期降雨频繁，请住户检查阳台排水口。如有渗漏可在报修系统提交“屋面/窗框渗水”工单。',
    NOW() - INTERVAL 3 DAY,
    NOW() - INTERVAL 3 DAY,
    1
  UNION ALL
  SELECT
    '停车位优化征集',
    '物业正在收集非机动车停车位优化建议，欢迎在论坛“社区建议”板块留言。',
    NOW() - INTERVAL 1 DAY,
    NOW() - INTERVAL 1 DAY,
    1
) AS t
WHERE (SELECT COUNT(*) FROM announcements) = 0;

-- 3) 报修 repairs（仅当表为空）
INSERT INTO repairs (
  title, description, location, status,
  create_time, update_time, resident_id, worker_id, admin_remark, worker_remark
)
SELECT r.title, r.description, r.location, r.status,
       r.create_time, r.update_time, r.resident_id, r.worker_id, r.admin_remark, r.worker_remark
FROM (
  SELECT
    '厨房水龙头漏水' AS title,
    '水龙头关闭后仍持续滴水，夜间噪音明显。' AS description,
    '1号楼101室 厨房' AS location,
    'PENDING' AS status,
    NOW() - INTERVAL 2 DAY AS create_time,
    NOW() - INTERVAL 2 DAY AS update_time,
    @resident1_id AS resident_id,
    NULL AS worker_id,
    NULL AS admin_remark,
    NULL AS worker_remark
  UNION ALL
  SELECT
    '客厅插座无电',
    '电视墙附近两个插座都无法供电，怀疑线路松动。',
    '1号楼101室 客厅',
    'APPROVED',
    NOW() - INTERVAL 5 DAY,
    NOW() - INTERVAL 4 DAY,
    @resident1_id,
    @worker1_id,
    '已安排维修工上门排查',
    NULL
  UNION ALL
  SELECT
    '楼道灯频闪',
    '晚间 21:00 后三层楼道灯频闪，存在安全隐患。',
    '2号楼3层 公共走廊',
    'IN_PROGRESS',
    NOW() - INTERVAL 4 DAY,
    NOW() - INTERVAL 1 DAY,
    @resident2_id,
    @worker1_id,
    '列入本周公共区域抢修',
    '已更换一组驱动电源，待今晚复测。'
  UNION ALL
  SELECT
    '卧室空调不制冷',
    '开机30分钟温度几乎无变化，滤网已自行清理。',
    '2号楼202室 主卧',
    'COMPLETED',
    NOW() - INTERVAL 8 DAY,
    NOW() - INTERVAL 6 DAY,
    @resident2_id,
    @worker2_id,
    '工单通过并安排次日上门',
    '补充制冷剂并清洗外机后恢复正常。'
  UNION ALL
  SELECT
    '门锁老化卡顿',
    '入户门锁芯卡顿严重，担心影响安全。',
    '3号楼303室 入户门',
    'REJECTED',
    NOW() - INTERVAL 10 DAY,
    NOW() - INTERVAL 9 DAY,
    @resident1_id,
    NULL,
    '非公共设施范围，建议联系厂家售后',
    NULL
) AS r
WHERE (SELECT COUNT(*) FROM repairs) = 0
  AND @resident1_id IS NOT NULL
  AND @worker1_id IS NOT NULL;

-- 4) 论坛帖子 forum_posts（仅当表为空）
INSERT INTO forum_posts (
  title, content, create_time, update_time,
  visible, pinned, review_status, review_remark, author_id
)
SELECT p.title, p.content, p.create_time, p.update_time,
       p.visible, p.pinned, p.review_status, p.review_remark, p.author_id
FROM (
  SELECT
    '楼道照明改造建议' AS title,
    '最近3号楼楼道灯经常闪烁，建议统一升级为LED并增加夜间感应控制。' AS content,
    NOW() - INTERVAL 6 DAY AS create_time,
    NOW() - INTERVAL 1 DAY AS update_time,
    1 AS visible,
    1 AS pinned,
    'APPROVED' AS review_status,
    '管理员通过' AS review_remark,
    @resident1_id AS author_id
  UNION ALL
  SELECT
    '每周公共区域小故障集中处理',
    '建议每周二和周五晚间集中受理小故障，住户可提前在论坛留言。',
    NOW() - INTERVAL 5 DAY,
    NOW() - INTERVAL 2 DAY,
    1,
    0,
    'APPROVED',
    '管理员通过',
    @worker1_id
  UNION ALL
  SELECT
    '建议增设电动车充电雨棚',
    '雨天充电不方便，建议在2号楼北侧规划带雨棚充电点位。',
    NOW() - INTERVAL 2 DAY,
    NOW() - INTERVAL 2 DAY,
    0,
    0,
    'PENDING',
    '等待管理员审核',
    @resident2_id
  UNION ALL
  SELECT
    '外墙小广告清理倡议',
    '建议组织志愿者清理并设置巡查点，减少反复张贴。',
    NOW() - INTERVAL 9 DAY,
    NOW() - INTERVAL 8 DAY,
    0,
    0,
    'REJECTED',
    '内容需补充可执行方案后再发',
    @resident1_id
) AS p
WHERE (SELECT COUNT(*) FROM forum_posts) = 0
  AND @resident1_id IS NOT NULL
  AND @worker1_id IS NOT NULL;

-- 5) 论坛评论 forum_comments（仅当表为空）
SET @post1_id := (SELECT id FROM forum_posts WHERE title = '楼道照明改造建议' ORDER BY id LIMIT 1);
SET @post2_id := (SELECT id FROM forum_posts WHERE title = '每周公共区域小故障集中处理' ORDER BY id LIMIT 1);

INSERT INTO forum_comments (
  content, create_time, update_time, visible, post_id, author_id, parent_comment_id
)
SELECT c.content, c.create_time, c.update_time, c.visible, c.post_id, c.author_id, c.parent_comment_id
FROM (
  SELECT
    '支持这个建议，我这层也有同样问题。' AS content,
    NOW() - INTERVAL 5 DAY AS create_time,
    NOW() - INTERVAL 5 DAY AS update_time,
    1 AS visible,
    @post1_id AS post_id,
    @resident2_id AS author_id,
    NULL AS parent_comment_id
  UNION ALL
  SELECT
    '本周会先巡检3号楼，确认后统一处理。',
    NOW() - INTERVAL 4 DAY,
    NOW() - INTERVAL 4 DAY,
    1,
    @post1_id,
    @worker1_id,
    NULL
  UNION ALL
  SELECT
    '太好了，期待尽快安排。',
    NOW() - INTERVAL 4 DAY,
    NOW() - INTERVAL 3 DAY,
    1,
    @post1_id,
    @resident1_id,
    (SELECT id FROM forum_comments WHERE content = '本周会先巡检3号楼，确认后统一处理。' ORDER BY id LIMIT 1)
  UNION ALL
  SELECT
    '我可以协助统计各楼栋问题清单。',
    NOW() - INTERVAL 3 DAY,
    NOW() - INTERVAL 3 DAY,
    1,
    @post2_id,
    @resident1_id,
    NULL
) AS c
WHERE (SELECT COUNT(*) FROM forum_comments) = 0
  AND @post1_id IS NOT NULL;

-- 6) 论坛互动 forum_reactions（仅当表为空）
INSERT INTO forum_reactions (reaction_type, create_time, post_id, user_id)
SELECT r.reaction_type, r.create_time, r.post_id, r.user_id
FROM (
  SELECT 'LIKE' AS reaction_type, NOW() - INTERVAL 3 DAY AS create_time, @post1_id AS post_id, @resident1_id AS user_id
  UNION ALL
  SELECT 'LIKE', NOW() - INTERVAL 3 DAY, @post1_id, @resident2_id
  UNION ALL
  SELECT 'FAVORITE', NOW() - INTERVAL 2 DAY, @post1_id, @worker1_id
  UNION ALL
  SELECT 'LIKE', NOW() - INTERVAL 2 DAY, @post2_id, @resident1_id
  UNION ALL
  SELECT 'FAVORITE', NOW() - INTERVAL 2 DAY, @post2_id, @resident2_id
) AS r
WHERE (SELECT COUNT(*) FROM forum_reactions) = 0
  AND @post1_id IS NOT NULL
  AND @resident1_id IS NOT NULL;

-- 7) 通知 notifications（仅当表为空）
SET @repair_approved_id := (
  SELECT id FROM repairs WHERE status = 'APPROVED' ORDER BY id LIMIT 1
);
SET @repair_progress_id := (
  SELECT id FROM repairs WHERE status = 'IN_PROGRESS' ORDER BY id LIMIT 1
);
SET @repair_completed_id := (
  SELECT id FROM repairs WHERE status = 'COMPLETED' ORDER BY id LIMIT 1
);

INSERT INTO notifications (
  user_id, title, content, type, status, related_id, create_time
)
SELECT n.user_id, n.title, n.content, n.type, n.status, n.related_id, n.create_time
FROM (
  SELECT
    @resident1_id AS user_id,
    '报修已受理' AS title,
    '您提交的“客厅插座无电”已通过审核，维修工将尽快联系您。' AS content,
    'REPAIR_APPROVED' AS type,
    'UNREAD' AS status,
    @repair_approved_id AS related_id,
    NOW() - INTERVAL 2 DAY AS create_time
  UNION ALL
  SELECT
    @resident2_id,
    '维修进度更新',
    '“楼道灯频闪”工单已进入维修中，请关注后续结果。',
    'REPAIR_STARTED',
    'READ',
    @repair_progress_id,
    NOW() - INTERVAL 1 DAY
  UNION ALL
  SELECT
    @resident2_id,
    '维修已完成',
    '“卧室空调不制冷”工单已处理完成，欢迎在系统内评价。',
    'REPAIR_COMPLETED',
    'UNREAD',
    @repair_completed_id,
    NOW() - INTERVAL 6 HOUR
  UNION ALL
  SELECT
    @worker1_id,
    '新工单分配',
    '您有新的维修任务：客厅插座无电，请尽快上门。',
    'REPAIR_ASSIGNED',
    'UNREAD',
    @repair_approved_id,
    NOW() - INTERVAL 2 DAY
  UNION ALL
  SELECT
    @resident1_id,
    '系统公告',
    '雨季防漏提醒已发布，请前往公告中心查看详情。',
    'SYSTEM_ANNOUNCEMENT',
    'UNREAD',
    NULL,
    NOW() - INTERVAL 12 HOUR
) AS n
WHERE (SELECT COUNT(*) FROM notifications) = 0
  AND @resident1_id IS NOT NULL;

-- 8) 聊天消息 chat_messages（仅当表为空）
INSERT INTO chat_messages (repair_id, sender_id, receiver_id, content, status, send_time)
SELECT m.repair_id, m.sender_id, m.receiver_id, m.content, m.status, m.send_time
FROM (
  SELECT
    @repair_approved_id AS repair_id,
    @worker1_id AS sender_id,
    @resident1_id AS receiver_id,
    '您好，我是维修工王师傅，今天下午3点方便上门排查吗？' AS content,
    'READ' AS status,
    NOW() - INTERVAL 30 HOUR AS send_time
  UNION ALL
  SELECT
    @repair_approved_id,
    @resident1_id,
    @worker1_id,
    '可以的，我下午在家，辛苦您了。',
    'READ',
    NOW() - INTERVAL 29 HOUR
  UNION ALL
  SELECT
    @repair_approved_id,
    @worker1_id,
    @resident1_id,
    '好的，我会携带检测工具准时到达。',
    'UNREAD',
    NOW() - INTERVAL 28 HOUR
) AS m
WHERE (SELECT COUNT(*) FROM chat_messages) = 0
  AND @repair_approved_id IS NOT NULL
  AND @resident1_id IS NOT NULL
  AND @worker1_id IS NOT NULL;

COMMIT;

-- 执行后可用以下语句快速核对（按需单独执行）：
-- SELECT COUNT(*) AS users_count FROM users;
-- SELECT COUNT(*) AS announcements_count FROM announcements;
-- SELECT COUNT(*) AS repairs_count FROM repairs;
-- SELECT COUNT(*) AS forum_posts_count FROM forum_posts;
-- SELECT COUNT(*) AS forum_comments_count FROM forum_comments;
-- SELECT COUNT(*) AS forum_reactions_count FROM forum_reactions;
-- SELECT COUNT(*) AS notifications_count FROM notifications;
-- SELECT COUNT(*) AS chat_messages_count FROM chat_messages;

