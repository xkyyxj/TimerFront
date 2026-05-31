import SwiftUI
import Shared

struct CheckInListView: View {
    @State private var taskList: [CheckInTask] = []
    @State private var recordMap: [Int64: [CheckInRecord]] = [:]
    @State private var isLoading = false
    @State private var showAddSheet = false
    @State private var calendarTaskId: Int64?

    private let checkInService = CheckInServiceImpl()

    private var todayStr: String {
        let formatter = DateFormatter()
        formatter.dateFormat = "yyyy-MM-dd"
        return formatter.string(from: Date())
    }

    var body: some View {
        Group {
            if taskList.isEmpty && !isLoading {
                ContentUnavailableView {
                    Label("还没有打卡任务", systemImage: "checkmark.circle.badge.questionmark")
                } description: {
                    Text("点击右下角 + 添加一个吧")
                }
            } else {
                List {
                    ForEach(taskList, id: \.id) { task in
                        CheckInTaskCard(
                            task: task,
                            records: recordMap[task.id] ?? [],
                            todayStr: todayStr,
                            onCheckIn: { checkIn(task) },
                            onShowCalendar: { calendarTaskId = task.id }
                        )
                    }
                    .onDelete { offsets in
                        deleteTasks(at: offsets)
                    }
                }
                .listStyle(.insetGrouped)
            }
        }
        .navigationTitle("每日打卡")
        .toolbar {
            ToolbarItem(placement: .bottomBar) {
                Button {
                    showAddSheet = true
                } label: {
                    Image(systemName: "plus.circle.fill")
                        .font(.title2)
                }
            }
        }
        .sheet(isPresented: $showAddSheet) {
            AddCheckInTaskSheet { task in
                Task {
                    try? await checkInService.addTask(task: task)
                    await refreshData()
                }
            }
        }
        .sheet(item: $calendarTaskId) { taskId in
            NavigationStack {
                let task = taskList.first { $0.id == taskId }
                let records = recordMap[taskId] ?? []
                if let task = task {
                    CheckInCalendarSheet(taskTitle: task.title, records: records)
                }
            }
        }
        .task {
            await refreshData()
        }
        .overlay {
            if isLoading {
                LoadingOverlay()
            }
        }
    }

    private func refreshData() async {
        isLoading = true
        do {
            taskList = try await checkInService.queryAllTasks()
            var map: [Int64: [CheckInRecord]] = [:]
            for task in taskList {
                map[task.id] = try await checkInService.queryRecordsByTask(taskId: task.id)
            }
            recordMap = map
        } catch {
            print("加载打卡数据失败: \(error)")
        }
        isLoading = false
    }

    private func checkIn(_ task: CheckInTask) {
        Task {
            try? await checkInService.checkIn(taskId: task.id, date: todayStr)
            await refreshData()
        }
    }

    private func deleteTasks(at offsets: IndexSet) {
        Task {
            for index in offsets {
                let task = taskList[index]
                try? await checkInService.deleteTask(taskId: task.id)
            }
            await refreshData()
        }
    }
}

// MARK: - CheckIn Task Card

struct CheckInTaskCard: View {
    let task: CheckInTask
    let records: [CheckInRecord]
    let todayStr: String
    let onCheckIn: () -> Void
    let onShowCalendar: () -> Void

    private var totalCheckIns: Int { records.count }

    private var hasCheckedInToday: Bool {
        records.contains { $0.date == todayStr }
    }

    private var cycleLabel: String {
        switch task.cycleType {
        case "DAILY": return "每天"
        case "WEEKDAY": return "工作日"
        case "HOLIDAY": return "节假日"
        case "CUSTOM": return "自定义"
        default: return task.cycleType
        }
    }

    var body: some View {
        VStack(alignment: .leading, spacing: 12) {
            HStack {
                Text(task.title)
                    .font(.headline)

                Spacer()

                Text(cycleLabel)
                    .font(.caption)
                    .padding(.horizontal, 8)
                    .padding(.vertical, 4)
                    .background(Color(hex: "6C63FF").opacity(0.1))
                    .foregroundColor(Color(hex: "6C63FF"))
                    .clipShape(Capsule())
            }

            Text("累计打卡 \(totalCheckIns) 次")
                .font(.subheadline)
                .foregroundColor(.secondary)

            HStack(spacing: 12) {
                Button(action: onShowCalendar) {
                    Label("日历", systemImage: "calendar")
                        .font(.subheadline)
                }
                .buttonStyle(.bordered)
                .tint(.secondary)

                Spacer()

                Button(action: onCheckIn) {
                    Label(hasCheckedInToday ? "已打卡" : "打卡", systemImage: hasCheckedInToday ? "checkmark.circle.fill" : "checkmark.circle")
                        .font(.subheadline)
                        .fontWeight(.medium)
                }
                .buttonStyle(.borderedProminent)
                .tint(hasCheckedInToday ? .green : Color(hex: "6C63FF"))
                .disabled(hasCheckedInToday)
            }
        }
        .padding(.vertical, 4)
    }
}

