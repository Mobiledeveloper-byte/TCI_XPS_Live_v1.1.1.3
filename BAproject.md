# BA Project: Pickup Reference No

Context from the work done on the pickup form in TCI XPS Live v1.1.1.3 (Android, Java).

## Status

- All the code below is written, but **it has not been compiled or run**. Builds were declined during the session, so it needs building and testing in Android Studio.
- The project folder is not a git repository, so these changes have no commit history.
- The later sections (push notifications, UPI QR payment, crash screen, Main Menu redesign) **were compiled and run** on test phones (Samsung SM-S938B and SM-M135FU).

## Building

- Build with **JDK 11**. With Android Studio's bundled JDK 21, `:app:kaptDebugKotlin` fails (`InvocationTargetException`), because Kotlin 1.4.32 / kapt don't support it.
- From the terminal:
  ```
  export JAVA_HOME=~/Library/Java/JavaVirtualMachines/corretto-11.0.32.1/Contents/Home
  sh ./gradlew :app:assembleDebug
  ```
  `gradlew` is not executable, so call it through `sh`.

## What was requested

1. Add a "Pickup Reference No" spinner above Customer code, without changing anything else.
2. Fill the spinner from the `GetPICKUP_REF` SOAP API.
3. When a reference is selected, call `GetPICKUP_REF_DETAIL` and put the response into existing fields. No new fields are to be created.
4. Once a value has been filled in, the user can't change it.

## Later additions (still not compiled or run)

5. The spinner looks like the Customer code field: outlined, rounded box, 56dp high, with its own dropdown arrow.
6. When `GetPICKUP_REF` returns at least one reference, a popup says: "You have Pickup Reference No. Please book the DWB against that Pickup Reference No." It shows once per visit, with an OK button only.
7. Selecting a reference sets Basis to PAID and locks it. PAID is re-applied after the customer lookup rebuilds the Basis list (`showSundryFlag`). If PAID isn't in the list, Basis is left alone.
8. Values filled from the reference are highlighted: light green box for text fields, green tint for the division, goods and Basis dropdowns. Fields the API left empty are not highlighted.
9. Crash fix in `BA_Login.java`, not related to pickup: `name_user.length < 2` became `< 4`, and `name_user[4]` is read only when the length is above 4. The app was crashing at login with `ArrayIndexOutOfBoundsException: length=4; index=4`.

10. Freight OK button skipped for a pickup reference: `btn_pickup_frt_ok` stays hidden, so the pickup charges screen doesn't open, and Total Freight (`totfrt`) is filled from `FREIGHT_PAID`.
11. The selected Pickup Reference No is sent on submit as the SOAP parameter `DWB_Ref_No` in `AsyncTaskPickupStickerDKT_Submit`.

## Delivery screen: TCI Express barcode card (still not compiled or run)

12. A barcode card was added to the delivery screen (`delevery_data_layout.xml`), just above the POD Image section.

- **Position:** the card (`ll_tciexpress_barcode`) sits below `xps_rahul_501`. The POD Image section (`rahul_img_xps`) now sits below the card instead of below `xps_rahul_501`, so everything after it moves down.
- **Look:** a white `androidx.cardview.widget.CardView` with 14dp corners and 6dp elevation, containing from top to bottom:
  - the TCI Express logo (`iv_tciexpress_logo`, `@drawable/tci_express_logo_main`, 44dp high) on white, because the blue and red logo would be hard to see on blue;
  - a blue gradient strip (`#0D47A1` to `#1E88E5`) with "Scan the barcode below" in bold white;
  - the barcode (`iv_tciexpress_barcode`, `@drawable/tciexpress_barcode`, 180dp square) in a white box with a dashed `#1E88E5` border;
  - a light blue pill (`#E3F2FD`, text `#0D47A1`) saying "Hold steady while scanning".
- No Java code was changed. The card shows on every delivery, and the barcode is a fixed image.
- `ll_CNEE_DATA` is also placed below `xps_rahul_501`, so if it is ever made visible it will overlap the card. This was already true of the POD Image section before the change.

## Files changed

