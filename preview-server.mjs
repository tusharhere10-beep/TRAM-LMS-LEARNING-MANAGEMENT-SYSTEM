/**
 * Zero-dependency Node.js Interactive Preview Server for AI Studio (Port 3000).
 * Serves the exact CSS3 & JS assets from src/main/webapp/ and mirrors all Java Servlet
 * routes so the Online LMS UI and Review 2 deliverables can be previewed live in-browser.
 *
 * NOTE: This file is strictly for the AI Studio web preview environment and is excluded
 * from the standalone Java/Maven/Tomcat/MySQL deliverable ZIP archive.
 */

import http from 'node:http';
import fs from 'node:fs';
import path from 'node:path';
import crypto from 'node:crypto';
import { URL } from 'node:url';

const PORT = Number(process.env.PORT) || 3000;
const ROOT = process.cwd();
const WEBAPP_DIR = path.join(ROOT, 'src', 'main', 'webapp');

// In-memory preview store mirroring database/lms_database.sql seed catalog
let nextUserId = 1;
let nextCourseId = 7;
let nextEnrollmentId = 1;
let nextContentId = 8;

const users = []; // No hardcoded credentials; students register via /register and first admin configures via /setup-admin

const courses = [
  {
    id: 1,
    courseName: 'Core Java & Object-Oriented Programming',
    description: 'Master Java fundamentals, OOP principles, collections framework, exception handling, and multithreading with hands-on console and web exercises.',
    instructor: 'Prof. R. K. Sharma',
    duration: '8 Weeks',
    category: 'Programming',
    level: 'Beginner',
    status: 'ACTIVE'
  },
  {
    id: 2,
    courseName: 'Java Web Development with Servlets & JSP',
    description: 'Build dynamic MVC web applications using Java Servlets, JSP, JSTL, session tracking, security filters, and Apache Tomcat deployment.',
    instructor: 'Dr. Meera Nair',
    duration: '10 Weeks',
    category: 'Web Development',
    level: 'Intermediate',
    status: 'ACTIVE'
  },
  {
    id: 3,
    courseName: 'Database Management Systems & JDBC',
    description: 'Design normalized relational schemas in MySQL, write optimized SQL joins, enforce referential integrity, and integrate JDBC PreparedStatements.',
    instructor: 'Prof. Vikram Deshmukh',
    duration: '6 Weeks',
    category: 'Database',
    level: 'Beginner',
    status: 'ACTIVE'
  },
  {
    id: 4,
    courseName: 'Data Structures & Algorithms in Java',
    description: 'Strengthen problem-solving skills with arrays, linked lists, trees, graphs, dynamic programming, and asymptotic complexity analysis.',
    instructor: 'Dr. Ananya Sen',
    duration: '12 Weeks',
    category: 'Algorithms',
    level: 'Intermediate',
    status: 'ACTIVE'
  },
  {
    id: 5,
    courseName: 'Computer Networks & Web Security',
    description: 'Explore HTTP/HTTPS, TCP/IP fundamentals, authentication architecture, password hashing, CSRF defense, and secure session design.',
    instructor: 'Prof. Arjun Kulkarni',
    duration: '8 Weeks',
    category: 'Security',
    level: 'Advanced',
    status: 'ACTIVE'
  },
  {
    id: 6,
    courseName: 'Cloud Deployment & DevOps Foundations',
    description: 'Learn Maven build lifecycles, WAR packaging, Linux server administration, and production deployment checklists for Java applications.',
    instructor: 'Dr. Priya Verma',
    duration: '6 Weeks',
    category: 'DevOps',
    level: 'Intermediate',
    status: 'UPCOMING'
  }
];

const syllabusItems = [
  { id: 1, courseId: 1, topic: 'JVM Architecture & Java Syntax', description: 'Understand bytecode compilation, JDK vs JRE, data types, and control flow.', resourceLink: 'https://docs.oracle.com/javase/tutorial/java/nutsandbolts/', moduleOrder: 1 },
  { id: 2, courseId: 1, topic: 'Encapsulation, Inheritance & Polymorphism', description: 'Apply real-world OOP class hierarchies, interfaces, and method overriding.', resourceLink: 'https://docs.oracle.com/javase/tutorial/java/concepts/', moduleOrder: 2 },
  { id: 3, courseId: 1, topic: 'Collections Framework & Generics', description: 'Work effectively with ArrayList, HashMap, Set, and type-safe generics.', resourceLink: 'https://docs.oracle.com/javase/tutorial/collections/', moduleOrder: 3 },
  { id: 4, courseId: 2, topic: 'Servlet Lifecycle & HTTP Methods', description: 'Handle GET/POST requests, request dispatching, and PRG redirect patterns.', resourceLink: 'https://jakarta.ee/specifications/servlet/', moduleOrder: 1 },
  { id: 5, courseId: 2, topic: 'JSP, Expression Language & JSTL', description: 'Separate business logic from presentation using JSTL core tags and clean views.', resourceLink: 'https://javaee.github.io/tutorial/jsf-el.html', moduleOrder: 2 },
  { id: 6, courseId: 3, topic: 'Normalization & ER Modeling', description: 'Transform requirements into 1NF, 2NF, and 3NF relational tables with foreign keys.', resourceLink: 'https://dev.mysql.com/doc/refman/8.0/en/innodb-foreign-key-constraints.html', moduleOrder: 1 },
  { id: 7, courseId: 3, topic: 'JDBC PreparedStatement & Transactions', description: 'Prevent SQL injection and manage resources safely with try-with-resources.', resourceLink: 'https://docs.oracle.com/javase/tutorial/jdbc/basics/prepared.html', moduleOrder: 2 }
];

const enrollments = [];
const sessions = new Map();

function esc(str) {
  return String(str ?? '')
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#39;');
}

function hashPassword(plain) {
  const salt = crypto.randomBytes(16).toString('base64');
  const hash = crypto.scryptSync(plain, salt, 32).toString('base64');
  return `${salt}:${hash}`;
}

function verifyPassword(plain, stored) {
  const [salt, expected] = String(stored || '').split(':');
  if (!salt || !expected) return false;
  const candidate = crypto.scryptSync(plain, salt, 32);
  const expBuf = Buffer.from(expected, 'base64');
  return candidate.length === expBuf.length && crypto.timingSafeEqual(candidate, expBuf);
}

function parseCookies(req) {
  const out = {};
  const header = req.headers.cookie || '';
  for (const part of header.split(';')) {
    const idx = part.indexOf('=');
    if (idx > 0) {
      out[part.slice(0, idx).trim()] = decodeURIComponent(part.slice(idx + 1).trim());
    }
  }
  return out;
}

function getOrCreateSession(req, res) {
  const cookies = parseCookies(req);
  let sid = cookies.lms_preview_sid;
  if (sid && sessions.has(sid)) {
    return { sid, data: sessions.get(sid) };
  }
  sid = crypto.randomBytes(24).toString('base64url');
  const data = { user: null, csrfToken: crypto.randomBytes(24).toString('base64url') };
  sessions.set(sid, data);
  setSessionCookie(req, res, sid);
  return { sid, data };
}

function setSessionCookie(req, res, sid) {
  const isHttps = req.headers['x-forwarded-proto'] === 'https' || req.socket.encrypted;
  const attrs = isHttps
    ? `lms_preview_sid=${sid}; Path=/; HttpOnly; Secure; SameSite=None; Partitioned`
    : `lms_preview_sid=${sid}; Path=/; HttpOnly; SameSite=Lax`;
  res.setHeader('Set-Cookie', attrs);
}

function readFormBody(req) {
  return new Promise((resolve) => {
    const chunks = [];
    let size = 0;
    req.on('data', (chunk) => {
      size += chunk.length;
      if (size < 65536) chunks.push(chunk);
    });
    req.on('end', () => {
      const params = new URLSearchParams(Buffer.concat(chunks).toString('utf8'));
      const obj = {};
      for (const [k, v] of params.entries()) obj[k] = v;
      resolve(obj);
    });
  });
}

function formatDate(d) {
  return new Date(d).toLocaleDateString('en-GB', { day: '2-digit', month: 'short', year: 'numeric' });
}

function statusLabel(progress) {
  if (progress >= 100) return 'Completed';
  if (progress > 0) return 'In Progress';
  return 'Not Started';
}

function enrolledCountForCourse(courseId) {
  return enrollments.filter((e) => e.courseId === courseId).length;
}

function getCategories() {
  return [...new Set(courses.filter((c) => c.status !== 'ARCHIVED').map((c) => c.category))].sort();
}

function needsAdminSetup() {
  return !users.some((u) => u.role === 'ADMIN');
}

