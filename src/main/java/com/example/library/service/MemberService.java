package com.example.library.service;

import com.example.library.dto.MemberRequest;
import com.example.library.dto.MemberResponse;
import com.example.library.dto.PageResponse;
import com.example.library.exception.DuplicateResourceException;
import com.example.library.exception.ResourceNotFoundException;
import com.example.library.mapper.MemberMapper;
import com.example.library.model.Member;
import com.example.library.repository.MemberRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MemberService {

    private final MemberRepository memberRepository;
    private final MemberMapper memberMapper;

    public MemberService(MemberRepository memberRepository, MemberMapper memberMapper) {
        this.memberRepository = memberRepository;
        this.memberMapper = memberMapper;
    }

    // POST: create a member (email must be unique)
    @Transactional
    public MemberResponse createMember(MemberRequest request) {
        if (memberRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("A member with email " + request.email() + " already exists");
        }
        Member member = memberMapper.toEntity(request);
        Member savedMember = memberRepository.save(member);
        return memberMapper.toResponse(savedMember);
    }

    // GET one
    @Transactional(readOnly = true)
    public MemberResponse getMemberById(Long id) {
        return memberMapper.toResponse(findMemberOrThrow(id));
    }

    // GET all, paginated (same pattern as authors and books)
    @Transactional(readOnly = true)
    public PageResponse<MemberResponse> getAllMembers(Pageable pageable) {
        Page<Member> members = memberRepository.findAll(pageable);
        return PageResponse.from(members.map(memberMapper::toResponse));
    }

    // PUT: update a member (email must stay unique among OTHER members)
    @Transactional
    public MemberResponse updateMember(Long id, MemberRequest request) {
        Member member = findMemberOrThrow(id);
        if (memberRepository.existsByEmailAndIdNot(request.email(), id)) {
            throw new DuplicateResourceException("A member with email " + request.email() + " already exists");
        }
        memberMapper.updateEntity(request, member);
        Member savedMember = memberRepository.save(member);
        return memberMapper.toResponse(savedMember);
    }

    // DELETE
    // Phase 7 will add a rule here: a member with loans can't be deleted
    // (the same idea as the delete-author rule).
    @Transactional
    public void deleteMember(Long id) {
        Member member = findMemberOrThrow(id);
        memberRepository.delete(member);
    }

    // Load or throw, written once
    private Member findMemberOrThrow(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with id: " + id));
    }
}