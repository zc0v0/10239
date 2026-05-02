package com.reconciliation.dao;

import com.reconciliation.model.ReconciliationResult;

import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

public class ReconciliationResultDAO extends BaseDAO<ReconciliationResult> {
    
    private final ResultSetMapper<ReconciliationResult> mapper = rs -> {
        ReconciliationResult result = new ReconciliationResult();
        result.setId(rs.getLong("id"));
        result.setReconDate(rs.getDate("recon_date"));
        result.setChannel(rs.getString("channel"));
        result.setInternalTransNo(rs.getString("internal_trans_no"));
        result.setChannelTransNo(rs.getString("channel_trans_no"));
        String statusStr = rs.getString("status");
        if (statusStr != null) {
            result.setStatus(ReconciliationResult.Status.valueOf(statusStr));
        }
        result.setInternalAmount(rs.getBigDecimal("internal_amount"));
        result.setChannelAmount(rs.getBigDecimal("channel_amount"));
        result.setDiffAmount(rs.getBigDecimal("diff_amount"));
        String diffTypeStr = rs.getString("diff_type");
        if (diffTypeStr != null) {
            result.setDiffType(ReconciliationResult.DiffType.valueOf(diffTypeStr));
        }
        result.setExceptionType(rs.getString("exception_type"));
        result.setExceptionDesc(rs.getString("exception_desc"));
        result.setMatchScore(rs.getInt("match_score"));
        result.setCreateTime(rs.getTimestamp("create_time"));
        result.setUpdateTime(rs.getTimestamp("update_time"));
        return result;
    };
    
    public int insert(ReconciliationResult result) throws SQLException {
        String sql = "INSERT INTO reconciliation_result " +
                "(recon_date, channel, internal_trans_no, channel_trans_no, status, " +
                "internal_amount, channel_amount, diff_amount, diff_type, exception_type, " +
                "exception_desc, match_score) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        return executeUpdate(sql, 
                result.getReconDate(),
                result.getChannel(),
                result.getInternalTransNo(),
                result.getChannelTransNo(),
                result.getStatus() != null ? result.getStatus().name() : null,
                result.getInternalAmount(),
                result.getChannelAmount(),
                result.getDiffAmount(),
                result.getDiffType() != null ? result.getDiffType().name() : null,
                result.getExceptionType(),
                result.getExceptionDesc(),
                result.getMatchScore());
    }
    
    public int batchInsert(List<ReconciliationResult> results) throws SQLException {
        int count = 0;
        for (ReconciliationResult result : results) {
            count += insert(result);
        }
        return count;
    }
    
    public List<ReconciliationResult> findByReconDateAndChannel(Date reconDate, String channel) throws SQLException {
        String sql = "SELECT * FROM reconciliation_result WHERE recon_date = ? AND channel = ? ORDER BY id";
        return executeQueryForList(sql, mapper, reconDate, channel);
    }
    
    public List<ReconciliationResult> findByStatus(ReconciliationResult.Status status) throws SQLException {
        String sql = "SELECT * FROM reconciliation_result WHERE status = ? ORDER BY recon_date, channel";
        return executeQueryForList(sql, mapper, status.name());
    }
    
    public List<ReconciliationResult> findExceptionsByDate(Date reconDate) throws SQLException {
        String sql = "SELECT * FROM reconciliation_result WHERE recon_date = ? " +
                "AND status IN ('SHORT', 'LONG', 'EXCEPTION') ORDER BY channel";
        return executeQueryForList(sql, mapper, reconDate);
    }
    
    public int countByStatus(Date reconDate, ReconciliationResult.Status status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM reconciliation_result WHERE recon_date = ? AND status = ?";
        return executeCount(sql, reconDate, status.name());
    }
    
    public int update(ReconciliationResult result) throws SQLException {
        String sql = "UPDATE reconciliation_result SET status = ?, diff_amount = ?, diff_type = ?, " +
                "exception_type = ?, exception_desc = ?, match_score = ?, update_time = CURRENT_TIMESTAMP " +
                "WHERE id = ?";
        return executeUpdate(sql,
                result.getStatus() != null ? result.getStatus().name() : null,
                result.getDiffAmount(),
                result.getDiffType() != null ? result.getDiffType().name() : null,
                result.getExceptionType(),
                result.getExceptionDesc(),
                result.getMatchScore(),
                result.getId());
    }
}
