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

  // Load Logged-in User Profile
  async function loadProfile() {
    try {
      const response = await fetch("/api/users/profile", { headers });

      if (response.status === 401 || response.status === 403) {
        logout();
        return;
      }

      if (!response.ok) {
        return;
      }

      const data = await response.json();

      document.getElementById("profileName").textContent = data.fullName;
      document.getElementById("profileEmail").textContent = data.email;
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

      document.getElementById("totalTasks").textContent = data.totalTasks;
      document.getElementById("pendingTasks").textContent = data.pendingTasks;
      document.getElementById("inProgressTasks").textContent =
        data.inProgressTasks;
      document.getElementById("completedTasks").textContent =
        data.completedTasks;
      document.getElementById("overdueTasks").textContent = data.overdueTasks;
    } catch (error) {
      console.error(error);
    }
  }

  // Load All Tasks
  async function loadTasks() {
    const taskList = document.getElementById("taskList");

    try {
      const response = await fetch("/api/tasks", { headers });

      if (response.status === 401 || response.status === 403) {
        logout();
        return;
      }

      if (!response.ok) {
        taskList.textContent = "Unable to load tasks.";
        return;
      }

      allTasks = await response.json();
      applyFilters();
    } catch (error) {
      taskList.textContent = "Unable to load tasks.";
      console.error(error);
    }
  }

  // Apply Search and Filters
  function applyFilters() {
    const keyword = document
      .getElementById("searchInput")
      .value.trim()
      .toLowerCase();

    const selectedStatus = document.getElementById("statusFilter").value;
    const selectedPriority = document.getElementById("priorityFilter").value;

    const filteredTasks = allTasks.filter((task) => {
      const matchesSearch = (task.title || "").toLowerCase().includes(keyword);

      const matchesStatus =
        selectedStatus === "ALL" || task.status === selectedStatus;

      const matchesPriority =
        selectedPriority === "ALL" || task.priority === selectedPriority;

      return matchesSearch && matchesStatus && matchesPriority;
    });

    // Sort Tasks by Due Date
    const sortOrder = document.getElementById("sortFilter").value;

    if (sortOrder === "ASC") {
      filteredTasks.sort((a, b) => {
        return new Date(a.dueDate) - new Date(b.dueDate);
      });
    }

    if (sortOrder === "DESC") {
      filteredTasks.sort((a, b) => {
        return new Date(b.dueDate) - new Date(a.dueDate);
      });
    }
    renderTasks(filteredTasks);
  }

  // Display Tasks
  function renderTasks(tasks) {
    const taskList = document.getElementById("taskList");
    taskList.innerHTML = "";

    if (tasks.length === 0) {
      taskList.textContent = "No tasks found.";
      return;
    }

    tasks.forEach((task) => {
      const item = document.createElement("div");
      item.className = "task-item";

      const title = document.createElement("h3");
      title.textContent = task.title;

      const description = document.createElement("p");
      description.textContent = task.description || "No description";

      const priority = document.createElement("p");
      priority.textContent = "Priority: " + task.priority;

      const dueDate = document.createElement("p");
      dueDate.textContent = "Due Date: " + (task.dueDate || "Not set");

      // Overdue Task Highlight
      const today = new Date();
      const todayDate = new Date(
        today.getFullYear(),
        today.getMonth(),
        today.getDate(),
      );

      if (
        task.dueDate &&
        new Date(task.dueDate + "T00:00:00") < todayDate &&
        task.status !== "COMPLETED"
      ) {
        const overdue = document.createElement("p");
        overdue.textContent = "OVERDUE";
        overdue.style.color = "red";
        overdue.style.fontWeight = "bold";

        item.appendChild(overdue);
      }

      // Status Dropdown
      const status = document.createElement("select");

      ["PENDING", "IN_PROGRESS", "COMPLETED"].forEach((value) => {
        const option = document.createElement("option");
        option.value = value;
        option.textContent = value.replace("_", " ");
        status.appendChild(option);
      });

      status.value = task.status;

      status.addEventListener("change", async function () {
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
          alert("Status update failed!");
        }
      });

      // Edit Button
      const editButton = document.createElement("button");
      editButton.textContent = "Edit";
      editButton.className = "primary-btn";
      editButton.style.marginTop = "12px";

      editButton.addEventListener("click", async function () {
        const newTitle = prompt("Enter task title:", task.title);
        if (newTitle === null || !newTitle.trim()) return;

        const newDescription = prompt(
          "Enter description:",
          task.description || "",
        );
        if (newDescription === null) return;

        const newPriority = prompt(
          "Enter priority (LOW, MEDIUM, HIGH):",
          task.priority,
        );
        if (newPriority === null) return;

        const priorityValue = newPriority.toUpperCase();

        if (!["LOW", "MEDIUM", "HIGH"].includes(priorityValue)) {
          alert("Invalid priority!");
          return;
        }

        const newDueDate = prompt(
          "Enter due date (YYYY-MM-DD):",
          task.dueDate || "",
        );
        if (newDueDate === null) return;

        const success = await updateTask(task.id, {
          title: newTitle.trim(),
          description: newDescription,
          priority: priorityValue,
          status: status.value,
          dueDate: newDueDate || null,
        });

        if (success) {
          alert("Task updated successfully!");
          await refreshTasks();
        } else {
          alert("Task update failed!");
        }
      });

      // Delete Button
      const deleteButton = document.createElement("button");
      deleteButton.textContent = "Delete";
      deleteButton.style.background = "#ef4444";
      deleteButton.style.color = "white";
      deleteButton.style.padding = "10px 20px";
      deleteButton.style.border = "none";
      deleteButton.style.borderRadius = "8px";
      deleteButton.style.marginLeft = "10px";
      deleteButton.style.cursor = "pointer";

      deleteButton.addEventListener("click", async function () {
        if (!confirm("Are you sure you want to delete this task?")) {
          return;
        }

        try {
          const response = await fetch("/api/tasks/" + task.id, {
            method: "DELETE",
            headers,
          });

          if (response.ok) {
            alert("Task deleted successfully!");
            await refreshTasks();
          } else {
            alert("Task deletion failed!");
          }
        } catch (error) {
          alert("Server connection failed!");
        }
      });

      item.append(
        title,
        description,
        priority,
        dueDate,
        document.createElement("br"),
        status,
        document.createElement("br"),
        editButton,
        deleteButton,
      );

      taskList.appendChild(item);
    });
  }

  // Search Event
  document
    .getElementById("searchInput")
    .addEventListener("input", applyFilters);

  // Status Filter Event
  document
    .getElementById("statusFilter")
    .addEventListener("change", applyFilters);

  // Priority Filter Event
  document
    .getElementById("priorityFilter")
    .addEventListener("change", applyFilters);

  // Sort Filter Event
  document
    .getElementById("sortFilter")
    .addEventListener("change", applyFilters);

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
      console.error(error);
      return false;
    }
  }

  // Refresh Tasks and Dashboard
  async function refreshTasks() {
    await loadTasks();
    await loadDashboard();
  }

  // Create Task
  const createTaskForm = document.getElementById("createTaskForm");

  createTaskForm.addEventListener("submit", async function (event) {
    event.preventDefault();

    const message = document.getElementById("taskMessage");

    const task = {
      title: document.getElementById("taskTitle").value,
      description: document.getElementById("taskDescription").value,
      priority: document.getElementById("taskPriority").value,
      dueDate: document.getElementById("taskDueDate").value,
      status: "PENDING",
    };

    try {
      const response = await fetch("/api/tasks", {
        method: "POST",
        headers,
        body: JSON.stringify(task),
      });

      if (response.ok) {
        message.style.color = "green";
        message.textContent = "Task created successfully!";

        createTaskForm.reset();
        await refreshTasks();
      } else {
        message.style.color = "red";
        message.textContent = "Task creation failed!";
      }
    } catch (error) {
      message.style.color = "red";
      message.textContent = "Server connection failed!";
    }
  });

  // AI Task Generator
  let generatedAiTask = null;

  const generateAiTaskBtn = document.getElementById("generateAiTaskBtn");
  const saveAiTaskBtn = document.getElementById("saveAiTaskBtn");

  generateAiTaskBtn.addEventListener("click", async function () {
    const prompt = document.getElementById("aiPrompt").value.trim();
    const message = document.getElementById("aiTaskMessage");
    const preview = document.getElementById("aiTaskPreview");

    if (!prompt) {
      message.style.color = "red";
      message.textContent = "Please enter your task description.";
      return;
    }

    generateAiTaskBtn.disabled = true;
    generateAiTaskBtn.textContent = "Generating...";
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

      document.getElementById("aiGeneratedTitle").textContent =
        generatedAiTask.title;

      document.getElementById("aiGeneratedDescription").textContent =
        generatedAiTask.description;

      document.getElementById("aiGeneratedPriority").textContent =
        generatedAiTask.priority;

      preview.style.display = "block";

      message.style.color = "green";
      message.textContent = "AI task generated successfully!";
    } catch (error) {
      message.style.color = "red";
      message.textContent = error.message;
    } finally {
      generateAiTaskBtn.disabled = false;
      generateAiTaskBtn.textContent = "✨ Generate Task with AI";
    }
  });

  // Save AI Generated Task
  saveAiTaskBtn.addEventListener("click", async function () {
    const message = document.getElementById("aiTaskMessage");

    if (!generatedAiTask) return;

    saveAiTaskBtn.disabled = true;
    saveAiTaskBtn.textContent = "Saving...";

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

      message.style.color = "green";
      message.textContent = "AI task saved successfully!";

      generatedAiTask = null;
      document.getElementById("aiTaskPreview").style.display = "none";
      document.getElementById("aiPrompt").value = "";

      await refreshTasks();
    } catch (error) {
      message.style.color = "red";
      message.textContent = error.message;
    } finally {
      saveAiTaskBtn.disabled = false;
      saveAiTaskBtn.textContent = "+ Add Task to My Tasks";
    }
  });

  loadProfile();
  loadDashboard();
  loadTasks();
});

// Logout
function logout() {
  localStorage.removeItem("token");
  window.location.href = "/login";
}
