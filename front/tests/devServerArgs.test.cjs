const assert = require('assert')
const {
  normalizeServeArgs,
  resolvePort
} = require('../scripts/dev-server.cjs')

const withExtraSeparator = normalizeServeArgs(['--', '--port', '8083'])

assert.deepStrictEqual(withExtraSeparator, ['--port', '8083'])
assert.strictEqual(resolvePort(withExtraSeparator, {}), '8083')

const fromEqualsSyntax = normalizeServeArgs(['--port=8091'])

assert.deepStrictEqual(fromEqualsSyntax, ['--port', '8091'])
assert.strictEqual(resolvePort(fromEqualsSyntax, {}), '8091')

const fromEnvironment = normalizeServeArgs([])

assert.deepStrictEqual(fromEnvironment, [])
assert.strictEqual(resolvePort(fromEnvironment, { PORT: '8123' }), '8123')

assert.throws(() => resolvePort(['--port', '70000'], {}), /有效端口/)

console.log('dev server args ok')
