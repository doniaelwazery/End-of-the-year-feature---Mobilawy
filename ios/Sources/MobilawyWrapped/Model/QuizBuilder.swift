import Foundation

struct QuizOption: Equatable, Identifiable {
    let litres: Int
    let isCorrect: Bool
    var id: Int { litres }
}

/// Builds the three "How many litres?" answers.
enum QuizBuilder {
    static func options(for fuel: WrappedData.Fuel) -> [QuizOption] {
        let actual = fuel.litres

        if let provided = fuel.quizOptions, provided.count >= 2, provided.contains(actual),
           Set(provided).count == provided.count {
            return provided.map { QuizOption(litres: $0, isCorrect: $0 == actual) }
        }

        // The correct answer's position (first, middle, last) changes from user to user,
        // so the right answer is not always the middle one. Options stay in ascending order.
        let slot = (actual / 10) % 3
        let factors: [Double]
        switch slot {
        case 0: factors = [1.55, 2.2]   // correct is the smallest
        case 1: factors = [0.5, 1.55]   // correct is in the middle
        default: factors = [0.45, 0.7]  // correct is the largest
        }

        var values: [Int] = [actual]
        for factor in factors {
            var candidate = nice(Double(actual) * factor)
            let step = stepFor(actual)
            while candidate <= 0 || values.contains(candidate) {
                candidate += factor < 1 ? -step : step
                if candidate <= 0 { candidate = actual + step * (values.count + 1) }
            }
            values.append(candidate)
        }
        return values.sorted().map { QuizOption(litres: $0, isCorrect: $0 == actual) }
    }

    private static func stepFor(_ value: Int) -> Int {
        value >= 1000 ? 10 : value >= 100 ? 5 : 1
    }

    private static func nice(_ value: Double) -> Int {
        let step = Double(stepFor(Int(value)))
        return Int((value / step).rounded() * step)
    }
}
