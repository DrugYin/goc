const formatDateTimeText = (value) => {
  if (!value) return '-'
  return String(value).replace('T', ' ').slice(0, 19)
}

const getContestStatus = (contest, now = Date.now()) => {
  const start = new Date(contest.startTime).getTime()
  const end = new Date(contest.endTime).getTime()

  if (Number.isNaN(start) || Number.isNaN(end)) {
    return { label: '待确认', tone: 'info' }
  }
  if (now < start) return { label: '未开始', tone: 'info' }
  if (now > end) return { label: '已结束', tone: 'warning' }
  return { label: '进行中', tone: 'success' }
}

const formatDurationText = (contest) => {
  const start = new Date(contest.startTime).getTime()
  const end = new Date(contest.endTime).getTime()
  if (Number.isNaN(start) || Number.isNaN(end) || end <= start) return '-'

  const totalSeconds = Math.floor((end - start) / 1000)
  const hours = Math.floor(totalSeconds / 3600)
  const minutes = Math.floor((totalSeconds % 3600) / 60)
  const seconds = totalSeconds % 60
  return `${String(hours).padStart(2, '0')} 小时 ${String(minutes).padStart(2, '0')} 分 ${String(seconds).padStart(2, '0')} 秒`
}

const buildContestCards = (contests = [], now = Date.now()) => {
  return [...contests]
    .sort((a, b) => new Date(b.startTime).getTime() - new Date(a.startTime).getTime())
    .map((contest) => ({
      ...contest,
      status: getContestStatus(contest, now),
      typeLabel: contest.type === 'PUBLIC' ? '公开赛' : '账号赛',
      startText: formatDateTimeText(contest.startTime),
      endText: formatDateTimeText(contest.endTime),
      durationText: formatDurationText(contest)
    }))
}

module.exports = {
  buildContestCards,
  formatDateTimeText,
  getContestStatus
}
