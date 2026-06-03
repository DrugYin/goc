import request from '@/utils/request'

export const problemApis = {

  getProblemList: (params) => request.get('/problem', { params }),

  getProblemUrl: (id) => request.get(`/problem/getUrl/${id}`),

  getRandomProblem: () => request.get('/problem/random'),

  saveProblemScore: (data) => request.post('/problem/score', data),

  getLatestProblemScore: (id) => request.get(`/problem/score/latest/${id}`),

}
