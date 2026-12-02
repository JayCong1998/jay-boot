package com.jaycong.boot.infrastructure.auth.context;

import com.jaycong.boot.infrastructure.context.CurrentActorProvider;
import java.util.Optional;
import org.springframework.stereotype.Component;

/** 将本项目登录上下文适配为基础设施操作人信息。 */
@Component
public class AuthCurrentActorProvider implements CurrentActorProvider {

    @Override
    public Optional<Actor> currentActor() {
        return LoginContext.currentPrincipal()
                .map(principal -> new Actor(principal.userId(), principal.username()));
    }
}
