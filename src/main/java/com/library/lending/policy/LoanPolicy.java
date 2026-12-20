package com.library.lending.policy;

import com.library.domain.MembershipType;

/**
 * Strategy pattern: borrowing rules differ per membership type.
 * LendingService depends on this abstraction only (DIP).
 */
public interface LoanPolicy {

    MembershipType appliesTo();

    int maxActiveLoans();

    int loanPeriodDays();
}
