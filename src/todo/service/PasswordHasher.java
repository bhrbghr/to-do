package todo.service;

import todo.model.*;
import todo.repository.*;
import java.time.*;
import java.util.*;

public interface PasswordHasher {
    String hash(String password);
    boolean matches(String password, String hash);
}
