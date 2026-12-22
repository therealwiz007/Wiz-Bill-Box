# Wiz Bill Box listing source (from Opus's listing_draft.py, 2026-12-01). tools/aso/gen_listings.py writes the fastlane files and
# store-assets/LISTING_COUNTS.md from this. Run: python -I tools/aso/listings.py -> prints counts and FAILS if over a limit.
# en-US and hi-IN full text are final. The other 10 full texts are machine translation of en-US (full_texts.py), flagged in ASO_NOTES.md.
import os, sys, unicodedata
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

LIMITS = {"title": 30, "short": 80, "full": 4000, "notes": 500}

EN_FULL = """Lost the bill, lost the warranty? Wiz Bill Box is a warranty tracker and bill organizer for Android. Snap each bill once, keep it in your own Google Drive, and get a warranty reminder before coverage ends.

When the washing machine, AC, phone or tyre fails, the bill is the proof. Wiz Bill Box is a simple receipt organizer for store bills, GST invoices, purchase receipts and warranty cards, so the warranty claim, the return or the tax file is one search away.

WARRANTY TRACKER
• See active, expiring and expired warranties at a glance
• Warranty reminder alerts 30, 7 and 1 day before expiry (you choose which)
• Warranty from 6 months to 5 years, or set a custom end date
• Write the warranty terms in your own words, for example "5 years or 50,000 km"

BILL AND RECEIPT ORGANIZER
• Snap a bill with the camera, pick photos from the gallery, or add a PDF bill
• Fill the amount and date from the bill photo: it is read on your phone, nothing is uploaded, and you check it before saving
• Store bills and invoices with just the store, product and date; add amount, invoice number, GSTIN, payment mode, category and notes if you like
• Store names you used before are suggested as you type
• Filter by 14 categories; sort by date, amount or store

THE RIGHT DETAILS FOR EVERY PURCHASE
• Car and bike parts: vehicle number, tire position (front left, rear right, spare…), brand, size, odometer reading and fitting date
• Phones and electronics: brand, model and serial or IMEI number
• Jewelry: metal, purity, weight and hallmark (HUID) number
• See every part and bill for one vehicle together

YOUR GOOGLE DRIVE, YOUR DATA
• Backup to Google Drive is optional: sign in with Google and each bill is saved to My Drive › Wiz Bill Box in its own folder
• The app can see only the files it created (Google's drive.file access)
• Sign in on a new phone and every bill comes back
• Works offline first: bills upload when you are back online
• Try it without signing in: bills stay on this phone until you sign in

MADE FOR INDIAN HOUSEHOLDS
• Keep the warranty card and purchase bill for your AC, fridge, washing machine, TV, mobile phone and laptop together
• Save the GST invoice with the shop's GSTIN and see what you spent in rupees, month by month
• Track gold and silver jewelry bills with purity, weight and HUID
• Keep car and bike service, tyre and battery bills with the vehicle number
• Share a warranty card with your family on WhatsApp, so anyone can claim when you are not home

FIND ANY BILL FAST
• Search by store, product, invoice number, notes or GSTIN
• Export all bills to a CSV file
• Dark mode, Hindi, and a two-pane layout on tablets

HOW IT WORKS
1. Open Wiz Bill Box. Sign in with Google to back up to your Drive, or start without it.
2. Snap the bill; add a warranty length if it has one.
3. The warranty tracker sends a warranty reminder before the warranty ends.

FAQ
What is Wiz Bill Box? A bill organizer, receipt organizer and warranty tracker in one app.
Can it remind me of bill due dates? Yes. Add a due bill (once, monthly, quarterly or yearly), get reminders and mark it paid to roll to the next date. It does not make payments. It also warns before a warranty ends.
How do I track a warranty expiry date? Add the bill, pick the warranty length or an end date, and keep the 30, 7 and 1 day reminders on.
Where are my bills stored? On your phone, and in your own Google Drive, in a Wiz Bill Box folder, if you sign in. Wiz Labs has no server and keeps no copy.
Do I need a Wiz Labs account? No. Your Google account is enough.
What if I change phones? Install Wiz Bill Box, sign in, and your bills sync back.

More from Wiz Labs: Wiz Dip Charts, Wiz Fuel Density, Wiz GPS Camera, Wiz PDF Master, Wiz Photo Fit."""

