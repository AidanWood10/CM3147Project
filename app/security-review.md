Data Privacy & Permissions

The application requires internet access to communicate with Firebase. It should declare the INTERNET permission in the Android manifest. This is a normal permission and does not require runtime user approval.

The application does not request access to the camera, microphone, contacts, location or external storage. This follows the principle of least privilege by limiting access to only the resources required for the game's functionality.

The application also uses an automatically generated Firebase anonymous account rather than requesting personal account information.

Storage & Transmission Security

The application communicates with Firebase using HTTPS, protecting network traffic through encryption in transit. Score data includes the player's name, score and timestamp.

The Firebase authentication token is held in memory within FirebaseRepository, rather than deliberately saved to permanent local storage, reducing exposure.

The application does not currently use a local Room database, so leaderboard information is retrieved directly from Firebase.



Compliance Assessment & Remediation

Currently fullfilled

   Using HTTPS for Firebase communication.

   Requesting minimal permissions.

   Avoiding unnecessary access to personal device information.

   Using anonymous Firebase authentication.


Possible improvements

I could validate player names and scores before uploading to prevent invalid or manipulated data.

I could provide a privacy policy screen explaining what data is collected, how it is used and how users can request its deletion.
