package com.reconciliation.parser;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class ParserFactory {
    
    private static final List<TransactionParser> parsers = new ArrayList<>();
    
    static {
        parsers.add(new CSVTransactionParser());
    }
    
    public static TransactionParser getParser(File file) {
        for (TransactionParser parser : parsers) {
            if (parser.supports(file)) {
                return parser;
            }
        }
        return null;
    }
    
    public static void registerParser(TransactionParser parser) {
        parsers.add(parser);
    }
}
