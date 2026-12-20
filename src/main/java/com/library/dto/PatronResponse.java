package com.library.dto;

import com.library.domain.MembershipType;
import com.library.domain.Patron;

public record PatronResponse(Long id, String name, String email, MembershipType membershipType, boolean active) {

    public static PatronResponse from(Patron p) {
        return new PatronResponse(p.getId(), p.getName(), p.getEmail(), p.getMembershipType(), p.isActive());
    }
}
