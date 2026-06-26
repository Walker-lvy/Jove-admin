package com.jove.system.api;

import lombok.Data;

import java.util.List;

public interface IUserLookup {

    List<Long> allActiveUserIds();

    List<Long> activeUserIdsByDeptIds(List<Long> deptIds);

    List<UserSimple> batchUserInfo(List<Long> userIds);

    @Data
    class UserSimple {
        private Long userId;
        private String username;
        private String nickname;
        private Long deptId;
        private String deptName;
    }
}
