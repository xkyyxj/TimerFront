import Foundation
import UIKit

@Observable
class FocusTimerManager {
    var timeLeft: Int = 1500 // 25 minutes for pomodoro
    var isRunning: Bool = false
    var mode: FocusMode = .pomodoro

    private var timer: Timer?
    private var backgroundTask: UIBackgroundTaskIdentifier = .invalid

    enum FocusMode: String, CaseIterable {
        case pomodoro = "番茄钟"
        case stopwatch = "正计时"
    }

    var pomodoroTimeLeft: Int = 1500
    var stopwatchElapsed: Int = 0

    func start() {
        isRunning = true
        startBackgroundTask()
        timer = Timer.scheduledTimer(withTimeInterval: 1.0, repeats: true) { [weak self] _ in
            guard let self = self else { return }
            Task { @MainActor in
                self.tick()
            }
        }
    }

    func pause() {
        isRunning = false
        timer?.invalidate()
        timer = nil
        endBackgroundTask()
    }

    func reset() {
        pause()
        switch mode {
        case .pomodoro:
            pomodoroTimeLeft = 1500
            timeLeft = 1500
        case .stopwatch:
            stopwatchElapsed = 0
            timeLeft = 0
        }
    }

    func switchMode(_ newMode: FocusMode) {
        reset()
        mode = newMode
        switch newMode {
        case .pomodoro:
            timeLeft = 1500
        case .stopwatch:
            timeLeft = 0
        }
    }

    private func tick() {
        switch mode {
        case .pomodoro:
            if pomodoroTimeLeft > 0 {
                pomodoroTimeLeft -= 1
                timeLeft = pomodoroTimeLeft
            } else {
                pause()
            }
        case .stopwatch:
            stopwatchElapsed += 1
            timeLeft = stopwatchElapsed
        }
    }

    func formatTime(_ seconds: Int) -> String {
        let mins = seconds / 60
        let secs = seconds % 60
        return String(format: "%02d:%02d", mins, secs)
    }

    var progress: Double {
        switch mode {
        case .pomodoro:
            return 1.0 - Double(pomodoroTimeLeft) / 1500.0
        case .stopwatch:
            return min(Double(stopwatchElapsed) / 3600.0, 1.0)
        }
    }

    private func startBackgroundTask() {
        backgroundTask = UIApplication.shared.beginBackgroundTask { [weak self] in
            self?.endBackgroundTask()
        }
    }

    private func endBackgroundTask() {
        if backgroundTask != .invalid {
            UIApplication.shared.endBackgroundTask(backgroundTask)
            backgroundTask = .invalid
        }
    }
}
