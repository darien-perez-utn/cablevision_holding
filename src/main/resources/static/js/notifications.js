/**
 * Sistema de Notificaciones en Tiempo Real
 * Gestiona notificaciones del sistema con contador dinámico
 */

class NotificationSystem {
    constructor() {
        this.notifications = [];
        this.currentUser = null;
        this.storageKey = 'notifications'; // Se actualizará con el usuario
        this.init();
    }

    async init() {
        // Obtener usuario actual
        await this.loadCurrentUser();
        
        // Cargar notificaciones del localStorage
        this.loadNotifications();
        
        // Event listeners
        document.getElementById('notificationBtn')?.addEventListener('click', () => {
            this.toggleDropdown();
        });

        document.getElementById('markAllRead')?.addEventListener('click', () => {
            this.markAllAsRead();
        });

        document.getElementById('clearAll')?.addEventListener('click', () => {
            this.clearAll();
        });

        // Cerrar dropdown al hacer click fuera
        document.addEventListener('click', (e) => {
            if (!e.target.closest('.notification-container')) {
                this.closeDropdown();
            }
        });

        // Simular nuevas notificaciones (eliminar en producción)
        this.simulateNotifications();
    }

    async loadCurrentUser() {
        try {
            const response = await fetch('/api/user/current');
            if (response.ok) {
                const userData = await response.json();
                this.currentUser = userData.username;
                // Clave de localStorage específica por usuario
                this.storageKey = `notifications_${this.currentUser}`;
            } else {
                // Fallback si no hay usuario autenticado
                this.currentUser = 'guest';
                this.storageKey = 'notifications_guest';
            }
        } catch (error) {
            console.error('Error al cargar usuario:', error);
            this.currentUser = 'guest';
            this.storageKey = 'notifications_guest';
        }
    }

    loadNotifications() {
        const stored = localStorage.getItem(this.storageKey);
        if (stored) {
            this.notifications = JSON.parse(stored);
            this.updateUI();
        } else {
            // Notificaciones de ejemplo
            this.notifications = [
                {
                    id: Date.now(),
                    type: 'info',
                    title: 'Bienvenido al sistema',
                    message: 'Sistema de gestión de holding inicializado correctamente',
                    timestamp: new Date().toISOString(),
                    read: false
                }
            ];
            this.saveNotifications();
            this.updateUI();
        }
    }

    saveNotifications() {
        localStorage.setItem(this.storageKey, JSON.stringify(this.notifications));
    }

    addNotification(type, title, message) {
        const notification = {
            id: Date.now(),
            type: type, // 'success', 'info', 'warning', 'error'
            title: title,
            message: message,
            timestamp: new Date().toISOString(),
            read: false
        };

        this.notifications.unshift(notification);
        
        // Limitar a 50 notificaciones
        if (this.notifications.length > 50) {
            this.notifications = this.notifications.slice(0, 50);
        }

        this.saveNotifications();
        this.updateUI();
        this.showToast(notification);
    }

    toggleDropdown() {
        const dropdown = document.getElementById('notificationDropdown');
        dropdown.classList.toggle('show');
    }

    closeDropdown() {
        const dropdown = document.getElementById('notificationDropdown');
        dropdown?.classList.remove('show');
    }

    markAsRead(id) {
        const notification = this.notifications.find(n => n.id === id);
        if (notification) {
            notification.read = true;
            this.saveNotifications();
            this.updateUI();
        }
    }

    markAllAsRead() {
        this.notifications.forEach(n => n.read = true);
        this.saveNotifications();
        this.updateUI();
    }

    clearAll() {
        if (confirm('¿Estás seguro de eliminar todas las notificaciones?')) {
            this.notifications = [];
            this.saveNotifications();
            this.updateUI();
        }
    }

    deleteNotification(id) {
        this.notifications = this.notifications.filter(n => n.id !== id);
        this.saveNotifications();
        this.updateUI();
    }

    updateUI() {
        this.updateBadge();
        this.renderNotifications();
    }

    updateBadge() {
        const unreadCount = this.notifications.filter(n => !n.read).length;
        const badge = document.getElementById('notificationBadge');
        
        if (badge) {
            if (unreadCount > 0) {
                badge.textContent = unreadCount > 99 ? '99+' : unreadCount;
                badge.style.display = 'flex';
            } else {
                badge.style.display = 'none';
            }
        }
    }

