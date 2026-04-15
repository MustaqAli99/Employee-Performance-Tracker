// 1. Immediate Security Check
const token = localStorage.getItem("jwt_token");

if (!token) {
    // If there is no token, kick them back to the login page immediately!
    alert("Unauthorized! Please log in first.");
    window.location.href = "index.html";
}

// 2. Decode the Token to get the user's email
// JWTs are made of 3 parts separated by dots. The middle part has the user data.
function parseJwt(token) {
    try {
        const base64Url = token.split('.')[1];
        const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/');
        const jsonPayload = decodeURIComponent(window.atob(base64).split('').map(function(c) {
            return '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2);
        }).join(''));
        return JSON.parse(jsonPayload);
    } catch (e) {
        return null;
    }
}

// Extract data and update the UI
const tokenData = parseJwt(token);
if (tokenData && tokenData.sub) {
    document.getElementById("userGreeting").innerText = "Welcome, " + tokenData.sub;
}

// 3. The Logout Function
document.getElementById("logoutBtn").addEventListener("click", function() {
    // Delete the token from the browser's memory
    localStorage.removeItem("jwt_token");
    
    // Redirect back to login
    window.location.href = "index.html";
}); 

// ... existing dashboard.js code above ...

// 4. Fetch and Display Tasks
async function loadTasks() {
    const taskListContainer = document.getElementById("taskList");
    
    try {
        // We use the token from localStorage to prove who we are!
        const response = await fetch("http://localhost:8080/tasks/my-tasks", {
            method: "GET",
            headers: {
                "Authorization": "Bearer " + localStorage.getItem("jwt_token"),
                "Content-Type": "application/json"
            }
        });

        if (response.ok) {
            const tasks = await response.json();
            
            // Clear the "Loading..." text
            taskListContainer.innerHTML = "";

            if (tasks.length === 0) {
                taskListContainer.innerHTML = "<p>No tasks found. You're all caught up!</p>";
                return;
            }

            // Loop through each task and create a visual card for it
            tasks.forEach(task => {
                const taskCard = document.createElement("div");
                taskCard.className = "task-card";
                
                // We format the deadline so it looks readable
                const deadlineDate = new Date(task.deadline).toLocaleString();

                // Build the HTML for the card
                // Update this block inside your loadTasks() function
                taskCard.innerHTML = `
                    <div class="task-details">
                        <h4>${task.title} <span class="badge ${task.priority.toLowerCase()}">${task.priority}</span></h4>
                        <p>${task.description}</p>
                        <small>Deadline: ${deadlineDate}</small>
                        <br>
                        <small><strong>Status: ${task.status}</strong></small>
                        
                        <div class="task-actions">
                            <button onclick="openLogModal(${task.taskId})" class="btn-secondary">Log Hours</button>
                            <button onclick="openStatusModal(${task.taskId}, '${task.status}')" class="btn-secondary">Change Status</button>
                        </div>
                    </div>
                `;
                
                taskListContainer.appendChild(taskCard);
            });
            
        } else {
            console.error("Failed to load tasks.");
            taskListContainer.innerHTML = "<p>Error loading tasks. Please try logging in again.</p>";
        }
    } catch (error) {
        console.error("Network error:", error);
        taskListContainer.innerHTML = "<p>Could not connect to the server.</p>";
    }
}

// 5. Run the function immediately when the dashboard loads
loadTasks();

// --- MODAL LOGIC ---

// Open the Daily Log Modal
function openLogModal(taskId) {
    document.getElementById("logTaskId").value = taskId;
    document.getElementById("logModal").style.display = "flex";
}

// Open the Status Modal
function openStatusModal(taskId, currentStatus) {
    document.getElementById("statusTaskId").value = taskId;
    document.getElementById("newStatus").value = currentStatus;
    document.getElementById("statusModal").style.display = "flex";
}

// Close any Modal
function closeModal(modalId) {
    document.getElementById(modalId).style.display = "none";
}

// --- API CALLS ---

