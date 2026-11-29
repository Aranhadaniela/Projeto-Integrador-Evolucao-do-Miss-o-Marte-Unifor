package com.marte.server.service;

import com.marte.server.domain.User;
import com.marte.server.repository.UserRepository;
import com.marte.server.security.PasswordHasher;
import com.marte.server.web.dto.AuthResponse;
import com.marte.server.web.dto.LoginRequest;
import com.marte.server.web.dto.RegisterRequest;
import com.marte.server.web.error.UnauthorizedException;
import com.marte.server.web.error.UsernameAlreadyExistsException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class DefaultAuthServiceTest {

    private UserRepository users;
    private PasswordHasher hasher;
    private DefaultAuthService service;

    private static User withId(User u) {
        try {
            var f = User.class.getDeclaredField("id");
            f.setAccessible(true);
            f.set(u, 1L);
            return u;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    @BeforeEach
    void setUp() {
        users = mock(UserRepository.class);
        hasher = new PasswordHasher() { // dubla simples e deterministica
            public String hash(String raw) { return "H(" + raw + ")"; }
            public boolean matches(String raw, String h) { return h.equals("H(" + raw + ")"); }
        };
        Clock clock = Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC);
        service = new DefaultAuthService(users, hasher, new FakeTokenService(), clock);
    }

    @Test
    void registraArmazenandoApenasOHash() {
        when(users.existsByUsername("ana")).thenReturn(false);
        when(users.saveAndFlush(any(User.class))).thenAnswer(i -> withId(i.getArgument(0)));

        AuthResponse r = service.register(new RegisterRequest("ana", "senha1234"));

        assertEquals("ana", r.username());
        verify(users).saveAndFlush(argThat(u -> u.getPasswordHash().equals("H(senha1234)")));
    }

    @Test
    void recusaNomeDuplicado() {
        when(users.existsByUsername("ana")).thenReturn(true);
        assertThrows(UsernameAlreadyExistsException.class, () -> service.register(new RegisterRequest("ana", "senha1234")));
        verify(users, never()).saveAndFlush(any());
    }

    @Test
    void corridaNaUnicidadeViraConflito() {
        when(users.existsByUsername("ana")).thenReturn(false);
        when(users.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException("dup"));
        assertThrows(UsernameAlreadyExistsException.class, () -> service.register(new RegisterRequest("ana", "senha1234")));
    }

    @Test
    void loginComSenhaCorreta() {
        when(users.findByUsername("ana")).thenReturn(Optional.of(withId(new User("ana", "H(senha1234)", Instant.now()))));
        assertEquals("ana", service.login(new LoginRequest("ana", "senha1234")).username());
    }

    @Test
    void loginComSenhaErradaOuUsuarioInexistenteDaMesmaMensagem() {
        when(users.findByUsername("ana")).thenReturn(Optional.of(withId(new User("ana", "H(senha1234)", Instant.now()))));
        when(users.findByUsername("zé")).thenReturn(Optional.empty());
        var e1 = assertThrows(UnauthorizedException.class, () -> service.login(new LoginRequest("ana", "errada")));
        var e2 = assertThrows(UnauthorizedException.class, () -> service.login(new LoginRequest("zé", "qualquer")));
        assertEquals(e1.getMessage(), e2.getMessage());
    }
}
