const hour = new Date().getHours();
document.getElementById('greeting').textContent = hour < 12 ? 'Buenos días' : hour < 20 ? 'Buenas tardes' : 'Buenas noches';
