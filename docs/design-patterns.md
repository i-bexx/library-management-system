# Tasarım Desenleri ve Abstract Class Mimarisi

Bu doküman, **PRJ-1: Kütüphane Yönetim Sistemi** projesinde kullanılan **2 Abstract Class** ve **6 GoF Tasarım Deseni**nin seçim gerekçelerini, sorumluluklarını ve uygulandığı sınıfları açıklar.

> GoF'un 3 temel kategorisinin tamamı projede temsil edilmektedir:
> * **Creational (Yaratımsal):** `Singleton`, `Factory Method`
> * **Structural (Yapısal):** `Facade`
> * **Behavioral (Davranışsal):** `State`, `Observer`, `Strategy`

---

## 1. Abstract Class Yapısı (2 Soyut Sınıf)

### 1.1. `AbstractUser` (`com.library.model.user`)
* **Somut Alt Sınıflar:** `Member` (Üye), `Staff` (Personel)
* **Ortak Özellik ve Davranışlar:** `id`, `userNumber`, `username`, `email`, `passwordHash`, `fullName`, `phone`, `active`, `createdAt`; `updateContactInfo(...)`, `verifyPassword(...)`, `isActive()`.
* **Soyut Metotlar:** `getRole()`, `getPermissions()`, `getRoleDisplayName()`.
* **Kullanım Amacı:** Kimlik doğrulama ve temel kullanıcı bilgilerini tek yerde toplamak; rol bazlı yetkilendirmeyi (RBAC) polimorfik olarak alt sınıflara devretmek.

### 1.2. `AbstractLibraryTransaction` (`com.library.model.transaction`)
* **Somut Alt Sınıflar:** `LoanTransaction` (Ödünç İşlemi), `ReservationTransaction` (Rezervasyon İşlemi)
* **Ortak Özellik ve Davranışlar:** `id`, `memberId`, `createdAt`, `notes`; `getId()`, `getMemberId()`.
* **Soyut Metotlar:** `validate()`, `getTransactionSummary()`, `getStatusName()`.
* **Kullanım Amacı:** Ödünç ve rezervasyon işlemlerini ortak bir işlem hiyerarşisinde birleştirmek, doğrulama kurallarını ve geçmiş işlem özetlerini tek tip arayüzden yönetmek.

---

## 2. Zorunlu Tasarım Desenleri (4 Adet)

### 2.1. Singleton — `LibraryConfigManager`
* **Kategori:** Creational
* **Uygulanan Sınıf:** `com.library.config.LibraryConfigManager`
* **Amaç:** Maksimum ödünç kitap sayısı, varsayılan ödünç süresi, günlük gecikme cezası, rezervasyon tutma süresi ve aktif ceza stratejisi gibi sistem ayarlarının uygulama genelinde tek bir thread-safe örnek üzerinden yönetilmesi ve `system_settings` tablosuyla senkron tutulması.
* **Desen Olmasaydı:** Farklı ekran ve servisler farklı ayar kopyalarıyla çalışabilir; personel bir ayarı güncellediğinde diğer bileşenler eski değerleri kullanmaya devam ederek tutarsızlık oluştururdu.

### 2.2. Factory Method — `UserFactory`
* **Kategori:** Creational
* **Uygulanan Sınıflar:** `UserFactory` (abstract), `MemberFactory`, `StaffFactory` (`com.library.pattern.factory`)
* **Amaç:** `Member` ve `Staff` nesnelerinin üretimini (`MBR-...` / `STF-...` numara üretimi, şifre hashleme, başlangıç durumu ve rol atamaları) istemci kodundan ayırmak; `if-else` / `switch-case` blokları olmadan yeni kullanıcı türlerine genişleyebilirlik sağlamak.
* **Desen Olmasaydı:** Nesne oluşturma kuralları UI ve servis katmanlarına dağılır, yeni bir rol eklendiğinde birçok yerde koşullu blok değiştirmek gerekirdi.

