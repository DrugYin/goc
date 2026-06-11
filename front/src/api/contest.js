import request from '@/utils/request'

export const contestApis = {
  getContests: () => request.get('/contests'),
  getContest: (id) => request.get(`/contests/${id}`),
  getContestProblems: (id) => request.get(`/contests/${id}/problems`),
  joinContest: (id) => request.post(`/contests/${id}/join`),
  loginContestAccount: (id, data) => request.post(`/contests/${id}/account-login`, data),
  submitContestScore: (id, data, contestToken) => request.post(`/contests/${id}/submissions`, data, {
    headers: contestToken ? { 'X-GoC-Contest-Token': contestToken } : {}
  }),
  getLatestContestSubmission: (id, problemId, contestToken) => request.get(`/contests/${id}/submissions/latest/${problemId}`, {
    headers: contestToken ? { 'X-GoC-Contest-Token': contestToken } : {}
  }),
  getContestSubmissions: (id, params = {}, contestToken) => request.get(`/contests/${id}/submissions`, {
    params,
    headers: contestToken ? { 'X-GoC-Contest-Token': contestToken } : {}
  }),
  getRanking: (id, contestToken) => request.get(`/contests/${id}/ranking`, {
    headers: contestToken ? { 'X-GoC-Contest-Token': contestToken } : {}
  })
}
