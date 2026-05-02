package com.reconciliation.dao;

import com.reconciliation.model.ExceptionOrder;

import java.sql.SQLException;
import java.util.List;

public class ExceptionOrderDAO extends BaseDAO<ExceptionOrder> {
    
    private final ResultSetMapper<ExceptionOrder> mapper = rs -> {
        ExceptionOrder order = new ExceptionOrder();
        order.setId(rs.getLong("id"));
        order.setTransNo(rs.getString("trans_no"));
        order.setChannel(rs.getString("channel"));
        String typeStr = rs.getString("exception_type");
        if (typeStr != null) {
            order.setExceptionType(ExceptionOrder.ExceptionType.valueOf(typeStr));
        }
        String levelStr = rs.getString("exception_level");
        if (levelStr != null) {
            order.setExceptionLevel(ExceptionOrder.ExceptionLevel.valueOf(levelStr));
        }
        order.setExceptionDesc(rs.getString("exception_desc"));
        order.setAmount(rs.getBigDecimal("amount"));
        String statusStr = rs.getString("status");
        if (statusStr != null) {
            order.setStatus(ExceptionOrder.Status.valueOf(statusStr));
        }
        order.setBlockFlag(rs.getBoolean("block_flag"));
        order.setAlertSent(rs.getBoolean("alert_sent"));
        order.setCreateTime(rs.getTimestamp("create_time"));
        order.setUpdateTime(rs.getTimestamp("update_time"));
        return order;
    };
    
    public int insert(ExceptionOrder order) throws SQLException {
        String sql = "INSERT INTO exception_order " +
                "(trans_no, channel, exception_type, exception_level, exception_desc, " +
                "amount, status, block_flag, alert_sent) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        return executeUpdate(sql, 
                order.getTransNo(),
                order.getChannel(),
                order.getExceptionType() != null ? order.getExceptionType().name() : null,
                order.getExceptionLevel() != null ? order.getExceptionLevel().name() : null,
                order.getExceptionDesc(),
                order.getAmount(),
                order.getStatus() != null ? order.getStatus().name() : null,
                order.getBlockFlag(),
                order.getAlertSent());
    }
    
    public List<ExceptionOrder> findByStatus(ExceptionOrder.Status status) throws SQLException {
        String sql = "SELECT * FROM exception_order WHERE status = ? ORDER BY create_time DESC";
        return executeQueryForList(sql, mapper, status.name());
    }
    
    public List<ExceptionOrder> findByExceptionType(ExceptionOrder.ExceptionType type) throws SQLException {
        String sql = "SELECT * FROM exception_order WHERE exception_type = ? ORDER BY create_time DESC";
        return executeQueryForList(sql, mapper, type.name());
    }
    
    public List<ExceptionOrder> findUnblocked() throws SQLException {
        String sql = "SELECT * FROM exception_order WHERE block_flag = FALSE AND status = 'NEW' ORDER BY create_time DESC";
        return executeQueryForList(sql, mapper);
    }
    
    public List<ExceptionOrder> findAlertPending() throws SQLException {
        String sql = "SELECT * FROM exception_order WHERE alert_sent = FALSE AND exception_level IN ('CRITICAL', 'HIGH') ORDER BY create_time DESC";
        return executeQueryForList(sql, mapper);
    }
    
    public int updateStatus(Long id, ExceptionOrder.Status status) throws SQLException {
        String sql = "UPDATE exception_order SET status = ?, update_time = CURRENT_TIMESTAMP WHERE id = ?";
        return executeUpdate(sql, status.name(), id);
    }
    
    public int setBlockFlag(Long id, boolean blockFlag) throws SQLException {
        String sql = "UPDATE exception_order SET block_flag = ?, update_time = CURRENT_TIMESTAMP WHERE id = ?";
        return executeUpdate(sql, blockFlag, id);
    }
    
    public int setAlertSent(Long id) throws SQLException {
        String sql = "UPDATE exception_order SET alert_sent = TRUE, update_time = CURRENT_TIMESTAMP WHERE id = ?";
        return executeUpdate(sql, id);
    }
    
    public int countByStatus(ExceptionOrder.Status status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM exception_order WHERE status = ?";
        return executeCount(sql, status.name());
    }
}
