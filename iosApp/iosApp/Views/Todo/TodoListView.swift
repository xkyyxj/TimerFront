import SwiftUI
import Shared

struct TodoListView: View {
    @State private var todoList: [Todo] = []
    @State private var isLoading = false
    @State private var showAddDialog = false
    @State private var newTaskText = ""
    @State private var showCalendar = false

    private let todoService = TodoServiceImpl()

    var body: some View {
        Group {
            if todoList.isEmpty && !isLoading {
                ContentUnavailableView {
                    Label("暂无待办事项", systemImage: "checklist")
                } description: {
                    Text("点击右下角 + 添加新任务")
                }
            } else {
                List {
                    ForEach(todoList, id: \.id) { item in
                        TodoItemRow(item: item) {
                            toggleComplete(item)
                        }
                    }
                    .onDelete { indexSet in
                        deleteItems(at: indexSet)
                    }
                }
                .listStyle(.insetGrouped)
            }
        }
        .navigationTitle("我的待办")
        .toolbar {
            ToolbarItem(placement: .topBarTrailing) {
                Menu {
                    Button {
                        showCalendar = true
                    } label: {
                        Label("日历", systemImage: "calendar")
                    }
                } label: {
                    Image(systemName: "ellipsis.circle")
                }
            }

            ToolbarItem(placement: .bottomBar) {
                Button {
                    showAddDialog = true
                } label: {
                    Image(systemName: "plus.circle.fill")
                        .font(.title2)
                }
            }
        }
        .sheet(isPresented: $showAddDialog) {
            AddTodoSheet(newTaskText: $newTaskText) {
                addTodo()
            }
        }
        .sheet(isPresented: $showCalendar) {
            NavigationStack {
                CalendarView(todos: todoList)
                    .toolbar {
                        ToolbarItem(placement: .topBarLeading) {
                            Button("关闭") { showCalendar = false }
                        }
                    }
            }
        }
        .task {
            await loadTodos()
        }
        .overlay {
            if isLoading {
                LoadingOverlay()
            }
        }
    }

    private func loadTodos() async {
        isLoading = true
        do {
            todoList = try await todoService.queryAllTodoItem()
        } catch {
            print("加载待办列表失败: \(error)")
        }
        isLoading = false
    }

    private func addTodo() {
        guard !newTaskText.trimmingCharacters(in: .whitespaces).isEmpty else { return }
        isLoading = true

        Task {
            do {
                let newTodo = Todo()
                newTodo.content = newTaskText
                newTodo.status = "PENDING"
                newTodo.deadline = Int64(Date().timeIntervalSince1970 * 1000) + 60000

                let newId = try await todoService.addTodoItem(todo: newTodo)
                newTodo.id = newId

                NotificationHelper.scheduleTodoNotification(
                    id: newId,
                    title: "待办提醒",
                    content: newTodo.content,
                    triggerAtMillis: newTodo.deadline
                )

                await MainActor.run {
                    todoList.append(newTodo)
                    newTaskText = ""
                    showAddDialog = false
                    isLoading = false
                }
            } catch {
                await MainActor.run {
                    isLoading = false
                }
            }
        }
    }

    private func toggleComplete(_ item: Todo) {
        if let index = todoList.firstIndex(where: { $0.id == item.id }) {
            todoList[index].status = item.status == "COMPLETED" ? "PENDING" : "COMPLETED"
        }
    }

    private func deleteItems(at offsets: IndexSet) {
        todoList.remove(atOffsets: offsets)
    }
}

// MARK: - Todo Item Row

struct TodoItemRow: View {
    let item: Todo
    let onToggle: () -> Void

    var body: some View {
        Button(action: onToggle) {
            HStack(spacing: 12) {
                Image(systemName: item.status == "COMPLETED" ? "checkmark.circle.fill" : "circle")
                    .font(.title3)
                    .foregroundColor(item.status == "COMPLETED" ? .green : .secondary)

                Text(item.content)
                    .strikethrough(item.status == "COMPLETED")
                    .foregroundColor(item.status == "COMPLETED" ? .secondary : .primary)

                Spacer()
            }
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .swipeActions(edge: .trailing) {
            Button(role: .destructive) {
                // Delete action handled by parent
            } label: {
                Label("删除", systemImage: "trash")
            }
        }
    }
}

// MARK: - Add Todo Sheet

struct AddTodoSheet: View {
    @Binding var newTaskText: String
    let onConfirm: () -> Void
    @Environment(\.dismiss) private var dismiss

    var body: some View {
        NavigationStack {
            VStack(spacing: 16) {
                TextField("输入任务内容...", text: $newTaskText, axis: .vertical)
                    .textFieldStyle(.roundedBorder)
                    .lineLimit(3...6)
                    .padding()
            }
            .navigationTitle("添加新任务")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("取消") { dismiss() }
                }
                ToolbarItem(placement: .confirmationAction) {
                    Button("确定") {
                        onConfirm()
                    }
                    .disabled(newTaskText.trimmingCharacters(in: .whitespaces).isEmpty)
                }
            }
        }
        .presentationDetents([.medium])
    }
}
