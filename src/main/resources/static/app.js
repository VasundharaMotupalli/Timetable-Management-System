let auth, me;
const $ = id => document.getElementById(id);
const esc = s => String(s ?? '').replace(/[&<>"']/g, c => `&#${c.charCodeAt(0)};`);
const DAYS = ['Monday','Tuesday','Wednesday','Thursday','Friday','Saturday'];
const FIELDS = {   // key, label, kind
  departments: [['name','Name']],
  sections: [['name','Year/Section'],['department','Department','departments']],
  subjects: [['name','Name'],['section','Section','sections']],
  rooms: [['name','Room/Lab']],
  periods: [['name','Name'],['startTime','Start','time'],['endTime','End','time']],
  users: [['username','User ID'],['password','Password','password'],['name','Full name'],
          ['role','Role',['STUDENT','FACULTY','ADMIN']],['section','Section (students)','sections']],
  entries: [['day','Day',DAYS],['period','Period','periods'],['section','Section','sections'],
          ['subject','Subject','subjects'],['faculty','Faculty','users'],['room','Room','rooms']]
};

async function api(path, method = 'GET', body) {
  const r = await fetch('/api/' + path, { method, body: body && JSON.stringify(body),
    headers: { Authorization: auth, 'Content-Type': 'application/json' } });
  const text = await r.text();
  const data = text ? JSON.parse(text) : null;
  if (!r.ok) throw new Error(r.status === 401 ? 'Wrong user ID or password' : data?.error || 'Request failed');
  return data;
}
window.onunhandledrejection = e => alert(e.reason.message);

async function login() {
  auth = 'Basic ' + btoa($('u').value + ':' + $('p').value);
  me = await api('me');
  $('login').classList.add('d-none'); $('out').classList.remove('d-none');
  const news = (await api('notices')).map(n => `<div class="alert alert-info py-1">${esc(n.message)}</div>`).join('');
  $('app').innerHTML = `<h4>${esc(me.name)} (${me.role})</h4>${news}<div id="admin"></div><div id="grid"></div>`;
  if (me.role === 'ADMIN') await adminPage('entries'); else await grid();
}

const label = x => x ? esc(x.name) + (x.department ? ' - ' + esc(x.department.name) : '') : '';

async function adminPage(type, editing) {
  const fields = FIELDS[type], rows = await api('admin/' + type), options = {};
  for (const [key,, kind] of fields)
    if (typeof kind === 'string' && FIELDS[kind]) {
      options[key] = await api('admin/' + kind);
      if (key === 'faculty') options[key] = options[key].filter(u => u.role === 'FACULTY');
    }
  const counts = await Promise.all(['sections','users','rooms','entries'].map(t => api('admin/' + t)));
  const cards = [['Classes',counts[0].length],['Faculty',counts[1].filter(u => u.role === 'FACULTY').length],
    ['Rooms',counts[2].length],['Scheduled periods',counts[3].length]];
  const input = ([key, title, kind]) => {
    const v = editing?.[key];
    if (Array.isArray(kind) || options[key]) {
      const list = options[key] ? options[key].map(o => [o.id, label(o)]) : kind.map(k => [k, k]);
      return `<select id="f_${key}" class="form-select"><option value="">${title}</option>${list.map(([id, t]) =>
        `<option value="${id}" ${String(v?.id ?? v) === String(id) ? 'selected' : ''}>${t}</option>`).join('')}</select>`;
    }
    return `<input id="f_${key}" class="form-control" type="${kind || 'text'}" placeholder="${title}" title="${title}" value="${esc(v)}">`;
  };
  $('admin').innerHTML = `
   <div class="row g-2 mb-3">${cards.map(([t, n]) => `<div class="col-6 col-md-3"><div class="card p-2">${t}<h3>${n}</h3></div></div>`).join('')}</div>
   <div class="mb-3">${Object.keys(FIELDS).map(t => `<button class="btn btn-sm me-1 mb-1 ${t === type ? 'btn-primary' : 'btn-outline-primary'}" onclick="adminPage('${t}')">${t === 'entries' ? 'timetable' : t}</button>`).join('')}
   <button class="btn btn-sm btn-success mb-1" onclick="publish()">Publish timetable</button></div>
   <div class="row g-2 mb-2">${fields.map(f => `<div class="col-md-4">${input(f)}</div>`).join('')}</div>
   <button class="btn btn-primary mb-3" id="save">${editing ? 'Update' : 'Add'}</button>
   <div class="table-responsive"><table class="table table-bordered bg-white"><tr>${fields.filter(f => f[0] !== 'password').map(f => `<th>${f[1]}</th>`).join('')}<th>Actions</th></tr>
   ${rows.map((r, i) => `<tr>${fields.filter(f => f[0] !== 'password').map(([k]) => `<td>${typeof r[k] === 'object' ? label(r[k]) : esc(r[k])}</td>`).join('')}
    <td><button class="btn btn-sm btn-warning edit" data-i="${i}">Edit</button>
    <button class="btn btn-sm btn-danger del" data-i="${i}">Delete</button></td></tr>`).join('')}</table></div>`;
  $('save').onclick = async () => {
    const body = { id: editing?.id };
    for (const [key] of fields) {
      const v = $('f_' + key).value;
      body[key] = options[key] ? (v ? { id: +v } : null) : v || null;
    }
    await api('admin/' + type, 'POST', body);
    await adminPage(type);
  };
  document.querySelectorAll('.edit').forEach(b => b.onclick = () => adminPage(type, rows[b.dataset.i]));
  document.querySelectorAll('.del').forEach(b => b.onclick = async () => {
    if (!confirm('Delete this record?')) return;
    await api(`admin/${type}/${rows[b.dataset.i].id}`, 'DELETE');
    await adminPage(type);
  });
}

async function publish() { await api('admin/publish', 'POST'); alert('Published'); }

async function grid() {
  const data = await api('timetable');
  const periods = [...new Map(data.map(e => [e.period.id, e.period])).values()]
    .sort((a, b) => a.startTime.localeCompare(b.startTime));
  const today = new Date().toLocaleDateString('en-US', { weekday: 'long' });
  $('grid').innerHTML = !data.length ? '<p>No published timetable yet.</p>' :
    `<div class="table-responsive"><table class="table table-bordered bg-white"><tr><th>Day</th>
    ${periods.map(p => `<th>${esc(p.name)}<br><small>${esc(p.startTime)}-${esc(p.endTime)}</small></th>`).join('')}</tr>
    ${DAYS.map(d => `<tr class="${d === today ? 'table-warning' : ''}"><th>${d}</th>${periods.map(p => {
      const e = data.find(x => x.day === d && x.period.id === p.id);
      return `<td>${e ? `<b>${esc(e.subject.name)}</b><br>${me.role === 'FACULTY' ? label(e.section) : esc(e.faculty.name)}<br><small>${esc(e.room.name)}</small>` : '-'}</td>`;
    }).join('')}</tr>`).join('')}</table></div>`;
}
