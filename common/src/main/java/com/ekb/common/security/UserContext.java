package com.ekb.common.security;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserContext {

    private Long userId;
    private String username;
    private String realName;
    private Long deptId;
    private String perms;

    public boolean hasPerm(String perm) {
        return perms != null && perms.contains(perm);
    }
}