// 1. Submit Daily Log
document.getElementById("logForm").addEventListener("submit", async function(e) {
    e.preventDefault();
    
    const payload = {
        taskId: document.getElementById("logTaskId").value,
        hoursWorked: document.getElementById("hoursWorked").value,
        workDescription: document.getElementById("workDescription").value
    };

    try {
        const response = await fetch("http://localhost:8080/logs/add", {
            method: "POST",
            headers: {
                "Authorization": "Bearer " + localStorage.getItem("jwt_token"),
                "Content-Type": "application/json"
            },
            body: JSON.stringify(payload)
        });

        if (response.ok) {
            alert("Hours logged successfully!");
            closeModal("logModal");
            document.getElementById("logForm").reset(); // Clear the form
        } else {
            const error = await response.text();
            alert("Failed to log hours: " + error);
        }
    } catch (error) {
        alert("Server error.");
    }
});

// 2. Update Status
document.getElementById("statusForm").addEventListener("submit", async function(e) {
    e.preventDefault();
    
    const payload = {
        taskId: document.getElementById("statusTaskId").value,
        newStatus: document.getElementById("newStatus").value
    };

    try {
        const response = await fetch("http://localhost:8080/tasks/update-status", {
            method: "PUT",
            headers: {
                "Authorization": "Bearer " + localStorage.getItem("jwt_token"),
                "Content-Type": "application/json"
            },
            body: JSON.stringify(payload)
        });

        if (response.ok) {
            alert("Status updated!");
            closeModal("statusModal");
            loadTasks(); // Automatically refresh the task list to show the new status!
        } else {
            const error = await response.text();
            alert("Failed to update status: " + error);
        }
    } catch (error) {
        alert("Server error.");
    }
});

// --- PERFORMANCE ANALYTICS ---

async function loadPerformanceScore() {
    try {
        const response = await fetch("http://localhost:8080/performance/my-score", {
            method: "GET",
            headers: {
                "Authorization": "Bearer " + localStorage.getItem("jwt_token"),
                "Cache-Control": "no-cache"
            }
        });

        if (response.ok) {
            const metric = await response.json();
            
            // Un-hide the scorecard now that we have data
            document.getElementById("scorecardSection").style.display = "block";
            
            // Inject the data from Spring Boot into the HTML
            document.getElementById("scorePercentage").innerText = metric.score + "%";
            document.getElementById("tasksCompleted").innerText = metric.tasksCompleted;
            document.getElementById("tasksPending").innerText = metric.tasksPending;
        }
    } catch (error) {
        console.error("Failed to load performance score:", error);
    }
}

// --- MANAGER VS EMPLOYEE ROUTING ---

async function initializeDashboardView() {
    try {
        // Attempt to fetch the Manager's data
        const response = await fetch("http://localhost:8080/performance/all", {
            method: "GET",
            headers: {
                "Authorization": "Bearer " + localStorage.getItem("jwt_token"),
                "Cache-Control": "no-cache"
            }
        });

        if (response.ok) {
            // SUCCESS! The user is a Manager.
            const allMetrics = await response.json();
            
            // 1. Hide the personal scorecard, show the manager table
            document.getElementById("scorecardSection").style.display = "none";
            document.getElementById("managerSection").style.display = "block";
            
            // 2. Populate the table
            const tbody = document.getElementById("teamPerformanceBody");
            tbody.innerHTML = ""; // Clear loading text
            
            if(allMetrics.length === 0) {
                tbody.innerHTML = "<tr><td colspan='5'>No employee data available yet.</td></tr>";
                return;
            }

            allMetrics.forEach(metric => {
                // Color code the score
                let scoreClass = metric.score >= 80 ? "score-high" : (metric.score < 50 ? "score-low" : "");
                
                const row = document.createElement("tr");
                row.innerHTML = `
                    <td>${metric.user.name}</td>
                    <td>${metric.user.role.roleName.replace('ROLE_', '')}</td>
                    <td>${metric.tasksCompleted}</td>
                    <td>${metric.tasksPending}</td>
                    <td class="${scoreClass}">${metric.score}%</td>
                `;
                tbody.appendChild(row);
            });

        } else {
            // FAILED! The user is an Employee. 
            // The backend blocked us, so we load the personal scorecard instead.
            loadPerformanceScore(); // Call your existing function
        }
    } catch (error) {
        console.error("Error routing dashboard view:", error);
    }
}

// Start the intelligence routing immediately
initializeDashboardView();