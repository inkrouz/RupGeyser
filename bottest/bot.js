const bp = require('bedrock-protocol')
const version = process.argv[2]
const counts = {}, errors = {}
let last = '', done = false
const client = bp.createClient({ host: '127.0.0.1', port: 19132, version, offline: true, username: 'Bot' + version.replace(/\./g, ''), raknetBackend: 'jsp-raknet', skipPing: true })
const t0 = Date.now()
const log = (...a) => console.log(`[${version} +${Date.now() - t0}ms]`, ...a)
client.on('packet', p => { last = p.data.name; counts[last] = (counts[last] || 0) + 1 })
client.on('error', e => { const k = String(e.message || e).slice(0, 600); if (!errors[k]) { errors[k] = 0; log('ERROR after', last, ':', k) } errors[k]++ })
client.on('spawn', () => log('SPAWN'))
client.on('kick', p => log('KICK', JSON.stringify(p)))
client.on('close', () => { log('CLOSE'); finish() })
function finish () { if (done) return; done = true; log('packets', JSON.stringify(counts)); log('errors', Object.values(errors).reduce((a, b) => a + b, 0)); process.exit(0) }
setTimeout(finish, 45000)
