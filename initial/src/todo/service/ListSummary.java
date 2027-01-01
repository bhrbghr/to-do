package todo.service;

import todo.model.*;
import java.time.*;
import java.util.*;

public record ListSummary(long id, String name, long remaining) {}
