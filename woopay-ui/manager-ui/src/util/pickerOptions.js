// 日期范围<今天
export const rangPickerOptionsBeforeToday = {
  shortcuts: [
    {
      text: '最近一周',
      onClick(picker) {
        const end = new Date()
        const start = new Date()
        start.setTime(start.getTime() - 3600 * 1000 * 24 * 6)
        picker.$emit('pick', [start, end])
      }
    },
    {
      text: '最近一个月',
      onClick(picker) {
        const end = new Date()
        const start = new Date()
        start.setTime(start.getTime() - 3600 * 1000 * 24 * 29)
        picker.$emit('pick', [start, end])
      }
    },
    {
      text: '最近三个月',
      onClick(picker) {
        const end = new Date()
        const start = new Date()
        start.setTime(start.getTime() - 3600 * 1000 * 24 * 89)
        picker.$emit('pick', [start, end])
      }
    }
  ],
  disabledDate(time) {
    return time.getTime() > Date.now()
  }
}
// 日期限制<今天
export const pickerOptionsBeforeToday = {
  disabledDate(time) {
    return time.getTime() > Date.now() - 8.64e7
  }
}
// 日期限制<=今天
export const pickerOptionsBeforeIncludeToday = {
  disabledDate(time) {
    return time.getTime() > Date.now()
  }
}
// 日期限制>=今天并带有长期的快捷键
export const pickerOptionsAfterIncludeTodayExtra = {
  shortcuts: [{
    text: '长期',
    onClick(picker) {
      picker.$emit('pick', new Date('9999-12-31'))
    }
  }],
  disabledDate(time) {
    return time.getTime() < Date.now() - 8.64e7
  }
}
// 日期限制>=今天
export const pickerOptionsAfterIncludeToday = {
  disabledDate(time) {
    return time.getTime() < Date.now() - 8.64e7
  }
}
// 日期限制>今天
export const pickerOptionsAfterToday = {
  disabledDate(time) {
    return time.getTime() < Date.now()
  }
}
// 限制月份--包括当月及之前
export const pickerOptionsIncludeMonth = {
  disabledDate(time) {
    var date = new Date()
    var year = date.getFullYear()
    var month = date.getMonth() + 1
    if (month >= 1 && month <= 9) {
      month = '0' + month
    }
    var currentdate = year.toString() + month.toString()
    var timeyear = time.getFullYear()
    var timemonth = time.getMonth() + 1
    if (timemonth >= 1 && timemonth <= 9) {
      timemonth = '0' + timemonth
    }
    var timedate = timeyear.toString() + timemonth.toString()
    return currentdate < timedate
  }
}
// 限制月份--< 当月
export const pickerOptionsBeforeTheMonth = {
  disabledDate(time) {
    const t = new Date().getDate()
    return time.getTime() > Date.now() - 8.64e7 * t
  }
}
// 判断时间间隔天数
export function betweenDays(startDate, endDate) {
  let betweenTime = 0
  if (startDate && endDate) {
    // Date.parse() 解析一个日期时间字符串，并返回1970/1/1 午夜距离该日期时间的毫秒数
    const nows = Date.parse(new Date())
    const time1 = Date.parse(new Date(startDate))
    const time2 = Date.parse(new Date(endDate))
    if (time1 < nows) {
      betweenTime = time2 - nows
    } else {
      betweenTime = time2 - time1
    }
    const nDays = Math.abs(parseInt(betweenTime / 1000 / 3600 / 24))
    return nDays
  }
}
// 时间跨度不超过三个月
export const pickerInThreeOptions = () => {
  let mindate = ''
  let maxdate = ''
  return {
    clearDate: () => {
      mindate = ''
      maxdate = ''
    },
    shortcuts: [
      {
        text: '最近一周',
        onClick(picker) {
          const end = new Date()
          const start = new Date()
          start.setTime(start.getTime() - 3600 * 1000 * 24 * 6)
          picker.$emit('pick', [start, end])
        }
      },
      {
        text: '最近一个月',
        onClick(picker) {
          const end = new Date()
          const start = new Date()
          start.setTime(start.getTime() - 3600 * 1000 * 24 * 29)
          picker.$emit('pick', [start, end])
        }
      },
      {
        text: '最近三个月',
        onClick(picker) {
          const end = new Date()
          const start = new Date()
          start.setTime(start.getTime() - 3600 * 1000 * 24 * 89)
          mindate = start
          maxdate = end
          picker.$emit('pick', [start, end])
        }
      }
    ],
    onPick({ maxDate, minDate }) {
      mindate = minDate
      maxdate = maxDate
      console.log(maxdate)
    },
    disabledDate: (time) => {
      const three = 30 * 3 * 24 * 3600 * 1000
      if (mindate) {
        return (
          time.getTime() > Date.now() ||
          time.getTime() > new Date(mindate.getTime() + three) ||
          time.getTime() < new Date(mindate.getTime() - three)
        )
      } else {
        return time.getTime() > Date.now()
      }
    }
  }
}
