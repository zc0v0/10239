package com.reconciliation.dao;

import com.reconciliation.model.SettlementDetail;

import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

public class SettlementDetailDAO extends BaseDAO<SettlementDetail> {
    
    private final ResultSetMapper<SettlementDetail> mapper = rs -> {
        SettlementDetail detail = new SettlementDetail();
        detail.setId(rs.getLong("id"));
        detail.setSettlementNo(rs.getString("settlement_no"));
        detail.setReconDate(rs.getDate("recon_date"));
        detail.setChannel(rs.getString("channel"));
        detail.setTransNo(rs.getString("trans_no"));
        detail.setAmount(rs.getBigDecimal("amount"));
        detail.setFee(rs.getBigDecimal("fee"));
        detail.setSettlementAmount(rs.getBigDecimal("settlement_amount"));
        String statusStr = rs.getString("status");
        if (statusStr != null) {
            detail.setStatus(SettlementDetail.Status.valueOf(statusStr));
        }
        detail.setCreateTime(rs.getTimestamp("create_time"));
        return detail;
    };
    
    public int insert(SettlementDetail detail) throws SQLException {
        String sql = "INSERT INTO settlement_detail " +
                "(settlement_no, recon_date, channel, trans_no, amount, fee, settlement_amount, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        return executeUpdate(sql, 
                detail.getSettlementNo(),
                detail.getReconDate(),
                detail.getChannel(),
                detail.getTransNo(),
                detail.getAmount(),
                detail.getFee(),
                detail.getSettlementAmount(),
                detail.getStatus() != null ? detail.getStatus().name() : null);
    }
    
    public int batchInsert(List<SettlementDetail> details) throws SQLException {
        int count = 0;
        for (SettlementDetail detail : details) {
            count += insert(detail);
        }
        return count;
    }
    
    public List<SettlementDetail> findBySettlementNo(String settlementNo) throws SQLException {
        String sql = "SELECT * FROM settlement_detail WHERE settlement_no = ? ORDER BY id";
        return executeQueryForList(sql, mapper, settlementNo);
    }
    
    public List<SettlementDetail> findByReconDate(Date reconDate) throws SQLException {
        String sql = "SELECT * FROM settlement_detail WHERE recon_date = ? ORDER BY channel, id";
        return executeQueryForList(sql, mapper, reconDate);
    }
    
    public List<SettlementDetail> findByStatus(SettlementDetail.Status status) throws SQLException {
        String sql = "SELECT * FROM settlement_detail WHERE status = ? ORDER BY recon_date, channel";
        return executeQueryForList(sql, mapper, status.name());
    }
    
    public int updateStatus(String settlementNo, SettlementDetail.Status status) throws SQLException {
        String sql = "UPDATE settlement_detail SET status = ? WHERE settlement_no = ?";
        return executeUpdate(sql, status.name(), settlementNo);
    }
    
    public int countByReconDateAndStatus(Date reconDate, SettlementDetail.Status status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM settlement_detail WHERE recon_date = ? AND status = ?";
        return executeCount(sql, reconDate, status.name());
    }
}
