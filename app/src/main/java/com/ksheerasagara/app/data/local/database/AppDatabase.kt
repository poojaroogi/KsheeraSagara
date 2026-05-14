package com.ksheerasagara.app.data.local.database

import android.content.Context
import com.ksheerasagara.app.data.KsheeraDatabase

typealias AppDatabase = KsheeraDatabase

fun appDatabase(context: Context): AppDatabase = KsheeraDatabase.get(context)