| File | Change |
|---|---|
| `app/src/main/res/layout/pickup_proposed_activity.xml` | Added `spinner_pickup_reference_no` in Card 1, between `cb_godown_bkg` and `pickup_linear_l1000`; now uses `bg_pickup_ref_spinner` |
| `app/src/main/res/drawable/bg_pickup_ref_spinner.xml`, `ic_pickup_ref_spinner_arrow.xml` | New: outlined box and arrow for the spinner |
| `app/src/main/res/layout/dialog_pickup_ref_info.xml` | New: popup layout |
| `app/src/main/res/drawable/bg_pickup_ref_dialog.xml`, `bg_pickup_ref_dialog_icon.xml` | New: popup card and icon backgrounds |
| `app/src/main/java/com/tciexp/ba/user/login/BA_Login.java` | Length checks on the login string (crash fix) |
| `app/src/main/res/values/strings.xml` | Added `pickup_hint_reference_no` ("Pickup Reference No") |
| `app/src/main/java/com/tciexp/ba/commons/MethodsConstants.java` | Added `METHOD_GET_PICKUP_REF` and `METHOD_GET_PICKUP_REF_DETAIL` |
| `app/src/main/java/com/tciexp/ba/user/ba/pickup/pickup_proposed/PickupProposedActivity.java` | All the spinner, API, binding and locking logic; passes `getSelectedPickupRefNo()` to the submit task |
| `app/src/main/java/com/tciexp/ba/user/ba/pickup/pickup_proposed/async/AsyncTaskPickupStickerDKT_Submit.java` | New `dwbRefNo` constructor parameter, sent as `DWB_Ref_No` |
| `app/src/main/java/com/tciexp/ba/activity/PickupTest.java` | Passes `""` for the new `dwbRefNo` parameter (no reference spinner on that screen) |
| `app/src/main/res/layout/delevery_data_layout.xml` | Added the TCI Express barcode card above the POD Image section; `rahul_img_xps` now sits below it |
| `app/src/main/res/drawable/bg_barcode_header.xml`, `bg_barcode_frame.xml`, `bg_barcode_pill.xml` | New: blue gradient strip, dashed barcode frame and light blue pill for the barcode card |

`PickupRoomActivity.java` uses the same layout but was not changed, so the spinner appears there too, showing only its placeholder and doing nothing.

## APIs

Namespace: `http://tempuri.org/`. Both are called with `CRMSoapCall.SoapCallingSTR`, using `Util.TestURL(context)` and `Util.NameSpace()`.

`branch_code` comes from `Util.PREFS_SESSION_BRANCH_CODE` and `BACode` from `Util.PREFS_SESSION_BA_CODE`.

### GetPICKUP_REF

- Request: `branch_code`, `BACode`
- Response:

```json
[{"PICKUP_REFNO":"TCIEXP8000072"},{"PICKUP_REFNO":"TCIEXP8000225"},{"PICKUP_REFNO":"TCIEXP8000226"},{"PICKUP_REFNO":"TCIEXP8000227"}]
```

### GetPICKUP_REF_DETAIL

- Request: `branch_code`, `BACode`, `PickupRefNo`
- Response:

```json
[{"PICKUP_REFNO":"TCIEXP8000072","CNOR_NAME":"Shweta Singh","CNOR_ADDRESS":"Varanasi","CNOR_PHONE":"9310081254","CNOR_PINCODE":"122001","CNEE_NAME":"Sohan","CNEE_ADDRESS":"gurgaon","CNEE_PHONE":"9748858885","CNEE_PINCODE":"122006","DIV_CODE":"SURFACE","WEIGHT":"2","FREIGHT_PAID":"625.52","GOODS_TYPE":"","CUST_CODE":"2433585","REMARKS":"WEBSITE","REQUESTED_BY":"ONLINEBKG","PRE_DATE_TIME":"10-10-2026 00:00:00","PRE_TIMESLOT":"10-12pm","BA_CODE_SRM":"103","PINCODE":"122001","BRANCH_CODE":"XGGN","BKG_BA_CODE":"103"}]
```

## How it works in `PickupProposedActivity`

- **Loading the list:** `GetPickupReferenceNo` runs in `onCreate` and adds each `PICKUP_REFNO` after the placeholder. If the call fails, only the placeholder shows.
- **Selecting a reference:** the spinner listener ignores position 0 (the placeholder) and otherwise runs `GetPickupReferenceDetail`, which shows a progress dialog.
- **Filling the form:** `bindPickupReferenceDetail` sets the customer code, clicks the OK button through `okcust.performClick()` to open the rest of the form, then fills the other fields.
- **Helpers:** `setPickupRefValue`, `selectSpinnerItem` and `unlockPickupRefFields`.
- **New helpers:** `showPickupRefInfoDialog` (popup), `highlightPickupRef` (colour), `applyPickupRefBasisPaid` (PAID-only), with the flag `pickupRefBasisPaidOnly`. `unlockPickupRefFields` clears the flag, the highlights and re-enables Basis.

