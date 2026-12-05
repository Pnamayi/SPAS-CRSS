<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>SPAS - Course Registration System</title>

    <style>
        body {
            font-family: Arial, sans-serif;
            background: #f4f6f9;
            margin: 0;
            color: #333;
        }

        header {
            background: #17365d;
            color: white;
            padding: 20px;
            text-align: center;
        }

        .container {
            max-width: 950px;
            margin: 30px auto;
            padding: 20px;
        }

        .card {
            background: white;
            padding: 25px;
            margin-bottom: 20px;
            border-radius: 8px;
            box-shadow: 0 2px 8px #ddd;
        }

        input, select, button {
            padding: 11px;
            margin: 7px 0;
            width: 100%;
            box-sizing: border-box;
        }

        button {
            background: #17365d;
            color: white;
            border: none;
            cursor: pointer;
            border-radius: 4px;
        }

        button:hover {
            background: #24558d;
        }

        .logout {
            background: #b52b27;
            width: auto;
            padding: 10px 20px;
        }

        table {
            width: 100%;
            border-collapse: collapse;
            margin-top: 15px;
        }

        th, td {
            padding: 12px;
            border: 1px solid #ddd;
            text-align: left;
        }

        th {
            background: #17365d;
            color: white;
        }

        .hidden {
            display: none;
        }

        .message {
            margin-top: 12px;
            font-weight: bold;
        }

        .actions button {
            margin: 3px;
            width: auto;
        }
    </style>
</head>

<body>

<header>
    <h1>SPAS</h1>
    <p>Student Registration and Scheduling System</p>
</header>

<div class="container">

    <!-- LOGIN -->
    <section id="loginSection" class="card">
        <h2>System Login</h2>

        <form id="loginForm">
            <label>Username</label>
            <input type="text" id="username" required>

            <label>Password</label>
            <input type="password" id="password" required>

            <button type="submit">Login</button>
        </form>

        <p id="loginMessage" class="message"></p>
    </section>

    <!-- DASHBOARD -->
    <section id="dashboardSection" class="hidden">

        <div class="card">
            <h2 id="welcomeMessage">Welcome</h2>
            <p id="roleMessage"></p>
            <button class="logout" onclick="logout()">Logout</button>
        </div>

        <!-- COD DASHBOARD -->
        <div id="codDashboard" class="hidden">
<!-- STUDENT MANAGEMENT -->
<div class="card">
    <h2>Student Management</h2>

    <form id="studentForm">
        <label>Student ID</label>
        <input type="text" id="studentId" required>

        <label>Full Name</label>
        <input type="text" id="studentName" required>

        <label>Programme</label>
        <input type="text" id="studentProgramme" required>

        <label>Year of Study</label>
        <input type="number" id="studentYear" min="1" required>

        <label>Email</label>
        <input type="email" id="studentEmail" required>

        <button type="submit">Save Student</button>
        <button type="button" onclick="resetStudentForm()">Clear Form</button>
    </form>

    <p id="studentMessage" class="message"></p>

    <h3>Registered Students</h3>
    <button type="button" onclick="loadStudents()">Refresh Students</button>
    <div id="studentTable"></div>
</div>
<!-- LECTURER MANAGEMENT -->
<div class="card">
    <h2>Lecturer Management</h2>

    <form id="lecturerForm">
        <label>Lecturer ID</label>
        <input type="text" id="lecturerId" required>

        <label>Full Name</label>
        <input type="text" id="lecturerName" required>

        <label>Qualification</label>
        <input type="text" id="lecturerQualification" required>

        <label>Email</label>
        <input type="email" id="lecturerEmail" required>

        <label>Department</label>
        <input type="text" id="lecturerDepartment" required>

        <button type="submit">Save Lecturer</button>
        <button type="button" onclick="resetLecturerForm()">Clear Form</button>
    </form>

    <p id="lecturerMessage" class="message"></p>

    <h3>Registered Lecturers</h3>
    <button type="button" onclick="loadLecturers()">Refresh Lecturers</button>

    <div id="lecturerTable"></div>
