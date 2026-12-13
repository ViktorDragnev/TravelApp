package com.example.travelassistantapp.vmUtils.interfaces

import com.example.travelassistantapp.data.database.enums.FilterForTimeFrame
import java.time.LocalDateTime

interface IFiltrationByTimeFrame {
    fun changeFilterByTimeFrame(filterForTimeFrame: FilterForTimeFrame)
    fun setCustomDateRange(start: LocalDateTime?, end: LocalDateTime?)
}