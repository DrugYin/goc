import request from '@/utils/request'

export const problemApis = {

  getProblemList: (params) => request.get('/problem', { params }),

  getProblemUrl: (id) => request.get(`/problem/getUrl/${id}`),

  getRandomProblem: () => request.get('/problem/random'),

}
