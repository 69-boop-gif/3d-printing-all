import WidgetKit
import SwiftUI

struct Entry: TimelineEntry {
    let date: Date
}

struct Provider: TimelineProvider {
    func placeholder(in context: Context) -> Entry { Entry(date: .now) }

    func getSnapshot(in context: Context, completion: @escaping (Entry) -> Void) {
        completion(Entry(date: .now))
    }

    func getTimeline(in context: Context, completion: @escaping (Timeline<Entry>) -> Void) {
        let now = Date()
        let startMin = Calendar.current.date(bySetting: .second, value: 0, of: now) ?? now
        let entries = (0..<60).map { Entry(date: startMin.addingTimeInterval(Double($0) * 60)) }
        completion(Timeline(entries: entries, policy: .atEnd))
    }
}

struct WidgetView: View {
    let entry: Entry

    var body: some View {
        let s = Shared.start
        let p = Calc.parts(from: s, to: entry.date)
        VStack(spacing: 4) {
            Text("♥ Zusammen seit").font(.caption)
            Text(Calc.yearMonthWeekDay(p))
                .font(.system(size: 18, weight: .bold, design: .rounded))
                .minimumScaleFactor(0.5)
                .lineLimit(2)
            Text(Calc.hourMinute(p)).font(.system(size: 15, design: .rounded))
            // Live-Sekunden: zählt Std:Min:Sek der gesamten Zeit selbst hoch
            Text(s, style: .timer)
                .font(.system(size: 16, weight: .bold, design: .rounded))
                .monospacedDigit()
            Text("Std : Min : Sek (live)").font(.system(size: 9)).opacity(0.8)
        }
        .multilineTextAlignment(.center)
        .foregroundStyle(.white)
        .shadow(color: .black.opacity(0.5), radius: 3)
        .containerBackground(for: .widget) {
            Image(uiImage: Background.forWidget())
                .resizable()
                .scaledToFill()
        }
    }
}

@main
struct UnsereZeitWidget: Widget {
    var body: some WidgetConfiguration {
        StaticConfiguration(kind: "UnsereZeitWidget", provider: Provider()) { entry in
            WidgetView(entry: entry)
        }
        .configurationDisplayName("Unsere Zeit")
        .description("Zeigt, wie lange ihr schon zusammen seid.")
        .supportedFamilies([.systemSmall, .systemMedium])
    }
}
