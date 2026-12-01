package com.ticketSystem.infra.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ticketSystem.application.port.data.ticket.CommentRepository;
import com.ticketSystem.application.port.data.ticket.TicketRepository;
import com.ticketSystem.application.port.data.user.UserCredentialsRepository;
import com.ticketSystem.application.port.data.user.UserRepository;
import com.ticketSystem.application.port.id.IdGenerator;
import com.ticketSystem.application.port.security.PasswordManager;
import com.ticketSystem.infra.data.auth.DefaultUserCredentialsRepository;
import com.ticketSystem.infra.data.auth.jpa.mapper.UserCredentialsJpaMapper;
import com.ticketSystem.infra.data.auth.jpa.repository.UserCredentialsJpaRepository;
import com.ticketSystem.infra.data.ticket.DefaultCommentRepository;
import com.ticketSystem.infra.data.ticket.DefaultTicketRepository;
import com.ticketSystem.infra.data.ticket.jpa.mapper.CommentJpaMapper;
import com.ticketSystem.infra.data.ticket.jpa.mapper.TicketJpaMapper;
import com.ticketSystem.infra.data.ticket.jpa.repository.CommentJpaRepository;
import com.ticketSystem.infra.data.ticket.jpa.repository.TicketJpaRepository;
import com.ticketSystem.infra.data.user.DefaultUserRepository;
import com.ticketSystem.infra.data.user.jpa.mapper.UserJpaMapper;
import com.ticketSystem.infra.data.user.jpa.repository.UserJpaRepository;
import com.ticketSystem.infra.id.UlidManager;
import com.ticketSystem.infra.security.BCryptPasswordManager;

@Configuration
public class PortConfig
{
    @Bean
    public UlidManager ulidManager()
    {
        return new UlidManager();
    }

    @Bean
    public IdGenerator idGenerator(UlidManager ulidManager)
    {
        return ulidManager;
    }

    @Bean
    public UserRepository userRepository(
        UserJpaRepository jpaRepository,
        UserJpaMapper mapper
    ) {
        return new DefaultUserRepository(jpaRepository, mapper);
    }

    @Bean
    public UserJpaMapper userJpaMapper(UlidManager ulidManager)
    {
        return new UserJpaMapper(ulidManager);
    }

    @Bean
    public UserCredentialsRepository userCredentialsRepository(
        UserCredentialsJpaRepository jpaRepository,
        UserCredentialsJpaMapper mapper
    ) {
        return new DefaultUserCredentialsRepository(jpaRepository, mapper);
    }

    @Bean
    public UserCredentialsJpaMapper userCredentialsJpaMapper(UlidManager ulidManager)
    {
        return new UserCredentialsJpaMapper(ulidManager);
    }

    @Bean
    public PasswordManager passwordManager()
    {
        return new BCryptPasswordManager();
    }

    @Bean
    public CommentRepository commentRepository(
        CommentJpaRepository jpaRepository,
        CommentJpaMapper mapper
    ) {
        return new DefaultCommentRepository(jpaRepository, mapper);
    }

    @Bean
    public CommentJpaMapper commentJpaMapper(UlidManager ulidManager, UserJpaMapper userjpaMapper)
    {
        return new CommentJpaMapper(ulidManager, userjpaMapper);
    }

    @Bean
    public TicketRepository ticketRepository(
        TicketJpaRepository jpaRepository,
        CommentJpaRepository commentJpaRepository,
        TicketJpaMapper jpaMapper
    ) {
        return new DefaultTicketRepository(jpaRepository, commentJpaRepository, jpaMapper);
    }

    @Bean
    public TicketJpaMapper ticketJpaMapper(
        UlidManager ulidManager,
        UserJpaMapper userJpaMapper,
        CommentJpaMapper commentJpaMapper
    ) {
        return new TicketJpaMapper(ulidManager, userJpaMapper, commentJpaMapper);
    }
}
