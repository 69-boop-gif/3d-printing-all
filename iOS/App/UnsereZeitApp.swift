import SwiftUI
import PhotosUI
import WidgetKit

@main
struct UnsereZeitApp: App {
    var body: some Scene {
        WindowGroup { ContentView() }
    }
}

struct ContentView: View {
    @State private var start = Shared.start
    @State private var bg = Background.render(maxSide: 900)
    @State private var page = 0
    @State private var showSettings = false

    var body: some View {
        ZStack {
            Image(uiImage: bg)
                .resizable()
                .scaledToFill()
                .ignoresSafeArea()

            TabView(selection: $page) {
                ForEach(0..<8, id: \.self) { i in
                    PageView(index: i, start: start).tag(i)
                }
            }
            .tabViewStyle(.page(indexDisplayMode: .always))

            VStack {
                HStack {
                    Spacer()
                    Button { showSettings = true } label: {
                        Image(systemName: "gearshape.fill")
                            .font(.title2)
                            .foregroundStyle(.white)
                            .padding(12)
                            .background(.black.opacity(0.35), in: Circle())
                    }
                }
                .padding()
                Spacer()
            }
        }
        .clipped()
        .sheet(isPresented: $showSettings) {
            SettingsView(start: $start, bg: $bg)
                .presentationDetents([.medium, .large])
        }
    }
}

struct PageView: View {
    let index: Int
    let start: Date

    var body: some View {
        TimelineView(.periodic(from: .now, by: 1)) { ctx in
            let now = max(start, ctx.date)
            let secs = Calc.totalSeconds(from: start, to: now)
            VStack(spacing: 8) {
                Text("♥ Wir sind zusammen seit").font(.headline)
                switch index {
                case 0:
                    VStack(spacing: 4) {
                        ForEach(Calc.lines(Calc.parts(from: start, to: now)), id: \.self) { l in
                            Text(l).font(.system(size: 32, weight: .bold, design: .rounded))
                        }
                    }
                case 1: big(Calc.totalYears(from: start, to: now), "Jahre")
                case 2: big(Calc.totalMonths(from: start, to: now), "Monate")
                case 3: big(secs / 86400 / 7, "Wochen")
                case 4: big(secs / 86400, "Tage")
                case 5: big(secs / 3600, "Stunden")
                case 6: big(secs / 60, "Minuten")
                default: big(secs, "Sekunden")
                }
                Text("seit \(start.formatted(date: .numeric, time: .shortened))")
                    .font(.subheadline).opacity(0.85)
            }
            .foregroundStyle(.white)
            .shadow(color: .black.opacity(0.5), radius: 6)
            .multilineTextAlignment(.center)
            .padding()
        }
    }

    private func big(_ v: Int, _ label: String) -> some View {
        VStack(spacing: 2) {
            Text(v.formatted())
                .font(.system(size: 60, weight: .heavy, design: .rounded))
                .minimumScaleFactor(0.4)
                .lineLimit(1)
            Text(label).font(.title)
        }
    }
}

struct SettingsView: View {
    @Binding var start: Date
    @Binding var bg: UIImage
    @State private var blur = Shared.blur
    @State private var dim = Shared.dim
    @State private var sat = Shared.sat
    @State private var item: PhotosPickerItem?

    var body: some View {
        Form {
            Section("Zusammen seit") {
                DatePicker("Datum & Uhrzeit", selection: $start, in: ...Date(),
                           displayedComponents: [.date, .hourAndMinute])
            }
            Section("Hintergrund") {
                PhotosPicker(selection: $item, matching: .images) {
                    Label("Hintergrundbild wählen", systemImage: "photo")
                }
                Button("Standard-Hintergrund") {
                    try? FileManager.default.removeItem(at: Shared.originalURL)
                    refreshFull()
                }
            }
            Section("Effekte") {
                row("Weichzeichnen", $blur, 100)
                row("Abdunkeln", $dim, 85)
                row("Farbsättigung", $sat, 100)
            }
        }
        .onChange(of: start) { _, v in
            Shared.start = v
            WidgetCenter.shared.reloadAllTimelines()
        }
        .onChange(of: blur) { _, v in Shared.blur = v; bg = Background.render(maxSide: 420) }
        .onChange(of: dim) { _, v in Shared.dim = v; bg = Background.render(maxSide: 420) }
        .onChange(of: sat) { _, v in Shared.sat = v; bg = Background.render(maxSide: 420) }
        .onChange(of: item) { _, newItem in
            Task {
                if let d = try? await newItem?.loadTransferable(type: Data.self) {
                    try? d.write(to: Shared.originalURL)
                    refreshFull()
                }
            }
        }
    }

    private func row(_ title: String, _ value: Binding<Double>, _ max: Double) -> some View {
        VStack(alignment: .leading) {
            Text("\(title): \(Int(value.wrappedValue))")
            Slider(value: value, in: 0...max) { editing in
                if !editing { refreshFull() }
            }
        }
    }

    private func refreshFull() {
        let img = Background.render(maxSide: 900)
        Background.save(img)
        bg = img
        WidgetCenter.shared.reloadAllTimelines()
    }
}
