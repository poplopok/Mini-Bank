const storageKey = "minibank.frontend.v3";
const pageMeta = {
  dashboard: ["MiniBank", "Главная"],
  client: ["Кабинет", "Клиент"],
  accounts: ["Продукты", "Счета"],
  payments: ["Операции", "Платежи"],
  history: ["История", "Операции"]
};

const state = loadState();

const el = {
  pageEyebrow: document.querySelector("#pageEyebrow"),
  pageTitle: document.querySelector("#pageTitle"),
  welcomeTitle: document.querySelector("#welcomeTitle"),
  sidebarUserName: document.querySelector("#sidebarUserName"),
  sidebarUserMeta: document.querySelector("#sidebarUserMeta"),
  backendDot: document.querySelector("#backendDot"),
  backendStatus: document.querySelector("#backendStatus"),
  mainBalance: document.querySelector("#mainBalance"),
  cardAccountLabel: document.querySelector("#cardAccountLabel"),
  summaryClient: document.querySelector("#summaryClient"),
  summaryAccounts: document.querySelector("#summaryAccounts"),
  summaryTransactions: document.querySelector("#summaryTransactions"),
  summaryCurrency: document.querySelector("#summaryCurrency"),
  stateFacts: document.querySelector("#stateFacts"),
  dashboardAccounts: document.querySelector("#dashboardAccounts"),
  dashboardTransactions: document.querySelector("#dashboardTransactions"),
  accountsList: document.querySelector("#accountsList"),
  accountsScanStatus: document.querySelector("#accountsScanStatus"),
  transactionsList: document.querySelector("#transactionsList"),
  accountSelects: document.querySelectorAll("[data-account-select]"),
  historyAccountSelect: document.querySelector("#historyAccountSelect"),
  paymentAccountPreview: document.querySelector("#paymentAccountPreview"),
  technicalResponse: document.querySelector("#technicalResponse"),
  toast: document.querySelector("#toast")
};

function loadState() {
  const saved = JSON.parse(localStorage.getItem(storageKey) || "{}");
  return {
    apiBase: "/api",
    user: saved.user || null,
    accounts: saved.accounts || [],
    selectedAccountId: saved.selectedAccountId || null,
    transactions: saved.transactions || [],
    lastResponse: saved.lastResponse || null,
    page: saved.page || "dashboard"
  };
}

function saveState() {
  localStorage.setItem(storageKey, JSON.stringify({
    user: state.user,
    accounts: ownAccounts(),
    selectedAccountId: state.selectedAccountId,
    transactions: ownTransactions(),
    lastResponse: state.lastResponse,
    page: state.page
  }));
  render();
}

function setCurrentUser(user) {
  const previousId = state.user?.id;
  state.user = user;

  if (String(previousId || "") !== String(user?.id || "")) {
    state.accounts = [];
    state.transactions = [];
    state.selectedAccountId = null;
  }
}

async function api(path, options = {}) {
  setBackendStatus("loading", "Запрос к банку");

  const response = await fetch(`${state.apiBase}${path}`, {
    method: options.method || "GET",
    headers: options.body ? { "Content-Type": "application/json" } : undefined,
    body: options.body ? JSON.stringify(options.body) : undefined
  });

  const text = await response.text();
  const body = parseBody(text);

  state.lastResponse = {
    request: {
      method: options.method || "GET",
      path,
      body: options.body || null
    },
    response: {
      status: response.status,
      ok: response.ok,
      body
    }
  };

  if (!response.ok) {
    setBackendStatus("error", "Ошибка API");
    saveState();
    throw new Error(readableError(body, response.status));
  }

  setBackendStatus("ok", "Данные обновлены");
  return body;
}

function parseBody(text) {
  if (!text) return null;
  try {
    return JSON.parse(text);
  } catch {
    return text;
  }
}

function readableError(body, status) {
  if (typeof body === "string" && body.trim()) return body;
  if (body?.error) return body.error;
  return `Сервер ответил ${status}`;
}

