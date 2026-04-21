document.addEventListener('DOMContentLoaded', () => {
    const loginForm = document.getElementById('login-form');
    const emailInput = document.getElementById('login-email');
    const passInput = document.getElementById('login-password');
    const loginBtn = document.getElementById('btn-login');

    // Smooth session check
    api.get('/auth?action=me')
        .then(u => { if(u.id) window.location.href = 'dashboard.html'; })
        .catch(() => {});

    if (loginForm) {
        loginForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            
            const loader = loginBtn.querySelector('.loader-dot');
            const label = loginBtn.querySelector('span');

            label.classList.add('hidden');
            loader.classList.remove('hidden');
            loginBtn.disabled = true;

            try {
                // DEMO MODE: Any password works
                const res = await api.post('/auth?action=login', {
                    email: emailInput.value,
                    password: passInput.value || 'demo123'
                });
                
                showToast('Welcome Back!', 'success');
                setTimeout(() => window.location.href = 'dashboard.html', 800);
            } catch (err) {
                showToast(err.message || 'Login Failed', 'error');
                label.classList.remove('hidden');
                loader.classList.add('hidden');
                loginBtn.disabled = false;
            }
        });
    }

    // Toggle logic for register/login if exists
    const toggle = document.getElementById('toggle-auth');
    if (toggle) {
        toggle.addEventListener('click', (e) => {
            e.preventDefault();
            const isLogin = !document.getElementById('login-form').classList.contains('hidden');
            if (isLogin) {
                document.getElementById('login-form').classList.add('hidden');
                document.getElementById('register-form').classList.remove('hidden');
                document.getElementById('auth-switch-text').innerHTML = 'Already have an account? <a href="#" id="toggle-auth" style="color:var(--primary)">Login</a>';
            } else {
                document.getElementById('login-form').classList.remove('hidden');
                document.getElementById('register-form').classList.add('hidden');
                document.getElementById('auth-switch-text').innerHTML = 'New here? <a href="#" id="toggle-auth" style="color:var(--primary)">Join Now</a>';
            }
        });
    }
});

function showToast(msg, type) {
    const container = document.getElementById('toast-container');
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
