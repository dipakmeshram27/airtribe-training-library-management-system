package com.library.lending.policy;

import com.library.domain.MembershipType;
import org.springframework.stereotype.Component;

@Component
public class StudentLoanPolicy implements LoanPolicy {

    @Override
    public MembershipType appliesTo() {
        return MembershipType.STUDENT;
    }

    @Override
    public int maxActiveLoans() {
        return 5;
    }

    @Override
    public int loanPeriodDays() {
        return 21;
    }
}
