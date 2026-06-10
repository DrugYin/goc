import request from '@/utils/request'

export const problemApis = {

  getProblemList: (params) => request.get('/problem', { params }),

  getProblemUrl: (id) => request.get(`/problem/getUrl/${id}`),

  getRandomProblem: () => request.get('/problem/random'),

  getDailyProblem: () => request.get('/problem/daily'),

  getDailyRanking: (params) => request.get('/problem/daily/ranking', { params }),

  getRanking: (params) => request.get('/problem/ranking', { params }),

  saveProblemScore: (data) => request.post('/problem/score', data),

  getLatestProblemScore: (id) => request.get(`/problem/score/latest/${id}`),

  getScoreHeatmap: (params) => request.get('/problem/score/heatmap', { params }),

}
