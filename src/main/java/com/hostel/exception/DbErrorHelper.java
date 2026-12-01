package com.hostel.exception;

import java.sql.SQLException;

/**
 * Turns a database error into a simple message for the user.
 * We look inside the exception chain for the real SQLException from SQL Server.
 */
public final class DbErrorHelper {

    private DbErrorHelper() {
    }

    public static String message(Throwable ex) {
        Throwable current = ex;
        while (current != null) {
            if (current instanceof SQLException sqlEx) {
                switch (sqlEx.getErrorCode()) {
                    case 50001, 50002:
                        // our own errors from trigger trg_Students_CheckRoom
                        return sqlEx.getMessage();
                    case 2627, 2601:
                        return "This record already exists (a unique value is repeated).";
                    case 547:
                        return "This action is not allowed because the record is linked to other records, "
                                + "or a value breaks a database rule.";
                    default:
                        break;
                }
            }
            current = current.getCause();
        }
        return "Something went wrong while saving. Please check the data and try again.";
    }
}
