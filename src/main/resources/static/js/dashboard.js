document.addEventListener("DOMContentLoaded", function () {
  const token = localStorage.getItem("token");

  if (!token) {
    window.location.href = "/login";
    return;
  }

  const headers = {
    "Content-Type": "application/json",
    Authorization: "Bearer " + token,
  };

  let allTasks = [];
  let generatedAiTask = null;
  let editingTask = null;
  let deleteConfirmationResolve = null;

  const $ = (id) => document.getElementById(id);

  // Premium Toast Notification System
  function showToast(message, type = "success") {
    let container = $("tfToastContainer");

    if (!container) {
      container = document.createElement("div");
      container.id = "tfToastContainer";
      container.className = "tf-toast-container";
      document.body.appendChild(container);
    }

    const toast = document.createElement("div");
    toast.className = `tf-toast tf-toast-${type}`;

    const icon = document.createElement("span");
    icon.className = "tf-toast-icon";
    icon.textContent = type === "success" ? "✓" : "✕";

    const text = document.createElement("span");
    text.textContent = message;

    toast.append(icon, text);
    container.appendChild(toast);

    requestAnimationFrame(() => toast.classList.add("show"));

    setTimeout(() => {
      toast.classList.remove("show");
      setTimeout(() => toast.remove(), 300);
    }, 3000);
  }

  // Reusable Message Helper
  function showMessage(element, message, type = "success") {
    if (!element) return;

    element.textContent = message;
    element.className = "tf-message " + type;
  }

  // Load User Profile
  async function loadProfile() {
    try {
      const response = await fetch("/api/users/profile", { headers });

      if (response.status === 401 || response.status === 403) {
        logout();
        return;
      }

      if (!response.ok) return;

      const data = await response.json();
      const name = data.fullName || "User";
      const initial = name.trim().charAt(0).toUpperCase();

      if ($("profileName")) $("profileName").textContent = name;
      if ($("profileEmail")) $("profileEmail").textContent = data.email || "";
      if ($("welcomeName")) {
        $("welcomeName").textContent = name.split(" ")[0];
      }
      if ($("profileAvatar")) $("profileAvatar").textContent = initial;
    } catch (error) {
      console.error("Profile loading failed:", error);
    }
  }

  // Load Dashboard Statistics
  async function loadDashboard() {
    try {
      const response = await fetch("/api/dashboard", { headers });

      if (response.status === 401 || response.status === 403) {
        logout();
        return;
      }

      if (!response.ok) return;

      const data = await response.json();

      if ($("totalTasks")) $("totalTasks").textContent = data.totalTasks ?? 0;
      if ($("pendingTasks")) $("pendingTasks").textContent = data.pendingTasks ?? 0;
      if ($("inProgressTasks")) {
        $("inProgressTasks").textContent = data.inProgressTasks ?? 0;
      }
      if ($("completedTasks")) {
        $("completedTasks").textContent = data.completedTasks ?? 0;
      }
      if ($("overdueTasks")) {
        $("overdueTasks").textContent = data.overdueTasks ?? 0;
      }
    } catch (error) {
      console.error("Dashboard loading failed:", error);
    }
  }

  // Load All Tasks
  async function loadTasks() {
    const taskList = $("taskList");

    try {
      const response = await fetch("/api/tasks", { headers });

      if (response.status === 401 || response.status === 403) {
        logout();
        return;
      }

      if (!response.ok) {
        taskList.textContent = "Unable to load tasks. Please try again.";
        return;
      }

      allTasks = await response.json();
      applyFilters();
    } catch (error) {
      taskList.textContent = "Unable to load tasks. Please check your connection.";
      console.error(error);
    }
  }

  // Date Formatting
  function formatDate(dateValue) {
    if (!dateValue) return "No due date";

    const date = new Date(dateValue + "T00:00:00");

    if (Number.isNaN(date.getTime())) return dateValue;

    return date.toLocaleDateString("en-IN", {
      day: "numeric",
      month: "short",
      year: "numeric",
    });
  }

  // Check Overdue Task
  function isOverdue(task) {
    if (!task.dueDate || task.status === "COMPLETED") return false;

    const today = new Date();
    today.setHours(0, 0, 0, 0);

    return new Date(task.dueDate + "T00:00:00") < today;
  }

  // Apply Search and Filters
  function applyFilters() {
    const keyword = $("searchInput").value.trim().toLowerCase();
    const selectedStatus = $("statusFilter").value;
    const selectedPriority = $("priorityFilter").value;

    const filteredTasks = allTasks.filter((task) => {
      const matchesSearch =
        (task.title || "").toLowerCase().includes(keyword) ||
        (task.description || "").toLowerCase().includes(keyword);

      const matchesStatus =
        selectedStatus === "ALL" || task.status === selectedStatus;

      const matchesPriority =
        selectedPriority === "ALL" || task.priority === selectedPriority;

      return matchesSearch && matchesStatus && matchesPriority;
    });

    const sortOrder = $("sortFilter").value;

    if (sortOrder === "ASC" || sortOrder === "DESC") {
      filteredTasks.sort((a, b) => {
        if (!a.dueDate) return 1;
        if (!b.dueDate) return -1;

        const difference = new Date(a.dueDate) - new Date(b.dueDate);

        return sortOrder === "ASC" ? difference : -difference;
      });
    }

    renderTasks(filteredTasks);
  }

  // Custom Delete Confirmation Modal
  function createDeleteModal() {
    if ($("taskDeleteModal")) return;

    const overlay = document.createElement("div");
    overlay.id = "taskDeleteModal";
    overlay.className = "tf-modal-overlay";

    overlay.innerHTML = `
      <div class="tf-confirm-modal" role="dialog" aria-modal="true"
           aria-labelledby="deleteModalTitle">
        <div class="tf-confirm-icon">!</div>

        <h2 id="deleteModalTitle">Delete this task?</h2>

        <p id="deleteTaskMessage">
          Are you sure you want to delete this task?
          This action cannot be undone.
        </p>

        <div class="tf-confirm-actions">
          <button type="button" id="cancelDeleteTask">
            Cancel
          </button>

          <button type="button" id="confirmDeleteTask">
            Yes, Delete
          </button>
        </div>
      </div>
    `;

    document.body.appendChild(overlay);

    $("cancelDeleteTask").addEventListener("click", () => {
      closeDeleteModal(false);
    });

    $("confirmDeleteTask").addEventListener("click", () => {
      closeDeleteModal(true);
    });

    overlay.addEventListener("click", function (event) {
      if (event.target === overlay) {
        closeDeleteModal(false);
      }
    });

    document.addEventListener("keydown", function (event) {
      if (event.key === "Escape" && overlay.classList.contains("active")) {
        closeDeleteModal(false);
      }
    });
  }

  function openDeleteModal(taskTitle) {
    $("deleteTaskMessage").textContent =
      `Are you sure you want to delete "${taskTitle}"? This action cannot be undone.`;

    $("taskDeleteModal").classList.add("active");

    $("cancelDeleteTask").focus();

    return new Promise((resolve) => {
      deleteConfirmationResolve = resolve;
    });
  }

  function closeDeleteModal(confirmed) {
    const modal = $("taskDeleteModal");

    if (modal) modal.classList.remove("active");

    if (deleteConfirmationResolve) {
      deleteConfirmationResolve(confirmed);
      deleteConfirmationResolve = null;
    }
  }

  // Create Task Edit Modal
  function createEditModal() {
    if ($("taskEditModal")) return;

    const overlay = document.createElement("div");
    overlay.id = "taskEditModal";
    overlay.className = "tf-modal-overlay";

    overlay.innerHTML = `
      <div class="tf-modal" role="dialog" aria-modal="true"
           aria-labelledby="editModalTitle">

        <div class="tf-modal-header">
          <div>
            <span class="tf-modal-eyebrow">TASK MANAGEMENT</span>
            <h2 id="editModalTitle">Edit Task</h2>
          </div>

          <button type="button" class="tf-modal-close"
                  id="closeEditModal" aria-label="Close">&times;</button>
        </div>

        <form id="editTaskForm">
          <label for="editTaskTitle">Task Title</label>
          <input id="editTaskTitle" type="text" maxlength="150" required>

          <label for="editTaskDescription">Description</label>
          <textarea id="editTaskDescription" rows="4"></textarea>

          <div class="tf-modal-fields">
            <div>
              <label for="editTaskPriority">Priority</label>
              <select id="editTaskPriority">
                <option value="LOW">Low</option>
                <option value="MEDIUM">Medium</option>
                <option value="HIGH">High</option>
              </select>
            </div>

            <div>
              <label for="editTaskDueDate">Due Date</label>
              <input id="editTaskDueDate" type="date">
            </div>
          </div>

          <p id="editTaskMessage" class="tf-message"
             aria-live="polite"></p>

          <div class="tf-modal-actions">
            <button type="button" class="tf-modal-cancel"
                    id="cancelEditModal">Cancel</button>

            <button type="submit" class="tf-modal-save"
                    id="saveEditTask">Save Changes</button>
          </div>
        </form>
      </div>
    `;

    document.body.appendChild(overlay);

    $("closeEditModal").addEventListener("click", closeEditModal);
    $("cancelEditModal").addEventListener("click", closeEditModal);

    overlay.addEventListener("click", function (event) {
      if (event.target === overlay) closeEditModal();
    });

    document.addEventListener("keydown", function (event) {
      if (event.key === "Escape" && overlay.classList.contains("active")) {
        closeEditModal();
      }
    });
  }

  function openEditModal(task) {
    editingTask = task;

    $("editTaskTitle").value = task.title || "";
    $("editTaskDescription").value = task.description || "";
    $("editTaskPriority").value = task.priority || "MEDIUM";
    $("editTaskDueDate").value = task.dueDate || "";
    $("editTaskMessage").textContent = "";

    $("taskEditModal").classList.add("active");
    $("editTaskTitle").focus();
  }

  function closeEditModal() {
    const modal = $("taskEditModal");

    if (modal) modal.classList.remove("active");

    editingTask = null;
  }

  // Save Edited Task
  function setupEditForm() {
    $("editTaskForm").addEventListener("submit", async function (event) {
      event.preventDefault();

      if (!editingTask) return;

      const title = $("editTaskTitle").value.trim();
      const description = $("editTaskDescription").value.trim();
      const priority = $("editTaskPriority").value;
      const dueDate = $("editTaskDueDate").value || null;

      const saveButton = $("saveEditTask");
      const message = $("editTaskMessage");

      if (!title) {
        showMessage(message, "Please enter a task title.", "error");
        return;
      }

      saveButton.disabled = true;
      saveButton.textContent = "Saving...";

      const success = await updateTask(editingTask.id, {
        title,
        description,
        priority,
        status: editingTask.status,
        dueDate,
      });

      if (success) {
        closeEditModal();
        showToast("Task updated successfully!", "success");
        await refreshTasks();
      } else {
        showMessage(message, "Task update failed. Please try again.", "error");
      }

      saveButton.disabled = false;
      saveButton.textContent = "Save Changes";
    });
  }

  // Display Tasks
  function renderTasks(tasks) {
    const taskList = $("taskList");
    taskList.innerHTML = "";

    if (tasks.length === 0) {
      const empty = document.createElement("div");
      empty.className = "tf-empty-state";

      const icon = document.createElement("div");
      icon.className = "tf-empty-icon";
      icon.textContent = "✦";

      const title = document.createElement("h3");
      title.textContent = allTasks.length === 0
        ? "Your workspace is ready"
        : "No matching tasks found";

      const description = document.createElement("p");
      description.textContent = allTasks.length === 0
        ? "Create your first task and start organizing your work."
        : "Try changing your search or filter settings.";

      empty.append(icon, title, description);
      taskList.appendChild(empty);
      return;
    }

    tasks.forEach((task) => {
      const item = document.createElement("article");
      item.className = "task-item tf-task-item";

      const top = document.createElement("div");
      top.className = "tf-task-top";

      const title = document.createElement("h3");
      title.className = "tf-task-title";
      title.textContent = task.title || "Untitled task";

      const priority = document.createElement("span");
      priority.className =
        "tf-priority-badge " + (task.priority || "MEDIUM").toLowerCase();
      priority.textContent = task.priority || "MEDIUM";

      top.append(title, priority);

      const description = document.createElement("p");
      description.className = "tf-task-description";
      description.textContent =
        task.description || "No description provided.";

      const meta = document.createElement("div");
      meta.className = "tf-task-meta";

      const dueDate = document.createElement("span");
      dueDate.className = "tf-task-date";
      dueDate.textContent = "◷ " + formatDate(task.dueDate);

      if (isOverdue(task)) {
        dueDate.classList.add("overdue");

        const overdue = document.createElement("span");
        overdue.className = "tf-overdue-badge";
        overdue.textContent = "OVERDUE";

        meta.appendChild(overdue);
      }

      meta.appendChild(dueDate);

      const footer = document.createElement("div");
      footer.className = "tf-task-footer";

      const status = document.createElement("select");
      status.className = "tf-task-status";

      ["PENDING", "IN_PROGRESS", "COMPLETED"].forEach((value) => {
        const option = document.createElement("option");
        option.value = value;
        option.textContent = value.replace("_", " ");
        status.appendChild(option);
      });

      status.value = task.status || "PENDING";

      status.addEventListener("change", async function () {
        status.disabled = true;

        const success = await updateTask(task.id, {
          title: task.title,
          description: task.description,
          priority: task.priority,
          dueDate: task.dueDate,
          status: status.value,
        });

        if (success) {
          await refreshTasks();
        } else {
          status.value = task.status;
          showToast("Status update failed!", "error");
          status.disabled = false;
        }
      });

      const actions = document.createElement("div");
      actions.className = "tf-task-actions";

      const editButton = document.createElement("button");
      editButton.type = "button";
      editButton.className = "tf-edit-btn";
      editButton.textContent = "Edit";
      editButton.addEventListener("click", () => openEditModal(task));

      const deleteButton = document.createElement("button");
      deleteButton.type = "button";
      deleteButton.className = "tf-delete-btn";
      deleteButton.textContent = "Delete";

      // Custom Delete Confirmation
      deleteButton.addEventListener("click", async function () {
        const confirmed = await openDeleteModal(task.title);

        if (!confirmed) return;

        deleteButton.disabled = true;
        deleteButton.textContent = "Deleting...";

        try {
          const response = await fetch("/api/tasks/" + task.id, {
            method: "DELETE",
            headers,
          });

          if (response.ok) {
            showToast("Task deleted successfully!", "success");
            await refreshTasks();
          } else {
            showToast("Task deletion failed!", "error");
            deleteButton.disabled = false;
            deleteButton.textContent = "Delete";
          }
        } catch (error) {
          showToast("Server connection failed!", "error");
          deleteButton.disabled = false;
          deleteButton.textContent = "Delete";
        }
      });

      actions.append(editButton, deleteButton);
      footer.append(status, actions);
      item.append(top, description, meta, footer);

      taskList.appendChild(item);
    });
  }

  // Search and Filter Events
  $("searchInput").addEventListener("input", applyFilters);
  $("statusFilter").addEventListener("change", applyFilters);
  $("priorityFilter").addEventListener("change", applyFilters);
  $("sortFilter").addEventListener("change", applyFilters);

  // Update Task API
  async function updateTask(id, task) {
    try {
      const response = await fetch("/api/tasks/" + id, {
        method: "PUT",
        headers,
        body: JSON.stringify(task),
      });

      return response.ok;
    } catch (error) {
      console.error("Task update failed:", error);
      return false;
    }
  }

  // Refresh Tasks and Dashboard
  async function refreshTasks() {
    await loadTasks();
    await loadDashboard();
  }

  // Create Task
  $("createTaskForm").addEventListener("submit", async function (event) {
    event.preventDefault();

    const task = {
      title: $("taskTitle").value.trim(),
      description: $("taskDescription").value.trim(),
      priority: $("taskPriority").value,
      dueDate: $("taskDueDate").value || null,
      status: "PENDING",
    };

    try {
      const response = await fetch("/api/tasks", {
        method: "POST",
        headers,
        body: JSON.stringify(task),
      });

      if (!response.ok) {
        showToast("Task creation failed!", "error");
        return;
      }

      showToast("Task created successfully!", "success");

      $("createTaskForm").reset();

      await refreshTasks();
    } catch (error) {
      showToast("Server connection failed!", "error");
    }
  });

  // AI Task Generator
  $("generateAiTaskBtn").addEventListener("click", async function () {
    const prompt = $("aiPrompt").value.trim();
    const message = $("aiTaskMessage");
    const preview = $("aiTaskPreview");
    const button = $("generateAiTaskBtn");

    if (!prompt) {
      showMessage(message, "Please enter your task description.", "error");
      return;
    }

    button.disabled = true;
    button.textContent = "Generating...";
    message.textContent = "";
    preview.style.display = "none";
    generatedAiTask = null;

    try {
      const response = await fetch("/api/ai/generate-task", {
        method: "POST",
        headers,
        body: JSON.stringify({ prompt }),
      });

      if (!response.ok) {
        const errorText = await response.text();
        throw new Error(`Error ${response.status}: ${errorText}`);
      }

      generatedAiTask = await response.json();

      $("aiGeneratedTitle").textContent = generatedAiTask.title;
      $("aiGeneratedDescription").textContent =
        generatedAiTask.description;
      $("aiGeneratedPriority").textContent =
        generatedAiTask.priority;

      preview.style.display = "block";

      showToast("AI task generated successfully!", "success");
    } catch (error) {
      console.error("AI generation failed:", error);
      showToast("Failed to generate AI task.", "error");
    } finally {
      button.disabled = false;
      button.textContent = "✨ Generate Task with AI";
    }
  });

  // Save AI Generated Task
  $("saveAiTaskBtn").addEventListener("click", async function () {
    const button = $("saveAiTaskBtn");

    if (!generatedAiTask) return;

    button.disabled = true;
    button.textContent = "Saving...";

    try {
      const response = await fetch("/api/tasks", {
        method: "POST",
        headers,
        body: JSON.stringify({
          title: generatedAiTask.title,
          description: generatedAiTask.description,
          priority: generatedAiTask.priority,
          status: "PENDING",
          dueDate: null,
        }),
      });

      if (!response.ok) {
        throw new Error("Unable to save AI task.");
      }

      showToast("AI task saved successfully!", "success");

      generatedAiTask = null;
      $("aiTaskPreview").style.display = "none";
      $("aiPrompt").value = "";

      await refreshTasks();
    } catch (error) {
      console.error("AI task saving failed:", error);
      showToast("Failed to save AI task.", "error");
    } finally {
      button.disabled = false;
      button.textContent = "+ Add Task to My Tasks";
    }
  });

  // Initialize
  createEditModal();
  createDeleteModal();
  setupEditForm();

  loadProfile();
  loadDashboard();
  loadTasks();
});

// Logout
function logout() {
  localStorage.removeItem("token");
  window.location.href = "/login";
}