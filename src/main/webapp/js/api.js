const api = {
    getBaseUrl: () => {
        const path = window.location.pathname;
        const segments = path.split('/').filter(s => s.length > 0);
        
        // If we have segments and the first one doesn't look like a page (.html), it's likely the context
        if (segments.length > 0 && !segments[0].includes('.html')) {
            return `/${segments[0]}/api`;
        }
        return '/api';
    },


    request: async (endpoint, options = {}) => {
        const url = api.getBaseUrl() + endpoint;
        try {
            const response = await fetch(url, {
                ...options,
                headers: {
                    'Content-Type': 'application/json',
                    ...(options.headers || {})
                }
            });
            
            const text = await response.text();
            let data;
            try {
                data = text ? JSON.parse(text) : {};
            } catch(e) {
                data = { status: 'error', message: 'Invalid server response' };
            }

            if (!response.ok) {
                if (response.status === 401 && !endpoint.includes('/auth')) {
                    window.location.href = 'index.html';
                }
                throw data;
            }
            return data;
        } catch (error) {
            throw error;
        }
    },

    get: (endpoint) => api.request(endpoint, { method: 'GET' }),
    post: (endpoint, body) => api.request(endpoint, {
        method: 'POST',
        body: JSON.stringify(body)
    })
};

const showToast = (message, type = 'success') => {
    const container = document.getElementById('toast-container');
    if (!container) return;
    const toast = document.createElement('div');
    toast.className = `toast ${type}`;
    toast.innerText = message;
    container.appendChild(toast);
    setTimeout(() => {
        toast.style.opacity = '0';
        setTimeout(() => toast.remove(), 300);
    }, 3000);
};
