package com.library.service;

import com.library.model.enums.EventType;
import com.library.model.enums.Permission;
import com.library.model.transaction.LoanTransaction;
import com.library.model.user.AbstractUser;
import com.library.model.user.Member;
import com.library.pattern.factory.MemberFactory;
import com.library.pattern.factory.UserFactory;
import com.library.pattern.observer.LibraryEvent;
import com.library.pattern.observer.LibraryEventManager;
import com.library.repository.LoanRepository;
import com.library.repository.UserRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Staff member management service (creates new members via Factory Method, search, and detail/fine summary).
 */
public class MemberManagementService {

    private final UserRepository userRepository;
    private final LoanRepository loanRepository;
    private final AuthService authService;
    private final LibraryEventManager eventManager;
    private final UserFactory memberFactory;

    public MemberManagementService(UserRepository userRepository,
                                   LoanRepository loanRepository,
                                   AuthService authService,
                                   LibraryEventManager eventManager) {
        this.userRepository = userRepository;
        this.loanRepository = loanRepository;
        this.authService = authService;
        this.eventManager = eventManager;
        this.memberFactory = new MemberFactory();
    }

    public Member createMember(AbstractUser actor, String username, String email,
                               String rawPassword, String fullName, String phone) {
        authService.requirePermission(actor, Permission.MANAGE_MEMBERS);
        Member member = (Member) memberFactory.registerUser(username, email, rawPassword, fullName, phone);
        userRepository.save(member);

        eventManager.notifyObservers(new LibraryEvent(
                EventType.MEMBER_CREATED, actor.getId(), member.getId(), "USER", member.getId(), null, null,
                "Yeni Uye Kaydi", "Yeni kutuphane uyesi olusturuldu: " + member.getFullName() + " (" + member.getUserNumber() + ")"
        ));
        return member;
    }

    public List<Member> searchMembers(AbstractUser actor, String query) {
        authService.requirePermission(actor, Permission.MANAGE_MEMBERS);
        return userRepository.searchMembers(query);
    }

    public List<Member> getAllMembers(AbstractUser actor) {
        authService.requirePermission(actor, Permission.MANAGE_MEMBERS);
        return userRepository.findAllMembers();
    }

    public void updateMember(AbstractUser actor, Member member, String fullName, String email, String phone, boolean active) {
        authService.requirePermission(actor, Permission.MANAGE_MEMBERS);
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Ad soyad bos olamaz.");
        }
        member.setFullName(fullName.trim());
        member.updateContactInfo(email, phone);
        member.setActive(active);
        userRepository.update(member);
    }

    public MemberDetailSummary getMemberDetail(AbstractUser actor, String memberId) {
        authService.requirePermission(actor, Permission.MANAGE_MEMBERS);
        AbstractUser user = userRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("Uye bulunamadi."));
        if (!(user instanceof Member member)) {
            throw new IllegalArgumentException("Secilen kullanici bir uye degil.");
        }
        List<LoanTransaction> activeLoans = loanRepository.findActiveLoansByMember(memberId);
        List<LoanTransaction> history = loanRepository.findLoanHistoryByMember(memberId);
        long overdueCount = activeLoans.stream().filter(l -> l.isOverdue(LocalDateTime.now())).count();
        BigDecimal totalFines = history.stream()
                .map(LoanTransaction::getFineAmount)
                .filter(f -> f != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new MemberDetailSummary(member, activeLoans, history, (int) overdueCount, totalFines);
    }

    public record MemberDetailSummary(
            Member member,
            List<LoanTransaction> activeLoans,
            List<LoanTransaction> loanHistory,
            int overdueCount,
            BigDecimal totalHistoricalFines
    ) {
    }
}
