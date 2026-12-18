import Foundation
import UIKit
import CoreImage

enum Shared {
    static let group = "group.de.unserezeit.app"
    static var defaults: UserDefaults { UserDefaults(suiteName: group) ?? .standard }
    static var dir: URL {
        FileManager.default.containerURL(forSecurityApplicationGroupIdentifier: group)
            ?? FileManager.default.urls(for: .documentDirectory, in: .userDomainMask)[0]
    }
    static var originalURL: URL { dir.appendingPathComponent("bg_original.jpg") }
    static var processedURL: URL { dir.appendingPathComponent("bg.jpg") }

    static var start: Date {
        get {
            if let d = defaults.object(forKey: "start") as? Date { return d }
            let d = Date()
            defaults.set(d, forKey: "start")
            return d
        }
        set { defaults.set(newValue, forKey: "start") }
    }
    static var blur: Double {
        get { defaults.object(forKey: "blur") as? Double ?? 0 }
        set { defaults.set(newValue, forKey: "blur") }
    }
    static var dim: Double {
        get { defaults.object(forKey: "dim") as? Double ?? 25 }
        set { defaults.set(newValue, forKey: "dim") }
    }
    static var sat: Double {
        get { defaults.object(forKey: "sat") as? Double ?? 100 }
        set { defaults.set(newValue, forKey: "sat") }
    }
}

struct Parts {
    var years = 0, months = 0, weeks = 0, days = 0, hours = 0, minutes = 0, seconds = 0
}

enum Calc {
    static func parts(from s: Date, to n: Date) -> Parts {
        let now = max(s, n)
        let c = Calendar.current.dateComponents([.year, .month, .day, .hour, .minute, .second], from: s, to: now)
        let d = c.day ?? 0
        return Parts(years: c.year ?? 0, months: c.month ?? 0, weeks: d / 7, days: d % 7,
                     hours: c.hour ?? 0, minutes: c.minute ?? 0, seconds: c.second ?? 0)
    }

    static func totalSeconds(from s: Date, to n: Date) -> Int { Int(max(s, n).timeIntervalSince(s)) }
    static func totalYears(from s: Date, to n: Date) -> Int {
        Calendar.current.dateComponents([.year], from: s, to: max(s, n)).year ?? 0
    }
    static func totalMonths(from s: Date, to n: Date) -> Int {
        Calendar.current.dateComponents([.month], from: s, to: max(s, n)).month ?? 0
    }

    private static func u(_ v: Int, _ one: String, _ many: String) -> String { "\(v) \(v == 1 ? one : many)" }

    static func lines(_ p: Parts) -> [String] {
        var l: [String] = []
        if p.years > 0 { l.append(u(p.years, "Jahr", "Jahre")) }
        if p.months > 0 { l.append(u(p.months, "Monat", "Monate")) }
        l.append(u(p.weeks, "Woche", "Wochen"))
        l.append(u(p.days, "Tag", "Tage"))
        l.append(u(p.hours, "Stunde", "Stunden"))
        l.append(u(p.minutes, "Minute", "Minuten"))
        l.append(u(p.seconds, "Sekunde", "Sekunden"))
        return l
    }

    static func yearMonthWeekDay(_ p: Parts) -> String {
        var l: [String] = []
        if p.years > 0 { l.append(u(p.years, "Jahr", "Jahre")) }
        if p.months > 0 { l.append(u(p.months, "Monat", "Monate")) }
        l.append(u(p.weeks, "Woche", "Wochen"))
        l.append(u(p.days, "Tag", "Tage"))
        return l.joined(separator: " · ")
    }

    static func hourMinute(_ p: Parts) -> String { "\(p.hours) Std · \(p.minutes) Min" }
}

enum Background {
    private static func downscale(_ img: UIImage, _ maxSide: CGFloat) -> UIImage {
        let m = max(img.size.width, img.size.height)
        let f = min(1, maxSide / m)
        let size = CGSize(width: img.size.width * f, height: img.size.height * f)
        let fmt = UIGraphicsImageRendererFormat()
        fmt.scale = 1
        // Zeichnen normalisiert auch die Bild-Ausrichtung
        return UIGraphicsImageRenderer(size: size, format: fmt).image { _ in
            img.draw(in: CGRect(origin: .zero, size: size))
        }
    }

    private static func gradient(_ size: CGSize) -> UIImage {
        let fmt = UIGraphicsImageRendererFormat()
        fmt.scale = 1
        return UIGraphicsImageRenderer(size: size, format: fmt).image { ctx in
            let colors = [UIColor(red: 1, green: 0.37, blue: 0.49, alpha: 1).cgColor,
                          UIColor(red: 0.70, green: 0.23, blue: 0.79, alpha: 1).cgColor,
                          UIColor(red: 0.29, green: 0.24, blue: 0.91, alpha: 1).cgColor]
            let g = CGGradient(colorsSpace: CGColorSpaceCreateDeviceRGB(), colors: colors as CFArray, locations: [0, 0.5, 1])!
            ctx.cgContext.drawLinearGradient(g, start: .zero, end: CGPoint(x: size.width, y: size.height), options: [])
        }
    }

    static func render(maxSide: CGFloat) -> UIImage {
        var src: UIImage
        if let d = try? Data(contentsOf: Shared.originalURL), let i = UIImage(data: d) {
            src = downscale(i, maxSide)
        } else {
            src = gradient(CGSize(width: maxSide * 0.5625, height: maxSide))
        }
        if let cg0 = src.cgImage {
            var ci = CIImage(cgImage: cg0)
            let extent = ci.extent
            let blur = Shared.blur
            if blur > 0 {
                let sigma = blur * 0.3 * Double(maxSide) / 900.0
                ci = ci.clampedToExtent().applyingGaussianBlur(sigma: sigma).cropped(to: extent)
            }
            ci = ci.applyingFilter("CIColorControls", parameters: [kCIInputSaturationKey: Shared.sat / 100.0])
            if let cg = CIContext().createCGImage(ci, from: extent) {
                src = UIImage(cgImage: cg)
            }
        }
        let dim = Shared.dim / 100.0
        if dim > 0 {
            let fmt = UIGraphicsImageRendererFormat()
            fmt.scale = 1
            src = UIGraphicsImageRenderer(size: src.size, format: fmt).image { _ in
                src.draw(at: .zero)
                UIColor.black.withAlphaComponent(dim).setFill()
                UIRectFillUsingBlendMode(CGRect(origin: .zero, size: src.size), .normal)
            }
        }
        return src
    }

    static func save(_ img: UIImage) {
        try? img.jpegData(compressionQuality: 0.88)?.write(to: Shared.processedURL)
    }

    static func forWidget() -> UIImage {
        if let i = UIImage(contentsOfFile: Shared.processedURL.path) { return downscale(i, 700) }
        return render(maxSide: 700)
    }
}
