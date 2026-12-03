// Utilidades del Hotel Amanecer para Blazor (descargar y abrir archivos que llegan en base64).
window.hotel = {
    descargar: function (nombre, tipo, base64) {
        const enlace = document.createElement('a');
        enlace.href = 'data:' + tipo + ';base64,' + base64;
        enlace.download = nombre;
        document.body.appendChild(enlace);
        enlace.click();
        enlace.remove();
    },
    abrir: function (tipo, base64) {
        const bytes = Uint8Array.from(atob(base64), c => c.charCodeAt(0));
        const url = URL.createObjectURL(new Blob([bytes], { type: tipo }));
        window.open(url, '_blank');
    },

    // Cierre de sesión por inactividad: avisa a Blazor cuando el usuario hace algo
    // (como máximo una vez cada 5 segundos para no saturar la conexión).
    vigilarActividad: function (dotnetRef) {
        window.hotel.dejarDeVigilar();
        let ultimo = 0;
        const avisar = function () {
            const ahora = Date.now();
            if (ahora - ultimo < 5000) return;
            ultimo = ahora;
            dotnetRef.invokeMethodAsync('RegistrarActividad').catch(function () { });
        };
        const eventos = ['mousemove', 'mousedown', 'keydown', 'scroll', 'touchstart', 'wheel'];
        eventos.forEach(e => window.addEventListener(e, avisar, { passive: true, capture: true }));
        window.hotel._actividad = { eventos: eventos, avisar: avisar };
    },
    dejarDeVigilar: function () {
        const a = window.hotel._actividad;
        if (!a) return;
        a.eventos.forEach(e => window.removeEventListener(e, a.avisar, { capture: true }));
        window.hotel._actividad = null;
    }
};
