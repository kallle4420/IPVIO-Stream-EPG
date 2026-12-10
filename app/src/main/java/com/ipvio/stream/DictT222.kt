package com.ipvio.stream

// T-222: texts for EuroLeague and EuroCup from TheSportsDB (Settings > API keys, League Center).
// Format as in DictT210: de ¦ en ¦ tr ¦ bs ¦ hr ¦ sr ¦ es ¦ fr ¦ it; the other languages in their own blocks (German key ¦ text).
// Written by the assistant; not yet checked by native speakers (ar, he and zh in particular).

/** Registers the rows of T-222 and the columns for the other languages. Called once at app start (see Lang.kt). */
fun loadT222Texts() {
    I18nCore.load(DictT222)
    I18nCore.loadColumn(I18nCore.CODES.indexOf("nl"), DictT222Nl)
    I18nCore.loadColumn(I18nCore.CODES.indexOf("ar"), DictT222Ar)
    I18nCore.loadColumn(I18nCore.CODES.indexOf("pl"), DictT222Pl)
    I18nCore.loadColumn(I18nCore.CODES.indexOf("zh"), DictT222Zh)
    I18nCore.loadColumn(I18nCore.CODES.indexOf("pt"), DictT222Pt)
    I18nCore.loadColumn(I18nCore.CODES.indexOf("he"), DictT222He)
    I18nCore.loadColumn(I18nCore.CODES.indexOf("uk"), DictT222Uk)
}

