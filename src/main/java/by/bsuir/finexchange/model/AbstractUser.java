package by.bsuir.finexchange.model;

import java.io.Serializable;
import java.util.Set;

/** Базовый абстрактный класс пользователя системы (иерархия + сериализация). */
public abstract class AbstractUser implements Serializable {
    private static final long serialVersionUID = 1L;

    protected long id;
    protected String username;
    protected String fullName;
    protected Role role;

    protected AbstractUser(long id, String username, String fullName, Role role) {
        this.id = id;
        this.username = username;
        this.fullName = fullName;
        this.role = role;
    }

    public abstract Set<String> getPermissions();

    public long getId() { return id; }
    public String getUsername() { return username; }
    public String getFullName() { return fullName; }
    public Role getRole() { return role; }

    @Override
    public String toString() {
        return role + ":" + username + " (" + fullName + ")";
    }
}
