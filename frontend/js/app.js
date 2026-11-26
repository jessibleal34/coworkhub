
// ==========================================
// COWORKHUB - FRONTEND
// HTML + CSS + JAVASCRIPT + SPRING BOOT API
// ==========================================

const API_URL = "http://localhost:8080/api";

let token = localStorage.getItem("coworkhub_token");
let currentUser = null;
let locations = [];
let rooms = [];
let members = [];
let bookings = [];

// Elementos principales
const loginScreen = document.getElementById("loginScreen");
const appScreen = document.getElementById("appScreen");
const loginForm = document.getElementById("loginForm");
const loginError = document.getElementById("loginError");

// ==========================================
// UTILIDADES
// ==========================================

function showToast(message, isError = false) {
  const toast = document.getElementById("toast");
  toast.textContent = message;
  toast.className = `toast show${isError ? " error" : ""}`;

  setTimeout(() => {
    toast.className = "toast";
  }, 3500);
}

function getList(data) {
  if (Array.isArray(data)) return data;
  if (Array.isArray(data?.content)) return data.content;
  if (Array.isArray(data?.data)) return data.data;
  return [];
}

function money(value) {
  return new Intl.NumberFormat("es-CO", {
    style: "currency",
    currency: "COP",
    maximumFractionDigits: 0
  }).format(Number(value || 0));
}

function formatDate(value) {
  if (!value) return "—";
  return new Date(value).toLocaleString("es-CO", {
    dateStyle: "medium",
    timeStyle: "short"
  });
}

function escapeHTML(value) {
  return String(value ?? "").replace(/[&<>"']/g, character => ({
    "&": "&amp;",
    "<": "&lt;",
    ">": "&gt;",
    '"': "&quot;",
    "'": "&#039;"
  })[character]);
}

function isAdmin() {
  return currentUser?.role === "ADMIN";
}

function isStaff() {
  return ["ADMIN", "RECEPTIONIST"].includes(currentUser?.role);
}

function showLogin() {
  loginScreen.classList.remove("hidden");
  appScreen.classList.add("hidden");
}

function showApplication() {
  loginScreen.classList.add("hidden");
  appScreen.classList.remove("hidden");
}

// ==========================================
// CONEXIÓN CON EL BACKEND
// ==========================================

async function apiRequest(endpoint, options = {}) {
  const headers = {
    "Content-Type": "application/json",
    ...(options.headers || {})
  };

  if (token) {
    headers.Authorization = `Bearer ${token}`;
  }

  const response = await fetch(`${API_URL}${endpoint}`, {
    ...options,
    headers
  });

  const text = await response.text();
  let data = null;

  if (text) {
    try {
      data = JSON.parse(text);
    } catch {
      data = text;
    }
  }

  if (response.status === 401) {
    logout();
    throw new Error("Tu sesión ha expirado. Inicia sesión nuevamente.");
  }

  if (!response.ok) {
    const message =
      typeof data === "string"
        ? data
        : data?.message || data?.error || data?.mensaje ||
          `Error ${response.status}`;

    throw new Error(message);
  }

  return data;
}

// ==========================================
// AUTENTICACIÓN
// ==========================================

async function login(username, password) {
  const response = await fetch(`${API_URL}/auth/login`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ username, password })
  });

  const data = await response.json();

  if (!response.ok) {
    throw new Error(
      data?.message || data?.error || "Usuario o contraseña incorrectos."
    );
  }

  // Reconocer nombres habituales de token JWT
  const jwt =
    data?.token ||
    data?.accessToken ||
    data?.access_token ||
    data?.jwt ||
    data?.bearerToken;

  if (!jwt) {
    throw new Error(
      "El login respondió, pero no encontramos el token JWT en la respuesta."
    );
  }

  token = jwt;
  localStorage.setItem("coworkhub_token", token);

  await loadProfile();
}

async function loadProfile() {
  currentUser = await apiRequest("/auth/perfil");

  document.getElementById("sidebarUsername").textContent =
    currentUser.username;

  document.getElementById("topbarUsername").textContent =
    currentUser.username;

  document.getElementById("sidebarRole").textContent =
    currentUser.role;

  document.getElementById("sidebarAvatar").textContent =
    currentUser.username.charAt(0).toUpperCase();

  document.getElementById("membersNav").classList.toggle(
    "hidden",
    !isStaff()
  );
}

