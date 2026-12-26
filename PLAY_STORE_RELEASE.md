# Play Store release checklist

## Project status

- Public Play developer name: `VelurexStudio`.
- The app uses Room for its ledger database and does not include Supabase or Firebase dependencies.
- The app targets Android API 37, which is above the current Google Play minimum of API 36 for new apps and updates.
- Android cloud backup is disabled to keep the ledger local. Users should export or otherwise keep their own copy before uninstalling or changing devices.
- `play-store-assets/app-icon.png` is ready as a 512x512 Play listing icon.
- `play-store-assets/feature-graphic.png` is ready at 1024x500.
- The app includes an in-app privacy policy in Settings. The matching `privacy-policy.html` file must be published at a public HTTPS URL and that URL entered in Play Console.
- `versionCode` is `1`, appropriate for the first Play release. Increase it for every later update.

## Before submitting

1. Create an upload key in Android Studio's **Build > Generate Signed Bundle / APK** flow. Keep the keystore and passwords private and backed up safely; never commit them to Git.
2. Generate a signed Android App Bundle (AAB) for the `release` variant. The current Gradle release bundle is unsigned until an upload key is selected.
3. Publish `privacy-policy.html` on an active public HTTPS webpage. Add that URL to the app's Play Console privacy policy field. The policy text in the app and hosted page should stay in sync.
4. Complete the Data safety, Ads, Target audience, Content rating, and other App content forms truthfully in Play Console. The declarations must match the final app and all bundled SDK behavior.
5. Add at least two phone screenshots, the short and full descriptions, and a support contact. Test the signed AAB through Play's test track before production.
6. If using a new personal Play developer account, verify the account/device and complete the required closed test with 12 opted-in testers continuously for 14 days before requesting production access.

Google Play can still reject an app after review. Approval depends on the final signed bundle, store listing, account verification, declarations, and policy review.
