    package com.football.data.repository.venue

    import com.football.common.result.Result
    import com.football.model.Venue
    import retrofit2.Call

    interface VenueRepository {
        suspend fun getVenues(hashMap: HashMap<String, Any>): Result<List<Venue>>

    }