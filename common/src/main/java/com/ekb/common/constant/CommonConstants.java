package com.ekb.common.constant;

/**
 * 通用常量
 */
public interface CommonConstants {

    /** 请求头:JWT Token */
    String HEADER_AUTH = "Authorization";
    /** Token 前缀 */
    String TOKEN_PREFIX = "Bearer ";
    /** 请求头:透传用户ID(网关→服务) */
    String HEADER_USER_ID = "X-User-Id";
    /** 请求头:透传用户名 */
    String HEADER_USERNAME = "X-Username";
    /** 请求头:透传真实姓名 */
    String HEADER_REAL_NAME = "X-Real-Name";
    /** 请求头:透传部门ID */
    String HEADER_DEPT_ID = "X-Dept-Id";
    /** 请求头:透传权限标识(逗号分隔) */
    String HEADER_PERMS = "X-Perms";

    /** 数据权限:全部 */
    Integer DATA_SCOPE_ALL = 1;
    /** 数据权限:本部门 */
    Integer DATA_SCOPE_DEPT = 2;
    /** 数据权限:本部门及以下 */
    Integer DATA_SCOPE_DEPT_AND_CHILD = 3;
    /** 数据权限:本人 */
    Integer DATA_SCOPE_SELF = 4;

    /** 超级管理员角色编码 */
    String ROLE_ADMIN = "admin";

    String UTF8 = "UTF-8";
}
