const assert = require('assert')
const {
  DEFAULT_PROBLEM_LIST_STATE,
  buildProblemListQuery,
  normalizeProblemListQuery
} = require('../src/utils/problemListState')

assert.deepStrictEqual(normalizeProblemListQuery({
  page: '3',
  pageSize: '40',
  difficulties: '1,3,5',
  searchStr: '动态规划'
}), {
  page: 3,
  pageSize: 40,
  difficulties: [1, 3, 5],
  searchStr: '动态规划'
})

assert.deepStrictEqual(normalizeProblemListQuery({
  page: '0',
  pageSize: 'foo',
  difficulties: '1,bad,6',
  searchStr: ''
}), DEFAULT_PROBLEM_LIST_STATE)

assert.deepStrictEqual(buildProblemListQuery({
  page: 2,
  pageSize: 40,
  difficulties: [2, 4],
  searchStr: '  graph  '
}), {
  page: '2',
  pageSize: '40',
  difficulties: '2,4',
  searchStr: 'graph'
})
