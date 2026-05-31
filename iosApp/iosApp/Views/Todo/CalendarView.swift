import SwiftUI
import Shared

struct CalendarView: View {
    let todos: [Todo]
    @State private var selectedDate = Date()

    private var groupedTodos: [String: [Todo]] {
        Dictionary(grouping: todos) { todo in
            dateKey(from: todo.createdAt)
        }
    }

    private var selectedDateTodos: [Todo] {
        let key = dateKey(from: selectedDate.timeIntervalSince1970 * 1000)
        return groupedTodos[key] ?? []
    }

    var body: some View {
        VStack(spacing: 0) {
            DatePicker(
                "选择日期",
                selection: $selectedDate,
                displayedComponents: [.date]
            )
            .datePickerStyle(.graphical)
            .padding()

            Divider()

            if selectedDateTodos.isEmpty {
                ContentUnavailableView {
                    Label("该日期无待办", systemImage: "calendar.badge.exclamationmark")
                }
            } else {
                List(selectedDateTodos, id: \.id) { todo in
                    HStack(spacing: 12) {
                        Image(systemName: todo.status == "COMPLETED" ? "checkmark.circle.fill" : "circle")
                            .foregroundColor(todo.status == "COMPLETED" ? .green : .secondary)

                        VStack(alignment: .leading, spacing: 4) {
                            Text(todo.content)
                                .strikethrough(todo.status == "COMPLETED")
                            Text(todo.createdAt > 0 ? formatDate(todo.createdAt) : "")
                                .font(.caption)
                                .foregroundColor(.secondary)
                        }

                        Spacer()
                    }
                }
                .listStyle(.insetGrouped)
            }
        }
        .navigationTitle("日历视图")
    }

    private func dateKey(from timestamp: TimeInterval) -> String {
        let date = Date(timeIntervalSince1970: timestamp / 1000)
        let formatter = DateFormatter()
        formatter.dateFormat = "yyyy-MM-dd"
        return formatter.string(from: date)
    }

    private func formatDate(_ timestamp: Int64) -> String {
        let date = Date(timeIntervalSince1970: TimeInterval(timestamp) / 1000)
        let formatter = DateFormatter()
        formatter.dateFormat = "HH:mm"
        return formatter.string(from: date)
    }
}
