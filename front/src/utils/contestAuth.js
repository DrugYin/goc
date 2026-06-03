import { reactive } from 'vue'

const CONTEST_SESSION_KEY = 'goc_contest_sessions'
const CONTEST_JOIN_KEY = 'goc_contest_joins'

const readJson = (key) => {
  const value = localStorage.getItem(key)
  if (!value) return {}
  try {
    return JSON.parse(value)
  } catch {
    return {}
  }
}

export const contestSessionState = reactive({
  sessions: readJson(CONTEST_SESSION_KEY),
  joins: readJson(CONTEST_JOIN_KEY)
})

export const getContestSession = (contestId) => contestSessionState.sessions[String(contestId)] || null

export const getContestToken = (contestId) => getContestSession(contestId)?.contestToken || ''

const joinKey = (contestId, userId) => `${contestId}:${userId || 'anonymous'}`

export const getContestJoined = (contestId, userId) => Boolean(contestSessionState.joins[joinKey(contestId, userId)])

export const setContestSession = (contestId, session) => {
  contestSessionState.sessions[String(contestId)] = session
  localStorage.setItem(CONTEST_SESSION_KEY, JSON.stringify(contestSessionState.sessions))
}

export const setContestJoined = (contestId, userId) => {
  contestSessionState.joins[joinKey(contestId, userId)] = true
  localStorage.setItem(CONTEST_JOIN_KEY, JSON.stringify(contestSessionState.joins))
}

export const clearContestSession = (contestId) => {
  delete contestSessionState.sessions[String(contestId)]
  localStorage.setItem(CONTEST_SESSION_KEY, JSON.stringify(contestSessionState.sessions))
}