val DictT222 = """
TheSportsDB (Euroleague und Eurocup)¦TheSportsDB (EuroLeague and EuroCup)¦TheSportsDB (EuroLeague ve EuroCup)¦TheSportsDB (Euroliga i Eurokup)¦TheSportsDB (Euroliga i Eurokup)¦TheSportsDB (Evroliga i Evrokup)¦TheSportsDB (Euroliga y Eurocup)¦TheSportsDB (Euroligue et Eurocoupe)¦TheSportsDB (Eurolega ed Eurocup)
TheSportsDB API-Schlüssel¦TheSportsDB API key¦TheSportsDB API anahtarı¦TheSportsDB API ključ¦TheSportsDB API ključ¦TheSportsDB API ključ¦Clave API de TheSportsDB¦Clé API TheSportsDB¦Chiave API TheSportsDB
Für Euroleague und Eurocup im Sportbereich. Ohne eigenen Schlüssel nutzt die App den öffentlichen Testschlüssel: wenige Spiele pro Tag und keine Tabelle. Einen eigenen Schlüssel gibt es bei thesportsdb.com (kostenpflichtig).¦For EuroLeague and EuroCup in the sports area. Without your own key the app uses the public test key: few games per day and no table. You can get your own key at thesportsdb.com (paid).¦Spor bölümündeki EuroLeague ve EuroCup için. Kendi anahtarınız olmadan uygulama herkese açık test anahtarını kullanır: günde az maç ve puan tablosu yok. Kendi anahtarınızı thesportsdb.com adresinden alabilirsiniz (ücretli).¦Za Euroligu i Eurokup u sportskom dijelu. Bez vlastitog ključa aplikacija koristi javni testni ključ: malo utakmica dnevno i bez tabele. Vlastiti ključ možete dobiti na thesportsdb.com (plaća se).¦Za Euroligu i Eurokup u sportskom dijelu. Bez vlastitog ključa aplikacija koristi javni testni ključ: malo utakmica dnevno i bez tablice. Vlastiti ključ možete dobiti na thesportsdb.com (naplaćuje se).¦Za Evroligu i Evrokup u sportskom delu. Bez sopstvenog ključa aplikacija koristi javni testni ključ: malo utakmica dnevno i bez tabele. Sopstveni ključ možete dobiti na thesportsdb.com (plaća se).¦Para la Euroliga y la Eurocup en la sección de deportes. Sin tu propia clave, la app usa la clave pública de prueba: pocos partidos al día y sin clasificación. Puedes obtener tu propia clave en thesportsdb.com (de pago).¦Pour l'Euroligue et l'Eurocoupe dans l'espace sport. Sans votre propre clé, l'app utilise la clé de test publique : peu de matchs par jour et pas de classement. Vous pouvez obtenir votre propre clé sur thesportsdb.com (payant).¦Per Eurolega ed Eurocup nell'area sport. Senza una chiave propria l'app usa la chiave di prova pubblica: poche partite al giorno e nessuna classifica. Puoi ottenere una chiave propria su thesportsdb.com (a pagamento).
Ohne eigenen TheSportsDB-Schlüssel zeigt die App nur wenige Spiele pro Tag und keine Tabelle (Einstellungen > API-Schlüssel).¦Without your own TheSportsDB key the app shows only a few games per day and no table (Settings > API keys).¦Kendi TheSportsDB anahtarınız olmadan uygulama günde yalnızca birkaç maç gösterir ve puan tablosu göstermez (Ayarlar > API anahtarları).¦Bez vlastitog TheSportsDB ključa aplikacija prikazuje samo nekoliko utakmica dnevno i bez tabele (Postavke > API ključevi).¦Bez vlastitog TheSportsDB ključa aplikacija prikazuje samo nekoliko utakmica dnevno i bez tablice (Postavke > API ključevi).¦Bez sopstvenog TheSportsDB ključa aplikacija prikazuje samo nekoliko utakmica dnevno i bez tabele (Podešavanja > API ključevi).¦Sin tu propia clave de TheSportsDB, la app solo muestra unos pocos partidos al día y ninguna clasificación (Ajustes > Claves API).¦Sans votre propre clé TheSportsDB, l'app n'affiche que quelques matchs par jour et aucun classement (Réglages > Clés API).¦Senza una chiave TheSportsDB propria l'app mostra solo poche partite al giorno e nessuna classifica (Impostazioni > Chiavi API).
In diesem Zeitraum liefert TheSportsDB keine Spiele.¦TheSportsDB has no games for this period.¦TheSportsDB bu dönem için maç sağlamıyor.¦TheSportsDB nema utakmica za ovaj period.¦TheSportsDB nema utakmica za ovo razdoblje.¦TheSportsDB nema utakmica za ovaj period.¦TheSportsDB no ofrece partidos en este periodo.¦TheSportsDB ne fournit aucun match pour cette période.¦TheSportsDB non fornisce partite per questo periodo.
Aus den Ergebnissen berechnet.¦Calculated from the results.¦Sonuçlardan hesaplandı.¦Izračunato iz rezultata.¦Izračunato iz rezultata.¦Izračunato iz rezultata.¦Calculada a partir de los resultados.¦Calculé à partir des résultats.¦Calcolata dai risultati.
"""

val DictT222Nl = """
TheSportsDB (Euroleague und Eurocup)¦TheSportsDB (EuroLeague en EuroCup)
TheSportsDB API-Schlüssel¦TheSportsDB API-sleutel
Für Euroleague und Eurocup im Sportbereich. Ohne eigenen Schlüssel nutzt die App den öffentlichen Testschlüssel: wenige Spiele pro Tag und keine Tabelle. Einen eigenen Schlüssel gibt es bei thesportsdb.com (kostenpflichtig).¦Voor EuroLeague en EuroCup in het sportgedeelte. Zonder eigen sleutel gebruikt de app de openbare testsleutel: weinig wedstrijden per dag en geen stand. Een eigen sleutel krijg je bij thesportsdb.com (betaald).
Ohne eigenen TheSportsDB-Schlüssel zeigt die App nur wenige Spiele pro Tag und keine Tabelle (Einstellungen > API-Schlüssel).¦Zonder eigen TheSportsDB-sleutel toont de app maar enkele wedstrijden per dag en geen stand (Instellingen > API-sleutel).
In diesem Zeitraum liefert TheSportsDB keine Spiele.¦TheSportsDB levert geen wedstrijden voor deze periode.
Aus den Ergebnissen berechnet.¦Berekend uit de uitslagen.
"""