function renderLayout({ title, activeNav, session, body }) {
  const user = session.user;
  let navItems = `
    <li><a href="/home" class="${activeNav === 'home' ? 'active' : ''}">Home</a></li>
    <li><a href="/courses" class="${activeNav === 'courses' ? 'active' : ''}">Courses</a></li>
  `;
  if (user && user.role === 'ADMIN') {
    navItems += `
      <li><a href="/admin/dashboard" class="${activeNav === 'admin' ? 'active' : ''}">Admin Console</a></li>
      <li><a href="/admin/course/add" class="${activeNav === 'addCourse' ? 'active' : ''}">Add Course</a></li>
    `;
  } else if (user && user.role === 'STUDENT') {
    navItems += `
      <li><a href="/student/dashboard" class="${activeNav === 'dashboard' ? 'active' : ''}">Dashboard</a></li>
      <li><a href="/my-courses" class="${activeNav === 'myCourses' ? 'active' : ''}">My Courses</a></li>
    `;
  } else {
    navItems += `
      <li><a href="/login" class="${activeNav === 'login' ? 'active' : ''}">Sign In</a></li>
    `;
  }
  navItems += `<li><a href="/downloads" class="${activeNav === 'downloads' ? 'active' : ''}">Deliverables</a></li>`;

  const navActions = user
    ? `<span class="nav-user-name">${esc(user.name)}</span>
       <form action="/logout" method="post" class="inline-form">
         <input type="hidden" name="csrfToken" value="${esc(session.csrfToken)}"/>
         <button type="submit" class="btn btn-secondary btn-sm">Sign Out</button>
       </form>`
    : `<a href="/register" class="btn btn-primary btn-sm">Create Account</a>`;

  return `<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>${esc(title)}</title>
  <link rel="stylesheet" href="/css/style.css">
</head>
<body>
  <header class="site-header">
    <div class="container navbar-inner">
      <a href="/home" class="brand-mark">
        <span class="brand-icon" aria-hidden="true">T</span>
        <span>TRAM LMS</span>
      </a>
      <button type="button" id="navToggle" class="nav-toggle" aria-label="Toggle navigation" aria-expanded="false">
        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
          <line x1="3" y1="6" x2="21" y2="6"></line>
          <line x1="3" y1="12" x2="21" y2="12"></line>
          <line x1="3" y1="18" x2="21" y2="18"></line>
        </svg>
      </button>
      <nav aria-label="Primary Navigation">
        <ul class="nav-links">${navItems}</ul>
      </nav>
      <div class="nav-actions">${navActions}</div>
    </div>
  </header>
  <main>${body}</main>
  <footer class="site-footer">
    <div class="container footer-inner">
      <span>&copy; 2026 TRAM LMS &middot; Online Learning Management System</span>
      <div class="footer-links">
        <a href="/home">Home</a>
        <a href="/courses">Course Catalog</a>
        <a href="/downloads">Review 2 Files</a>
        <a href="/login">Sign In</a>
      </div>
    </div>
  </footer>
  <script src="/js/main.js"></script>
</body>
</html>`;
}

function redirect(res, location) {
  res.writeHead(302, { Location: location });
  res.end();
}

function sendHtml(res, status, html) {
  res.writeHead(status, {
    'Content-Type': 'text/html; charset=UTF-8',
    'X-Content-Type-Options': 'nosniff',
    'Cache-Control': 'no-cache, no-store, must-revalidate'
  });
  res.end(html);
}

function renderAlerts(urlObj, extra = {}) {
  let html = '';
  const success = extra.success || urlObj.searchParams.get('success');
  const error = extra.error || urlObj.searchParams.get('error');
  const info = extra.info || urlObj.searchParams.get('info') || urlObj.searchParams.get('message');
  if (success) html += `<div class="alert alert-success" role="status">${esc(success)}</div>`;
  if (info) html += `<div class="alert alert-info" role="status">${esc(info)}</div>`;
  if (error) html += `<div class="alert alert-error" role="alert">${esc(error)}</div>`;
  return html;
}

