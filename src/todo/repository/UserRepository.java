package todo.repository;

import todo.model.*;
import java.util.*;

public interface UserRepository {
    long nextId();
    void save(User user);
    Optional<User> findByUsername(String username);
}
