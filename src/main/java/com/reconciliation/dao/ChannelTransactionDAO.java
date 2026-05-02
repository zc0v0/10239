package com.reconciliation.dao;

import com.reconciliation.model.ChannelTransaction;

import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

public class ChannelTransactionDAO extends BaseDAO<ChannelTransaction> {
    
    private final ResultSetMapper<ChannelTransaction> mapper = rs -> {
        ChannelTransaction trans = new ChannelTransaction();
        trans.setId(rs.getLong("id"));
        trans.setTransNo(rs.getString("trans_no"));
        trans.setChannel(rs.getString("channel"));
        trans.setAmount(rs.getBigDecimal("amount"));
        trans.setTransTime(rs.getTimestamp("trans_time"));
        trans.setStatus(rs.getString("status"));
        trans.setMerchantNo(rs.getString("merchant_no"));
        trans.setOrderNo(rs.getString("order_no"));
        trans.setFee(rs.getBigDecimal("fee"));
        trans.setChannelRefNo(rs.getString("channel_ref_no"));
        trans.setCreateTime(rs.getTimestamp("create_time"));
        return trans;
    };
    
    public int insert(ChannelTransaction trans) throws SQLException {
        String sql = "INSERT INTO channel_transaction " +
                "(trans_no, channel, amount, trans_time, status, merchant_no, order_no, fee, channel_ref_no) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        return executeUpdate(sql, 
                trans.getTransNo(),
                trans.getChannel(),
                trans.getAmount(),
                trans.getTransTime(),
                trans.getStatus(),
                trans.getMerchantNo(),
                trans.getOrderNo(),
                trans.getFee(),
                trans.getChannelRefNo());
    }
    
    public int batchInsert(List<ChannelTransaction> transactions) throws SQLException {
        int count = 0;
        for (ChannelTransaction trans : transactions) {
            count += insert(trans);
        }
        return count;
    }
    
    public ChannelTransaction findByTransNoAndChannel(String transNo, String channel) throws SQLException {
        String sql = "SELECT * FROM channel_transaction WHERE trans_no = ? AND channel = ?";
        return executeQueryForObject(sql, mapper, transNo, channel);
    }
    
    public List<ChannelTransaction> findByChannelAndDate(String channel, Date date) throws SQLException {
        String sql = "SELECT * FROM channel_transaction WHERE channel = ? " +
                "AND DATE(trans_time) = ? ORDER BY trans_time";
        return executeQueryForList(sql, mapper, channel, date);
    }
    
    public List<ChannelTransaction> findByDateRange(Date startDate, Date endDate, int offset, int limit) throws SQLException {
        String sql = "SELECT * FROM channel_transaction WHERE DATE(trans_time) >= ? " +
                "AND DATE(trans_time) <= ? ORDER BY trans_time LIMIT ? OFFSET ?";
        return executeQueryForList(sql, mapper, startDate, endDate, limit, offset);
    }
    
    public int countByDateRange(Date startDate, Date endDate) throws SQLException {
        String sql = "SELECT COUNT(*) FROM channel_transaction WHERE DATE(trans_time) >= ? AND DATE(trans_time) <= ?";
        return executeCount(sql, startDate, endDate);
    }
    
    public List<ChannelTransaction> findUnmatchedByDate(Date date, String channel) throws SQLException {
        String sql = "SELECT * FROM channel_transaction t WHERE DATE(t.trans_time) = ? AND t.channel = ? " +
                "AND NOT EXISTS (SELECT 1 FROM reconciliation_result r WHERE r.channel_trans_no = t.trans_no)";
        return executeQueryForList(sql, mapper, date, channel);
    }
}