function setBackendStatus(type, text) {
  el.backendDot.className = `status-dot ${type}`;
  el.backendStatus.textContent = text;
}

function currentUserId() {
  return state.user?.id == null ? null : String(state.user.id);
}

function normalizeAccount(account) {
  return {
    id: account.id,
    userId: account.userId ?? account.user_id,
    balance: account.balance ?? "0.00",
    currency: account.currency || "RUB",
    createdDate: account.createdDate ?? account.created_date ?? null
  };
}

function assertOwnAccount(account) {
  if (!state.user?.id) {
    throw new Error("Сначала выберите текущего клиента");
  }

  const normalized = normalizeAccount(account);
  if (String(normalized.userId) !== currentUserId()) {
    throw new Error(`Счёт #${normalized.id} не принадлежит текущему клиенту #${state.user.id}`);
  }

  return normalized;
}

function upsertOwnAccount(account) {
  const normalized = assertOwnAccount(account);
  state.accounts = [
    normalized,
    ...ownAccounts().filter((item) => String(item.id) !== String(normalized.id))
  ];
  state.selectedAccountId = normalized.id;
}

function mergeOwnAccounts(accounts) {
  const incoming = accounts.map(assertOwnAccount);
  const incomingIds = new Set(incoming.map((account) => String(account.id)));
  const preserved = ownAccounts().filter((account) => !incomingIds.has(String(account.id)));

  state.accounts = [...incoming, ...preserved].sort((a, b) => Number(a.id) - Number(b.id));
  if (!selectedAccount() && state.accounts.length) {
    state.selectedAccountId = state.accounts[0].id;
  }
}

function normalizeTransaction(item) {
  return {
    id: item.id,
    fromAccountId: item.from_account_id ?? item.fromAccountId ?? null,
    toAccountId: item.to_account_id ?? item.toAccountId ?? null,
    currency: item.currency || selectedAccount()?.currency || "RUB",
    amount: item.amount ?? "0.00",
    type: item.type || "TRANSFER",
    createdDate: item.created_date ?? item.createdDate ?? new Date().toISOString().slice(0, 10)
  };
}

function upsertOwnTransactions(items) {
  const ownIds = new Set(ownAccounts().map((account) => String(account.id)));
  const incoming = (Array.isArray(items) ? items : [items])
    .filter(Boolean)
    .map(normalizeTransaction)
    .filter((item) => ownIds.has(String(item.fromAccountId)) || ownIds.has(String(item.toAccountId)));

  const existing = ownTransactions().filter((oldItem) => !incoming.some((item) => String(item.id) === String(oldItem.id)));
  state.transactions = [...incoming, ...existing].slice(0, 50);
}

function ownAccounts() {
  if (!state.user?.id) return [];
  return state.accounts.filter((account) => String(account.userId) === currentUserId());
}

function ownTransactions() {
  const ownIds = new Set(ownAccounts().map((account) => String(account.id)));
  return state.transactions.filter((item) => ownIds.has(String(item.fromAccountId)) || ownIds.has(String(item.toAccountId)));
}

function selectedAccount() {
  const accounts = ownAccounts();
  return accounts.find((account) => String(account.id) === String(state.selectedAccountId)) || accounts[0] || null;
}

function money(amount, currency = "RUB") {
  const value = Number(amount);
  const formatted = Number.isFinite(value)
    ? new Intl.NumberFormat("ru-RU", { minimumFractionDigits: 2, maximumFractionDigits: 2 }).format(value)
    : String(amount);
  return `${formatted} ${currency}`;
}

function setPage(page) {
  state.page = pageMeta[page] ? page : "dashboard";
  const [eyebrow, title] = pageMeta[state.page];
  el.pageEyebrow.textContent = eyebrow;
  el.pageTitle.textContent = title;

  document.querySelectorAll("[data-page]").forEach((section) => {
    section.classList.toggle("is-active", section.dataset.page === state.page);
  });
  document.querySelectorAll("[data-page-link]").forEach((link) => {
    link.classList.toggle("is-active", link.dataset.pageLink === state.page);
  });

  if (location.hash !== `#${state.page}`) {
    history.replaceState(null, "", `#${state.page}`);
  }
  saveState();
}