function logout() {
  token = null;
  currentUser = null;
  localStorage.removeItem("coworkhub_token");
  showLogin();
}

// ==========================================
// INICIO DE SESIÓN
// ==========================================

loginForm.addEventListener("submit", async event => {
  event.preventDefault();

  const username = document.getElementById("username").value.trim();
  const password = document.getElementById("password").value;
  const button = document.getElementById("loginButton");

  loginError.textContent = "";
  button.disabled = true;
  button.textContent = "Ingresando...";

  try {
    await login(username, password);
    showApplication();
    await initializeApp();
    showToast("¡Bienvenido a CoWorkHub!");
  } catch (error) {
    loginError.textContent = error.message;
    token = null;
    currentUser = null;
    localStorage.removeItem("coworkhub_token");
  } finally {
    button.disabled = false;
    button.innerHTML = 'Ingresar <span>→</span>';
  }
});

document.getElementById("togglePassword").addEventListener("click", () => {
  const password = document.getElementById("password");
  const button = document.getElementById("togglePassword");

  password.type = password.type === "password" ? "text" : "password";
  button.textContent = password.type === "password" ? "Ver" : "Ocultar";
});

document.getElementById("logoutButton").addEventListener("click", logout);

// ==========================================
// CARGA INICIAL
// ==========================================

async function initializeApp() {
  await loadLocations();
  await loadRooms();
  await loadBookings();

  if (isStaff()) {
    await loadMembers();
  }

  updateDashboard();
  renderFeaturedRooms();
  renderLocations();
  renderRooms();
  renderBookings();
}

// ==========================================
// SEDES
// ==========================================

async function loadLocations() {
  try {
    const response = await apiRequest("/locations");
    locations = getList(response);
  } catch (error) {
    showToast(`No se pudieron cargar las sedes: ${error.message}`, true);
    locations = [];
  }
}

function renderLocations() {
  const container = document.getElementById("locationsList");

  if (!locations.length) {
    container.innerHTML = '<div class="empty-state">No hay sedes disponibles.</div>';
    return;
  }

  container.innerHTML = locations.map(location => `
    <article class="location-card">
      <div class="location-icon">⌖</div>
      <h4>${escapeHTML(location.name)}</h4>
      <p>${escapeHTML(location.city || "Ciudad no especificada")}</p>
      <p>${escapeHTML(location.address || "Dirección no disponible")}</p>
      <div class="space-meta">
        <span>Horario: ${escapeHTML(location.openingTime || "—")} -
          ${escapeHTML(location.closingTime || "—")}</span>
      </div>
    </article>
  `).join("");
}

// ==========================================
// SALAS
// ==========================================

async function loadRooms() {
  try {
    const response = await apiRequest("/rooms");
    rooms = getList(response);
  } catch (error) {
    showToast(`No se pudieron cargar las salas: ${error.message}`, true);
    rooms = [];
  }

  const select = document.getElementById("roomId");

  select.innerHTML = '<option value="">Selecciona una sala</option>';

  rooms.filter(room => room.active !== false).forEach(room => {
    const option = document.createElement("option");
    option.value = room.id;
    option.textContent = `${room.name} · ${money(room.hourlyRate)}/hora`;
    select.appendChild(option);
  });
}

function roomCard(room) {
  return `
    <article class="space-card">
      <div class="space-image">
        <span>${escapeHTML(room.type || "Premium workspace")}</span>
      </div>
      <div class="space-content">
        <h4>${escapeHTML(room.name)}</h4>
        <p>${escapeHTML(room.locationName || "CoWorkHub")}</p>
        <div class="space-meta">
          <span>♙ ${escapeHTML(room.capacity)} personas</span>
          <span>${room.active ? "● Disponible" : "● Inactiva"}</span>
        </div>
        <div class="price">${money(room.hourlyRate)} / hora</div>
      </div>
    </article>
  `;
}

function renderRooms() {
  const container = document.getElementById("roomsList");
  const availableRooms = rooms.filter(room => room.active !== false);

  container.innerHTML = availableRooms.length
    ? availableRooms.map(roomCard).join("")
    : '<div class="empty-state">No hay salas disponibles.</div>';
}

