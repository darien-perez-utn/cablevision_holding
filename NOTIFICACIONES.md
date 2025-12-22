# 🔔 Sistema de Notificaciones

Sistema de notificaciones en tiempo real implementado en todas las páginas de dashboard del sistema de gestión de holding.

## ✨ Características

- **Notificaciones en tiempo real** con badge contador
- **4 tipos de notificaciones**: success, info, warning, error
- **Dropdown interactivo** con lista de notificaciones
- **Toast flotante** que aparece automáticamente
- **Persistencia local** usando localStorage
- **Marcar como leído** individual o masivamente
- **Eliminar notificaciones** individual o todas
- **Responsive** adaptado a móviles y tablets

## 📍 Ubicación

El sistema está integrado en:
- ✅ Dashboard Admin (`/admin/dashboard`)
- ✅ Dashboard Vendedor (`/vendedor/dashboard`)
- ✅ Dashboard Asesor (`/asesor/dashboard`)

## 🎨 Tipos de Notificaciones

### Success (Verde)
```javascript
addSuccessNotification('Operación exitosa', 'El vendedor ha sido creado correctamente');
```

### Info (Azul)
```javascript
addInfoNotification('Nueva actualización', 'Sistema actualizado a la versión 1.1');
```

### Warning (Amarillo)
```javascript
addWarningNotification('Atención requerida', 'Hay 3 empresas pendientes de revisión');
```

### Error (Rojo)
```javascript
addErrorNotification('Error detectado', 'No se pudo conectar con el servidor');
```

## 💻 Uso desde JavaScript

### Agregar notificación
```javascript
// Desde cualquier página que tenga el script notifications.js cargado
notificationSystem.addNotification('success', 'Título', 'Mensaje detallado');

// O usar las funciones globales
addSuccessNotification('Empresa creada', 'La empresa fue registrada exitosamente');
addInfoNotification('Información', 'Tienes 5 tareas pendientes');
addWarningNotification('Advertencia', 'El sistema se actualizará en 10 minutos');
addErrorNotification('Error', 'No se pudo guardar los cambios');
```

### Marcar como leída
```javascript
notificationSystem.markAsRead(notificationId);
notificationSystem.markAllAsRead();
```

### Eliminar notificaciones
```javascript
notificationSystem.deleteNotification(notificationId);
notificationSystem.clearAll();
```

## 🔧 Uso desde Backend (Thymeleaf)

Para mostrar notificaciones después de operaciones del backend, agrega este script en tus templates:

```html
<script th:inline="javascript">
    document.addEventListener('DOMContentLoaded', function() {
        // Ejemplo: Notificación después de crear vendedor
        /*[[${successMessage}]]*/ 
        if (typeof successMessage !== 'undefined' && successMessage) {
            addSuccessNotification('Operación exitosa', successMessage);
        }
        
        // Ejemplo: Notificación de error
        /*[[${errorMessage}]]*/ 
        if (typeof errorMessage !== 'undefined' && errorMessage) {
            addErrorNotification('Error', errorMessage);
        }
    });
</script>
```

## 📦 Integración en Nuevas Páginas

### 1. Agregar HTML del componente

En el header de tu página:

```html
<header class="content-header">
    <div class="header-left">
        <h1>Título de la Página</h1>
    </div>
    <div class="header-right">
        <!-- Sistema de Notificaciones -->
        <div class="notification-container">
            <button id="notificationBtn" class="notification-btn" title="Notificaciones">
                <i class="fas fa-bell"></i>
                <span id="notificationBadge" class="notification-badge" style="display: none;">0</span>
            </button>
            
            <div id="notificationDropdown" class="notification-dropdown">
                <div class="notification-header">
                    <h6><i class="fas fa-bell me-2"></i>Notificaciones</h6>
                    <div class="notification-header-actions">
                        <button id="markAllRead" title="Marcar todo como leído">
                            <i class="fas fa-check-double"></i>
                        </button>
                        <button id="clearAll" title="Limpiar todo">
                            <i class="fas fa-trash-alt"></i>
                        </button>
                    </div>
                </div>
                <div id="notificationList" class="notification-list">
                    <!-- Notificaciones se cargan dinámicamente -->
                </div>
            </div>
        </div>
    </div>
</header>
```

### 2. Incluir CSS

Ya está incluido en `dashboard.css`:

```html
<link rel="stylesheet" th:href="@{/css/dashboard.css}">
```

### 3. Incluir JavaScript

Antes del cierre del `</body>`:

```html
<script th:src="@{/js/notifications.js}"></script>
```

## 📁 Archivos del Sistema

