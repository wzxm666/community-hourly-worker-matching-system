-- 2026-11-27 精简版迁移：角色编码并入 sys_user（替代 sys_role / sys_user_role / sys_role_permission 三张表）
-- 幂等性说明：ADD COLUMN 不幂等，重复执行会报 1060，跳过即可。

ALTER TABLE sys_user
  ADD COLUMN role_code VARCHAR(32) NOT NULL DEFAULT 'RESIDENT' COMMENT '角色编码：RESIDENT/WORKER/ADMIN' AFTER gender;

-- 回填历史数据：按原有的用户-角色关联还原
UPDATE sys_user u
  JOIN sys_user_role ur ON ur.user_id = u.id
  JOIN sys_role r ON r.id = ur.role_id
SET u.role_code = r.code;

-- 校验收尾
SELECT id, phone, nickname, role_code, status FROM sys_user ORDER BY id;
