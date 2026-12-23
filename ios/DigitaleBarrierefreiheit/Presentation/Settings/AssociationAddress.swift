/// The addresses of the association that the settings open in other apps
/// (FR-05, AGENTS.md §1).
enum AssociationAddress {
    /// The website, which also carries the imprint (D-01).
    static let website = "https://www.digitale-barrierefreiheit.org/"

    /// The articles about digital accessibility.
    static let knowledgeBase = "https://www.digitale-barrierefreiheit.org/kb"

    /// The form for becoming a member.
    static let membershipForm =
        "https://www.digitale-barrierefreiheit.org/files/mitgliedsantrag.pdf"

    /// A new mail to the association.
    static let mail = "mailto:verein@digitale-barrierefreiheit.org"

    /// The phone number of the association in its international form.
    static let phone = "tel:+4991147794240"
}
