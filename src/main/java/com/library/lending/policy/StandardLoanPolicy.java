package com.library.lending.policy;

import com.library.domain.MembershipType;
import org.springframework.stereotype.Component;

@Component
public class StandardLoanPolicy implements LoanPolicy {

    @Override
    public MembershipType appliesTo() {
        return MembershipType.STANDARD;
    }

    @Override
    public int maxActiveLoans() {
        return 3;
    }

    @Override
    public int loanPeriodDays() {
        return 14;
    }
}
