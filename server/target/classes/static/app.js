const API = '/api';

const canvas = document.getElementById('canvas');
const ctx = canvas.getContext('2d');
const maskedEl = document.getElementById('masked');
const statusEl = document.getElementById('status');
const lettersEl = document.getElementById('letters');

const ALPH = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ'.split('');
ALPH.forEach(ch => {
  const b = document.createElement('button');
  b.textContent = ch;
  b.onclick = () => sendGuess(ch);
  lettersEl.appendChild(b);
});

let state = { masked: '', wrong: 0, maxWrong: 6, won: false, lost: false };

async function fetchState() {
  try {
    const r = await fetch(API + '/state');
    if (!r.ok) return;
    state = await r.json();
    render();
  } catch (e) {
    console.warn('fetch failed', e);
  }
}

function render() {
  maskedEl.textContent = state.masked;
  if (state.won) statusEl.textContent = 'You won! Press any key or click Restart to play again.';
  else if (state.lost) statusEl.textContent = 'You lost! Press any key or click Restart to play again.';
  else statusEl.textContent = '';
  drawHangman(state.wrong);
}

async function sendGuess(letter) {
  try {
    await fetch(API + '/guess?letter=' + encodeURIComponent(letter), { method: 'POST' });
    await fetchState();
  } catch (e) {
    console.warn(e);
  }
}

async function restart() {
  try { await fetch(API + '/restart', { method: 'POST' }); await fetchState(); } catch (e) {}
}

document.addEventListener('keydown', ev => {
  const k = ev.key.toUpperCase();
  if (k >= 'A' && k <= 'Z') {
    if (state.won || state.lost) restart(); else sendGuess(k);
  }
});

function drawHangman(wrong) {
  ctx.clearRect(0,0,canvas.width,canvas.height);
  const baseY = 240;
  ctx.lineWidth = 4;
  ctx.strokeStyle = '#000';
  // base
  ctx.beginPath(); ctx.moveTo(60, baseY); ctx.lineTo(220, baseY); ctx.stroke();
  // pole
  ctx.beginPath(); ctx.moveTo(140, baseY); ctx.lineTo(140, baseY-180); ctx.stroke();
  // beam
  ctx.beginPath(); ctx.moveTo(140, baseY-180); ctx.lineTo(300, baseY-180); ctx.stroke();
  // rope
  ctx.beginPath(); ctx.moveTo(300, baseY-180); ctx.lineTo(300, baseY-150); ctx.stroke();

  let parts = Math.min(wrong, state.maxWrong);
  if (parts >= 1) { ctx.beginPath(); ctx.arc(280, baseY-120, 20, 0, Math.PI*2); ctx.stroke(); }
  if (parts >= 2) { ctx.beginPath(); ctx.moveTo(280, baseY-100); ctx.lineTo(280, baseY-60); ctx.stroke(); }
  if (parts >= 3) { ctx.beginPath(); ctx.moveTo(280, baseY-90); ctx.lineTo(255, baseY-70); ctx.stroke(); }
  if (parts >= 4) { ctx.beginPath(); ctx.moveTo(280, baseY-90); ctx.lineTo(305, baseY-70); ctx.stroke(); }
  if (parts >= 5) { ctx.beginPath(); ctx.moveTo(280, baseY-60); ctx.lineTo(260, baseY-30); ctx.stroke(); }
  if (parts >= 6) { ctx.beginPath(); ctx.moveTo(280, baseY-60); ctx.lineTo(300, baseY-30); ctx.stroke(); }
}

// initial
fetchState();
setInterval(fetchState, 1000);
