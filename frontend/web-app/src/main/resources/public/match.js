const POLL_INTERVAL = 1000;
const INITIAL_COUNTS = { Pawn: 8, Knight: 2, Bishop: 2, Rook: 2, Queen: 1 };
const VALUES = { Pawn: 1, Knight: 3, Bishop: 3, Rook: 5, Queen: 9 };
const root = document.querySelector('[data-match]');
const match = { id: root.dataset.match, room: root.dataset.room, you: root.dataset.you, date: root.dataset.date, finished: root.dataset.finished === 'true' };
const view = { state: null, positions: null, viewing: null, selected: null, ended: false, pending: null, offline: false };
const board = new Board(document.getElementById('board'), match.you === 'Black', onSquare);

const byId = id => document.getElementById(id);
const plies = () => view.state.moves.length;
const isLive = () => view.viewing === null || view.viewing === plies();
const cardOf = color => document.querySelector(`.card[data-color="${color}"]`);
const nameOf = color => cardOf(color)?.querySelector('.name')?.textContent ?? '';
const opposite = color => color === 'White' ? 'Black' : 'White';
const yourTurn = () => match.you !== '' && view.state.turn === match.you && !view.state.waiting && !view.state.ending;

async function poll() {
  const response = await fetch(`/matches/${match.id}/state`, { headers: { Accept: 'application/json' }, cache: 'no-store' }).catch(() => null);
  if (response?.status === 401) return location.assign('/login');
  view.offline = !response?.ok;
  if (view.offline) return view.state && render();
  update(await response.json());
}

function update(next) {
  const previous = view.state;
  view.state = next;
  if (previous?.waiting && !next.waiting) return location.reload();
  if (previous === null && match.finished) view.viewing = plies();
  if (view.positions && view.positions.length !== plies() + 1) {
    view.positions = null;
    view.viewing = match.finished ? plies() : null;
  }
  if (next.ending && !match.finished && !view.ended) showEnd();
  render();
}

function render() {
  const shown = displayedBoard();
  board.show(shown, marks());
  renderStatus();
  renderMoves();
  renderCaptures(view.state.waiting ? view.state.board : shown);
  renderActions();
}

function displayedBoard() {
  if (!isLive()) return view.positions[view.viewing];
  if (!view.state.waiting) return view.state.board;
  return Object.fromEntries(Object.entries(view.state.board).filter(([, piece]) => piece.startsWith('White')));
}

function marks() {
  const legal = canMove() ? view.state.legalMoves : [];
  return {
    last: lastSquares(),
    selected: view.selected,
    movable: [...new Set(legal.map(move => move.from))],
    targets: legal.filter(move => move.from === view.selected).map(move => move.to)
  };
}

function lastSquares() {
  if (isLive()) return view.state.lastMove ? [view.state.lastMove.from, view.state.lastMove.to] : [];
  if (view.viewing === 0) return [];
  const before = view.positions[view.viewing - 1];
  const after = view.positions[view.viewing];
  return [...new Set([...Object.keys(before), ...Object.keys(after)])].filter(square => before[square] !== after[square]);
}

function canMove() {
  return isLive() && yourTurn() && view.state.legalMoves.length > 0;
}

function renderStatus() {
  const state = view.state;
  const status = byId('status');
  status.classList.toggle('turn', isLive() && yourTurn());
  document.querySelectorAll('.card').forEach(card => card.classList.toggle('turn', !state.waiting && !state.ending && card.dataset.color === state.turn));
  byId('status-line').innerHTML = statusLine();
  byId('status-title').textContent = statusTitle();
  byId('status-note').textContent = statusNote();
}

function statusLine() {
  if (view.state.ending && match.finished) return `Jugada el ${match.date}`;
  const room = `Sala <span class="mono">${match.room}</span>`;
  return view.state.waiting || view.state.ending ? room : `${room} · jugada ${Math.floor(plies() / 2) + 1}`;
}

