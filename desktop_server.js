const http = require("http");
const fs = require("fs");
const path = require("path");
const url = require("url");

const PORT = 3000;
const DATA_FILE = path.join(__dirname, "curriculum_store.json");
const APK_PATH = path.join(__dirname, "AKTU_StudyAI.apk");

// In-memory / persistent store
function loadData() {
  try {
    if (fs.existsSync(DATA_FILE)) {
      return JSON.parse(fs.readFileSync(DATA_FILE, "utf8"));
    }
  } catch (e) {
    console.error("Error reading store:", e);
  }
  return {
    subjects: [],
    units: [],
    notes: [],
    lectures: [],
    pyqs: [],
    users: []
  };
}

function saveData(data) {
  try {
    fs.writeFileSync(DATA_FILE, JSON.stringify(data, null, 2), "utf8");
  } catch (e) {
    console.error("Error saving store:", e);
  }
}

let store = loadData();

function sendJson(res, statusCode, data) {
  res.writeHead(statusCode, {
    "Content-Type": "application/json",
    "Access-Control-Allow-Origin": "*"
  });
  res.end(JSON.stringify(data));
}

function parseBody(req) {
  return new Promise((resolve, reject) => {
    let body = "";
    req.on("data", chunk => { body += chunk; });
    req.on("end", () => {
      try {
        resolve(body ? JSON.parse(body) : {});
      } catch (err) {
        resolve({});
      }
    });
    req.on("error", reject);
  });
}

const server = http.createServer(async (req, res) => {
  const parsedUrl = url.parse(req.url, true);
  const pathname = parsedUrl.pathname;
  const method = req.method;

  // CORS headers
  res.setHeader("Access-Control-Allow-Origin", "*");
  res.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
  res.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");

  if (method === "OPTIONS") {
    res.writeHead(204);
    res.end();
    return;
  }

  // APK Download endpoint
  if (pathname === "/download/apk" || pathname === "/AKTU_StudyAI.apk") {
    if (fs.existsSync(APK_PATH)) {
      const stat = fs.statSync(APK_PATH);
      res.writeHead(200, {
        "Content-Type": "application/vnd.android.package-archive",
        "Content-Length": stat.size,
        "Content-Disposition": 'attachment; filename="AKTU_StudyAI.apk"'
      });
      fs.createReadStream(APK_PATH).pipe(res);
      return;
    } else {
      res.writeHead(404, { "Content-Type": "text/plain" });
      res.end("APK file not found. Please build the APK first.");
      return;
    }
  }

  // API: Get all curriculum data
  if (pathname === "/api/data" && method === "GET") {
    return sendJson(res, 200, store);
  }

  // API: Login
  if (pathname === "/api/login" && method === "POST") {
    const body = await parseBody(req);
    const email = (body.email || "").trim().toLowerCase();
    const password = (body.password || "").trim();

    // Check Admin credentials
    if (email === "bhavyabhati0001@gmail.com" && password === "Bhavya2001") {
      return sendJson(res, 200, {
        success: true,
        isAdmin: true,
        user: {
          fullName: "Faculty Curriculum Administrator",
          email: "bhavyabhati0001@gmail.com",
          branch: "Computer Science & Engineering",
          semester: 5,
          isAdmin: true
        }
      });
    }

    // Check Student accounts
    const foundUser = store.users.find(u => u.email.toLowerCase() === email && u.password === password);
    if (foundUser) {
      return sendJson(res, 200, {
        success: true,
        isAdmin: false,
        user: {
          fullName: foundUser.fullName,
          email: foundUser.email,
          branch: foundUser.branch,
          semester: foundUser.semester,
          isAdmin: false
        }
      });
    }

    return sendJson(res, 401, {
      success: false,
      message: "Invalid email or password. Please verify your credentials or register an account."
    });
  }

  // API: Register Student Account
  if (pathname === "/api/register" && method === "POST") {
    const body = await parseBody(req);
    const email = (body.email || "").trim().toLowerCase();
    const password = (body.password || "").trim();
    const fullName = (body.fullName || "").trim();
    const branch = body.branch || "CSE";
    const semester = parseInt(body.semester, 10) || 5;

    if (!email || !password || !fullName) {
      return sendJson(res, 400, { success: false, message: "All fields are required." });
    }

    if (store.users.some(u => u.email.toLowerCase() === email)) {
      return sendJson(res, 400, { success: false, message: "An account with this email already exists." });
    }

    const newUser = {
      id: Date.now().toString(),
      fullName,
      email,
      password,
      branch,
      semester
    };

    store.users.push(newUser);
    saveData(store);

    return sendJson(res, 200, {
      success: true,
      user: {
        fullName,
        email,
        branch,
        semester,
        isAdmin: false
      }
    });
  }

  // API: Add or Edit Subject
  if (pathname === "/api/admin/subject" && method === "POST") {
    const body = await parseBody(req);
    const id = body.id || `SUBJ_${Date.now()}`;
    const existingIndex = store.subjects.findIndex(s => s.id === id);

    const subjectObj = {
      id,
      subjectCode: body.subjectCode || "KCS-501",
      subjectName: body.subjectName || "",
      branchCode: body.branchCode || "CSE",
      semester: parseInt(body.semester, 10) || 5,
      credits: parseInt(body.credits, 10) || 4,
      category: body.category || "PCC - Professional Core Course",
      referenceBooks: body.referenceBooks || "",
      pdfUrl: body.pdfUrl || "",
      videoUrl: body.videoUrl || ""
    };

    if (existingIndex >= 0) {
      store.subjects[existingIndex] = subjectObj;
    } else {
      store.subjects.push(subjectObj);
    }

    // Save associated units if provided
    if (Array.isArray(body.units)) {
      store.units = store.units.filter(u => u.subjectId !== id && u.subjectCode !== subjectObj.subjectCode);
      body.units.forEach((u, i) => {
        store.units.push({
          id: u.id || `${id}_U${u.unitNumber || i + 1}`,
          subjectId: id,
          subjectCode: subjectObj.subjectCode,
          unitNumber: u.unitNumber || (i + 1),
          unitTitle: u.unitTitle || `Unit ${i + 1}`,
          topics: u.topics || "",
          pdfUrl: u.pdfUrl || "",
          videoUrl: u.videoUrl || "",
          status: "Not Started"
        });
      });
    }

    saveData(store);
    return sendJson(res, 200, { success: true, subject: subjectObj });
  }

  // API: Delete Subject
  if (pathname.startsWith("/api/admin/subject/") && method === "DELETE") {
    const id = pathname.replace("/api/admin/subject/", "");
    store.subjects = store.subjects.filter(s => s.id !== id);
    store.units = store.units.filter(u => u.subjectId !== id);
    saveData(store);
    return sendJson(res, 200, { success: true });
  }

  // API: Add or Edit Note
  if (pathname === "/api/admin/note" && method === "POST") {
    const body = await parseBody(req);
    const id = body.id || Date.now();
    const existingIndex = store.notes.findIndex(n => n.id === id);

    const noteObj = {
      id,
      subjectCode: body.subjectCode || "KCS-501",
      subjectName: body.subjectName || "",
      unitNumber: parseInt(body.unitNumber, 10) || 1,
      title: body.title || "",
      summary: body.summary || "",
      content: body.content || "",
      noteType: body.noteType || "Quantum Quick Revision",
      author: body.author || "Academic Faculty",
      pdfUrl: body.pdfUrl || "",
      videoUrl: body.videoUrl || "",
      isBookmarked: false,
      isCompleted: false
    };

    if (existingIndex >= 0) {
      store.notes[existingIndex] = noteObj;
    } else {
      store.notes.unshift(noteObj);
    }

    saveData(store);
    return sendJson(res, 200, { success: true, note: noteObj });
  }

  // API: Delete Note
  if (pathname.startsWith("/api/admin/note/") && method === "DELETE") {
    const id = parseInt(pathname.replace("/api/admin/note/", ""), 10);
    store.notes = store.notes.filter(n => n.id !== id);
    saveData(store);
    return sendJson(res, 200, { success: true });
  }

  // API: Add or Edit Lecture
  if (pathname === "/api/admin/lecture" && method === "POST") {
    const body = await parseBody(req);
    const id = body.id || Date.now();
    const existingIndex = store.lectures.findIndex(l => l.id === id);

    const lectureObj = {
      id,
      subjectCode: body.subjectCode || "KCS-501",
      subjectName: body.subjectName || "",
      unitNumber: parseInt(body.unitNumber, 10) || 1,
      topicTitle: body.topicTitle || "",
      channelName: body.channelName || "Academic Faculty",
      videoUrl: body.videoUrl || "",
      duration: body.duration || "35 mins",
      language: body.language || "Hindi",
      pdfNotesUrl: body.pdfNotesUrl || "",
      isWatched: false,
      isWatchLater: false
    };

    if (existingIndex >= 0) {
      store.lectures[existingIndex] = lectureObj;
    } else {
      store.lectures.unshift(lectureObj);
    }

    saveData(store);
    return sendJson(res, 200, { success: true, lecture: lectureObj });
  }

  // API: Delete Lecture
  if (pathname.startsWith("/api/admin/lecture/") && method === "DELETE") {
    const id = parseInt(pathname.replace("/api/admin/lecture/", ""), 10);
    store.lectures = store.lectures.filter(l => l.id !== id);
    saveData(store);
    return sendJson(res, 200, { success: true });
  }

  // API: Add or Edit PYQ
  if (pathname === "/api/admin/pyq" && method === "POST") {
    const body = await parseBody(req);
    const id = body.id || Date.now();
    const existingIndex = store.pyqs.findIndex(p => p.id === id);

    const pyqObj = {
      id,
      subjectCode: body.subjectCode || "KCS-501",
      subjectName: body.subjectName || "",
      semester: parseInt(body.semester, 10) || 5,
      year: parseInt(body.year, 10) || 2024,
      examSession: body.examSession || "Regular End Sem",
      unitNumber: parseInt(body.unitNumber, 10) || 1,
      section: body.section || "Section B (7 Marks)",
      questionText: body.questionText || "",
      marks: parseInt(body.marks, 10) || 7,
      solution: body.solution || "",
      difficulty: body.difficulty || "Medium",
      pdfUrl: body.pdfUrl || "",
      solutionPdfUrl: body.solutionPdfUrl || "",
      isAttempted: false
    };

    if (existingIndex >= 0) {
      store.pyqs[existingIndex] = pyqObj;
    } else {
      store.pyqs.unshift(pyqObj);
    }

    saveData(store);
    return sendJson(res, 200, { success: true, pyq: pyqObj });
  }

  // API: Delete PYQ
  if (pathname.startsWith("/api/admin/pyq/") && method === "DELETE") {
    const id = parseInt(pathname.replace("/api/admin/pyq/", ""), 10);
    store.pyqs = store.pyqs.filter(p => p.id !== id);
    saveData(store);
    return sendJson(res, 200, { success: true });
  }

  // API: Wipe All Curriculum
  if (pathname === "/api/admin/wipe" && method === "POST") {
    store.subjects = [];
    store.units = [];
    store.notes = [];
    store.lectures = [];
    store.pyqs = [];
    saveData(store);
    return sendJson(res, 200, { success: true });
  }

  // HTML Desktop Client
  res.writeHead(200, { "Content-Type": "text/html; charset=utf-8" });
  res.end(renderHtml());
});