// MARK: - Add CheckIn Task Sheet

struct AddCheckInTaskSheet: View {
    let onConfirm: (CheckInTask) -> Void
    @Environment(\.dismiss) private var dismiss
    @State private var title = ""
    @State private var cycleType = "DAILY"
    @State private var customDays: Set<Int> = []

    private let cycleOptions = [
        ("DAILY", "每天"),
        ("WEEKDAY", "工作日"),
        ("HOLIDAY", "节假日"),
        ("CUSTOM", "自定义")
    ]

    var body: some View {
        NavigationStack {
            Form {
                Section("任务名称") {
                    TextField("输入打卡任务名称", text: $title)
                }

                Section("打卡周期") {
                    ForEach(cycleOptions, id: \.0) { value, label in
                        Button {
                            cycleType = value
                        } label: {
                            HStack {
                                Text(label)
                                    .foregroundColor(.primary)
                                Spacer()
                                if cycleType == value {
                                    Image(systemName: "checkmark")
                                        .foregroundColor(Color(hex: "6C63FF"))
                                }
                            }
                        }
                    }
                }

                if cycleType == "CUSTOM" {
                    Section("选择日期（每月）") {
                        LazyVGrid(columns: Array(repeating: GridItem(.flexible()), count: 7), spacing: 8) {
                            ForEach(1...31, id: \.self) { day in
                                Button {
                                    if customDays.contains(day) {
                                        customDays.remove(day)
                                    } else {
                                        customDays.insert(day)
                                    }
                                } label: {
                                    Text("\(day)")
                                        .font(.subheadline)
                                        .frame(width: 36, height: 36)
                                        .background(customDays.contains(day) ? Color(hex: "6C63FF") : Color(.systemGray5))
                                        .foregroundColor(customDays.contains(day) ? .white : .primary)
                                        .clipShape(Circle())
                                }
                            }
                        }
                    }
                }
            }
            .navigationTitle("添加打卡任务")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("取消") { dismiss() }
                }
                ToolbarItem(placement: .confirmationAction) {
                    Button("确定") {
                        let task = CheckInTask()
                        task.title = title
                        task.cycleType = cycleType
                        task.customDays = Array(customDays).sorted()
                        onConfirm(task)
                        dismiss()
                    }
                    .disabled(title.trimmingCharacters(in: .whitespaces).isEmpty)
                }
            }
        }
    }
}

// MARK: - CheckIn Calendar Sheet

struct CheckInCalendarSheet: View {
    let taskTitle: String
    let records: [CheckInRecord]
    @State private var selectedDate = Date()
    @Environment(\.dismiss) private var dismiss

    private var checkedDates: Set<String> {
        Set(records.map { $0.date })
    }

    var body: some View {
        ScrollView {
            VStack(spacing: 16) {
                DatePicker(
                    "选择日期",
                    selection: $selectedDate,
                    displayedComponents: [.date]
                )
                .datePickerStyle(.graphical)
                .padding()

                Divider()

                VStack(alignment: .leading, spacing: 8) {
                    Text("打卡记录")
                        .font(.headline)
                        .padding(.horizontal)

                    if records.isEmpty {
                        Text("暂无打卡记录")
                            .foregroundColor(.secondary)
                            .frame(maxWidth: .infinity, alignment: .center)
                            .padding()
                    } else {
                        ForEach(records.sorted { $0.date > $1.date }, id: \.id) { record in
                            HStack {
                                Image(systemName: "checkmark.circle.fill")
                                    .foregroundColor(.green)
                                Text(record.date)
                                    .font(.subheadline)
                                Spacer()
                            }
                            .padding(.horizontal)
                            .padding(.vertical, 4)
                        }
                    }
                }
            }
        }
        .navigationTitle(taskTitle)
        .navigationBarTitleDisplayMode(.inline)
        .toolbar {
            ToolbarItem(placement: .topBarTrailing) {
                Button("关闭") { dismiss() }
            }
        }
    }
}

// MARK: - Int64 Identifiable Extension

extension Int64: @retroactive Identifiable {
    public var id: Int64 { self }
}
