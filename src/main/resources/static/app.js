const q = document.querySelector('#q');
const target = document.querySelector('#catalog');
const status = document.querySelector('#status');
const retry = document.querySelector('#retry');
const fallback = Object.freeze([
      { id: "judas-experience", name: "The Judas Experience", category: "Música & WebGL", badge: "432 Hz / Three.js", description: "Obra digital interactiva de 5 capítulos, motor armónico 432 Hz y archivo histórico de 300 galaxias.", url: "http://localhost:3000/judas" },
      { id: "disco-gospel", name: "Álbum Gospel — Ouro de Volta", category: "Música Sacra & Urbana", badge: "Master 24-bit", description: "Colección canónica de 15 pistas maestras (24-bit/48kHz) con afinación de Verdi a 432 Hz y perfiles Google Clone Voice.", url: "http://localhost:3000/music" },
      { id: "omega-backend", name: "OMEGA Megatron Java Gateway", category: "Sistemas & Backend", badge: "Java 21 LTS", description: "Pasarela empresarial en Java 21 LTS y Spring Boot con orquestación Aion Workforce y política Zero-Email.", url: "http://localhost:8080" },
      { id: "secure-t", name: "Secure-T Platform", category: "Ciberseguridad & IA", badge: "Trust & Safety", description: "Plataforma de moderación de contenido sensible, escalado de incidentes y detección de desinformación.", url: "https://belentani7.github.io/secure-t/" },
      { id: "open-school", name: "Belentani Open School", category: "Educación Tecnológica", badge: "Educación", description: "Currículo abierto de tecnología aplicada, desarrollo multi-agente e inteligencia artificial.", url: "https://open-school-sage.vercel.app/cursos.html" },
      { id: "fazluiz3d", name: "FazLuiz 3D Ecosystem", category: "Creative Tech", badge: "WebGL 3D", description: "Experiencias interactivas 3D y visualizaciones espaciales WebGL.", url: "https://belentani.es" }
]);
let products = [];
let offline = false;
let loading = true;
const normalize = value => String(value ?? '').normalize('NFD').replace(/\p{M}/gu, '').toLocaleLowerCase('es');
function safeUrl(value) {
  if (typeof value !== 'string' || !value.trim()) return null;
  try {
    const url = new URL(value);
    if (url.username || url.password) return null;
    const local = ['localhost', '127.0.0.1', '[::1]'].includes(url.hostname);
    if (local && !['localhost', '127.0.0.1', '[::1]'].includes(location.hostname)) return null;
    return url.protocol === 'https:' || (url.protocol === 'http:' && local) ? url.href : null;
  } catch { return null; }
}
function render() {
  target.replaceChildren();
  target.setAttribute('aria-busy', String(loading));
  if (loading) { status.textContent = 'Cargando catálogo…'; return; }
  const term = normalize(q.value).trim();
  const matches = products.filter(p => normalize([p.name,p.description,p.id,p.category,p.badge].join(' ')).includes(term));
  const fragment = document.createDocumentFragment();
  for (const p of matches) {
    const card = document.createElement('article');
    card.className = 'card';
    const top = document.createElement('div');
    top.className = 'card-top';
    const cat = document.createElement('span');
    cat.className = 'card-category';
    cat.textContent = p.category || 'Módulo';
    const badge = document.createElement('span');
    badge.className = 'card-badge';
    badge.textContent = p.badge || 'Sin estado verificado';
    top.append(cat,badge);
    const h = document.createElement('h2');
    h.className = 'card-title';
    h.textContent = p.name;
    const desc = document.createElement('p');
    desc.className = 'card-desc';
    desc.textContent = p.description || '';
    card.append(top,h,desc);
    const url = safeUrl(p.url);
    const link = document.createElement(url ? 'a' : 'span');
    link.className = url ? 'card-link' : 'status-text';
    link.textContent = url ? 'Explorar plataforma →' : 'Enlace no disponible desde este entorno';
    if (url) { link.href = url; link.target = '_blank'; link.rel = 'noopener noreferrer'; }
    card.append(link);
    fragment.append(card);
  }
  if (!matches.length) {
    const empty = document.createElement('p');
    empty.className = 'status-text';
    empty.textContent = 'No se encontraron productos coincidentes.';
    fragment.append(empty);
  }
  target.append(fragment);
  status.textContent = `${matches.length} resultados${offline ? ' · Copia de referencia (API no disponible)' : ' · Catálogo del servidor'}`;
}
async function load() {
  loading = true;
  retry.hidden = true;
  render();
  const controller = new AbortController();
  const timer = setTimeout(() => controller.abort(), 8000);
  try {
    const response = await fetch('/api/v1/catalog', { signal: controller.signal, headers: { Accept: 'application/json' } });
    if (!response.ok) throw new Error('HTTP ' + response.status);
    const data = await response.json();
    if (!Array.isArray(data) || data.some(p => !p || typeof p.id !== 'string' || typeof p.name !== 'string')) throw new Error('Invalid catalog');
    products = data;
    offline = false;
  } catch {
    products = fallback;
    offline = true;
    retry.hidden = false;
  } finally {
    clearTimeout(timer);
    loading = false;
    render();
  }
}
q.addEventListener('input', render);
retry.addEventListener('click', load);
load();
