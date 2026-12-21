import Foundation

struct QuizOption: Equatable, Identifiable {
    let value: Int
    let isCorrect: Bool
    var id: Int { value }
}

/// Builds the three answers of a quiz (fuel fills or oil changes).
enum QuizBuilder {
    /// `provided` are the backend's answers. They are used when they contain `actual`
    /// and are all different; otherwise two believable wrong answers are generated.
    static func options(actual: Int, provided: [Int]?) -> [QuizOption] {
        if let provided, provided.count == 3, provided.contains(actual), Set(provided).count == provided.count {
            return provided.map { QuizOption(value: $0, isCorrect: $0 == actual) }
        }

        // The correct answer's position changes from user to user. Options stay ascending.
        let slot = (actual >= 30 ? actual / 10 : actual) % 3
        let factors: [Double]
        switch slot {
        case 0: factors = [1.55, 2.2]   // correct is the smallest
        case 1: factors = [0.5, 1.55]   // correct is in the middle
        default: factors = [0.45, 0.7]  // correct is the largest
        }

        let step = stepFor(actual)
        var values: [Int] = [actual]
        for factor in factors {
            var candidate = nice(Double(actual) * factor)
            while candidate <= 0 || values.contains(candidate) {
                candidate += factor < 1 ? -step : step
                if candidate <= 0 { candidate = actual + step * (values.count + 1) }
            }
            values.append(candidate)
        }
        return values.sorted().map { QuizOption(value: $0, isCorrect: $0 == actual) }
    }

    private static func stepFor(_ value: Int) -> Int {
        value >= 1000 ? 10 : value >= 100 ? 5 : 1
    }

    private static func nice(_ value: Double) -> Int {
        let step = Double(stepFor(Int(value)))
        return Int((value / step).rounded() * step)
    }
}
