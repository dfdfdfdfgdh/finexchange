package by.bsuir.finexchange.model;

import java.util.Set;

public class BrokerUser extends AbstractUser {
    private static final long serialVersionUID = 1L;
    private final String licenseNumber;

    public BrokerUser(long id, String username, String fullName, String licenseNumber) {
        super(id, username, fullName, Role.BROKER);
        this.licenseNumber = licenseNumber;
    }

    public String getLicenseNumber() { return licenseNumber; }

    @Override
    public Set<String> getPermissions() {
        return Set.of("VIEW_QUOTES", "UPDATE_QUOTES", "MANAGE_LISTING", "VIEW_TRADES", "EXPORT_REPORTS");
    }
}
