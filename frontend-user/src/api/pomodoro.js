import request from './request'

export function getSettings() {
  return request({
    url: '/api/pomodoros/settings',
    method: 'get'
  })
}

export function updateSettings(data) {
  return request({
    url: '/api/pomodoros/settings',
    method: 'put',
    data
  })
}

export function startPomodoro(data) {
  return request({
    url: '/api/pomodoros/start',
    method: 'post',
    data
  })
}

export function completePomodoro(id) {
  return request({
    url: `/api/pomodoros/${id}/complete`,
    method: 'put'
  })
}

export function interruptPomodoro(id) {
  return request({
    url: `/api/pomodoros/${id}/interrupt`,
    method: 'put'
  })
}

export function getPomodoroHistory(params) {
  return request({
    url: '/api/pomodoros/history',
    method: 'get',
    params
  })
}

export function getTodayStats() {
  return request({
    url: '/api/pomodoros/today-stats',
    method: 'get'
  })
}
