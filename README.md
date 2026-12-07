Ugly Pets

Author
Kyra David

Project Description
Ugly Pets is an Android application that allows users to create accounts, upload pictures of their pets, vote for their favorite pets, and view a leaderboard. The purpose of this application is to celebrate pets that are uniquely different.

Features
- User registration and login
- Password hashing and JWT authentication
- Pet feed with pictures, names, owners, and vote counts
- Photo uploads
- JPEG and PNG file validation
- Maximum photo size of 5 MB
- Pet voting and duplicate vote prevention
- Top 10 leaderboard
- User logout

Technologies Used
- Kotlin
- Android Studio
- Node.js
- Koa
- SQLite
- Volley
- Picasso
- bcrypt
- JSON Web Tokens (JWT)
- Git and GitHub

Running the Backend

1. Open Terminal.
2. Navigate to the server folder.
3. Run `npm install`.
4. Create a `.env` file containing a secure `JWT_SECRET`.
5. Run `npm start`.

The server runs on port 3000.

Running the Android Application

1. Open the android folder in Android Studio.
2. Start an Android emulator.
3. Make sure the backend server is running.
4. Run the application.
5. Create an account or sign in.

The Android emulator connects to the backend using `http://10.0.2.2:3000`.

API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | /api/auth/register | Register a user |
| POST | /api/auth/login | Sign in |
| GET | /api/pets | Display pets |
| POST | /api/pets | Upload a pet |
| PUT | /api/pets/:id/vote | Vote for a pet |
| GET | /api/leaderboard | Display the top 10 pets |

Security

Passwords are hashed using bcrypt. JWT authentication protects API routes. The application validates uploaded photo types and sizes and prevents duplicate votes.

Conclusion

This project helped me understand how to connect an Android application to a backend server and database. I also gained experience with authentication, API requests, photo uploads, debugging, and version control.

Sign-In Screen
<img width="786" height="1431" alt="Screenshot 2026-12-07 at 4 37 20 AM" src="https://github.com/user-attachments/assets/418ed76c-029e-4dd7-b874-56980f285adb" />
Pet Feed
<img width="974" height="1689" alt="Screenshot 2026-12-07 at 4 36 10 AM" src="https://github.com/user-attachments/assets/06adfaf4-3940-4c1b-b619-39b4afa7b008" />


Add a Pet
<img width="838" height="1283" alt="Screenshot 2026-12-07 at 4 36 38 AM" src="https://github.com/user-attachments/assets/b9a1b5aa-74e5-4e6e-be3f-754df6f2a903" />

Voting
<img width="770" height="1390" alt="Screenshot 2026-12-07 at 4 37 14 AM" src="https://github.com/user-attachments/assets/9990dd56-a7e4-4fc6-8f1b-0a1bcca332a5" />


Leaderboard
<img width="849" height="1387" alt="Screenshot 2026-12-07 at 4 36 54 AM" src="https://github.com/user-attachments/assets/51b9cab7-36bd-4cde-8c65-070e94c06a6b" />

