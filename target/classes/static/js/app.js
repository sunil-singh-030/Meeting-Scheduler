document.addEventListener('DOMContentLoaded', () => {
    const message = document.querySelector('.message');
    if (message) {
        message.textContent = '';
    }
    updateAuthUi();
});

const TOKEN_STORAGE_KEY = 'meeting_scheduler_token';

function getToken() {
    return localStorage.getItem(TOKEN_STORAGE_KEY) || '';
}

function setToken(token) {
    if (token) {
        localStorage.setItem(TOKEN_STORAGE_KEY, token);
    } else {
        localStorage.removeItem(TOKEN_STORAGE_KEY);
    }
}

function clearToken() {
    localStorage.removeItem(TOKEN_STORAGE_KEY);
}

function decodeJwtPayload(token) {
    if (!token) {
        return null;
    }

    try {
        const payload = token.split('.')[1];
        const normalized = payload.replace(/-/g, '+').replace(/_/g, '/');
        return JSON.parse(atob(normalized));
    } catch (error) {
        return null;
    }
}

function getCurrentUsername() {
    const payload = decodeJwtPayload(getToken());
    return payload?.sub || '';
}

function updateAuthUi() {
    const authLink = document.querySelector('[data-auth-link]');
    const authStatus = document.querySelector('[data-auth-status]');
    const token = getToken();
    const username = getCurrentUsername();

    if (authLink) {
        authLink.textContent = token ? 'Sign out' : 'Sign in';
        authLink.href = token ? '#' : '/login';
        if (token) {
            authLink.setAttribute('data-logout', 'true');
        } else {
            authLink.removeAttribute('data-logout');
        }
        authLink.classList.toggle('is-authenticated', Boolean(token));
    }

    if (authStatus) {
        authStatus.textContent = token ? `Signed in as ${username || 'user'}` : 'Signed out';
        authStatus.classList.toggle('is-authenticated', Boolean(token));
    }
}

window.getToken = getToken;
window.setToken = setToken;
window.clearToken = clearToken;
window.getCurrentUsername = getCurrentUsername;

window.apiRequest = async function(path, options = {}) {
    const headers = new Headers(options.headers || {});
    const token = getToken();

    if (token) {
        headers.set('Authorization', `Bearer ${token}`);
    }

    if (options.body && !headers.has('Content-Type')) {
        headers.set('Content-Type', 'application/json');
    }

    const response = await fetch(path, { ...options, headers });

    if (response.status === 401 || response.status === 403) {
        clearToken();
        if (window.location.pathname !== '/login') {
            window.location.href = '/login';
        }
        throw new Error('Authentication required');
    }

    return response;
};

window.logout = function() {
    clearToken();
    updateAuthUi();
    window.location.href = '/login';
};

document.addEventListener('click', (event) => {
    const trigger = event.target.closest('[data-logout]');
    if (trigger) {
        event.preventDefault();
        window.logout();
    }
});