function render() {
  const accounts = ownAccounts();
  const transactions = ownTransactions();
  const account = selectedAccount();
  const userName = state.user?.name || "Не выбран";

  el.welcomeTitle.textContent = state.user ? `${state.user.name}, ваши финансы` : "Сначала выберите клиента";
  el.sidebarUserName.textContent = userName;
  el.sidebarUserMeta.textContent = state.user ? `ID ${state.user.id} · ${state.user.email}` : "Откройте кабинет клиента";
  el.summaryClient.textContent = state.user?.id ? `#${state.user.id}` : "-";
  el.summaryAccounts.textContent = String(accounts.length);
  el.summaryTransactions.textContent = String(transactions.length);
  el.summaryCurrency.textContent = account?.currency || "-";

  el.mainBalance.textContent = account ? money(account.balance, account.currency) : "0.00 RUB";
  el.cardAccountLabel.textContent = account ? `Счёт #${account.id}` : "Счёт не выбран";

  renderFacts(account);
  renderDashboardLists(accounts, transactions);
  renderAccounts(accounts);
  renderTransactions(transactions);
  renderAccountSelects(accounts);
  renderPaymentPreview(account);
  renderDisabledState(accounts);

  if (state.lastResponse) {
    el.technicalResponse.textContent = JSON.stringify(state.lastResponse, null, 2);
  }
}

function renderFacts(account) {
  el.stateFacts.innerHTML = `
    <div><span>Клиент</span><strong>${state.user?.name || "-"}</strong></div>
    <div><span>ID клиента</span><strong>${state.user?.id || "-"}</strong></div>
    <div><span>Активный счёт</span><strong>${account ? `#${account.id}` : "-"}</strong></div>
    <div><span>Баланс</span><strong>${account ? money(account.balance, account.currency) : "-"}</strong></div>
  `;
}

function renderDashboardLists(accounts, transactions) {
  el.dashboardAccounts.innerHTML = accounts.length
    ? accounts.slice(0, 3).map(accountMiniMarkup).join("")
    : emptyMarkup("Счетов пока нет", "Перейдите на страницу «Клиент» и подключите счёт текущего пользователя.");

  el.dashboardTransactions.innerHTML = transactions.length
    ? transactions.slice(0, 4).map((item) => transactionMarkup(item, selectedAccount())).join("")
    : emptyMarkup("Операций пока нет", "На странице «История» загрузите операции по своему счёту.");
}

function renderAccounts(accounts) {
  if (!accounts.length) {
    el.accountsList.innerHTML = emptyMarkup("Нет счетов текущего клиента", "Откройте новый счёт или подключите существующий счёт по ID на странице «Клиент».");
    return;
  }

  el.accountsList.innerHTML = accounts.map((account) => `
    <article class="account-tile ${String(account.id) === String(state.selectedAccountId) ? "is-selected" : ""}">
      <button type="button" data-select-account="${account.id}" aria-label="Выбрать счёт ${account.id}">
        <span class="account-icon">${account.currency}</span>
        <span>
          <strong>${money(account.balance, account.currency)}</strong>
          <small>Счёт #${account.id} · клиент #${account.userId}</small>
        </span>
      </button>
      <div class="account-actions">
        <button type="button" data-refresh-account="${account.id}">Баланс</button>
        <button type="button" data-history-account="${account.id}">История</button>
      </div>
    </article>
  `).join("");
}

function renderTransactions(transactions) {
  const account = selectedAccount();
  if (!transactions.length) {
    el.transactionsList.innerHTML = emptyMarkup("История пуста", "Загрузите историю по одному из счетов текущего клиента.");
    return;
  }

  el.transactionsList.innerHTML = transactions.map((item) => transactionMarkup(item, account)).join("");
}

function accountMiniMarkup(account) {
  return `
    <article class="mini-row">
      <span class="account-icon">${account.currency}</span>
      <div>
        <strong>${money(account.balance, account.currency)}</strong>
        <small>Счёт #${account.id}</small>
      </div>
    </article>
  `;
}

function transactionMarkup(item, account) {
  const outgoing = account && String(item.fromAccountId) === String(account.id);
  const sign = outgoing ? "-" : "+";
  const title = item.type === "DEPOSIT" ? "Пополнение" : outgoing ? "Перевод исходящий" : "Перевод входящий";

  return `
    <article class="transaction-row">
      <div class="transaction-icon ${outgoing ? "out" : "in"}">${sign}</div>
      <div>
        <strong>${title}</strong>
        <span>${item.createdDate} · ${routeText(item)}</span>
      </div>
      <b class="${outgoing ? "amount-out" : "amount-in"}">${sign}${money(item.amount, item.currency)}</b>
    </article>
  `;
}

function routeText(item) {
  if (item.type === "DEPOSIT") return `на счёт #${item.toAccountId}`;
  return `#${item.fromAccountId || "?"} -> #${item.toAccountId || "?"}`;
}

