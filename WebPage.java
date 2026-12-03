/** The web page of the Library Management System. It is kept in a Java text block so the JAR needs no extra files. */
public class WebPage {
    public static final String HTML = """
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Library Management System</title>
<style>
:root { --bg:#f4f6fb; --card:#ffffff; --text:#1c2333; --muted:#5d6784; --line:#dde2ee; --accent:#2f5496; --accent-text:#ffffff; --ok:#1e7e46; --ok-bg:#e3f5ea; --warn:#a15c00; --warn-bg:#fff1d9; --err:#b3261e; --err-bg:#fde7e5; }
@media (prefers-color-scheme: dark) { :root { --bg:#12151f; --card:#1b2030; --text:#e8ebf5; --muted:#9aa4c2; --line:#2c3450; --accent:#7ea6ff; --accent-text:#0d1220; --ok:#6fdc9a; --ok-bg:#16301f; --warn:#ffc266; --warn-bg:#3a2c10; --err:#ff8a80; --err-bg:#3a1714; } }
* { box-sizing: border-box; }
body { margin:0; font-family: system-ui, -apple-system, "Segoe UI", Roboto, Arial, sans-serif; background:var(--bg); color:var(--text); line-height:1.45; }
header { background:var(--accent); color:var(--accent-text); padding:18px 0; }
.wrap { max-width:1100px; margin:0 auto; padding:0 16px; }
header .wrap { display:flex; align-items:center; justify-content:space-between; gap:12px; flex-wrap:wrap; }
h1 { margin:0; font-size:1.35rem; }
h2 { margin:0 0 8px; font-size:1.05rem; }
.badge { border:1px solid currentColor; border-radius:999px; padding:2px 10px; font-size:.8rem; }
main .wrap { padding-top:20px; padding-bottom:48px; }
.stats { display:grid; grid-template-columns:repeat(auto-fit,minmax(150px,1fr)); gap:12px; margin-bottom:16px; }
.stat, .card { background:var(--card); border:1px solid var(--line); border-radius:12px; padding:14px 16px; }
.stat b { display:block; font-size:1.7rem; }
.stat span { color:var(--muted); font-size:.85rem; }
.grid { display:grid; grid-template-columns:repeat(auto-fit,minmax(250px,1fr)); gap:16px; margin-bottom:16px; }
.card { margin-bottom:16px; }
.grid .card { margin-bottom:0; }
label { display:block; font-size:.85rem; color:var(--muted); margin:10px 0 4px; }
input, select { width:100%; padding:9px 10px; border:1px solid var(--line); border-radius:8px; background:var(--card); color:var(--text); font:inherit; }
button { padding:9px 14px; border:0; border-radius:8px; background:var(--accent); color:var(--accent-text); font:inherit; font-weight:600; cursor:pointer; margin-top:14px; }
button:focus-visible, input:focus-visible, select:focus-visible { outline:3px solid var(--accent); outline-offset:2px; }
.scroll { overflow-x:auto; }
table { width:100%; border-collapse:collapse; }
th, td { text-align:left; padding:8px 10px; border-bottom:1px solid var(--line); font-size:.92rem; }
th { color:var(--muted); font-weight:600; }
.tag { padding:2px 9px; border-radius:999px; font-size:.78rem; font-weight:600; }
.tag.ok { background:var(--ok-bg); color:var(--ok); }
.tag.out { background:var(--warn-bg); color:var(--warn); }
.empty { color:var(--muted); padding:10px; }
#message { position:fixed; left:50%; transform:translateX(-50%); bottom:18px; padding:10px 16px; border-radius:10px; max-width:90vw; display:none; font-weight:600; border:1px solid var(--line); }
#message.ok { background:var(--ok-bg); color:var(--ok); }
#message.error { background:var(--err-bg); color:var(--err); }
</style>
</head>
<body>
<header><div class="wrap"><h1>Library Management System</h1><span class="badge" id="version">v...</span></div></header>
<main><div class="wrap">
  <section class="stats" aria-label="Summary">
    <div class="stat"><b id="statBooks">0</b><span>Books</span></div>
    <div class="stat"><b id="statAvailable">0</b><span>Available</span></div>
    <div class="stat"><b id="statIssued">0</b><span>Issued</span></div>
    <div class="stat"><b id="statMembers">0</b><span>Members</span></div>
  </section>

  <section class="grid">
    <form class="card" id="bookForm">
      <h2>Add a book</h2>
      <label for="bookTitle">Title</label><input id="bookTitle" maxlength="100" required>
      <label for="bookAuthor">Author</label><input id="bookAuthor" maxlength="100" required>
      <button type="submit">Add book</button>
    </form>
    <form class="card" id="memberForm">
      <h2>Add a member</h2>
      <label for="memberName">Name</label><input id="memberName" maxlength="100" required>
      <button type="submit">Add member</button>
    </form>
    <form class="card" id="issueForm">
      <h2>Issue a book</h2>
      <label for="issueBook">Available book</label><select id="issueBook" required></select>
      <label for="issueMember">Member</label><select id="issueMember" required></select>
      <button type="submit">Issue</button>
    </form>
    <form class="card" id="returnForm">
      <h2>Return a book</h2>
      <label for="returnBook">Issued book</label><select id="returnBook" required></select>
      <button type="submit">Return</button>
    </form>
  </section>

  <section class="card">
    <h2>Books</h2>
    <label for="search">Search by title or author</label>
    <input id="search" type="search" placeholder="Type to search">
    <div class="scroll"><table><thead><tr><th>ID</th><th>Title</th><th>Author</th><th>Status</th></tr></thead><tbody id="booksBody"></tbody></table></div>
  </section>

  <section class="grid">
    <div class="card">
      <h2>Members</h2>
      <div class="scroll"><table><thead><tr><th>ID</th><th>Name</th></tr></thead><tbody id="membersBody"></tbody></table></div>
    </div>
    <div class="card">
      <h2>Issued books</h2>
      <div class="scroll"><table><thead><tr><th>Book</th><th>Member</th><th>Issued on</th></tr></thead><tbody id="issuedBody"></tbody></table></div>
    </div>
    <div class="card">
      <h2>Backup</h2>
      <p class="empty">Make a copy of all data files.</p>
      <button type="button" id="backupButton">Create backup</button>
    </div>
  </section>
</div></main>
<div id="message" role="status" aria-live="polite"></div>
<script>
const $ = (id) => document.getElementById(id);

function el(tag, text, cls) {
  const e = document.createElement(tag);
  if (text !== undefined) e.textContent = text;
  if (cls) e.className = cls;
  return e;
}

let messageTimer;
function say(text, isError) {
  const box = $('message');
  box.textContent = text;
  box.className = isError ? 'error' : 'ok';
  box.style.display = 'block';
  clearTimeout(messageTimer);
  messageTimer = setTimeout(() => { box.style.display = 'none'; }, 3500);
}

async function api(path, method, body) {
  const options = { method: method || 'GET', headers: {} };
  if (body) {
    options.headers['Content-Type'] = 'application/json';
    options.body = JSON.stringify(body);
  }
  const res = await fetch(path, options);
  const data = await res.json();
  if (!res.ok) throw new Error(data.error || 'Request failed');
  return data;
}

function fillSelect(select, items, label) {
  select.replaceChildren();
  if (items.length === 0) {
    const none = el('option', 'Nothing available');
    none.value = '';
    select.appendChild(none);
    return;
  }
  items.forEach((item) => {
    const option = el('option', label(item));
    option.value = item.id !== undefined ? item.id : item.bookId;
    select.appendChild(option);
  });
}

function emptyRow(body, columns, text) {
  const tr = el('tr');
  const td = el('td', text, 'empty');
  td.colSpan = columns;
  tr.appendChild(td);
  body.appendChild(tr);
}

async function refresh() {
  const query = $('search').value.trim();
  const [health, shown, all, members, issued] = await Promise.all([
    api('/api/health'),
    api('/api/books' + (query ? '?q=' + encodeURIComponent(query) : '')),
    api('/api/books'),
    api('/api/members'),
    api('/api/issued')
  ]);

  $('version').textContent = 'v' + health.version;
  $('statBooks').textContent = health.books;
  $('statIssued').textContent = health.issued;
  $('statAvailable').textContent = health.books - health.issued;
  $('statMembers').textContent = health.members;

  const booksBody = $('booksBody');
  booksBody.replaceChildren();
  if (shown.length === 0) emptyRow(booksBody, 4, 'No books found.');
  shown.forEach((b) => {
    const tr = el('tr');
    tr.appendChild(el('td', b.id));
    tr.appendChild(el('td', b.title));
    tr.appendChild(el('td', b.author));
    const status = el('td');
    status.appendChild(el('span', b.available ? 'Available' : 'Issued', b.available ? 'tag ok' : 'tag out'));
    tr.appendChild(status);
    booksBody.appendChild(tr);
  });

  const membersBody = $('membersBody');
  membersBody.replaceChildren();
  if (members.length === 0) emptyRow(membersBody, 2, 'No members yet.');
  members.forEach((m) => {
    const tr = el('tr');
    tr.appendChild(el('td', m.id));
    tr.appendChild(el('td', m.name));
    membersBody.appendChild(tr);
  });

  const issuedBody = $('issuedBody');
  issuedBody.replaceChildren();
  if (issued.length === 0) emptyRow(issuedBody, 3, 'No books are issued.');
  issued.forEach((r) => {
    const tr = el('tr');
    tr.appendChild(el('td', r.bookTitle));
    tr.appendChild(el('td', r.memberName));
    tr.appendChild(el('td', r.issueDate));
    issuedBody.appendChild(tr);
  });

  fillSelect($('issueBook'), all.filter((b) => b.available), (b) => b.id + ' - ' + b.title);
  fillSelect($('issueMember'), members, (m) => m.id + ' - ' + m.name);
  fillSelect($('returnBook'), issued, (r) => r.bookId + ' - ' + r.bookTitle + ' (' + r.memberName + ')');
}

async function run(action, successText) {
  try {
    const result = await action();
    say(typeof successText === 'function' ? successText(result) : successText, false);
    await refresh();
  } catch (e) {
    say(e.message, true);
  }
}

$('bookForm').addEventListener('submit', (e) => {
  e.preventDefault();
  run(async () => {
    await api('/api/books', 'POST', { title: $('bookTitle').value, author: $('bookAuthor').value });
    $('bookForm').reset();
  }, 'Book added');
});

$('memberForm').addEventListener('submit', (e) => {
  e.preventDefault();
  run(async () => {
    await api('/api/members', 'POST', { name: $('memberName').value });
    $('memberForm').reset();
  }, 'Member added');
});

$('issueForm').addEventListener('submit', (e) => {
  e.preventDefault();
  run(() => api('/api/issue', 'POST', { bookId: $('issueBook').value, memberId: $('issueMember').value }), 'Book issued');
});

$('returnForm').addEventListener('submit', (e) => {
  e.preventDefault();
  run(() => api('/api/return', 'POST', { bookId: $('returnBook').value }),
      (r) => r.fine > 0 ? 'Book returned. Fine: Rs ' + r.fine : 'Book returned. No fine.');
});

$('backupButton').addEventListener('click', () => {
  run(() => api('/api/backup', 'POST'), (r) => 'Backup saved in ' + r.folder);
});

$('search').addEventListener('input', () => { refresh().catch((e) => say(e.message, true)); });

refresh().catch((e) => say(e.message, true));
</script>
</body>
</html>
""";
}
