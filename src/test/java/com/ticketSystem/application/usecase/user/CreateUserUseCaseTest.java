
package com.ticketSystem.application.usecase.user;

import java.util.Optional;
import java.util.function.Supplier;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ticketSystem.application.port.data.transaction.TransactionExecutor;
import com.ticketSystem.application.port.data.user.UserCredentialsRepository;
import com.ticketSystem.application.port.data.user.UserRepository;
import com.ticketSystem.application.port.id.IdGenerator;
import com.ticketSystem.application.port.security.PasswordManager;
import com.ticketSystem.application.usecase.user.create.CreateUserInput;
import com.ticketSystem.application.usecase.user.create.CreateUserUseCase;
import com.ticketSystem.application.usecase.user.create.exception.AdminAlreadyExists;
import com.ticketSystem.application.usecase.user.create.exception.EmailAlreadyExists;
import com.ticketSystem.application.usecase.user.create.exception.UnauthorizedUserCreation;
import com.ticketSystem.domain.auth.UserCredentials;
import com.ticketSystem.domain.user.Department;
import com.ticketSystem.domain.user.Role;
import com.ticketSystem.domain.user.User;
import com.ticketSystem.domain.user.UserBuilder;
import com.ticketSystem.shared.exception.ResourceNotFound;

public class CreateUserUseCaseTest
{
    @Mock IdGenerator idGenerator;
    @Mock UserRepository userRepository;
    @Mock UserCredentialsRepository userCredentialsRepository;
    @Mock PasswordManager passwordManager;
    @Mock TransactionExecutor transactionExecutor;

    CreateUserUseCase useCase;

    @BeforeEach
    void setup()
    {
        MockitoAnnotations.openMocks(this);

        when(transactionExecutor.execute(any()))
            .thenAnswer(invocation -> {
                Supplier<?> operation = invocation.getArgument(0);
                return operation.get();
            });

        useCase = new CreateUserUseCase(
            idGenerator,
            userRepository,
            userCredentialsRepository,
            passwordManager,
            transactionExecutor
        );
    }

    CreateUserInput buildValidInput()
    {
        return new CreateUserInput(
            "John Doe",
            "john.doe@example.com",
            "password",
            Role.REQUESTER,
            Department.IT,
            null
        );
    }

    CreateUserInput buildTechnicianInput(String requesterId)
    {
        return new CreateUserInput(
            "John Doe",
            "john.doe@example.com",
            "password",
            Role.TECHNICIAN,
            Department.IT,
            requesterId
        );
    }

    User buildUser(String id, Role role)
    {
        return UserBuilder.of()
            .id(id)
            .name("Requester")
            .email("requester@example.com")
            .role(role)
            .department(Department.IT)
            .build();
    }

    @Test
    void should_CreateUser_When_ValidDataIsProvided()
    {
        CreateUserInput input = buildValidInput();

        when(userRepository.existsByEmail(input.email())).thenReturn(false);
        when(idGenerator.generateId()).thenReturn("123");
        when(passwordManager.hash(input.password())).thenReturn("hashed-password");

        User user = useCase.execute(input);

        assertThat(user).isNotNull();
        assertThat(user.getId()).isEqualTo("123");
        assertThat(user.getName()).isEqualTo("John Doe");
        assertThat(user.getEmail()).isEqualTo("john.doe@example.com");
        assertThat(user.getRole()).isEqualTo(Role.REQUESTER);
        assertThat(user.getDepartment()).isEqualTo(Department.IT);

        verify(userRepository).save(user);
        verify(userCredentialsRepository).save(
            argThat(credentials ->
                credentials.getUserId().equals("123")
                    && credentials.getHashedPassword().equals("hashed-password")
            )
        );
        verify(passwordManager).hash(input.password());
    }

    @Test
    void should_CreateTechnician_When_RequesterIsAdmin()
    {
        CreateUserInput input = buildTechnicianInput("admin-id");
        User admin = buildUser("admin-id", Role.ADMIN);

        when(userRepository.findById("admin-id")).thenReturn(Optional.of(admin));
        when(userRepository.existsByEmail(input.email())).thenReturn(false);
        when(idGenerator.generateId()).thenReturn("123");
        when(passwordManager.hash(input.password())).thenReturn("hashed-password");

        User user = useCase.execute(input);

        assertThat(user.getRole()).isEqualTo(Role.TECHNICIAN);
        assertThat(user.getId()).isEqualTo("123");

        verify(userRepository).findById("admin-id");
        verify(userRepository).save(user);
        verify(userCredentialsRepository).save(any(UserCredentials.class));
    }

    @Test
    void should_Throw_When_AdminAlreadyExists()
    {
        CreateUserInput input = new CreateUserInput(
            "Administrator",
            "admin@example.com",
            "password",
            Role.ADMIN,
            Department.IT,
            null
        );

        when(userRepository.existsAdmin()).thenReturn(true);

        assertThatThrownBy(() -> useCase.execute(input))
            .isInstanceOf(AdminAlreadyExists.class);

        verify(userRepository, never()).save(any(User.class));
        verify(userCredentialsRepository, never()).save(any(UserCredentials.class));
        verify(userRepository, never()).existsByEmail(anyString());
        verify(idGenerator, never()).generateId();
        verify(passwordManager, never()).hash(anyString());
    }

    @Test
    void should_Throw_When_TechnicianIsCreatedWithoutRequesterId()
    {
        CreateUserInput input = buildTechnicianInput(null);

        assertThatThrownBy(() -> useCase.execute(input))
            .isInstanceOf(UnauthorizedUserCreation.class);

        verify(userRepository, never()).findById(anyString());
        verify(userRepository, never()).save(any(User.class));
        verify(userCredentialsRepository, never()).save(any(UserCredentials.class));
        verify(idGenerator, never()).generateId();
        verify(passwordManager, never()).hash(anyString());
    }

    @Test
    void should_Throw_When_RequesterDoesNotExist()
    {
        CreateUserInput input = buildTechnicianInput("requester-id");

        when(userRepository.findById("requester-id")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.execute(input))
            .isInstanceOf(ResourceNotFound.class);

        verify(userRepository, never()).save(any(User.class));
        verify(userCredentialsRepository, never()).save(any(UserCredentials.class));
        verify(idGenerator, never()).generateId();
        verify(passwordManager, never()).hash(anyString());
    }

    @Test
    void should_Throw_When_RequesterIsNotAdmin()
    {
        CreateUserInput input = buildTechnicianInput("requester-id");
        User requester = buildUser("requester-id", Role.REQUESTER);

        when(userRepository.findById("requester-id"))
            .thenReturn(Optional.of(requester));

        assertThatThrownBy(() -> useCase.execute(input))
            .isInstanceOf(UnauthorizedUserCreation.class);

        verify(userRepository, never()).save(any(User.class));
        verify(userCredentialsRepository, never()).save(any(UserCredentials.class));
        verify(idGenerator, never()).generateId();
        verify(passwordManager, never()).hash(anyString());
    }

    @Test
    void should_Throw_When_EmailAlreadyExists()
    {
        CreateUserInput input = buildValidInput();

        when(userRepository.existsByEmail(input.email())).thenReturn(true);

        assertThatThrownBy(() -> useCase.execute(input))
            .isInstanceOf(EmailAlreadyExists.class);

        verify(userRepository, never()).save(any(User.class));
        verify(userCredentialsRepository, never()).save(any(UserCredentials.class));
        verify(idGenerator, never()).generateId();
        verify(passwordManager, never()).hash(anyString());
    }
}
