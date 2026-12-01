package com.ticketSystem.infra.bootstrap;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.ticketSystem.application.port.data.user.UserRepository;
import com.ticketSystem.application.usecase.user.create.CreateUserInput;
import com.ticketSystem.application.usecase.user.create.CreateUserUseCase;
import com.ticketSystem.domain.user.Role;
import com.ticketSystem.infra.bootstrap.properties.InitialAdminProperties;

@Component
public class InitialAdminInitializer implements ApplicationRunner
{
    private final InitialAdminProperties adminProperties;
    private final UserRepository userRepository;
    private final CreateUserUseCase createUserUseCase;

    public InitialAdminInitializer(
        InitialAdminProperties properties,
        UserRepository userRepository,
        CreateUserUseCase createUserUseCase
    ) {
        this.adminProperties = properties;
        this.userRepository = userRepository;
        this.createUserUseCase = createUserUseCase;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args)
    {
        if (!userRepository.existsAdmin())
        {
            createUserUseCase.execute(
                new CreateUserInput(
                    adminProperties.name(),
                    adminProperties.email(),
                    adminProperties.password(),
                    Role.ADMIN,
                    adminProperties.department(),
                    null
                )
            );
        }

    }

}
