package todo.service;

import todo.model.*;
import todo.repository.*;
import java.time.*;
import java.util.*;

public class AuthService {
    private final UserRepository users;
    private final PasswordHasher hasher;
    private final Session session;
    public AuthService(UserRepository users, PasswordHasher hasher, Session session) {
        this.users = users; this.hasher = hasher; this.session = session;
    }
    public void register(String username, String password) {
        String name = username.strip();
        if (name.isEmpty() || password.isEmpty()) throw new AppException("Username and password are required");
        if (password.length() < 8) throw new AppException("Password must be at least 8 characters");
        if (users.findByUsername(name).isPresent()) throw new AppException("Username already exists");
        users.save(new User(users.nextId(), name, hasher.hash(password)));
    }
    public void login(String username, String password) {
        User user = users.findByUsername(username.strip())
            .filter(u -> hasher.matches(password, u.passwordHash()))
            .orElseThrow(() -> new AppException("Wrong username or password"));
        session.start(user.id());
    }
}
