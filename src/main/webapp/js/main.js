/**
 * Online Learning Management System (TRAM LMS) — Client-Side Interactivity & Validation
 * Vanilla JavaScript (ES6), zero external framework dependencies.
 */

(function (global) {
  'use strict';

  // Pure validation rules (exported for unit testing when run under Node.js)
  const Validators = {
    isValidName: function (val) {
      return typeof val === 'string' && /^[A-Za-z][A-Za-z\s.'-]{1,99}$/.test(val.trim());
    },
    isValidEmail: function (val) {
      return typeof val === 'string' && val.trim().length <= 120 && /^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/.test(val.trim());
    },
    isValidPhone: function (val) {
      return typeof val === 'string' && /^[0-9+\-()\s]{7,20}$/.test(val.trim());
    },
    isStrongPassword: function (val) {
      if (typeof val !== 'string' || val.length < 8 || val.length > 72) return false;
      return /[A-Za-z]/.test(val) && /[0-9]/.test(val);
    },
    isValidHttpUrl: function (val) {
      if (typeof val !== 'string') return false;
      const trimmed = val.trim().toLowerCase();
      return (trimmed.startsWith('https://') || trimmed.startsWith('http://')) && val.trim().length <= 255;
    },
    matchesCourseFilter: function (course, query, category, level) {
      const q = (query || '').trim().toLowerCase();
      const cat = (category || 'ALL').trim().toLowerCase();
      const lvl = (level || 'ALL').trim().toLowerCase();

      const matchesQuery = !q ||
        (course.name || '').toLowerCase().includes(q) ||
        (course.category || '').toLowerCase().includes(q) ||
        (course.instructor || '').toLowerCase().includes(q);
      const matchesCat = cat === 'all' || cat === '' || (course.category || '').toLowerCase() === cat;
      const matchesLvl = lvl === 'all' || lvl === '' || (course.level || '').toLowerCase() === lvl;
      return matchesQuery && matchesCat && matchesLvl;
    }
  };

  if (typeof module !== 'undefined' && module.exports) {
    module.exports = Validators;
  }

  if (typeof document === 'undefined') {
    return;
  }

  function showFieldError(input, message) {
    if (!input) return;
    input.classList.add('is-invalid');
    const errEl = document.getElementById(input.id + 'Error');
    if (errEl) {
      errEl.textContent = message;
      errEl.classList.add('visible');
    }
  }

  function clearFieldError(input) {
    if (!input) return;
    input.classList.remove('is-invalid');
    const errEl = document.getElementById(input.id + 'Error');
    if (errEl) {
      errEl.textContent = '';
      errEl.classList.remove('visible');
    }
  }

  // 1. Mobile Navigation Drawer Toggle
  function initMobileNav() {
    const header = document.querySelector('.site-header');
    const toggle = document.getElementById('navToggle');
    if (!header || !toggle) return;

    toggle.addEventListener('click', function () {
      const open = header.classList.toggle('nav-open');
      toggle.setAttribute('aria-expanded', open ? 'true' : 'false');
    });
  }

  // 2. Registration / Admin Setup Form Validation
  function initRegistrationValidation() {
    const forms = document.querySelectorAll('form[data-validate="register"]');
    forms.forEach(function (form) {
      form.addEventListener('submit', function (e) {
        let valid = true;
        const name = form.querySelector('#name');
        const email = form.querySelector('#email');
        const phone = form.querySelector('#phone');
        const password = form.querySelector('#password');
        const confirm = form.querySelector('#confirmPassword');

        [name, email, phone, password, confirm].forEach(clearFieldError);

        if (!Validators.isValidName(name.value)) {
          showFieldError(name, 'Enter a valid full name (at least 2 letters).');
          valid = false;
        }
        if (!Validators.isValidEmail(email.value)) {
          showFieldError(email, 'Enter a valid email address.');
          valid = false;
        }
        if (!Validators.isValidPhone(phone.value)) {
          showFieldError(phone, 'Enter a valid phone number (7 to 20 digits).');
          valid = false;
        }
        if (!Validators.isStrongPassword(password.value)) {
          showFieldError(password, 'Password must be at least 8 characters with letters and numbers.');
          valid = false;
        }
        if (confirm && password.value !== confirm.value) {
          showFieldError(confirm, 'Passwords do not match.');
          valid = false;
        }

        if (!valid) {
          e.preventDefault();
        }
      });
    });
  }

  // 3. Login Form Validation
  function initLoginValidation() {
    const form = document.querySelector('form[data-validate="login"]');
    if (!form) return;

    form.addEventListener('submit', function (e) {
      let valid = true;
      const email = form.querySelector('#email');
      const password = form.querySelector('#password');
      clearFieldError(email);
      clearFieldError(password);

      if (!Validators.isValidEmail(email.value)) {
        showFieldError(email, 'Enter a valid email address.');
        valid = false;
      }
      if (!password.value || password.value.length < 1) {
        showFieldError(password, 'Password is required.');
        valid = false;
      }
      if (!valid) {
        e.preventDefault();
      }
    });
  }

  // 4. Course Form Validation (Admin Add/Edit)
  function initCourseValidation() {
    const form = document.querySelector('form[data-validate="course"]');
    if (!form) return;

    form.addEventListener('submit', function (e) {
      let valid = true;
      const name = form.querySelector('#courseName');
      const instructor = form.querySelector('#instructor');
      const category = form.querySelector('#category');
      const duration = form.querySelector('#duration');
      const desc = form.querySelector('#description');

      [name, instructor, category, duration, desc].forEach(clearFieldError);

      if (!name.value.trim()) {
        showFieldError(name, 'Course title is required.');
        valid = false;
      }
      if (!instructor.value.trim()) {
        showFieldError(instructor, 'Instructor name is required.');
        valid = false;
      }
      if (!category.value.trim()) {
        showFieldError(category, 'Category is required.');
        valid = false;
      }
      if (!duration.value.trim()) {
        showFieldError(duration, 'Duration is required (e.g. 8 Weeks).');
        valid = false;
      }
      if (!desc.value.trim() || desc.value.trim().length < 20) {
        showFieldError(desc, 'Description must be at least 20 characters.');
        valid = false;
      }

      if (!valid) {
        e.preventDefault();
      }
    });
  }

  // 5. Admin Dashboard Section Tabs (Courses / Students / Enrollments)
  function initTabs() {
    const tabBtns = document.querySelectorAll('[data-tab-target]');
    if (!tabBtns.length) return;

    tabBtns.forEach(function (btn) {
      btn.addEventListener('click', function () {
        const targetId = btn.getAttribute('data-tab-target');
        tabBtns.forEach(function (b) {
          b.classList.remove('active');
          b.setAttribute('aria-selected', 'false');
        });
        document.querySelectorAll('.tab-panel').forEach(function (panel) {
          panel.classList.remove('active');
        });
        btn.classList.add('active');
        btn.setAttribute('aria-selected', 'true');
        const target = document.getElementById(targetId);
        if (target) {
          target.classList.add('active');
        }
      });
    });
  }

  // 6. Live Client-Side Course Refinement on Courses Catalog
  function initLiveCatalogFilter() {
    const searchInput = document.getElementById('liveCourseSearch');
    const categorySelect = document.getElementById('categoryFilter');
    const levelSelect = document.getElementById('levelFilter');
    const cards = document.querySelectorAll('[data-course-card]');
    const countLabel = document.getElementById('courseResultsCount');
    const emptyLive = document.getElementById('liveEmptyState');

    if (!cards.length || !searchInput) return;

    function applyFilter() {
      const q = searchInput.value;
      const cat = categorySelect ? categorySelect.value : 'ALL';
      const lvl = levelSelect ? levelSelect.value : 'ALL';
      let visibleCount = 0;

      cards.forEach(function (card) {
        const course = {
          name: card.getAttribute('data-course-name') || '',
          category: card.getAttribute('data-course-category') || '',
          instructor: card.getAttribute('data-course-instructor') || '',
          level: card.getAttribute('data-course-level') || ''
        };
        const show = Validators.matchesCourseFilter(course, q, cat, lvl);
        card.style.display = show ? '' : 'none';
        if (show) visibleCount++;
      });

      if (countLabel) {
        countLabel.textContent = visibleCount + (visibleCount === 1 ? ' course' : ' courses');
      }
      if (emptyLive) {
        emptyLive.style.display = visibleCount === 0 ? 'block' : 'none';
      }
    }

    searchInput.addEventListener('input', applyFilter);
    if (categorySelect) categorySelect.addEventListener('change', applyFilter);
    if (levelSelect) levelSelect.addEventListener('change', applyFilter);

    // Quick category filter buttons
    document.querySelectorAll('[data-quick-category]').forEach(function (btn) {
      btn.addEventListener('click', function () {
        const val = btn.getAttribute('data-quick-category');
        if (categorySelect) {
          categorySelect.value = val;
        }
        document.querySelectorAll('[data-quick-category]').forEach(function (b) {
          b.classList.toggle('active', b === btn);
        });
        applyFilter();
      });
    });
  }

  // 7. Inline Two-Step Delete Confirmation (Zero window.confirm / window.alert popups)
  function initInlineConfirm() {
    document.querySelectorAll('[data-confirm-trigger]').forEach(function (btn) {
      btn.addEventListener('click', function () {
        const targetId = btn.getAttribute('data-confirm-trigger');
        const box = document.getElementById(targetId);
        if (box) {
          box.style.display = 'inline-flex';
          btn.style.display = 'none';
        }
      });
    });

    document.querySelectorAll('[data-confirm-cancel]').forEach(function (btn) {
      btn.addEventListener('click', function () {
        const targetId = btn.getAttribute('data-confirm-cancel');
        const box = document.getElementById(targetId);
        const trigger = document.querySelector('[data-confirm-trigger="' + targetId + '"]');
        if (box) box.style.display = 'none';
        if (trigger) trigger.style.display = 'inline-flex';
      });
    });
  }

  document.addEventListener('DOMContentLoaded', function () {
    initMobileNav();
    initRegistrationValidation();
    initLoginValidation();
    initCourseValidation();
    initTabs();
    initLiveCatalogFilter();
    initInlineConfirm();
  });
})(typeof window !== 'undefined' ? window : globalThis);
