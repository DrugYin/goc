const assert = require('assert')
const fs = require('fs')
const path = require('path')

const source = fs.readFileSync(path.join(__dirname, '..', 'src/views/practice/ProblemPractice.vue'), 'utf8')

assert.match(source, /name:\s*'ProblemList'/, 'practice return button should navigate back to the problem list route')
assert.doesNotMatch(source, /name:\s*'home'/, 'practice return button should not navigate to the home route')

console.log('practice return route ok')