function emptyMarkup(title, text) {
  return `
    <div class="empty-state">
      <strong>${title}</strong>
      <span>${text}</span>
    </div>
  `;
}

function renderAccountSelects(accounts) {
  const options = accounts.length
    ? accounts.map((account) => `<option value="${account.id}">#${account.id} · ${account.currency} · ${money(account.balance, account.currency)}</option>`).join("")
    : `<option value="">Нет доступных счетов</option>`;

  el.accountSelects.forEach((select) => {
    const current = select.value || state.selectedAccountId || "";
    select.innerHTML = options;
    select.value = accounts.some((account) => String(account.id) === String(current)) ? current : (accounts[0]?.id || "");
  });

  el.historyAccountSelect.innerHTML = options;
  el.historyAccountSelect.value = state.selectedAccountId || accounts[0]?.id || "";
}

function renderPaymentPreview(account) {
  el.paymentAccountPreview.innerHTML = account
    ? `
      <strong>${money(account.balance, account.currency)}</strong>
      <span>Счёт #${account.id}</span>
      <small>Операции списания доступны только с этого набора счетов текущего клиента.</small>
    `
    : `
      <strong>Счёт не выбран</strong>
      <span>Откройте или подключите счёт текущего клиента.</span>
    `;
}

function renderDisabledState(accounts) {
  const hasUser = Boolean(state.user?.id);
  const hasAccounts = accounts.length > 0;

  document.querySelector("#newAccountForm button").disabled = !hasUser;
  document.querySelector("#connectAccountForm button").disabled = !hasUser;
  document.querySelector("#scanAccounts").disabled = !hasUser;
  document.querySelector("#scanAccountsHome").disabled = !hasUser;
  document.querySelector("#scanAccountsClient").disabled = !hasUser;
  document.querySelector("#depositForm button").disabled = !hasAccounts;
  document.querySelector("#transferForm button").disabled = !hasAccounts;
  document.querySelector("#loadHistory").disabled = !hasAccounts;
  document.querySelector("#refreshSelected").disabled = !hasAccounts;
}

function showToast(message) {
  el.toast.textContent = message;
  el.toast.classList.add("is-visible");
  window.setTimeout(() => el.toast.classList.remove("is-visible"), 2600);
}

async function loadAccount(id) {
  const account = await api(`/accounts/${id}`);
  upsertOwnAccount(account);
  saveState();
  showToast(`Счёт #${id} добавлен в кабинет`);
}

