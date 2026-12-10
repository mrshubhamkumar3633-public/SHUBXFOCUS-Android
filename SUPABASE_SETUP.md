# Supabase और Login Setup Guide (मोबाइल से)

सब कुछ Mobile Browser में हो जाएगा। ज़रूरत हो तो Browser में "Desktop site" चालू करें।

## 1. Supabase Project बनाएँ
1. supabase.com पर Free Account बनाएँ -> **New project**।
2. Name: `shubxfocus`, एक मजबूत Database Password (कहीं सुरक्षित लिख लें), Region: अपने सबसे पास का (जैसे Mumbai)।
3. Project बनने तक 1-2 मिनट रुकें।

## 2. Database Schema चलाएँ
1. बाएँ Menu में **SQL Editor -> New query**।
2. `supabase/schema.sql` की पूरी Text Copy करके Paste करें -> **Run**।
3. "Success" आना चाहिए। **Table Editor** में 12 Tables दिखेंगी और हर पर RLS चालू होगा।
4. इसे दोबारा चलाने पर "already exists" Error आएगा। यह सामान्य है, पहली बार ही चलाना है।

## 3. Email Login
**Authentication -> Providers -> Email** पहले से चालू है।
- **Confirm email** चालू रखें (सुरक्षित)। Signup के बाद यूजर को ईमेल का लिंक खोलना होगा।
- Free Plan में Supabase का Built-in Email Service धीमा और सीमित है (कुछ ईमेल प्रति घंटा)। ज़्यादा यूजर होने पर अपना SMTP जोड़ना होगा।

## 4. Keys निकालें
**Project Settings -> API**:
- **Project URL** -> `SUPABASE_URL`
- **anon public key** -> `SUPABASE_ANON_KEY`

**`service_role` key ऐप में या GitHub पर कभी न डालें।** anon key सार्वजनिक होने के लिए बनी है, और डेटा की सुरक्षा RLS करती है।

## 5. Google Login (वैकल्पिक, पहले Email से जाँच लें)
1. console.cloud.google.com -> नया Project।
2. **OAuth consent screen** -> External -> App name भरें -> अपना ईमेल **Test users** में जोड़ें।
3. **Credentials -> Create credentials -> OAuth client ID**:
   - **Web application**: बनाएँ। इसका **Client ID** और **Client secret** नोट करें।
   - **Android**: Package name `com.shubxfocus.app.debug`, SHA-1:
     `1E:0A:B4:C4:5A:4D:7C:DA:33:8C:61:92:E8:03:15:B2:A6:42:C6:8F`
     (यह इस Project की Debug Key का Fingerprint है।)
4. Supabase -> **Authentication -> Providers -> Google**: Enable करें, Web Client ID और Secret डालें, और **Authorized Client IDs** में वही Web Client ID डालें। **Skip nonce check बंद रखें**।
5. ऐप में `GOOGLE_WEB_CLIENT_ID` = वही **Web** Client ID (Android वाला नहीं)।

## 6. GitHub में Secrets जोड़ें
Repository -> **Settings -> Secrets and variables -> Actions -> New repository secret**:
`SUPABASE_URL`, `SUPABASE_ANON_KEY`, `GOOGLE_WEB_CLIENT_ID`।
फिर **Actions -> Android Build -> Run workflow**। Secrets खाली हों तो Build फिर भी बनेगा, पर Login बंद रहेगा और ऐप साफ संदेश दिखाएगा।

## 7. जाँच (आप फोन पर करें)
- [ ] Email से Account बनाया -> Confirmation ईमेल आया -> लिंक खोला -> Sign in हुआ।
- [ ] ऐप बंद करके खोला -> अब भी Signed in है।
- [ ] Profile -> Sign out -> Login Screen आई।
- [ ] गलत पासवर्ड पर साफ Error दिखा।
- [ ] "Forgot password" पर Reset ईमेल आया।
- [ ] Guest Mode से ऐप खुला, Profile में Guest लिखा आया।
- [ ] Supabase -> Table Editor में `profiles`, `entitlements` (7 दिन का Trial) और `user_settings` की Row बनी।
- [ ] Google से Login हुआ (अगर Setup किया)।

## सीमाएँ (ईमानदारी से)
- **Phone/OTP Login:** इसके लिए SMS Provider (जैसे Twilio) चाहिए, जो Paid है। इसलिए अभी शामिल नहीं।
- **Session Storage:** Login Session अभी Supabase Library के डिफ़ॉल्ट Storage में रहता है। Encrypted Storage Security Module (7) में आएगा।
- **Account Delete:** इसके लिए Server Function चाहिए। यह Privacy वाले Module में बनेगा।
- **Guest Mode:** कोई Account नहीं, इसलिए कोई Trial या Cloud Backup नहीं।
