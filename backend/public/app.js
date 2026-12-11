/* Universal Downloader web client */
"use strict";

const API = window.location.origin;

const $ = (id) => document.getElementById(id);

const store = {
  get(key, fallback) {
    try {
      const raw = localStorage.getItem(`ud.${key}`);
      return raw === null ? fallback : JSON.parse(raw);
    } catch {
      return fallback;
    }
  },
  set(key, value) {
    try {
      localStorage.setItem(`ud.${key}`, JSON.stringify(value));
    } catch { /* storage full or blocked: keep session usable */ }
  },
};

const state = {
  route: "home",
  lastInspect: null,
  downloads: store.get("downloads", []),
  library: store.get("library", []),
};

/* ---------- Layout mode ----------
   A phone is a phone in both orientations. The shortest side decides, so a
   landscape phone (wide but short) keeps the bottom navigation while a real
   desktop window gets the rail. Touch detection is unreliable across
   browsers, so it plays no part here. */
function applyLayout() {
  const shortest = Math.min(window.innerWidth, window.innerHeight);
  document.documentElement.dataset.layout = shortest < 700 ? "mobile" : "desktop";
}

applyLayout();
addEventListener("resize", applyLayout);
addEventListener("orientationchange", applyLayout);

/* ---------- Navigation ---------- */
function navigate(route) {
  state.route = route;
  for (const view of document.querySelectorAll(".view")) {
    const active = view.id === `view-${route}`;
    view.classList.toggle("is-active", active);
    view.hidden = !active;
  }
  for (const btn of document.querySelectorAll(".nav-item")) {
    const active = btn.dataset.route === route;
    btn.classList.toggle("is-active", active);
    if (active) btn.setAttribute("aria-current", "page");
    else btn.removeAttribute("aria-current");
  }
  if (route === "downloads") renderDownloads();
  if (route === "library") renderLibrary();
  window.scrollTo({ top: 0 });
}

for (const btn of document.querySelectorAll(".nav-item")) {
  btn.addEventListener("click", () => navigate(btn.dataset.route));
}

/* ---------- Theme ---------- */
function applyTheme(dark) {
  document.documentElement.dataset.theme = dark ? "dark" : "light";
  const toggle = $("toggle-dark");
  toggle.setAttribute("aria-checked", String(dark));
  store.set("dark", dark);
}

applyTheme(store.get("dark", window.matchMedia("(prefers-color-scheme: dark)").matches));

$("toggle-dark").addEventListener("click", () => {
  applyTheme($("toggle-dark").getAttribute("aria-checked") !== "true");
});

/* ---------- API status ---------- */
async function checkApi() {
  const railStatus = $("api-status");
  const settingsStatus = $("settings-api-status");
  try {
    const res = await fetch(`${API}/api/v1/health`, { signal: AbortSignal.timeout(5000) });
    if (!res.ok) throw new Error(`HTTP ${res.status}`);
    const body = await res.json();
    railStatus.textContent = `API: ${body.status}`;
    settingsStatus.textContent = "Connected";
    settingsStatus.className = "pill is-ok";
  } catch (err) {
    railStatus.textContent = "API: unreachable";
    settingsStatus.textContent = "Offline";
    settingsStatus.className = "pill is-error";
  }
  $("settings-api").textContent = `${API}/api/v1/`;
}

checkApi();
setInterval(checkApi, 30000);

/* ---------- Home: URL input ---------- */
const urlInput = $("url-input");
const btnClear = $("btn-clear");
const btnInspect = $("btn-inspect");
const statusLine = $("home-status");

function syncInput() {
  btnClear.hidden = urlInput.value.length === 0;
}

urlInput.addEventListener("input", syncInput);
urlInput.addEventListener("keydown", (e) => {
  if (e.key === "Enter") inspect();
});
syncInput();

btnClear.addEventListener("click", () => {
  urlInput.value = "";
  syncInput();
  urlInput.focus();
});

$("btn-paste").addEventListener("click", async () => {
  try {
    urlInput.value = await navigator.clipboard.readText();
    syncInput();
    urlInput.focus();
  } catch {
    setStatus("Clipboard access was denied. Paste manually.", "error");
  }
});

function setStatus(text, kind = "") {
  statusLine.textContent = text;
  statusLine.className = `status-line${kind ? ` is-${kind}` : ""}`;
}

function showHomeState(which) {
  for (const [id, show] of Object.entries({
    "home-idle": which === "idle",
    "home-loading": which === "loading",
    "home-error": which === "error",
    "home-preview": which === "preview",
  })) {
    $(id).hidden = !show;
  }
}

