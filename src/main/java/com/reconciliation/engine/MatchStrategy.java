package com.reconciliation.engine;

import com.reconciliation.model.ChannelTransaction;
import com.reconciliation.model.InternalTransaction;

public interface MatchStrategy {
    
    int calculateMatchScore(InternalTransaction internal, ChannelTransaction channel);
    
    boolean isMatch(InternalTransaction internal, ChannelTransaction channel);
    
    int getMinimumMatchScore();
}
