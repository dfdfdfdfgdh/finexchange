package by.bsuir.finexchange.model;

import java.util.Set;

public class ClientUser extends AbstractUser {
    private static final long serialVersionUID = 1L;

    public ClientUser(long id, String username, String fullName) {
        super(id, username, fullName, Role.CLIENT);
    }

    @Override
    public Set<String> getPermissions() {
        return Set.of("VIEW_ACCOUNTS", "DEPOSIT", "WITHDRAW", "TRANSFER", "PLACE_ORDER", "CANCEL_ORDER", "VIEW_PORTFOLIO");
    }
}
