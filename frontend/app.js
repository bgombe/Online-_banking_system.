const apiBase = 'http://localhost:8080';

const $ = (id) => document.getElementById(id);
const out = (el, msg) => { el.textContent = msg; };

let session = {
  username: null,
  token: null,
};

let draft = {
  fullName: '',
  email: '',
};

const screens = {
  welcome: $('welcomeScreen'),
  login: $('loginScreen'),
  registerProfile: $('registerProfileScreen'),
  registerAccount: $('registerAccountScreen'),
  success: $('successScreen'),
  dashboard: $('dashboardScreen'),
};

function showScreen(name, statusText) {
  Object.entries(screens).forEach(([key, el]) => {
    el.hidden = key !== name;
  });
  $('status').textContent = statusText;
}

function fillDashboard(accountNumber) {
  $('dashboardAccountNumber').textContent = accountNumber || '-';
  $('fromAccount').value = accountNumber || '';
  $('txAccountNumber').value = accountNumber || '';
}

function getBodyData(fields) {
  const data = {};
  fields.forEach((field) => {
    data[field] = $(field).value.trim();
  });
  return data;
}

async function postJson(path, body) {
  const res = await fetch(apiBase + path, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body),
  });
  const text = await res.text();
  let data;
  try {
    data = JSON.parse(text);
  } catch {
    data = { raw: text };
  }
  if (!res.ok) throw new Error(data.message || text || `Request failed (${res.status})`);
  return data;
}

async function getJson(path) {
  const res = await fetch(apiBase + path);
  const text = await res.text();
  let data;
  try {
    data = JSON.parse(text);
  } catch {
    data = { raw: text };
  }
  if (!res.ok) throw new Error(data.message || text || `Request failed (${res.status})`);
  return data;
}

function formatMoney(value) {
  const number = typeof value === 'number' ? value : Number(value);
  return number.toLocaleString(undefined, { minimumFractionDigits: 2, maximumFractionDigits: 2 });
}

function goHome() {
  out($('loginNote'), '');
  out($('profileNote'), '');
  out($('accountNote'), '');
  out($('actionsOut'), '');
  showScreen('welcome', 'Step 1 of 5');
}

function openLogin() {
  $('loginUsername').value = session.username || '';
  $('loginPassword').value = '';
  out($('loginNote'), 'Use the username and password you created.');
  showScreen('login', 'Step 2 of 5');
}

function openRegisterProfile() {
  $('profileFullName').value = draft.fullName || '';
  $('profileEmail').value = draft.email || '';
  out($('profileNote'), 'This keeps the form short and easier to present.');
  showScreen('registerProfile', 'Step 2 of 5');
}

function openRegisterAccount() {
  $('accountUsername').value = session.username || '';
  $('accountPassword').value = '';
  out($('accountNote'), 'Choose the login details and account type.');
  showScreen('registerAccount', 'Step 3 of 5');
}

function openSuccess(data) {
  $('successAccountNumber').textContent = data.accountNumber || '-';
  $('successAccountType').textContent = data.accountType || '-';
  $('successText').textContent = 'Your account has been created. You can open the dashboard next.';
  fillDashboard(data.accountNumber || '');
  showScreen('success', 'Step 4 of 5');
}

function openDashboard(message) {
  if (message) {
    $('dashboardStatusText').textContent = message;
  }
  fillDashboard($('dashboardAccountNumber').textContent);
  showScreen('dashboard', 'Step 5 of 5');
}

async function login() {
  out($('loginNote'), 'Signing in...');
  const payload = {
    username: $('loginUsername').value.trim(),
    password: $('loginPassword').value,
  };
  const data = await postJson('/api/login', payload);
  session.username = payload.username;
  session.token = data.token;
  fillDashboard(data.accountNumber);
  $('dashboardStatusText').textContent = `Signed in as ${payload.username}`;
  openDashboard('Signed in');
}

async function register() {
  out($('accountNote'), 'Creating the account...');
  const payload = {
    username: $('accountUsername').value.trim(),
    password: $('accountPassword').value,
    fullName: draft.fullName,
    email: draft.email,
    accountType: $('accountType').value,
    initialDeposit: Number($('initialDeposit').value),
  };
  const data = await postJson('/api/register', payload);
  session.username = payload.username;
  openSuccess(data);
}