</div>
<!-- COURSE MANAGEMENT -->
<div class="card">
    <h2>Course Management</h2>

    <form id="courseForm">

        <input type="hidden" id="courseId">

        <label>Course Title</label>
        <input type="text" id="courseTitle" required>

        <label>Course Code</label>
        <input type="text" id="courseCode" required>

        <label>Credit Hours</label>
        <input type="number" id="creditHours" min="1" required>

        <label>Description</label>
        <textarea id="courseDescription" required></textarea>

        <button type="submit">Save Course</button>
        <button type="button" onclick="resetCourseForm()">Clear Form</button>

    </form>

    <p id="courseMessage" class="message"></p>

    <h3>Available Courses</h3>
    <button type="button" onclick="loadCourses()">Refresh Courses</button>

    <div id="courseTable"></div>
</div>
            <div class="card">
                <h2>Manage Schedules</h2>

                <form id="scheduleForm">

                    <input type="hidden" id="scheduleId">

                    <label>Course Assignment ID</label>
                    <input type="number" id="assignmentId" min="1" required>

                    <label>Venue ID</label>
                    <input type="number" id="venueId" min="1" required>

                    <label>Day</label>
                    <select id="dayOfWeek" required>
                        <option value="">Select day</option>
                        <option>Monday</option>
                        <option>Tuesday</option>
                        <option>Wednesday</option>
                        <option>Thursday</option>
                        <option>Friday</option>
                        <option>Saturday</option>
                    </select>

                    <label>Start Time</label>
                    <input type="time" id="startTime" required>

                    <label>End Time</label>
                    <input type="time" id="endTime" required>

                    <button type="submit" id="saveButton">
                        Create Schedule
                    </button>

                    <button type="button" onclick="resetForm()">
                        Clear Form
                    </button>

                </form>

                <p id="scheduleMessage" class="message"></p>
            </div>

            <div class="card">
                <h2>All Schedules</h2>
                <button onclick="loadSchedules()">Refresh Schedules</button>
                <div id="scheduleTable"></div>
            </div>

        </div>

        <!-- STUDENT DASHBOARD -->
        <div id="studentDashboard" class="hidden card">
            <h2>My Timetable</h2>
            <button onclick="loadStudentTimetable()">View My Timetable</button>
            <div id="studentTable"></div>
        </div>

        <!-- LECTURER DASHBOARD -->
        <div id="lecturerDashboard" class="hidden card">
            <h2>My Teaching Timetable</h2>
            <button onclick="loadLecturerTimetable()">View Teaching Timetable</button>
            <div id="lecturerTable"></div>
        </div>

    </section>

</div>

