
// ==========================================
// COWORKHUB - FRONTEND
// ==========================================

const API_URL = "http://localhost:8080/api";

let token = localStorage.getItem("coworkhub_token");
let currentUser = null;
let locations = [];
let rooms = [];
let members = [];
let bookings = [];

const loginScreen = document.getElementById("loginScreen");
const appScreen = document.getElementById("appScreen");

function getList(data) {
  if (Array.isArray(data)) return data;
  if (Array.isArray(data?.content)) return data.content;
  if (Array.isArray(data?.data)) return data.data;
  return [];
}

function escapeHTML(value) {
  return String(value ?? "").replace(/[&<>"']/g, c => ({
    "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#039;"
  })[c]);
}

function money(value) {
  return new Intl.NumberFormat("es-CO", {
    style: "currency", currency: "COP", maximumFractionDigits: 0
  }).format(Number(value || 0));
}

function formatDate(value) {
  return value ? new Date(value).toLocaleString("es-CO", {
    dateStyle: "medium", timeStyle: "short"
  }) : "—";
}

function showToast(message, isError = false) {
  const toast = document.getElementById("toast");
  toast.textContent = message;
  toast.className = `toast show${isError ? " error" : ""}`;
  setTimeout(() => toast.className = "toast", 3500);
}

function isStaff() {
  return ["ADMIN", "RECEPTIONIST"].includes(currentUser?.role);
}

// ==========================================
// PETICIONES HTTP
// ==========================================

async function apiRequest(endpoint, options = {}) {
  const headers = {
    "Content-Type": "application/json",
    ...(options.headers || {})
  };

  if (token) headers.Authorization = `Bearer ${token}`;

  const response = await fetch(`${API_URL}${endpoint}`, {
    ...options,
    headers
  });

  const text = await response.text();
  let data = null;

  if (text) {
    try { data = JSON.parse(text); }
    catch { data = text; }
  }

  if (response.status === 401) {
    logout();
    throw new Error("Sesión expirada. Inicia sesión nuevamente.");
  }

  if (!response.ok) {
    const message = typeof data === "string"
      ? data
      : data?.message || data?.error || data?.mensaje || `Error ${response.status}`;

    throw new Error(message);
  }

  return data;
}

// ==========================================
// LOGIN Y PERFIL
// ==========================================

async function login(username, password) {
  const response = await fetch(`${API_URL}/auth/login`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ username, password })
  });

  const data = await response.json();

  if (!response.ok) {
    throw new Error(data?.message || data?.error || "Credenciales incorrectas.");
  }

  const jwt = data?.token || data?.accessToken ||
    data?.access_token || data?.jwt || data?.bearerToken;

  if (!jwt) throw new Error("No encontramos el token JWT en la respuesta.");

  token = jwt;
  localStorage.setItem("coworkhub_token", token);
  await loadProfile();
}

async function loadProfile() {
  currentUser = await apiRequest("/auth/perfil");

  document.getElementById("sidebarUsername").textContent = currentUser.username;
  document.getElementById("topbarUsername").textContent = currentUser.username;
  document.getElementById("sidebarRole").textContent = currentUser.role;
  document.getElementById("sidebarAvatar").textContent =
    currentUser.username.charAt(0).toUpperCase();

  document.getElementById("membersNav").classList.toggle("hidden", !isStaff());
}

function logout() {
  token = null;
  currentUser = null;
  localStorage.removeItem("coworkhub_token");
  loginScreen.classList.remove("hidden");
  appScreen.classList.add("hidden");
}

document.getElementById("loginForm").addEventListener("submit", async event => {
  event.preventDefault();

  const button = document.getElementById("loginButton");
  const error = document.getElementById("loginError");

  error.textContent = "";
  button.disabled = true;
  button.textContent = "Ingresando...";

  try {
    await login(
      document.getElementById("username").value.trim(),
      document.getElementById("password").value
    );

    loginScreen.classList.add("hidden");
    appScreen.classList.remove("hidden");

    await initializeApp();
    showToast("¡Bienvenido a CoWorkHub!");
  } catch (err) {
    error.textContent = err.message;
  } finally {
    button.disabled = false;
    button.textContent = "Ingresar →";
  }
});