## Freight OK button and Total Freight

- `applyPickupRefTotalFreight()` hides `btnFrtOk`, copies `freight` into `totfrt` and leaves `totfrt` not editable. It does nothing if the reference has no freight or no reference is active (`pickupRefBasisPaidOnly` is false).
- It runs at the end of `bindPickupReferenceDetail` and in the basis listener's PAID branch, right after `showFrtChargesAndPickupPreview()`. The second call matters because the listener fires after PAID is selected, and after the customer lookup rebuilds the Basis list, and would otherwise bring the button back and clear Total Freight.
- Side effect on submit: the app treats a visible `btnFrtOk` as "charges entered and preview viewed". With it hidden, submit doesn't force the preview and sends the charge breakdown fields as empty, as for TBB/BOD.

## Sending the reference on submit

- `AsyncTaskPickupStickerDKT_Submit` (method `METHOD_Docket_Entry_Submit_CFT_With_Vehicle`) takes a new `String dwbRefNo` argument, placed after `pickupVehicleNoType` and before the `delegate` callback.
- It is sent as a string property `DWB_Ref_No`, after `Vehicle_No`. A null value is sent as `""`.
- `PickupProposedActivity` passes `getSelectedPickupRefNo()`, which returns the selected spinner item, or `""` when the placeholder is selected.
- `PickupTest` passes `""`.
- The value is read from the spinner when submit is tapped. If the user picks a reference and then changes the customer, the spinner still shows that reference, so it is still sent.

## Field mapping

| API value | View | Field | Note |
|---|---|---|---|
| `CUST_CODE` | `custcode` | Customer code | Triggers the OK button |
| `CNOR_PHONE` | `mCnor` | Consignor mobile | Also kept by `onCustCodeValid` through `pickupRefCnorPhone` |
| `CNEE_NAME` | `cneeName` | Consignee name | |
| `CNEE_ADDRESS` | `Cnee_Address` | Consignee address | |
| `CNEE_PHONE` | `cnee_mobile` | Consignee mobile | |
| `CNEE_PINCODE` | `pincode` | Pincode | Runs `PinCode`, which fills the delivery station |
| `DIV_CODE` | `mDivCode` | Division spinner | Selected when the API value starts with the item name, e.g. `SURFACE` picks `SUR` |
| `WEIGHT` | `actwt` | Actual weight | Whole numbers only; the focus listener's `Integer.parseInt` would crash on a decimal |
| `FREIGHT_PAID` | `freight` | Freight | |
| `GOODS_TYPE` | `spinGoods` | Goods code spinner | Left unchanged if empty |

These values have no matching field and are not shown: `CNOR_NAME`, `CNOR_ADDRESS`, `CNOR_PINCODE`, `REMARKS`, `REQUESTED_BY`, `PRE_DATE_TIME`, `PRE_TIMESLOT`, `BA_CODE_SRM`, `PINCODE`, `BRANCH_CODE`, `BKG_BA_CODE`.

## Locking rules

- A field is locked when the API gives it a usable value. It stays editable if the value is empty or unusable, such as a decimal weight or a division with no match.
- The Pickup Reference No spinner stays changeable. Picking another reference replaces the values and locks them again.

Changes made so that locking doesn't block the form:

- **Label button:** it normally turns on when freight loses focus, so it now turns on when freight is filled, except for MBG bookings.
- **Rejected pincode:** a text watcher unlocks `pincode` when the check clears it.
- **GTA not allowed:** the division listener unlocks `mDivCode` before resetting it to "Select Division".
- **Customer reset:** `resetOnCustChange` calls `unlockPickupRefFields`.

## Open items and things to test

