package com.tadami.shared.core

import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlSchema
import com.tadami.shared.db.achievement.AchievementsDatabase
import com.tadami.shared.db.library.TadamiLibraryDatabase

expect class DatabaseDriverFactory {
    fun createDriver(
        schema: SqlSchema<QueryResult.Value<Unit>>,
        name: String,
    ): SqlDriver
}

class TadamiDatabases(
    driverFactory: DatabaseDriverFactory,
) {
    val library: TadamiLibraryDatabase = TadamiLibraryDatabase(
        driverFactory.createDriver(TadamiLibraryDatabase.Schema, "tadami_library.db"),
    )

    val achievements: AchievementsDatabase = AchievementsDatabase(
        driverFactory.createDriver(AchievementsDatabase.Schema, "achievements.db"),
    )
}
