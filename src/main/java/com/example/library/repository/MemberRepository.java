package com.example.library.repository;

import com.example.library.model.Member;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberRepository extends JpaRepository<Member, Long> {

    // Create: does ANY member already use this email?
    // SQL: ... FROM members WHERE email = ?
    boolean existsByEmail(String email);

    // Update: does ANOTHER member (not this one) use this email?
    // SQL: ... FROM members WHERE email = ? AND id <> ?
    // (same reasoning as existsByIsbnAndIdNot: on update, don't count yourself)
    boolean existsByEmailAndIdNot(String email, Long id);
}