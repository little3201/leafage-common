package top.leafage.common.logging.constants;

public class LoggingConstant {

    public static final String EXECUTE_SQL = "INSERT INTO operation_logs (module, action, target_id, params, response, status, duration, message, operator) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
}