const server = http.createServer(async (req, res) => {
  const urlObj = new URL(req.url, `http://${req.headers.host || 'localhost'}`);
  const pathname = urlObj.pathname;

  // Serve static CSS & JS directly from src/main/webapp/
  if (pathname === '/css/style.css' || pathname === '/js/main.js') {
    const filePath = path.join(WEBAPP_DIR, pathname.slice(1));
    if (fs.existsSync(filePath)) {
      const ct = pathname.endsWith('.css') ? 'text/css; charset=UTF-8' : 'application/javascript; charset=UTF-8';
      res.writeHead(200, { 'Content-Type': ct });
      fs.createReadStream(filePath).pipe(res);
      return;
    }
  }

  // Serve downloadable Review 2 deliverables
  if (pathname.startsWith('/download/')) {
    const allowed = {
      'OnlineLMS_Review2.zip': { file: path.join(ROOT, 'deliverables', 'OnlineLMS_Review2.zip'), ct: 'application/zip' },
      'Online_LMS_Review2_Presentation.pptx': { file: path.join(ROOT, 'documentation', 'Online_LMS_Review2_Presentation.pptx'), ct: 'application/vnd.openxmlformats-officedocument.presentationml.presentation' },
      'Online_LMS_Review2_Presentation.pdf': { file: path.join(ROOT, 'documentation', 'Online_LMS_Review2_Presentation.pdf'), ct: 'application/pdf' },
      'testing_documentation.md': { file: path.join(ROOT, 'documentation', 'testing_documentation.md'), ct: 'text/markdown; charset=UTF-8' }
    };
    const key = pathname.replace('/download/', '');
    const item = allowed[key];
    if (item && fs.existsSync(item.file)) {
      res.writeHead(200, {
        'Content-Type': item.ct,
        'Content-Disposition': `attachment; filename="${key}"`
      });
      fs.createReadStream(item.file).pipe(res);
      return;
    }
  }

  const { sid, data: session } = getOrCreateSession(req, res);
  const user = session.user;

  // RBAC Guard mirroring AuthFilter.java
  const isAdminRoute = pathname.startsWith('/admin');
  const isStudentRoute = pathname.startsWith('/student') || pathname === '/enroll' || pathname === '/my-courses' || pathname === '/update-progress';

  if (isAdminRoute || isStudentRoute) {
    if (!user) {
      return redirect(res, '/login?message=Please+sign+in+to+continue.');
    }
    if (isAdminRoute && user.role !== 'ADMIN') {
      return sendHtml(res, 403, renderLayout({
        title: 'Access Denied — TRAM LMS',
        activeNav: '',
        session,
        body: `<div class="container auth-shell"><div class="auth-card" style="text-align:center;">
          <p class="tabular-nums" style="font-size:2.25rem;font-weight:700;color:var(--accent);margin-bottom:8px;">403</p>
          <h1>Access Denied</h1>
          <p>Administrator privileges are required to view this page.</p>
          <a href="/home" class="btn btn-primary">Return Home</a>
        </div></div>`
      }));
    }
    if (isStudentRoute && user.role !== 'STUDENT') {
      return sendHtml(res, 403, renderLayout({
        title: 'Student Access Only — TRAM LMS',
        activeNav: '',
        session,
        body: `<div class="container auth-shell"><div class="auth-card" style="text-align:center;">
          <p class="tabular-nums" style="font-size:2.25rem;font-weight:700;color:var(--accent);margin-bottom:8px;">403</p>
          <h1>Student Access Only</h1>
          <p>This section is restricted to Student accounts. Please use the Admin Console.</p>
          <a href="/admin/dashboard" class="btn btn-primary">Open Admin Console</a>
        </div></div>`
      }));
    }
  }

  // HOME
  if (pathname === '/' || pathname === '/home' || pathname === '/index.jsp') {
    const featured = courses.filter((c) => c.status !== 'ARCHIVED').slice(0, 6);
    const studentsCount = users.filter((u) => u.role === 'STUDENT').length;
    const setupBanner = needsAdminSetup()
      ? `<div class="alert alert-info" role="status"><span>First-time setup: No administrator account exists yet. <a href="/setup-admin"><strong>Configure your Administrator account</strong></a> to manage courses.</span></div>`
      : '';
    const cardsHtml = featured.map((c) => `
      <article class="course-card">
        <div class="course-card-band ${c.status === 'UPCOMING' ? 'course-card-band--upcoming' : ''}"></div>
        <div class="course-card-body">
          <div class="meta-line">
            <span>${esc(c.category)}</span><span class="meta-sep">&middot;</span>
            <span>${esc(c.level)}</span><span class="meta-sep">&middot;</span>
            <span>${esc(c.duration)}</span>
          </div>
          <h3 class="course-card-title"><a href="/course-details?id=${c.id}">${esc(c.courseName)}</a></h3>
          <p class="course-card-desc">${esc(c.description)}</p>
          <div class="course-card-footer">
            <span class="instructor-label">${esc(c.instructor)}</span>
            <a href="/course-details?id=${c.id}" class="btn btn-secondary btn-sm">View Details</a>
          </div>
        </div>
      </article>`).join('');

    const secondCta = !user
      ? `<a href="/register" class="btn btn-secondary btn-lg">Register as Student</a>`
      : user.role === 'ADMIN'
        ? `<a href="/admin/dashboard" class="btn btn-secondary btn-lg">Open Admin Console</a>`
        : `<a href="/student/dashboard" class="btn btn-secondary btn-lg">Go to My Dashboard</a>`;

    return sendHtml(res, 200, renderLayout({
      title: 'TRAM LMS — Online Learning Management System',
      activeNav: 'home',
      session,
      body: `
        <section class="hero-section">
          <div class="container">
            ${setupBanner}
            <div class="hero-grid">
              <div class="hero-copy">
                <p class="hero-kicker">Academic Course &amp; Curriculum Portal</p>
                <h1 class="hero-title">Structured online learning built for clarity and progress.</h1>
                <p class="hero-lead">Explore curated computer science courses, enroll in seconds, follow structured syllabus modules, and track completion milestones from a unified student and faculty workspace.</p>
                <div class="hero-cta-row">
                  <a href="/courses" class="btn btn-primary btn-lg">Browse Courses</a>
                  ${secondCta}
                </div>
              </div>
              <div class="hero-visual-panel" aria-label="Platform Workflow Overview">
                <div>
                  <h2 class="hero-visual-title">Unified Learning Workflow</h2>
                  <p class="hero-visual-sub">Servlet MVC architecture connecting students, courses, and MySQL persistence.</p>
                </div>
                <svg class="architecture-diagram-svg" viewBox="0 0 460 230" fill="none" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="LMS workflow diagram">
                  <rect x="8" y="14" width="444" height="58" rx="8" fill="#FFFFFF" stroke="#E2E8F0"/>
                  <rect x="22" y="29" width="28" height="28" rx="6" fill="#EFF6FF"/>
                  <text x="36" y="48" text-anchor="middle" fill="#1D4ED8" font-family="JetBrains Mono, monospace" font-size="12" font-weight="600">01</text>
                  <text x="64" y="40" fill="#0F172A" font-family="Plus Jakarta Sans, sans-serif" font-size="13.5" font-weight="700">Discover &amp; Filter Courses</text>
                  <text x="64" y="57" fill="#64748B" font-family="DM Sans, sans-serif" font-size="11.5">Search by keyword, subject category, or difficulty level</text>
                  <rect x="8" y="86" width="444" height="58" rx="8" fill="#FFFFFF" stroke="#E2E8F0"/>
                  <rect x="22" y="101" width="28" height="28" rx="6" fill="#EFF6FF"/>
                  <text x="36" y="120" text-anchor="middle" fill="#1D4ED8" font-family="JetBrains Mono, monospace" font-size="12" font-weight="600">02</text>
                  <text x="64" y="112" fill="#0F172A" font-family="Plus Jakarta Sans, sans-serif" font-size="13.5" font-weight="700">One-Click Verified Enrollment</text>
                  <text x="64" y="129" fill="#64748B" font-family="DM Sans, sans-serif" font-size="11.5">Duplicate protection enforced at both application and SQL level</text>
                  <rect x="8" y="158" width="444" height="58" rx="8" fill="#FFFFFF" stroke="#E2E8F0"/>
                  <rect x="22" y="173" width="28" height="28" rx="6" fill="#ECFDF5"/>
                  <text x="36" y="192" text-anchor="middle" fill="#047857" font-family="JetBrains Mono, monospace" font-size="12" font-weight="600">03</text>
                  <text x="64" y="184" fill="#0F172A" font-family="Plus Jakarta Sans, sans-serif" font-size="13.5" font-weight="700">Track Syllabus &amp; Completion</text>
                  <text x="64" y="201" fill="#64748B" font-family="DM Sans, sans-serif" font-size="11.5">Access study links and record progress from 0% to 100%</text>
                </svg>
              </div>
            </div>
            <div class="kpi-strip">
              <div class="kpi-cell"><span class="kpi-value">${courses.length}</span><span class="kpi-label">Available Courses</span></div>
              <div class="kpi-cell"><span class="kpi-value">${studentsCount}</span><span class="kpi-label">Registered Students</span></div>
              <div class="kpi-cell"><span class="kpi-value">${enrollments.length}</span><span class="kpi-label">Total Enrollments</span></div>
              <div class="kpi-cell"><span class="kpi-value">${getCategories().length}</span><span class="kpi-label">Subject Categories</span></div>
            </div>
          </div>
        </section>
        <section class="page-section">
          <div class="container">
            <div class="section-header">
              <div><h2>Featured Courses</h2><p>Explore active and upcoming curriculum tracks managed by faculty administrators.</p></div>
              <a href="/courses" class="btn btn-secondary">View All Courses</a>
            </div>
            <div class="course-grid">${cardsHtml}</div>
          </div>
        </section>
        <section class="page-section page-section--tight">
          <div class="container">
            <div class="section-header"><div><h2>Built for Students and Administrators</h2><p>Clean role-based workflows backed by JDBC PreparedStatements and session security.</p></div></div>
            <div class="feature-grid">
              <div class="feature-item"><div class="feature-index">01. Student Workspace</div><h3>Self-Service Enrollment &amp; Progress</h3><p>Browse courses by topic or difficulty, enroll with instant duplicate checks, and update completion percentages as you finish modules.</p></div>
              <div class="feature-item"><div class="feature-index">02. Admin Control</div><h3>Full Course &amp; Syllabus CRUD</h3><p>Create, edit, and archive courses, attach curated syllabus links, and monitor live student rosters and enrollment records.</p></div>
              <div class="feature-item"><div class="feature-index">03. Security Architecture</div><h3>PBKDF2 Hashing &amp; Role Guards</h3><p>Salted password hashing, CSRF token verification, parameterized SQL queries, and dedicated access filters protect every account.</p></div>
            </div>
          </div>
        </section>`
    }));
  }

  // DOWNLOADS HUB (Review 2 Deliverables)
  if (pathname === '/downloads') {
    const items = [
      { key: 'OnlineLMS_Review2.zip', title: 'Complete Java Maven Project ZIP', desc: 'Clean Java/Servlet/JSP/JDBC/MySQL project archive ready for Eclipse, IntelliJ IDEA, Maven, and Apache Tomcat 9.' },
      { key: 'Online_LMS_Review2_Presentation.pptx', title: 'Review 2 Presentation (PowerPoint PPTX)', desc: '12-slide widescreen presentation covering architecture, ER diagram, student & admin modules, testing, teamwork, and innovation.' },
      { key: 'Online_LMS_Review2_Presentation.pdf', title: 'Review 2 Presentation (PDF)', desc: 'Print-ready 12-page landscape PDF version of the Review 2 presentation.' },
      { key: 'testing_documentation.md', title: 'Testing Documentation & 17 Test Cases', desc: 'Structured Review 2 testing report with honest test statuses and local verification procedures.' }
    ];
    const cards = items.map((it) => {
      const exists = fs.existsSync(it.key.endsWith('.zip') ? path.join(ROOT, 'deliverables', it.key) : path.join(ROOT, 'documentation', it.key));
      return `<article class="course-card">
        <div class="course-card-band"></div>
        <div class="course-card-body">
          <div class="meta-line"><span>Review 2 Deliverable</span><span class="meta-sep">&middot;</span><span class="status-text ${exists ? 'status-text--active' : 'status-text--upcoming'}">${exists ? 'Ready' : 'Generating'}</span></div>
          <h2 class="course-card-title">${esc(it.title)}</h2>
          <p class="course-card-desc">${esc(it.desc)}</p>
          <div class="course-card-footer">
            <span class="instructor-label tabular-nums">${esc(it.key)}</span>
            ${exists ? `<a href="/download/${esc(it.key)}" class="btn btn-primary btn-sm">Download</a>` : `<span class="status-text status-text--muted">Pending</span>`}
          </div>
        </div>
      </article>`;
    }).join('');
    return sendHtml(res, 200, renderLayout({
      title: 'Review 2 Deliverables — TRAM LMS',
      activeNav: 'downloads',
      session,
      body: `
        <section class="page-banner"><div class="container"><h1>Review 2 Deliverables</h1><p>Download the complete upgraded Java Maven project ZIP, PowerPoint &amp; PDF presentations, and testing documentation.</p></div></section>
        <section class="page-section page-section--tight"><div class="container"><div class="course-grid">${cards}</div></div></section>`
    }));
  }

  // LOGIN
  if (pathname === '/login') {
    if (req.method === 'POST') {
      const form = await readFormBody(req);
      const email = (form.email || '').trim().toLowerCase();
      const password = form.password || '';
      const found = users.find((u) => u.email.toLowerCase() === email && verifyPassword(password, u.passwordHash));
      if (!found) {
        return sendHtml(res, 200, renderLayout({
          title: 'Sign In — TRAM LMS',
          activeNav: 'login',
          session,
          body: renderLoginBody(urlObj, session, email, 'Invalid email or password. Please check your credentials and try again.')
        }));
      }
      session.user = { id: found.id, name: found.name, email: found.email, phone: found.phone, role: found.role };
      return redirect(res, found.role === 'ADMIN' ? '/admin/dashboard' : '/student/dashboard');
    }
    if (user) return redirect(res, user.role === 'ADMIN' ? '/admin/dashboard' : '/student/dashboard');
    return sendHtml(res, 200, renderLayout({
      title: 'Sign In — TRAM LMS',
      activeNav: 'login',
      session,
      body: renderLoginBody(urlObj, session, '', null)
    }));
  }

  // REGISTER
  if (pathname === '/register') {
    if (req.method === 'POST') {
      const form = await readFormBody(req);
      const name = (form.name || '').trim();
      const email = (form.email || '').trim().toLowerCase();
      const phone = (form.phone || '').trim();
      const password = form.password || '';
      const confirm = form.confirmPassword || '';
      let err = null;
      if (!/^[A-Za-z][A-Za-z\s.'-]{1,99}$/.test(name)) err = 'Please enter a valid full name.';
      else if (!/^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/.test(email)) err = 'Please enter a valid email address.';
      else if (!/^[0-9+\-()\s]{7,20}$/.test(phone)) err = 'Please enter a valid phone number.';
      else if (password.length < 8 || !/[A-Za-z]/.test(password) || !/[0-9]/.test(password)) err = 'Password must be at least 8 characters with letters and numbers.';
      else if (password !== confirm) err = 'Passwords do not match.';
      else if (users.some((u) => u.email.toLowerCase() === email)) err = 'An account with this email already exists.';

      if (err) {
        return sendHtml(res, 200, renderLayout({
          title: 'Student Registration — TRAM LMS',
          activeNav: 'register',
          session,
          body: renderRegisterBody(session, { name, email, phone }, err, false)
        }));
      }
      users.push({ id: nextUserId++, name, email, phone, role: 'STUDENT', passwordHash: hashPassword(password), createdAt: new Date() });
      return redirect(res, '/login?success=Account+created+successfully!+Please+sign+in.');
    }
    return sendHtml(res, 200, renderLayout({
      title: 'Student Registration — TRAM LMS',
      activeNav: 'register',
      session,
      body: renderRegisterBody(session, {}, null, false)
    }));
  }

  // FIRST-TIME ADMIN SETUP
  if (pathname === '/setup-admin') {
    if (!needsAdminSetup()) {
      return redirect(res, '/login?message=Administrator+account+is+already+configured.+Please+sign+in.');
    }
    if (req.method === 'POST') {
      const form = await readFormBody(req);
      const name = (form.name || '').trim();
      const email = (form.email || '').trim().toLowerCase();
      const phone = (form.phone || '').trim();
      const password = form.password || '';
      const confirm = form.confirmPassword || '';
      let err = null;
      if (!/^[A-Za-z][A-Za-z\s.'-]{1,99}$/.test(name)) err = 'Please enter a valid administrator name.';
      else if (!/^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/.test(email)) err = 'Please enter a valid email address.';
      else if (!/^[0-9+\-()\s]{7,20}$/.test(phone)) err = 'Please enter a valid phone number.';
      else if (password.length < 8 || !/[A-Za-z]/.test(password) || !/[0-9]/.test(password)) err = 'Password must be at least 8 characters with letters and numbers.';
      else if (password !== confirm) err = 'Passwords do not match.';
      else if (users.some((u) => u.email.toLowerCase() === email)) err = 'This email is already registered.';

      if (err) {
        return sendHtml(res, 200, renderLayout({
          title: 'Administrator Setup — TRAM LMS',
          activeNav: 'login',
          session,
          body: renderRegisterBody(session, { name, email, phone }, err, true)
        }));
      }
      users.push({ id: nextUserId++, name, email, phone, role: 'ADMIN', passwordHash: hashPassword(password), createdAt: new Date() });
      return redirect(res, '/login?success=Administrator+account+created!+Please+sign+in.');
    }
    return sendHtml(res, 200, renderLayout({
      title: 'Administrator Setup — TRAM LMS',
      activeNav: 'login',
      session,
      body: renderRegisterBody(session, {}, null, true)
    }));
  }

  // LOGOUT
  if (pathname === '/logout') {
    sessions.delete(sid);
    return redirect(res, '/login?message=You+have+been+signed+out+successfully.');
  }

  // COURSES CATALOG
  if (pathname === '/courses') {
    const q = (urlObj.searchParams.get('q') || '').trim().toLowerCase();
    const cat = (urlObj.searchParams.get('category') || 'ALL').trim();
    const lvl = (urlObj.searchParams.get('level') || 'ALL').trim();
    const categories = getCategories();
    const enrolledIds = new Set(user && user.role === 'STUDENT' ? enrollments.filter((e) => e.studentId === user.id).map((e) => e.courseId) : []);

    const filtered = courses.filter((c) => {
      if (c.status === 'ARCHIVED') return false;
      const matchQ = !q || c.courseName.toLowerCase().includes(q) || c.category.toLowerCase().includes(q) || c.instructor.toLowerCase().includes(q) || c.description.toLowerCase().includes(q);
      const matchCat = !cat || cat === 'ALL' || c.category.toLowerCase() === cat.toLowerCase();
      const matchLvl = !lvl || lvl === 'ALL' || c.level.toLowerCase() === lvl.toLowerCase();
      return matchQ && matchCat && matchLvl;
    });

    const catOptions = categories.map((c) => `<option value="${esc(c)}" ${cat === c ? 'selected' : ''}>${esc(c)}</option>`).join('');
    const catTabs = [`<button type="button" class="filter-tab ${cat === 'ALL' || !cat ? 'active' : ''}" data-quick-category="ALL">All Subjects</button>`]
      .concat(categories.map((c) => `<button type="button" class="filter-tab ${cat === c ? 'active' : ''}" data-quick-category="${esc(c)}">${esc(c)}</button>`)).join('');

    const cards = filtered.map((c) => {
      const isEnrolled = enrolledIds.has(c.id);
      const statusHtml = isEnrolled
        ? `<span class="status-text status-text--completed">Enrolled</span>`
        : c.status === 'ACTIVE'
          ? `<span class="status-text status-text--active">Open</span>`
          : `<span class="status-text status-text--upcoming">Upcoming</span>`;
      return `<article class="course-card" data-course-card data-course-name="${esc(c.courseName)}" data-course-category="${esc(c.category)}" data-course-instructor="${esc(c.instructor)}" data-course-level="${esc(c.level)}">
        <div class="course-card-band ${c.status === 'UPCOMING' ? 'course-card-band--upcoming' : ''}"></div>
        <div class="course-card-body">
          <div class="meta-line">
            <span>${esc(c.category)}</span><span class="meta-sep">&middot;</span>
            <span>${esc(c.level)}</span><span class="meta-sep">&middot;</span>
            <span>${esc(c.duration)}</span><span class="meta-sep">&middot;</span>
            ${statusHtml}
          </div>
          <h2 class="course-card-title"><a href="/course-details?id=${c.id}">${esc(c.courseName)}</a></h2>
          <p class="course-card-desc">${esc(c.description)}</p>
          <div class="course-card-footer">
            <span class="instructor-label">${esc(c.instructor)} &middot; <span class="tabular-nums">${enrolledCountForCourse(c.id)}</span> enrolled</span>
            <a href="/course-details?id=${c.id}" class="btn btn-secondary btn-sm">${isEnrolled ? 'Continue' : 'Details'}</a>
          </div>
        </div>
      </article>`;
    }).join('');

    return sendHtml(res, 200, renderLayout({
      title: 'Course Catalog — TRAM LMS',
      activeNav: 'courses',
      session,
      body: `
        <section class="page-banner"><div class="container page-banner-row">
          <div><h1>Course Catalog</h1><p>Search by title, instructor, subject category, or difficulty level.</p></div>
          <span id="courseResultsCount" class="tabular-nums" style="color:var(--ink-muted);font-size:0.9rem;">${filtered.length} ${filtered.length === 1 ? 'course' : 'courses'}</span>
        </div></section>
        <section class="page-section page-section--tight"><div class="container">
          ${renderAlerts(urlObj)}
          <div class="filter-panel">
            <form action="/courses" method="get" class="filter-form">
              <div><label for="liveCourseSearch" class="form-label">Search Courses</label><input type="search" id="liveCourseSearch" name="q" class="form-control" value="${esc(urlObj.searchParams.get('q') || '')}" placeholder="Search by course name, category, or instructor..."></div>
              <div><label for="categoryFilter" class="form-label">Category</label><select id="categoryFilter" name="category" class="form-select"><option value="ALL">All Categories</option>${catOptions}</select></div>
              <div><label for="levelFilter" class="form-label">Difficulty Level</label><select id="levelFilter" name="level" class="form-select"><option value="ALL">All Levels</option><option value="Beginner" ${lvl === 'Beginner' ? 'selected' : ''}>Beginner</option><option value="Intermediate" ${lvl === 'Intermediate' ? 'selected' : ''}>Intermediate</option><option value="Advanced" ${lvl === 'Advanced' ? 'selected' : ''}>Advanced</option></select></div>
              <div style="display:flex;gap:8px;"><button type="submit" class="btn btn-primary">Search</button><a href="/courses" class="btn btn-secondary">Reset</a></div>
            </form>
            <div class="category-tabs" role="group" aria-label="Quick Category Filters">${catTabs}</div>
          </div>
          ${filtered.length ? `<div class="course-grid">${cards}</div><div id="liveEmptyState" class="empty-state" style="display:none;margin-top:24px;"><h3>No matching courses</h3><p>Try clearing your search term or selecting a different category.</p><a href="/courses" class="btn btn-secondary">Show All Courses</a></div>`
            : `<div class="empty-state"><h3>No courses found</h3><p>No courses matched your filter criteria.</p><a href="/courses" class="btn btn-primary">Reset Filters</a></div>`}
        </div></section>`
    }));
  }

  // COURSE DETAILS
  if (pathname === '/course-details') {
    const id = Number(urlObj.searchParams.get('id'));
    const course = courses.find((c) => c.id === id);
    if (!course) {
      return sendHtml(res, 404, renderLayout({
        title: 'Course Not Found — TRAM LMS',
        activeNav: 'courses',
        session,
        body: `<div class="container auth-shell"><div class="auth-card" style="text-align:center;"><h1>Course Not Found</h1><p>The requested course could not be found.</p><a href="/courses" class="btn btn-primary">Browse Courses</a></div></div>`
      }));
    }
    const mods = syllabusItems.filter((s) => s.courseId === id).sort((a, b) => a.moduleOrder - b.moduleOrder);
    const enrollment = user && user.role === 'STUDENT' ? enrollments.find((e) => e.studentId === user.id && e.courseId === id) : null;
    const modsHtml = mods.length
      ? `<ul class="syllabus-list">${mods.map((m) => `<li class="syllabus-item"><div><div class="syllabus-order">Module ${m.moduleOrder}</div><div class="syllabus-topic">${esc(m.topic)}</div><p class="syllabus-desc">${esc(m.description)}</p></div>${(enrollment || (user && user.role === 'ADMIN')) ? `<a href="${esc(m.resourceLink)}" target="_blank" rel="noopener noreferrer" class="btn btn-secondary btn-sm">Open Resource</a>` : ''}</li>`).join('')}</ul>`
      : `<p style="margin-bottom:0;">Syllabus topics for this course will be published shortly.</p>`;

    let sideAction = '';
    if (user && user.role === 'ADMIN') {
      sideAction = `<a href="/admin/course/edit?id=${course.id}" class="btn btn-primary btn-block">Edit Course &amp; Syllabus</a>`;
    } else if (enrollment) {
      sideAction = `<div style="padding-top:16px;border-top:1px solid var(--border);">
        <div class="progress-row"><span class="status-text ${enrollment.progress >= 100 ? 'status-text--completed' : 'status-text--progress'}">Status: ${statusLabel(enrollment.progress)}</span><strong class="tabular-nums">${enrollment.progress}%</strong></div>
        <div class="progress-track"><div class="progress-fill ${enrollment.progress >= 100 ? 'progress-fill--complete' : ''}" style="width:${enrollment.progress}%;"></div></div>
        <p style="font-size:0.8rem;color:var(--ink-muted);margin-top:8px;margin-bottom:16px;">Enrolled on ${formatDate(enrollment.enrollmentDate)}</p>
        <form action="/update-progress" method="post">
          <input type="hidden" name="csrfToken" value="${esc(session.csrfToken)}"/>
          <input type="hidden" name="courseId" value="${course.id}"/>
          <input type="hidden" name="returnTo" value="details"/>
          <label for="progressSelect" class="form-label">Update Learning Progress</label>
          <div style="display:flex;gap:10px;">
            <select id="progressSelect" name="progress" class="form-select">
              ${[0, 25, 50, 75, 100].map((v) => `<option value="${v}" ${enrollment.progress === v ? 'selected' : ''}>${v}%</option>`).join('')}
            </select>
            <button type="submit" class="btn btn-primary">Save</button>
          </div>
        </form>
      </div>`;
    } else if (user && user.role === 'STUDENT') {
      sideAction = course.status === 'ACTIVE'
        ? `<form action="/enroll" method="post"><input type="hidden" name="csrfToken" value="${esc(session.csrfToken)}"/><input type="hidden" name="courseId" value="${course.id}"/><button type="submit" class="btn btn-primary btn-lg btn-block">Enroll in This Course</button></form>`
        : `<div class="alert alert-warning" style="margin-bottom:0;">Enrollment is not currently open for this ${esc(course.status)} course.</div>`;
    } else {
      sideAction = `<a href="/login" class="btn btn-primary btn-lg btn-block">Sign In to Enroll</a><p style="text-align:center;font-size:0.85rem;margin-top:12px;margin-bottom:0;">No account yet? <a href="/register">Register free</a></p>`;
    }

    return sendHtml(res, 200, renderLayout({
      title: `${course.courseName} — TRAM LMS`,
      activeNav: 'courses',
      session,
      body: `
        <section class="page-banner"><div class="container">
          <div class="meta-line" style="margin-bottom:10px;"><a href="/courses">Courses</a><span class="meta-sep">/</span><span>${esc(course.category)}</span><span class="meta-sep">&middot;</span><span>${esc(course.level)}</span><span class="meta-sep">&middot;</span><span>${esc(course.duration)}</span></div>
          <h1>${esc(course.courseName)}</h1>
          <p>Instructor: <strong>${esc(course.instructor)}</strong> &middot; <span class="tabular-nums">${enrolledCountForCourse(course.id)}</span> students enrolled</p>
        </div></section>
        <section class="page-section page-section--tight"><div class="container">
          ${renderAlerts(urlObj)}
          <div class="detail-grid">
            <div>
              <div class="surface-panel" style="margin-bottom:24px;"><h2 style="font-size:1.25rem;margin-bottom:12px;">Course Overview</h2><p style="margin-bottom:0;">${esc(course.description)}</p></div>
              <div class="surface-panel"><div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:12px;"><h2 style="font-size:1.25rem;margin-bottom:0;">Course Syllabus &amp; Modules</h2><span class="tabular-nums" style="font-size:0.85rem;color:var(--ink-muted);">${mods.length} modules</span></div>${modsHtml}</div>
            </div>
            <aside class="surface-panel">
              <h2 style="font-size:1.15rem;margin-bottom:16px;">Enrollment &amp; Status</h2>
              <div style="display:grid;gap:12px;margin-bottom:20px;font-size:0.9rem;">
                <div style="display:flex;justify-content:space-between;border-bottom:1px solid var(--border);padding-bottom:10px;"><span style="color:var(--ink-muted);">Course Status</span><span class="status-text ${course.status === 'ACTIVE' ? 'status-text--active' : 'status-text--upcoming'}">${esc(course.status)}</span></div>
                <div style="display:flex;justify-content:space-between;border-bottom:1px solid var(--border);padding-bottom:10px;"><span style="color:var(--ink-muted);">Duration</span><strong>${esc(course.duration)}</strong></div>
                <div style="display:flex;justify-content:space-between;border-bottom:1px solid var(--border);padding-bottom:10px;"><span style="color:var(--ink-muted);">Level</span><strong>${esc(course.level)}</strong></div>
                <div style="display:flex;justify-content:space-between;"><span style="color:var(--ink-muted);">Category</span><strong>${esc(course.category)}</strong></div>
              </div>
              ${sideAction}
            </aside>
          </div>
        </div></section>`
    }));
  }

  // ENROLL & UPDATE PROGRESS
  if (pathname === '/enroll' && req.method === 'POST') {
    const form = await readFormBody(req);
    const courseId = Number(form.courseId);
    const course = courses.find((c) => c.id === courseId);
    if (!course) return redirect(res, '/courses?error=Selected+course+does+not+exist.');
    if (enrollments.some((e) => e.studentId === user.id && e.courseId === courseId)) {
      return redirect(res, `/course-details?id=${courseId}&info=You+are+already+enrolled+in+this+course.`);
    }
    enrollments.push({ id: nextEnrollmentId++, studentId: user.id, courseId, enrollmentDate: new Date(), progress: 0 });
    return redirect(res, `/course-details?id=${courseId}&success=${encodeURIComponent('Successfully enrolled in ' + course.courseName + '!')}`);
  }

  if (pathname === '/update-progress' && req.method === 'POST') {
    const form = await readFormBody(req);
    const courseId = Number(form.courseId);
    const progress = Math.max(0, Math.min(100, Number(form.progress)));
    const en = enrollments.find((e) => e.studentId === user.id && e.courseId === courseId);
    if (en) en.progress = progress;
    const base = form.returnTo === 'details' ? `/course-details?id=${courseId}&` : '/my-courses?';
    return redirect(res, `${base}success=${encodeURIComponent(`Learning progress updated to ${progress}%.`)}`);
  }

  // STUDENT DASHBOARD
  if (pathname === '/student/dashboard') {
    const myEnrolls = enrollments.filter((e) => e.studentId === user.id).map((e) => ({ ...e, course: courses.find((c) => c.id === e.courseId) })).filter((e) => e.course);
    const completed = myEnrolls.filter((e) => e.progress >= 100).length;
    const inProgress = myEnrolls.filter((e) => e.progress > 0 && e.progress < 100).length;
    const avg = myEnrolls.length ? Math.round(myEnrolls.reduce((s, e) => s + e.progress, 0) / myEnrolls.length) : 0;
    const enrolledIds = new Set(myEnrolls.map((e) => e.courseId));
    const recommended = courses.filter((c) => c.status === 'ACTIVE' && !enrolledIds.has(c.id)).slice(0, 3);

    const enrolledCards = myEnrolls.length ? `<div class="course-grid">${myEnrolls.map((e) => `
      <article class="course-card"><div class="course-card-band"></div><div class="course-card-body">
        <div class="meta-line"><span>${esc(e.course.category)}</span><span class="meta-sep">&middot;</span><span>${esc(e.course.level)}</span><span class="meta-sep">&middot;</span><span class="status-text ${e.progress >= 100 ? 'status-text--completed' : (e.progress > 0 ? 'status-text--progress' : 'status-text--muted')}">${statusLabel(e.progress)}</span></div>
        <h3 class="course-card-title"><a href="/course-details?id=${e.courseId}">${esc(e.course.courseName)}</a></h3>
        <p style="font-size:0.85rem;margin-bottom:14px;">Instructor: ${esc(e.course.instructor)}</p>
        <div class="progress-row"><span>Progress</span><strong class="tabular-nums">${e.progress}%</strong></div>
        <div class="progress-track" style="margin-bottom:18px;"><div class="progress-fill ${e.progress >= 100 ? 'progress-fill--complete' : ''}" style="width:${e.progress}%;"></div></div>
        <div class="course-card-footer"><span class="instructor-label">Enrolled ${formatDate(e.enrollmentDate)}</span><a href="/course-details?id=${e.courseId}" class="btn btn-primary btn-sm">Continue</a></div>
      </div></article>`).join('')}</div>`
      : `<div class="empty-state"><h3>You have not enrolled in any courses yet</h3><p>Browse the course catalog to discover computer science, web development, and database courses.</p><a href="/courses" class="btn btn-primary">Browse Available Courses</a></div>`;

    const recCards = recommended.length ? `<hr class="divider"><div class="section-header"><div><h2>Recommended Courses</h2><p>Open courses available for immediate enrollment.</p></div><a href="/courses" class="btn btn-secondary btn-sm">Full Catalog</a></div><div class="course-grid">${recommended.map((c) => `
      <article class="course-card"><div class="course-card-band"></div><div class="course-card-body">
        <div class="meta-line"><span>${esc(c.category)}</span><span class="meta-sep">&middot;</span><span>${esc(c.level)}</span><span class="meta-sep">&middot;</span><span>${esc(c.duration)}</span></div>
        <h3 class="course-card-title"><a href="/course-details?id=${c.id}">${esc(c.courseName)}</a></h3>
        <p class="course-card-desc">${esc(c.description)}</p>
        <div class="course-card-footer"><span class="instructor-label">${esc(c.instructor)}</span><a href="/course-details?id=${c.id}" class="btn btn-secondary btn-sm">View Course</a></div>
      </div></article>`).join('')}</div>` : '';

    return sendHtml(res, 200, renderLayout({
      title: 'Student Dashboard — TRAM LMS',
      activeNav: 'dashboard',
      session,
      body: `
        <section class="page-banner"><div class="container page-banner-row">
          <div><h1>Welcome back, ${esc(user.name)}</h1><p>Track your active enrollments, resume syllabus modules, and discover new courses.</p></div>
          <a href="/courses" class="btn btn-primary">Explore Catalog</a>
        </div></section>
        <section class="page-section page-section--tight"><div class="container">
          ${renderAlerts(urlObj)}
          <div class="stats-grid">
            <div class="stat-card"><div class="stat-label">Enrolled Courses</div><div class="stat-number">${myEnrolls.length}</div><div class="stat-sub">Active learning tracks</div></div>
            <div class="stat-card"><div class="stat-label">In Progress</div><div class="stat-number">${inProgress}</div><div class="stat-sub">Currently underway</div></div>
            <div class="stat-card"><div class="stat-label">Completed</div><div class="stat-number">${completed}</div><div class="stat-sub">Reached 100% progress</div></div>
            <div class="stat-card"><div class="stat-label">Average Progress</div><div class="stat-number">${avg}%</div><div class="stat-sub">Across enrolled courses</div></div>
          </div>
          <div class="section-header"><div><h2>My Enrolled Courses</h2><p>Continue learning or update your course completion milestone.</p></div><a href="/my-courses" class="btn btn-secondary btn-sm">Manage All Enrollments</a></div>
          ${enrolledCards}
          ${recCards}
        </div></section>`
    }));
  }

  // MY COURSES
  if (pathname === '/my-courses') {
    const myEnrolls = enrollments.filter((e) => e.studentId === user.id).map((e) => ({ ...e, course: courses.find((c) => c.id === e.courseId) })).filter((e) => e.course);
    const tableHtml = myEnrolls.length ? `<div class="table-shell"><table class="data-table"><thead><tr><th>Course</th><th>Category</th><th>Instructor</th><th>Enrolled Date</th><th>Status</th><th>Progress</th><th>Update</th></tr></thead><tbody>${myEnrolls.map((e) => `
      <tr>
        <td><strong><a href="/course-details?id=${e.courseId}">${esc(e.course.courseName)}</a></strong></td>
        <td>${esc(e.course.category)}</td><td>${esc(e.course.instructor)}</td>
        <td class="tabular-nums">${formatDate(e.enrollmentDate)}</td>
        <td><span class="status-text ${e.progress >= 100 ? 'status-text--completed' : (e.progress > 0 ? 'status-text--progress' : 'status-text--muted')}">${statusLabel(e.progress)}</span></td>
        <td style="min-width:140px;"><div class="progress-row" style="margin-bottom:4px;"><span class="tabular-nums">${e.progress}%</span></div><div class="progress-track"><div class="progress-fill ${e.progress >= 100 ? 'progress-fill--complete' : ''}" style="width:${e.progress}%;"></div></div></td>
        <td><form action="/update-progress" method="post" style="display:flex;gap:6px;align-items:center;"><input type="hidden" name="csrfToken" value="${esc(session.csrfToken)}"/><input type="hidden" name="courseId" value="${e.courseId}"/><input type="hidden" name="returnTo" value="list"/><select name="progress" class="form-select" style="min-height:36px;padding:6px 10px;width:92px;">${[0, 25, 50, 75, 100].map((v) => `<option value="${v}" ${e.progress === v ? 'selected' : ''}>${v}%</option>`).join('')}</select><button type="submit" class="btn btn-secondary btn-sm">Save</button></form></td>
      </tr>`).join('')}</tbody></table></div>`
      : `<div class="empty-state"><h3>No enrolled courses yet</h3><p>Once you enroll in courses from the catalog, they will appear here along with progress controls.</p><a href="/courses" class="btn btn-primary">Explore Courses</a></div>`;

    return sendHtml(res, 200, renderLayout({
      title: 'My Enrolled Courses — TRAM LMS',
      activeNav: 'myCourses',
      session,
      body: `<section class="page-banner"><div class="container page-banner-row"><div><h1>My Enrolled Courses</h1><p>View enrollment status, review dates, and update your progress across courses.</p></div><a href="/courses" class="btn btn-primary">Browse More Courses</a></div></section>
      <section class="page-section page-section--tight"><div class="container">${renderAlerts(urlObj)}${tableHtml}</div></section>`
    }));
  }

  // ADMIN DASHBOARD
  if (pathname === '/admin/dashboard') {
    const studentsList = users.filter((u) => u.role === 'STUDENT');
    const activeCourses = courses.filter((c) => c.status === 'ACTIVE').length;
    const completedEnrollments = enrollments.filter((e) => e.progress >= 100).length;
    const avgProgress = enrollments.length ? Math.round(enrollments.reduce((s, e) => s + e.progress, 0) / enrollments.length) : 0;

    const catCounts = {};
    for (const c of courses) catCounts[c.category] = (catCounts[c.category] || 0) + 1;
    const barsHtml = Object.entries(catCounts).map(([cat, cnt]) => {
      const pct = courses.length ? Math.round((cnt * 100) / courses.length) : 0;
      return `<div><div class="bar-item-head"><span>${esc(cat)}</span><strong class="tabular-nums">${cnt}</strong></div><div class="progress-track"><div class="progress-fill" style="width:${pct}%;"></div></div></div>`;
    }).join('');

    const courseRows = courses.map((c) => `
      <tr>
        <td class="tabular-nums">#${c.id}</td>
        <td><strong><a href="/course-details?id=${c.id}">${esc(c.courseName)}</a></strong></td>
        <td>${esc(c.category)}</td><td>${esc(c.instructor)}</td><td>${esc(c.duration)}</td><td>${esc(c.level)}</td>
        <td><span class="status-text ${c.status === 'ACTIVE' ? 'status-text--active' : (c.status === 'UPCOMING' ? 'status-text--upcoming' : 'status-text--muted')}">${esc(c.status)}</span></td>
        <td class="num-col">${enrolledCountForCourse(c.id)}</td>
        <td><div class="table-actions">
          <a href="/admin/course/edit?id=${c.id}" class="btn btn-secondary btn-sm">Edit</a>
          <button type="button" class="btn btn-danger btn-sm" data-confirm-trigger="del-course-${c.id}">Delete</button>
          <span id="del-course-${c.id}" style="display:none;gap:6px;align-items:center;">
            <form action="/admin/course/delete" method="post" class="inline-form"><input type="hidden" name="csrfToken" value="${esc(session.csrfToken)}"/><input type="hidden" name="id" value="${c.id}"/><button type="submit" class="btn btn-danger btn-sm">Confirm</button></form>
            <button type="button" class="btn btn-secondary btn-sm" data-confirm-cancel="del-course-${c.id}">Cancel</button>
          </span>
        </div></td>
      </tr>`).join('');

    const studentRows = studentsList.map((st) => {
      const stEn = enrollments.filter((e) => e.studentId === st.id);
      const stAvg = stEn.length ? Math.round(stEn.reduce((s, e) => s + e.progress, 0) / stEn.length) : 0;
      return `<tr><td class="tabular-nums">#${st.id}</td><td><strong>${esc(st.name)}</strong></td><td>${esc(st.email)}</td><td class="tabular-nums">${esc(st.phone)}</td><td class="num-col">${stEn.length}</td><td class="num-col">${stAvg}%</td><td class="tabular-nums">${formatDate(st.createdAt)}</td></tr>`;
    }).join('');

    const enrollRows = enrollments.map((en) => {
      const st = users.find((u) => u.id === en.studentId);
      const c = courses.find((x) => x.id === en.courseId);
      if (!st || !c) return '';
      return `<tr><td class="tabular-nums">#${en.id}</td><td><strong>${esc(st.name)}</strong></td><td>${esc(st.email)}</td><td>${esc(c.courseName)}</td><td>${esc(c.category)}</td><td class="tabular-nums">${formatDate(en.enrollmentDate)}</td><td><span class="status-text ${en.progress >= 100 ? 'status-text--completed' : (en.progress > 0 ? 'status-text--progress' : 'status-text--muted')}">${statusLabel(en.progress)}</span></td><td class="num-col">${en.progress}%</td></tr>`;
    }).join('');

    return sendHtml(res, 200, renderLayout({
      title: 'Admin Console — TRAM LMS',
      activeNav: 'admin',
      session,
      body: `
        <section class="page-banner"><div class="container page-banner-row">
          <div><h1>Administrator Console</h1><p>Manage courses, syllabus modules, registered students, and platform enrollments.</p></div>
          <a href="/admin/course/add" class="btn btn-primary">Add New Course</a>
        </div></section>
        <section class="page-section page-section--tight"><div class="container">
          ${renderAlerts(urlObj)}
          <div class="stats-grid">
            <div class="stat-card"><div class="stat-label">Registered Students</div><div class="stat-number">${studentsList.length}</div><div class="stat-sub">Active learner accounts</div></div>
            <div class="stat-card"><div class="stat-label">Total Courses</div><div class="stat-number">${courses.length}</div><div class="stat-sub">${activeCourses} open for enrollment</div></div>
            <div class="stat-card"><div class="stat-label">Total Enrollments</div><div class="stat-number">${enrollments.length}</div><div class="stat-sub">${completedEnrollments} completed</div></div>
            <div class="stat-card"><div class="stat-label">Avg. Completion</div><div class="stat-number">${avgProgress}%</div><div class="stat-sub">Platform-wide progress</div></div>
          </div>
          <div class="category-bars"><h3>Course Distribution by Category</h3><div class="bar-grid">${barsHtml}</div></div>
          <div class="tab-bar" role="tablist">
            <button type="button" class="tab-btn active" role="tab" aria-selected="true" data-tab-target="panel-courses">Courses (${courses.length})</button>
            <button type="button" class="tab-btn" role="tab" aria-selected="false" data-tab-target="panel-students">Registered Students (${studentsList.length})</button>
            <button type="button" class="tab-btn" role="tab" aria-selected="false" data-tab-target="panel-enrollments">Enrollments (${enrollments.length})</button>
          </div>
          <div id="panel-courses" class="tab-panel active"><div class="table-shell"><table class="data-table"><thead><tr><th>ID</th><th>Course Title</th><th>Category</th><th>Instructor</th><th>Duration</th><th>Level</th><th>Status</th><th class="num-col">Enrolled</th><th>Actions</th></tr></thead><tbody>${courseRows}</tbody></table></div></div>
          <div id="panel-students" class="tab-panel">${studentRows ? `<div class="table-shell"><table class="data-table"><thead><tr><th>ID</th><th>Student Name</th><th>Email Address</th><th>Phone</th><th class="num-col">Enrolled Courses</th><th class="num-col">Avg. Progress</th><th>Joined</th></tr></thead><tbody>${studentRows}</tbody></table></div>` : `<div class="empty-state"><h3>No students registered yet</h3><p>Student accounts created via registration appear here.</p></div>`}</div>
          <div id="panel-enrollments" class="tab-panel">${enrollRows ? `<div class="table-shell"><table class="data-table"><thead><tr><th>ID</th><th>Student</th><th>Email</th><th>Course</th><th>Category</th><th>Enrolled Date</th><th>Status</th><th class="num-col">Progress</th></tr></thead><tbody>${enrollRows}</tbody></table></div>` : `<div class="empty-state"><h3>No enrollments recorded yet</h3><p>Live student enrollments appear here.</p></div>`}</div>
        </div></section>`
    }));
  }

  // ADMIN COURSE ADD / EDIT / DELETE
  if (pathname === '/admin/course/add' || pathname === '/admin/course/edit') {
    const isEdit = pathname === '/admin/course/edit';
    if (req.method === 'POST') {
      const form = await readFormBody(req);
      const courseData = {
        courseName: (form.courseName || '').trim(),
        instructor: (form.instructor || '').trim(),
        category: (form.category || '').trim(),
        duration: (form.duration || '').trim(),
        level: ['Beginner', 'Intermediate', 'Advanced'].includes(form.level) ? form.level : 'Beginner',
        status: ['ACTIVE', 'UPCOMING', 'ARCHIVED'].includes(form.status) ? form.status : 'ACTIVE',
        description: (form.description || '').trim()
      };
      if (isEdit) {
        const id = Number(form.id);
        const existing = courses.find((c) => c.id === id);
        if (existing) Object.assign(existing, courseData);
        return redirect(res, `/admin/dashboard?success=${encodeURIComponent(`Course "${courseData.courseName}" updated successfully.`)}`);
      } else {
        courses.unshift({ id: nextCourseId++, ...courseData });
        return redirect(res, `/admin/dashboard?success=${encodeURIComponent(`Course "${courseData.courseName}" added successfully.`)}`);
      }
    }
    const course = isEdit
      ? courses.find((c) => c.id === Number(urlObj.searchParams.get('id'))) || { id: 0, courseName: '', instructor: '', category: '', duration: '', level: 'Beginner', status: 'ACTIVE', description: '' }
      : { id: 0, courseName: '', instructor: '', category: '', duration: '', level: 'Beginner', status: 'ACTIVE', description: '' };
    return sendHtml(res, 200, renderLayout({
      title: `${isEdit ? 'Edit Course' : 'Add New Course'} — TRAM LMS`,
      activeNav: isEdit ? 'admin' : 'addCourse',
      session,
      body: `
        <section class="page-banner"><div class="container page-banner-row">
          <div><h1>${isEdit ? 'Edit Course' : 'Add New Course'}</h1><p>${isEdit ? 'Update course details and availability status.' : 'Publish a new course to the Online LMS catalog.'}</p></div>
          <a href="/admin/dashboard" class="btn btn-secondary">Back to Admin Console</a>
        </div></section>
        <section class="page-section page-section--tight"><div class="container" style="max-width:820px;">
          <div class="surface-panel">
            <form action="${isEdit ? '/admin/course/edit' : '/admin/course/add'}" method="post" data-validate="course" novalidate>
              <input type="hidden" name="csrfToken" value="${esc(session.csrfToken)}"/>
              ${isEdit ? `<input type="hidden" name="id" value="${course.id}"/>` : ''}
              <div class="form-group"><label for="courseName" class="form-label">Course Title</label><input type="text" id="courseName" name="courseName" class="form-control" value="${esc(course.courseName)}" required><span id="courseNameError" class="field-error"></span></div>
              <div class="form-grid-2">
                <div class="form-group"><label for="instructor" class="form-label">Instructor Name</label><input type="text" id="instructor" name="instructor" class="form-control" value="${esc(course.instructor)}" required><span id="instructorError" class="field-error"></span></div>
                <div class="form-group"><label for="category" class="form-label">Category</label><input type="text" id="category" name="category" class="form-control" value="${esc(course.category)}" required><span id="categoryError" class="field-error"></span></div>
              </div>
              <div class="form-grid-2">
                <div class="form-group"><label for="duration" class="form-label">Duration</label><input type="text" id="duration" name="duration" class="form-control" value="${esc(course.duration)}" required><span id="durationError" class="field-error"></span></div>
                <div class="form-group"><label for="level" class="form-label">Difficulty Level</label><select id="level" name="level" class="form-select">${['Beginner', 'Intermediate', 'Advanced'].map((l) => `<option value="${l}" ${course.level === l ? 'selected' : ''}>${l}</option>`).join('')}</select></div>
              </div>
              <div class="form-group"><label for="status" class="form-label">Enrollment Status</label><select id="status" name="status" class="form-select">${['ACTIVE', 'UPCOMING', 'ARCHIVED'].map((s) => `<option value="${s}" ${course.status === s ? 'selected' : ''}>${s}</option>`).join('')}</select></div>
              <div class="form-group"><label for="description" class="form-label">Course Description</label><textarea id="description" name="description" class="form-textarea" required>${esc(course.description)}</textarea><span id="descriptionError" class="field-error"></span></div>
              <div style="display:flex;gap:12px;justify-content:flex-end;"><a href="/admin/dashboard" class="btn btn-secondary">Cancel</a><button type="submit" class="btn btn-primary">${isEdit ? 'Save Changes' : 'Publish Course'}</button></div>
            </form>
          </div>
        </div></section>`
    }));
  }

  if (pathname === '/admin/course/delete' && req.method === 'POST') {
    const form = await readFormBody(req);
    const id = Number(form.id);
    const idx = courses.findIndex((c) => c.id === id);
    if (idx !== -1) courses.splice(idx, 1);
    return redirect(res, '/admin/dashboard?success=Course+deleted+successfully.');
  }

  sendHtml(res, 404, renderLayout({
    title: 'Page Not Found — TRAM LMS',
    activeNav: '',
    session,
    body: `<div class="container auth-shell"><div class="auth-card" style="text-align:center;"><p class="tabular-nums" style="font-size:2.25rem;font-weight:700;color:var(--accent);margin-bottom:8px;">404</p><h1>Page Not Found</h1><p>The page you requested does not exist.</p><a href="/home" class="btn btn-primary">Return Home</a></div></div>`
  }));
});

function renderLoginBody(urlObj, session, enteredEmail, errorMsg) {
  return `<div class="container auth-shell"><div class="auth-card">
    <div class="auth-header"><h1>Sign in to TRAM LMS</h1><p>Access your student learning dashboard or administrator console.</p></div>
    ${renderAlerts(urlObj, { error: errorMsg })}
    <form action="/login" method="post" data-validate="login" novalidate>
      <input type="hidden" name="csrfToken" value="${esc(session.csrfToken)}"/>
      <div class="form-group"><label for="email" class="form-label">Email Address</label><input type="email" id="email" name="email" class="form-control" value="${esc(enteredEmail)}" placeholder="student@college.edu" required><span id="emailError" class="field-error"></span></div>
      <div class="form-group"><label for="password" class="form-label">Password</label><input type="password" id="password" name="password" class="form-control" placeholder="Enter your password" required><span id="passwordError" class="field-error"></span></div>
      <button type="submit" class="btn btn-primary btn-lg btn-block">Sign In</button>
    </form>
    <div class="auth-footer">
      <p style="margin-bottom:8px;">New student? <a href="/register">Create a Student Account</a></p>
      ${needsAdminSetup() ? `<p style="margin-bottom:0;font-size:0.85rem;">Setting up for the first time? <a href="/setup-admin">Create Administrator Account</a></p>` : ''}
    </div>
  </div></div>`;
}

function renderRegisterBody(session, vals, errorMsg, isAdminSetup) {
  return `<div class="container auth-shell"><div class="auth-card">
    <div class="auth-header">
      <h1>${isAdminSetup ? 'Administrator Setup' : 'Create Student Account'}</h1>
      <p>${isAdminSetup ? 'Create the initial system administrator account. This setup page locks once an admin account exists.' : 'Register to enroll in courses, access syllabus materials, and track progress.'}</p>
    </div>
    ${errorMsg ? `<div class="alert alert-error" role="alert">${esc(errorMsg)}</div>` : ''}
    <form action="${isAdminSetup ? '/setup-admin' : '/register'}" method="post" data-validate="register" novalidate>
      <input type="hidden" name="csrfToken" value="${esc(session.csrfToken)}"/>
      <div class="form-group"><label for="name" class="form-label">${isAdminSetup ? 'Administrator Full Name' : 'Full Name'}</label><input type="text" id="name" name="name" class="form-control" value="${esc(vals.name || '')}" placeholder="${isAdminSetup ? 'Dr. Faculty Administrator' : 'Aarav Sharma'}" required><span id="nameError" class="field-error"></span></div>
      <div class="form-group"><label for="email" class="form-label">Email Address</label><input type="email" id="email" name="email" class="form-control" value="${esc(vals.email || '')}" placeholder="${isAdminSetup ? 'admin@college.edu' : 'aarav@college.edu'}" required><span id="emailError" class="field-error"></span></div>
      <div class="form-group"><label for="phone" class="form-label">Phone Number</label><input type="tel" id="phone" name="phone" class="form-control" value="${esc(vals.phone || '')}" placeholder="+91 98765 43210" required><span id="phoneError" class="field-error"></span></div>
      <div class="form-group"><label for="password" class="form-label">Password</label><input type="password" id="password" name="password" class="form-control" placeholder="Minimum 8 characters" required><span class="form-hint">Must be at least 8 characters and include both letters and numbers.</span><span id="passwordError" class="field-error"></span></div>
      <div class="form-group"><label for="confirmPassword" class="form-label">Confirm Password</label><input type="password" id="confirmPassword" name="confirmPassword" class="form-control" placeholder="Re-enter your password" required><span id="confirmPasswordError" class="field-error"></span></div>
      <button type="submit" class="btn btn-primary btn-lg btn-block">${isAdminSetup ? 'Create Administrator Account' : 'Create Student Account'}</button>
    </form>
    <div class="auth-footer">Already have an account? <a href="/login">Sign In</a></div>
  </div></div>`;
}

server.listen(PORT, '0.0.0.0', () => {
  console.log(`TRAM LMS preview server running at http://localhost:${PORT}`);
});
