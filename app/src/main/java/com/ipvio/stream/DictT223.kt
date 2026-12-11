package com.ipvio.stream

// T-223: texts for EuroLeague and EuroCup from the EuroLeague game feed (League Center, empty fixtures or results).
// Format as in DictUi: de ¦ en ¦ tr ¦ bs ¦ hr ¦ sr ¦ es ¦ fr ¦ it; the other languages in their own blocks (German key ¦ text).
// Written by the assistant; not yet checked by native speakers (ar, he and zh in particular).

/** Registers the rows of T-223 and the columns for the other languages. Called once at app start (see Lang.kt). */
fun loadT223Texts() {
    I18nCore.load(DictT223)
    I18nCore.loadColumn(I18nCore.CODES.indexOf("nl"), DictT223Nl)
    I18nCore.loadColumn(I18nCore.CODES.indexOf("ar"), DictT223Ar)
    I18nCore.loadColumn(I18nCore.CODES.indexOf("pl"), DictT223Pl)
    I18nCore.loadColumn(I18nCore.CODES.indexOf("zh"), DictT223Zh)
    I18nCore.loadColumn(I18nCore.CODES.indexOf("pt"), DictT223Pt)
    I18nCore.loadColumn(I18nCore.CODES.indexOf("he"), DictT223He)
}

val DictT223 = """
In diesem Zeitraum liefert der EuroLeague-Feed keine Spiele.¦The EuroLeague feed has no games for this period.¦EuroLeague akışı bu dönem için maç sağlamıyor.¦EuroLeague izvor nema utakmica za ovaj period.¦EuroLeague izvor nema utakmica za ovo razdoblje.¦EuroLeague izvor nema utakmica za ovaj period.¦El feed de la EuroLeague no ofrece partidos en este periodo.¦Le flux EuroLeague ne fournit aucun match pour cette période.¦Il feed EuroLeague non fornisce partite per questo periodo.
"""

val DictT223Nl = """
In diesem Zeitraum liefert der EuroLeague-Feed keine Spiele.¦De EuroLeague-feed levert geen wedstrijden voor deze periode.
"""

val DictT223Ar = """
In diesem Zeitraum liefert der EuroLeague-Feed keine Spiele.¦لا توفّر خدمة بيانات اليوروليغ مباريات في هذه الفترة.
"""

val DictT223Pl = """
In diesem Zeitraum liefert der EuroLeague-Feed keine Spiele.¦Źródło EuroLeague nie dostarcza meczów dla tego okresu.
"""

val DictT223Zh = """
In diesem Zeitraum liefert der EuroLeague-Feed keine Spiele.¦EuroLeague 数据源没有此时间段的比赛。
"""

val DictT223Pt = """
In diesem Zeitraum liefert der EuroLeague-Feed keine Spiele.¦O feed da EuroLeague não tem jogos para este período.
"""

val DictT223He = """
In diesem Zeitraum liefert der EuroLeague-Feed keine Spiele.¦מקור הנתונים של היורוליג לא מספק משחקים לתקופה הזו.
"""