HI_FULL = """बिल खो गया तो वारंटी भी गई? Wiz Bill Box Android के लिए वारंटी ट्रैकर और बिल ऑर्गनाइज़र है। हर बिल की फ़ोटो एक बार लें, वह आपके अपने Google Drive में रहेगा, और वारंटी खत्म होने से पहले रिमाइंडर आएगा।

वॉशिंग मशीन, AC, फ़ोन या टायर खराब हो, तो बिल ही सबूत है। दुकान के बिल, GST इनवॉइस, खरीद की रसीद और वारंटी कार्ड रखने की आसान जगह, ताकि वारंटी क्लेम, रिटर्न या टैक्स के समय बिल एक सर्च में मिल जाए।

वारंटी ट्रैकर
• चालू, जल्द खत्म होने वाली और खत्म वारंटी एक नज़र में
• वारंटी खत्म होने से 30, 7 और 1 दिन पहले वारंटी रिमाइंडर (आप चुनें)
• 6 महीने से 5 साल तक की वारंटी, या अपनी तारीख चुनें
• वारंटी की शर्तें अपने शब्दों में लिखें, जैसे "5 साल या 50,000 km"

बिल और रसीद ऑर्गनाइज़र
• कैमरे से बिल की फ़ोटो लें, गैलरी से फ़ोटो चुनें, या PDF बिल जोड़ें
• बिल की फ़ोटो से रकम और तारीख भरें: फ़ोटो आपके फ़ोन पर पढ़ी जाती है, कुछ अपलोड नहीं होता, और सेव से पहले आप जाँच लेते हैं
• दुकान, प्रोडक्ट और तारीख काफ़ी है; चाहें तो रकम, इनवॉइस नंबर, GSTIN, पेमेंट मोड, कैटेगरी और नोट जोड़ें
• पहले लिखे दुकानों के नाम टाइप करते समय सुझाए जाते हैं
• 14 कैटेगरी से फ़िल्टर करें; तारीख, रकम या दुकान से क्रम बदलें

हर खरीद की सही जानकारी
• कार और बाइक के पार्ट: गाड़ी नंबर, टायर की जगह (आगे बाएं, पीछे दाएं, स्टेपनी…), ब्रांड, साइज़, ओडोमीटर रीडिंग और लगाने की तारीख
• फ़ोन और इलेक्ट्रॉनिक्स: ब्रांड, मॉडल और सीरियल या IMEI नंबर
• ज्वेलरी: धातु, शुद्धता (कैरेट), वज़न और हॉलमार्क (HUID) नंबर
• एक गाड़ी के सारे पार्ट और बिल एक साथ देखें

आपका Google Drive, आपका डेटा
• Google Drive में बैकअप वैकल्पिक है: Google से साइन इन करें और हर बिल My Drive › Wiz Bill Box में अपने फ़ोल्डर में सेव होता है
• ऐप सिर्फ़ अपनी बनाई फ़ाइलें देख सकता है (Google की drive.file एक्सेस)
• नए फ़ोन पर साइन इन करें, सारे बिल वापस आ जाते हैं
• पहले ऑफ़लाइन: इंटरनेट आने पर बिल अपलोड होते हैं
• बिना साइन इन के भी आज़माएं: साइन इन तक बिल इसी फ़ोन पर रहते हैं

भारतीय घरों के लिए
• AC, फ्रिज, वॉशिंग मशीन, टीवी, मोबाइल और लैपटॉप का वारंटी कार्ड और खरीद का बिल एक जगह
• दुकान के GSTIN के साथ GST इनवॉइस सेव करें और महीने-दर-महीने रुपये में खर्च देखें
• सोने-चांदी के गहनों के बिल शुद्धता, वज़न और HUID के साथ रखें
• कार और बाइक की सर्विस, टायर और बैटरी के बिल गाड़ी नंबर के साथ रखें
• वारंटी कार्ड WhatsApp पर परिवार के साथ शेयर करें, ताकि आपके न होने पर भी कोई क्लेम कर सके

कोई भी बिल तुरंत खोजें
• दुकान, प्रोडक्ट, इनवॉइस नंबर, नोट या GSTIN से खोजें
• सारे बिल CSV फ़ाइल में एक्सपोर्ट करें
• डार्क मोड, हिंदी, और टैबलेट पर दो-पैन लेआउट

कैसे काम करता है
1. Wiz Bill Box खोलें। Drive में बैकअप के लिए Google से साइन इन करें, या बिना साइन इन शुरू करें।
2. बिल की फ़ोटो लें और वारंटी की अवधि चुनें।
3. वारंटी ट्रैकर वारंटी खत्म होने से पहले याद दिलाता है।

सवाल-जवाब
Wiz Bill Box क्या है? बिल ऑर्गनाइज़र, रसीद ऑर्गनाइज़र और वारंटी ट्रैकर, एक ही ऐप में।
क्या यह बिल पेमेंट रिमाइंडर है? नहीं। यह देय तारीख या भुगतान ट्रैक नहीं करता। यह आपके बिल, रसीदें और वारंटी कार्ड रखता है और वारंटी खत्म होने से पहले याद दिलाता है।
वारंटी की आखिरी तारीख कैसे ट्रैक करें? बिल जोड़ें, वारंटी की अवधि या आखिरी तारीख चुनें, और 30, 7 और 1 दिन के रिमाइंडर चालू रखें।
मेरे बिल कहाँ रहते हैं? आपके फ़ोन में, और साइन इन करने पर आपके अपने Google Drive में, Wiz Bill Box फ़ोल्डर में। Wiz Labs का कोई सर्वर नहीं है और उसके पास कोई कॉपी नहीं रहती।
क्या Wiz Labs अकाउंट चाहिए? नहीं। आपका Google अकाउंट काफ़ी है।
फ़ोन बदलने पर क्या होगा? Wiz Bill Box इंस्टॉल करें, साइन इन करें, और बिल वापस सिंक हो जाते हैं।

Wiz Labs के और ऐप: Wiz Dip Charts, Wiz Fuel Density, Wiz GPS Camera, Wiz PDF Master, Wiz Photo Fit."""

