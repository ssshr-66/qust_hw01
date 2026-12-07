INSERT IGNORE INTO folk_info (id, category, region, mark, tone, title, summary, content)
SELECT seed.*
FROM (
  SELECT 1 AS id, '民间手艺' AS category, '山东 · 胶东' AS region, '窗' AS mark, '#c66f50' AS tone, '窗花里的团圆年' AS title, '一把剪刀、一张红纸，剪出人们对新年的祝愿。' AS summary, '胶东窗花常以花鸟、生肖和吉祥纹样寄托对团圆与丰收的期待。剪纸从一折一剪开始，也把家乡的年味留在窗上。' AS content
  UNION ALL SELECT 2, '传统技艺', '贵州 · 黔东南', '染', '#6f8790', '蓝染，布上的山水', '植物染料与手工扎结，在布面留下深浅不一的蓝。', '蓝染通过扎结、浸染和晾晒形成丰富纹样。每一道折痕和留白，都是手作与时间共同留下的印记。'
  UNION ALL SELECT 3, '地方风物', '陕西 · 关中', '影', '#bf9857', '灯影之间的戏台', '一束灯光、一方幕布，演绎热闹鲜活的民间故事。', '皮影戏以兽皮或纸板制作人物剪影，在灯光照射下由艺人操纵表演。唱腔、乐器和故事共同构成一场亲切的民间戏剧。'
) AS seed
WHERE NOT EXISTS (SELECT 1 FROM platform_seed WHERE seed_key = 'demo-content');

INSERT IGNORE INTO folk_news (id, category, date_label, title, summary, content)
SELECT seed.*
FROM (
  SELECT 1 AS id, '传承现场' AS category, '12.06' AS date_label, '民俗手作体验课开放报名' AS title, '从剪纸到拓印，带大家认识日常器物里的传统纹样。' AS summary, '演示新闻：体验课将介绍基础剪纸纹样，并邀请参与者完成一幅简单作品。' AS content
  UNION ALL SELECT 2, '地方动态', '12.02', '冬日民俗市集呈现地方手艺', '手工艺人带来剪纸、布艺与传统节庆小物。', '演示新闻：市集设置民间手艺展示和传统节庆文化介绍区域。'
  UNION ALL SELECT 3, '文化分享', '11.28', '从一件老物件读懂家乡故事', '社区分享会邀请居民讲述家中留存的民俗记忆。', '演示新闻：活动通过居民分享老物件的来历，记录家庭生活与地方风俗。'
) AS seed
WHERE NOT EXISTS (SELECT 1 FROM platform_seed WHERE seed_key = 'demo-content');

INSERT IGNORE INTO folk_event (id, date_label, status, location, mark, tone, category, title, summary, content)
SELECT seed.*
FROM (
  SELECT 1 AS id, '12月20日' AS date_label, '报名中' AS status, '市文化馆 · 手作教室' AS location, '剪' AS mark, '#c76d50' AS tone, '民俗体验' AS category, '一张红纸的祝福：剪纸体验' AS title, '跟着手艺老师，从基础纹样开始剪出一幅窗花。' AS summary, '活动将介绍剪纸的常见纹样和基础折剪方法，适合初次体验者参加。具体时间与地点以组织方通知为准。' AS content
  UNION ALL SELECT 2, '12月22日', '即将开始', '民艺展厅 · 一层', '拓', '#79886a', '技艺体验', '木版年画拓印体验', '认识传统年画色彩与纹样，亲手完成一张小版画。', '活动以传统木版年画为主题，介绍套色与拓印步骤，并提供基础材料供参与者体验。'
  UNION ALL SELECT 3, '12月28日', '报名中', '线上分享 · 直播间', '谈', '#718a94', '民俗分享', '家乡的冬至习俗分享会', '聊聊不同地方过冬至的方式与节令记忆。', '活动邀请参与者分享家乡冬至饮食、节令活动和家庭记忆。'
) AS seed
WHERE NOT EXISTS (SELECT 1 FROM platform_seed WHERE seed_key = 'demo-content');

INSERT IGNORE INTO platform_seed(seed_key) VALUES ('demo-content');
