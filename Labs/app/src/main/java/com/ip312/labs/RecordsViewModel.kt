package com.ip312.labs

import androidx.lifecycle.ViewModel
import com.ip312.labs.data.RecordDao
import com.ip312.labs.data.RecordRow
import kotlinx.coroutines.flow.Flow

class RecordsViewModel(
    recordDao: RecordDao
) : ViewModel() {

    val records: Flow<List<RecordRow>> = recordDao.observeTop()
}