<script>

    const api = "/api";

    function showMessage(elementId, message) {
        document.getElementById(elementId).textContent = message;
    }

    function escapeHTML(value) {
        return String(value ?? "").replace(/[&<>"']/g, character => ({
            "&": "&amp;",
            "<": "&lt;",
            ">": "&gt;",
            '"': "&quot;",
            "'": "&#39;"
        })[character]);
    }

    async function request(url, options = {}) {
        const response = await fetch(url, {
            credentials: "same-origin",
            ...options,
            headers: {
                "Content-Type": "application/json",
                ...(options.headers || {})
            }
        });

        const text = await response.text();

        let data;

        try {
            data = text ? JSON.parse(text) : null;
        } catch {
            throw new Error("The server returned an invalid response.");
        }

        if (!response.ok) {
            throw new Error(data?.message || "Request failed.");
        }

        return data;
    }

    // LOGIN
    document.getElementById("loginForm").addEventListener("submit", async function(event) {
        event.preventDefault();

        try {
            const result = await request(api + "/auth/login", {
                method: "POST",
                body: JSON.stringify({
                    username: document.getElementById("username").value,
                    password: document.getElementById("password").value
                })
            });

            if (!result.success) {
                throw new Error(result.message);
            }

            openDashboard(result.user);

        } catch (error) {
            showMessage("loginMessage", error.message);
        }
    });

    // DISPLAY ROLE-BASED DASHBOARD
    function openDashboard(user) {

        document.getElementById("loginSection").classList.add("hidden");
        document.getElementById("dashboardSection").classList.remove("hidden");

        document.getElementById("welcomeMessage").textContent =
            "Welcome, " + user.username;

        const role = String(user.role).toUpperCase();

        document.getElementById("roleMessage").textContent =
            "Role: " + user.role;

        document.getElementById("codDashboard").classList.add("hidden");
        document.getElementById("studentDashboard").classList.add("hidden");
        document.getElementById("lecturerDashboard").classList.add("hidden");

        if (role.includes("COD")) {
    document.getElementById("codDashboard").classList.remove("hidden");
    loadSchedules();
    loadStudents();
    loadLecturers();
    loadCourses();

        } else if (role.includes("STUDENT")) {
            document.getElementById("studentDashboard").classList.remove("hidden");
            loadStudentTimetable();

        } else if (role.includes("LECTURER")) {
            document.getElementById("lecturerDashboard").classList.remove("hidden");
            loadLecturerTimetable();

        } else {
            document.getElementById("roleMessage").textContent =
                "Your account does not have a scheduling dashboard.";
        }
    }

    // CREATE OR UPDATE SCHEDULE
    document.getElementById("scheduleForm").addEventListener("submit", async function(event) {
        event.preventDefault();

        const id = document.getElementById("scheduleId").value;

        const schedule = {
            scheduleId: id ? Number(id) : 0,
            assignmentId: Number(document.getElementById("assignmentId").value),
            venueId: Number(document.getElementById("venueId").value),
            dayOfWeek: document.getElementById("dayOfWeek").value,
            startTime: document.getElementById("startTime").value,
            endTime: document.getElementById("endTime").value
        };

        try {
            const result = await request(
                api + "/schedules/",
                {
                    method: id ? "PUT" : "POST",
                    body: JSON.stringify(schedule)
                }
            );

            showMessage("scheduleMessage", result.message);

            resetForm();
            loadSchedules();

        } catch (error) {
            showMessage("scheduleMessage", error.message);
        }
    });

    // LOAD ALL SCHEDULES FOR COD
    async function loadSchedules() {
        try {
            const schedules = await request(api + "/schedules/");

            displaySchedules(schedules, "scheduleTable", true);

        } catch (error) {
            document.getElementById("scheduleTable").textContent =
                error.message;
        }
    }

    // LOAD STUDENT TIMETABLE
    async function loadStudentTimetable() {
        try {
            const schedules = await request(api + "/schedules/student");

            displaySchedules(schedules, "studentTable", false);

        } catch (error) {
            document.getElementById("studentTable").textContent =
                error.message;
        }
    }

    // LOAD LECTURER TIMETABLE
    async function loadLecturerTimetable() {
        try {
            const schedules = await request(api + "/schedules/lecturer");

            displaySchedules(schedules, "lecturerTable", false);

        } catch (error) {
            document.getElementById("lecturerTable").textContent =
                error.message;
        }
    }

    // DISPLAY TIMETABLE
    function displaySchedules(schedules, elementId, allowActions) {

        const container = document.getElementById(elementId);

        if (!Array.isArray(schedules) || schedules.length === 0) {
            container.textContent = "No schedules found.";
            return;
        }

        let html = `
            <table>
                <tr>
                    <th>Schedule ID</th>
                    <th>Assignment ID</th>
                    <th>Venue ID</th>
                    <th>Day</th>
                    <th>Start</th>
                    <th>End</th>
                    ${allowActions ? "<th>Actions</th>" : ""}
                </tr>
        `;

        schedules.forEach(schedule => {
            html += `
                <tr>
                    <td>${escapeHTML(schedule.scheduleId)}</td>
                    <td>${escapeHTML(schedule.assignmentId)}</td>
                    <td>${escapeHTML(schedule.venueId)}</td>
                    <td>${escapeHTML(schedule.dayOfWeek)}</td>
                    <td>${escapeHTML(schedule.startTime)}</td>
                    <td>${escapeHTML(schedule.endTime)}</td>
                    ${allowActions ? `
                        <td class="actions">
                            <button onclick="editSchedule(${Number(schedule.scheduleId)})">
                                Edit
                            </button>
                            <button onclick="deleteSchedule(${Number(schedule.scheduleId)})">
                                Delete
                            </button>
                        </td>
                    ` : ""}
                </tr>
            `;
        });

        html += "</table>";

        container.innerHTML = html;
    }

    // EDIT SCHEDULE
    async function editSchedule(id) {
        try {
            const schedule = await request(api + "/schedules/" + id);

            document.getElementById("scheduleId").value = schedule.scheduleId;
            document.getElementById("assignmentId").value = schedule.assignmentId;
            document.getElementById("venueId").value = schedule.venueId;
            document.getElementById("dayOfWeek").value = schedule.dayOfWeek;
            document.getElementById("startTime").value =
                String(schedule.startTime).substring(0, 5);
            document.getElementById("endTime").value =
                String(schedule.endTime).substring(0, 5);

            document.getElementById("saveButton").textContent =
                "Update Schedule";

            window.scrollTo(0, 0);

        } catch (error) {
            showMessage("scheduleMessage", error.message);
        }
    }

    // DELETE SCHEDULE
    async function deleteSchedule(id) {

        if (!confirm("Are you sure you want to delete this schedule?")) {
            return;
        }

        try {
            const result = await request(api + "/schedules/" + id, {
                method: "DELETE"
            });

            showMessage("scheduleMessage", result.message);
            loadSchedules();

        } catch (error) {
            showMessage("scheduleMessage", error.message);
        }
    }

    // RESET FORM
    function resetForm() {
        document.getElementById("scheduleForm").reset();
        document.getElementById("scheduleId").value = "";
        document.getElementById("saveButton").textContent =
            "Create Schedule";
    }
