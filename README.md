LearnFirebase Notes App
This Android app allows you to add users, fetch users, and add notes for each user using Firestore for user data and Realtime Database for notes.
Features
Add User
Enter UID, Name, and Email.
Click Add User to store the user in Firestore.
Fetch User
Enter the UID of an existing user.
Click Fetch User to retrieve user details from Firestore.
After fetching, a Notes section appears for adding notes.
Add Notes
Enter a note and click Add Note.
Notes are saved in Realtime Database under the corresponding user UID.
Notes are displayed immediately in a list (newest first).