/* ---------- Home: inspect ---------- */
async function inspect() {
  const url = urlInput.value.trim();
  if (!url) {
    setStatus("Enter a media URL first.", "error");
    urlInput.focus();
    showHomeState("idle");
    return;
  }

  btnInspect.disabled = true;
  setStatus("Inspecting link…");
  showHomeState("loading");

  try {
    const res = await fetch(`${API}/api/v1/inspect`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ url }),
      signal: AbortSignal.timeout(15000),
    });
    const body = await res.json().catch(() => null);
    if (!res.ok) {
      const message = body?.error?.message ?? body?.error?.code ?? `Server returned HTTP ${res.status}`;
      throw new Error(message);
    }
    renderPreview(body);
    setStatus("Link inspected successfully.", "ok");
    showHomeState("preview");
  } catch (err) {
    $("error-message").textContent =
      err.name === "TimeoutError"
        ? "The API did not respond in time. Check that the backend is running."
        : err.message || "Check the URL and try again.";
    setStatus("");
    showHomeState("error");
  } finally {
    btnInspect.disabled = false;
  }
}

btnInspect.addEventListener("click", inspect);
$("btn-retry").addEventListener("click", inspect);

function renderPreview(result) {
  state.lastInspect = result;

  $("preview-title").textContent = result.metadata.title || "Media preview";
  $("preview-platform").textContent = result.platformName;
  $("preview-url").textContent = result.normalizedUrl;
  $("preview-status").textContent = result.valid ? "Valid" : "Invalid";
  $("preview-status").className = `pill ${result.valid ? "is-ok" : "is-error"}`;

  const thumb = $("preview-thumb");
  if (result.metadata.thumbnailUrl) {
    thumb.style.backgroundImage = `url("${result.metadata.thumbnailUrl}")`;
    thumb.textContent = "";
  } else {
    thumb.style.backgroundImage = "";
    thumb.textContent = "▶";
  }

  $("preview-duration").textContent = result.metadata.durationSeconds
    ? formatDuration(result.metadata.durationSeconds)
    : "—";
  $("preview-metadata").textContent =
    result.metadata.status === "available" ? "Available" : "Not available from this source";

  const caps = $("preview-caps");
  caps.replaceChildren();
  for (const [label, on] of [
    ["Inspection", result.capabilities.inspection],
    ["Metadata", result.capabilities.metadata],
    ["Download", result.capabilities.download],
    ["Formats", result.capabilities.formats],
    ["Quality selection", result.capabilities.qualitySelection],
  ]) {
    const pill = document.createElement("span");
    pill.className = `pill ${on ? "is-ok" : "is-muted"}`;
    pill.textContent = `${on ? "✓" : "✕"} ${label}`;
    caps.appendChild(pill);
  }

  const tbody = $("preview-formats").querySelector("tbody");
  tbody.replaceChildren();
  if (result.formats.length === 0) {
    const row = document.createElement("tr");
    const cell = document.createElement("td");
    cell.colSpan = 3;
    cell.textContent = "No format list available for this platform yet.";
    cell.style.color = "var(--text-2)";
    row.appendChild(cell);
    tbody.appendChild(row);
  } else {
    for (const format of result.formats) {
      const row = document.createElement("tr");
      for (const value of [
        format.quality,
        format.container.toUpperCase(),
        format.mimeType,
      ]) {
        const cell = document.createElement("td");
        cell.textContent = value;
        row.appendChild(cell);
      }
      tbody.appendChild(row);
    }
  }

  const btnDownload = $("btn-download");
  btnDownload.disabled = false;
  btnDownload.dataset.available = String(result.downloadAvailable);
  btnDownload.title = result.downloadAvailable
    ? "Open the direct media file in your browser"
    : "Platform downloads run in the Android app";

  $("preview-note").textContent = result.note;
  $("btn-save").textContent = isSaved(result.normalizedUrl) ? "Saved ✓" : "Save to library";
}

function formatDuration(seconds) {
  const h = Math.floor(seconds / 3600);
  const m = Math.floor((seconds % 3600) / 60);
  const s = Math.floor(seconds % 60);
  return h > 0
    ? `${h}:${String(m).padStart(2, "0")}:${String(s).padStart(2, "0")}`
    : `${m}:${String(s).padStart(2, "0")}`;
}

/* ---------- Home: download (direct media only) ---------- */
$("btn-download").addEventListener("click", () => {
  const result = state.lastInspect;
  if (!result) return;

  if (!result.downloadAvailable) {
    setStatus(`${result.platformName} downloads are not available. This build only transfers approved direct media URLs.`, "error");
    return;
  }

  if (result.platform === "direct") {
    const anchor = document.createElement("a");
    anchor.href = result.normalizedUrl;
    anchor.rel = "noopener";
    anchor.target = "_blank";
    anchor.download = "";
    document.body.appendChild(anchor);
    anchor.click();
    anchor.remove();
    addDownload(result, "Opened in browser");
  } else {
    addDownload(result, "Queued for app");
    setStatus("Platform downloads run in the Android APK; queued here for reference.");
  }
});

