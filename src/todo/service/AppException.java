package todo.service;

import todo.model.*;
import todo.repository.*;
import java.time.*;
import java.util.*;

public class AppException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    public AppException(String message) { super(message); }
    static AppException notFound() { return new AppException("Item not found"); }
}
