package by.bsuir.finexchange.model;

import java.util.Set;

public class AdminUser extends AbstractUser {
    private static final long serialVersionUID = 1L;
    private final int accessLevel;

    public AdminUser(long id, String username, String fullName, int accessLevel) {
        super(id, username, fullName, Role.ADMIN);
        this.accessLevel = accessLevel;
    }

    public int getAccessLevel() { return accessLevel; }

    @Override
    public Set<String> getPermissions() {
        return Set.of("ALL", "MANAGE_USERS", "MANAGE_TARIFFS", "VIEW_AUDIT_LOGS");
    }
}
