// ===== login.js : logic for index.html =====
async function login() {
  const username = document.getElementById("username").value.trim();
  const password = document.getElementById("password").value;
  if (!username || !password) { showMsg("Enter username and password.", false); return; }

  const r = await api("POST", "/api/auth/login", { username, password });
  if (!r.data || !r.data.success) {
    showMsg(r.data ? r.data.message : "Cannot reach the server.", false);
    return;
  }

  // Remember who logged in, then open the right dashboard for their role.
  sessionStorage.setItem("user", JSON.stringify(r.data.user));
  const role = r.data.user.role;
  if (role === "STUDENT") {window.location.href = "student.html";}
  else if (role === "COD") {window.location.href = "cod.html";}
  else if (role === "LECTURER") {window.location.href = "lecturer.html";}
  else {window.location.href = "other.html";}
}

document.getElementById("loginBtn").addEventListener("click", login);
document.getElementById("password").addEventListener("keydown", e => { if (e.key === "Enter") login(); });
