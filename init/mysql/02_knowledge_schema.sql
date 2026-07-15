-- EnterpriseKB 知识库
CREATE DATABASE IF NOT EXISTS ekb_knowledge DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ekb_knowledge;

-- 知识空间
DROP TABLE IF EXISTS kb_workspace;
CREATE TABLE kb_workspace (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    name        VARCHAR(100) NOT NULL COMMENT '空间名称',
    description VARCHAR(500) DEFAULT NULL COMMENT '描述',
    owner_id    BIGINT       NOT NULL COMMENT '拥有者ID',
    visibility  TINYINT      DEFAULT 1 COMMENT '可见性(1公开 2私有)',
    created_at  DATETIME     DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识空间';

-- 空间成员
DROP TABLE IF EXISTS kb_workspace_member;
CREATE TABLE kb_workspace_member (
    id           BIGINT  NOT NULL AUTO_INCREMENT,
    workspace_id BIGINT  NOT NULL,
    user_id      BIGINT  NOT NULL,
    role         TINYINT DEFAULT 3 COMMENT '1拥有者 2编辑者 3查看者',
    joined_at    DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_ws_user (workspace_id, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='空间成员';

-- 分类(树形)
DROP TABLE IF EXISTS kb_category;
CREATE TABLE kb_category (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    workspace_id BIGINT      NOT NULL,
    parent_id   BIGINT       DEFAULT 0,
    name        VARCHAR(100) NOT NULL,
    sort        INT          DEFAULT 0,
    created_at  DATETIME     DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分类';

-- 文档
DROP TABLE IF EXISTS kb_document;
CREATE TABLE kb_document (
    id           BIGINT        NOT NULL AUTO_INCREMENT,
    workspace_id BIGINT        NOT NULL,
    category_id  BIGINT        DEFAULT NULL,
    title        VARCHAR(200)  NOT NULL COMMENT '标题',
    content      LONGTEXT       COMMENT '正文(纯文本/Markdown)',
    summary      VARCHAR(1000) DEFAULT NULL COMMENT 'AI摘要',
    file_path    VARCHAR(500)  DEFAULT NULL COMMENT 'MinIO原文路径',
    file_type    VARCHAR(20)   DEFAULT NULL COMMENT '文件类型',
    status       TINYINT       DEFAULT 0 COMMENT '0草稿 1已发布',
    author_id    BIGINT        NOT NULL,
    view_count   INT           DEFAULT 0,
    like_count   INT           DEFAULT 0,
    version      INT           DEFAULT 1,
    vector_status TINYINT      DEFAULT 0 COMMENT '向量化状态(0未处理 1处理中 2完成 3失败)',
    created_at   DATETIME      DEFAULT CURRENT_TIMESTAMP,
    updated_at   DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_ws (workspace_id),
    KEY idx_cat (category_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文档';

-- 文档版本
DROP TABLE IF EXISTS kb_doc_version;
CREATE TABLE kb_doc_version (
    id          BIGINT   NOT NULL AUTO_INCREMENT,
    doc_id      BIGINT   NOT NULL,
    version_no  INT      NOT NULL,
    content     LONGTEXT,
    modifier_id BIGINT   NOT NULL,
    created_at  DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_doc (doc_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文档版本';

-- 标签
DROP TABLE IF EXISTS kb_label;
CREATE TABLE kb_label (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    workspace_id BIGINT      NOT NULL,
    name        VARCHAR(50)  NOT NULL,
    color       VARCHAR(20)  DEFAULT 'blue',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='标签';

-- 文档-标签
DROP TABLE IF EXISTS kb_doc_label;
CREATE TABLE kb_doc_label (
    doc_id  BIGINT NOT NULL,
    label_id BIGINT NOT NULL,
    PRIMARY KEY (doc_id, label_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文档标签关联';

-- 收藏
DROP TABLE IF EXISTS kb_favorite;
CREATE TABLE kb_favorite (
    user_id BIGINT NOT NULL,
    doc_id  BIGINT NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id, doc_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏';

-- 通知
DROP TABLE IF EXISTS kb_notice;
CREATE TABLE kb_notice (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    user_id    BIGINT       NOT NULL,
    type       VARCHAR(30)  DEFAULT NULL COMMENT '通知类型',
    title      VARCHAR(200) DEFAULT NULL,
    content    VARCHAR(500) DEFAULT NULL,
    is_read    TINYINT       DEFAULT 0,
    related_id BIGINT       DEFAULT NULL,
    created_at DATETIME     DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知';

-- AI 对话历史
DROP TABLE IF EXISTS kb_ai_chat_history;
CREATE TABLE kb_ai_chat_history (
    id           BIGINT   NOT NULL AUTO_INCREMENT,
    user_id      BIGINT   NOT NULL,
    workspace_id BIGINT   DEFAULT NULL,
    session_id   VARCHAR(64) NOT NULL,
    role         VARCHAR(20) NOT NULL COMMENT 'USER/ASSISTANT',
    content      TEXT,
    created_at   DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_session (session_id),
    KEY idx_user_ws (user_id, workspace_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI对话历史';

-- 初始知识空间
INSERT INTO kb_workspace (id, name, description, owner_id, visibility) VALUES
(1, '默认知识库', '团队共享知识空间', 1, 1);
INSERT INTO kb_workspace_member (workspace_id, user_id, role) VALUES (1, 1, 1);
