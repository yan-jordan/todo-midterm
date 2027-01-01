package todo.service;

import todo.model.*;
import todo.port.*;

public final class AccountService {
    private final UserRepository users;
    private User current;

    public AccountService(UserRepository users) {
        this.users = users;
    }

    public void register(String username, String password) {
        String name = username.strip();
        if (name.isEmpty()) throw new IllegalArgumentException("نام کاربری الزامی است");
        if (password.isBlank() || password.codePointCount(0, password.length()) < 8)
            throw new IllegalArgumentException("رمز باید حداقل ۸ نویسه باشد");
        if (users.findByName(name).isPresent()) throw new IllegalArgumentException("نام کاربری تکراری است");
        PasswordHash hash = PasswordHash.create(password);
        users.save(new User(users.nextId(), name, hash));
    }

    public void login(String username, String password) {
        current = null;
        current = users.findByName(username.strip()).filter(u -> u.password().matches(password))
                .orElseThrow(() -> new IllegalArgumentException("نام کاربری یا رمز نادرست است"));
    }

    public void logout() { current = null; }

    public int owner() {
        if (current == null) throw new IllegalArgumentException("ابتدا وارد شوید");
        return current.id();
    }
}