# locale: title, short, full (None = Sonnet translates), keywords to use in the full text
L = {
 "en-US": ("Wiz Bill Box: Warranty Tracker",
           "Bill organizer & receipt keeper. Warranty reminders. Bills in your own Drive.",
           EN_FULL, "warranty tracker, bill organizer, receipt organizer, warranty reminder, GST invoice, warranty card, bill keeper"),
 "hi-IN": ("Wiz Bill Box: वारंटी ट्रैकर",
           "बिल ऑर्गनाइज़र और रसीद रखें। वारंटी रिमाइंडर। बिल आपके अपने Drive में।",
           HI_FULL, "वारंटी ट्रैकर, बिल ऑर्गनाइज़र, रसीद ऑर्गनाइज़र, वारंटी रिमाइंडर, वारंटी कार्ड"),
 "es-419": ("Wiz Bill Box: Organizador",
           "Facturas y tickets en tu Google Drive. Aviso antes de que venza la garantía.",
           None, "garantía, control de garantías, facturas, tickets de compra, recordatorio de garantía"),
 "pt-BR": ("Wiz Bill Box: Organizador",
           "Notas fiscais e recibos no seu Google Drive. Aviso antes da garantia vencer.",
           None, "garantia, nota fiscal, recibos, controle de garantia, lembrete de garantia"),
 "id":    ("Wiz Bill Box: Pengatur Struk",
           "Simpan struk dan nota di Google Drive Anda. Pengingat sebelum garansi habis.",
           None, "garansi, struk, nota, kartu garansi, pengingat garansi"),
 "ar":    ("Wiz Bill Box: منظم الفواتير",
           "احفظ الفواتير والإيصالات في Google Drive الخاص بك. تذكير قبل انتهاء الضمان.",
           None, "الضمان, الفواتير, الإيصالات, بطاقة الضمان, تذكير الضمان"),
 "ru-RU": ("Wiz Bill Box: Органайзер чеков",
           "Храните чеки и счета в своём Google Диске. Напоминание до конца гарантии.",
           None, "гарантия, чеки, гарантийный талон, хранение чеков, напоминание о гарантии"),
 "tr-TR": ("Wiz Bill Box: Fatura Defteri",
           "Fatura ve fişleri Google Drive'ınızda saklayın. Garanti bitmeden hatırlatma.",
           None, "garanti takibi, fatura, fiş, garanti belgesi, garanti hatırlatma"),
 "vi":    ("Wiz Bill Box: Quản lý hóa đơn",
           "Lưu hóa đơn và biên lai vào Google Drive của bạn. Nhắc trước khi hết bảo hành.",
           None, "bảo hành, hóa đơn, biên lai, phiếu bảo hành, nhắc bảo hành"),
 "fr-FR": ("Wiz Bill Box: Factures",
           "Factures et tickets dans votre Google Drive. Rappel avant la fin de garantie.",
           None, "garantie, factures, tickets de caisse, suivi de garantie, rappel de garantie"),
 "de-DE": ("Wiz Bill Box: Belegordner",
           "Belege und Rechnungen in deinem Google Drive. Erinnerung vor Ende der Garantie.",
           None, "Garantie, Belege, Rechnungen, Kassenbon, Garantie-Erinnerung"),
 "bn-BD": ("Wiz Bill Box: বিল সংগঠক",
           "বিল ও রসিদ নিজের Google Drive-এ রাখুন। ওয়ারেন্টি শেষের আগে রিমাইন্ডার।",
           None, "ওয়ারেন্টি, বিল, রসিদ, ওয়ারেন্টি কার্ড, ওয়ারেন্টি রিমাইন্ডার"),
}
# Copies (same text): en-US -> en-AU, en-CA; en-IN and en-GB = en-US with tire->tyre, Jewelry->Jewellery; es-419 -> es-ES, es-US; pt-BR -> pt-PT; fr-FR -> fr-CA

