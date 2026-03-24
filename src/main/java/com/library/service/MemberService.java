package com.library.service;

import com.library.dao.MemberDAO;
import com.library.model.Member;

import java.util.List;

public class MemberService {
    private final MemberDAO memberDAO = new MemberDAO();

    public List<Member> getAllMembers() {
        return memberDAO.getAllMembers();
    }

    public Member getById(int id) {
        return memberDAO.getById(id);
    }

    public boolean addMember(Member member) {
        if (member.getName() == null || member.getName().trim().isEmpty()) return false;
        if (member.getEmail() == null || member.getEmail().trim().isEmpty()) return false;
        return memberDAO.addMember(member);
    }

    public boolean updateMember(Member member) {
        return memberDAO.updateMember(member);
    }

    public boolean deleteMember(int id) {
        return memberDAO.deleteMember(id);
    }

    public int getTotalCount() {
        return memberDAO.getTotalCount();
    }
}