document.getElementById("togglePassword").addEventListener("click", () => {
  const input = document.getElementById("password");
  input.type = input.type === "password" ? "text" : "password";
  document.getElementById("togglePassword").textContent =
    input.type === "password" ? "Ver" : "Ocultar";
});

document.getElementById("logoutButton").addEventListener("click", logout);

// ==========================================
// CARGA GENERAL
// ==========================================

async function initializeApp() {
  await loadLocations();
  await loadRooms();
  await loadBookings();

  if (isStaff()) {
    await loadMembers();
    await loadMembershipPlans();
  }

  updateDashboard();
  renderFeaturedRooms();
  renderLocations();
  renderRooms();
  renderBookings();
}

async function loadLocations() {
  try {
    locations = getList(await apiRequest("/locations"));
  } catch (error) {
    locations = [];
    showToast("Error al cargar sedes: " + error.message, true);
  }
}

async function loadRooms() {
  try {
    rooms = getList(await apiRequest("/rooms"));
    const select = document.getElementById("roomId");

    select.innerHTML = '<option value="">Selecciona una sala</option>';

    rooms.filter(room => room.active !== false).forEach(room => {
      const option = document.createElement("option");
      option.value = room.id;
      option.textContent = `${room.name} - ${money(room.hourlyRate)}/hora`;
      select.appendChild(option);
    });
  } catch (error) {
    rooms = [];
    showToast("Error al cargar salas: " + error.message, true);
  }
}

async function loadMembers() {
  try {
    members = getList(await apiRequest("/members"));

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
    showToast("Error al cargar miembros: " + error.message, true);
  }
}

async function loadMembershipPlans() {
  try {
    const plans = getList(await apiRequest("/membership-plans"));
    const select = document.getElementById("memberPlan");

    select.innerHTML = '<option value="">Selecciona un plan</option>';

    plans.forEach(plan => {
      const option = document.createElement("option");
      option.value = plan.id;
      option.textContent = plan.name;
      select.appendChild(option);
    });
  } catch (error) {
    showToast("Error al cargar planes: " + error.message, true);
  }
}

async function loadBookings() {
  try {
    const endpoint = isStaff() ? "/bookings" : "/bookings/mis-reservas";
    bookings = getList(await apiRequest(endpoint));
  } catch (error) {
    bookings = [];
    showToast("Error al cargar reservas: " + error.message, true);
  }
}

// ==========================================
// RENDERIZAR SEDES Y SALAS
// ==========================================

function renderLocations() {
  const container = document.getElementById("locationsList");

  container.innerHTML = locations.length ? locations.map(location => `
    <article class="location-card">
      <div class="location-icon">⌖</div>
      <h4>${escapeHTML(location.name)}</h4>
      <p>${escapeHTML(location.city)}</p>
      <p>${escapeHTML(location.address)}</p>
      <div class="space-meta">
        <span>${escapeHTML(location.openingTime)} - ${escapeHTML(location.closingTime)}</span>
      </div>
    </article>
  `).join("") : '<div class="empty-state">No hay sedes disponibles.</div>';
}

function roomCard(room) {
  return `
    <article class="space-card">
      <div class="space-image"><span>${escapeHTML(room.type || "Premium workspace")}</span></div>
      <div class="space-content">
        <h4>${escapeHTML(room.name)}</h4>
        <p>CoWorkHub</p>
        <div class="space-meta">
          <span>♙ ${escapeHTML(room.capacity)} personas</span>
          <span>${room.active ? "Disponible" : "Inactiva"}</span>
        </div>
        <div class="price">${money(room.hourlyRate)} / hora</div>
      </div>
    </article>
  `;
}

function renderRooms() {
  const available = rooms.filter(room => room.active !== false);
  document.getElementById("roomsList").innerHTML = available.length
    ? available.map(roomCard).join("")
    : '<div class="empty-state">No hay salas disponibles.</div>';
}

