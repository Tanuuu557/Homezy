1. Title and summary

Name: Homezy
One-line summary: An Android app for buying, renting, and listing properties, with separate flows for buyers and sellers.
Status: Academic project, built with Kotlin and SQLite.

2. Features
   
Buyer

Browse featured and recently added properties
Search and filter by location, budget, type, bedrooms, and amenities
View property details with photos, specs, and amenities
Save favourite properties and view them in the Saved tab
Send enquiries to sellers and request a visit with a chosen date and time
Find nearby schools, hospitals, and transport on the map

Seller

Dashboard with listing count, views, enquiries, and visit requests
Add a property, upload photos, and manage listings (edit, remove)
Accept or reject visit requests and read buyer enquiries

Accounts

Sign up and log in as a buyer or seller
Forgot password (reset inside the app)

3. Tech stack


Area	Technology
Language	Kotlin
UI	XML layouts and Views
Database	SQLite (SQLiteOpenHelper, DAO pattern)
Async	Kotlin coroutines with lifecycleScope
Local storage	SharedPreferences (favourites)
Maps	Google Maps intents
Minimum SDK	35

4. Database design

users: email (primary key), full name, password, role
properties: id (primary key) and the listing details (price, title, address, beds, baths, area, description, amenities, image)
enquiries: id, property ID, buyer name, message, timestamp
visits: id, property ID, buyer name, date, time, status (PENDING, ACCEPTED, REJECTED)

Add a short note that the database version is 3, and that the upgrade keeps existing data.

5. Project structure

app/src/main/java/com/example/homezyapp/
├── AppDatabase.kt        # SQLite schema and upgrades
├── UserDao.kt            # Accounts: sign up, log in, password reset
├── PropertyDao.kt        # Property CRUD
├── RequestDao.kt         # Enquiries and visit requests
├── Property.kt           # Property model and sample data
├── Favorites.kt          # SharedPreferences favourites
├── BottomNav.kt          # Shared bottom navigation
├── LoginActivity.kt      # Login, sign up link, Google and password reset
├── HomeActivity.kt       # Buyer home
└── ...

6. How to run

Clone the repository: git clone https://github.com/Tanuuu557/Homezy.git
Open the folder in Android Studio.
Let Gradle sync finish.
Run the app on an emulator with Google Play (needed for the maps features).
Sign up as a buyer or seller to start.

7. Known limitations

Passwords are stored as plain text. A real app would hash them (for example, with BCrypt).
Google sign-in is a demo flow. It doesn't use Google's real sign-in service.
Password reset works inside the app. No email is sent.
Data is stored on the device, so each emulator or phone has its own database.
Buyer requests use a default name, because there is no buyer login linked to each request yet.

## Author

**Tanjila Riyaj Naikawdi**
B.Tech in Data Science Engineering, D.Y. Patil School of Engineering and Management, Kolhapur

- Email: tanjilanaikawdi22@gmail.com
- LinkedIn: Tanjila Naikawdi
- GitHub: [github.com/Tanuuu557](https://github.com/Tanuuu557)