- [ ] Build the app and test the whole flow.
- [ ] Confirm that `FREIGHT_PAID` belongs in the Freight field, and that the freight calculation accepts a decimal like `625.52` in a number-only field.
- [ ] Confirm the division names match the API values.
- [ ] Test a non-serviceable pincode. Not every failure path in `PinCode` was read, and the field only unlocks if the value is cleared.
- [ ] Check bad locked data: the "Freight can't be 0" and GTA customer alerts only run on focus loss, so they don't run on locked values.
- [ ] Check the customer lookup when the customer isn't saved on the device. It runs asynchronously, and only the consignor mobile is protected from being overwritten.
- [ ] Check that PAID stays selected and locked after the customer lookup, for a saved customer and one not saved on the device.
- [ ] Check the green highlights are still there after the lookup; a form reset clears them.
- [ ] Check that selecting PAID this way triggers the same follow-up as choosing it by hand (basis listener, freight, label button).
- [ ] Check the `BA_Login` fix on the device, and whether a 4-field login string is valid for "B" users or a server problem.
- [x] Send the selected reference number on submit: `AsyncTaskPickupStickerDKT_Submit` has a new `dwbRefNo` constructor parameter (after `pickupVehicleNoType`) and sends it as the SOAP parameter `DWB_Ref_No`. `PickupProposedActivity` passes `getSelectedPickupRefNo()` ("" when the placeholder is selected); `PickupTest` passes "". Not compiled yet.
- [ ] Check that the server accepts a PAID booking with empty charge breakdown fields and no preview step (see "Freight OK button and Total Freight").
- [ ] Confirm the server's submit method accepts `DWB_Ref_No`; if not, the submit may fail with a SOAP error.
- [ ] Decide whether a customer change should reset the Pickup Reference No spinner to the placeholder (so a stale reference isn't sent). If so, reset it in `unlockPickupRefFields`.
- [ ] A "Total freight cannot be less than or equal to freight" check was requested to be bypassed, but it isn't in the app code (searched `PickupProposedActivity`, `PickupChargesActivity`, `strings.xml`). It is probably server-side. Need the exact message and the screen where it appears.
- [ ] Check the barcode card on the delivery screen on a few screen sizes, and that the logo and barcode look sharp.
- [ ] Decide whether the barcode card should show on every delivery or only in some cases (it is always visible now).

---

## Push notifications (Firebase Cloud Messaging)

### Setup (already in place)

- `app/google-services.json`: Firebase project `customerapp-b87a4`, package `com.tciexp.ba`.
- Plugins `com.google.gms.google-services` and `com.google.firebase.crashlytics`; dependencies `firebase-crashlytics:18.2.8` and `firebase-messaging:23.0.0`.
- `fcm/MyFirebaseMessagingService` is registered in the manifest. It saves the token (`fcm_prefs` → `fcm_token`) and re-registers it in `onNewToken`.
- `App.initFcm()` creates the notification channel, fetches the token and subscribes to the topic `all_ba`.

### Register Device Token API

- `POST https://agentcalling.tciexpress.in/api/Notification/RegisterDeviceToken`
- Request: `{"mobileNo": "9958115713", "deviceToken": "<FCM token>", "deviceType": "ANDROID"}`
- Expected response: `{"success": true, "message": "Device token registered successfully.", "mobileNo": "...", "action": "INSERTED"}`
- Called from `fcm/DeviceTokenRegistrar`:
  - on login (`BA_Login.userGrantedPermissions`, user types BA / V / C);
  - when Firebase issues a new token (`onNewToken`, if a user is logged in);
  - when the Main Menu opens and the device isn't registered yet;
  - when Retry is tapped in the push status popup.
- The mobile number is trimmed to its last 10 digits. Logcat tag: `FCM_REGISTER`.
- **Server problem (01.12.2026):** every call returns `500 ORA-12154: Cannot connect to database. Cannot find alias Test in DataSources`. The request is correct; the API's connection string points to a data source alias `Test` that doesn't exist on the live server. The backend team needs to fix it.

### Registration status and Main Menu badge

- Every step saves its result in SharedPreferences `fcm_register_status` (keys `status`, `mobile`, `token`, `time`, `message`). `status` is `PENDING`, `REGISTERED` or `FAILED`.
- `MainMenu_VBA` listens for changes to that file (`OnSharedPreferenceChangeListener`, registered in `onResume`, removed in `onPause`). There is **no loop or timer**: the API is only called on the four triggers above, and the badge redraws when the saved status changes.
- `DeviceTokenRegistrar.getStatus()` reports FAILED if the saved registration was for a different mobile or an older token.
- Badge on the bell (bottom-left, `txt_push_status`): green gradient + ✓ = registered, blue gradient + spinning sync = registering, red gradient + alert = not registered.
- Tapping it opens `dialog_push_status.xml`: status icon, title, Mobile / Last attempt / Device token rows, the server message (Oracle help links removed), and Close / Retry buttons. It refreshes live while open.

## UPI QR payment on delivery (`Delivery_Data_View_DWS`)

### Flow

1. The user selects **UPI** on a COD docket with **DLY = Y**. Every UPI selection gets a fresh transaction id.
2. `UpiQrInfoApi` calls **UPI-QR-INFO** once. While it waits, the status pill shows "Generating UPI QR… Ns" counting up each second; on failure it shows the reason with "Tap here to try again". The read timeout is 45 s, because the server takes 15–20 s.
3. `UpiQrHelper.buildUpiUrl` builds the QR with `tr = tranId`; `invoiceNo` and `tn` ("COD <docket>") keep the docket number.
4. `UpiPaymentPoller` checks **UPI-PAYMENT-STATUS** 15 seconds after the QR appears, then every 15 seconds, with `transactionNo = tranId`, until it gets SUCCESS.
5. A **Refresh Payment Status** button under the QR checks straight away (`UpiPaymentPoller.refreshNow()`); automatic checks carry on 15 s after the tap. It shows while the QR is up and hides once paid or when the QR is hidden.
6. Editing the amount or redrawing the screen reuses the same tranId. A different docket gets a new one.
7. **DLY = N hides the QR** and stops the status checks. Switching back to Y shows it again (same tranId) if COD and UPI still apply. `refreshUpiQr()` is called from the DLY radio listener.

### UPI-QR-INFO

- `POST https://customerportal.tciexpress.in/api/v1/UPISTATUS/UPI-QR-INFO`
- Request: `{"docketNo": "410002346331", "amount": 1}`
  - `branchCode` is no longer sent (the line is commented out in `UpiQrInfoApi`); the response still returns the branch. The app still requires a logged-in branch (`Util.PREFS_SESSION_BRANCH_CODE`) before calling.
  - `amount` is needed in practice: without it the API returns `success: true`, "Amount must be greater than zero" and an empty `tranId`.
- Response: `{"success": true, "message": "UPI QR information inserted successfully", "data": [{"tranId": "4159279", "branchCode": "XHMG", "billNo": "410001692564"}]}`
- Logcat tag: `UPI_QR_INFO`. Responses took 16–18 seconds in testing.

### UPI-PAYMENT-STATUS

- `POST https://customerportal.tciexpress.in/api/v1/UPISTATUS/UPI-PAYMENT-STATUS` (it was a `localhost:8085` placeholder before)
- **Parameters changed on 02.12.2026.** Request now: `{"transactionNo": "4163255", "docketNo": "410002346331", "amount": 1}`. `transactionNo` is the tranId from UPI-QR-INFO (the QR's `tr`). `refNo` / `refDate` are no longer sent. `docketNo` is required (400 "The DocketNo field is required" without it).
- Success check: `success: true` and a `data` row with `status` SUCCESS. If the row has an id (`transactionNo`, `refNo` or `tranId`, first non-empty), it must equal our `transactionNo`; a row with no id is accepted on status alone. Adjust once the real success response is known.
- "No record" now comes back as `404 {"success": false, "message": "NO RECORD FOUND: Payment details not matched", "data": []}`; the app treats it as still pending. Logcat tag: `UpiPaymentPoller` (`check ->` request, `check <-` response).

### QR values (example from the test on 01.12.2026)

```
upi://pay?ver=01&mode=15&orgId=&tid=&tr=4159279&tn=COD%20410001692564&pa=tciexp@hdfcbank
&pn=TCI%20EXPRESS%20LIMITED&mc=4011&am=1.00&cu=INR&mid=HDFC000018641963&msid=&mtid=
&gstBrkUp=CGST:9%7CSGST:9%7CIGST:0&qrMedium=06&invoiceNo=410001692564
&InvoiceDate=2026-12-01T18:13:27%2B05:30&InvoiceName=9900258
&QRexpire=2026-12-02T18:13:27%2B05:30&pinCode=122001&tier=&gstIn=24AAAFO4523G1ZO
```

### Test results

- QR creation works: tranId `4159279` was returned and used as `tr`.
- **Payment not confirmed:** after a ₹1 payment, the status API returned `500 ORA-50048` for refNo `4159279` and for the docket number, with the full date-time and with the date only. The bank notification doesn't seem to reach the server, or is stored under another reference. Earlier test with `tr` = docket `410001692564` (11:20) gave the same result.
- **02.12.2026, new parameters:** docket `410002346331`, ₹1. Three tranIds were created as the screen was reopened: `4162665` (11:52:20), `4162947` (12:05:51), `4163255` (12:22:10). Every status check, from the app and directly with curl, returned `404 NO RECORD FOUND` for all three. Changing `amount` to `1`, `1.00` or `"1.00"` made no difference, and the sample `{"transactionNo":"1770","docketNo":"037590582","amount":1500}` also returns 404, so no success response has been seen yet.

### ₹1 test switch

- **Removed** (02.12.2026). The `UPI_TEST_ONE_RUPEE` flag and its override are deleted, so the QR and both APIs use the real COD amount. To test with ₹1 again, set `amount = "1.00"` right after `UpiQrHelper.normalizeAmount(...)` in `refreshUpiQr()`, and remove it before release.

### QR card design

- `upi_qr_layout` is a white rounded card (`bg_upi_card`, 3dp elevation): "PAY VIA UPI" header with a "COD" tag, the amount large (`₹ <amount>`, 28sp), the QR (236dp) in a blue rounded frame (`bg_upi_qr_frame`), the hint "Ask the customer to scan with any UPI app" (`tv_upi_hint`, hidden with the QR), the status pill and the Refresh button (`btn_upi_refresh`, `bg_dialog_btn_primary`).
- `setUpiStatus(text, colour)` sets the status text and a pill tinted ~12% of the same colour: blue generating / checking, orange waiting, green received, red error.

## Delivery screen redesign (`delevery_data_layout.xml`)

Visual only: same views, ids and order (checked by diffing the id list), no Java changes. Shared drawables such as `ba_custome_layout` are untouched, so other screens are unchanged.

- Blue gradient title bar (`bg_dly_header`, 48dp, white text); light grey screen (`#F2F5F9`) with the form on a white rounded card (`bg_dly_form_card`).
- Inputs: rounded white boxes (`bg_dly_field`), min height 44dp, text 16sp. Read-only values (total packets, weight, CNEE mobile, basis, total freight) use a filled grey-blue box (`bg_dly_readonly`).
- Dropdowns: rounded box with a blue chevron (`bg_dly_spinner`, `ic_dly_chevron_down`) instead of the `aaaa` image.
- Labels: `#34495E`, centred vertically against their boxes. Radio buttons and checkboxes tinted `#0B63A5`.
- OK / Resend OTP / Verify use `bg_dialog_btn_primary`. Submit is solid orange (`bg_dly_btn_submit`), Cancel is orange outline (`bg_dly_btn_cancel`), both 46dp.
- POD image, ID proof image and COD image sections sit in light panels (`bg_dly_section`).
- The validation highlight (`shapechange`, red border) still works but has 5dp corners.
- Not yet checked on a phone.

## Crash screen

- `commons/CrashHandler` catches any uncaught crash, saves a report to `files/last_crash_report.txt`, records it in Crashlytics (non-fatal) and logs it under `APP_CRASH`.
- `commons/CrashActivity` runs in its own process (`:crash`) and shows the error, the first line in app code, and the full stack trace, with Copy, Share and Restart app. If it can't open at crash time, it opens on the next app start. `App.onCreate` skips DB / printer / FCM setup in the `:crash` process.
- It applies to every build, including release. It could be limited to debug builds if needed.

## Main Menu redesign (`MainMenu_VBA`)

- TCI Express brand colours taken from the logo: blue `#0B63A5` (dark `#06386B`) and red `#DE3344`.
- The old white action bar is hidden. New layout from top to bottom:
  - white app bar with the TCI Express logo, the clock (start / end day) and the bell with message count and push badge;
  - a red-into-blue brand line;
  - a user card: blue gradient with red "express" stripes, avatar initials, greeting, name, role pill (e.g. TESTER) and Branch / BA code / Today columns. Name and role are split from `baname` ("XRAJ / BA02315 / SUNIL KU - TESTER");
  - "Services": a 2-column grid (`GridView`, same id `rs_listViewid_011`). `MainMenuAdapter` picks a Material icon by keyword, shows titles in Title Case (keeping BA, UPI, QR, DLY…), and alternates blue / red in a checkerboard. Items are still the original strings, so the click handling is unchanged;
  - footer shortcuts restyled from code with their own colours: Dwb Tracking blue, Brn Locator red, MSR Enquiry orange, Customer Reference green, Change Password purple. The shared footer layouts are not edited, so other screens look the same.
- A crash was introduced and fixed on the way: `?attr/selectableItemBackground` doesn't exist in this screen's Holo theme; use `?android:attr/...`.

## Files changed (this session)

| File | Change |
|---|---|
| `fcm/DeviceTokenRegistrar.java` | Saves registration status; `getStatus()`; status constants |
| `user/ba/delivery/UpiQrInfoApi.java` | New: UPI-QR-INFO call |
| `user/ba/delivery/UpiQrHelper.java` | `buildUpiUrl` takes `tranId`; `tr` = tranId |
| `user/ba/delivery/UpiPaymentPoller.java` | Live status URL; new parameters `transactionNo` / `docketNo` / `amount`; 15 s interval; `refreshNow()` |
| `user/ba/delivery/UpiQrInfoApi.java` | Read timeout 45 s |
| `user/ba/delivery/Delivery_Data_View_DWS.java` | tranId request / reuse / reset; loading and error states; poller uses tranId and docket; Refresh button; generating counter; `setUpiStatus`; QR hidden for DLY = N; ₹1 switch removed |
| `res/layout/delevery_data_layout.xml` | UPI QR card; whole-screen restyle |
| `res/drawable/bg_upi_card.xml`, `bg_upi_qr_frame.xml`, `bg_dly_*.xml` (8), `ic_dly_chevron_down.xml` | New backgrounds and icon for the delivery screen |
| `commons/CrashHandler.java`, `commons/CrashActivity.java` | New: crash screen |
| `commons/App.java` | Installs the crash handler; skips setup in the `:crash` process |
| `AndroidManifest.xml` | Registers `CrashActivity` (`:crash` process) |
| `tcixps/delevery/MainMenu_VBA.java` | Grid, user card, footer styling, push badge and popup, hidden action bar |
| `tcixps/delevery/MainMenuAdapter.java` | New: grid tiles with icons and Title Case |
| `res/layout/mainmenu.xml`, `main_menu_row.xml`, `dialog_push_status.xml` | Main Menu, tile and popup layouts |
| `res/drawable/ic_mm_*.xml` (23), `ic_header_clock.xml`, `ic_menu_chevron.xml`, `ic_push_ok.xml`, `ic_push_alert.xml` | New icons |
| `res/drawable/bg_main_menu_*.xml`, `bg_hero_*.xml`, `bg_appbar_icon_circle.xml`, `bg_brand_line.xml`, `bg_section_accent.xml`, `bg_header_icon_circle.xml`, `bg_dialog_*.xml` | New backgrounds |

## Open items (this session)

- [ ] **Backend:** fix `RegisterDeviceToken` (`ORA-12154`, data source alias `Test`).
- [ ] **Backend:** UPI payments for docket `410002346331` (02.12.2026, ₹1, tranIds `4162665`, `4162947`, `4163255`) not found by UPI-PAYMENT-STATUS (404 NO RECORD FOUND). Check the HDFC notification and how `transactionNo` is matched. Share the payment's UTR. Earlier: `tr=4159279` (01.12.2026) not found either.
- [ ] **Backend:** share a real success response of the new UPI-PAYMENT-STATUS, so the app's success check can be made exact.
- [ ] **Backend:** UPI-QR-INFO is slow (16–18 s); UPI-QR-INFO should return `success: false` when it doesn't create a record.
- [ ] Decide whether reselecting UPI should reuse the docket's existing tranId instead of creating a new one (faster, and avoids paying on an old QR that is no longer checked).
- [ ] QR `pinCode` is fixed at `122001` (Gurgaon) while `gstIn` starts with `24` (Gujarat); confirm both with HDFC / backend.
- [ ] Check the redesigned delivery screen on a phone (long labels wrapping, field heights).
- [ ] Confirm `branchCode` for UPI-QR-INFO should be the logged-in branch, not the docket's delivery branch.
- [ ] Test the green "registered" badge and popup once the token API works.
- [ ] Check why `ReportMenu` closed by itself about 3 seconds after opening from the new grid (possibly a Back press on the phone).
- [ ] Decide whether the crash screen should be debug-only.
- [ ] e-Sticker crash: capture the message from the crash screen. Possible cause to check: `GetStickerFromDbAsync` puts the whole docket list in an Intent (`TransactionTooLargeException`).
- [ ] Optionally carry the new TCI look to other screens (Login first).
