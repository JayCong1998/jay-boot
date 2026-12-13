UPDATE `users`
SET `username` = 'user',
    `email` = 'user@example.com',
    `password_hash` = '$2a$10$jmXEhQzqwhMq44nf.fLDY.IXpFwDBn8FPbGu73qQfQb0iF/C5r6Cq'
WHERE `email` = 'demo.user.20261213@example.com' AND `is_deleted` = 0;

UPDATE `users`
SET `username` = 'admin',
    `email` = 'admin@example.com',
    `password_hash` = '$2a$10$YPHMeBluNAdmVk.zwXhL5eNJPCBEmoDYlX5aaaQStSYzTpIQsAmqe'
WHERE `email` = 'demo.admin.20261213@example.com' AND `is_deleted` = 0;
