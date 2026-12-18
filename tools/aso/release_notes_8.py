#!/usr/bin/env python3
"""Writes fastlane/metadata/android/<locale>/changelogs/8.txt (2.3.0, versionCode 8) for every shipped locale folder.
Machine translation, not native-reviewed. The 8 India-language folders have no app UI yet, so they quote the English button label.
Run from the repo root: python -I tools/aso/release_notes_8.py"""
import os, sys
LBL = "Fill amount and date from photo"
N = {
 "en-US": f"New: tap \u201c{LBL}\u201d when you add a bill. It reads the photo on your phone, nothing is uploaded, and you check it before saving.",
 "hi-IN": "नया: बिल जोड़ते समय «फ़ोटो से रकम और तारीख भरें» दबाएं। फ़ोटो आपके फ़ोन पर ही पढ़ी जाती है, कुछ अपलोड नहीं होता, और सेव करने से पहले आप जाँच लेते हैं।",
 "es-419": "Novedad: toca «Rellenar importe y fecha desde la foto» al añadir una factura. Lee la foto en tu teléfono, no se sube nada y tú la revisas antes de guardar.",
 "pt-BR": "Novidade: toque em «Preencher valor e data pela foto» ao adicionar uma nota. A leitura é feita no seu celular, nada é enviado e você confere antes de salvar.",
 "id": "Baru: ketuk «Isi jumlah dan tanggal dari foto» saat menambah nota. Foto dibaca di ponsel Anda, tidak ada yang diunggah, dan Anda memeriksanya sebelum menyimpan.",
 "ar": "جديد: اضغط «تعبئة المبلغ والتاريخ من الصورة» عند إضافة فاتورة. تُقرأ الصورة على هاتفك دون رفع أي شيء، وتراجعها قبل الحفظ.",
 "ru-RU": "Новое: нажмите «Заполнить сумму и дату по фото» при добавлении чека. Фото читается на телефоне, ничего не загружается, а вы проверяете результат перед сохранением.",
 "tr-TR": "Yeni: fatura eklerken «Tutarı ve tarihi fotoğraftan doldur»a dokunun. Fotoğraf telefonunuzda okunur, hiçbir şey yüklenmez ve kaydetmeden önce kontrol edersiniz.",
 "vi": "Mới: chạm «Điền số tiền và ngày từ ảnh» khi thêm hóa đơn. Ảnh được đọc ngay trên điện thoại, không tải lên đâu cả, và bạn kiểm tra trước khi lưu.",
 "fr-FR": "Nouveau : touchez « Remplir montant et date depuis la photo » en ajoutant une facture. La photo est lue sur votre téléphone, rien n'est envoyé et vous vérifiez avant d'enregistrer.",
 "de-DE": "Neu: Tippe beim Hinzufügen eines Belegs auf „Betrag und Datum aus dem Foto übernehmen“. Das Foto wird auf deinem Handy gelesen, nichts wird hochgeladen, und du prüfst vor dem Speichern.",
 "bn-BD": "নতুন: বিল যোগ করার সময় «ছবি থেকে পরিমাণ ও তারিখ ভরুন» চাপুন। ছবি আপনার ফোনেই পড়া হয়, কিছু আপলোড হয় না, আর সেভ করার আগে আপনি দেখে নেন।",
 "ta-IN": f"புதியது: பில் சேர்க்கும்போது \u201c{LBL}\u201d என்பதைத் தட்டுங்கள். படம் உங்கள் போனிலேயே படிக்கப்படும், எதுவும் பதிவேற்றப்படாது, சேமிக்கும் முன் நீங்கள் சரிபார்க்கலாம்.",
 "te-IN": f"కొత్తది: బిల్ జోడించేటప్పుడు \u201c{LBL}\u201d నొక్కండి. ఫోటో మీ ఫోన్‌లోనే చదవబడుతుంది, ఏదీ అప్‌లోడ్ కాదు, సేవ్ చేసే ముందు మీరు సరిచూసుకోవచ్చు.",
 "mr-IN": f"नवीन: बिल जोडताना \u201c{LBL}\u201d दाबा. फोटो तुमच्या फोनवरच वाचला जातो, काहीही अपलोड होत नाही आणि सेव्ह करण्यापूर्वी तुम्ही तपासता.",
 "gu": f"નવું: બિલ ઉમેરતી વખતે \u201c{LBL}\u201d દબાવો. ફોટો તમારા ફોન પર જ વંચાય છે, કંઈ અપલોડ થતું નથી અને સેવ કરતાં પહેલાં તમે તપાસો છો.",
 "kn-IN": f"ಹೊಸದು: ಬಿಲ್ ಸೇರಿಸುವಾಗ \u201c{LBL}\u201d ಒತ್ತಿ. ಫೋಟೋವನ್ನು ನಿಮ್ಮ ಫೋನ್‌ನಲ್ಲಿಯೇ ಓದಲಾಗುತ್ತದೆ, ಏನೂ ಅಪ್‌ಲೋಡ್ ಆಗುವುದಿಲ್ಲ, ಉಳಿಸುವ ಮೊದಲು ನೀವು ಪರಿಶೀಲಿಸುತ್ತೀರಿ.",
 "ml-IN": f"പുതിയത്: ബിൽ ചേർക്കുമ്പോൾ \u201c{LBL}\u201d അമർത്തുക. ഫോട്ടോ നിങ്ങളുടെ ഫോണിൽ തന്നെ വായിക്കുന്നു, ഒന്നും അപ്‌ലോഡ് ചെയ്യില്ല, സേവ് ചെയ്യുന്നതിന് മുമ്പ് നിങ്ങൾ പരിശോധിക്കും.",
 "pa": f"ਨਵਾਂ: ਬਿੱਲ ਜੋੜਦੇ ਸਮੇਂ \u201c{LBL}\u201d ਦਬਾਓ। ਫ਼ੋਟੋ ਤੁਹਾਡੇ ਫ਼ੋਨ ਉੱਤੇ ਹੀ ਪੜ੍ਹੀ ਜਾਂਦੀ ਹੈ, ਕੁਝ ਅਪਲੋਡ ਨਹੀਂ ਹੁੰਦਾ, ਅਤੇ ਸੇਵ ਕਰਨ ਤੋਂ ਪਹਿਲਾਂ ਤੁਸੀਂ ਜਾਂਚ ਲੈਂਦੇ ਹੋ।",
 "ur": f"نیا: بل شامل کرتے وقت \u201c{LBL}\u201d دبائیں۔ تصویر آپ کے فون پر ہی پڑھی جاتی ہے، کچھ اپ لوڈ نہیں ہوتا، اور محفوظ کرنے سے پہلے آپ جانچ لیتے ہیں۔",
}
COPIES = {"en-AU": "en-US", "en-CA": "en-US", "en-IN": "en-US", "en-GB": "en-US", "es-ES": "es-419", "es-US": "es-419", "pt-PT": "pt-BR", "fr-CA": "fr-FR"}
bad = 0
for folder in list(N) + list(COPIES):
    t = N[COPIES.get(folder, folder)]
    if len(t) > 500: print("OVER", folder, len(t)); bad += 1
    d = f"fastlane/metadata/android/{folder}/changelogs"
    os.makedirs(d, exist_ok=True)
    open(f"{d}/8.txt", "w", encoding="utf8", newline="\n").write(t)
print("folders:", len(N) + len(COPIES), "problems:", bad)
sys.exit(1 if bad else 0)