// STUDENT MANAGEMENT

// LOAD ALL STUDENTS
async function loadStudents() {
    try {
        const students = await request(api + "/students/");

        let html = `
            <table>
                <tr>
                    <th>Student ID</th>
                    <th>Name</th>
                    <th>Programme</th>
                    <th>Year</th>
                    <th>Email</th>
                    <th>Actions</th>
                </tr>
        `;

        students.forEach(student => {
            html += `
                <tr>
                    <td>${escapeHTML(student.studentId)}</td>
                    <td>${escapeHTML(student.name)}</td>
                    <td>${escapeHTML(student.programme)}</td>
                    <td>${escapeHTML(student.year)}</td>
                    <td>${escapeHTML(student.email)}</td>
                    <td>
                        <button onclick="editStudent('${student.studentId}')">
                            Edit
                        </button>
                        <button onclick="deleteStudent('${student.studentId}')">
                            Delete
                        </button>
                    </td>
                </tr>
            `;
        });

        html += "</table>";

        document.getElementById("studentTable").innerHTML = html;

    } catch (error) {
        showMessage("studentMessage", error.message);
    }
}

// REGISTER OR UPDATE STUDENT
document.getElementById("studentForm").addEventListener("submit", async function(event) {
    event.preventDefault();

    const student = {
        studentId: document.getElementById("studentId").value,
        name: document.getElementById("studentName").value,
        programme: document.getElementById("studentProgramme").value,
        year: Number(document.getElementById("studentYear").value),
        email: document.getElementById("studentEmail").value
    };

    try {
        const result = await request(
            api + "/students/" +
            (document.getElementById("studentForm").dataset.editing === "true"
                ? encodeURIComponent(student.studentId)
                : ""),
            {
                method: document.getElementById("studentForm").dataset.editing === "true"
                    ? "PUT"
                    : "POST",
                body: JSON.stringify(student)
            }
        );

        showMessage("studentMessage", result.message);

        resetStudentForm();
        loadStudents();

    } catch (error) {
        showMessage("studentMessage", error.message);
    }
});

