function initMap() {
    const mapEl = document.getElementById('map');
    if (!mapEl) return;
    let points = [];
    if (Array.isArray(window.pointsData)) {
        points = window.pointsData;
    } else if (mapEl.dataset.pointsJson) {
        try {
            points = JSON.parse(mapEl.dataset.pointsJson);
        } catch (err) {
            points = [];
        }
    }
    const map = L.map('map').setView([4.65, -74.08], 11);
    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
        maxZoom: 19,
        attribution: '&copy; OpenStreetMap'
    }).addTo(map);

    points.forEach(p => {
        const marker = L.marker([p.lat, p.lng]).addTo(map);
        const info = `<strong>${p.name}</strong><br/>${p.address || ''}<br/><small>${p.schedule || ''}</small>`;
        marker.bindPopup(info);
    });
}

document.addEventListener('DOMContentLoaded', () => {
    const mapEl = document.getElementById('map');
    if (!mapEl) return;
    if (typeof L !== 'undefined') {
        initMap();
    } else {
        mapEl.classList.add('map-error');
        mapEl.textContent = 'No se pudo cargar el mapa. Verifica tu conexion a internet.';
    }
});
