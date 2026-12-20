package com.library.lending.policy;

import com.library.domain.MembershipType;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

/**
 * Factory that picks the {@link LoanPolicy} for a membership type.
 * Spring injects every LoanPolicy bean, so adding a policy needs no change here.
 */
@Component
public class LoanPolicyResolver {

    private final Map<MembershipType, LoanPolicy> policies = new EnumMap<>(MembershipType.class);

    public LoanPolicyResolver(List<LoanPolicy> loanPolicies) {
        for (LoanPolicy policy : loanPolicies) {
            policies.put(policy.appliesTo(), policy);
        }
    }

    public LoanPolicy resolve(MembershipType type) {
        LoanPolicy policy = policies.get(type);
        if (policy == null) {
            throw new IllegalStateException("No loan policy configured for membership type " + type);
        }
        return policy;
    }
}