function renderFeaturedRooms() {
  const container = document.getElementById("featuredRooms");
  const featured = rooms.filter(room => room.active !== false).slice(0, 3);

  container.innerHTML = featured.length
    ? featured.map(roomCard).join("")
    : '<div class="empty-state">No hay espacios para mostrar.</div>';
}

// ==========================================
// MIEMBROS
// ==========================================

async function loadMembers() {
  try {
    const response = await apiRequest("/members");
    members = getList(response);

    const select = document.getElementById("memberId");
    select.innerHTML = '<option value="">Selecciona un miembro</option>';

    members.filter(member => member.status === "ACTIVE").forEach(member => {
      const option = document.createElement("option");
      option.value = member.id;
      option.textContent = member.fullName;
      select.appendChild(option);
    });

    document.getElementById("memberField").classList.remove("hidden");

    renderMembers();
  } catch (error) {
    showToast(`No se pudieron cargar los miembros: ${error.message}`, true);
  }
}

function renderMembers() {
  const container = document.getElementById("membersList");

  if (!members.length) {
    container.innerHTML = '<div class="empty-state">No hay miembros registrados.</div>';
    return;
  }

  container.innerHTML = `
    <table>
      <thead>
        <tr>
          <th>Nombre</th>
          <th>Documento</th>
          <th>Correo</th>
          <th>Estado</th>
          <th>Plan</th>
        </tr>
      </thead>
      <tbody>
        ${members.map(member => `
          <tr>
            <td>${escapeHTML(member.fullName)}</td>
            <td>${escapeHTML(member.documentNumber)}</td>
            <td>${escapeHTML(member.email)}</td>
            <td><span class="status ${member.status === "SUSPENDED" ? "cancelled" : ""}">
              ${escapeHTML(member.status)}
            </span></td>
            <td>${escapeHTML(member.membershipPlanId)}</td>
          </tr>
        `).join("")}
      </tbody>
    </table>
  `;
}

// ==========================================
// RESERVAS
// ==========================================

async function loadBookings() {
  try {
    const endpoint = isStaff()
      ? "/bookings"
      : "/bookings/mis-reservas";

    const response = await apiRequest(endpoint);
    bookings = getList(response);
  } catch (error) {
    bookings = [];
    showToast(`No se pudieron cargar las reservas: ${error.message}`, true);
  }
}

function renderBookings() {
  const container = document.getElementById("bookingsList");

  if (!bookings.length) {
    container.innerHTML =
      '<div class="empty-state">Todavía no tienes reservas registradas.</div>';
    return;
  }

  container.innerHTML = `
    <table>
      <thead>
        <tr>
          <th>Sala</th>
          ${isStaff() ? "<th>Miembro</th>" : ""}
          <th>Inicio</th>
          <th>Fin</th>
          <th>Total</th>
          <th>Estado</th>
          <th>Acción</th>
        </tr>
      </thead>
      <tbody>
        ${bookings.map(booking => {
          const cancelled = booking.status === "CANCELLED";
          const canCancel = ["PENDING", "CONFIRMED"].includes(booking.status);

          return `
            <tr>
              <td>${escapeHTML(booking.roomName)}</td>
              ${isStaff() ? `<td>${escapeHTML(booking.memberName)}</td>` : ""}
              <td>${formatDate(booking.startTime)}</td>
              <td>${formatDate(booking.endTime)}</td>
              <td>${money(booking.totalCost)}</td>
              <td>
                <span class="status ${cancelled ? "cancelled" : booking.status === "PENDING" ? "pending" : ""}">
                  ${escapeHTML(booking.status)}
                </span>
              </td>
              <td>
                ${canCancel
                  ? `<button class="small-button" data-cancel="${booking.id}">Cancelar</button>`
                  : "—"}
              </td>
            </tr>
          `;
        }).join("")}
      </tbody>
    </table>
  `;

  container.querySelectorAll("[data-cancel]").forEach(button => {
    button.addEventListener("click", () => cancelBooking(button.dataset.cancel));
  });
}

