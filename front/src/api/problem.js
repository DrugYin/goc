import request from '@/utils/request'

export const problemApis = {

  getProblemList: (params) => request.get('/api/problem', { params }),

  getProblemUrl: (id) => request.get(`/api/problem/getUrl/${id}`),

  getRandomProblem: () => request.get('/api/problem/random'),

}