val DictT222Ar = """
TheSportsDB (Euroleague und Eurocup)¦TheSportsDB (اليوروليغ واليوروكب)
TheSportsDB API-Schlüssel¦مفتاح API لـ TheSportsDB
Für Euroleague und Eurocup im Sportbereich. Ohne eigenen Schlüssel nutzt die App den öffentlichen Testschlüssel: wenige Spiele pro Tag und keine Tabelle. Einen eigenen Schlüssel gibt es bei thesportsdb.com (kostenpflichtig).¦لليوروليغ واليوروكب في قسم الرياضة. بدون مفتاحك الخاص يستخدم التطبيق مفتاح الاختبار العام: مباريات قليلة يوميًا ولا جدول ترتيب. يمكنك الحصول على مفتاحك الخاص من thesportsdb.com (مدفوع).
Ohne eigenen TheSportsDB-Schlüssel zeigt die App nur wenige Spiele pro Tag und keine Tabelle (Einstellungen > API-Schlüssel).¦بدون مفتاح TheSportsDB خاص بك يعرض التطبيق مباريات قليلة فقط يوميًا ولا يعرض جدول الترتيب (الإعدادات > مفاتيح API).
In diesem Zeitraum liefert TheSportsDB keine Spiele.¦لا يقدّم TheSportsDB مباريات في هذه الفترة.
Aus den Ergebnissen berechnet.¦محسوب من النتائج.
"""

val DictT222Pl = """
TheSportsDB (Euroleague und Eurocup)¦TheSportsDB (Euroliga i EuroCup)
TheSportsDB API-Schlüssel¦Klucz API TheSportsDB
Für Euroleague und Eurocup im Sportbereich. Ohne eigenen Schlüssel nutzt die App den öffentlichen Testschlüssel: wenige Spiele pro Tag und keine Tabelle. Einen eigenen Schlüssel gibt es bei thesportsdb.com (kostenpflichtig).¦Dla Euroligi i EuroCupu w dziale sportu. Bez własnego klucza aplikacja używa publicznego klucza testowego: mało meczów dziennie i brak tabeli. Własny klucz można uzyskać na thesportsdb.com (płatny).
Ohne eigenen TheSportsDB-Schlüssel zeigt die App nur wenige Spiele pro Tag und keine Tabelle (Einstellungen > API-Schlüssel).¦Bez własnego klucza TheSportsDB aplikacja pokazuje tylko kilka meczów dziennie i nie pokazuje tabeli (Ustawienia > Klucze API).
In diesem Zeitraum liefert TheSportsDB keine Spiele.¦TheSportsDB nie podaje meczów w tym okresie.
Aus den Ergebnissen berechnet.¦Obliczona na podstawie wyników.
"""

val DictT222Zh = """
TheSportsDB (Euroleague und Eurocup)¦TheSportsDB（欧洲篮球联赛和欧洲杯）
TheSportsDB API-Schlüssel¦TheSportsDB API 密钥
Für Euroleague und Eurocup im Sportbereich. Ohne eigenen Schlüssel nutzt die App den öffentlichen Testschlüssel: wenige Spiele pro Tag und keine Tabelle. Einen eigenen Schlüssel gibt es bei thesportsdb.com (kostenpflichtig).¦用于体育区的欧洲篮球联赛和欧洲杯。没有自己的密钥时，应用使用公共测试密钥：每天比赛很少，且没有积分榜。可在 thesportsdb.com 获取自己的密钥（付费）。
Ohne eigenen TheSportsDB-Schlüssel zeigt die App nur wenige Spiele pro Tag und keine Tabelle (Einstellungen > API-Schlüssel).¦没有自己的 TheSportsDB 密钥时，应用每天只显示少量比赛，且不显示积分榜（设置 > API 密钥）。
In diesem Zeitraum liefert TheSportsDB keine Spiele.¦TheSportsDB 在此期间没有比赛数据。
Aus den Ergebnissen berechnet.¦根据比赛结果计算。
"""

