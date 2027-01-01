package todo.service;

import todo.model.*;
import todo.repository.*;
import java.time.*;
import java.util.*;

public record OverdueTask(String listName, Task task) {}
