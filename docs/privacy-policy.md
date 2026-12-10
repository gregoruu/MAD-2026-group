# Movara Privacy Policy

**Effective date:** 10 December 2026

This Privacy Policy explains what information the Movara Android app stores, what
leaves your device, who receives it and how you can delete it. It applies to the
Movara app (`ee.movara.app`) and to its test version, Movara (Staging)
(`ee.movara.app.staging`).

Movara is a non-commercial student project. It is developed by Marten Tiisler,
Kristo Kontse, Gregor Uustalu, Sander Zirel and Anna Liisa Nurm ("we", "us").
See [Contact](#contact) for how to reach us.

## Summary

- Movara has **no user accounts**. We do not ask for your name, email address,
  phone number or password.
- Your movie lists and movie preferences are **stored only on your device**.
  We have no server that stores them, and we cannot see them.
- To show movie information, the app sends requests such as search text and
  movie IDs to **our proxy on Cloudflare**, which forwards them to
  **The Movie Database (TMDB)**. Movie posters are loaded **directly from TMDB**.
- If the app crashes, a **crash report** is sent to **Firebase Crashlytics**
  (Google). Firebase begins deleting crash reports and their associated
  identifiers after 90 days.
- Movara has **no analytics, no advertising and no tracking** across apps
  or websites. We do not sell your information.
- Uninstalling the app or clearing its storage **deletes everything** Movara
  stored on your device.

## Permissions

Movara requests only two Android permissions. Both are granted automatically
when the app is installed, and the app shows no permission prompts.

- **Internet access** (`INTERNET`): to load movie information and images and
  to send crash reports.
- **View network connections** (`ACCESS_NETWORK_STATE`): to show a message
  when you are offline.

Movara does not access your location, contacts, camera, microphone, photos,
files or other apps' data.

## Information stored on your device

Movara keeps the following information in the app's private storage on your
device. Other apps cannot read it. This information is not sent to us.

### Your movie lists

When you mark a movie as **Liked**, **Watch Later** or **Watched**, the app saves
the movie's TMDB ID, title, release year, poster reference, the list it belongs
to and the time you added it.

### Your movie preferences

If you complete the first-launch preference quiz, the app saves:

- up to five preferred genres;
- the favourite movies you selected (their TMDB IDs and titles);
- your optional minimum rating (6, 7 or 8);
- whether you completed or skipped the quiz.

### Saved movie information (offline copy)

The app keeps copies of movie information it has received from TMDB, so that
previously viewed screens can still work when you are offline. These copies
include search results. **The text you searched for is part of how a search
result is saved**, so your previous searches remain on your device until you
delete the app's data. Saved copies do not expire automatically.

### Image cache

Movie posters and backdrops are cached so that they load faster. The cache
holds up to 100 MiB. Older images are replaced when it is full, and Android
may also clear it when your device needs storage space.

### Backups and moving to a new device

Movara turns off Android cloud backup for its data. Your movie lists and
preferences are also excluded from device-to-device transfer. If you uninstall
the app or move to a new phone, your lists and preferences are not restored.

## Information that leaves your device

### Movie information: Cloudflare and TMDB

Movara gets movie information from [The Movie Database (TMDB)](https://www.themoviedb.org).
The app does not contact TMDB's data service directly. Requests go to our small
proxy, hosted on [Cloudflare Workers](https://workers.cloudflare.com), which adds
our TMDB access key and forwards the request to TMDB.

**What the requests contain:**

- the text you type into search;
- the IDs of movies whose details you open;
- genre IDs, minimum rating and similar filters used for browsing;
- page numbers and the current date, used for paging and to leave out
  unreleased movies.

Home recommendations are requested using the movies you Liked, the favourite
movies and genres you chose in the quiz and your minimum rating. These requests
can therefore **reveal parts of your movie taste**. The app never uploads your
complete lists or preferences.

**Cloudflare** receives each request together with technical connection
information, such as your IP address and the app's network request headers.
Our proxy code does not log or store requests. Cloudflare may process
connection information under its own
[privacy policy](https://www.cloudflare.com/privacypolicy/), for example to
operate and secure its network.

**TMDB** receives the request from our proxy, not from your device. The proxy
does not forward your IP address or device information to TMDB.

### Movie images: TMDB

Posters and backdrops are downloaded **directly** from TMDB's image service
(`image.tmdb.org`). TMDB and its delivery network therefore receive your IP
address, the requested image and standard request information from your device.
See the [TMDB privacy policy](https://www.themoviedb.org/privacy-policy).

### Crash reports: Firebase Crashlytics

Movara uses [Firebase Crashlytics](https://firebase.google.com/products/crashlytics),
a Google service, to find and fix crashes. It is active in Movara and
Movara (Staging). Collection is automatic. There is currently no setting in
the app to turn it off.

**When data is sent:**

- After the app crashes or stops responding, a crash report is sent the
  next time the app is opened with an internet connection.
- When you open the app, a small session record is sent. It is used to
  calculate how many sessions end without a crash.

**What is sent:**

- the error and the technical details of where in the code it happened
  (stack trace and error message);
- the app's state at the time, such as the app version;
- device information, such as the manufacturer, model, Android version
  and network connection type;
- the time the app was opened;
- random identifiers created for this installation of the app (a Crashlytics
  installation ID and a Firebase installation ID). They are not your name,
  phone number or advertising ID;
- your IP address, which is visible to Google when the report is sent.

**What is not sent:** your movie lists, your movie preferences, your search
text or any account details. We do not attach a user ID or custom logs to
crash reports.

**How long it is kept:** Firebase Crashlytics keeps crash reports and their
associated identifiers for **90 days**, after which it begins removing them
from live and backup systems.

Google processes this information on our behalf, as a data processor.
It may be processed on Google's servers outside the European Union, under
Google's data transfer safeguards. See
[Privacy and Security in Firebase](https://firebase.google.com/support/privacy)
and the [Google Privacy Policy](https://policies.google.com/privacy).

### Links to other websites

The About screen contains links to TMDB, license texts and this Privacy Policy.
These open in your web browser, and the visited website's own privacy policy
applies. This Privacy Policy is published on GitHub, so GitHub's
[privacy statement](https://docs.github.com/en/site-policy/privacy-policies/github-general-privacy-statement)
applies when you read it there.

## Analytics and advertising

Movara does **not** use analytics tools (such as Google Analytics for Firebase),
advertising networks or your advertising ID. It does not track you across other
apps or websites. Firebase Crashlytics is our only way of monitoring app quality,
as described above.

We do not sell, rent or share your information for advertising.

## How long information is kept

| Information | How long it is kept |
| --- | --- |
| Movie lists | Until you remove the movie from the list or delete the app's data |
| Movie preferences | Until you change them or delete the app's data |
| Saved movie information, including previous searches | Until you delete the app's data |
| Image cache | Until replaced by newer images, cleared by Android or deleted with the app's data |
| Crash reports and associated identifiers | Removal from live and backup systems begins after 90 days |
| Requests to Cloudflare and TMDB | Movara does not store them. Cloudflare and TMDB handle them under their own policies |

## How to delete your information

- **One movie:** open the movie and tap its selected **Liked**, **Saved**
  (Watch Later) or **Watched** button again. Watch Later movies can also be
  removed on the **My Movies** screen.
- **Your preferences:** on the **Home** screen, select **Your taste** and change
  your answers.
- **Everything on your device:** open Android **Settings → Apps → Movara →
  Storage & cache → Clear storage**, or uninstall the app. Menu names can differ
  slightly between device manufacturers. This also deletes your previous searches
  and cached images.

We keep no copy of your lists or preferences, so deleted information cannot be
recovered.

Crash reports do not contain your name or other account details, so we usually
cannot tell which reports came from your device. Firebase automatically begins
removing crash reports and their associated identifiers from live and backup
systems after 90 days.

## Legal basis

Where the EU General Data Protection Regulation (GDPR) applies, we rely on our
**legitimate interests** (GDPR Article 6(1)(f)):

- to provide the movie search, browsing and recommendation features you use,
  which requires sending requests to Cloudflare and TMDB;
- to keep the app stable by detecting and fixing crashes.

Your lists and preferences are processed only on your device to provide the
app's features.

## Your rights

Depending on where you live, you may have the right to access, correct or delete
your personal data, to restrict or object to its processing and to receive it in
a portable format. Because Movara has no accounts and stores your lists only on
your device, you can view, change and delete that information yourself in the app.
For anything else, [contact us](#contact).

If you are in the EU, you can also lodge a complaint with your local data
protection authority. In Estonia, this is the
[Estonian Data Protection Inspectorate (Andmekaitse Inspektsioon)](https://www.aki.ee/en).

## Security

All network traffic from the app uses encrypted HTTPS connections. Unencrypted
HTTP connections are blocked. Our TMDB access key is kept on the proxy server,
not inside the app. Your lists and preferences are stored in the app's private
storage, which Android protects from other apps. No method of storage or
transmission is completely secure, and a rooted or unlocked device can weaken
these protections.

## Children

Movara is a general-audience movie app and is not directed at children under 13.
It does not knowingly collect personal information from children and has no
accounts or sign-up.

## Test version

Movara (Staging) is a test version of the app. It handles information in the
same way as Movara, with one addition: for troubleshooting, it writes details of
its network requests and responses, including search text, to the device's
system log. This log stays on your device and is not sent to us, but someone
who connects the device to a computer with USB debugging turned on can read it.

## Changes to this policy

If Movara starts handling information differently, we will update this Privacy
Policy and its effective date. Earlier versions remain available in the
[project's GitHub history](https://github.com/gregoruu/MAD-2026-group/commits/main/docs/privacy-policy.md).

## Contact

For questions about this Privacy Policy or your information, contact the Movara team:

- **GitHub:** [open an issue](https://github.com/gregoruu/MAD-2026-group/issues)
  in the project repository. Issues are public, so do not include personal
  information there.