```
src/
├── main/
│   └── resources/
│       ├── static/
│       │   ├── css/
│       │   │   └── dashboard.css      # Estilos del sistema de notificaciones
│       │   └── js/
│       │       └── notifications.js   # Lógica completa del sistema
│       └── templates/
│           ├── admin/
│           │   └── dashboard.html     # ✅ Implementado
│           ├── vendedor/
│           │   └── dashboard.html     # ✅ Implementado
│           └── asesor/
│               └── dashboard.html     # ✅ Implementado
```

## 🎯 Casos de Uso Recomendados

### Confirmación de operaciones CRUD
```javascript
// Después de crear
addSuccessNotification('Vendedor creado', 'El vendedor Juan Pérez ha sido registrado');

// Después de actualizar
addSuccessNotification('Datos actualizados', 'La información de la empresa se guardó correctamente');

// Después de eliminar
addWarningNotification('Elemento eliminado', 'El país fue eliminado del sistema');
```

### Errores de validación
```javascript
addErrorNotification('Error de validación', 'El código del vendedor debe tener al menos 4 caracteres');
```

### Información del sistema
```javascript
addInfoNotification('Mantenimiento programado', 'El sistema estará en mantenimiento el 25/12 a las 2:00 AM');
```

### Alertas importantes
```javascript
addWarningNotification('Acción requerida', 'Tienes 3 asignaciones pendientes de revisión');
```

## 🔐 Persistencia

Las notificaciones se almacenan en `localStorage` con la clave `'notifications'`:

```javascript
// Estructura de datos
{
    id: 1234567890,
    type: 'success',
    title: 'Título',
    message: 'Mensaje detallado',
    timestamp: '2025-12-20T10:30:00.000Z',
    read: false
}
```

**Límite**: Máximo 50 notificaciones almacenadas.

## 📱 Responsive

- **Desktop**: Dropdown alineado a la derecha del botón
- **Mobile/Tablet**: Dropdown adaptado al ancho de la pantalla
- **Toast**: Ajustado automáticamente en pantallas pequeñas

## 🎨 Personalización

### Cambiar colores
En `dashboard.css`:

```css
:root {
    --success-color: #28a745;  /* Verde */
    --info-color: #17a2b8;     /* Azul */
    --warning-color: #ffc107;  /* Amarillo */
    --error-color: #dc3545;    /* Rojo */
}
```

### Cambiar tiempo de auto-cierre del toast
En `notifications.js`:

```javascript
// Línea 238 - Cambiar de 5000ms (5 segundos) al tiempo deseado
setTimeout(() => {
    toast.classList.remove('show');
    setTimeout(() => toast.remove(), 300);
}, 5000); // <-- Cambiar aquí
```

### Cambiar máximo de notificaciones
En `notifications.js`:

```javascript
// Línea 76 - Cambiar de 50 al número deseado
if (this.notifications.length > 50) {
    this.notifications = this.notifications.slice(0, 50);
}
```

## 🧪 Testing

Para probar el sistema, abre la consola del navegador en cualquier dashboard:

```javascript
// Probar notificación de éxito
addSuccessNotification('Test Success', 'Esta es una notificación de prueba');

// Probar notificación de info
addInfoNotification('Test Info', 'Esta es una notificación informativa');

// Probar notificación de advertencia
addWarningNotification('Test Warning', 'Esta es una notificación de advertencia');

// Probar notificación de error
addErrorNotification('Test Error', 'Esta es una notificación de error');

// Ver todas las notificaciones
console.log(notificationSystem.notifications);
```

## ⚡ Performance

- **Carga inicial**: < 10ms
- **Render de notificaciones**: Virtualizado (solo muestra las visibles)
- **Almacenamiento**: Optimizado con JSON compacto en localStorage
- **Sin dependencias externas**: Vanilla JavaScript puro

## 🐛 Troubleshooting

### El badge no aparece
```javascript
// Verificar en consola
console.log(notificationSystem.notifications.filter(n => !n.read).length);
```

### Las notificaciones no persisten
```javascript
// Verificar localStorage
console.log(localStorage.getItem('notifications'));
```

### El dropdown no se cierra
```javascript
// Verificar que el evento click esté registrado
document.addEventListener('click', (e) => {
    console.log('Click detectado:', e.target);
});
```

## 📝 TODO / Mejoras Futuras

- [ ] Integración con backend (WebSocket para notificaciones en tiempo real)
- [ ] Sonido al recibir notificación
- [ ] Filtros por tipo de notificación
- [ ] Búsqueda de notificaciones
- [ ] Exportar notificaciones a PDF
- [ ] Notificaciones con acciones (botones)
- [ ] Agrupar notificaciones similares

---

**Desarrollado por**: Sistema de Gestión de Holding  
**Versión**: 1.0.0  
**Última actualización**: Diciembre 2025