function statusTitle() {
  const state = view.state;
  if (state.ending) return state.ending.summary;
  if (state.waiting) return match.you ? 'Juegas con blancas' : 'Esperando rival';
  if (yourTurn()) return 'Te toca mover';
  return match.you ? `Juega ${nameOf(opposite(match.you))}` : `Juegan ${state.turn === 'White' ? 'blancas' : 'negras'}`;
}

function statusNote() {
  if (view.offline) return 'Sin conexión con el servidor. Reintentando…';
  if (view.pending) return view.pending;
  if (!isLive() || (view.state.ending && match.finished && plies() > 0)) return `Viendo la jugada ${Math.ceil((view.viewing ?? plies()) / 2)} de ${Math.ceil(plies() / 2)}`;
  return view.state.status === 'Check' && !view.state.ending ? 'Jaque' : '';
}

function renderMoves() {
  const list = byId('moves');
  const current = view.viewing ?? plies();
  const moves = view.state.moves;
  const rows = [];
  for (let index = 0; index < moves.length; index += 2) rows.push(rowOf(index, moves, current));
  const atBottom = list.scrollTop + list.clientHeight >= list.scrollHeight - 30;
  list.innerHTML = rows.join('');
  if (atBottom || isLive()) list.scrollTop = list.scrollHeight;
  const count = Math.ceil(moves.length / 2);
  byId('move-count').textContent = count === 1 ? '1 jugada' : `${count} jugadas`;
}

function rowOf(index, moves, current) {
  const cell = ply => ply <= moves.length ? `<span class="ply${ply === current ? ' current' : ''}" data-ply="${ply}">${moves[ply - 1]}</span>` : '';
  return `<li class="row"><span>${index / 2 + 1}</span><span>${cell(index + 1)}</span><span>${cell(index + 2)}</span></li>`;
}

function renderCaptures(shown) {
  const lost = { White: lostPieces(shown, 'White'), Black: lostPieces(shown, 'Black') };
  const points = color => Object.values(shown).filter(piece => piece.startsWith(color)).reduce((sum, piece) => sum + (VALUES[piece.slice(color.length)] ?? 0), 0);
  ['White', 'Black'].forEach(color => {
    const taken = cardOf(color)?.querySelector('.taken');
    if (!taken) return;
    const advantage = points(color) - points(opposite(color));
    taken.innerHTML = lost[opposite(color)].map(type => pieceSvg(opposite(color) + type)).join('') + (advantage > 0 ? `<span class="advantage">+${advantage}</span>` : '');
  });
}

function lostPieces(shown, color) {
  const present = Object.values(shown).filter(piece => piece.startsWith(color)).map(piece => piece.slice(color.length));
  return Object.entries(INITIAL_COUNTS).flatMap(([type, count]) => Array(Math.max(0, count - present.filter(piece => piece === type).length)).fill(type));
}

function renderActions() {
  const state = view.state;
  byId('exports').hidden = state.waiting;
  byId('resign').hidden = !match.you || state.waiting || Boolean(state.ending);
  byId('cancel').hidden = match.you !== 'White' || !state.waiting;
  byId('join').hidden = Boolean(match.you) || !state.waiting;
  byId('back').hidden = !(state.ending && match.finished);
}

function onSquare(square) {
  if (!canMove()) return;
  const targets = marks().targets;
  if (view.selected && targets.includes(square)) return play(view.selected, square);
  view.selected = marks().movable.includes(square) && square !== view.selected ? square : null;
  render();
}

function play(from, to) {
  const candidates = view.state.legalMoves.filter(move => move.from === from && move.to === to);
  if (candidates.length > 1) askPromotion(candidates);
  else send(candidates[0]);
}

function askPromotion(candidates) {
  const pieces = byId('promotion-pieces');
  pieces.innerHTML = ['Queen', 'Rook', 'Bishop', 'Knight'].map(type => `<button type="button" data-piece="${match.you + type}">${pieceSvg(match.you + type)}${PIECE_NAMES[type]}</button>`).join('');
  pieces.onclick = event => {
    const piece = event.target.closest('button')?.dataset.piece;
    if (!piece) return;
    close('promotion-dialog');
    send(candidates.find(move => move.promotion === piece));
  };
  byId('promotion-dialog').hidden = false;
}

