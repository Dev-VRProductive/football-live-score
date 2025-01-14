    package com.football.data.repository.venue

    import com.football.common.result.Result
    import com.football.model.Venue

    interface VenueRepository {
        suspend fun getVenues(hashMap: HashMap<String, Any>): Result<List<Venue>>

    }