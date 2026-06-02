import { reactive } from 'vue'

const CONTEST_SESSION_KEY = 'goc_contest_sessions'

const readSessions = () => {
  const value = localStorage.getItem(CONTEST_SESSION_KEY)
  if (!value) return {}
  try {
    return JSON.parse(value)
  } catch {
    return {}
  }
}

export const contestSessionState = reactive({
  sessions: readSessions()
})

export const getContestSession = (contestId) => contestSessionState.sessions[String(contestId)] || null

export const getContestToken = (contestId) => getContestSession(contestId)?.contestToken || ''

export const setContestSession = (contestId, session) => {
  contestSessionState.sessions[String(contestId)] = session
  localStorage.setItem(CONTEST_SESSION_KEY, JSON.stringify(contestSessionState.sessions))
}

export const clearContestSession = (contestId) => {
  delete contestSessionState.sessions[String(contestId)]
  localStorage.setItem(CONTEST_SESSION_KEY, JSON.stringify(contestSessionState.sessions))
}
