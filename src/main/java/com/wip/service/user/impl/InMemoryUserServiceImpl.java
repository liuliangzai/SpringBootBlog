package com.wip.service.user.impl;

import com.wip.constant.ErrorConstant;
import com.wip.exception.BusinessException;
import com.wip.model.UserDomain;
import com.wip.service.user.UserService;
import com.wip.utils.TaleUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 内存用户服务实现类
 */
@Service
public class InMemoryUserServiceImpl implements UserService {

    private static final Map<Integer, UserDomain> USERS = new ConcurrentHashMap<>();
    private static final AtomicInteger ID_GENERATOR = new AtomicInteger(1);

    // 初始化默认用户数据
    static {
        UserDomain admin = new UserDomain();
        admin.setUid(ID_GENERATOR.getAndIncrement());
        admin.setUsername("admin");
        // 密码为 admin
        admin.setPassword(TaleUtils.MD5encode("admin" + "admin"));
        admin.setEmail("admin@example.com");
        admin.setScreenName("管理员");
        admin.setCreated((int) (System.currentTimeMillis() / 1000));
        // 移除setModified方法调用，因为UserDomain类中没有该方法
        // 移除setType方法调用，因为UserDomain类中没有该方法
        // 移除setStatus方法调用，因为UserDomain类中没有该方法
        // 移除setActivateCode方法调用，因为UserDomain类中没有该方法
        USERS.put(admin.getUid(), admin);
    }

    @Override
    public UserDomain login(String username, String password) {
        if (StringUtils.isBlank(username) || StringUtils.isBlank(password))
            throw BusinessException.withErrorCode(ErrorConstant.Auth.USERNAME_PASSWORD_IS_EMPTY);

        String pwd = TaleUtils.MD5encode(username + password);
        for (UserDomain user : USERS.values()) {
            if (username.equals(user.getUsername()) && pwd.equals(user.getPassword())) {
                return user;
            }
        }
        throw BusinessException.withErrorCode(ErrorConstant.Auth.USERNAME_PASSWORD_ERROR);
    }

    @Override
    public UserDomain getUserInfoById(Integer uid) {
        return USERS.get(uid);
    }

    @Override
    public int updateUserInfo(UserDomain user) {
        if (null == user.getUid())
            throw BusinessException.withErrorCode("用户编号不能为空");

        UserDomain existing = USERS.get(user.getUid());
        if (existing != null) {
            if (StringUtils.isNotBlank(user.getUsername())) {
                existing.setUsername(user.getUsername());
            }
            if (StringUtils.isNotBlank(user.getPassword())) {
                existing.setPassword(user.getPassword());
            }
            if (StringUtils.isNotBlank(user.getEmail())) {
                existing.setEmail(user.getEmail());
            }
            if (StringUtils.isNotBlank(user.getScreenName())) {
                existing.setScreenName(user.getScreenName());
            }
            // 移除setModified方法调用，因为UserDomain类中没有该方法

            USERS.put(existing.getUid(), existing);
            return 1;
        }
        return 0;
    }
}