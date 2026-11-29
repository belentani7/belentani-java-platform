const q = document.querySelector('#q');
const target = document.querySelector('#catalog');
const status = document.querySelector('#status');
let products = [];

function render() {
  target.replaceChildren();
  const term = q.value.toLowerCase().trim();
  const matches = products.filter(p => 
    [p.name, p.description, p.id, p.category, p.badge].join(' ').toLowerCase().includes(term)
  );

  if (matches.length === 0) {
    const emptyMsg = document.createElement('p');
    emptyMsg.className = 'status-text';
    emptyMsg.textContent = 'No se encontraron productos coincidentes.';
    target.append(emptyMsg);
    status.textContent = '0 resultados';
    return;
  }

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
    badge.textContent = p.badge || 'PRODUCCIÓN';

    top.append(cat, badge);

    const h = document.createElement('h2');
    h.className = 'card-title';
    h.textContent = p.name;

    const desc = document.createElement('p');
    desc.className = 'card-desc';
    desc.textContent = p.description;

    const a = document.createElement('a');
    a.className = 'card-link';
    a.textContent = 'Explorar plataforma →';
    a.href = p.url;
    a.target = '_blank';
    a.rel = 'noreferrer';

    card.append(top, h, desc, a);
    target.append(card);
  }

  status.textContent = `${matches.length} productos disponibles`;
}

q.addEventListener('input', render);

fetch('/api/v1/catalog')
  .then(r => {
    if (!r.ok) throw new Error(`HTTP ${r.status}`);
    return r.json();
  })
  .then(data => {
    products = data;
    render();
  })
  .catch(() => {
    // Fallback integrado directo para resiliencia offline
    products = [
      { id: "judas-experience", name: "The Judas Experience", category: "Música & WebGL", badge: "432 Hz / Three.js", description: "Obra digital interactiva de 5 capítulos, motor armónico 432 Hz y archivo histórico de 300 galaxias.", url: "http://localhost:3000/judas" },
      { id: "disco-gospel", name: "Álbum Gospel — Ouro de Volta", category: "Música Sacra & Urbana", badge: "Master 24-bit", description: "Colección canónica de 15 pistas maestras (24-bit/48kHz) con afinación de Verdi a 432 Hz y perfiles Google Clone Voice.", url: "http://localhost:3000/music" },
      { id: "omega-backend", name: "OMEGA Megatron Java Gateway", category: "Sistemas & Backend", badge: "Java 21 LTS", description: "Pasarela empresarial en Java 21 LTS y Spring Boot con orquestación Aion Workforce y política Zero-Email.", url: "http://localhost:8080" },
      { id: "secure-t", name: "Secure-T Platform", category: "Ciberseguridad & IA", badge: "Trust & Safety", description: "Plataforma de moderación de contenido sensible, escalado de incidentes y detección de desinformación.", url: "https://belentani7.github.io/secure-t/" },
      { id: "open-school", name: "Belentani Open School", category: "Educación Tecnológica", badge: "Educación", description: "Currículo abierto de tecnología aplicada, desarrollo multi-agente e inteligencia artificial.", url: "https://open-school-sage.vercel.app/cursos.html" },
      { id: "fazluiz3d", name: "FazLuiz 3D Ecosystem", category: "Creative Tech", badge: "WebGL 3D", description: "Experiencias interactivas 3D y visualizaciones espaciales WebGL.", url: "https://belentani.es" }
    ];
    render();
  });
