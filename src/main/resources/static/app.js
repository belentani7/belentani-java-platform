'use strict';

const search = document.querySelector('#q');
const catalog = document.querySelector('#catalog');
const status = document.querySelector('#status');
const retry = document.querySelector('#retry');
let products = [];

function safeUrl(value) {
  try {
    const url = new URL(value);
    return url.protocol === 'https:' ? url.href : null;
  } catch {
    return null;
  }
}

function render() {
  const term = search.value.trim().toLowerCase();
  const matches = products.filter(product =>
    [product.name, product.description, product.id].join(' ').toLowerCase().includes(term)
  );
  const fragment = document.createDocumentFragment();
  for (const product of matches) {
    const card = document.createElement('article');
    const heading = document.createElement('h2');
    const description = document.createElement('p');
    heading.textContent = product.name;
    description.textContent = product.description;
    card.append(heading, description);
    const url = safeUrl(product.url);
    if (url) {
      const link = document.createElement('a');
      link.href = url;
      link.textContent = 'Open ' + product.name;
      card.append(link);
    }
    fragment.append(card);
  }
  catalog.replaceChildren(fragment);
  status.textContent = matches.length === 0
    ? 'No matching products. Try another search.'
    : matches.length + (matches.length === 1 ? ' product' : ' products');
}

async function loadCatalog() {
  search.disabled = true;
  retry.hidden = true;
  catalog.setAttribute('aria-busy', 'true');
  catalog.replaceChildren();
  status.textContent = 'Loading catalog…';
  try {
    const response = await fetch('/api/v1/catalog', { headers: { Accept: 'application/json' } });
    if (!response.ok) throw new Error('HTTP ' + response.status);
    const data = await response.json();
    if (!Array.isArray(data) || !data.every(p => p && ['id', 'name', 'description', 'url'].every(key => typeof p[key] === 'string'))) {
      throw new Error('Invalid catalog response');
    }
    products = data;
    search.disabled = false;
    render();
  } catch {
    products = [];
    status.textContent = 'Catalog unavailable. Please try again.';
    retry.hidden = false;
  } finally {
    catalog.setAttribute('aria-busy', 'false');
  }
}

search.addEventListener('input', render);
retry.addEventListener('click', loadCatalog);
loadCatalog();
