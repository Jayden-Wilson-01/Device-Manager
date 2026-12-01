# Security Review

# **Unauthenticated Database Access**
currently the app accesses the database via a direct URL via HTTP without any authentication.

```kotlin
private const val BASE_URL = "https://devicemanager-8fa79-default-rtdb.europe-west1.firebasedatabase.app/"
```

**Risks**: The database is open to the public so anyone can change records directly. Individuals can even permanently delete records without authentication.

**Mitigation**: Use authentication and only allow access to the database directly via firebase for admins.
# Path Injection
Device IDs provided by users are directly mapped into URL path parameters without sanitisation.\]

```kotlin
 @PUT("{id}.json")
suspend fun addDevice(@Path("id") id: String, @Body device: Device)

@DELETE("{id}.json")
suspend fun deleteDeviceById(@Path("id") id: String)
```

**Risks**: If a user enters a device ID containing path navigation sequences (e.g., ../other\_node or / characters), the HTTP request could manipulate or delete nodes outside the intended endpoint.

**Mitigation**: Sanitize or validate device.id prior to executing API calls:
# Hardcoded Endpoint Credentials
The full firebase Database URL is hardcoded in source code.

```kotlin
private const val BASE_URL = "https://devicemanager-8fa79-default-rtdb.europe-west1.firebasedatabase.app/"
```

**Risks**: Static analysis tools or APK decompilers (e.g. jadx) can easily extract your database URL

**Mitigation**: Move database URLs and API keys into local.properties or BuildConfig:
