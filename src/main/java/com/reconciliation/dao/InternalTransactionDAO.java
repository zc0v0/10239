package com.reconciliation.dao;

import com.reconciliation.model.InternalTransaction;

import java.sql.Date;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;

public class InternalTransactionDAO extends BaseDAO<InternalTransaction> {
    
    private final ResultSetMapper<InternalTransaction> mapper = rs -> {
        InternalTransaction trans = new InternalTransaction();
        trans.setId(rs.getLong("id"));
        trans.setTransNo(rs.getString("trans_no"));
        trans.setChannel(rs.getString("channel"));
        trans.setAmount(rs.getBigDecimal("amount"));
        trans.setTransTime(rs.getTimestamp("trans_time"));
        trans.setStatus(rs.getString("status"));
        trans.setMerchantNo(rs.getString("merchant_no"));
        trans.setOrderNo(rs.getString("order_no"));
        trans.setFee(rs.getBigDecimal("fee"));
        trans.setCreateTime(rs.getTimestamp("create_time"));
        return trans;
    };
    
    public int insert(InternalTransaction trans) throws SQLException {
        String sql = "INSERT INTO internal_transaction " +
                "(trans_no, channel, amount, trans_time, status, merchant_no, order_no, fee) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        return executeUpdate(sql, 
                trans.getTransNo(),
                trans.getChannel(),
                trans.getAmount(),
                trans.getTransTime(),
                trans.getStatus(),
                trans.getMerchantNo(),
                trans.getOrderNo(),
                trans.getFee());
    }
    
    public int batchInsert(List<InternalTransaction> transactions) throws SQLException {
        int count = 0;
        for (InternalTransaction trans : transactions) {
            count += insert(trans);
        }
        return count;
    }
    
    public InternalTransaction findByTransNo(String transNo) throws SQLException {
        String sql = "SELECT * FROM internal_transaction WHERE trans_no = ?";
        return executeQueryForObject(sql, mapper, transNo);
    }
    
    public List<InternalTransaction> findByChannelAndDate(String channel, Date date) throws SQLException {
        String sql = "SELECT * FROM internal_transaction WHERE channel = ? " +
                "AND DATE(trans_time) = ? ORDER BY trans_time";
        return executeQueryForList(sql, mapper, channel, date);
    }
    
    public List<InternalTransaction> findByDateRange(Date startDate, Date endDate, int offset, int limit) throws SQLException {
        String sql = "SELECT * FROM internal_transaction WHERE DATE(trans_time) >= ? " +
                "AND DATE(trans_time) <= ? ORDER BY trans_time LIMIT ? OFFSET ?";
        return executeQueryForList(sql, mapper, startDate, endDate, limit, offset);
    }
    
    public int countByDateRange(Date startDate, Date endDate) throws SQLException {
        String sql = "SELECT COUNT(*) FROM internal_transaction WHERE DATE(trans_time) >= ? AND DATE(trans_time) <= ?";
        return executeCount(sql, startDate, endDate);
    }
    
    public List<InternalTransaction> findUnmatchedByDate(Date date, String channel) throws SQLException {
        String sql = "SELECT * FROM internal_transaction t WHERE DATE(t.trans_time) = ? AND t.channel = ? " +
                "AND NOT EXISTS (SELECT 1 FROM reconciliation_result r WHERE r.internal_trans_no = t.trans_no)";
        return executeQueryForList(sql, mapper, date, channel);
    }
}