async function cancelBooking(id) {
  const confirmed = confirm("¿Seguro que deseas cancelar esta reserva?");
  if (!confirmed) return;

  try {
    await apiRequest(`/bookings/${id}/cancel`, {
      method: "PATCH"
    });

    showToast("Reserva cancelada correctamente.");
    await loadBookings();
    renderBookings();
    updateDashboard();
  } catch (error) {
    showToast(error.message, true);
  }
}

// ==========================================
// CREAR RESERVA
// ==========================================

document.getElementById("bookingForm").addEventListener("submit", async event => {
  event.preventDefault();

  const roomId = Number(document.getElementById("roomId").value);
  const memberId = isStaff()
    ? Number(document.getElementById("memberId").value)
    : Number(currentUser?.miembroId);

  const date = document.getElementById("bookingDate").value;
  const start = document.getElementById("startTime").value;
  const end = document.getElementById("endTime").value;
  const attendees = Number(document.getElementById("attendees").value);

  const errorElement = document.getElementById("bookingError");
  const button = document.getElementById("bookingButton");

  errorElement.textContent = "";

  if (!roomId || !date || !start || !end || !memberId) {
    errorElement.textContent =
      "Completa todos los campos y selecciona un miembro válido.";
    return;
  }

  if (end <= start) {
    errorElement.textContent =
      "La hora de finalización debe ser posterior a la hora de inicio.";
    return;
  }

  const payload = {
    roomId,
    memberId,
    startTime: `${date}T${start}:00`,
    endTime: `${date}T${end}:00`,
    attendees
  };

  button.disabled = true;
  button.textContent = "Procesando...";

  try {
    await apiRequest("/bookings", {
      method: "POST",
      body: JSON.stringify(payload)
    });

    showToast("¡Tu reserva fue creada correctamente!");
    event.target.reset();
    document.getElementById("attendees").value = 2;

    await loadBookings();
    renderBookings();
    updateDashboard();
  } catch (error) {
    errorElement.textContent = error.message;
  } finally {
    button.disabled = false;
    button.textContent = "Confirmar reserva →";
  }
});

// ==========================================
// DASHBOARD
// ==========================================

function updateDashboard() {
  document.getElementById("statLocations").textContent = locations.length;
  document.getElementById("statRooms").textContent =
    rooms.filter(room => room.active !== false).length;

  document.getElementById("statBookings").textContent = bookings.filter(
    booking => ["PENDING", "CONFIRMED"].includes(booking.status)
  ).length;
}

// ==========================================
// NAVEGACIÓN
// ==========================================

const viewTitles = {
  dashboard: "Resumen",
  locations: "Sedes",
  rooms: "Salas",
  bookings: "Reservas",
  members: "Miembros"
};

function navigateTo(viewName) {
  if (viewName === "members" && !isStaff()) {
    showToast("No tienes permiso para acceder a esta sección.", true);
    return;
  }

  document.querySelectorAll(".view").forEach(view => {
    view.classList.add("hidden");
  });

  const target = document.getElementById(`${viewName}View`);
  if (!target) return;

  target.classList.remove("hidden");

  document.querySelectorAll(".nav-link[data-view]").forEach(link => {
    link.classList.toggle("active", link.dataset.view === viewName);
  });

  document.getElementById("pageTitle").textContent =
    viewTitles[viewName] || "CoWorkHub";

  document.getElementById("sidebar").classList.remove("open");
}

document.querySelectorAll(".nav-link[data-view]").forEach(button => {
  button.addEventListener("click", () => navigateTo(button.dataset.view));
});

document.querySelectorAll("[data-go]").forEach(button => {
  button.addEventListener("click", () => navigateTo(button.dataset.go));
});

document.getElementById("mobileMenu").addEventListener("click", () => {
  document.getElementById("sidebar").classList.toggle("open");
});

document.getElementById("refreshBookings").addEventListener("click", async () => {
  await loadBookings();
  renderBookings();
  updateDashboard();
  showToast("Reservas actualizadas.");
});

// ==========================================
// RECUPERAR SESIÓN
// ==========================================

async function restoreSession() {
  if (!token) {
    showLogin();
    return;
  }

  try {
    await loadProfile();
    showApplication();
    await initializeApp();
  } catch (error) {
    logout();
  }
}

restoreSession();