function renderFeaturedRooms() {
  document.getElementById("featuredRooms").innerHTML =
    rooms.filter(room => room.active !== false).slice(0, 3).map(roomCard).join("");
}

// ==========================================
// REGISTRO DE MIEMBRO + CUENTA DE USUARIO
// ==========================================

document.getElementById("memberForm").addEventListener("submit", async event => {
  event.preventDefault();

  const button = document.getElementById("memberButton");
  const error = document.getElementById("memberError");

  error.textContent = "";

  const memberPayload = {
    documentNumber: document.getElementById("memberDocument").value.trim(),
    fullName: document.getElementById("memberName").value.trim(),
    email: document.getElementById("memberEmail").value.trim(),
    status: "ACTIVE",
    membershipPlanId: Number(document.getElementById("memberPlan").value)
  };

  const username = document.getElementById("newMemberUsername").value.trim();
  const password = document.getElementById("newMemberPassword").value;

  if (!memberPayload.membershipPlanId) {
    error.textContent = "Selecciona un plan de membresía.";
    return;
  }

  if (password.length < 8) {
    error.textContent = "La contraseña debe tener mínimo 8 caracteres.";
    return;
  }

  button.disabled = true;
  button.textContent = "Registrando miembro...";

  let createdMember = null;

  try {
    // PRIMER PASO: crear el miembro
    createdMember = await apiRequest("/members", {
      method: "POST",
      body: JSON.stringify(memberPayload)
    });

    if (!createdMember?.id) {
      throw new Error("El miembro fue enviado, pero no recibimos su ID. Verifica el registro antes de repetirlo.");
    }

    // SEGUNDO PASO: crear su cuenta de acceso
    button.textContent = "Creando cuenta de acceso...";

    await apiRequest("/user-accounts", {
      method: "POST",
      body: JSON.stringify({
        username,
        password,
        role: "MEMBER",
        memberId: createdMember.id
      })
    });

    showToast("¡Miembro y cuenta registrados correctamente!");
    event.target.reset();

    await loadMembers();
    await loadMembershipPlans();

  } catch (err) {
    if (createdMember?.id) {
      error.textContent =
        `El miembro quedó registrado con ID ${createdMember.id}, pero no se pudo crear su cuenta: ${err.message}. No registres nuevamente el miembro; revisa la cuenta pendiente.`;
    } else {
      error.textContent = err.message;
    }
  } finally {
    button.disabled = false;
    button.textContent = "Registrar miembro y cuenta →";
  }
});

// ==========================================
// TABLA DE MIEMBROS
// ==========================================

function renderMembers() {
  const container = document.getElementById("membersList");

  container.innerHTML = members.length ? `
    <table>
      <thead>
        <tr><th>Nombre</th><th>Documento</th><th>Correo</th><th>Estado</th><th>Plan</th></tr>
      </thead>
      <tbody>
        ${members.map(member => `
          <tr>
            <td>${escapeHTML(member.fullName)}</td>
            <td>${escapeHTML(member.documentNumber)}</td>
            <td>${escapeHTML(member.email)}</td>
            <td><span class="status ${member.status === "SUSPENDED" ? "cancelled" : ""}">${escapeHTML(member.status)}</span></td>
            <td>${escapeHTML(member.membershipPlanId)}</td>
          </tr>
        `).join("")}
      </tbody>
    </table>
  ` : '<div class="empty-state">No hay miembros registrados.</div>';
}

// ==========================================
// RESERVAS
// ==========================================

async function createBooking(payload) {
  return apiRequest("/bookings", {
    method: "POST",
    body: JSON.stringify(payload)
  });
}

