package com.jove.message.service.receiver;

import com.jove.system.api.IUserLookup;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class UserLookupGateway {

    @Autowired(required = false)
    private IUserLookup delegate;

    public List<Long> allActiveUserIds() {
        return delegate == null ? List.of() : delegate.allActiveUserIds();
    }

    public List<Long> activeUserIdsByDeptIds(List<Long> deptIds) {
        return delegate == null ? List.of() : delegate.activeUserIdsByDeptIds(deptIds);
    }

    public List<IUserLookup.UserSimple> batchUserInfo(List<Long> userIds) {
        return delegate == null ? List.of() : delegate.batchUserInfo(userIds);
    }
}
