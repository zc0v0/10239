package com.reconciliation.parser;

import com.reconciliation.model.ChannelTransaction;
import com.reconciliation.model.InternalTransaction;

import java.io.File;
import java.util.List;

public interface TransactionParser {
    
    List<InternalTransaction> parseInternalTransactions(File file) throws Exception;
    
    List<ChannelTransaction> parseChannelTransactions(File file, String channel) throws Exception;
    
    boolean supports(File file);
}
