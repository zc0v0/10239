package com.reconciliation.lock;

import com.reconciliation.util.DBUtil;

import java.sql.*;
import java.util.UUID;

public class DistributedLock {
    
    private static final String LOCK_PREFIX = "recon:";
    private static final int DEFAULT_EXPIRE_SECONDS = 300;
    
    private final String holderId = UUID.randomUUID().toString();
    
    public boolean tryLock(String key, int expireSeconds) {
        String lockKey = LOCK_PREFIX + key;
        String sql = "INSERT INTO distributed_lock (lock_key, holder, expire_time) VALUES (?, ?, ?)";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            Timestamp expireTime = new Timestamp(System.currentTimeMillis() + expireSeconds * 1000L);
            pstmt.setString(1, lockKey);
            pstmt.setString(2, holderId);
            pstmt.setTimestamp(3, expireTime);
            pstmt.executeUpdate();
            return true;
            
        } catch (SQLIntegrityConstraintViolationException e) {
            return tryAcquireExpiredLock(lockKey, expireSeconds);
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean tryLock(String key) {
        return tryLock(key, DEFAULT_EXPIRE_SECONDS);
    }
    
    private boolean tryAcquireExpiredLock(String lockKey, int expireSeconds) {
        String deleteSql = "DELETE FROM distributed_lock WHERE lock_key = ? AND expire_time < CURRENT_TIMESTAMP";
        String insertSql = "INSERT INTO distributed_lock (lock_key, holder, expire_time) VALUES (?, ?, ?)";
        
        try (Connection conn = DBUtil.getConnection()) {
            conn.setAutoCommit(false);
            
            try {
                int deleted;
                try (PreparedStatement deleteStmt = conn.prepareStatement(deleteSql)) {
                    deleteStmt.setString(1, lockKey);
                    deleted = deleteStmt.executeUpdate();
                }
                
                if (deleted > 0) {
                    Timestamp expireTime = new Timestamp(System.currentTimeMillis() + expireSeconds * 1000L);
                    try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                        insertStmt.setString(1, lockKey);
                        insertStmt.setString(2, holderId);
                        insertStmt.setTimestamp(3, expireTime);
                        insertStmt.executeUpdate();
                    }
                    conn.commit();
                    return true;
                } else {
                    conn.rollback();
                    return false;
                }
            } catch (Exception e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean releaseLock(String key) {
        String lockKey = LOCK_PREFIX + key;
        String sql = "DELETE FROM distributed_lock WHERE lock_key = ? AND holder = ?";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, lockKey);
            pstmt.setString(2, holderId);
            int deleted = pstmt.executeUpdate();
            return deleted > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean isLocked(String key) {
        String lockKey = LOCK_PREFIX + key;
        String sql = "SELECT COUNT(*) FROM distributed_lock WHERE lock_key = ? AND expire_time > CURRENT_TIMESTAMP";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, lockKey);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
                return false;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean renewLock(String key, int expireSeconds) {
        String lockKey = LOCK_PREFIX + key;
        String sql = "UPDATE distributed_lock SET expire_time = ? WHERE lock_key = ? AND holder = ?";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            Timestamp expireTime = new Timestamp(System.currentTimeMillis() + expireSeconds * 1000L);
            pstmt.setTimestamp(1, expireTime);
            pstmt.setString(2, lockKey);
            pstmt.setString(3, holderId);
            int updated = pstmt.executeUpdate();
            return updated > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
