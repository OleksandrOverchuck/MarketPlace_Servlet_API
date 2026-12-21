package pl.jollycart.domain;
import org.junit.jupiter.api.Test;
import pl.jollycart.user.AccountStatus;
import static org.junit.jupiter.api.Assertions.*;
class AccountStatusTest { @Test void hasActiveAndBannedStates() { assertNotNull(AccountStatus.valueOf("ACTIVE")); assertNotNull(AccountStatus.valueOf("BANNED")); } }