async function scanOwnAccounts() {
  if (!state.user?.id) {
    showToast("Сначала выберите клиента");
    setPage("client");
    return;
  }

  setBackendStatus("loading", "Загружаю счета клиента");
  el.accountsScanStatus.textContent = `Загружаю счета клиента #${state.user.id}...`;

  const accounts = await api(`/accounts/by-user/${state.user.id}`);
  const list = Array.isArray(accounts) ? accounts : [];
  const ownList = list.map(assertOwnAccount);
  state.accounts = [];
  state.selectedAccountId = null;
  if (ownList.length) {
    mergeOwnAccounts(ownList);
  }

  setBackendStatus("ok", `Счетов: ${ownList.length}`);
  el.accountsScanStatus.textContent = ownList.length
    ? `Загружено счетов текущего клиента: ${ownList.length}.`
    : "У текущего клиента пока нет счетов.";
  saveState();
  showToast(`Счетов загружено: ${ownList.length}`);
}

async function refreshBalance(id = state.selectedAccountId) {
  const account = ownAccounts().find((item) => String(item.id) === String(id));
  if (!account) {
    showToast("Выберите свой счёт");
    return;
  }

  const balance = await api(`/accounts/${account.id}/balance`);
  account.balance = balance;
  state.selectedAccountId = account.id;
  saveState();
  showToast(`Баланс счёта #${account.id} обновлён`);
}

async function loadHistory(id = state.selectedAccountId) {
  const account = ownAccounts().find((item) => String(item.id) === String(id));
  if (!account) {
    showToast("История доступна только по своему счёту");
    return;
  }

  const transactions = await api(`/transactions/${account.id}`);
  upsertOwnTransactions(transactions);
  state.selectedAccountId = account.id;
  saveState();
  showToast(`История счёта #${account.id} загружена`);
}

document.querySelector("#findUserForm").addEventListener("submit", async (event) => {
  event.preventDefault();
  const userId = new FormData(event.currentTarget).get("userId");
  try {
    const user = await api(`/users/${userId}`);
    setCurrentUser(user);
    saveState();
    setPage("dashboard");
    showToast("Кабинет клиента открыт");
    await scanOwnAccounts();
  } catch (error) {
    showToast(error.message);
  }
});

document.querySelector("#createUserForm").addEventListener("submit", async (event) => {
  event.preventDefault();
  const form = new FormData(event.currentTarget);
  try {
    const user = await api("/users", {
      method: "POST",
      body: {
        name: form.get("name").toString().trim(),
        email: form.get("email").toString().trim()
      }
    });
    setCurrentUser(user);
    saveState();
    setPage("dashboard");
    showToast("Клиент создан");
    await scanOwnAccounts();
  } catch (error) {
    showToast(error.message);
  }
});

document.querySelector("#connectAccountForm").addEventListener("submit", async (event) => {
  event.preventDefault();
  if (!state.user?.id) {
    showToast("Сначала выберите клиента");
    return;
  }

  const accountId = new FormData(event.currentTarget).get("accountId");
  try {
    await loadAccount(accountId);
    event.currentTarget.reset();
    setPage("accounts");
  } catch (error) {
    showToast(error.message);
  }
});

document.querySelector("#newAccountForm").addEventListener("submit", async (event) => {
  event.preventDefault();
  if (!state.user?.id) {
    showToast("Сначала выберите клиента");
    setPage("client");
    return;
  }

  const currency = new FormData(event.currentTarget).get("currency");
  try {
    const account = await api("/accounts", {
      method: "POST",
      body: {
        user_id: Number(state.user.id),
        currency
      }
    });
    upsertOwnAccount(account);
    saveState();
    showToast("Новый счёт открыт");
  } catch (error) {
    showToast(error.message);
  }
});

document.querySelector("#depositForm").addEventListener("submit", async (event) => {
  event.preventDefault();
  const form = new FormData(event.currentTarget);
  const accountId = form.get("accountId");
  const account = ownAccounts().find((item) => String(item.id) === String(accountId));
  if (!account) {
    showToast("Пополнение доступно только для своего счёта");
    return;
  }

  try {
    const transaction = await api(`/transactions/deposit/${account.id}`, {
      method: "POST",
      body: { amount: form.get("amount").toString() }
    });
    upsertOwnTransactions(transaction);
    await refreshBalance(account.id);
    showToast("Счёт пополнен");
    event.currentTarget.reset();
  } catch (error) {
    showToast(error.message);
  }
});

