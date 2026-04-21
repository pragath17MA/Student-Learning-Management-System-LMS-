document.addEventListener('DOMContentLoaded', () => {
    let currentUser = null;
    let courses = [];

    // Initialize UI
    const init = async () => {
        try {
            currentUser = await api.get('/auth?action=me');
            document.getElementById('user-name-display').textContent = currentUser.name;
            document.getElementById('user-role-display').textContent = currentUser.role;
            
            if (currentUser.role === 'ADMIN') {
                document.getElementById('admin-add-course').classList.remove('hidden');
            }

            renderSidebar();
            await loadContent('dashboard');
        } catch (err) {
            window.location.href = 'index.html';
        }
    };

    const renderSidebar = () => {
        const container = document.getElementById('nav-container');
        const items = [
            { id: 'dashboard', label: 'Overview', icon: 'grid' },
            { id: 'courses', label: 'My Learning', icon: 'book-open' },
            { id: 'assignments', label: 'Tasks', icon: 'check-square' },
            { id: 'settings', label: 'Settings', icon: 'settings' }
        ];

        container.innerHTML = items.map(item => `
            <li class="nav-link ${item.id === 'dashboard' ? 'active' : ''}" data-view="${item.id}">
                <i data-feather="${item.icon}"></i>
                <span>${item.label}</span>
            </li>
        `).join('');
        
        feather.replace();

        container.querySelectorAll('.nav-link').forEach(link => {
            link.addEventListener('click', () => {
                container.querySelectorAll('.nav-link').forEach(l => l.classList.remove('active'));
                link.classList.add('active');
                loadContent(link.dataset.view);
            });
        });
    };

    const loadContent = async (view) => {
        const title = document.getElementById('view-title');
        title.textContent = view.charAt(0).toUpperCase() + view.slice(1);

        if (view === 'dashboard' || view === 'courses') {
            await fetchCourses();
            renderDashboard();
        } else {
            document.getElementById('course-render').innerHTML = `<p style="color:var(--text-muted); padding: 20px;">The ${view} module is coming soon in the next update!</p>`;
        }
    };

    const fetchCourses = async () => {
        try {
            courses = await api.get('/courses');
            // Inject demo data if empty
            if (courses.length === 0) {
                await seedDemoData();
                courses = await api.get('/courses');
            }
        } catch (err) {
            showToast('Error syncing courses', 'error');
        }
    };

    const seedDemoData = async () => {
        const demo = [
            { title: 'Full Stack Development 2026', description: 'Master Java, React, and Cloud Deployments.', instructorName: 'Nexus Academy', thumbnailUrl: 'https://images.unsplash.com/photo-1498050108023-c5249f4df085?w=500' },
            { title: 'AI & Machine Learning', description: 'Neural networks and deep learning basics.', instructorName: 'AI Lab', thumbnailUrl: 'https://images.unsplash.com/photo-1677442136019-21780ecad995?w=500' }
        ];
        for (const c of demo) await api.post('/courses', c);
    };

    const renderDashboard = () => {
        // Render Stats
        const statsArea = document.getElementById('stats-render');
        const stats = [
            { label: 'Active Courses', value: courses.length, icon: 'book' },
            { label: 'Points Earned', value: '1,240', icon: 'zap' },
            { label: 'Certificates', value: '3', icon: 'award' }
        ];
        statsArea.innerHTML = stats.map(s => `
            <div class="stat-card glass">
                <p style="color: var(--text-muted); font-size: 0.85rem; font-weight: 500;">${s.label}</p>
                <h2 style="margin: 10px 0; font-size: 1.8rem;">${s.value}</h2>
                <div style="font-size: 0.75rem; color: var(--accent); display: flex; align-items: center; gap: 5px;">
                    <i data-feather="trending-up" style="width: 12px;"></i> +12% this month
                </div>
            </div>
        `).join('');

        // Render Courses
        const courseArea = document.getElementById('course-render');
        courseArea.innerHTML = courses.map(c => `
            <article class="card-nexus glass">
                <img src="${c.thumbnailUrl || 'https://images.unsplash.com/photo-1501504905252-473c47e087f8?w=500'}" class="card-img" alt="banner">
                <div class="card-body">
                    <p style="color: var(--primary); font-size: 0.75rem; font-weight: 700; text-transform: uppercase;">${c.instructorName}</p>
                    <h3 style="margin: 8px 0 12px; font-size: 1.1rem; line-height: 1.4;">${c.title}</h3>
                    <div class="progress-bar"><div class="progress-fill" style="width: ${Math.floor(Math.random() * 60 + 20)}%"></div></div>
                    <div style="display: flex; justify-content: space-between; align-items: center; margin-top: 20px;">
                        <button class="btn-premium" style="width: auto; padding: 8px 16px; font-size: 0.8rem;">Resume</button>
                        <i data-feather="bookmark" style="width: 18px; color: var(--text-muted); cursor: pointer;"></i>
                    </div>
                </div>
            </article>
        `).join('');
        feather.replace();
    };

    // Modal Operations
    const modal = document.getElementById('course-modal');
    document.getElementById('admin-add-course')?.addEventListener('click', () => modal.classList.remove('hidden'));
    document.getElementById('close-c-modal')?.addEventListener('click', () => modal.classList.add('hidden'));

    document.getElementById('course-form')?.addEventListener('submit', async (e) => {
        e.preventDefault();
        const data = {
            title: document.getElementById('c-title').value,
            description: document.getElementById('c-desc').value,
            instructorName: document.getElementById('c-instructor').value,
            thumbnailUrl: document.getElementById('c-img').value
        };
        try {
            await api.post('/courses', data);
            showToast('Course Published!', 'success');
            modal.classList.add('hidden');
            await fetchCourses();
            renderDashboard();
        } catch (err) {
            showToast('Upload Failed', 'error');
        }
    });

    document.getElementById('btn-logout').addEventListener('click', async () => {
        await api.get('/auth?action=logout');
        window.location.href = 'index.html';
    });

    init();
});

function showToast(msg, type) {
    const container = document.getElementById('toast-container');
    if(!container) return;
    const toast = document.createElement('div');
    toast.className = `toast-item glass ${type}`;
    toast.innerHTML = `<span>${msg}</span>`;
    container.appendChild(toast);
    setTimeout(() => {
        toast.style.opacity = '0';
        toast.style.transform = 'translateY(-20px)';
        setTimeout(() => toast.remove(), 400);
    }, 3000);
}
