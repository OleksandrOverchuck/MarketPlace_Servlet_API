package pl.jollycart.domain;
import org.junit.jupiter.api.Test;
import pl.jollycart.user.Role;
import static org.junit.jupiter.api.Assertions.*;
class RoleTest { @Test void distinguishesUserModeratorAndAdmin() { assertNotNull(Role.valueOf("USER")); assertNotNull(Role.valueOf("MODERATOR")); assertNotNull(Role.valueOf("ADMIN")); } }
