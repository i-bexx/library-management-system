package com.library.service;

import com.library.config.LibraryConfigManager;
import com.library.model.enums.EventType;
import com.library.model.enums.Permission;
import com.library.model.user.AbstractUser;
import com.library.pattern.facade.LibraryCirculationFacade;
import com.library.pattern.observer.AuditLogObserver;
import com.library.pattern.observer.LibraryEvent;
import com.library.pattern.observer.LibraryEventManager;
import com.library.pattern.observer.MemberNotificationObserver;
import com.library.pattern.observer.ReservationQueueObserver;
import com.library.repository.*;

import java.math.BigDecimal;

/**
 * Uygulamanin tum repository, observer, singleton, servis ve facade bilesenlerini
 * baslangicta birbirine baglayan merkezi uygulama baglami.
 */
public class LibraryContext {

    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final BookCopyRepository bookCopyRepository;
    private final LoanRepository loanRepository;
    private final ReservationRepository reservationRepository;
    private final SettingsRepository settingsRepository;
    private final NotificationRepository notificationRepository;
    private final AuditLogRepository auditLogRepository;

    private final LibraryConfigManager configManager;
    private final LibraryEventManager eventManager;

    private final AuthService authService;
    private final BookCatalogService bookCatalogService;
    private final MemberManagementService memberManagementService;
    private final LibraryCirculationFacade circulationFacade;

    public LibraryContext() {
        this.userRepository = new UserRepository();
        this.bookRepository = new BookRepository();
        this.bookCopyRepository = new BookCopyRepository();
        this.loanRepository = new LoanRepository();
        this.reservationRepository = new ReservationRepository();
        this.settingsRepository = new SettingsRepository();
        this.notificationRepository = new NotificationRepository();
        this.auditLogRepository = new AuditLogRepository();

        // SINGLETON: Ayarlari veritabanindan yukle
        this.configManager = LibraryConfigManager.getInstance();
        try {
            this.settingsRepository.loadIntoSingleton();
        } catch (Exception ignored) {
            // Ilk baglanti kurulmadan acilirsa varsayilan degerlerle devam eder
        }

        // OBSERVER: 3 somut dinleyiciyi Subject'e kaydet
        this.eventManager = new LibraryEventManager();
        this.eventManager.subscribe(new ReservationQueueObserver(reservationRepository, notificationRepository));
        this.eventManager.subscribe(new MemberNotificationObserver(notificationRepository));
        this.eventManager.subscribe(new AuditLogObserver(auditLogRepository));

        // Servisler & FACADE
        this.authService = new AuthService(userRepository);
        this.bookCatalogService = new BookCatalogService(bookRepository, bookCopyRepository, authService, eventManager);
        this.memberManagementService = new MemberManagementService(userRepository, loanRepository, authService, eventManager);
        this.circulationFacade = new LibraryCirculationFacade(
                userRepository, bookRepository, bookCopyRepository,
                loanRepository, reservationRepository, configManager, eventManager
        );
    }

    public void updateSystemSettings(AbstractUser actor, int maxLoanBooks, int loanDurationDays,
                                     BigDecimal dailyFineAmount, int reservationHoldDays,
                                     String activeFineStrategy) {
        authService.requirePermission(actor, Permission.MANAGE_SETTINGS);
        settingsRepository.saveSettings(
                maxLoanBooks, loanDurationDays, dailyFineAmount, reservationHoldDays, activeFineStrategy, actor.getId()
        );
        eventManager.notifyObservers(new LibraryEvent(
                EventType.SETTINGS_UPDATED, actor.getId(), null, "SETTINGS", "DEFAULT", null, null,
                "Sistem Ayarlari Guncellendi",
                "Ayarlar guncellendi -> Maks Kitap: " + maxLoanBooks
                        + ", Sure: " + loanDurationDays + " gun, Gunluk Ceza: " + dailyFineAmount
                        + " TL, Strateji: " + activeFineStrategy
        ));
    }

    public UserRepository getUserRepository() { return userRepository; }
    public BookRepository getBookRepository() { return bookRepository; }
    public BookCopyRepository getBookCopyRepository() { return bookCopyRepository; }
    public LoanRepository getLoanRepository() { return loanRepository; }
    public ReservationRepository getReservationRepository() { return reservationRepository; }
    public SettingsRepository getSettingsRepository() { return settingsRepository; }
    public NotificationRepository getNotificationRepository() { return notificationRepository; }
    public AuditLogRepository getAuditLogRepository() { return auditLogRepository; }
    public LibraryConfigManager getConfigManager() { return configManager; }
    public LibraryEventManager getEventManager() { return eventManager; }
    public AuthService getAuthService() { return authService; }
    public BookCatalogService getBookCatalogService() { return bookCatalogService; }
    public MemberManagementService getMemberManagementService() { return memberManagementService; }
    public LibraryCirculationFacade getCirculationFacade() { return circulationFacade; }
}
