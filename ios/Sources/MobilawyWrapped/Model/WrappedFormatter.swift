import Foundation

/// Localised copy lookup for the package's own string tables.
enum L10n {
    static func string(_ key: String) -> String {
        NSLocalizedString(key, tableName: nil, bundle: .module, value: key, comment: "")
    }

    static func format(_ key: String, _ args: CVarArg...) -> String {
        String(format: string(key), locale: Locale.current, arguments: args)
    }

    /// For keys defined in Localizable.stringsdict. `count` picks the plural form,
    /// `args` fill %2$@, %3$@ … in the chosen form.
    static func plural(_ key: String, count: Int, _ args: CVarArg...) -> String {
        var all: [CVarArg] = [count]
        all.append(contentsOf: args)
        return String(format: string(key), locale: Locale.current, arguments: all)
    }
}

/// Number, money and month formatting, in the user's locale.
struct WrappedFormatter {
    let locale: Locale
    let currency: String
    private let numberFormatter: NumberFormatter
    private let dateFormatter: DateFormatter

    init(locale: Locale = .current, currency: String) {
        self.locale = locale
        self.currency = currency
        let nf = NumberFormatter()
        nf.locale = locale
        nf.numberStyle = .decimal
        nf.maximumFractionDigits = 0
        numberFormatter = nf
        let df = DateFormatter()
        df.locale = locale
        dateFormatter = df
    }

    func number(_ value: Int) -> String {
        numberFormatter.string(from: NSNumber(value: value)) ?? String(value)
    }

    func money(_ value: Int) -> String {
        L10n.format("money", currency, number(value))
    }

    /// The year is never grouped ("2026", not "2,026").
    func year(_ value: Int) -> String { String(value) }

    func month(_ month: Int) -> String {
        guard let symbols = dateFormatter.standaloneMonthSymbols, (1...12).contains(month), symbols.count >= month else { return "" }
        return symbols[month - 1]
    }

    /// The year in Arabic digits, for the Arabic wishes: 2027 → ٢٠٢٧.
    func arabicYear(_ value: Int) -> String {
        let digits = Array("٠١٢٣٤٥٦٧٨٩")
        return String(String(value).compactMap { $0.wholeNumberValue.map { digits[$0] } })
    }
}
