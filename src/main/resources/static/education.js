(() => {
  const panel = document.querySelector('#education');
  const form = document.querySelector('#edu-form');
  const count = document.querySelector('#edu-count');
  const list = document.querySelector('#edu-list');
  const more = document.querySelector('#edu-more');
  let active;
  let query = new URLSearchParams(new FormData(form));

  async function load(append) {
    active?.abort();
    active = new AbortController();
    const { signal } = active;
    more.hidden = true;
    count.textContent = 'Buscando…';
    if (!append) list.replaceChildren();
    query.set('offset', list.childElementCount);
    query.set('limit', 10);
    try {
      const response = await fetch('api/v1/education?' + query, { signal });
      if (!response.ok) throw new Error();
      const page = await response.json();
      if (signal.aborted) return;
      panel.hidden = false;
      for (const entry of page.items) {
        const card = document.createElement('details');
        const title = document.createElement('summary');
        const body = document.createElement('p');
        title.textContent = entry.title + ' · ' + entry.group;
        body.textContent = entry.detail;
        card.append(title, body);
        list.append(card);
      }
      count.textContent = page.total ? list.childElementCount + ' de ' + page.total + ' resultados' : 'Sin resultados';
      more.hidden = list.childElementCount >= page.total;
    } catch {
      if (!signal.aborted) count.textContent = 'No se pudo consultar la biblioteca. Repite la búsqueda.';
    }
  }
  form.addEventListener('submit', event => {
    event.preventDefault();
    query = new URLSearchParams(new FormData(form));
    load(false);
  });
  more.addEventListener('click', () => load(true));
  load(false);
})();