async function logout() {
  await postJson('/api/logout', { token: session.token });
  session = { username: null, token: null };
  draft = { fullName: '', email: '' };
  $('dashboardStatusText').textContent = 'Ready';
  fillDashboard('');
  goHome();
}

async function checkBalance() {
  const acc = $('fromAccount').value.trim();
  out($('actionsOut'), 'Checking balance...');
  const data = await getJson(`/api/balance?accountNumber=${encodeURIComponent(acc)}`);
  out($('actionsOut'), `Balance: $${formatMoney(data.balance)}\nAccount type: ${data.accountType}`);
}

async function deposit() {
  const acc = $('fromAccount').value.trim();
  const amount = Number($('depositAmount').value);
  out($('actionsOut'), 'Depositing...');
  const data = await postJson('/api/deposit', { accountNumber: acc, amount });
  out($('actionsOut'), `New balance: $${formatMoney(data.newBalance)}`);
}

async function withdraw() {
  const acc = $('fromAccount').value.trim();
  const amount = Number($('withdrawAmount').value);
  out($('actionsOut'), 'Withdrawing...');
  const data = await postJson('/api/withdraw', { accountNumber: acc, amount });
  out($('actionsOut'), `New balance: $${formatMoney(data.newBalance)}`);
}

async function transfer() {
  const from = $('fromAccount').value.trim();
  const to = $('toAccount').value.trim();
  const amount = Number($('transferAmount').value);
  out($('actionsOut'), 'Transferring...');
  const data = await postJson('/api/transfer', { fromAccountNumber: from, toAccountNumber: to, amount });
  out($('actionsOut'), `Transfer complete. New balance: $${formatMoney(data.newBalanceFrom)}`);
}

async function history() {
  const acc = $('txAccountNumber').value.trim();
  out($('actionsOut'), 'Fetching transactions...');
  const data = await getJson(`/api/transactions?accountNumber=${encodeURIComponent(acc)}`);
  out($('actionsOut'), JSON.stringify(data.transactions, null, 2));
}

function bind() {
  $('goLoginBtn').addEventListener('click', openLogin);
  $('goRegisterBtn').addEventListener('click', openRegisterProfile);

  $('loginBackBtn').addEventListener('click', goHome);
  $('profileBackBtn').addEventListener('click', goHome);
  $('accountBackBtn').addEventListener('click', openRegisterProfile);
  $('successHomeBtn').addEventListener('click', goHome);
  $('successDashboardBtn').addEventListener('click', () => openDashboard('Ready to use'));

  $('loginForm').addEventListener('submit', async (event) => {
    event.preventDefault();
    try {
      await login();
    } catch (e) {
      out($('loginNote'), String(e.message || e));
    }
  });

  $('registerProfileForm').addEventListener('submit', async (event) => {
    event.preventDefault();
    draft.fullName = $('profileFullName').value.trim();
    draft.email = $('profileEmail').value.trim();
    openRegisterAccount();
  });

  $('registerAccountForm').addEventListener('submit', async (event) => {
    event.preventDefault();
    try {
      await register();
    } catch (e) {
      out($('accountNote'), String(e.message || e));
    }
  });

  $('logoutBtn').addEventListener('click', async () => {
    try {
      await logout();
    } catch (e) {
      out($('actionsOut'), String(e.message || e));
    }
  });

  $('checkBalanceBtn').addEventListener('click', async () => {
    try { await checkBalance(); } catch (e) { out($('actionsOut'), String(e.message || e)); }
  });
  $('depositBtn').addEventListener('click', async () => {
    try { await deposit(); } catch (e) { out($('actionsOut'), String(e.message || e)); }
  });
  $('withdrawBtn').addEventListener('click', async () => {
    try { await withdraw(); } catch (e) { out($('actionsOut'), String(e.message || e)); }
  });
  $('transferBtn').addEventListener('click', async () => {
    try { await transfer(); } catch (e) { out($('actionsOut'), String(e.message || e)); }
  });
  $('historyBtn').addEventListener('click', async () => {
    try { await history(); } catch (e) { out($('actionsOut'), String(e.message || e)); }
  });
}

bind();
goHome();