    renderNotifications() {
        const container = document.getElementById('notificationList');
        if (!container) return;

        if (this.notifications.length === 0) {
            container.innerHTML = `
                <div class="notification-empty">
                    <i class="fas fa-bell-slash"></i>
                    <p>No hay notificaciones</p>
                </div>
            `;
            return;
        }

        container.innerHTML = this.notifications.map(n => `
            <div class="notification-item ${n.read ? 'read' : 'unread'}" data-id="${n.id}">
                <div class="notification-icon ${n.type}">
                    <i class="fas ${this.getIcon(n.type)}"></i>
                </div>
                <div class="notification-content">
                    <h6 class="notification-title">${n.title}</h6>
                    <p class="notification-message">${n.message}</p>
                    <small class="notification-time">${this.formatTime(n.timestamp)}</small>
                </div>
                <div class="notification-actions">
                    ${!n.read ? `<button class="btn-mark-read" onclick="notificationSystem.markAsRead(${n.id})" title="Marcar como leído">
                        <i class="fas fa-check"></i>
                    </button>` : ''}
                    <button class="btn-delete" onclick="notificationSystem.deleteNotification(${n.id})" title="Eliminar">
                        <i class="fas fa-times"></i>
                    </button>
                </div>
            </div>
        `).join('');
    }

    getIcon(type) {
        const icons = {
            'success': 'fa-check-circle',
            'info': 'fa-info-circle',
            'warning': 'fa-exclamation-triangle',
            'error': 'fa-exclamation-circle'
        };
        return icons[type] || 'fa-bell';
    }

    formatTime(timestamp) {
        const date = new Date(timestamp);
        const now = new Date();
        const diff = Math.floor((now - date) / 1000); // segundos

        if (diff < 60) return 'Ahora';
        if (diff < 3600) return `Hace ${Math.floor(diff / 60)} min`;
        if (diff < 86400) return `Hace ${Math.floor(diff / 3600)} h`;
        if (diff < 604800) return `Hace ${Math.floor(diff / 86400)} días`;
        
        return date.toLocaleDateString('es-ES', { 
            day: '2-digit', 
            month: 'short', 
            hour: '2-digit', 
            minute: '2-digit' 
        });
    }

    showToast(notification) {
        // Crear toast temporal
        const toast = document.createElement('div');
        toast.className = `notification-toast ${notification.type}`;
        toast.innerHTML = `
            <div class="toast-icon">
                <i class="fas ${this.getIcon(notification.type)}"></i>
            </div>
            <div class="toast-content">
                <strong>${notification.title}</strong>
                <p>${notification.message}</p>
            </div>
            <button class="toast-close" onclick="this.parentElement.remove()">
                <i class="fas fa-times"></i>
            </button>
        `;

        document.body.appendChild(toast);

        // Animación de entrada
        setTimeout(() => toast.classList.add('show'), 10);

        // Auto-cerrar después de 5 segundos
        setTimeout(() => {
            toast.classList.remove('show');
            setTimeout(() => toast.remove(), 300);
        }, 5000);
    }

    // Simular notificaciones (eliminar en producción)
    simulateNotifications() {
        const examples = [
            { type: 'success', title: 'Operación exitosa', message: 'El vendedor ha sido creado correctamente' },
            { type: 'info', title: 'Nueva actualización', message: 'Sistema actualizado a la versión 1.1' },
            { type: 'warning', title: 'Atención requerida', message: 'Hay 3 empresas pendientes de revisión' },
            { type: 'error', title: 'Error detectado', message: 'No se pudo conectar con el servidor' }
        ];

        // Agregar notificación cada 30 segundos (solo para demo)
        // Comentar o eliminar en producción
        /*
        setInterval(() => {
            const random = examples[Math.floor(Math.random() * examples.length)];
            this.addNotification(random.type, random.title, random.message);
        }, 30000);
        */
    }
}

// Inicializar sistema de notificaciones
let notificationSystem;
document.addEventListener('DOMContentLoaded', () => {
    notificationSystem = new NotificationSystem();
    // Exponer globalmente para acceso desde otros scripts
    window.notificationSystem = notificationSystem;
});

// Funciones globales para llamar desde backend
function addSuccessNotification(title, message) {
    notificationSystem?.addNotification('success', title, message);
}

function addInfoNotification(title, message) {
    notificationSystem?.addNotification('info', title, message);
}

function addWarningNotification(title, message) {
    notificationSystem?.addNotification('warning', title, message);
}

function addErrorNotification(title, message) {
    notificationSystem?.addNotification('error', title, message);
}
