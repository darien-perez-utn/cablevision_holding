/**
 * Helper para integrar notificaciones con llamadas AJAX/Fetch
 * Intercepta respuestas del backend y muestra notificaciones automáticamente
 */

// Wrapper para fetch que muestra notificaciones automáticas
window.fetchWithNotifications = async function(url, options = {}) {
    try {
        const response = await fetch(url, options);
        const data = await response.json();
        
        // Si la respuesta tiene estructura de notificación
        if (data.success !== undefined) {
            if (data.success) {
                // Éxito
                if (data.title && data.message) {
                    addSuccessNotification(data.title, data.message);
                }
            } else {
                // Error
                if (data.title && data.message) {
                    addErrorNotification(data.title, data.message);
                }
            }
        }
        
        // Si hay errores de validación
        if (data.errors && Array.isArray(data.errors)) {
            data.errors.forEach(error => {
                addErrorNotification('Error de validación', error.message || error);
            });
        }
        
        return { response, data };
    } catch (error) {
        console.error('Error en fetchWithNotifications:', error);
        addErrorNotification('Error de conexión', 'No se pudo completar la operación');
        throw error;
    }
};

// Interceptor global para fetch (opcional - usar con cuidado)
const originalFetch = window.fetch;
window.fetch = async function(...args) {
    try {
        const response = await originalFetch(...args);
        
        // Solo interceptar si es una llamada a nuestra API
        const url = args[0];
        if (typeof url === 'string' && url.includes('/api/')) {
            // Clonar respuesta para poder leerla dos veces
            const clonedResponse = response.clone();
            
            try {
                const data = await clonedResponse.json();
                
                // Mostrar notificación si hay mensaje
                if (data.success && data.title && data.message) {
                    addSuccessNotification(data.title, data.message);
                } else if (data.success === false && data.title && data.message) {
                    addErrorNotification(data.title, data.message);
                }
            } catch (e) {
                // No es JSON, ignorar
            }
        }
        
        return response;
    } catch (error) {
        console.error('Error en fetch:', error);
        addErrorNotification('Error de conexión', 'No se pudo completar la operación');
        throw error;
    }
};

// Helper para formularios con notificaciones
function setupFormWithNotifications(formSelector, options = {}) {
    const form = document.querySelector(formSelector);
    if (!form) return;
    
    form.addEventListener('submit', async function(e) {
        e.preventDefault();
        
        const formData = new FormData(form);
        const jsonData = Object.fromEntries(formData.entries());
        
        const url = options.url || form.action;
        const method = options.method || form.method || 'POST';
        
        try {
            const response = await fetch(url, {
                method: method,
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify(jsonData)
            });
            
            const data = await response.json();
            
            if (response.ok && data.success) {
                addSuccessNotification(
                    data.title || 'Operación exitosa',
                    data.message || 'Los datos se guardaron correctamente'
                );
                
                // Callback de éxito
                if (options.onSuccess) {
                    options.onSuccess(data);
                } else {
                    // Redirigir o recargar por defecto
                    if (options.redirectUrl) {
                        setTimeout(() => {
                            window.location.href = options.redirectUrl;
                        }, 1500);
                    } else {
                        form.reset();
                    }
                }
            } else {
                addErrorNotification(
                    data.title || 'Error',
                    data.message || 'No se pudo completar la operación'
                );
                
                if (options.onError) {
                    options.onError(data);
                }
            }
        } catch (error) {
            console.error('Error:', error);
            addErrorNotification(
                'Error de conexión',
                'No se pudo conectar con el servidor'
            );
            
            if (options.onError) {
                options.onError(error);
            }
        }
    });
}

// Helper para botones de eliminar con confirmación
function setupDeleteButtonWithNotifications(buttonSelector, options = {}) {
    document.querySelectorAll(buttonSelector).forEach(button => {
        button.addEventListener('click', async function(e) {
            e.preventDefault();
            
            const confirmMessage = options.confirmMessage || '¿Estás seguro de eliminar este elemento?';
            
            if (!confirm(confirmMessage)) {
                return;
            }
            
            const url = options.getUrl ? options.getUrl(button) : button.dataset.url;
            
            try {
                const response = await fetch(url, {
                    method: 'DELETE',
                    headers: {
                        'Content-Type': 'application/json'
                    }
                });
                
                const data = await response.json();
                
                if (response.ok && data.success) {
                    addSuccessNotification(
                        data.title || 'Elemento eliminado',
                        data.message || 'El elemento fue eliminado correctamente'
                    );
                    
                    // Callback de éxito
                    if (options.onSuccess) {
                        options.onSuccess(data, button);
                    } else {
                        // Remover elemento del DOM por defecto
                        const row = button.closest('tr') || button.closest('.card') || button.closest('.item');
                        if (row) {
                            row.style.opacity = '0';
                            setTimeout(() => row.remove(), 300);
                        }
                    }
                } else {
                    addErrorNotification(
                        data.title || 'Error al eliminar',
                        data.message || 'No se pudo eliminar el elemento'
                    );
                }
            } catch (error) {
                console.error('Error:', error);
                addErrorNotification(
                    'Error de conexión',
                    'No se pudo conectar con el servidor'
                );
            }
        });
    });
}

// Ejemplos de uso:
/*

// 1. Formulario con notificaciones automáticas
setupFormWithNotifications('#formVendedor', {
    url: '/api/vendedores',
    method: 'POST',
    redirectUrl: '/admin/vendedores',
    onSuccess: (data) => {
        console.log('Vendedor creado:', data);
    }
});

// 2. Botones de eliminar con confirmación
setupDeleteButtonWithNotifications('.btn-delete', {
    confirmMessage: '¿Estás seguro de eliminar este vendedor?',
    getUrl: (button) => `/api/vendedores/${button.dataset.id}`,
    onSuccess: (data, button) => {
        // Remover fila de la tabla
        button.closest('tr').remove();
    }
});

// 3. Fetch manual con notificaciones
async function crearEmpresa(empresaData) {
    const { response, data } = await fetchWithNotifications('/api/empresas', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(empresaData)
    });
    
    if (data.success) {
        console.log('Empresa creada:', data.data);
    }
}

*/
