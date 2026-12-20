package com.library.patron;

import com.library.domain.MembershipType;
import com.library.domain.Patron;
import java.util.Locale;
import org.springframework.stereotype.Component;

/** Factory: the single place where a new {@link Patron} is built and its data normalised. */
@Component
public class PatronFactory {

    public Patron create(String name, String email, MembershipType type) {
        return new Patron(normalizeName(name), normalizeEmail(email), type == null ? MembershipType.STANDARD : type);
    }

    public String normalizeName(String name) {
        return name.trim();
    }

    public String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
