const assert = require('assert')
const fs = require('fs')
const path = require('path')

const source = fs.readFileSync(path.join(__dirname, '..', 'src/views/admin/AdminContests.vue'), 'utf8')

const loadDataMatch = source.match(/const loadData = async \(\) => \{[\s\S]*?\n\}/)
assert(loadDataMatch, 'AdminContests should define loadData')
assert.doesNotMatch(loadDataMatch[0], /loadProblemOptions|getProblemList/, 'initial contest loading should not fetch problem pages')

assert.match(source, /const loadProblemOptions = async \(\{[\s\S]*append\s*=\s*false[\s\S]*\}/, 'problem options loader should support append mode')
assert.match(source, /:remote-method="handleProblemSearch"/, 'problem select should use remote search')
assert.match(source, /@visible-change="handleProblemSelectVisible"/, 'problem select should load first page only when opened')
assert.match(source, /#footer/, 'problem select should expose a dropdown footer')
assert.match(source, /loadMoreProblemOptions/, 'problem select footer should load more options')

console.log('admin contests lazy load ok')
