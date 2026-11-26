# TP6 — Chapitre 5 : Persistance locale

مشروع Kotlin + Jetpack Compose يطبّق المطلوب في وثيقة TP6: Preferences DataStore، DataStore typé JSON، Room، Repository، ViewModel وOffline First.

## 1) فتح المشروع
1. فكّ ضغط `TP6_PersistanceLocale.zip`.
2. من Android Studio اختار **Open** وافتح مجلد `TP6_PersistanceLocale` (المجلد الذي يحتوي `settings.gradle.kts`).
3. وافق على Gradle Sync. يلزم JDK 17 وAndroid SDK 36. إذا طلب Android Studio تثبيت SDK وافق.
4. شغّل التطبيق على Android Emulator.

## 2) تشغيل API التجريبية (لا يلزم Backend سابق)
المجلد `backend` يحتوي JSON Server وبيانات مرضى تجريبية. يلزم تثبيت Node.js على الكمبيوتر.

في Terminal داخل Android Studio أو PowerShell:
```powershell
cd chemin\vers\TP6_PersistanceLocale\backend
npm install
npm start
```
سيعمل API على `http://localhost:3000/patients`.

**مهم:** داخل Android Emulator يستعمل التطبيق `http://10.0.2.2:3000/` لأن هذا العنوان يشير إلى الكمبيوتر المضيف. لا تغيّره عند استعمال Emulator.

إذا تستعمل هاتف Android حقيقي عبر Wi-Fi، بدّل `10.0.2.2` في `data/remote/PatientApi.kt` بعنوان IPv4 متاع الكمبيوتر (مثلاً `192.168.1.10`) وافتح port 3000 في Firewall عند الحاجة.

## 3) تجربة التطبيق
1. شغّل API قبل التطبيق.
2. افتح التطبيق ثم **Patients** واضغط **Actualiser**. تتعبّى Room ببيانات المرضى.
3. ادخل **Paramètres**: بدّل tri NOM/AGE، فعّل thème sombre، وغيّر بيانات Profil soignant.
4. أوقف API أو فعّل وضع الطيران، أعد فتح التطبيق: تبقى قائمة المرضى في Room. يظهر شريط Hors ligne عند فشل المزامنة.
5. أعد تشغيل API واضغط Actualiser لاسترجاع البيانات.

## 4) اختبار API عبر Postman
- GET `http://localhost:3000/patients`
- POST `http://localhost:3000/patients` مع Body JSON:
```json
{ "id": "p006", "nom": "Khalfallah", "prenom": "Meriem", "age": 31 }
```
- DELETE `http://localhost:3000/patients/p006`
ثم اضغط Actualiser في التطبيق.

## 5) بنية المشروع
- `data/local/PreferencesDataStore.kt`: tri, thème, dernière synchro.
- `data/local/ProfilDataStore.kt`: profil JSON typé.
- `data/local/PatientDatabase.kt`: Entity, DAO, Room.
- `data/remote/PatientApi.kt`: Retrofit API.
- `data/repository/PatientRepository.kt`: Room هي مصدر القراءة الوحيد وAPI للمزامنة.
- `viewmodel/PatientsViewModel.kt`: combine, tri, حالة offline.
- `MainActivity.kt`: واجهتا Patients وParamètres.

## ملاحظة
الـ API هنا بديل تجريبي أنشأناه لأن مشروع الشابتر 3/4 والـ Backend غير متوفرين عندك. بنية TP6 ومفاهيمه الأساسية محفوظة، لكن أسماء موديل API والـ API المحلي تجريبية لتسمح بتشغيل المشروع من الصفر. JWT أو كلمات المرور لا تحفظ في DataStore عادي؛ يلزم تخزين مشفّر كما تنص الوثيقة.