server.listen(PORT, "0.0.0.0", () => {
  console.log(`AKTU StudyAI Desktop Server running on http://0.0.0.0:${PORT}`);
});

function renderHtml() {
  return `<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>AKTU StudyAI — Smart BTech Study Planner & AI Curriculum Hub</title>
  <script src="https://cdn.tailwindcss.com"></script>
  <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
  <style>
    @import url('https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700;800&display=swap');
    body { font-family: 'Plus Jakarta Sans', sans-serif; }
    .glass { background: rgba(255, 255, 255, 0.85); backdrop-filter: blur(12px); }
    .dark .glass { background: rgba(17, 24, 39, 0.85); }
  </style>
</head>
<body class="bg-slate-50 text-slate-800 min-h-screen flex flex-col">

  <!-- TOP HEADER -->
  <header class="sticky top-0 z-40 bg-white/95 border-b border-slate-200 shadow-sm backdrop-blur">
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 h-16 flex items-center justify-between">
      
      <div class="flex items-center space-x-3">
        <div class="w-10 h-10 rounded-xl bg-indigo-600 flex items-center justify-center text-white font-bold text-lg shadow-md shadow-indigo-200">
          <i class="fa-solid fa-graduation-cap"></i>
        </div>
        <div>
          <span class="font-extrabold text-lg text-slate-900 tracking-tight">AKTU <span class="text-indigo-600">StudyAI</span></span>
          <span class="hidden md:inline-block ml-2 px-2 py-0.5 text-xs font-semibold rounded-full bg-indigo-50 text-indigo-700 border border-indigo-100">BTech 2026–2027</span>
        </div>
      </div>

      <!-- Navigation Tabs (When logged in) -->
      <nav id="nav-tabs" class="hidden md:flex items-center space-x-1 font-medium text-sm">
        <button onclick="switchTab('dashboard')" class="tab-btn px-3 py-2 rounded-lg text-slate-600 hover:text-indigo-600 hover:bg-slate-100 transition" data-tab="dashboard">
          <i class="fa-solid fa-table-columns mr-1.5"></i>Dashboard
        </button>
        <button onclick="switchTab('syllabus')" class="tab-btn px-3 py-2 rounded-lg text-slate-600 hover:text-indigo-600 hover:bg-slate-100 transition" data-tab="syllabus">
          <i class="fa-solid fa-book-open mr-1.5"></i>Syllabus
        </button>
        <button onclick="switchTab('notes')" class="tab-btn px-3 py-2 rounded-lg text-slate-600 hover:text-indigo-600 hover:bg-slate-100 transition" data-tab="notes">
          <i class="fa-solid fa-file-lines mr-1.5"></i>Notes
        </button>
        <button onclick="switchTab('lectures')" class="tab-btn px-3 py-2 rounded-lg text-slate-600 hover:text-indigo-600 hover:bg-slate-100 transition" data-tab="lectures">
          <i class="fa-solid fa-video mr-1.5"></i>Lectures
        </button>
        <button onclick="switchTab('pyqs')" class="tab-btn px-3 py-2 rounded-lg text-slate-600 hover:text-indigo-600 hover:bg-slate-100 transition" data-tab="pyqs">
          <i class="fa-solid fa-clock-rotate-left mr-1.5"></i>PYQs
        </button>
        <button id="admin-tab-btn" onclick="switchTab('admin')" class="hidden tab-btn px-3 py-2 rounded-lg text-amber-700 bg-amber-50 hover:bg-amber-100 border border-amber-200 transition" data-tab="admin">
          <i class="fa-solid fa-shield-halved mr-1.5"></i>Admin Console
        </button>
      </nav>

      <!-- Right Actions -->
      <div class="flex items-center space-x-3">
        <a href="/download/apk" class="inline-flex items-center space-x-2 px-3 py-1.5 bg-emerald-600 hover:bg-emerald-700 text-white text-xs sm:text-sm font-semibold rounded-lg shadow-sm transition">
          <i class="fa-brands fa-android text-base"></i>
          <span>Download APK</span>
        </a>

        <div id="auth-section">
          <!-- Populated by JS -->
        </div>
      </div>
    </div>
  </header>

  <!-- MAIN CONTENT CONTAINER -->
  <main class="flex-1 max-w-7xl w-full mx-auto p-4 sm:p-6 lg:p-8">

    <!-- LOGIN / REGISTER VIEW (When not logged in) -->
    <div id="view-auth" class="max-w-md mx-auto my-12 bg-white rounded-2xl shadow-xl border border-slate-100 p-8">
      <div class="text-center mb-6">
        <div class="w-14 h-14 bg-indigo-50 text-indigo-600 rounded-2xl flex items-center justify-center mx-auto text-2xl mb-3 shadow-inner">
          <i class="fa-solid fa-user-lock"></i>
        </div>
        <h2 id="auth-title" class="text-2xl font-bold text-slate-900">Student & Faculty Sign In</h2>
        <p class="text-slate-500 text-sm mt-1">Everyone must log in or create an account to access the platform</p>
      </div>

      <!-- Auth Tabs: Student Login / Admin Login / Register -->
      <div class="flex border-b border-slate-200 mb-6 text-sm font-semibold">
        <button id="auth-tab-login" onclick="setAuthMode('login')" class="flex-1 py-2 text-indigo-600 border-b-2 border-indigo-600">Student Login</button>
        <button id="auth-tab-admin" onclick="setAuthMode('admin')" class="flex-1 py-2 text-slate-500 hover:text-slate-700">Faculty Admin</button>
        <button id="auth-tab-register" onclick="setAuthMode('register')" class="flex-1 py-2 text-slate-500 hover:text-slate-700">New Account</button>
      </div>

      <div id="auth-error" class="hidden mb-4 p-3 bg-red-50 border border-red-200 text-red-700 text-sm rounded-xl"></div>

      <form id="auth-form" onsubmit="handleAuthSubmit(event)" class="space-y-4">
        <div id="field-name" class="hidden">
          <label class="block text-xs font-semibold text-slate-700 uppercase mb-1">Full Name</label>
          <input type="text" id="input-fullname" class="w-full px-3.5 py-2.5 rounded-xl border border-slate-200 focus:outline-none focus:ring-2 focus:ring-indigo-500 text-sm" placeholder="e.g. Rahul Sharma">
        </div>

        <div>
          <label id="label-email" class="block text-xs font-semibold text-slate-700 uppercase mb-1">Email Address</label>
          <input type="email" id="input-email" required class="w-full px-3.5 py-2.5 rounded-xl border border-slate-200 focus:outline-none focus:ring-2 focus:ring-indigo-500 text-sm" placeholder="Enter your registered email">
        </div>

        <div>
          <label id="label-password" class="block text-xs font-semibold text-slate-700 uppercase mb-1">Password</label>
          <input type="password" id="input-password" required class="w-full px-3.5 py-2.5 rounded-xl border border-slate-200 focus:outline-none focus:ring-2 focus:ring-indigo-500 text-sm" placeholder="Enter password">
        </div>

        <div id="field-branch-sem" class="hidden grid grid-cols-2 gap-3">
          <div>
            <label class="block text-xs font-semibold text-slate-700 uppercase mb-1">Branch</label>
            <select id="input-branch" class="w-full px-3 py-2 rounded-xl border border-slate-200 text-sm focus:ring-2 focus:ring-indigo-500">
              <option value="CSE">CSE</option>
              <option value="IT">IT</option>
              <option value="AI/ML">AI/ML</option>
              <option value="ECE">ECE</option>
              <option value="EE">EE</option>
              <option value="ME">ME</option>
              <option value="CE">CE</option>
            </select>
          </div>
          <div>
            <label class="block text-xs font-semibold text-slate-700 uppercase mb-1">Semester</label>
            <select id="input-semester" class="w-full px-3 py-2 rounded-xl border border-slate-200 text-sm focus:ring-2 focus:ring-indigo-500">
              <option value="1">Sem 1</option>
              <option value="2">Sem 2</option>
              <option value="3">Sem 3</option>
              <option value="4">Sem 4</option>
              <option value="5" selected>Sem 5</option>
              <option value="6">Sem 6</option>
              <option value="7">Sem 7</option>
              <option value="8">Sem 8</option>
            </select>
          </div>
        </div>

        <button type="submit" id="auth-submit-btn" class="w-full py-3 bg-indigo-600 hover:bg-indigo-700 text-white font-semibold rounded-xl shadow-md shadow-indigo-200 transition">
          Sign In
        </button>
      </form>
    </div>

    <!-- DASHBOARD VIEW -->
    <div id="view-dashboard" class="hidden space-y-6">
      <!-- Welcome Hero Banner -->
      <div class="bg-gradient-to-r from-indigo-700 via-indigo-600 to-purple-700 rounded-3xl p-6 sm:p-8 text-white shadow-xl flex flex-col md:flex-row justify-between items-start md:items-center gap-6">
        <div>
          <span class="inline-block px-3 py-1 bg-white/20 backdrop-blur rounded-full text-xs font-semibold mb-2">BTech Study Portal</span>
          <h1 class="text-2xl sm:text-3xl font-extrabold" id="dash-greeting">Welcome back!</h1>
          <p class="text-indigo-100 text-sm sm:text-base mt-1 max-w-xl">Verified curriculum syllabus, quick notes, lectures, and question papers available in PDF and video formats.</p>
        </div>
        <div class="flex flex-wrap items-center gap-3">
          <a href="/download/apk" class="px-5 py-2.5 bg-white text-indigo-700 hover:bg-indigo-50 font-bold rounded-xl text-sm shadow transition flex items-center space-x-2">
            <i class="fa-brands fa-android text-lg text-emerald-600"></i>
            <span>Install Android App</span>
          </a>
          <button onclick="handleLogout()" class="px-4 py-2.5 bg-red-600/80 hover:bg-red-600 text-white font-semibold rounded-xl text-sm transition flex items-center space-x-2">
            <i class="fa-solid fa-arrow-right-from-bracket"></i>
            <span>Log Out</span>
          </button>
        </div>
      </div>

      <!-- Quick Stats -->
      <div class="grid grid-cols-2 md:grid-cols-4 gap-4">
        <div class="bg-white p-5 rounded-2xl border border-slate-100 shadow-sm flex items-center space-x-4">
          <div class="w-12 h-12 rounded-xl bg-blue-50 text-blue-600 flex items-center justify-center text-xl font-bold">📚</div>
          <div>
            <div class="text-2xl font-bold text-slate-800" id="stat-subjects">0</div>
            <div class="text-xs text-slate-500 font-semibold uppercase">Subjects</div>
          </div>
        </div>
        <div class="bg-white p-5 rounded-2xl border border-slate-100 shadow-sm flex items-center space-x-4">
          <div class="w-12 h-12 rounded-xl bg-emerald-50 text-emerald-600 flex items-center justify-center text-xl font-bold">📝</div>
          <div>
            <div class="text-2xl font-bold text-slate-800" id="stat-notes">0</div>
            <div class="text-xs text-slate-500 font-semibold uppercase">Study Notes</div>
          </div>
        </div>
        <div class="bg-white p-5 rounded-2xl border border-slate-100 shadow-sm flex items-center space-x-4">
          <div class="w-12 h-12 rounded-xl bg-rose-50 text-rose-600 flex items-center justify-center text-xl font-bold">🎥</div>
          <div>
            <div class="text-2xl font-bold text-slate-800" id="stat-lectures">0</div>
            <div class="text-xs text-slate-500 font-semibold uppercase">Video Lectures</div>
          </div>
        </div>
        <div class="bg-white p-5 rounded-2xl border border-slate-100 shadow-sm flex items-center space-x-4">
          <div class="w-12 h-12 rounded-xl bg-amber-50 text-amber-600 flex items-center justify-center text-xl font-bold">📑</div>
          <div>
            <div class="text-2xl font-bold text-slate-800" id="stat-pyqs">0</div>
            <div class="text-xs text-slate-500 font-semibold uppercase">PYQ Papers</div>
          </div>
        </div>
      </div>

      <!-- Quick Navigation Cards -->
      <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
        <div onclick="switchTab('syllabus')" class="bg-white p-6 rounded-2xl border border-slate-100 shadow-sm hover:shadow-md hover:border-indigo-200 transition cursor-pointer group">
          <div class="w-10 h-10 rounded-xl bg-indigo-50 text-indigo-600 flex items-center justify-center text-lg mb-3 group-hover:scale-110 transition">
            <i class="fa-solid fa-book-open"></i>
          </div>
          <h3 class="font-bold text-slate-900 group-hover:text-indigo-600 transition">Syllabus Portal</h3>
          <p class="text-slate-500 text-xs mt-1">Official unit-wise syllabus with PDF and video playlist links.</p>
        </div>

        <div onclick="switchTab('notes')" class="bg-white p-6 rounded-2xl border border-slate-100 shadow-sm hover:shadow-md hover:border-indigo-200 transition cursor-pointer group">
          <div class="w-10 h-10 rounded-xl bg-emerald-50 text-emerald-600 flex items-center justify-center text-lg mb-3 group-hover:scale-110 transition">
            <i class="fa-solid fa-file-pdf"></i>
          </div>
          <h3 class="font-bold text-slate-900 group-hover:text-emerald-600 transition">Revision Notes</h3>
          <p class="text-slate-500 text-xs mt-1">Faculty verified revision notes, formula sheets, and PDF docs.</p>
        </div>

        <div onclick="switchTab('lectures')" class="bg-white p-6 rounded-2xl border border-slate-100 shadow-sm hover:shadow-md hover:border-indigo-200 transition cursor-pointer group">
          <div class="w-10 h-10 rounded-xl bg-red-50 text-red-600 flex items-center justify-center text-lg mb-3 group-hover:scale-110 transition">
            <i class="fa-solid fa-circle-play"></i>
          </div>
          <h3 class="font-bold text-slate-900 group-hover:text-red-600 transition">Video Lectures</h3>
          <p class="text-slate-500 text-xs mt-1">Curated video lectures with companion PDF lecture slides.</p>
        </div>

        <div onclick="switchTab('pyqs')" class="bg-white p-6 rounded-2xl border border-slate-100 shadow-sm hover:shadow-md hover:border-indigo-200 transition cursor-pointer group">
          <div class="w-10 h-10 rounded-xl bg-amber-50 text-amber-600 flex items-center justify-center text-lg mb-3 group-hover:scale-110 transition">
            <i class="fa-solid fa-file-circle-check"></i>
          </div>
          <h3 class="font-bold text-slate-900 group-hover:text-amber-600 transition">Previous Papers</h3>
          <p class="text-slate-500 text-xs mt-1">Question papers and step-by-step model solution PDFs.</p>
        </div>
      </div>

      <!-- Current Enrolled Subjects Preview -->
      <div class="bg-white rounded-2xl border border-slate-100 p-6 shadow-sm">
        <div class="flex justify-between items-center mb-4">
          <h3 class="font-bold text-lg text-slate-900">Enrolled Semester Subjects</h3>
          <button onclick="switchTab('syllabus')" class="text-indigo-600 hover:text-indigo-800 text-sm font-semibold">View Full Syllabus →</button>
        </div>
        <div id="dash-subjects-list" class="space-y-3">
          <!-- Populated by JS -->
        </div>
      </div>
    </div>

    <!-- SYLLABUS VIEW -->
    <div id="view-syllabus" class="hidden space-y-6">
      <div class="flex flex-col md:flex-row justify-between items-start md:items-center gap-4 bg-white p-6 rounded-2xl border border-slate-100 shadow-sm">
        <div>
          <h2 class="text-2xl font-bold text-slate-900">BTech Curriculum & Syllabus</h2>
          <p class="text-slate-500 text-sm">Subject breakdown and unit-wise topics with PDF syllabus & video course links.</p>
        </div>
        <div class="flex flex-wrap items-center gap-2">
          <select id="syllabus-branch-filter" onchange="renderSyllabus()" class="px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-sm font-semibold text-slate-700">
            <option value="ALL">All Branches</option>
            <option value="CSE">CSE</option>
            <option value="IT">IT</option>
            <option value="AI/ML">AI/ML</option>
            <option value="ECE">ECE</option>
            <option value="EE">EE</option>
            <option value="ME">ME</option>
            <option value="CE">CE</option>
          </select>
          <select id="syllabus-sem-filter" onchange="renderSyllabus()" class="px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-sm font-semibold text-slate-700">
            <option value="ALL">All Semesters</option>
            <option value="1">Semester 1</option>
            <option value="2">Semester 2</option>
            <option value="3">Semester 3</option>
            <option value="4">Semester 4</option>
            <option value="5" selected>Semester 5</option>
            <option value="6">Semester 6</option>
            <option value="7">Semester 7</option>
            <option value="8">Semester 8</option>
          </select>
        </div>
      </div>

      <div id="syllabus-list" class="space-y-4">
        <!-- Populated by JS -->
      </div>
    </div>

    <!-- NOTES VIEW -->
    <div id="view-notes" class="hidden space-y-6">
      <div class="flex flex-col md:flex-row justify-between items-start md:items-center gap-4 bg-white p-6 rounded-2xl border border-slate-100 shadow-sm">
        <div>
          <h2 class="text-2xl font-bold text-slate-900">Study & Revision Notes</h2>
          <p class="text-slate-500 text-sm">Subject-wise handwritten notes, Quantum summaries, and formula sheets in PDF and Video form.</p>
        </div>
        <div class="flex items-center gap-2">
          <input type="text" id="notes-search" oninput="renderNotes()" placeholder="Search notes..." class="px-3.5 py-2 bg-slate-50 border border-slate-200 rounded-xl text-sm focus:ring-2 focus:ring-indigo-500">
        </div>
      </div>

      <div id="notes-list" class="grid grid-cols-1 md:grid-cols-2 gap-4">
        <!-- Populated by JS -->
      </div>
    </div>

    <!-- LECTURES VIEW -->
    <div id="view-lectures" class="hidden space-y-6">
      <div class="flex flex-col md:flex-row justify-between items-start md:items-center gap-4 bg-white p-6 rounded-2xl border border-slate-100 shadow-sm">
        <div>
          <h2 class="text-2xl font-bold text-slate-900">Video Lectures & Masterclasses</h2>
          <p class="text-slate-500 text-sm">Curated video lectures paired with companion lecture slides & notes.</p>
        </div>
      </div>

      <div id="lectures-list" class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
        <!-- Populated by JS -->
      </div>
    </div>

    <!-- PYQS VIEW -->
    <div id="view-pyqs" class="hidden space-y-6">
      <div class="flex flex-col md:flex-row justify-between items-start md:items-center gap-4 bg-white p-6 rounded-2xl border border-slate-100 shadow-sm">
        <div>
          <h2 class="text-2xl font-bold text-slate-900">Previous Year Question Papers</h2>
          <p class="text-slate-500 text-sm">Official AKTU semester examination papers and step-by-step model solutions in PDF format.</p>
        </div>
      </div>

      <div id="pyqs-list" class="space-y-4">
        <!-- Populated by JS -->
      </div>
    </div>

    <!-- ADMIN CONSOLE VIEW -->
    <div id="view-admin" class="hidden space-y-6">
      <div class="bg-amber-500 rounded-3xl p-6 sm:p-8 text-white shadow-xl flex justify-between items-center">
        <div>
          <div class="inline-flex items-center space-x-2 px-3 py-1 bg-white/20 rounded-full text-xs font-bold mb-2">
            <i class="fa-solid fa-shield-halved"></i>
            <span>Faculty Administrator Mode</span>
          </div>
          <h2 class="text-2xl sm:text-3xl font-extrabold">Curriculum Management Console</h2>
          <p class="text-amber-100 text-sm mt-1">Add, update, or delete syllabus, notes, lectures, and PYQs in PDF and Video formats.</p>
        </div>
        <button onclick="handleWipeAll()" class="px-4 py-2 bg-red-700 hover:bg-red-800 text-white font-bold rounded-xl text-xs transition">
          <i class="fa-solid fa-trash-can mr-1.5"></i>Wipe All Content
        </button>
      </div>

      <!-- Admin Actions Grid -->
      <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <button onclick="openModal('modal-add-subject')" class="p-5 bg-white border border-slate-200 hover:border-indigo-500 hover:shadow-md rounded-2xl text-left transition group">
          <div class="w-10 h-10 rounded-xl bg-indigo-50 text-indigo-600 flex items-center justify-center text-lg mb-2 group-hover:scale-110 transition">
            <i class="fa-solid fa-plus"></i>
          </div>
          <h4 class="font-bold text-slate-900 text-sm">Add Subject (PDF/Video)</h4>
          <p class="text-xs text-slate-500 mt-1">Add course with official syllabus PDF & video course link</p>
        </button>

        <button onclick="openModal('modal-add-note')" class="p-5 bg-white border border-slate-200 hover:border-emerald-500 hover:shadow-md rounded-2xl text-left transition group">
          <div class="w-10 h-10 rounded-xl bg-emerald-50 text-emerald-600 flex items-center justify-center text-lg mb-2 group-hover:scale-110 transition">
            <i class="fa-solid fa-file-circle-plus"></i>
          </div>
          <h4 class="font-bold text-slate-900 text-sm">Add Note (PDF/Video)</h4>
          <p class="text-xs text-slate-500 mt-1">Upload study note with PDF document & walkthrough video</p>
        </button>

        <button onclick="openModal('modal-add-lecture')" class="p-5 bg-white border border-slate-200 hover:border-rose-500 hover:shadow-md rounded-2xl text-left transition group">
          <div class="w-10 h-10 rounded-xl bg-rose-50 text-rose-600 flex items-center justify-center text-lg mb-2 group-hover:scale-110 transition">
            <i class="fa-solid fa-video"></i>
          </div>
          <h4 class="font-bold text-slate-900 text-sm">Add Lecture (Video/PDF)</h4>
          <p class="text-xs text-slate-500 mt-1">Upload lecture stream URL with companion notes PDF</p>
        </button>

        <button onclick="openModal('modal-add-pyq')" class="p-5 bg-white border border-slate-200 hover:border-amber-500 hover:shadow-md rounded-2xl text-left transition group">
          <div class="w-10 h-10 rounded-xl bg-amber-50 text-amber-600 flex items-center justify-center text-lg mb-2 group-hover:scale-110 transition">
            <i class="fa-solid fa-file-circle-question"></i>
          </div>
          <h4 class="font-bold text-slate-900 text-sm">Add PYQ (Paper PDF)</h4>
          <p class="text-xs text-slate-500 mt-1">Add exam paper with Question Paper & Solution PDFs</p>
        </button>
      </div>

      <!-- Current Items Table for Admin -->
      <div class="bg-white rounded-2xl border border-slate-100 p-6 shadow-sm space-y-6">
        <div>
          <h3 class="font-bold text-lg text-slate-900 mb-3">Published Subjects & Materials</h3>
          <div id="admin-summary-list" class="space-y-3">
            <!-- Populated by JS -->
          </div>
        </div>
      </div>
    </div>

  </main>

  <!-- MODALS -->
  <!-- 1. ADD SUBJECT MODAL -->
  <div id="modal-add-subject" class="hidden fixed inset-0 z-50 bg-black/50 backdrop-blur-sm flex items-center justify-center p-4">
    <div class="bg-white rounded-2xl max-w-lg w-full p-6 shadow-2xl max-h-[90vh] overflow-y-auto">
      <div class="flex justify-between items-center mb-4">
        <h3 class="font-bold text-lg text-slate-900">Add New Subject (PDF & Video)</h3>
        <button onclick="closeModal('modal-add-subject')" class="text-slate-400 hover:text-slate-600"><i class="fa-solid fa-xmark text-lg"></i></button>
      </div>
      <form onsubmit="handleSaveSubject(event)" class="space-y-3 text-sm">
        <div>
          <label class="block text-xs font-semibold text-slate-700 mb-1">Subject Code</label>
          <input type="text" id="subj-code" required placeholder="e.g. KCS-501" class="w-full px-3 py-2 border rounded-xl">
        </div>
        <div>
          <label class="block text-xs font-semibold text-slate-700 mb-1">Subject Name</label>
          <input type="text" id="subj-name" required placeholder="e.g. Database Management Systems" class="w-full px-3 py-2 border rounded-xl">
        </div>
        <div class="grid grid-cols-2 gap-3">
          <div>
            <label class="block text-xs font-semibold text-slate-700 mb-1">Branch</label>
            <select id="subj-branch" class="w-full px-3 py-2 border rounded-xl">
              <option value="CSE">CSE</option>
              <option value="IT">IT</option>
              <option value="AI/ML">AI/ML</option>
              <option value="ECE">ECE</option>
              <option value="EE">EE</option>
              <option value="ME">ME</option>
              <option value="CE">CE</option>
            </select>
          </div>
          <div>
            <label class="block text-xs font-semibold text-slate-700 mb-1">Semester</label>
            <select id="subj-sem" class="w-full px-3 py-2 border rounded-xl">
              <option value="1">Sem 1</option>
              <option value="2">Sem 2</option>
              <option value="3">Sem 3</option>
              <option value="4">Sem 4</option>
              <option value="5" selected>Sem 5</option>
              <option value="6">Sem 6</option>
              <option value="7">Sem 7</option>
              <option value="8">Sem 8</option>
            </select>
          </div>
        </div>
        <div>
          <label class="block text-xs font-semibold text-slate-700 mb-1">📄 Official Syllabus PDF URL</label>
          <input type="url" id="subj-pdf" placeholder="https://example.com/syllabus.pdf" class="w-full px-3 py-2 border rounded-xl">
        </div>
        <div>
          <label class="block text-xs font-semibold text-slate-700 mb-1">🎥 Course Video Playlist / Intro URL</label>
          <input type="url" id="subj-video" placeholder="https://youtube.com/playlist?list=..." class="w-full px-3 py-2 border rounded-xl">
        </div>
        <div>
          <label class="block text-xs font-semibold text-slate-700 mb-1">Reference Books</label>
          <textarea id="subj-books" rows="2" placeholder="Prescribed textbooks..." class="w-full px-3 py-2 border rounded-xl"></textarea>
        </div>
        <div class="flex justify-end gap-2 pt-2">
          <button type="button" onclick="closeModal('modal-add-subject')" class="px-4 py-2 border rounded-xl text-slate-600">Cancel</button>
          <button type="submit" class="px-5 py-2 bg-indigo-600 text-white font-semibold rounded-xl">Save Subject</button>
        </div>
      </form>
    </div>
  </div>

  <!-- 2. ADD NOTE MODAL -->
  <div id="modal-add-note" class="hidden fixed inset-0 z-50 bg-black/50 backdrop-blur-sm flex items-center justify-center p-4">
    <div class="bg-white rounded-2xl max-w-lg w-full p-6 shadow-2xl max-h-[90vh] overflow-y-auto">
      <div class="flex justify-between items-center mb-4">
        <h3 class="font-bold text-lg text-slate-900">Add Study Note (PDF & Video)</h3>
        <button onclick="closeModal('modal-add-note')" class="text-slate-400 hover:text-slate-600"><i class="fa-solid fa-xmark text-lg"></i></button>
      </div>
      <form onsubmit="handleSaveNote(event)" class="space-y-3 text-sm">
        <div class="grid grid-cols-2 gap-3">
          <div>
            <label class="block text-xs font-semibold text-slate-700 mb-1">Subject Code</label>
            <input type="text" id="note-code" required placeholder="e.g. KCS-501" class="w-full px-3 py-2 border rounded-xl">
          </div>
          <div>
            <label class="block text-xs font-semibold text-slate-700 mb-1">Unit Number</label>
            <input type="number" id="note-unit" min="1" max="5" value="1" required class="w-full px-3 py-2 border rounded-xl">
          </div>
        </div>
        <div>
          <label class="block text-xs font-semibold text-slate-700 mb-1">Note Title</label>
          <input type="text" id="note-title" required placeholder="e.g. Relational Algebra & ER Diagrams" class="w-full px-3 py-2 border rounded-xl">
        </div>
        <div>
          <label class="block text-xs font-semibold text-slate-700 mb-1">📄 PDF Document File / URL</label>
          <input type="url" id="note-pdf" placeholder="https://example.com/notes.pdf" class="w-full px-3 py-2 border rounded-xl">
        </div>
        <div>
          <label class="block text-xs font-semibold text-slate-700 mb-1">🎥 Video Walkthrough / Explanation URL</label>
          <input type="url" id="note-video" placeholder="https://youtube.com/watch?v=..." class="w-full px-3 py-2 border rounded-xl">
        </div>
        <div>
          <label class="block text-xs font-semibold text-slate-700 mb-1">Summary Points</label>
          <textarea id="note-summary" rows="2" placeholder="Key takeaways..." class="w-full px-3 py-2 border rounded-xl"></textarea>
        </div>
        <div>
          <label class="block text-xs font-semibold text-slate-700 mb-1">Detailed Content</label>
          <textarea id="note-content" rows="4" placeholder="Full note text..." class="w-full px-3 py-2 border rounded-xl"></textarea>
        </div>
        <div class="flex justify-end gap-2 pt-2">
          <button type="button" onclick="closeModal('modal-add-note')" class="px-4 py-2 border rounded-xl text-slate-600">Cancel</button>
          <button type="submit" class="px-5 py-2 bg-emerald-600 text-white font-semibold rounded-xl">Save Note</button>
        </div>
      </form>
    </div>
  </div>

  <!-- 3. ADD LECTURE MODAL -->
  <div id="modal-add-lecture" class="hidden fixed inset-0 z-50 bg-black/50 backdrop-blur-sm flex items-center justify-center p-4">
    <div class="bg-white rounded-2xl max-w-lg w-full p-6 shadow-2xl max-h-[90vh] overflow-y-auto">
      <div class="flex justify-between items-center mb-4">
        <h3 class="font-bold text-lg text-slate-900">Add Video Lecture (Video & PDF)</h3>
        <button onclick="closeModal('modal-add-lecture')" class="text-slate-400 hover:text-slate-600"><i class="fa-solid fa-xmark text-lg"></i></button>
      </div>
      <form onsubmit="handleSaveLecture(event)" class="space-y-3 text-sm">
        <div class="grid grid-cols-2 gap-3">
          <div>
            <label class="block text-xs font-semibold text-slate-700 mb-1">Subject Code</label>
            <input type="text" id="lec-code" required placeholder="e.g. KCS-501" class="w-full px-3 py-2 border rounded-xl">
          </div>
          <div>
            <label class="block text-xs font-semibold text-slate-700 mb-1">Unit Number</label>
            <input type="number" id="lec-unit" min="1" max="5" value="1" required class="w-full px-3 py-2 border rounded-xl">
          </div>
        </div>
        <div>
          <label class="block text-xs font-semibold text-slate-700 mb-1">Topic Title</label>
          <input type="text" id="lec-title" required placeholder="e.g. Normalization 1NF to BCNF with Solved Numericals" class="w-full px-3 py-2 border rounded-xl">
        </div>
        <div>
          <label class="block text-xs font-semibold text-slate-700 mb-1">🎥 Video URL (YouTube / MP4 / Stream)</label>
          <input type="url" id="lec-video" required placeholder="https://youtube.com/watch?v=..." class="w-full px-3 py-2 border rounded-xl">
        </div>
        <div>
          <label class="block text-xs font-semibold text-slate-700 mb-1">📄 Companion PDF Notes URL</label>
          <input type="url" id="lec-pdf" placeholder="https://example.com/slides.pdf" class="w-full px-3 py-2 border rounded-xl">
        </div>
        <div class="grid grid-cols-2 gap-3">
          <div>
            <label class="block text-xs font-semibold text-slate-700 mb-1">Faculty / Channel</label>
            <input type="text" id="lec-channel" placeholder="e.g. Gate Smashers / Prof. Sharma" class="w-full px-3 py-2 border rounded-xl">
          </div>
          <div>
            <label class="block text-xs font-semibold text-slate-700 mb-1">Duration</label>
            <input type="text" id="lec-duration" placeholder="e.g. 45 mins" class="w-full px-3 py-2 border rounded-xl">
          </div>
        </div>
        <div class="flex justify-end gap-2 pt-2">
          <button type="button" onclick="closeModal('modal-add-lecture')" class="px-4 py-2 border rounded-xl text-slate-600">Cancel</button>
          <button type="submit" class="px-5 py-2 bg-rose-600 text-white font-semibold rounded-xl">Save Lecture</button>
        </div>
      </form>
    </div>
  </div>

  <!-- 4. ADD PYQ MODAL -->
  <div id="modal-add-pyq" class="hidden fixed inset-0 z-50 bg-black/50 backdrop-blur-sm flex items-center justify-center p-4">
    <div class="bg-white rounded-2xl max-w-lg w-full p-6 shadow-2xl max-h-[90vh] overflow-y-auto">
      <div class="flex justify-between items-center mb-4">
        <h3 class="font-bold text-lg text-slate-900">Add PYQ Exam Paper (PDF)</h3>
        <button onclick="closeModal('modal-add-pyq')" class="text-slate-400 hover:text-slate-600"><i class="fa-solid fa-xmark text-lg"></i></button>
      </div>
      <form onsubmit="handleSavePyq(event)" class="space-y-3 text-sm">
        <div class="grid grid-cols-2 gap-3">
          <div>
            <label class="block text-xs font-semibold text-slate-700 mb-1">Subject Code</label>
            <input type="text" id="pyq-code" required placeholder="e.g. KCS-501" class="w-full px-3 py-2 border rounded-xl">
          </div>
          <div>
            <label class="block text-xs font-semibold text-slate-700 mb-1">Exam Year</label>
            <input type="number" id="pyq-year" value="2024" required class="w-full px-3 py-2 border rounded-xl">
          </div>
        </div>
        <div>
          <label class="block text-xs font-semibold text-slate-700 mb-1">Question Statement / Paper Title</label>
          <textarea id="pyq-question" rows="3" required placeholder="State and explain the Armstrong's axioms..." class="w-full px-3 py-2 border rounded-xl"></textarea>
        </div>
        <div>
          <label class="block text-xs font-semibold text-slate-700 mb-1">📄 Question Paper PDF URL</label>
          <input type="url" id="pyq-pdf" placeholder="https://example.com/question_paper_2024.pdf" class="w-full px-3 py-2 border rounded-xl">
        </div>
        <div>
          <label class="block text-xs font-semibold text-slate-700 mb-1">📄 Model Solution PDF URL</label>
          <input type="url" id="pyq-sol-pdf" placeholder="https://example.com/solution_2024.pdf" class="w-full px-3 py-2 border rounded-xl">
        </div>
        <div>
          <label class="block text-xs font-semibold text-slate-700 mb-1">Step-by-Step Solution</label>
          <textarea id="pyq-sol-text" rows="3" placeholder="Model answers and marking scheme..." class="w-full px-3 py-2 border rounded-xl"></textarea>
        </div>
        <div class="flex justify-end gap-2 pt-2">
          <button type="button" onclick="closeModal('modal-add-pyq')" class="px-4 py-2 border rounded-xl text-slate-600">Cancel</button>
          <button type="submit" class="px-5 py-2 bg-amber-600 text-white font-semibold rounded-xl">Save PYQ</button>
        </div>
      </form>
    </div>
  </div>

  <!-- APPLICATION STATE & LOGIC -->
  <script>
    let currentUser = null;
    let appData = { subjects: [], units: [], notes: [], lectures: [], pyqs: [] };
    let currentAuthMode = 'login'; // 'login', 'admin', 'register'

    async function init() {
      // Check stored user session
      const savedUser = localStorage.getItem("aktu_user");
      if (savedUser) {
        try {
          currentUser = JSON.parse(savedUser);
        } catch (e) {}
      }

      await fetchCurriculumData();
      updateAuthUI();
    }

    async function fetchCurriculumData() {
      try {
        const res = await fetch("/api/data");
        if (res.ok) {
          appData = await res.json();
          renderStats();
          renderDashboardSubjects();
          renderSyllabus();
          renderNotes();
          renderLectures();
          renderPyqs();
          renderAdminSummary();
        }
      } catch (e) {
        console.error("Failed to load curriculum:", e);
      }
    }

    function setAuthMode(mode) {
      currentAuthMode = mode;
      const title = document.getElementById("auth-title");
      const btn = document.getElementById("auth-submit-btn");
      const err = document.getElementById("auth-error");
      err.classList.add("hidden");

      document.getElementById("auth-tab-login").className = "flex-1 py-2 text-slate-500 hover:text-slate-700";
      document.getElementById("auth-tab-admin").className = "flex-1 py-2 text-slate-500 hover:text-slate-700";
      document.getElementById("auth-tab-register").className = "flex-1 py-2 text-slate-500 hover:text-slate-700";

      document.getElementById("field-name").classList.add("hidden");
      document.getElementById("field-branch-sem").classList.add("hidden");

      // Reset values
      document.getElementById("input-email").value = "";
      document.getElementById("input-password").value = "";

      if (mode === 'login') {
        document.getElementById("auth-tab-login").className = "flex-1 py-2 text-indigo-600 border-b-2 border-indigo-600";
        title.textContent = "Student Sign In";
        btn.textContent = "Sign In as Student";
        btn.className = "w-full py-3 bg-indigo-600 hover:bg-indigo-700 text-white font-semibold rounded-xl shadow-md transition";
      } else if (mode === 'admin') {
        document.getElementById("auth-tab-admin").className = "flex-1 py-2 text-amber-600 border-b-2 border-amber-600";
        title.textContent = "Faculty Administrator Sign In";
        btn.textContent = "Sign In as Administrator";
        btn.className = "w-full py-3 bg-amber-600 hover:bg-amber-700 text-white font-semibold rounded-xl shadow-md transition";
      } else if (mode === 'register') {
        document.getElementById("auth-tab-register").className = "flex-1 py-2 text-purple-600 border-b-2 border-purple-600";
        title.textContent = "Create Student Account";
        btn.textContent = "Create Account";
        btn.className = "w-full py-3 bg-purple-600 hover:bg-purple-700 text-white font-semibold rounded-xl shadow-md transition";
        document.getElementById("field-name").classList.remove("hidden");
        document.getElementById("field-branch-sem").classList.remove("hidden");
      }
    }

    async function handleAuthSubmit(e) {
      e.preventDefault();
      const err = document.getElementById("auth-error");
      err.classList.add("hidden");

      const email = document.getElementById("input-email").value.trim();
      const password = document.getElementById("input-password").value.trim();

      if (currentAuthMode === 'register') {
        const fullName = document.getElementById("input-fullname").value.trim();
        const branch = document.getElementById("input-branch").value;
        const semester = document.getElementById("input-semester").value;

        try {
          const res = await fetch("/api/register", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ fullName, email, password, branch, semester })
          });
          const data = await res.json();
          if (data.success) {
            currentUser = data.user;
            localStorage.setItem("aktu_user", JSON.stringify(currentUser));
            updateAuthUI();
          } else {
            err.textContent = data.message || "Registration failed.";
            err.classList.remove("hidden");
          }
        } catch (e) {
          err.textContent = "Server error. Please try again.";
          err.classList.remove("hidden");
        }
      } else {
        try {
          const res = await fetch("/api/login", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ email, password })
          });
          const data = await res.json();
          if (data.success) {
            currentUser = data.user;
            localStorage.setItem("aktu_user", JSON.stringify(currentUser));
            updateAuthUI();
          } else {
            err.textContent = data.message || "Invalid credentials.";
            err.classList.remove("hidden");
          }
        } catch (e) {
          err.textContent = "Server error. Please try again.";
          err.classList.remove("hidden");
        }
      }
    }

    function handleLogout() {
      currentUser = null;
      localStorage.removeItem("aktu_user");
      updateAuthUI();
    }

    function updateAuthUI() {
      const authSection = document.getElementById("auth-section");
      const navTabs = document.getElementById("nav-tabs");
      const adminBtn = document.getElementById("admin-tab-btn");
      const viewAuth = document.getElementById("view-auth");

      if (currentUser) {
        viewAuth.classList.add("hidden");
        navTabs.classList.remove("hidden");

        authSection.innerHTML = \`
          <div class="flex items-center space-x-2">
            <span class="hidden sm:inline-block text-xs font-semibold px-2.5 py-1 bg-slate-100 rounded-full text-slate-700">
              \${currentUser.isAdmin ? '👑 Admin' : '🎓 ' + currentUser.fullName}
            </span>
            <button onclick="handleLogout()" title="Log Out" class="px-3 py-1.5 bg-slate-100 hover:bg-red-50 text-slate-600 hover:text-red-600 rounded-lg text-xs font-bold transition flex items-center space-x-1">
              <i class="fa-solid fa-arrow-right-from-bracket"></i>
              <span>Logout</span>
            </button>
          </div>
        \`;

        if (currentUser.isAdmin) {
          adminBtn.classList.remove("hidden");
        } else {
          adminBtn.classList.add("hidden");
        }

        switchTab('dashboard');
      } else {
        viewAuth.classList.remove("hidden");
        navTabs.classList.add("hidden");
        authSection.innerHTML = \`
          <button onclick="setAuthMode('login')" class="px-4 py-1.5 bg-indigo-600 hover:bg-indigo-700 text-white rounded-lg text-xs sm:text-sm font-semibold transition">
            Sign In
          </button>
        \`;
        hideAllViews();
        viewAuth.classList.remove("hidden");
      }
    }

    function hideAllViews() {
      ['view-auth', 'view-dashboard', 'view-syllabus', 'view-notes', 'view-lectures', 'view-pyqs', 'view-admin'].forEach(id => {
        document.getElementById(id).classList.add("hidden");
      });
      document.querySelectorAll(".tab-btn").forEach(btn => {
        btn.classList.remove("text-indigo-600", "bg-slate-100");
      });
    }

    function switchTab(tabId) {
      if (!currentUser) return;
      hideAllViews();
      document.getElementById('view-' + tabId).classList.remove("hidden");
      const activeBtn = document.querySelector(\`[data-tab="\${tabId}"]\`);
      if (activeBtn) {
        activeBtn.classList.add("text-indigo-600", "bg-slate-100");
      }

      if (tabId === 'dashboard') {
        document.getElementById("dash-greeting").textContent = \`Welcome, \${currentUser.fullName}!\`;
      }
    }

    function renderStats() {
      document.getElementById("stat-subjects").textContent = appData.subjects.length;
      document.getElementById("stat-notes").textContent = appData.notes.length;
      document.getElementById("stat-lectures").textContent = appData.lectures.length;
      document.getElementById("stat-pyqs").textContent = appData.pyqs.length;
    }

    function renderDashboardSubjects() {
      const container = document.getElementById("dash-subjects-list");
      if (!appData.subjects || appData.subjects.length === 0) {
        container.innerHTML = \`
          <div class="text-center py-8 text-slate-400">
            <i class="fa-solid fa-folder-open text-3xl mb-2"></i>
            <p class="text-sm font-medium">No subjects published yet.</p>
            <p class="text-xs text-slate-400 mt-1">Subjects added by faculty will appear here.</p>
          </div>
        \`;
        return;
      }

      container.innerHTML = appData.subjects.slice(0, 4).map(s => \`
        <div class="p-4 bg-slate-50 hover:bg-slate-100 rounded-xl flex items-center justify-between transition">
          <div>
            <div class="flex items-center space-x-2">
              <span class="px-2 py-0.5 bg-indigo-100 text-indigo-700 text-xs font-bold rounded">\${s.subjectCode}</span>
              <span class="text-xs text-slate-500 font-semibold">\${s.credits} Credits • Sem \${s.semester}</span>
            </div>
            <h4 class="font-bold text-slate-900 text-sm mt-1">\${s.subjectName}</h4>
          </div>
          <div class="flex items-center space-x-2">
            \${s.pdfUrl ? \`<a href="\${s.pdfUrl}" target="_blank" class="px-2.5 py-1 bg-white border border-slate-200 text-slate-700 hover:text-indigo-600 rounded-lg text-xs font-semibold flex items-center space-x-1"><i class="fa-solid fa-file-pdf text-red-500"></i><span>PDF</span></a>\` : ''}
            \${s.videoUrl ? \`<a href="\${s.videoUrl}" target="_blank" class="px-2.5 py-1 bg-white border border-slate-200 text-slate-700 hover:text-indigo-600 rounded-lg text-xs font-semibold flex items-center space-x-1"><i class="fa-solid fa-play text-red-500"></i><span>Video</span></a>\` : ''}
          </div>
        </div>
      \`).join('');
    }

    function renderSyllabus() {
      const container = document.getElementById("syllabus-list");
      const branch = document.getElementById("syllabus-branch-filter").value;
      const sem = document.getElementById("syllabus-sem-filter").value;

      let filtered = appData.subjects;
      if (branch !== 'ALL') filtered = filtered.filter(s => s.branchCode === branch);
      if (sem !== 'ALL') filtered = filtered.filter(s => s.semester.toString() === sem);

      if (filtered.length === 0) {
        container.innerHTML = \`
          <div class="bg-white rounded-2xl p-12 text-center border border-slate-100">
            <i class="fa-solid fa-book-open text-4xl text-slate-300 mb-3"></i>
            <h3 class="font-bold text-slate-700">No Syllabus Uploaded Yet</h3>
            <p class="text-xs text-slate-500 mt-1 max-w-sm mx-auto">Faculty / Admin has not uploaded syllabus for this semester yet. Check back soon or add it via Admin Console.</p>
          </div>
        \`;
        return;
      }

      container.innerHTML = filtered.map(s => {
        const units = appData.units.filter(u => u.subjectId === s.id || u.subjectCode === s.subjectCode);
        return \`
          <div class="bg-white rounded-2xl border border-slate-100 p-6 shadow-sm hover:shadow transition">
            <div class="flex flex-col md:flex-row justify-between items-start md:items-center gap-4 border-b border-slate-100 pb-4">
              <div>
                <div class="flex items-center space-x-2">
                  <span class="px-2.5 py-1 bg-indigo-50 text-indigo-700 font-bold text-xs rounded-lg">\${s.subjectCode}</span>
                  <span class="px-2 py-0.5 bg-slate-100 text-slate-600 font-semibold text-xs rounded">\${s.branchCode} • Sem \${s.semester}</span>
                  <span class="text-xs text-slate-400 font-semibold">\${s.credits} Credits</span>
                </div>
                <h3 class="text-xl font-bold text-slate-900 mt-2">\${s.subjectName}</h3>
                <p class="text-xs text-slate-500 mt-0.5">\${s.category}</p>
              </div>
              <div class="flex items-center gap-2">
                \${s.pdfUrl ? \`<a href="\${s.pdfUrl}" target="_blank" class="px-3.5 py-1.5 bg-red-50 text-red-700 border border-red-200 rounded-xl text-xs font-bold hover:bg-red-100 transition flex items-center space-x-1.5"><i class="fa-solid fa-file-pdf"></i><span>Syllabus PDF</span></a>\` : ''}
                \${s.videoUrl ? \`<a href="\${s.videoUrl}" target="_blank" class="px-3.5 py-1.5 bg-purple-50 text-purple-700 border border-purple-200 rounded-xl text-xs font-bold hover:bg-purple-100 transition flex items-center space-x-1.5"><i class="fa-solid fa-circle-play"></i><span>Course Video</span></a>\` : ''}
              </div>
            </div>

            <!-- Units Preview -->
            <div class="mt-4 space-y-2">
              <h4 class="text-xs font-bold uppercase text-slate-400">Unit-Wise Breakdown:</h4>
              \${units.length === 0 ? '<p class="text-xs text-slate-400 italic">No specific units configured yet.</p>' : units.map(u => \`
                <div class="p-3 bg-slate-50 rounded-xl text-xs flex justify-between items-center">
                  <div>
                    <span class="font-bold text-slate-800">Unit \${u.unitNumber}: \${u.unitTitle}</span>
                    <p class="text-slate-500 mt-0.5 text-[11px]">\${u.topics || 'Standard AKTU curriculum topics'}</p>
                  </div>
                  <div class="flex items-center space-x-2">
                    \${u.pdfUrl ? \`<a href="\${u.pdfUrl}" target="_blank" class="text-indigo-600 hover:underline font-semibold"><i class="fa-solid fa-file-pdf mr-1"></i>Notes</a>\` : ''}
                    \${u.videoUrl ? \`<a href="\${u.videoUrl}" target="_blank" class="text-rose-600 hover:underline font-semibold"><i class="fa-solid fa-play mr-1"></i>Video</a>\` : ''}
                  </div>
                </div>
              \`).join('')}
            </div>
          </div>
        \`;
      }).join('');
    }

    function renderNotes() {
      const container = document.getElementById("notes-list");
      const q = (document.getElementById("notes-search").value || "").toLowerCase();

      let filtered = appData.notes;
      if (q) {
        filtered = filtered.filter(n => n.title.toLowerCase().includes(q) || n.subjectCode.toLowerCase().includes(q) || n.content.toLowerCase().includes(q));
      }

      if (filtered.length === 0) {
        container.innerHTML = \`
          <div class="col-span-full bg-white rounded-2xl p-12 text-center border border-slate-100">
            <i class="fa-solid fa-file-lines text-4xl text-slate-300 mb-3"></i>
            <h3 class="font-bold text-slate-700">No Notes Available Yet</h3>
            <p class="text-xs text-slate-500 mt-1 max-w-sm mx-auto">Faculty has not uploaded notes yet. Notes with PDF and Video links will appear here.</p>
          </div>
        \`;
        return;
      }

      container.innerHTML = filtered.map(n => \`
        <div class="bg-white rounded-2xl border border-slate-100 p-6 shadow-sm flex flex-col justify-between hover:shadow transition">
          <div>
            <div class="flex justify-between items-start">
              <span class="px-2.5 py-1 bg-emerald-50 text-emerald-700 font-bold text-xs rounded-lg">\${n.subjectCode} • Unit \${n.unitNumber}</span>
              <span class="text-xs font-semibold text-slate-400">\${n.noteType}</span>
            </div>
            <h3 class="text-lg font-bold text-slate-900 mt-3">\${n.title}</h3>
            \${n.summary ? \`<p class="text-xs text-slate-600 mt-2 line-clamp-2">\${n.summary}</p>\` : ''}
          </div>

          <div class="mt-6 pt-4 border-t border-slate-100 flex items-center justify-between">
            <span class="text-xs text-slate-400">By \${n.author}</span>
            <div class="flex items-center space-x-2">
              \${n.pdfUrl ? \`<a href="\${n.pdfUrl}" target="_blank" class="px-3 py-1 bg-red-50 text-red-700 border border-red-200 rounded-lg text-xs font-bold hover:bg-red-100 transition flex items-center space-x-1"><i class="fa-solid fa-file-pdf"></i><span>PDF</span></a>\` : ''}
              \${n.videoUrl ? \`<a href="\${n.videoUrl}" target="_blank" class="px-3 py-1 bg-indigo-50 text-indigo-700 border border-indigo-200 rounded-lg text-xs font-bold hover:bg-indigo-100 transition flex items-center space-x-1"><i class="fa-solid fa-play"></i><span>Video</span></a>\` : ''}
            </div>
          </div>
        </div>
      \`).join('');
    }

    function renderLectures() {
      const container = document.getElementById("lectures-list");
      if (appData.lectures.length === 0) {
        container.innerHTML = \`
          <div class="col-span-full bg-white rounded-2xl p-12 text-center border border-slate-100">
            <i class="fa-solid fa-video text-4xl text-slate-300 mb-3"></i>
            <h3 class="font-bold text-slate-700">No Lectures Uploaded Yet</h3>
            <p class="text-xs text-slate-500 mt-1 max-w-sm mx-auto">Video lectures with companion notes will appear here once published.</p>
          </div>
        \`;
        return;
      }

      container.innerHTML = appData.lectures.map(l => \`
        <div class="bg-white rounded-2xl border border-slate-100 p-5 shadow-sm hover:shadow transition flex flex-col justify-between">
          <div>
            <div class="flex justify-between items-center text-xs">
              <span class="px-2 py-0.5 bg-rose-50 text-rose-700 font-bold rounded">\${l.subjectCode} • Unit \${l.unitNumber}</span>
              <span class="text-slate-400 font-medium">⏱️ \${l.duration}</span>
            </div>
            <h4 class="font-bold text-slate-900 text-base mt-3 line-clamp-2">\${l.topicTitle}</h4>
            <p class="text-xs text-slate-500 mt-1"><i class="fa-solid fa-user-tie mr-1"></i>\${l.channelName} • \${l.language}</p>
          </div>

          <div class="mt-5 pt-3 border-t border-slate-100 flex items-center justify-between">
            \${l.pdfNotesUrl ? \`<a href="\${l.pdfNotesUrl}" target="_blank" class="text-xs text-slate-600 hover:text-indigo-600 font-semibold"><i class="fa-solid fa-file-pdf text-red-500 mr-1"></i>PDF Notes</a>\` : '<span></span>'}
            <a href="\${l.videoUrl}" target="_blank" class="px-3 py-1.5 bg-red-600 hover:bg-red-700 text-white rounded-lg text-xs font-bold transition flex items-center space-x-1.5">
              <i class="fa-solid fa-play text-[10px]"></i>
              <span>Watch</span>
            </a>
          </div>
        </div>
      \`).join('');
    }

    function renderPyqs() {
      const container = document.getElementById("pyqs-list");
      if (appData.pyqs.length === 0) {
        container.innerHTML = \`
          <div class="bg-white rounded-2xl p-12 text-center border border-slate-100">
            <i class="fa-solid fa-clock-rotate-left text-4xl text-slate-300 mb-3"></i>
            <h3 class="font-bold text-slate-700">No PYQ Papers Uploaded Yet</h3>
            <p class="text-xs text-slate-500 mt-1 max-w-sm mx-auto">Previous year papers and model answers will appear here once uploaded by the admin.</p>
          </div>
        \`;
        return;
      }

      container.innerHTML = appData.pyqs.map(p => \`
        <div class="bg-white rounded-2xl border border-slate-100 p-6 shadow-sm hover:shadow transition">
          <div class="flex justify-between items-start">
            <div class="flex items-center space-x-2">
              <span class="px-2.5 py-1 bg-amber-50 text-amber-700 font-bold text-xs rounded-lg">\${p.subjectCode} • \${p.year}</span>
              <span class="px-2 py-0.5 bg-slate-100 text-slate-600 text-xs font-semibold rounded">\${p.section}</span>
              <span class="text-xs text-slate-400 font-semibold">\${p.marks} Marks</span>
            </div>
          </div>
          <p class="font-semibold text-slate-900 text-base mt-3">\${p.questionText}</p>
          
          <div class="mt-4 pt-4 border-t border-slate-100 flex items-center justify-between flex-wrap gap-2">
            <div class="flex items-center space-x-2">
              \${p.pdfUrl ? \`<a href="\${p.pdfUrl}" target="_blank" class="px-3 py-1.5 bg-red-50 text-red-700 border border-red-200 rounded-lg text-xs font-bold hover:bg-red-100 transition flex items-center space-x-1.5"><i class="fa-solid fa-file-pdf"></i><span>Question Paper PDF</span></a>\` : ''}
              \${p.solutionPdfUrl ? \`<a href="\${p.solutionPdfUrl}" target="_blank" class="px-3 py-1.5 bg-emerald-50 text-emerald-700 border border-emerald-200 rounded-lg text-xs font-bold hover:bg-emerald-100 transition flex items-center space-x-1.5"><i class="fa-solid fa-file-circle-check"></i><span>Solution PDF</span></a>\` : ''}
            </div>
            \${p.solution ? \`<button onclick="alert('Solution Preview:\\\n\\\n' + decodeURIComponent('\${encodeURIComponent(p.solution)}'))" class="text-xs text-indigo-600 font-bold hover:underline">View Text Solution →</button>\` : ''}
          </div>
        </div>
      \`).join('');
    }

    function renderAdminSummary() {
      const container = document.getElementById("admin-summary-list");
      if (appData.subjects.length === 0 && appData.notes.length === 0 && appData.lectures.length === 0 && appData.pyqs.length === 0) {
        container.innerHTML = '<p class="text-sm text-slate-400 py-4 text-center">No materials currently in database. Click any button above to add syllabus, notes, lectures, or PYQs.</p>';
        return;
      }

      container.innerHTML = \`
        <div class="space-y-4">
          <h4 class="font-bold text-xs uppercase text-slate-400">Subjects (\${appData.subjects.length}):</h4>
          \${appData.subjects.map(s => \`
            <div class="p-3 bg-slate-50 rounded-xl flex justify-between items-center text-xs">
              <div>
                <span class="font-bold text-slate-900">\${s.subjectCode}: \${s.subjectName}</span>
                <span class="text-slate-400 ml-2">(Sem \${s.semester} • \${s.branchCode})</span>
              </div>
              <button onclick="handleDeleteSubject('\${s.id}')" class="text-red-600 hover:text-red-800 font-bold px-2 py-1"><i class="fa-solid fa-trash mr-1"></i>Delete</button>
            </div>
          \`).join('')}

          <h4 class="font-bold text-xs uppercase text-slate-400 mt-4">Notes (\${appData.notes.length}):</h4>
          \${appData.notes.map(n => \`
            <div class="p-3 bg-slate-50 rounded-xl flex justify-between items-center text-xs">
              <div>
                <span class="font-bold text-slate-900">\${n.subjectCode} U\${n.unitNumber}: \${n.title}</span>
              </div>
              <button onclick="handleDeleteNote(\${n.id})" class="text-red-600 hover:text-red-800 font-bold px-2 py-1"><i class="fa-solid fa-trash mr-1"></i>Delete</button>
            </div>
          \`).join('')}
        </div>
      \`;
    }

    // Modal controls
    function openModal(id) { document.getElementById(id).classList.remove("hidden"); }
    function closeModal(id) { document.getElementById(id).classList.add("hidden"); }

    // Admin handlers
    async function handleSaveSubject(e) {
      e.preventDefault();
      const subject = {
        subjectCode: document.getElementById("subj-code").value.trim(),
        subjectName: document.getElementById("subj-name").value.trim(),
        branchCode: document.getElementById("subj-branch").value,
        semester: document.getElementById("subj-sem").value,
        pdfUrl: document.getElementById("subj-pdf").value.trim(),
        videoUrl: document.getElementById("subj-video").value.trim(),
        referenceBooks: document.getElementById("subj-books").value.trim(),
        units: []
      };

      const res = await fetch("/api/admin/subject", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(subject)
      });
      if (res.ok) {
        closeModal("modal-add-subject");
        await fetchCurriculumData();
      }
    }

    async function handleDeleteSubject(id) {
      if (!confirm("Are you sure you want to delete this subject?")) return;
      await fetch("/api/admin/subject/" + id, { method: "DELETE" });
      await fetchCurriculumData();
    }

    async function handleSaveNote(e) {
      e.preventDefault();
      const note = {
        subjectCode: document.getElementById("note-code").value.trim(),
        unitNumber: document.getElementById("note-unit").value,
        title: document.getElementById("note-title").value.trim(),
        pdfUrl: document.getElementById("note-pdf").value.trim(),
        videoUrl: document.getElementById("note-video").value.trim(),
        summary: document.getElementById("note-summary").value.trim(),
        content: document.getElementById("note-content").value.trim()
      };

      const res = await fetch("/api/admin/note", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(note)
      });
      if (res.ok) {
        closeModal("modal-add-note");
        await fetchCurriculumData();
      }
    }

    async function handleDeleteNote(id) {
      if (!confirm("Are you sure you want to delete this note?")) return;
      await fetch("/api/admin/note/" + id, { method: "DELETE" });
      await fetchCurriculumData();
    }

    async function handleSaveLecture(e) {
      e.preventDefault();
      const lecture = {
        subjectCode: document.getElementById("lec-code").value.trim(),
        unitNumber: document.getElementById("lec-unit").value,
        topicTitle: document.getElementById("lec-title").value.trim(),
        videoUrl: document.getElementById("lec-video").value.trim(),
        pdfNotesUrl: document.getElementById("lec-pdf").value.trim(),
        channelName: document.getElementById("lec-channel").value.trim() || "Academic Faculty",
        duration: document.getElementById("lec-duration").value.trim() || "35 mins"
      };

      const res = await fetch("/api/admin/lecture", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(lecture)
      });
      if (res.ok) {
        closeModal("modal-add-lecture");
        await fetchCurriculumData();
      }
    }

    async function handleSavePyq(e) {
      e.preventDefault();
      const pyq = {
        subjectCode: document.getElementById("pyq-code").value.trim(),
        year: document.getElementById("pyq-year").value,
        questionText: document.getElementById("pyq-question").value.trim(),
        pdfUrl: document.getElementById("pyq-pdf").value.trim(),
        solutionPdfUrl: document.getElementById("pyq-sol-pdf").value.trim(),
        solution: document.getElementById("pyq-sol-text").value.trim()
      };

      const res = await fetch("/api/admin/pyq", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(pyq)
      });
      if (res.ok) {
        closeModal("modal-add-pyq");
        await fetchCurriculumData();
      }
    }

    async function handleWipeAll() {
      if (!confirm("Are you sure you want to wipe all curriculum data? This cannot be undone.")) return;
      await fetch("/api/admin/wipe", { method: "POST" });
      await fetchCurriculumData();
    }

    // Run on startup
    window.addEventListener("DOMContentLoaded", init);
  </script>
</body>
</html>`;
}
