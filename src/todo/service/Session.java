package todo.service;

import todo.model.*;
import todo.repository.*;
import java.time.*;
import java.util.*;

public class Session {
    private Long userId;
    public boolean isLoggedIn() { return userId != null; }
    void start(long id) { userId = id; }
    public void end() { userId = null; }
    long requireUser() {
        if (userId == null) throw new AppException("Please log in first");
        return userId;
    }
}