async function send(move) {
  view.selected = null;
  const response = await post(`/matches/${match.id}/moves`, move).catch(() => null);
  if (response?.status === 401) return location.assign('/login');
  view.pending = response?.ok ? null : await errorOf(response);
  await poll();
  if (view.pending) setTimeout(() => { view.pending = null; render(); }, 3000);
}

async function errorOf(response) {
  try {
    return (await response.json()).error;
  } catch (error) {
    return 'No se ha podido enviar la jugada. Inténtalo de nuevo.';
  }
}

function post(url, body) {
  return fetch(url, { method: 'POST', headers: { Accept: 'application/json', 'Content-Type': 'application/json' }, body: JSON.stringify(body ?? {}) });
}

async function goTo(ply) {
  if (!view.positions) view.positions = await (await fetch(`/matches/${match.id}/positions`, { headers: { Accept: 'application/json' }, cache: 'no-store' })).json();
  const target = Math.max(0, Math.min(ply, plies()));
  view.viewing = target === plies() && !view.state.ending ? null : target;
  view.selected = null;
  render();
}

function navigate(direction) {
  const current = view.viewing ?? plies();
  const targets = { first: 0, previous: current - 1, next: current + 1, last: plies() };
  goTo(targets[direction]);
}

function showEnd() {
  view.ended = true;
  const ending = view.state.ending;
  byId('end-reason').textContent = ending.reason;
  byId('end-title').textContent = ending.title;
  showRatingChange();
  byId('end-dialog').hidden = false;
}

function showRatingChange() {
  const nickname = nameOf(match.you);
  const before = Number(cardOf(match.you)?.querySelector('.rating')?.textContent);
  const after = view.state.ratings?.[nickname];
  if (!match.you || !after || !before || view.state.ending.summary === 'Abortada') return;
  const difference = after - before;
  byId('end-ratings').textContent = `${before} → ${after}`;
  byId('end-difference').textContent = difference > 0 ? `+${difference}` : `${difference}`;
  byId('end-difference').className = `mono ${difference > 0 ? 'won' : difference < 0 ? 'lost' : 'muted'}`;
  byId('end-rating').hidden = false;
}

async function openInLichess() {
  const tab = window.open('', '_blank');
  try {
    const response = await fetch(`/matches/${match.id}/lichess`, { method: 'POST' });
    if (!response.ok) throw new Error(response.status);
    tab.location = (await response.json()).url;
  } catch (error) {
    tab.close();
    view.pending = 'Lichess no ha respondido. Descarga el PGN y súbelo a mano.';
    render();
  }
}

function close(id) {
  byId(id).hidden = true;
}

document.querySelectorAll('[data-close]').forEach(button => button.addEventListener('click', () => {
  button.closest('.overlay').hidden = true;
  view.selected = null;
  render();
}));
document.querySelectorAll('[data-go]').forEach(button => button.addEventListener('click', () => navigate(button.dataset.go)));
byId('moves').addEventListener('click', event => event.target.dataset.ply && goTo(Number(event.target.dataset.ply)));
byId('resign').addEventListener('click', () => {
  byId('resign-rival').textContent = nameOf(opposite(match.you));
  byId('resign-dialog').hidden = false;
});
byId('resign-confirm').addEventListener('click', async () => {
  close('resign-dialog');
  await post(`/matches/${match.id}/resignation`);
  poll();
});
byId('cancel').addEventListener('click', async () => {
  await post(`/matches/${match.id}/resignation`);
  location.assign('/rooms');
});
byId('lichess').addEventListener('click', openInLichess);
byId('end-review').addEventListener('click', () => location.reload());
document.addEventListener('keydown', event => {
  if (event.target.closest('input') || !view.state) return;
  if (event.key === 'ArrowLeft') navigate('previous');
  if (event.key === 'ArrowRight') navigate('next');
});

poll().then(() => {
  if (!match.finished) setInterval(() => !view.ended && poll().catch(() => {}), POLL_INTERVAL);
});
