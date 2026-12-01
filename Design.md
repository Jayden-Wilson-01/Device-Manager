# Design

## Summary
The app is an all in one hardware tracking app that monitors the health, cosmetic wear, and operational issues of hardware devices.
## Must Have
*   **Add and categorise hardware devices** - Assign **unique ID**, **device type**: laptop, phone, console, peripheral, printer, etc
*   **Condition rating** - Interactive slider, dropdown or rating to allow users to choose condition of the device: New, Excellent, Good, Fair
*   **Cosmetic damage** \- Select the form of cosmetic damage (multiple choice): scratches, dents, cracks
*   **Non-cosmetic damage** - Select the form of non-cosmetic malfunctions: battery health issues, power failure.
## Should Have
*   **Overall device state** \- Automatically sets the devices state based on cosmetic and non-cosmetic issues. Ratings are: critical, bad, good, excellent
*   **Multiple screens** - Navigate between: overview, inventory, device details, add device, edit device screens
*   **Inventory List** - Scrollable list of logged devices that utilize a **LazyColumn,** showing id, device name, overall state
*   **Top (x) devices** - A filtered list showing the top 10 devices with an overall rating of critical or bad.
*   **Database connection** - Connects to an online database to manage their devices
*   **Alerts** \- Displays alerts to users when encountering internet connection issues or no devices match a filter
## Could Have
*   **Offline mode** - Lets the user continue to work and use the app without an internet connection
*   **Network sync** - Automatically syncs local changes to the cloud database when internet access is restored.
*   **Reminders** \- Send push notifications to remind users about devices that have been marked critical or bad after 30 days
*   **Log history -** a list of a devices history as they get more warn or repaired
## Won't Have
*   **User based system** - Focused on core functionality of the app
*   **In app diagnosis** - No diagnosis that requires hardware and tools
# UI/UX & View Layer
## Wireframes
<img width="2048" height="923" alt="Flow" src="https://github.com/Jayden-Wilson-01/Device-Manager/blob/main/Screenshots/Wireframes.png" />
## Orientation
I’m choosing a vertical layout as most mobile apps use vertical layouts rather than a horizontal ones and as it brings the following UX benefits: 
*   Better ergonomics (Thumb Zone)
*   Natural reading/scanning (Top to bottom)
*   Better for list based content 
However responsive design principles will still be considered: 
*   modifier.fillMaxSize()
*   LazyColumn (Automatically adapt to screen sizes)
*   Flexible padding and margins

**As this is a mobile first app and due to time limitations, outstanding resizing abilities may not be added.**
## **App Screen Flow**
As of 01/12/2026 a edit device screen hasn't been added to the app due to time constraints, the following pages exist and follow the same screen flow as below:
1. Inventory screen
2. Device details screen
3. Add device screen
4. Delete device screen
<img width="2048" height="923" alt="Flow" src="https://github.com/Jayden-Wilson-01/Device-Manager/blob/main/Screenshots/Flow.png" />
## Compose UI Structure
### **Overview**
The app will be using the following components:
*   Text
*   Button
*   TopBar
*   Column (Stacked content that has a small number of items)
*   LazyColumn (Stacked content that has (n) number of items)
*   NavigationBar
*   TextField
*   Spinner
*   Checkbox
*   CustomCard (Containing data like text, buttons, etc)
### **High level structure**
All pages follow this form of structure
1. TopBar
2. App Contents
3. Navigation Bar
### **Visuals**
Here are visual wireframes, showing where components are used in the app. For a better look you can view [Figma](https://www.figma.com/design/pYPzFNHgUjdyXRTMHCkfR2/App-Wireframes?node-id=0-1&t=kYcpVoZBfun5Fdj4-1) or Github.
<img width="2048" height="923" alt="Flow" src="https://github.com/Jayden-Wilson-01/Device-Manager/blob/main/Screenshots/Structure.png" />
## State Hoisting (AI Generated)
State Hoisting is an architectural design pattern where a state variable is moved (hoisted) from a lower-level composable up to its parent to make the UI component stateless and reusable. (Google Gemini, 2026)
# MVVM Architecture & State Management
## MVVM & State
My app will use a MVVM pattern, and will use ViewModels to manage UI state through the additonal use of StateFlow and MutableStateFlow to manage the switching of screens reactively and ViewModel will be used to prevent data loss.
## Unidirectional Data Flow
A Unidirectional Data Flow will be used in the app. Composable functions will read immutable state values exposed by the ViewModel. (e.g clicking a button) which triggers a lambda or event upwards to the ViewModel, like how state hoisting works.
## Data Layer & Repository
The app will use a repository (source of truth) which will gather data from local storage (Room) and remote data from an external online database via REST API (fetching JSON data from a backend server). This ensures data is separate from the UI and provides the ability to include offline capabilities.
## Room Entity & JSON
Local data is handled by using Room JSON entities via the @entity annotation. MongoDB will be used where the app receives JSON from mongoDB via REST API and through HTTP.
# **Navigation & Resilience**
The app will use Jetpack Navigation Compose to manage the navigation between the overview and other additional screens. Routes are defined by passing entity identifiers as navigation arguments to destination composables.
The app handles errors gracefully by incorporating try-catch blocks around HTTP requests, REST API and other error prone functions. The app will also incorporate UI error messages for better UX.
# References
Google Gemini (2026) data hoisting section. Gemini response. Available at: [https://share.gemini.google/YofI6rdXFohm](https://share.gemini.google/YofI6rdXFohm) (Accessed: 01 December2026).
