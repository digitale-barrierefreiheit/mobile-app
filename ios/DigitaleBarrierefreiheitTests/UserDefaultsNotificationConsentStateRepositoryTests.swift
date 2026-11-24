import Foundation
import Testing
import DigitaleBarrierefreiheit

/// Specification of the UserDefaults consent state persistence
/// (FR-03, FR-06).
///
/// Runs against a throwaway user defaults suite, so the standard suite
/// of the test runner stays untouched.
@Suite
struct UserDefaultsNotificationConsentStateRepositoryTests {
    /// The repository under test and its throwaway defaults.
    private var repository: (
        repository: UserDefaultsNotificationConsentStateRepository,
        defaults: UserDefaults
    ) {
        let suiteName = "UserDefaultsNotificationConsentStateRepositoryTests.\(UUID().uuidString)"
        return (
            repository: UserDefaultsNotificationConsentStateRepository(
                userDefaults: UserDefaults(suiteName: suiteName)!
            ),
            defaults: UserDefaults(suiteName: suiteName)!
        )
    }

    /// The first read returns nil (FR-03).
    @Test
    func shouldReturnNilWithoutStoredValues() {
        let repository = self.repository
        #expect(repository.repository.loadPersistedConsentState() == nil)
    }

    /// Terminal outcomes survive a reload (FR-06).
    @Test
    func shouldReturnTheStoredTerminalOutcome() {
        let repository = self.repository
        repository.repository.savePersistedConsentState(.denied)
        #expect(repository.repository.loadPersistedConsentState() == .denied)
    }

    /// Transient states are not written, so a crash mid-dialog never
    /// stores a stale outcome (FR-06).
    @Test
    func shouldNotStoreTransientStates() {
        let repository = self.repository
        repository.repository.savePersistedConsentState(.notRequested)
        repository.repository.savePersistedConsentState(.requestPending)
        #expect(repository.repository.loadPersistedConsentState() == nil)
        #expect(repository.defaults.string(forKey: "notification_consent_state") == nil)
    }

    /// A corrupted stored value yields nil, so a broken store never
    /// pretends to a consent outcome (FR-06, AGENTS.md §8).
    @Test
    func shouldReturnNilForACorruptedStore() {
        let repository = self.repository
        repository.defaults.set("nonsense", forKey: "notification_consent_state")
        #expect(repository.repository.loadPersistedConsentState() == nil)
    }
}
