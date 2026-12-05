// ===== student.js : logic for student.html =====
// Backend endpoints used (StudentController):
//   GET    /api/student/courses
//   GET    /api/student/registrations
//   GET    /api/student/history
//   POST   /api/student/registrations        body: { "courseId": 1 }
//   DELETE /api/student/registrations/{id}

let courseMap = {}; // courseId -> course (to show names in the other tables)

async function load() {
  const c = await api("GET", "/api/student/courses");
  if (c.status === 401) { window.location.href = "index.html"; return; }
  const courses = Array.isArray(c.data) ? c.data : [];
  courses.forEach(x => courseMap[x.courseId] = x);

  document.getElementById("courses").innerHTML = Array.isArray(c.data)
    ? buildTable(courses, [
        ["Code", r => esc(r.courseCode)],
        ["Title", r => esc(r.courseTitle)],
        ["Credits", r => esc(r.creditHours)],
        ["Description", r => esc(r.description)],
        ["", r => `<button onclick="registerCourse(${r.courseId})">Register</button>`]
      ])
    : "<p>" + esc(c.data && c.data.message) + "</p>";

  await loadRegistrations();
  await loadHistory();
}

async function loadRegistrations() {
  const r = await api("GET", "/api/student/registrations");
  document.getElementById("registrations").innerHTML = Array.isArray(r.data)
    ? buildTable(r.data, [
        ["Course", x => esc(courseMap[x.courseId] ? courseMap[x.courseId].courseCode + " - " + courseMap[x.courseId].courseTitle : "Course " + x.courseId)],
        ["Date", x => fmtDate(x.registrationDate)],
        ["Status", x => esc(x.registrationStatus)],
        ["", x => `<button class="danger" onclick="withdraw(${x.registrationId})">Withdraw</button>`]
      ])
    : "<p>" + esc(r.data && r.data.message || "Could not load registrations.") + "</p>";
}

async function loadHistory() {
  const r = await api("GET", "/api/student/history");
  document.getElementById("history").innerHTML = Array.isArray(r.data)
    ? buildTable(r.data, [
        ["Course", x => esc(courseMap[x.courseId] ? courseMap[x.courseId].courseCode : "Course " + x.courseId)],
        ["Semester ID", x => esc(x.semesterId)],
        ["Result", x => x.passed ? "Passed" : "Not passed"]
      ])
    : "<p>" + esc(r.data && r.data.message || "Could not load history.") + "</p>";
}

async function registerCourse(courseId) {
  const r = await api("POST", "/api/student/registrations", { courseId });
  showMsg(r.data ? r.data.message : "Request failed.", r.data && r.data.success);
  if (r.data && r.data.success) loadRegistrations();
}

async function withdraw(registrationId) {
  if (!confirm("Withdraw from this course?")) return;
  const r = await api("DELETE", "/api/student/registrations/" + registrationId);
  showMsg(r.data ? r.data.message : "Request failed.", r.data && r.data.success);
  if (r.data && r.data.success) loadRegistrations();
}

if (requireRole("STUDENT")) load();
