// Тестовый вход клиентом Bedrock 1.21.50. Аргументы: режим (skip | download)
const { Client } = require('bedrock-protocol/src/client')

const mode = process.argv[2] || 'skip'
const version = process.env.BEDROCK_VERSION || '1.21.50'
const log = (...a) => console.log(`[${mode}]`, ...a)
const counts = {}
let spawned = false

process.on('uncaughtException', e => log('UNCAUGHT', e.message))
const client = new Client({ host: '127.0.0.1', port: 19132, username: 'Tester_' + mode, version, offline: true,
  raknetBackend: 'raknet-native', connectTimeout: 20000, autoInitPlayer: true })

client.on('packet', ({ data }) => {
  counts[data.name] = (counts[data.name] || 0) + 1
  if (counts[data.name] === 1) log('<-', data.name)
})
client.on('error', e => log('ERROR', String(e.stack || e).slice(0, 1500)))
client.on('kick', p => log('KICK', JSON.stringify(p)))
client.on('close', () => log('CLOSE'))
client.on('play_status', p => log('play_status', p.status))
client.on('spawn', () => { spawned = true; log('SPAWNED') })

const reply = status => client.write('resource_pack_client_response',
  { response_status: status, response_status_name: 'resourcepackstackfinished', resourcepackids: [] })

client.once('resource_packs_info', info => {
  const packs = info.texture_packs || []
  log('packs', JSON.stringify(info, (k, v) => typeof v === 'bigint' ? String(v) : v))
  client.once('resource_pack_stack', () => {
    reply('completed')
    client.queue('client_cache_status', { enabled: false })
    setTimeout(() => client.queue('request_chunk_radius', { chunk_radius: 8, max_radius: 8 }), 500)
  })
  if (mode === 'skip' || packs.length === 0) return reply('completed')
  // библиотека читает UUID без перестановки байт, как у Bedrock: берём настоящий UUID из content_identity
  packs.forEach(p => { p.uuid = p.content_identity })
  const pending = new Map()
  client.on('resource_pack_data_info', d => {
    log('data_info', d.pack_id, 'chunks', d.chunk_count, 'size', String(d.size))
    pending.set(d.pack_id.split('_')[0], d.chunk_count)
    for (let i = 0; i < d.chunk_count; i++) client.write('resource_pack_chunk_request', { pack_id: d.pack_id, chunk_index: i })
  })
  let done = 0
  client.on('resource_pack_chunk_data', c => {
    const key = c.pack_id.split('_')[0]
    pending.set(key, pending.get(key) - 1)
    if (pending.get(key) === 0 && ++done === packs.length) reply('have_all_packs')
  })
  client.write('resource_pack_client_response', { response_status: 'send_packs', response_status_name: 'downloading',
    resourcepackids: packs.map(p => `${p.uuid}_${p.version}`) })
})

client.connect()
setTimeout(() => {
  log('RESULT spawned=' + spawned, JSON.stringify(counts))
  try { client.disconnect() } catch (e) {}
  setTimeout(() => process.exit(0), 2000)
}, 40000)