from full_texts import FULL, NOTES
L = {k: (v[0], v[1], v[2] if v[2] is not None else FULL[k], v[3]) for k, v in L.items()}


def copies():
    """Every shipped locale folder: (folder, source locale, transform)."""
    uk = lambda t: t.replace("tire", "tyre").replace("Jewelry", "Jewellery").replace("jewelry", "jewellery")
    same = lambda t: t
    out = [(k, k, same) for k in L]
    out += [("en-AU", "en-US", same), ("en-CA", "en-US", same), ("en-IN", "en-US", uk), ("en-GB", "en-US", uk),
            ("es-ES", "es-419", same), ("es-US", "es-419", same), ("pt-PT", "pt-BR", same), ("fr-CA", "fr-FR", same)]
    return out


BANNED = ["best", "#1", "top ", "free", "new ", "sale", "no ads", "gratis", "grátis", "gratuit", "kostenlos", "ücretsiz", "miễn phí", "бесплатн", "مجان", "मुफ़्त", "मुफ्त"]

def main():
    bad = 0
    print(f"| Locale | Title (30) | Short (80) | Full (4000) |\n|---|---|---|---|")
    for loc, (t, s, f, _) in L.items():
        for name, v in (("title", t), ("short", s), ("full", f)):
            if v is None:
                continue
            if unicodedata.normalize("NFC", v) != v:
                print(f"{loc} {name}: not NFC"); bad += 1
            if len(v) > LIMITS[name]:
                print(f"{loc} {name}: {len(v)} > {LIMITS[name]}"); bad += 1
            if name in ("title", "short"):
                for w in BANNED:
                    if w in v.lower():
                        print(f"{loc} {name}: banned word '{w}'"); bad += 1
        n = NOTES[loc]
        if len(n) > LIMITS["notes"]: print(f"{loc} notes: {len(n)} > 500"); bad += 1
        print(f"| {loc} | {len(t)} | {len(s)} | {len(f)} | {len(n)} |")
    sys.exit(1 if bad else 0)

if __name__ == "__main__":
    main()
