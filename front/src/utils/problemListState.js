const DEFAULT_PROBLEM_LIST_STATE = {
  page: 1,
  pageSize: 20,
  difficulties: [1, 2, 3, 4, 5],
  searchStr: ''
}

const parsePositiveInteger = (value, fallback) => {
  const numberValue = Number(value)
  return Number.isInteger(numberValue) && numberValue > 0 ? numberValue : fallback
}

const normalizeDifficulties = (value) => {
  if (!value) {
    return [...DEFAULT_PROBLEM_LIST_STATE.difficulties]
  }
  const rawValues = Array.isArray(value) ? value : String(value).split(',')
  const difficulties = rawValues.map((item) => Number(item))

  return difficulties.length > 0 && difficulties.every((item) => Number.isInteger(item) && item >= 1 && item <= 5)
    ? [...new Set(difficulties)]
    : [...DEFAULT_PROBLEM_LIST_STATE.difficulties]
}

const normalizeProblemListQuery = (query = {}) => ({
  page: parsePositiveInteger(query.page, DEFAULT_PROBLEM_LIST_STATE.page),
  pageSize: parsePositiveInteger(query.pageSize, DEFAULT_PROBLEM_LIST_STATE.pageSize),
  difficulties: normalizeDifficulties(query.difficulties),
  searchStr: typeof query.searchStr === 'string' ? query.searchStr.trim() : DEFAULT_PROBLEM_LIST_STATE.searchStr
})

const buildProblemListQuery = (state) => {
  const query = {}
  const searchStr = state.searchStr?.trim()

  if (state.page !== DEFAULT_PROBLEM_LIST_STATE.page) {
    query.page = String(state.page)
  }
  if (state.pageSize !== DEFAULT_PROBLEM_LIST_STATE.pageSize) {
    query.pageSize = String(state.pageSize)
  }
  if (state.difficulties.join(',') !== DEFAULT_PROBLEM_LIST_STATE.difficulties.join(',')) {
    query.difficulties = state.difficulties.join(',')
  }
  if (searchStr) {
    query.searchStr = searchStr
  }

  return query
}

module.exports = {
  DEFAULT_PROBLEM_LIST_STATE,
  buildProblemListQuery,
  normalizeProblemListQuery
}
