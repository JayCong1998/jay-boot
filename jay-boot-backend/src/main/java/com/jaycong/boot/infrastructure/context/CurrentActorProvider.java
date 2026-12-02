package com.jaycong.boot.infrastructure.context;

import java.util.Optional;

/**
 * 当前操作人扩展接口，由宿主项目适配其认证体系。
 * 未登录时返回空值，不在基础设施中绑定业务用户模型。
 */
public interface CurrentActorProvider {

    Optional<Actor> currentActor();

    /** 基础设施需要的最小操作人信息。 */
    record Actor(Long userId, String username) {
    }
}
