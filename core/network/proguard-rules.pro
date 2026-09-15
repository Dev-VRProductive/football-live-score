# ProGuard/R8 Rules for core:network module
# For more details, see: http://developer.android.com/guide/developing/tools/proguard.html

# Suppress warnings for network mock/demo components if they reference non-existent modules or are not shipped.
-dontwarn com.football.network.retrofit.endpoint.NiaNetworkDataSource
-dontwarn com.football.network.retrofit.endpoint.RetrofitNiaNetwork
-dontwarn com.football.network.demo.DemoAssetManager
-dontwarn com.football.network.demo.DemoNiaNetworkDataSource