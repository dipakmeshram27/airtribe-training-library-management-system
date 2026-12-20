package com.library.lending.policy;

import com.library.domain.MembershipType;
import org.springframework.stereotype.Component;

@Component
public class PremiumLoanPolicy implements LoanPolicy {

    @Override
    public MembershipType appliesTo() {
        return MembershipType.PREMIUM;
    }

    @Override
    public int maxActiveLoans() {
        return 10;
    }

    @Override
    public int loanPeriodDays() {
        return 30;
    }
}
