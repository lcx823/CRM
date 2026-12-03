export const palette = ['#b33a24', '#a98652', '#2c6357', '#3d5068', '#7c7161', '#d9724f', '#8a9a7b']

export const tooltipStyle = {
  trigger: 'axis',
  backgroundColor: 'rgba(24, 21, 16, 0.94)',
  borderWidth: 0,
  padding: [10, 14],
  textStyle: {
    color: '#f7f2e8',
    fontSize: 11,
    fontFamily: '"IBM Plex Mono", monospace'
  },
  extraCssText: 'border-radius:2px;box-shadow:0 12px 30px rgba(0,0,0,.18);'
}

export const tooltipItem = {
  ...tooltipStyle,
  trigger: 'item'
}

export const axisLine = {
  axisLine: { show: false },
  axisTick: { show: false },
  axisLabel: {
    color: '#8b8070',
    fontSize: 10,
    fontFamily: '"IBM Plex Mono", monospace'
  }
}

export const splitLine = {
  splitLine: {
    lineStyle: { color: 'rgba(24,21,16,.07)', type: 'dashed' }
  }
}

export const gridBase = { left: 8, right: 14, top: 22, bottom: 6, containLabel: true }

export const areaGradient = (color) => ({
  type: 'linear',
  x: 0,
  y: 0,
  x2: 0,
  y2: 1,
  colorStops: [
    { offset: 0, color: `${color}33` },
    { offset: 1, color: `${color}00` }
  ]
})
