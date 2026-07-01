const apiBase = 'http://localhost:8080';

const $ = (id) => document.getElementById(id);
const out = (el, msg) => { el.textContent = msg; };

let session = {
  username: null,
  token: null // simple placeholder; backend will just respond ok
};

function getAuthPayload(extra = {}) {
  return {
    username: $("username").value.trim(),
    password: $("password").value,
    ...extra,
  };
}

async function postJson(path, body) {
  const res = await fetch(apiBase + path, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body)
  });
  const text = await res.text();
  let data;
  try { data = JSON.parse(text); } catch { data = { raw: text }; }
  if (!res.ok) throw new Error(data.message || text || `Request failed (${res.status})`);
  return data;
}

async function getJson(path) {
  const res = await fetch(apiBase + path);
  const text = await res.text();
  let data;
  try { data = JSON.parse(text); } catch { data = { raw: text }; }
  if (!res.ok) throw new Error(data.message || text || `Request failed (${res.status})`);
  return data;
}

function setAuthed(isAuthed, data = {}) {
  $("actionsCard").style.display = isAuthed ? 'block' : 'none';
  $("authCard").style.display = isAuthed ? 'block' : 'block';
  $("logoutBtn").disabled = !isAuthed;
  if (isAuthed && data.accountNumber) {
    $("fromAccount").value = data.accountNumber;
    $("txAccountNumber").value = data.accountNumber;
  }
}

function formatMoney(n) {
  if (typeof n !== 'number') n = Number(n);
  return n.toLocaleString(undefined, { minimumFractionDigits: 2, maximumFractionDigits: 2 });
}

async function login() {
  $("authOut").textContent = 'Logging in...';
  const payload = getAuthPayload();
  const data = await postJson('/api/login', payload);
  session.username = payload.username;
  session.token = data.token;
  $("status").textContent = `Logged in as ${payload.username}`;
  out($("authOut"), JSON.stringify(data, null, 2));
  setAuthed(true, { accountNumber: data.accountNumber });
}

async function register() {
  $("authOut").textContent = 'Registering...';
  const payload = getAuthPayload({
    fullName: $("fullName").value.trim(),
    email: $("email").value.trim(),
    accountType: $("accountType").value,
    initialDeposit: Number($("initialDeposit").value)
  });
  const data = await postJson('/api/register', payload);
  out($("authOut"), JSON.stringify(data, null, 2));
}

async function logout() {
  await postJson('/api/logout', { token: session.token });
  session = { username: null, token: null };
  $("status").textContent = 'Logged out';
  out($("actionsOut"), '');
  setAuthed(false);
}

async function checkBalance() {
  const acc = $("fromAccount").value.trim();
  $("actionsOut").textContent = 'Checking balance...';
  const data = await getJson(`/api/balance?accountNumber=${encodeURIComponent(acc)}`);
  $("actionsOut").textContent = `Balance: $${formatMoney(data.balance)}\nAccount Type: ${data.accountType}`;
}

async function deposit() {
  const acc = $("fromAccount").value.trim();
  const amount = Number($("depositAmount").value);
  $("actionsOut").textContent = 'Depositing...';
  const data = await postJson('/api/deposit', { accountNumber: acc, amount });
  $("actionsOut").textContent = `New balance: $${formatMoney(data.newBalance)}`;
}

async function withdraw() {
  const acc = $("fromAccount").value.trim();
  const amount = Number($("withdrawAmount").value);
  $("actionsOut").textContent = 'Withdrawing...';
  const data = await postJson('/api/withdraw', { accountNumber: acc, amount });
  $("actionsOut").textContent = `New balance: $${formatMoney(data.newBalance)}`;
}

async function transfer() {
  const from = $("fromAccount").value.trim();
  const to = $("toAccount").value.trim();
  const amount = Number($("transferAmount").value);
  $("actionsOut").textContent = 'Transferring...';
  const data = await postJson('/api/transfer', { fromAccountNumber: from, toAccountNumber: to, amount });
  $("actionsOut").textContent = `Transfer complete. New balance (from): $${formatMoney(data.newBalanceFrom)}`;
}

async function history() {
  const acc = $("txAccountNumber").value.trim();
  $("actionsOut").textContent = 'Fetching transactions...';
  const data = await getJson(`/api/transactions?accountNumber=${encodeURIComponent(acc)}`);
  $("actionsOut").textContent = JSON.stringify(data.transactions, null, 2);
}

function bind() {
  $("loginBtn").addEventListener('click', async () => {
    try { await login(); } catch (e) { out($("authOut"), String(e.message || e)); }
  });
  $("registerBtn").addEventListener('click', async () => {
    try { await register(); } catch (e) { out($("authOut"), String(e.message || e)); }
  });
  $("logoutBtn").addEventListener('click', async () => {
    try { await logout(); } catch (e) { out($("authOut"), String(e.message || e)); }
  });

  $("checkBalanceBtn").addEventListener('click', async () => {
    try { await checkBalance(); } catch (e) { $("actionsOut").textContent = String(e.message || e); }
  });
  $("depositBtn").addEventListener('click', async () => {
    try { await deposit(); } catch (e) { $("actionsOut").textContent = String(e.message || e); }
  });
  $("withdrawBtn").addEventListener('click', async () => {
    try { await withdraw(); } catch (e) { $("actionsOut").textContent = String(e.message || e); }
  });
  $("transferBtn").addEventListener('click', async () => {
    try { await transfer(); } catch (e) { $("actionsOut").textContent = String(e.message || e); }
  });
  $("historyBtn").addEventListener('click', async () => {
    try { await history(); } catch (e) { $("actionsOut").textContent = String(e.message || e); }
  });
}

bind();
$("status").textContent = 'Connect the backend server, then open this page via http://localhost:8080/frontend/index.html (Shuru Banking System)';