document.getElementById("bookingForm").addEventListener("submit", async event => {
  event.preventDefault();

  const error = document.getElementById("bookingError");
  const button = document.getElementById("bookingButton");

  const roomId = Number(document.getElementById("roomId").value);
  const memberId = isStaff()
    ? Number(document.getElementById("memberId").value)
    : Number(currentUser?.miembroId);

  const date = document.getElementById("bookingDate").value;
  const start = document.getElementById("startTime").value;
  const end = document.getElementById("endTime").value;
  const attendees = Number(document.getElementById("attendees").value);

  error.textContent = "";

  if (!roomId || !memberId || !date || !start || !end) {
    error.textContent = "Completa todos los campos.";
    return;
  }

  if (end <= start) {
    error.textContent = "La hora final debe ser posterior a la inicial.";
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
    await createBooking(payload);
    showToast("¡Reserva creada correctamente!");
    event.target.reset();
    document.getElementById("attendees").value = 2;
    await loadBookings();
    renderBookings();
    updateDashboard();
  } catch (err) {
    error.textContent = err.message;
  } finally {
    button.disabled = false;
    button.textContent = "Confirmar reserva →";
  }
});

function renderBookings() {
  const container = document.getElementById("bookingsList");

  if (!bookings.length) {
    container.innerHTML = '<div class="empty-state">No hay reservas registradas.</div>';
    return;
  }

  container.innerHTML = `
    <table>
      <thead><tr>
        <th>Sala</th>${isStaff() ? "<th>Miembro</th>" : ""}
        <th>Inicio</th><th>Fin</th><th>Total</th><th>Estado</th><th>Acción</th>
      </tr></thead>
      <tbody>
        ${bookings.map(booking => {
          const canCancel = ["PENDING", "CONFIRMED"].includes(booking.status);
          return `<tr>
            <td>${escapeHTML(booking.roomName)}</td>
            ${isStaff() ? `<td>${escapeHTML(booking.memberName)}</td>` : ""}
            <td>${formatDate(booking.startTime)}</td>
            <td>${formatDate(booking.endTime)}</td>
            <td>${money(booking.totalCost)}</td>
            <td><span class="status ${booking.status === "CANCELLED" ? "cancelled" : booking.status === "PENDING" ? "pending" : ""}">${escapeHTML(booking.status)}</span></td>
            <td>${canCancel ? `<button class="small-button" data-cancel="${booking.id}">Cancelar</button>` : "—"}</td>
          </tr>`;
        }).join("")}
      </tbody>
    </table>
  `;

  container.querySelectorAll("[data-cancel]").forEach(button => {
    button.addEventListener("click", () => cancelBooking(button.dataset.cancel));
  });
}

async function cancelBooking(id) {
  if (!confirm("¿Seguro que deseas cancelar esta reserva?")) return;

  try {
    await apiRequest(`/bookings/${id}/cancel`, { method: "PATCH" });
    showToast("Reserva cancelada correctamente.");
    await loadBookings();
    renderBookings();
    updateDashboard();
  } catch (error) {
    showToast(error.message, true);
  }
}

// ==========================================
// DASHBOARD
// ==========================================

function updateDashboard() {
  document.getElementById("statLocations").textContent = locations.length;
  document.getElementById("statRooms").textContent =
    rooms.filter(room => room.active !== false).length;
  document.getElementById("statBookings").textContent =
    bookings.filter(b => ["PENDING", "CONFIRMED"].includes(b.status)).length;
}

// ==========================================
// NAVEGACIÓN
// ==========================================

const titles = {
  dashboard: "Resumen",
  locations: "Sedes",
  rooms: "Salas",
  bookings: "Reservas",
  members: "Miembros"
};

function navigateTo(viewName) {
  if (viewName === "members" && !isStaff()) {
    showToast("No tienes permiso para acceder.", true);
    return;
  }

  document.querySelectorAll(".view").forEach(view => view.classList.add("hidden"));
  document.getElementById(`${viewName}View`).classList.remove("hidden");

  document.querySelectorAll(".nav-link[data-view]").forEach(link => {
    link.classList.toggle("active", link.dataset.view === viewName);
  });

  document.getElementById("pageTitle").textContent = titles[viewName];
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
  if (!token) return;

  try {
    await loadProfile();
    loginScreen.classList.add("hidden");
    appScreen.classList.remove("hidden");
    await initializeApp();
  } catch {
    logout();
  }
}

restoreSession();

