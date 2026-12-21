package pl.jollycart.web;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;

import pl.jollycart.admin.*;
import pl.jollycart.auth.*;
import pl.jollycart.category.*;
import pl.jollycart.dispute.*;
import pl.jollycart.file.*;
import pl.jollycart.image.*;
import pl.jollycart.job.*;
import pl.jollycart.message.*;
import pl.jollycart.notification.*;
import pl.jollycart.offer.*;
import pl.jollycart.payment.*;
import pl.jollycart.rating.*;
import pl.jollycart.user.*;

/** Parity coverage: every endpoint registered by the Servlet API handlers is checked. */
class RouteParityTest {
    private static final Router ROUTER = buildRouter();

    private static Router buildRouter() {
        Router r = new Router();
        new MessageHandlers(mock(MessageService.class)).routes(r);
        new ConversationHandlers(mock(ConversationService.class)).routes(r);
        new AuthHandlers(mock(AuthService.class), mock(RegistrationService.class)).routes(r);
        new GoogleLoginHandlers(mock(GoogleOAuth.class), mock(AuthService.class), "http://localhost").routes(r);
        new JobApplicationHandlers(mock(JobApplicationService.class)).routes(r);
        new NotificationHandlers(mock(NotificationService.class)).routes(r);
        new DisputeHandlers(mock(DisputeService.class)).routes(r);
        new PaymentWebhookHandlers(mock(OrderService.class), "test-secret").routes(r);
        new OrderHandlers(mock(OrderService.class)).routes(r);
        new SellerAccountHandlers(mock(SellerAccountService.class)).routes(r);
        new UserHandlers(mock(UserService.class), mock(PasswordService.class), mock(FileService.class),
                mock(ImageFileValidator.class), mock(UserDao.class)).routes(r);
        new OfferImageHandlers(mock(OfferImageService.class), mock(FileService.class)).routes(r);
        new UserProfileHandlers(mock(UserRatingService.class)).routes(r);
        new CategoryHandlers(mock(CategoryService.class)).routes(r);
        new OfferHandlers(mock(OfferService.class)).routes(r);
        new AdminHandlers(mock(AdminService.class), mock(AuditService.class)).routes(r);
        new ModerationHandlers(mock(ModerationService.class)).routes(r);
        return r;
    }

