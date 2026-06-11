const assert = require('assert')
const fs = require('fs')
const path = require('path')

const practicePages = [
  'src/views/practice/ProblemPractice.vue',
  'src/views/contest/ContestPractice.vue'
]

const sharedCss = fs.readFileSync(path.join(__dirname, '..', 'src/assets/practice-loading.css'), 'utf8')
assert.match(sharedCss, /background:\s*rgba\(\s*255,\s*255,\s*255,\s*0\.\d+\s*\)/, 'shared CSS should use a translucent loading mask')
assert.match(sharedCss, /backdrop-filter:\s*blur\(/, 'shared CSS should soften content behind the translucent mask')

for (const page of practicePages) {
  const source = fs.readFileSync(path.join(__dirname, '..', page), 'utf8')
  assert.match(source, /useIframeLoading/, `${page} should use the useIframeLoading composable`)
  assert.match(source, /handleFrameLoad/, `${page} should handle iframe load completion`)
  assert.match(source, /v-if="frameLoading"/, `${page} should render a loading overlay before iframe load`)
  assert.match(source, /@load="handleFrameLoad"/, `${page} should hide loading through the iframe load handler`)
  assert.match(source, /practice-loading\.css/, `${page} should import the shared loading CSS`)
}

console.log('practice loading ok')
