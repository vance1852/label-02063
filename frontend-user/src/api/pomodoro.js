import request from './request'

// 启动番茄钟
export const startPomodoro = (data) => {
  return request.post('/pomodoros', data)
}

// 完成番茄钟
export const completePomodoro = (id) => {
  return request.put(`/pomodoros/${id}/complete`)
}

// 中断番茄钟
export const interruptPomodoro = (id, reason) => {
  return request.put(`/pomodoros/${id}/interrupt`, { reason })
}

// 获取正在运行的番茄钟
export const getRunningPomodoro = () => {
  return request.get('/pomodoros/running')
}

// 获取番茄钟历史记录
export const getPomodoroHistory = (params) => {
  return request.get('/pomodoros', { params })
}

// 获取番茄钟统计
export const getPomodoroStats = () => {
  return request.get('/pomodoros/stats')
}

// 获取今日番茄钟统计
export const getTodayPomodoroStats = () => {
  return request.get('/pomodoros/stats/today')
}
