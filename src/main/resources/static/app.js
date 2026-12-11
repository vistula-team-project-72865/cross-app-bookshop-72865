// Bookshop 72865 – plain JavaScript front-end for our Spring Boot REST API.
const $ = (sel) => document.querySelector(sel);
const money = (v, cur = 'PLN') => `${Number(v).toFixed(2)} ${cur}`;
const esc = (s) => String(s ?? '').replace(/[&<>"']/g, (c) =>
  ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));

// ---------------------------------------------------------------- local books
async function loadBooks() {
  const q = $('#search').value.trim();
  const body = $('#books-body');
  try {
    const res = await fetch('/api/books' + (q ? '?q=' + encodeURIComponent(q) : ''));
    if (!res.ok) throw new Error('HTTP ' + res.status);
    const books = await res.json();
    if (books.length === 0) {
      body.innerHTML = '<tr><td colspan="5" class="muted">No books found.</td></tr>';
      return;
    }
    body.innerHTML = books.map((b) => `
      <tr>
        <td><strong>${esc(b.title)}</strong><div class="muted small">${esc(b.description)}</div></td>
        <td>${esc(b.author)}</td>
        <td class="num">${money(b.price)}</td>
        <td class="num">${b.stock === 0 ? '<span class="out">out of stock</span>' : b.stock}</td>
        <td class="row-actions">
          <button class="ghost" data-edit="${b.id}">Edit</button>
          <button class="danger" data-delete="${b.id}">Delete</button>
        </td>
      </tr>`).join('');
  } catch (e) {
    body.innerHTML = `<tr><td colspan="5" class="errors">Could not load our books (${esc(e.message)}).</td></tr>`;
  }
}

function resetForm() {
  $('#book-form').reset();
  $('#book-id').value = '';
  $('#save-btn').textContent = 'Add book';
  $('#cancel-btn').hidden = true;
  $('#form-errors').textContent = '';
}

async function saveBook(event) {
  event.preventDefault();
  const id = $('#book-id').value;
  const payload = {
    title: $('#title').value,
    author: $('#author').value,
    description: $('#description').value,
    price: $('#price').value === '' ? null : Number($('#price').value),
    stock: $('#stock').value === '' ? null : Number($('#stock').value),
  };
  const res = await fetch(id ? `/api/books/${id}` : '/api/books', {
    method: id ? 'PUT' : 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload),
  });
  if (!res.ok) {
    const problem = await res.json().catch(() => ({}));
    const details = problem.errors
      ? Object.entries(problem.errors).map(([f, m]) => `${f}: ${m}`).join(' · ')
      : problem.detail || 'HTTP ' + res.status;
    $('#form-errors').textContent = details;
    return;
  }
  resetForm();
  loadBooks();
}

async function editBook(id) {
  const res = await fetch(`/api/books/${id}`);
  if (!res.ok) return;
  const b = await res.json();
  $('#book-id').value = b.id;
  $('#title').value = b.title;
  $('#author').value = b.author;
  $('#description').value = b.description ?? '';
  $('#price').value = b.price;
  $('#stock').value = b.stock;
  $('#save-btn').textContent = 'Save changes';
  $('#cancel-btn').hidden = false;
  $('#title').focus();
}

async function deleteBook(button) {
  // two-step delete: first click asks, second click deletes (no browser pop-up)
  if (!button.dataset.confirm) {
    button.dataset.confirm = '1';
    button.textContent = 'Sure?';
    setTimeout(() => { delete button.dataset.confirm; button.textContent = 'Delete'; }, 3000);
    return;
  }
  await fetch(`/api/books/${button.dataset.delete}`, { method: 'DELETE' });
  loadBooks();
}

// ------------------------------------------------------- external products
async function loadExternal() {
  const status = $('#external-status');
  const grid = $('#external-grid');
  status.className = 'status';
  status.textContent = 'Contacting the partner API… (a sleeping free server can take a while)';
  try {
    const res = await fetch('/api/external-products');
    const data = await res.json();
    $('#external-source').innerHTML = data.source
      ? `· <a href="${esc(data.source)}" target="_blank">${esc(data.source)}</a>` : '';
    if (data.available) {
      status.className = 'status ok';
      status.textContent = `${data.products.length} products from ${data.partner} · fetched ${new Date(data.fetchedAt).toLocaleTimeString()}`;
    } else {
      status.className = 'status warn';
      status.textContent = data.message
        + (data.stale && data.fetchedAt ? ` (from ${new Date(data.fetchedAt).toLocaleTimeString()})` : '');
    }
    grid.innerHTML = data.products.map((p) => `
      <article class="product ${data.stale ? 'stale' : ''}">
        <div class="supplier">${esc(p.supplier || data.partner)}</div>
        <h3>${esc(p.name)}</h3>
        <p class="muted small">${esc(p.description)}</p>
        <div class="meta">
          <span class="price">${money(p.price, p.currency || 'PLN')}</span>
          <span class="${p.stock === 0 ? 'out' : 'muted'}">${p.stock === 0 ? 'out of stock' : 'stock: ' + (p.stock ?? '?')}</span>
        </div>
        ${p.category ? `<span class="tag">${esc(p.category)}</span>` : ''}
      </article>`).join('');
  } catch (e) {
    status.className = 'status warn';
    status.textContent = 'Could not reach our own backend (' + e.message + ').';
    grid.innerHTML = '';
  }
}

// ---------------------------------------------------------------- wiring
let searchTimer;
$('#search').addEventListener('input', () => { clearTimeout(searchTimer); searchTimer = setTimeout(loadBooks, 250); });
$('#book-form').addEventListener('submit', saveBook);
$('#cancel-btn').addEventListener('click', resetForm);
$('#refresh-external').addEventListener('click', loadExternal);
$('#books-body').addEventListener('click', (e) => {
  const btn = e.target.closest('button');
  if (!btn) return;
  if (btn.dataset.edit) editBook(btn.dataset.edit);
  if (btn.dataset.delete) deleteBook(btn);
});

loadBooks();      // local data loads independently ...
loadExternal();   // ... from the external data, so a slow partner never blocks our shop
