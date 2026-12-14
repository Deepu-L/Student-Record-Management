(function () {
    'use strict';

    let backdropEl = null;
    let lastFocusedEl = null;

    function escapeHtml(value) {
        if (value === null || value === undefined) return '';
        return String(value)
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;')
            .replace(/'/g, '&#39;');
    }

    function getInitials(name) {
        if (!name || !name.trim()) return 'ST';
        const parts = name.trim().split(/\s+/);
        if (parts.length > 1) {
            return (parts[0][0] + parts[parts.length - 1][0]).toUpperCase();
        }
        return name.trim().substring(0, 2).toUpperCase();
    }

    function ensureModalExists() {
        if (backdropEl) return backdropEl;

        backdropEl = document.createElement('div');
        backdropEl.className = 'student-modal-backdrop';
        backdropEl.id = 'studentModalBackdrop';
        backdropEl.setAttribute('role', 'dialog');
        backdropEl.setAttribute('aria-modal', 'true');
        backdropEl.setAttribute('aria-labelledby', 'studentModalName');

        backdropEl.innerHTML = `
            <div class="student-modal-box" id="studentModalBox">
                <div class="student-modal-header">
                    <div class="student-modal-identity">
                        <div class="student-modal-avatar" id="studentModalAvatar">ST</div>
                        <div>
                            <h2 class="student-modal-name" id="studentModalName">Loading...</h2>
                            <div class="student-modal-badges">
                                <span class="usn-badge" id="studentModalUsn">---</span>
                                <span class="sem-pill" id="studentModalSem">---</span>
                                <span class="page-subtitle" id="studentModalDept" style="font-size: 0.85rem;">---</span>
                            </div>
                        </div>
                    </div>
                    <button type="button" class="student-modal-close" id="studentModalCloseBtn" aria-label="Close student details">&times;</button>
                </div>

                <div id="studentModalBody"></div>
            </div>
        `;

        document.body.appendChild(backdropEl);

        const modalBox = document.getElementById('studentModalBox');
        modalBox.addEventListener('mousemove', (e) => {
            const rect = modalBox.getBoundingClientRect();
            modalBox.style.setProperty('--mx', `${e.clientX - rect.left}px`);
            modalBox.style.setProperty('--y', `${e.clientY - rect.top}px`);
        });

        document.getElementById('studentModalCloseBtn').addEventListener('click', closeModal);
        backdropEl.addEventListener('click', (e) => {
            if (e.target === backdropEl) {
                closeModal();
            }
        });
        document.addEventListener('keydown', (e) => {
            if (e.key === 'Escape' && backdropEl.classList.contains('open')) {
                closeModal();
            }
        });

        return backdropEl;
    }

    function renderLoading() {
        const body = document.getElementById('studentModalBody');
        document.getElementById('studentModalAvatar').textContent = '...';
        document.getElementById('studentModalName').textContent = 'Loading Student Record';
        document.getElementById('studentModalUsn').textContent = 'PLEASE WAIT';
        document.getElementById('studentModalSem').textContent = '---';
        document.getElementById('studentModalDept').textContent = '';
        body.innerHTML = '<p class="page-subtitle" style="padding: 20px 0;">Fetching student details and subject marks...</p>';
    }

    function renderError(message) {
        const body = document.getElementById('studentModalBody');
        document.getElementById('studentModalName').textContent = 'Unable to Load Student';
        body.innerHTML = `
            <div class="alert alert-error">${escapeHtml(message || 'Could not load student record.')}</div>
            <div class="student-modal-actions">
                <button type="button" class="btn btn-secondary" id="modalErrorCloseBtn">Close</button>
            </div>
        `;
        document.getElementById('modalErrorCloseBtn').addEventListener('click', closeModal);
    }

    function renderStudent(student) {
        document.getElementById('studentModalAvatar').textContent = getInitials(student.fullName);
        document.getElementById('studentModalName').textContent = student.fullName || 'Student';
        document.getElementById('studentModalUsn').textContent = student.usn || '--';
        document.getElementById('studentModalSem').textContent = student.semester ? `Sem ${student.semester}` : '--';
        document.getElementById('studentModalDept').textContent = student.department || '';

        const subjects = [
            { label: 'Subject 1', score: student.subject1Marks },
            { label: 'Subject 2', score: student.subject2Marks },
            { label: 'Subject 3', score: student.subject3Marks },
            { label: 'Subject 4', score: student.subject4Marks },
            { label: 'Subject 5', score: student.subject5Marks }
        ];

        const marksCardsHtml = subjects.map((sub, idx) => {
            const hasScore = sub.score !== null && sub.score !== undefined;
            const numericScore = hasScore ? Math.max(0, Math.min(100, Number(sub.score))) : 0;
            const tierClass = !hasScore ? '' : (numericScore >= 85 ? 'tier-high' : (numericScore < 55 ? 'tier-low' : ''));
            return `
                <div class="modal-subject-card ${tierClass}" data-target-score="${hasScore ? numericScore : ''}" style="animation: cardSlideIn 0.35s cubic-bezier(0.22,1,0.36,1) ${idx * 0.05}s both;">
                    <div class="modal-subject-top">
                        <div class="modal-subject-label">${escapeHtml(sub.label)}</div>
                        <div class="modal-subject-score">${hasScore ? `<span class="modal-score-num" data-score="${numericScore}">0</span><span style="font-size:0.72rem;color:#94a3b8;font-weight:500;">/100</span>` : '--'}</div>
                    </div>
                    <div class="modal-subject-bar">
                        <div class="modal-subject-fill" data-width="${numericScore}" style="width: 0%;"></div>
                    </div>
                </div>
            `;
        }).join('');

        const resultBadgeClass = student.resultStatus === 'Pass' ? 'result-badge-pass' : 'result-badge-fail';
        const resultBadgeHtml = student.hasMarks
            ? `<span class="${resultBadgeClass}">${escapeHtml(student.resultStatus)} &bull; Grade ${escapeHtml(student.grade)}</span>`
            : `<span class="sem-pill">Marks Not Entered</span>`;

        const totalSummary = student.hasMarks
            ? `<strong>${escapeHtml(student.totalMarks)} / 500</strong>`
            : '--';
        const pctSummary = student.hasMarks
            ? `<strong>${escapeHtml(student.percentage)}%</strong>`
            : '--';

        const body = document.getElementById('studentModalBody');
        body.innerHTML = `
            <div class="modal-details-grid">
                <div class="modal-detail-card">
                    <div class="detail-label">Email Address</div>
                    <div class="detail-value" style="font-size:0.95rem;word-break:break-word;">${escapeHtml(student.email || '--')}</div>
                </div>
                <div class="modal-detail-card">
                    <div class="detail-label">Phone Number</div>
                    <div class="detail-value" style="font-size:0.95rem;">${escapeHtml(student.phoneNumber || '--')}</div>
                </div>
                <div class="modal-detail-card">
                    <div class="detail-label">Gender</div>
                    <div class="detail-value" style="font-size:0.95rem;">${escapeHtml(student.gender || '--')}</div>
                </div>
                <div class="modal-detail-card">
                    <div class="detail-label">Date of Birth</div>
                    <div class="detail-value" style="font-size:0.95rem;">${escapeHtml(student.dateOfBirth || '--')}</div>
                </div>
                <div class="modal-detail-card full-span">
                    <div class="detail-label">Residential Address</div>
                    <div class="detail-value" style="font-size:0.95rem;">${escapeHtml(student.address || '--')}</div>
                </div>
            </div>

            <div class="modal-marks-section">
                <div class="modal-marks-head">
                    <span class="modal-marks-title">Academic Marks (5 Subjects)</span>
                    ${resultBadgeHtml}
                </div>
                <div class="modal-marks-grid">
                    ${marksCardsHtml}
                </div>
                <div class="modal-marks-footer">
                    <span>Total Marks: ${totalSummary}</span>
                    <span>Percentage: ${pctSummary}</span>
                    <span>Grade: <strong>${escapeHtml(student.grade || 'N/A')}</strong></span>
                </div>
            </div>

            <div class="student-modal-actions">
                <a href="/students/edit/${encodeURIComponent(student.id)}" class="btn btn-primary btn-sm">Edit Details</a>
                <a href="/students/delete-confirm/${encodeURIComponent(student.id)}" class="btn btn-danger btn-sm">Delete</a>
                <button type="button" class="btn btn-secondary btn-sm" id="modalCloseActionBtn">Close</button>
            </div>
        `;

        document.getElementById('modalCloseActionBtn').addEventListener('click', closeModal);

        // Cursor spotlight on each of the 5 subject cards + animate bars & count-up
        const subjectCards = body.querySelectorAll('.modal-subject-card');
        subjectCards.forEach((card) => {
            card.addEventListener('mousemove', (e) => {
                const rect = card.getBoundingClientRect();
                card.style.setProperty('--sx', `${e.clientX - rect.left}px`);
                card.style.setProperty('--sy', `${e.clientY - rect.top}px`);
            });
        });

        requestAnimationFrame(() => {
            setTimeout(() => {
                body.querySelectorAll('.modal-subject-fill').forEach((fill) => {
                    fill.style.width = `${fill.getAttribute('data-width') || 0}%`;
                });
                body.querySelectorAll('.modal-score-num').forEach((el) => {
                    const target = parseInt(el.getAttribute('data-score'), 10) || 0;
                    const duration = 550;
                    const start = performance.now();
                    function step(now) {
                        const progress = Math.min((now - start) / duration, 1);
                        const eased = 1 - Math.pow(1 - progress, 3);
                        el.textContent = Math.round(eased * target);
                        if (progress < 1) requestAnimationFrame(step);
                    }
                    requestAnimationFrame(step);
                });
            }, 60);
        });
    }

    function openModal(studentId) {
        if (!studentId) return;
        lastFocusedEl = document.activeElement;
        const backdrop = ensureModalExists();
        renderLoading();
        backdrop.classList.add('open');
        document.body.style.overflow = 'hidden';

        fetch(`/api/students/${encodeURIComponent(studentId)}`, {
            headers: { 'Accept': 'application/json' },
            credentials: 'same-origin'
        })
            .then((response) => {
                if (!response.ok) {
                    throw new Error('Failed to load student details.');
                }
                return response.json();
            })
            .then((data) => {
                renderStudent(data);
                const closeBtn = document.getElementById('studentModalCloseBtn');
                if (closeBtn) closeBtn.focus();
            })
            .catch((err) => {
                renderError(err.message);
            });
    }

    function closeModal() {
        if (!backdropEl) return;
        backdropEl.classList.remove('open');
        document.body.style.overflow = '';
        if (lastFocusedEl && typeof lastFocusedEl.focus === 'function') {
            lastFocusedEl.focus();
        }
    }

    function bindTriggers() {
        document.addEventListener('click', (e) => {
            const triggerBtn = e.target.closest('[data-student-modal-id]');
            if (triggerBtn) {
                e.preventDefault();
                openModal(triggerBtn.getAttribute('data-student-modal-id'));
                return;
            }

            const row = e.target.closest('.clickable-student-row[data-student-id]');
            if (row) {
                if (e.target.closest('a, button, form, input, select')) {
                    return;
                }
                openModal(row.getAttribute('data-student-id'));
            }
        });
    }

    window.StudentModal = {
        open: openModal,
        close: closeModal
    };

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', bindTriggers);
    } else {
        bindTriggers();
    }
})();
