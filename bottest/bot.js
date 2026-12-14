const bp = require('bedrock-protocol')
const version = process.argv[2]
const counts = {}, errors = {}
let last = '', done = false
const client = bp.createClient({ host: '127.0.0.1', port: 19132, version, offline: true, username: 'Bot' + version.replace(/\./g, '') })
const t0 = Date.now()
const log = (...a) => console.log(`[${version} +${Date.now() - t0}ms]`, ...a)

const items = new Set(), idents = new Set(), bad = {}
let maxBlock = 0
const flag = (k, v) => { bad[k] = bad[k] || new Set(); if (bad[k].size < 15) bad[k].add(v) }
const item = (id, where) => { if (id && id !== -1 && !items.has(id)) flag('unknown item in ' + where, id) }
const block = id => { if (id > maxBlock) maxBlock = id }
function uv (b, s) { let r = 0, sh = 0, c; do { c = b[s.o++]; r += (c & 127) * 2 ** sh; sh += 7 } while (c & 128); return r }
function zz (b, s) { const u = uv(b, s); return u % 2 ? -(u + 1) / 2 : u / 2 }
function chunk (p) {
  const b = p.payload, s = { o: 0 }
  for (let i = 0; i < p.sub_chunk_count; i++) {
    const ver = b[s.o++]; if (ver !== 8 && ver !== 9) return flag('subchunk version', ver)
    const layers = b[s.o++]; if (ver === 9) s.o++
    for (let l = 0; l < layers; l++) {
      const bits = b[s.o++] >> 1
      if (bits) s.o += Math.ceil(4096 / Math.floor(32 / bits)) * 4
      const n = bits ? zz(b, s) : 1
      for (let j = 0; j < n; j++) block(zz(b, s))
    }
  }
}
client.on('packet', p => {
  last = p.data.name; counts[last] = (counts[last] || 0) + 1
  const d = p.data.params
  try {
    if (last === 'item_registry') {
      const names = new Set()
      for (const i of d.itemstates) {
        if (items.has(i.runtime_id)) flag('duplicate item id', i.runtime_id + ' ' + i.name)
        if (names.has(i.name)) flag('duplicate item name', i.name)
        items.add(i.runtime_id); names.add(i.name)
        if (!i.name.startsWith('minecraft:')) flag('custom items', i.name)
      }
    }
    if (last === 'creative_content') {
      for (const g of d.groups) item(g.icon_item.network_id, 'creative group')
      for (const c of d.items) { item(c.item.network_id, 'creative'); block(c.item.block_runtime_id); if (c.group_index >= d.groups.length) flag('bad group index', c.group_index) }
    }
    if (last === 'crafting_data') {
      JSON.stringify(d, (k, v) => { if (k === 'network_id' && typeof v === 'number') item(v, 'recipes'); return typeof v === 'bigint' ? String(v) : v })
    }
    if (last === 'available_entity_identifiers') JSON.stringify(d, (k, v) => { if (typeof v === 'string' && v.includes(':')) idents.add(v); return v })
    if (last === 'add_entity' && !idents.has(d.entity_type)) flag('unknown entity', d.entity_type)
    if (last === 'update_block') block(d.block_runtime_id)
    if (last === 'level_chunk') chunk(d)
    if (last === 'start_game') log('custom blocks', d.block_properties.map(b => b.name).join(','), 'hashes', d.block_network_ids_are_hashes, 'engine', d.engine)
  } catch (e) { flag('checker', last + ': ' + e.message) }
})
client.on('error', e => { const k = String(e.message || e).slice(0, 600); if (!errors[k]) { errors[k] = 0; log('ERROR after', last, ':', k) } errors[k]++ })
client.on('spawn', () => log('SPAWN'))
client.on('kick', p => log('KICK', JSON.stringify(p)))
client.on('close', () => { log('CLOSE'); finish() })
function finish () { if (done) return; done = true; log('packets', JSON.stringify(counts)); log('maxBlock', maxBlock); for (const k in bad) log('BAD', k, [...bad[k]].join(' | ')); log('errors', Object.values(errors).reduce((a, b) => a + b, 0)); process.exit(0) }
setTimeout(finish, 45000)
