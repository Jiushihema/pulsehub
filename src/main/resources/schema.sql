USE pulsehub;

-- 1. 用户表（示范：记住大厂 4 条建表规范）
-- ① 主键统一用 BIGINT AUTO_INCREMENT
-- ② 常用必填字段加 NOT NULL
-- ③ 用 UNIQUE 唯一索引保证用户名不重复（比之前 Java 里 for 循环查重靠谱一百倍！）
-- ④ 生产表一般不建外键约束（FOREIGN KEY），关联关系在代码里维护
CREATE TABLE IF NOT EXISTS users (
                                     id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
                                     username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    email VARCHAR(100) NOT NULL COMMENT '邮箱',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- TODO 1: 照着上面写出 posts（帖子表），包含字段：
create table if not exists posts (
    id bigint primary key auto_increment comment '自增主键',
    user_id bigint not null comment '作者id',
    title VARCHAR(200) NOT NULL COMMENT '标题',
    content text not null comment '正文',
    status tinyint not null default 1 comment '发布状态，1发布 0草稿',
    created_at datetime not null default current_timestamp comment '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
);
-- id (BIGINT 自增主键)
-- user_id (BIGINT NOT NULL，作者ID)
-- title (VARCHAR(200) NOT NULL，标题)
-- content (TEXT NOT NULL，正文)
-- status (TINYINT NOT NULL DEFAULT 1，1=已发布 0=草稿)
-- created_at (DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP)
-- updated_at (DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP)

-- TODO 2: 照着写出 comments（评论表），包含字段：
create table if not exists comments(
    id bigint primary key auto_increment comment '自增主键',
    post_id bigint not null comment '帖子id',
    user_id bigint not null comment '评论人id',
    content varchar(500) not null comment '评论内容',
    created_at datetime not null default current_timestamp
);
-- id (BIGINT 自增主键)
-- post_id (BIGINT NOT NULL，帖子ID)
-- user_id (BIGINT NOT NULL，评论人ID)
-- content (VARCHAR(500) NOT NULL，评论内容)
-- created_at (DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP)

