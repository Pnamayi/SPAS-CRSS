// ===== api.js : shared helper functions used by all pages =====
// All requests go to the same server (http://localhost:8081), so no base URL is needed.

// Send a request to the backend and return { status, data }.
async function api(method, url, body) {
  const options = {
    method: method,
    headers: { "Content-Type": "application/json" },
    credentials: "same-origin" // sends the session cookie
  };
  if (body !== undefined) options.body = JSON.stringify(body);

  const res = await fetch(url, options);
  let data = null;
  try { data = await res.json(); } catch (e) { /* empty body */ }
  return { status: res.status, data: data };
}

// Show a green/red message in the element with id="msg".
function showMsg(text, ok) {
  const box = document.getElementById("msg");
  box.textContent = text;
  box.className = "msg " + (ok ? "ok" : "err");
}

// Escape text before putting it in HTML (prevents script injection).
function esc(value) {
  return String(value ?? "").replace(/[&<>"']/g, c =>
    ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
}

// Build an HTML table from an array of objects.
// columns = [ ["Heading", row => value], ... ]
function buildTable(rows, columns) {
  if (!Array.isArray(rows) || rows.length === 0) return "<p>No records found.</p>";
  let html = "<table><thead><tr>";
  columns.forEach(c => html += "<th>" + esc(c[0]) + "</th>");
  html += "</tr></thead><tbody>";
  rows.forEach(r => {
    html += "<tr>";
    columns.forEach(c => html += "<td>" + c[1](r) + "</td>");
    html += "</tr>";
  });
  return html + "</tbody></table>";
}

// Dates: LocalDate may arrive as "2026-01-05", [2026,1,5] or a timestamp number.
function fmtDate(v) {
  if (v === null || v === undefined) return "";
  if (Array.isArray(v)) return v.join("-");
  if (typeof v === "number") return new Date(v).toISOString().slice(0, 10);
  return esc(v);
}

// Make sure the user is logged in with the right role, else go to login page.
// Returns the user object or null.
function getUser() {
  const raw = sessionStorage.getItem("user");
  return raw ? JSON.parse(raw) : null;
}
function requireRole(role) {
  const user = getUser();
  if (!user || user.role !== role) { window.location.href = "index.html"; return null; }
  document.getElementById("who").textContent = user.username + " (" + user.role + ")";
  return user;
}

async function logout() {
  await api("POST", "/api/auth/logout");
  sessionStorage.removeItem("user");
  window.location.href = "index.html";
}
