package top.leafage.common.logging.constants;

public class LoggingConstant {

    public static final String INSERT_SQL = """
            INSERT INTO operation_logs
                (id, module, action, target_id, params, response, status, duration, message, operated_by, operated_date)
            VALUES
                (nextval('operation_logs_seq'), ?, ?, ?, CAST(? AS jsonb), ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)
            """;
}
