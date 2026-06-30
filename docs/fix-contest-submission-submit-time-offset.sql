-- 修正历史竞赛提交时间偏移 8 小时的问题。
-- 适用场景：历史 sys_contest_submission.submit_time 以 UTC 本地时间写入，
-- 导致相对 Asia/Shanghai 显示早 8 小时。
-- 请先备份数据，并只对确认受影响的数据执行一次。

START TRANSACTION;

UPDATE sys_contest_submission
SET submit_time = DATE_ADD(submit_time, INTERVAL 8 HOUR)
WHERE submit_time IS NOT NULL;

COMMIT;
