-- 开发环境演示账号。密码使用 BCrypt 编码，明文仅在本次交付中提供。
INSERT INTO `users` (
    `id`, `username`, `email`, `password_hash`, `role`, `status`,
    `creator_id`, `creator_name`, `created_time`,
    `updater_id`, `updater_name`, `updated_time`, `lock_version`, `is_deleted`
) VALUES
    (
        UUID_SHORT(), 'demo_user_20261213', 'demo.user.20261213@example.com',
        '$2a$10$MOs/BXTaWfBqTXqf.sEX0u5fE3UCty.zBCd5L4vpUPFWJzkq5KVZW',
        'user', 'ACTIVE', 0, 'system', CURRENT_TIMESTAMP(3),
        0, 'system', CURRENT_TIMESTAMP(3), 0, 0
    ),
    (
        UUID_SHORT(), 'demo_admin_20261213', 'demo.admin.20261213@example.com',
        '$2a$10$5CSzPRpDHM7cScViInl3ouFKDYQvMNg9nM5EIroeYcHpGHbsdLpLG',
        'super_admin', 'ACTIVE', 0, 'system', CURRENT_TIMESTAMP(3),
        0, 'system', CURRENT_TIMESTAMP(3), 0, 0
    );
