package todo.service;

import todo.model.*;
import todo.repository.*;
import java.time.*;
import java.util.*;

public record ListSummary(long id, String name, long remaining) {}