/* ---------- Downloads ---------- */
function addDownload(result, note) {
  const entry = {
    id: crypto.randomUUID ? crypto.randomUUID() : String(Date.now()),
    title: result.metadata.title || result.normalizedUrl,
    url: result.normalizedUrl,
    platform: result.platformName,
    status: note,
    at: new Date().toISOString(),
  };
  state.downloads = [entry, ...state.downloads].slice(0, 50);
  store.set("downloads", state.downloads);
  renderRecent();
}

function renderRecent() {
  const list = $("recent-list");
  const empty = $("recent-empty");
  const items = state.downloads.slice(0, 3);
  list.replaceChildren();
  empty.hidden = items.length > 0;
  for (const entry of items) list.appendChild(listItem(entry, "recent"));
}

function renderDownloads() {
  const list = $("downloads-list");
  const empty = $("downloads-empty");
  list.replaceChildren();
  empty.hidden = state.downloads.length > 0;
  for (const entry of state.downloads) list.appendChild(listItem(entry, "downloads"));
}

function listItem(entry, context) {
  const row = document.createElement("div");
  row.className = "list-item";

  const icon = document.createElement("div");
  icon.className = "list-icon";
  icon.textContent = "⇩";

  const body = document.createElement("div");
  body.className = "list-body";
  const title = document.createElement("p");
  title.className = "list-title";
  title.textContent = entry.title;
  const sub = document.createElement("p");
  sub.className = "list-sub";
  sub.textContent = `${entry.platform} · ${entry.status} · ${new Date(entry.at).toLocaleString()}`;
  body.append(title, sub);

  const actions = document.createElement("div");
  actions.className = "list-actions";

  const open = document.createElement("button");
  open.className = "mini-btn";
  open.type = "button";
  open.textContent = "Open";
  open.addEventListener("click", () => window.open(entry.url, "_blank", "noopener"));
  actions.appendChild(open);

  if (context === "library") {
    const remove = document.createElement("button");
    remove.className = "mini-btn";
    remove.type = "button";
    remove.textContent = "Remove";
    remove.addEventListener("click", () => {
      state.library = state.library.filter((item) => item.id !== entry.id);
      store.set("library", state.library);
      renderLibrary();
    });
    actions.appendChild(remove);
  }

  row.append(icon, body, actions);
  return row;
}

$("btn-clear-history").addEventListener("click", () => {
  state.downloads = [];
  store.set("downloads", []);
  renderDownloads();
  renderRecent();
  setStatus("Download history cleared.");
});

/* ---------- Library ---------- */
function isSaved(url) {
  return state.library.some((item) => item.url === url);
}

$("btn-save").addEventListener("click", () => {
  const result = state.lastInspect;
  if (!result) return;
  if (isSaved(result.normalizedUrl)) {
    setStatus("Already saved to library.");
    return;
  }
  state.library = [
    {
      id: crypto.randomUUID ? crypto.randomUUID() : String(Date.now()),
      title: result.metadata.title || result.normalizedUrl,
      url: result.normalizedUrl,
      platform: result.platformName,
      status: "Saved",
      at: new Date().toISOString(),
    },
    ...state.library,
  ];
  store.set("library", state.library);
  $("btn-save").textContent = "Saved ✓";
  setStatus("Saved to library.", "ok");
});

function renderLibrary() {
  const list = $("library-list");
  const empty = $("library-empty");
  list.replaceChildren();
  empty.hidden = state.library.length > 0;
  for (const entry of state.library) list.appendChild(listItem(entry, "library"));
}

/* ---------- Settings: clear all ---------- */
$("btn-clear-all").addEventListener("click", () => {
  const dark = $("toggle-dark").getAttribute("aria-checked") === "true";
  for (const key of Object.keys(localStorage)) {
    if (key.startsWith("ud.")) localStorage.removeItem(key);
  }
  state.downloads = [];
  state.library = [];
  applyTheme(dark);
  renderRecent();
  renderDownloads();
  renderLibrary();
  setStatus("Browser data cleared.");
  checkApi();
});

/* ---------- Boot ---------- */
renderRecent();
renderLibrary();
showHomeState("idle");

const initialRoute = ["home", "downloads", "library", "settings"].includes(location.hash.slice(1))
  ? location.hash.slice(1)
  : "home";
navigate(initialRoute);

const prefill = new URLSearchParams(location.search).get("url");
if (prefill) {
  urlInput.value = prefill;
  syncInput();
  inspect();
}