// EDIT STUDENT
async function editStudent(id) {
    try {
        const student = await request(
            api + "/students/" + encodeURIComponent(id)
        );

        document.getElementById("studentId").value = student.studentId;
        document.getElementById("studentName").value = student.name;
        document.getElementById("studentProgramme").value = student.programme;
        document.getElementById("studentYear").value = student.year;
        document.getElementById("studentEmail").value = student.email;

        document.getElementById("studentId").readOnly = true;
        document.getElementById("studentForm").dataset.editing = "true";

        window.scrollTo(0, 0);

    } catch (error) {
        showMessage("studentMessage", error.message);
    }
}

// DELETE STUDENT
async function deleteStudent(id) {
    if (!confirm("Are you sure you want to delete this student?")) {
        return;
    }

    try {
        const result = await request(
            api + "/students/" + encodeURIComponent(id),
            { method: "DELETE" }
        );

        showMessage("studentMessage", result.message);
        loadStudents();

    } catch (error) {
        showMessage("studentMessage", error.message);
    }
}

// RESET STUDENT FORM
function resetStudentForm() {
    document.getElementById("studentForm").reset();
    document.getElementById("studentId").readOnly = false;
    delete document.getElementById("studentForm").dataset.editing;
}
// LECTURER MANAGEMENT

// LOAD ALL LECTURERS
async function loadLecturers() {
    try {
        const lecturers = await request(api + "/lecturers/");

        let html = `
            <table>
                <tr>
                    <th>Lecturer ID</th>
                    <th>Name</th>
                    <th>Qualification</th>
                    <th>Email</th>
                    <th>Department</th>
                    <th>Actions</th>
                </tr>
        `;

        lecturers.forEach(lecturer => {
            html += `
                <tr>
                    <td>${escapeHTML(lecturer.lecturerId)}</td>
                    <td>${escapeHTML(lecturer.name)}</td>
                    <td>${escapeHTML(lecturer.qualification)}</td>
                    <td>${escapeHTML(lecturer.email)}</td>
                    <td>${escapeHTML(lecturer.department)}</td>
                    <td>
                        <button onclick="editLecturer(${JSON.stringify(lecturer.lecturerId)})">
                            Edit
                        </button>
                        <button onclick="deleteLecturer(${JSON.stringify(lecturer.lecturerId)})">
                            Delete
                        </button>
                    </td>
                </tr>
            `;
        });

        html += "</table>";

        document.getElementById("lecturerTable").innerHTML = html;

    } catch (error) {
        showMessage("lecturerMessage", error.message);
    }
}

// REGISTER OR UPDATE LECTURER
document.getElementById("lecturerForm").addEventListener("submit", async function(event) {
    event.preventDefault();

    const lecturer = {
        lecturerId: document.getElementById("lecturerId").value,
        name: document.getElementById("lecturerName").value,
        qualification: document.getElementById("lecturerQualification").value,
        email: document.getElementById("lecturerEmail").value,
        department: document.getElementById("lecturerDepartment").value
    };

    const editing = this.dataset.editing === "true";

    try {
        const result = await request(
            api + "/lecturers/" +
            (editing ? encodeURIComponent(lecturer.lecturerId) : ""),
            {
                method: editing ? "PUT" : "POST",
                body: JSON.stringify(lecturer)
            }
        );

        showMessage("lecturerMessage", result.message);

        resetLecturerForm();
        loadLecturers();

    } catch (error) {
        showMessage("lecturerMessage", error.message);
    }
});

// EDIT LECTURER
async function editLecturer(id) {
    try {
        const lecturer = await request(
            api + "/lecturers/" + encodeURIComponent(id)
        );

        document.getElementById("lecturerId").value = lecturer.lecturerId;
        document.getElementById("lecturerName").value = lecturer.name;
        document.getElementById("lecturerQualification").value = lecturer.qualification;
        document.getElementById("lecturerEmail").value = lecturer.email;
        document.getElementById("lecturerDepartment").value = lecturer.department;

        document.getElementById("lecturerId").readOnly = true;
        document.getElementById("lecturerForm").dataset.editing = "true";

        window.scrollTo(0, 0);

    } catch (error) {
        showMessage("lecturerMessage", error.message);
    }
}

