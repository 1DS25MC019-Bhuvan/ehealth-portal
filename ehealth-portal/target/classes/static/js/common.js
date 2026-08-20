/**
 * common.js
 * Shared helper functions used by every page.
 *
 * Since this project does NOT use Spring Security or JWT (by design - see
 * README), we keep the logged-in user's info in the browser's localStorage
 * after a successful login. Each page reads it back to know who is using
 * the app and which patientId/doctorId to send with API calls.
 */

const API_BASE = "/api";

function saveSession(authResponse) {
    localStorage.setItem("ehealth_user", JSON.stringify(authResponse));
}

function getSession() {
    const raw = localStorage.getItem("ehealth_user");
    return raw ? JSON.parse(raw) : null;
}

function clearSession() {
    localStorage.removeItem("ehealth_user");
}

function logout() {
    clearSession();
    window.location.href = "login.html";
}

// Redirects to login.html if nobody is logged in, or if the wrong role is logged in.
function requireRole(expectedRole) {
    const session = getSession();
    if (!session || session.role !== expectedRole) {
        window.location.href = "login.html";
        return null;
    }
    return session;
}

// Generic fetch wrapper: adds JSON headers, parses JSON, throws readable errors.
async function apiCall(path, method = "GET", body = null) {
    const options = {
        method,
        headers: { "Content-Type": "application/json" }
    };
    if (body !== null) {
        options.body = JSON.stringify(body);
    }

    const response = await fetch(API_BASE + path, options);
    const contentType = response.headers.get("content-type") || "";
    const data = contentType.includes("application/json") ? await response.json() : null;

    if (!response.ok) {
        const message = (data && data.error) ? data.error : "Request failed (" + response.status + ")";
        throw new Error(message);
    }
    return data;
}

// Small Bootstrap alert shown top-right of the screen.
function showAlert(message, type = "danger") {
    let box = document.getElementById("alertBox");
    if (!box) {
        box = document.createElement("div");
        box.id = "alertBox";
        document.body.appendChild(box);
    }
    box.innerHTML =
        '<div class="alert alert-' + type + ' alert-dismissible fade show shadow" role="alert">' +
        message +
        '<button type="button" class="btn-close" data-bs-dismiss="alert"></button>' +
        '</div>';
}

function statusBadgeClass(status) {
    return "status-" + status;
}

function formatDate(isoDate) {
    if (!isoDate) return "";
    const d = new Date(isoDate);
    return d.toLocaleDateString("en-IN", { day: "2-digit", month: "short", year: "numeric" });
}
