// ===== cod.js : logic for cod.html =====
// Backend endpoints used (CodController):
//   GET/POST/DELETE /api/cod/courses      GET /api/cod/students
//   GET /api/cod/lecturers                GET /api/cod/semesters

function notLoaded(r) {
  return "<p>" + esc(r.data && r.data.message || "Could not load data.") + "</p>";
}

async function loadCourses() {
  const r = await api("GET", "/api/cod/courses");
  if (r.status === 401) { window.location.href = "index.html"; return; }
  document.getElementById("coursesList").innerHTML = Array.isArray(r.data)
    ? buildTable(r.data, [
        ["Code", x => esc(x.courseCode)],
        ["Title", x => esc(x.courseTitle)],
        ["Credits", x => esc(x.creditHours)],
        ["Description", x => esc(x.description)],
        ["", x => `<button class="danger" onclick="deleteCourse(${x.courseId})">Delete</button>`]
      ])
    : notLoaded(r);
}

async function addCourse() {
  const course = {
    courseCode: document.getElementById("cCode").value.trim(),
    courseTitle: document.getElementById("cTitle").value.trim(),
    creditHours: parseInt(document.getElementById("cCredits").value, 10),
    description: document.getElementById("cDesc").value.trim()
  };
  if (!course.courseCode || !course.courseTitle || !(course.creditHours > 0)) {
    showMsg("Code, title and credit hours are required.", false); return;
  }
  const r = await api("POST", "/api/cod/courses", course);
  showMsg(r.data ? r.data.message : "Request failed.", r.data && r.data.success);
  if (r.data && r.data.success) {
    ["cCode", "cTitle", "cCredits", "cDesc"].forEach(id => document.getElementById(id).value = "");
    loadCourses();
  }
}

async function deleteCourse(id) {
  if (!confirm("Delete this course?")) return;
  const r = await api("DELETE", "/api/cod/courses/" + id);
  showMsg(r.data ? r.data.message : "Request failed.", r.data && r.data.success);
  if (r.data && r.data.success) loadCourses();
}

async function loadStudents() {
  const r = await api("GET", "/api/cod/students");
  document.getElementById("studentsList").innerHTML = Array.isArray(r.data)
    ? buildTable(r.data, [["ID", x => esc(x.studentId)], ["Name", x => esc(x.name)],
        ["Programme", x => esc(x.programme)], ["Year", x => esc(x.year)], ["Email", x => esc(x.email)]])
    : notLoaded(r);
}

async function loadLecturers() {
  const r = await api("GET", "/api/cod/lecturers");
  document.getElementById("lecturersList").innerHTML = Array.isArray(r.data)
    ? buildTable(r.data, [["ID", x => esc(x.lecturerId)], ["Name", x => esc(x.name)],
        ["Qualification", x => esc(x.qualification)], ["Department", x => esc(x.department)], ["Email", x => esc(x.email)]])
    : notLoaded(r);
}

async function loadSemesters() {
  const r = await api("GET", "/api/cod/semesters");
  document.getElementById("semestersList").innerHTML = Array.isArray(r.data)
    ? buildTable(r.data, [["Year", x => esc(x.academicYear)], ["Semester", x => esc(x.semesterName)],
        ["Start", x => fmtDate(x.startDate)], ["End", x => fmtDate(x.endDate)], ["Status", x => esc(x.semesterStatus)]])
    : notLoaded(r);
}

// Tab switching: show one section, load its data.
const loaders = { courses: loadCourses, students: loadStudents, lecturers: loadLecturers, semesters: loadSemesters };
document.querySelectorAll("#tabs button").forEach(btn => {
  btn.addEventListener("click", () => {
    const tab = btn.dataset.tab;
    document.querySelectorAll("#tabs button").forEach(b => b.classList.toggle("active", b === btn));
    Object.keys(loaders).forEach(t => document.getElementById("tab-" + t).style.display = (t === tab ? "block" : "none"));
    loaders[tab]();
  });
});

if (requireRole("COD")) loadCourses();
