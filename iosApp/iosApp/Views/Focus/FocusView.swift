import SwiftUI

struct FocusView: View {
    @State private var timerManager = FocusTimerManager()

    var body: some View {
        VStack(spacing: 32) {
            // Mode picker
            Picker("模式", selection: Binding(
                get: { timerManager.mode },
                set: { timerManager.switchMode($0) }
            )) {
                ForEach(FocusTimerManager.FocusMode.allCases, id: \.self) { mode in
                    Text(mode.rawValue).tag(mode)
                }
            }
            .pickerStyle(.segmented)
            .padding(.horizontal)
            .padding(.top, 20)

            Spacer()

            // Timer circle
            ZStack {
                Circle()
                    .stroke(Color(.systemGray5), lineWidth: 12)
                    .frame(width: 240, height: 240)

                Circle()
                    .trim(from: 0, to: timerManager.progress)
                    .stroke(
                        AngularGradient(
                            colors: [Color(hex: "6C63FF"), Color(hex: "3B82F6"), Color(hex: "6C63FF")],
                            center: .center
                        ),
                        style: StrokeStyle(lineWidth: 12, lineCap: .round)
                    )
                    .frame(width: 240, height: 240)
                    .rotationEffect(.degrees(-90))
                    .animation(.linear(duration: 1), value: timerManager.progress)

                VStack(spacing: 8) {
                    Text(timerManager.formatTime(timerManager.timeLeft))
                        .font(.system(size: 48, weight: .bold, design: .monospaced))
                        .foregroundStyle(
                            LinearGradient(
                                colors: [Color(hex: "6C63FF"), Color(hex: "3B82F6")],
                                startPoint: .leading,
                                endPoint: .trailing
                            )
                        )

                    Text(timerManager.mode == .pomodoro ? "番茄钟" : "正计时")
                        .font(.subheadline)
                        .foregroundColor(.secondary)
                }
            }

            Spacer()

            // Controls
            HStack(spacing: 32) {
                Button(action: { timerManager.reset() }) {
                    VStack(spacing: 6) {
                        Image(systemName: "arrow.counterclockwise")
                            .font(.title2)
                        Text("重置")
                            .font(.caption)
                    }
                    .foregroundColor(.secondary)
                }

                Button(action: {
                    if timerManager.isRunning {
                        timerManager.pause()
                    } else {
                        timerManager.start()
                    }
                }) {
                    Image(systemName: timerManager.isRunning ? "pause.fill" : "play.fill")
                        .font(.system(size: 32))
                        .foregroundColor(.white)
                        .frame(width: 80, height: 80)
                        .background(
                            LinearGradient(
                                colors: [Color(hex: "6C63FF"), Color(hex: "3B82F6")],
                                startPoint: .topLeading,
                                endPoint: .bottomTrailing
                            )
                        )
                        .clipShape(Circle())
                        .shadow(color: Color(hex: "6C63FF").opacity(0.3), radius: 12, y: 4)
                }

                // Placeholder for symmetry
                VStack(spacing: 6) {
                    Image(systemName: "arrow.counterclockwise")
                        .font(.title2)
                    Text("重置")
                        .font(.caption)
                }
                .foregroundColor(.clear)
            }
            .padding(.bottom, 40)
        }
        .navigationTitle("专注模式")
    }
}
