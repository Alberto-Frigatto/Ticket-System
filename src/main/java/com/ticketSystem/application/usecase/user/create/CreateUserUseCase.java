package com.ticketSystem.application.usecase.user.create;

import com.ticketSystem.application.port.data.transaction.TransactionExecutor;
import com.ticketSystem.application.port.data.user.UserCredentialsRepository;
import com.ticketSystem.application.port.data.user.UserRepository;
import com.ticketSystem.application.port.id.IdGenerator;
import com.ticketSystem.application.port.security.PasswordManager;
import com.ticketSystem.application.usecase.core.UseCase;
import com.ticketSystem.application.usecase.user.create.exception.AdminAlreadyExists;
import com.ticketSystem.application.usecase.user.create.exception.EmailAlreadyExists;
import com.ticketSystem.application.usecase.user.create.exception.UnauthorizedUserCreation;
import com.ticketSystem.domain.auth.UserCredentials;
import com.ticketSystem.domain.user.Role;
import com.ticketSystem.domain.user.User;
import com.ticketSystem.domain.user.UserBuilder;
import com.ticketSystem.shared.exception.ResourceNotFound;

public class CreateUserUseCase implements UseCase<CreateUserInput, User>
{
    private final IdGenerator idGenerator;
    private final UserRepository userRepository;
    private final UserCredentialsRepository userCredentialsRepository;
    private final PasswordManager passwordManager;
    private final TransactionExecutor transactionExecutor;

    public CreateUserUseCase(
        IdGenerator idGenerator,
        UserRepository userRepository,
        UserCredentialsRepository userCredentialsRepository,
        PasswordManager passwordManager,
        TransactionExecutor transactionExecutor
    ) {
        this.idGenerator = idGenerator;
        this.userRepository = userRepository;
        this.userCredentialsRepository = userCredentialsRepository;
        this.passwordManager = passwordManager;
        this.transactionExecutor = transactionExecutor;
    }

    @Override
    public User execute(CreateUserInput input)
    {
        return this.transactionExecutor.execute(() -> {
            this.ensureUserCanBeCreated(input);
            this.ensureEmailIsAvailable(input.email());

            User newUser =  UserBuilder.of()
                .id(idGenerator.generateId())
                .name(input.name())
                .email(input.email())
                .role(input.role())
                .department(input.department())
                .build();

            UserCredentials newUserCredentials = newUser.defineCredentials(
                passwordManager.hash(input.password())
            );

            this.userRepository.save(newUser);
            this.userCredentialsRepository.save(newUserCredentials);

            return newUser;
        });
    }

    private void ensureUserCanBeCreated(CreateUserInput input)
    {
        ensureAdminDoesNotExist(input.role());
        ensureAdminCanCreateTechnician(input);
    }

    private void ensureAdminDoesNotExist(Role role)
    {
        if (role == Role.ADMIN && userRepository.existsAdmin())
            throw new AdminAlreadyExists();
    }

    private void ensureAdminCanCreateTechnician(CreateUserInput input)
    {
        if (input.role() != Role.TECHNICIAN)
            return;

        if (input.adminId() == null)
            throw new UnauthorizedUserCreation();

        User admin = userRepository.findById(input.adminId())
            .orElseThrow(() -> new ResourceNotFound("Admin", input.adminId()));

        if (admin.getRole() != Role.ADMIN)
            throw new UnauthorizedUserCreation();
    }

    private void ensureEmailIsAvailable(String email)

    {
        if (this.userRepository.existsByEmail(email))
            throw new EmailAlreadyExists(email);
    }
}
