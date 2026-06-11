const assert = require('assert')
const fs = require('fs')
const path = require('path')

const practicePages = [
  'src/views/practice/ProblemPractice.vue',
  'src/views/contest/ContestPractice.vue'
]

for (const page of practicePages) {
  const source = fs.readFileSync(path.join(__dirname, '..', page), 'utf8')
  assert.match(source, /frameLoading\s*=\s*ref\(true\)/, `${page} should start with a frame loading state`)
  assert.match(source, /handleFrameLoad/, `${page} should handle iframe load completion`)
  assert.match(source, /v-if="frameLoading"/, `${page} should render a loading overlay before iframe load`)
  assert.match(source, /@load="handleFrameLoad"/, `${page} should hide loading through the iframe load handler`)
  assert.match(source, /background:\s*rgba\(\s*255,\s*255,\s*255,\s*0\.\d+\s*\)/, `${page} should use a translucent loading mask`)
  assert.match(source, /backdrop-filter:\s*blur\(/, `${page} should soften content behind the translucent mask`)
}

console.log('practice loading ok')
