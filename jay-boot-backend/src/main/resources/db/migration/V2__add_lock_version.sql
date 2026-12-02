-- 为业务表添加乐观锁版本号，存量记录初始化为 0。
ALTER TABLE `users` ADD COLUMN lock_version INT NOT NULL DEFAULT 0 COMMENT '乐观锁版本号';
ALTER TABLE `login_logs` ADD COLUMN lock_version INT NOT NULL DEFAULT 0 COMMENT '乐观锁版本号';
ALTER TABLE `plans` ADD COLUMN lock_version INT NOT NULL DEFAULT 0 COMMENT '乐观锁版本号';
ALTER TABLE `subscriptions` ADD COLUMN lock_version INT NOT NULL DEFAULT 0 COMMENT '乐观锁版本号';
ALTER TABLE `request_logs` ADD COLUMN lock_version INT NOT NULL DEFAULT 0 COMMENT '乐观锁版本号';
ALTER TABLE `error_logs` ADD COLUMN lock_version INT NOT NULL DEFAULT 0 COMMENT '乐观锁版本号';
ALTER TABLE `operation_logs` ADD COLUMN lock_version INT NOT NULL DEFAULT 0 COMMENT '乐观锁版本号';
ALTER TABLE `mail_channel` ADD COLUMN lock_version INT NOT NULL DEFAULT 0 COMMENT '乐观锁版本号';
ALTER TABLE `mail_template` ADD COLUMN lock_version INT NOT NULL DEFAULT 0 COMMENT '乐观锁版本号';
ALTER TABLE `mail_send_log` ADD COLUMN lock_version INT NOT NULL DEFAULT 0 COMMENT '乐观锁版本号';