    static Stream<Arguments> registeredEndpoints() {
        return Stream.of(
            Arguments.of("POST", "/api/conversations/{conversationId}/messages"),
            Arguments.of("GET", "/api/conversations/{conversationId}/messages"),
            Arguments.of("POST", "/api/conversations/{conversationId}/messages/attachments"),
            Arguments.of("GET", "/api/conversations/{conversationId}/messages/{messageId}/attachment"),
            Arguments.of("POST", "/api/conversations"),
            Arguments.of("GET", "/api/conversations"),
            Arguments.of("GET", "/api/conversations/{id}"),
            Arguments.of("POST", "/api/auth/register"),
            Arguments.of("POST", "/api/auth/verify-email"),
            Arguments.of("POST", "/api/auth/resend-code"),
            Arguments.of("POST", "/api/auth/login"),
            Arguments.of("GET", "/api/auth/me"),
            Arguments.of("POST", "/api/auth/logout"),
            Arguments.of("GET", "/oauth2/authorization/google"),
            Arguments.of("GET", "/login/oauth2/code/google"),
            Arguments.of("POST", "/api/job-applications/offers/{offerId}"),
            Arguments.of("GET", "/api/job-applications/me"),
            Arguments.of("GET", "/api/job-applications/offers/{offerId}"),
            Arguments.of("POST", "/api/job-applications/{applicationId}/cv"),
            Arguments.of("GET", "/api/notifications"),
            Arguments.of("GET", "/api/notifications/unread-count"),
            Arguments.of("PATCH", "/api/notifications/{id}/read"),
            Arguments.of("POST", "/api/notifications/read-all"),
            Arguments.of("POST", "/api/orders/{id}/dispute"),
            Arguments.of("GET", "/api/moderation/disputes"),
            Arguments.of("GET", "/api/moderation/disputes/open-count"),
            Arguments.of("GET", "/api/moderation/disputes/{id}"),
            Arguments.of("GET", "/api/moderation/disputes/{id}/images/{imageId}"),
            Arguments.of("POST", "/api/moderation/disputes/{id}/resolve"),
            Arguments.of("POST", "/api/payments/webhook"),
            Arguments.of("GET", "/api/orders/quote"),
            Arguments.of("GET", "/api/orders/purchases"),
            Arguments.of("GET", "/api/orders/sales"),
            Arguments.of("GET", "/api/orders/unread-count"),
            Arguments.of("POST", "/api/orders/mark-seen"),
            Arguments.of("POST", "/api/orders/checkout"),
            Arguments.of("POST", "/api/orders/{id}/cancel"),
            Arguments.of("POST", "/api/orders/{id}/sync"),
            Arguments.of("POST", "/api/orders/{id}/ship"),
            Arguments.of("POST", "/api/orders/{id}/received"),
            Arguments.of("POST", "/api/orders/{id}/confirm"),
            Arguments.of("POST", "/api/payments/seller/onboarding"),
            Arguments.of("POST", "/api/payments/seller/dashboard"),
            Arguments.of("POST", "/api/payments/seller/embedded-session"),
            Arguments.of("GET", "/api/payments/seller/status"),
            Arguments.of("GET", "/api/users/me"),
            Arguments.of("PUT", "/api/users/me"),
            Arguments.of("PUT", "/api/users/me/password"),
            Arguments.of("POST", "/api/users/me/avatar"),
            Arguments.of("DELETE", "/api/users/me/avatar"),
            Arguments.of("GET", "/api/users/avatar/{storedFileName}"),
            Arguments.of("POST", "/api/offers/{offerId}/images"),
            Arguments.of("GET", "/api/offers/{offerId}/images"),
            Arguments.of("GET", "/api/offers/images/{imageId}"),
            Arguments.of("DELETE", "/api/offers/images/{imageId}"),
            Arguments.of("GET", "/api/users/{id}/profile"),
            Arguments.of("PUT", "/api/users/{id}/rating"),
            Arguments.of("DELETE", "/api/users/{id}/rating"),
            Arguments.of("GET", "/api/categories"),
            Arguments.of("POST", "/api/offers"),
            Arguments.of("GET", "/api/offers"),
            Arguments.of("GET", "/api/offers/me"),
            Arguments.of("GET", "/api/offers/count"),
            Arguments.of("GET", "/api/offers/{id}"),
            Arguments.of("PUT", "/api/offers/{id}"),
            Arguments.of("DELETE", "/api/offers/{id}"),
            Arguments.of("DELETE", "/api/admin/users/{id}"),
            Arguments.of("PUT", "/api/admin/users/{id}/role"),
            Arguments.of("GET", "/api/admin/audit-log"),
            Arguments.of("GET", "/api/moderation/users"),
            Arguments.of("GET", "/api/moderation/users/{id}"),
            Arguments.of("POST", "/api/moderation/users/{id}/ban"),
            Arguments.of("POST", "/api/moderation/users/{id}/unban"),
            Arguments.of("GET", "/api/moderation/offers"),
            Arguments.of("DELETE", "/api/moderation/offers/{id}")
        );
    }

    @ParameterizedTest(name = "{0} {1} is registered")
    @MethodSource("registeredEndpoints")
    void everyHandlerEndpointIsRegistered(String method, String template) {
        String concretePath = template.replaceAll("\\{[^}]+}", "123");
        Router.Match match = ROUTER.match(method, concretePath);
        assertNotNull(match, method + " " + template + " should be registered");
        assertTrue(ROUTER.pathExists(concretePath));
    }
}
