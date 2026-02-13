package netJava2026_project_final_fn25657_version1;

import java.util.HashMap;
import java.util.Map;

public class TaskStore {

    public enum Status {
        FREE, TAKEN, DONE
    }

    public static class TaskInfo {
        public String id;
        public Status status;
        public String owner;
        public String result;

        public TaskInfo(String id) {
            this.id = id;
            this.status = Status.FREE;
            this.owner = null;
            this.result = null;
        }
    }

    private static final Map<String, TaskInfo> tasks = new HashMap<>();

    static {
        tasks.put("T1", new TaskInfo("T1"));
        tasks.put("T2", new TaskInfo("T2"));
        tasks.put("T3", new TaskInfo("T3"));
        tasks.put("T4", new TaskInfo("T4"));
    }

    public static synchronized String listTasks() {
        StringBuilder sb = new StringBuilder();
        for (TaskInfo t : tasks.values()) {
            sb.append(t.id)
              .append(" - ")
              .append(t.status)
              .append(t.owner != null ? (" (" + t.owner + ")") : "")
              .append("\n");
        }
        return sb.toString();
    }

    public static synchronized String takeTask(String taskId, String clientId) {
        TaskInfo t = tasks.get(taskId);
        if (t == null) return "No such task: " + taskId;
        if (t.status != Status.FREE) return "Task not free: " + taskId;
        t.status = Status.TAKEN;
        t.owner = clientId;
        return "Task taken: " + taskId + " by " + clientId;
    }

    public static synchronized String statusTask(String taskId) {
        TaskInfo t = tasks.get(taskId);
        if (t == null) return "No such task: " + taskId;
        return "Task " + taskId + " status: " + t.status +
               (t.owner != null ? (" (owner: " + t.owner + ")") : "") +
               (t.result != null ? (" result: " + t.result) : "");
    }

    public static synchronized String resultTask(String taskId, String clientId, String result) {
        TaskInfo t = tasks.get(taskId);
        if (t == null) return "No such task: " + taskId;
        if (t.status != Status.TAKEN) return "Task not in TAKEN state: " + taskId;
        if (t.owner == null || !t.owner.equals(clientId)) return "You are not owner of " + taskId;
        t.status = Status.DONE;
        t.result = result;
        return "Result stored for " + taskId;
    }
}

