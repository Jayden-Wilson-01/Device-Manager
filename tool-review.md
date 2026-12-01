# Tool Review

Overall the tools used in the project were interesting to use. Kotlin itself is a solid programming language which is easy to use and work with. Jetpack Compose on the other hand I found extremely frustrating and overwhelming to use, here's why.
I found that for basic UI elements like textboxes that you need to include multiple lines of code just to be able to type in the textbox let alone saving the input for later uses. 
I would definitely say that there is a steep learning curve for jetpack compose due to its bloatware and from my own personal experience I'd like to stay away from it as much as possible.

## AI Issues
1. **Firebase Key Mismatch:** Initial AI-generated deletion code sent `DELETE /{id}.json` using custom strings (`"ID-001"`), failing silently against seeded records stored under numeric array indices (`"0"`, `"1"`). Inspecting the live JSON tree led me to add dynamic key resolution in `deleteDevice()`
2. **`JsonNull` Crash:** Deleting array indices left `null` slots in Firebase, triggering `expected JsonObject` crashes on reload. I diagnosed the payload and added `if (element is JsonObject)` type guards.