val DictT222Pt = """
TheSportsDB (Euroleague und Eurocup)¦TheSportsDB (EuroLiga e EuroCup)
TheSportsDB API-Schlüssel¦Chave API do TheSportsDB
Für Euroleague und Eurocup im Sportbereich. Ohne eigenen Schlüssel nutzt die App den öffentlichen Testschlüssel: wenige Spiele pro Tag und keine Tabelle. Einen eigenen Schlüssel gibt es bei thesportsdb.com (kostenpflichtig).¦Para a EuroLiga e a EuroCup na área de desporto. Sem chave própria, a app usa a chave de teste pública: poucos jogos por dia e sem classificação. Pode obter uma chave própria em thesportsdb.com (paga).
Ohne eigenen TheSportsDB-Schlüssel zeigt die App nur wenige Spiele pro Tag und keine Tabelle (Einstellungen > API-Schlüssel).¦Sem chave própria do TheSportsDB, a app mostra apenas alguns jogos por dia e nenhuma classificação (Configurações > Chaves de API).
In diesem Zeitraum liefert TheSportsDB keine Spiele.¦O TheSportsDB não tem jogos para este período.
Aus den Ergebnissen berechnet.¦Calculada a partir dos resultados.
"""

val DictT222He = """
TheSportsDB (Euroleague und Eurocup)¦TheSportsDB (יורוליג ויורוקאפ)
TheSportsDB API-Schlüssel¦מפתח API של TheSportsDB
Für Euroleague und Eurocup im Sportbereich. Ohne eigenen Schlüssel nutzt die App den öffentlichen Testschlüssel: wenige Spiele pro Tag und keine Tabelle. Einen eigenen Schlüssel gibt es bei thesportsdb.com (kostenpflichtig).¦עבור היורוליג והיורוקאפ באזור הספורט. ללא מפתח משלך האפליקציה משתמשת במפתח הבדיקה הציבורי: מעט משחקים ביום וללא טבלה. אפשר לקבל מפתח משלך ב-thesportsdb.com (בתשלום).
Ohne eigenen TheSportsDB-Schlüssel zeigt die App nur wenige Spiele pro Tag und keine Tabelle (Einstellungen > API-Schlüssel).¦ללא מפתח TheSportsDB משלך האפליקציה מציגה רק מעט משחקים ביום וללא טבלה (הגדרות > מפתחות API).
In diesem Zeitraum liefert TheSportsDB keine Spiele.¦ל-TheSportsDB אין משחקים בתקופה זו.
Aus den Ergebnissen berechnet.¦מחושב מהתוצאות.
"""

val DictT222Uk = """
TheSportsDB (Euroleague und Eurocup)¦TheSportsDB (Євроліга та Єврокубок)
TheSportsDB API-Schlüssel¦API-ключ TheSportsDB
Für Euroleague und Eurocup im Sportbereich. Ohne eigenen Schlüssel nutzt die App den öffentlichen Testschlüssel: wenige Spiele pro Tag und keine Tabelle. Einen eigenen Schlüssel gibt es bei thesportsdb.com (kostenpflichtig).¦Для Євроліги та Єврокубка в розділі спорту. Без власного ключа застосунок використовує публічний тестовий ключ: мало матчів на день і без турнірної таблиці. Власний ключ можна отримати на thesportsdb.com (платно).
Ohne eigenen TheSportsDB-Schlüssel zeigt die App nur wenige Spiele pro Tag und keine Tabelle (Einstellungen > API-Schlüssel).¦Без власного ключа TheSportsDB застосунок показує лише кілька матчів на день і без турнірної таблиці (Налаштування > API-ключі).
In diesem Zeitraum liefert TheSportsDB keine Spiele.¦TheSportsDB не має матчів за цей період.
Aus den Ergebnissen berechnet.¦Розраховано за результатами.
"""