### 2.3. State — `BookCopyState`
* **Kategori:** Behavioral
* **Uygulanan Sınıflar:** `BookCopy` (Context), `BookCopyState` (interface), `AvailableState`, `LoanedState`, `ReservedState`, `DamagedState`, `LostState` (`com.library.pattern.state`)
* **Amaç:** Fiziksel kitap kopyasının 5 farklı durumdaki davranışlarını (`loan`, `returnCopy`, `reserve`, `cancelReservation`, `markDamaged`, `markLost`, `restoreToShelf`) durum sınıflarına ayırmak ve geçersiz durum geçişlerini (örn. ödünçteki veya kayıp kopyanın tekrar ödünç verilmesi) engellemek.
* **Desen Olmasaydı:** 5 durum × 7 aksiyon için tüm metotlarda karmaşık ve kırılgan `if-else` / `switch-case` blokları oluşur, yeni bir durum eklemek tüm sınıfı değiştirmeyi gerektirirdi.

### 2.4. Observer — `LibraryEventManager`
* **Kategori:** Behavioral
* **Uygulanan Sınıflar:** `LibraryEventManager` (Subject), `LibraryEventObserver` (interface), `LibraryEvent`, `ReservationQueueObserver`, `MemberNotificationObserver`, `AuditLogObserver` (`com.library.pattern.observer`)
* **Amaç:** Ödünç verme, kitap iadesi, rezervasyon iptali veya ayar güncellemesi gibi olaylar gerçekleştiğinde; sıradaki rezervasyona kopya ayırma, üyeye bildirim kaydetme (`notifications`) ve işlem günlüğü yazma (`audit_logs`) işlemlerini düşük bağlılıkla (loose coupling) otomatik tetiklemek.
* **Desen Olmasaydı:** Ödünç/iade servisi tüm yan etki sınıflarına doğrudan bağımlı olur, yeni bir bildirim veya log kanalı eklemek çekirdek iş mantığını değiştirmeyi zorunlu kılardı.

---

## 3. Ek Seçilen Tasarım Desenleri (2 Adet)

### 3.1. Strategy — `FineCalculationStrategy`
* **Kategori:** Behavioral
* **Uygulanan Sınıflar:** `FineCalculationStrategy` (interface), `StandardDailyFineStrategy`, `ProgressiveFineStrategy`, `GracePeriodFineStrategy` (`com.library.pattern.strategy`)
* **Amaç:** Gecikme cezası hesaplama politikasının çalışma zamanında (Sistem Ayarları ekranından) değiştirilebilmesi:
  * **Standart (`STANDARD`):** `gecikmeGunu × gunlukCeza`
  * **Kademeli (`PROGRESSIVE`):** İlk 7 gün standart, 7. günden sonrası günlük cezanın 1.5 katı
  * **Hoşgörü Süreli (`GRACE_PERIOD`):** İlk 2 gün cezasız, 3. günden itibaren günlük ceza
* **Desen Olmasaydı:** Ceza hesaplama algoritmaları iade kodunun içine gömülür, yeni bir ceza politikası eklemek Open/Closed prensibini ihlal ederdi.

### 3.2. Facade — `LibraryCirculationFacade`
* **Kategori:** Structural
* **Uygulanan Sınıf:** `com.library.pattern.facade.LibraryCirculationFacade`
* **Amaç:** Ödünç verme, iade alma ve rezervasyon işlemlerinde birlikte çalışması gereken alt sistemleri (`UserRepository`, `BookCopyRepository`, `LoanRepository`, `ReservationRepository`, `LibraryConfigManager`, `BookCopyState`, `FineCalculationStrategy`, `LibraryEventManager`) tek ve sade bir arayüz arkasında toplamak.
* **Desen Olmasaydı:** JavaFX ekran sınıfları doğrudan 4 repository ve 4 tasarım deseni bileşenini yönetmek zorunda kalır, iş kuralları arayüz katmanına sızardı.
