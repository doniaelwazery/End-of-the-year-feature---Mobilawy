import SwiftUI

/// One tile on the summary card and the share image.
struct SummaryStat: Identifiable {
    let id: String
    let label: String
    let value: String
    let background: Color
    let foreground: Color
}

/// The year's stats that exist for this user, in design order.
/// "Offers grabbed" is the full-width tile at the end.
struct SummaryStats {
    let cells: [SummaryStat]
    let wide: SummaryStat?

    init(_ data: WrappedData, format: WrappedFormatter) {
        var cells: [SummaryStat] = []
        if let fuel = data.fuel, fuel.litres > 0 {
            cells.append(SummaryStat(id: "fuel", label: L10n.string("summary.fuel"),
                                     value: L10n.format("summary.fuel.value", format.number(fuel.litres)),
                                     background: WColor.orange, foreground: WColor.navy))
        }
        if let oil = data.oil, oil.changes > 0 {
            cells.append(SummaryStat(id: "oil", label: L10n.string("summary.oil"), value: format.number(oil.changes),
                                     background: WColor.green, foreground: .white))
        }
        if let services = data.services, services.visits > 0 {
            cells.append(SummaryStat(id: "services", label: L10n.string("summary.services"),
                                     value: L10n.plural("summary.visits", count: services.visits, format.number(services.visits)),
                                     background: WColor.red, foreground: .white))
        }
        if let loyalty = data.loyalty {
            if loyalty.pointsEarned > 0 {
                cells.append(SummaryStat(id: "points", label: L10n.string("summary.points"), value: format.number(loyalty.pointsEarned),
                                         background: WColor.electric, foreground: .white))
            }
            if loyalty.coins > 0 {
                cells.append(SummaryStat(id: "coins", label: L10n.string("summary.coins"), value: format.number(loyalty.coins),
                                         background: WColor.yellow, foreground: WColor.navy))
            }
            if loyalty.cashback > 0 {
                cells.append(SummaryStat(id: "money", label: L10n.string("summary.money"), value: format.money(loyalty.cashback),
                                         background: WColor.green, foreground: .white))
            }
        }
        self.cells = cells
        if let offers = data.offers, offers.redeemed > 0 {
            wide = SummaryStat(id: "offers", label: L10n.string("summary.offers"), value: format.number(offers.redeemed),
                               background: .white, foreground: WColor.navy)
        } else {
            wide = nil
        }
    }

    /// Rows of two. An odd last tile stretches to full width.
    var rows: [[SummaryStat]] {
        stride(from: 0, to: cells.count, by: 2).map { Array(cells[$0..<min($0 + 2, cells.count)]) }
    }
}

/// Lays the tiles out in rows of two, with the wide tile last. Tiles pop in one by one.
struct StatsGrid<Cell: View>: View {
    let stats: SummaryStats
    let spacing: CGFloat
    /// nil turns the entrance animation off (used for the share image).
    let popDelay: Double?
    @ViewBuilder let cell: (SummaryStat, _ wide: Bool) -> Cell

    var body: some View {
        VStack(spacing: spacing) {
            ForEach(Array(stats.rows.enumerated()), id: \.offset) { rowIndex, row in
                HStack(spacing: spacing) {
                    ForEach(Array(row.enumerated()), id: \.element.id) { column, stat in
                        animated(cell(stat, false), order: rowIndex * 2 + column)
                    }
                }
            }
            if let wide = stats.wide {
                animated(cell(wide, true), order: stats.cells.count)
            }
        }
    }

    @ViewBuilder
    private func animated<V: View>(_ view: V, order: Int) -> some View {
        if let popDelay {
            view.pop(popDelay + Double(order) * 0.08, duration: 0.5)
        } else {
            view
        }
    }
}
