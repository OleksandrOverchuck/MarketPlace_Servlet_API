package pl.jollycart.auth;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import pl.jollycart.auth.dto.RegisterRequest;
import pl.jollycart.support.DbTestSupport;
import pl.jollycart.user.UserDao;

class RegistrationServiceTest {
    private final UserDao users = mock(UserDao.class);
    private final PendingRegistrationDao pending = mock(PendingRegistrationDao.class);
    private final PasswordHasher hasher = mock(PasswordHasher.class);
    private final EmailService email = mock(EmailService.class);
    private final RegistrationService service = new RegistrationService(users, pending, hasher, email, 6);

    @Test void rejectsDifferentPasswordConfirmationBeforeDatabaseWork() {
        assertThrows(IllegalArgumentException.class, () -> service.startRegistration(
                new RegisterRequest("tester", "t@example.com", "password123", "different")));
        verifyNoInteractions(users, pending, hasher, email);
    }

    @Test void rejectsEmailAlreadyRegistered() {
        when(users.existsByEmail("t@example.com")).thenReturn(true);
        try (MockedStatic<pl.jollycart.db.Db> ignored = DbTestSupport.mockTransactions()) {
            assertThrows(IllegalArgumentException.class, () -> service.startRegistration(
                    new RegisterRequest("tester", "t@example.com", "password123", "password123")));
        }
        verify(users).existsByEmail("t@example.com");
        verifyNoInteractions(email);
    }

    @Test void startsRegistrationWithTrimmedIdentityAndSendsSixDigitCode() {
        when(users.existsByEmail("t@example.com")).thenReturn(false);
        when(users.existsByNickname("tester")).thenReturn(false);
        when(pending.existsByNicknameAndEmailNot("tester", "t@example.com")).thenReturn(false);
        when(pending.findByEmail("t@example.com")).thenReturn(Optional.empty());
        when(hasher.encode(anyString())).thenReturn("bcrypt-hash");

        try (MockedStatic<pl.jollycart.db.Db> ignored = DbTestSupport.mockTransactions()) {
            var response = service.startRegistration(
                    new RegisterRequest(" tester ", " t@example.com ", "password123", "password123"));
            assertEquals("t@example.com", response.email());
            assertEquals(600L, response.codeValidSeconds());
            assertEquals(60L, response.resendCooldownSeconds());
        }

        org.mockito.ArgumentCaptor<String> code = org.mockito.ArgumentCaptor.forClass(String.class);
        verify(email).sendVerificationCode(eq("t@example.com"), code.capture(), eq(10L));
        assertTrue(code.getValue().matches("\\d{6}"));
        verify(pending).insert(eq("t@example.com"), eq("tester"), eq("bcrypt-hash"),
                eq("bcrypt-hash"), any(LocalDateTime.class), any(LocalDateTime.class));
    }

    @Test void incrementsAttemptsWhenVerificationCodeIsWrong() {
        PendingRegistration row = new PendingRegistration(7L, "t@example.com", "tester", "pw-hash", "code-hash",
                LocalDateTime.now().plusMinutes(5), LocalDateTime.now().minusMinutes(2), 1, LocalDateTime.now());
        when(pending.findByEmail("t@example.com")).thenReturn(Optional.of(row));
        when(hasher.matches("111111", "code-hash")).thenReturn(false);

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> service.verify(" t@example.com ", "111111"));
        assertTrue(error.getMessage().contains("Pozostało prób: 3"));
        verify(pending).updateAttempts(7L, 2);
        verifyNoInteractions(users);
    }

    @Test void rejectsVerificationWhenPendingRegistrationIsMissing() {
        when(pending.findByEmail("missing@example.com")).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> service.verify("missing@example.com", "123456"));
        verifyNoInteractions(users, hasher);
    }
}
