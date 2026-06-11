const assert = require('assert')
const fs = require('fs')
const path = require('path')

const locations = fs.readFileSync(path.join(__dirname, '..', 'locations.conf'), 'utf8')

assert.match(
  locations,
  /location\s+\^~\s+\/api\//,
  'API proxy location must use ^~ so static asset regexes do not intercept proxied .css/.js files'
)

console.log('nginx locations ok')
