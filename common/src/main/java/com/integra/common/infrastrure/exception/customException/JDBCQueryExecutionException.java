package com.integra.common.infrastrure.exception.customException;

public class JDBCQueryExecutionException extends RuntimeException {
    public JDBCQueryExecutionException(String message){
        super(message);
    }


}