document.querySelector("#transferForm").addEventListener("submit", async (event) => {
  event.preventDefault();
  const form = new FormData(event.currentTarget);
  const fromAccountId = form.get("fromAccountId");
  const source = ownAccounts().find((item) => String(item.id) === String(fromAccountId));
  if (!source) {
    showToast("Перевод можно делать только со своего счёта");
    return;
  }

  try {
    const transaction = await api("/transactions/transfer", {
      method: "POST",
      body: {
        from_account_id: Number(source.id),
        to_account_id: Number(form.get("toAccountId")),
        amount: form.get("amount").toString()
      }
    });
    upsertOwnTransactions(transaction);
    await refreshBalance(source.id);
    showToast("Перевод выполнен");
    event.currentTarget.reset();
  } catch (error) {
    showToast(error.message);
  }
});

document.querySelector("#accountsList").addEventListener("click", async (event) => {
  const selectButton = event.target.closest("[data-select-account]");
  const refreshButton = event.target.closest("[data-refresh-account]");
  const historyButton = event.target.closest("[data-history-account]");

  try {
    if (selectButton) {
      state.selectedAccountId = selectButton.dataset.selectAccount;
      saveState();
    }
    if (refreshButton) await refreshBalance(refreshButton.dataset.refreshAccount);
    if (historyButton) {
      await loadHistory(historyButton.dataset.historyAccount);
      setPage("history");
    }
  } catch (error) {
    showToast(error.message);
  }
});

document.querySelector("#refreshSelected").addEventListener("click", async () => {
  try {
    await refreshBalance();
  } catch (error) {
    showToast(error.message);
  }
});

document.querySelector("#loadHistory").addEventListener("click", async () => {
  try {
    await loadHistory(el.historyAccountSelect.value || state.selectedAccountId);
  } catch (error) {
    showToast(error.message);
  }
});

document.querySelector("#scanAccounts").addEventListener("click", scanOwnAccounts);
document.querySelector("#scanAccountsHome").addEventListener("click", scanOwnAccounts);
document.querySelector("#scanAccountsClient").addEventListener("click", scanOwnAccounts);

document.querySelector("#historyAccountSelect").addEventListener("change", (event) => {
  state.selectedAccountId = event.target.value;
  saveState();
});

document.querySelector("#goClient").addEventListener("click", () => setPage("client"));

document.querySelectorAll("[data-go-page]").forEach((button) => {
  button.addEventListener("click", () => setPage(button.dataset.goPage));
});

document.querySelectorAll("[data-page-link]").forEach((link) => {
  link.addEventListener("click", (event) => {
    event.preventDefault();
    setPage(link.dataset.pageLink);
  });
});

document.querySelectorAll("[data-client-mode]").forEach((button) => {
  button.addEventListener("click", () => {
    document.querySelectorAll("[data-client-mode]").forEach((item) => item.classList.toggle("is-active", item === button));
    document.querySelectorAll("[data-client-form]").forEach((form) => form.classList.toggle("is-hidden", form.dataset.clientForm !== button.dataset.clientMode));
  });
});

document.querySelectorAll("[data-payment-mode]").forEach((button) => {
  button.addEventListener("click", () => {
    document.querySelectorAll("[data-payment-mode]").forEach((item) => item.classList.toggle("is-active", item === button));
    document.querySelectorAll("[data-payment-form]").forEach((form) => form.classList.toggle("is-hidden", form.dataset.paymentForm !== button.dataset.paymentMode));
  });
});

window.addEventListener("hashchange", () => {
  const page = location.hash.replace("#", "");
  if (pageMeta[page]) setPage(page);
});

render();
setPage(location.hash.replace("#", "") || state.page);
