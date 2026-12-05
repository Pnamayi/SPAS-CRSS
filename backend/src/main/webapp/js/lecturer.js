// ===== lecturer.js : logic for lecturer.html =====
// Backend endpoint used (ScheduleController):
//   GET /api/schedules/lecturer   -> the logged-in lecturer's teaching timetable
//
// Each schedule record contains:
//   scheduleId, assignmentId, venueId, dayOfWeek, startTime, endTime

const DAY_ORDER = ["MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY"];

function dayRank(day) {
  const i = DAY_ORDER.indexOf(String(day || "").toUpperCase());
  return i === -1 ? 99 : i;
}

// startTime/endTime may arrive as "09:00:00" or [9,0]; show HH:MM.
function fmtTime(v) {
  if (Array.isArray(v)) return v.map(n => String(n).padStart(2, "0")).join(":");
  return esc(String(v ?? "").slice(0, 5));
}

async function loadTimetable() {
  const r = await api("GET", "/api/schedules/lecturer");

  if (r.status === 401) { window.location.href = "index(2).html"; return; }

  const box = document.getElementById("timetable");

  // On success the backend returns an array; on failure it returns { success:false, message }
  if (!Array.isArray(r.data)) {
    box.innerHTML = "";
    showMsg((r.data && r.data.message) || "Could not load your timetable.", false);
    return;
  }

  // Sort by day of week, then start time
  const rows = r.data.slice().sort((a, b) =>
    dayRank(a.dayOfWeek) - dayRank(b.dayOfWeek) ||
    String(a.startTime).localeCompare(String(b.startTime)));

  box.innerHTML = buildTable(rows, [
    ["Day", x => esc(x.dayOfWeek)],
    ["Start", x => fmtTime(x.startTime)],
    ["End", x => fmtTime(x.endTime)],
    ["Assignment ID", x => esc(x.assignmentId)],
    ["Venue ID", x => esc(x.venueId)]
  ]);
}

if (requireRole("LECTURER")) loadTimetable();
