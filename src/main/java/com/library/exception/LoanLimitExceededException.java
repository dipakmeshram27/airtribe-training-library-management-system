package com.library.exception;

public class LoanLimitExceededException extends BusinessRuleViolationException {

    public LoanLimitExceededException(String patronName, int limit) {
        super("Patron '" + patronName + "' has reached the loan limit of " + limit);
    }
}