// DELETE LECTURER
async function deleteLecturer(id) {
    if (!confirm("Are you sure you want to delete this lecturer?")) {
        return;
    }

    try {
        const result = await request(
            api + "/lecturers/" + encodeURIComponent(id),
            { method: "DELETE" }
        );

        showMessage("lecturerMessage", result.message);
        loadLecturers();

    } catch (error) {
        showMessage("lecturerMessage", error.message);
    }
}

// RESET LECTURER FORM
function resetLecturerForm() {
    document.getElementById("lecturerForm").reset();
    document.getElementById("lecturerId").readOnly = false;
    delete document.getElementById("lecturerForm").dataset.editing;
}
// COURSE MANAGEMENT

// LOAD ALL COURSES
async function loadCourses() {
    try {
        const courses = await request(api + "/courses/");

        let html = `
            <table>
                <tr>
                    <th>ID</th>
                    <th>Course Title</th>
                    <th>Course Code</th>
                    <th>Credit Hours</th>
                    <th>Description</th>
                    <th>Actions</th>
                </tr>
        `;

        courses.forEach(course => {
            html += `
                <tr>
                    <td>${escapeHTML(course.courseId)}</td>
                    <td>${escapeHTML(course.courseTitle)}</td>
                    <td>${escapeHTML(course.courseCode)}</td>
                    <td>${escapeHTML(course.creditHours)}</td>
                    <td>${escapeHTML(course.description)}</td>
                    <td>
                        <button onclick="editCourse(${Number(course.courseId)})">Edit</button>
                        <button onclick="deleteCourse(${Number(course.courseId)})">Delete</button>
                    </td>
                </tr>
            `;
        });

        html += "</table>";
        document.getElementById("courseTable").innerHTML = html;

    } catch (error) {
        showMessage("courseMessage", error.message);
    }
}

// ADD OR UPDATE COURSE
document.getElementById("courseForm").addEventListener("submit", async function(event) {
    event.preventDefault();

    const courseId = document.getElementById("courseId").value;

    const course = {
        courseId: courseId ? Number(courseId) : 0,
        courseTitle: document.getElementById("courseTitle").value,
        courseCode: document.getElementById("courseCode").value,
        creditHours: Number(document.getElementById("creditHours").value),
        description: document.getElementById("courseDescription").value
    };

    const editing = Boolean(courseId);

    try {
        const result = await request(
            api + "/courses/" + (editing ? courseId : ""),
            {
                method: editing ? "PUT" : "POST",
                body: JSON.stringify(course)
            }
        );

        const message = editing
            ? result.message
            : `Course added successfully. Course ID: ${result.courseId}`;

        showMessage("courseMessage", message);
        resetCourseForm();
        loadCourses();

    } catch (error) {
        showMessage("courseMessage", error.message);
    }
});

// EDIT COURSE
async function editCourse(id) {
    try {
        const course = await request(api + "/courses/" + id);

        document.getElementById("courseId").value = course.courseId;
        document.getElementById("courseTitle").value = course.courseTitle;
        document.getElementById("courseCode").value = course.courseCode;
        document.getElementById("creditHours").value = course.creditHours;
        document.getElementById("courseDescription").value = course.description;

        window.scrollTo(0, 0);

    } catch (error) {
        showMessage("courseMessage", error.message);
    }
}

// DELETE COURSE
async function deleteCourse(id) {
    if (!confirm("Are you sure you want to delete this course?")) {
        return;
    }

    try {
        const result = await request(api + "/courses/" + id, {
            method: "DELETE"
        });

        showMessage("courseMessage", result.message);
        loadCourses();

    } catch (error) {
        showMessage("courseMessage", error.message);
    }
}

// RESET COURSE FORM
function resetCourseForm() {
    document.getElementById("courseForm").reset();
    document.getElementById("courseId").value = "";
}

    // LOGOUT

    async function logout() {
        try {
            await request(api + "/auth/logout", {
                method: "POST",
                body: JSON.stringify({})
            });

            location.reload();

        } catch (error) {
            alert(error.message);
        }
    }

</script>

</body>
</html>
