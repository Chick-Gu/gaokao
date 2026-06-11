const BASE = '/api'

async function req(url, options = {}) {
  const res = await fetch(`${BASE}${url}`, options)
  return res.json()
}

export function get(url, params = {}) {
  const qs = Object.entries(params)
    .filter(([,v]) => v != null && v !== '')
    .map(([k,v]) => `${k}=${encodeURIComponent(v)}`).join('&')
  return req(`${url}?${qs}`)
}

export function post(url, data = {}) {
  return req(url, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data)
  })
}
