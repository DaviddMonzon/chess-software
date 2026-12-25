const REFRESH = 3000;

async function refreshRooms() {
  const response = await fetch(location.pathname, { cache: 'no-store' });
  if (!response.ok) return;
  const page = new DOMParser().parseFromString(await response.text(), 'text/html');
  document.getElementById('rooms').replaceWith(page.getElementById('rooms'));
  document.querySelector('.heading .count').textContent = page.querySelector('.heading .count').textContent;
}

setInterval(() => refreshRooms().catch(() => {}), REFRESH);

document.addEventListener('click', async event => {
  const id = event.target.dataset.cancel;
  if (!id) return;
  await fetch(`/matches/${id}/resignation`, { method: 'POST', headers: { Accept: 'application/json' } });
  refreshRooms().catch(() => {});
});
