package com.example.i18n

import androidx.compose.runtime.compositionLocalOf

data class OnboardingStrings(
    val stepAccount: String,
    val stepName: String,
    val stepRegion: String,
    val stepOf: String,
    val welcomeHeading: String,
    val welcomeSub: String,
    val continueWithGoogle: String,
    val continueAsGuest: String,
    val emailSignIn: String,
    val emailCreateAccount: String,
    val emailLabel: String,
    val passwordLabel: String,
    val forgotPassword: String,
    val guestWarning: String,
    val nameHeading: String,
    val nameSubtitle: String,
    val nameLabel: String,
    val nameError: String,
    val regionHeading: String,
    val regionSubtitle: String,
    val countryLabel: String,
    val currencyLabel: String,
    val currencyAutoNote: String,
    val languageLabel: String,
    val searchCountryHint: String,
    val searchCurrencyHint: String,
    val searchLanguageHint: String,
    val continueLabel: String,
    val backLabel: String,
    val finishLabel: String
)

data class FinanceStrings(
    val navFinance: String,
    val deptTitle: String,
    val deptSubtitle: String,
    val overviewTitle: String,
    val liveMarketTitle: String,
    val financeNewsTitle: String,
    val quickToolsTitle: String,
    val allCategoriesTitle: String,
    val searchToolsHint: String,
    val refreshLabel: String,
    val updatedPrefix: String,
    val sourcePrefix: String,
    val delayedNotice: String,
    val noLiveDataFallback: String,
    val quickCalendar: String,
    val quickCalendarSub: String,
    val quickAlerts: String,
    val quickAlertsSub: String,
    val quickLearning: String,
    val quickLearningSub: String,
    val quickCompare: String,
    val quickCompareSub: String,
    val catInvestmentWealth: String,
    val catBankingCredit: String,
    val catAdvancedFinance: String,
    val catLiveInfo: String,
    val catAiTools: String,
    val catCalculators: String,
    val compareInvestmentsTitle: String,
    val guaranteedLabel: String,
    val marketLinkedLabel: String,
    val disclaimerShort: String,
    val calculateBtn: String,
    val resetBtn: String,
    val addBtn: String,
    val retryBtn: String,
    val openArticleBtn: String,
    val openSourceBtn: String,
    val emptyPortfolio: String,
    val emptyAlerts: String,
    val emptyNetWorth: String,
    val guestLocalBanner: String
)

private val OnboardingEn = OnboardingStrings(
    stepAccount = "Account",
    stepName = "Your Name",
    stepRegion = "Region & Language",
    stepOf = "Step",
    welcomeHeading = "Welcome to DECIDELY",
    welcomeSub = "Smart decisions & global personal finance in one calm, simple place.",
    continueWithGoogle = "Continue with Google",
    continueAsGuest = "Continue as Guest",
    emailSignIn = "Email Sign In",
    emailCreateAccount = "Create Account",
    emailLabel = "Email address",
    passwordLabel = "Password",
    forgotPassword = "Forgot password?",
    guestWarning = "Guest data is stored only on this device. Uninstalling the app or clearing app data may permanently delete it. Guest data stays separate from cloud accounts.",
    nameHeading = "What should we call you?",
    nameSubtitle = "Personalize your Finance Dashboard and smart insights.",
    nameLabel = "Your name",
    nameError = "Please enter your name to continue.",
    regionHeading = "Country, Currency & Language",
    regionSubtitle = "Pick your country to auto-suggest its official currency. You can change any setting anytime.",
    countryLabel = "Country",
    currencyLabel = "Currency",
    currencyAutoNote = "Auto-suggested from your selected country (editable)",
    languageLabel = "Language",
    searchCountryHint = "Search countries...",
    searchCurrencyHint = "Search currencies (INR, USD, EUR...)",
    searchLanguageHint = "Search languages...",
    continueLabel = "Continue",
    backLabel = "Back",
    finishLabel = "Enter DECIDELY"
)

private val OnboardingHi = OnboardingEn.copy(
    stepAccount = "खाता",
    stepName = "आपका नाम",
    stepRegion = "देश व भाषा",
    stepOf = "चरण",
    welcomeHeading = "DECIDELY में आपका स्वागत है",
    welcomeSub = "स्मार्ट निर्णय और वैश्विक वित्त — एक ही सरल जगह पर।",
    continueWithGoogle = "Google से जारी रखें",
    continueAsGuest = "अतिथि (Guest) के रूप में जारी रखें",
    emailSignIn = "ईमेल साइन इन",
    emailCreateAccount = "नया खाता बनाएं",
    emailLabel = "ईमेल पता",
    passwordLabel = "पासवर्ड",
    forgotPassword = "पासवर्ड भूल गए?",
    guestWarning = "अतिथि डेटा केवल इसी फ़ोन पर सेव होता है। ऐप हटाने या डेटा क्लियर करने पर यह मिट सकता है। यह क्लाउड खाते से अलग रहता है।",
    nameHeading = "हम आपको किस नाम से बुलाएं?",
    nameSubtitle = "अपने वित्त डैशबोर्ड को व्यक्तिगत बनाएं।",
    nameLabel = "आपका नाम",
    nameError = "आगे बढ़ने के लिए कृपया अपना नाम लिखें।",
    regionHeading = "देश, मुद्रा और भाषा",
    regionSubtitle = "देश चुनें — उसकी मुद्रा अपने-आप सुझाई जाएगी। आप इसे कभी भी बदल सकते हैं।",
    countryLabel = "देश",
    currencyLabel = "मुद्रा (Currency)",
    currencyAutoNote = "चुने गए देश से स्वतः सुझाई गई (बदल सकते हैं)",
    languageLabel = "भाषा",
    searchCountryHint = "देश खोजें...",
    searchCurrencyHint = "मुद्रा खोजें (INR, USD, EUR...)",
    searchLanguageHint = "भाषा खोजें...",
    continueLabel = "आगे बढ़ें",
    backLabel = "पीछे",
    finishLabel = "DECIDELY खोलें"
)

private val OnboardingMr = OnboardingEn.copy(
    stepAccount = "खाते",
    stepName = "तुमचे नाव",
    stepRegion = "देश आणि भाषा",
    stepOf = "टप्पा",
    welcomeHeading = "DECIDELY मध्ये तुमचे स्वागत आहे",
    welcomeSub = "स्मार्ट निर्णय आणि जागतिक वित्त — एकाच सोप्या अ‍ॅपमध्ये.",
    continueWithGoogle = "Google सह सुरू ठेवा",
    continueAsGuest = "अतिथी (Guest) म्हणून सुरू ठेवा",
    emailSignIn = "ईमेल साइन इन",
    emailCreateAccount = "नवीन खाते तयार करा",
    emailLabel = "ईमेल पत्ता",
    passwordLabel = "पासवर्ड",
    forgotPassword = "पासवर्ड विसरलात?",
    guestWarning = "अतिथी डेटा फक्त या डिव्हाइसवर सेव्ह होतो. अ‍ॅप अनइंस्टॉल किंवा डेटा क्लिअर केल्यास तो कायमचा हटवला जाऊ शकतो.",
    nameHeading = "आम्ही तुम्हाला काय म्हणून हाक मारावी?",
    nameSubtitle = "तुमचा वित्त डॅशबोर्ड वैयक्तिक करा.",
    nameLabel = "तुमचे नाव",
    nameError = "पुढे जाण्यासाठी कृपया तुमचे नाव लिहा.",
    regionHeading = "देश, चलन आणि भाषा",
    regionSubtitle = "देश निवडा — त्याचे चलन आपोआप सुचवले जाईल. तुम्ही ते कधीही बदलू शकता.",
    countryLabel = "देश",
    currencyLabel = "चलन (Currency)",
    currencyAutoNote = "निवडलेल्या देशावरून सुचवलेले (बदलू शकता)",
    languageLabel = "भाषा",
    searchCountryHint = "देश शोधा...",
    searchCurrencyHint = "चलन शोधा (INR, USD, EUR...)",
    searchLanguageHint = "भाषा शोधा...",
    continueLabel = "पुढे जा",
    backLabel = "मागे",
    finishLabel = "DECIDELY उघडा"
)

private val OnboardingEs = OnboardingEn.copy(
    stepAccount = "Cuenta", stepName = "Tu nombre", stepRegion = "País e idioma", stepOf = "Paso",
    welcomeHeading = "Bienvenido a DECIDELY",
    welcomeSub = "Decisiones inteligentes y finanzas globales en un solo lugar.",
    continueWithGoogle = "Continuar con Google", continueAsGuest = "Continuar como invitado",
    emailSignIn = "Iniciar sesión con correo", emailCreateAccount = "Crear cuenta",
    emailLabel = "Correo electrónico", passwordLabel = "Contraseña", forgotPassword = "¿Olvidaste tu contraseña?",
    guestWarning = "Los datos de invitado se guardan solo en este dispositivo. Desinstalar la app puede borrarlos.",
    nameHeading = "¿Cómo te llamas?", nameSubtitle = "Personaliza tu panel financiero.",
    nameLabel = "Tu nombre", nameError = "Introduce tu nombre para continuar.",
    regionHeading = "País, moneda e idioma", regionSubtitle = "Elige tu país para sugerir su moneda oficial.",
    countryLabel = "País", currencyLabel = "Moneda", languageLabel = "Idioma",
    searchCountryHint = "Buscar países...", searchCurrencyHint = "Buscar monedas...", searchLanguageHint = "Buscar idiomas...",
    continueLabel = "Continuar", backLabel = "Atrás", finishLabel = "Entrar a DECIDELY"
)

private val OnboardingFr = OnboardingEn.copy(
    stepAccount = "Compte", stepName = "Votre nom", stepRegion = "Pays et langue", stepOf = "Étape",
    welcomeHeading = "Bienvenue sur DECIDELY",
    welcomeSub = "Décisions éclairées et finance personnelle mondiale au même endroit.",
    continueWithGoogle = "Continuer avec Google", continueAsGuest = "Continuer en invité",
    emailSignIn = "Connexion e-mail", emailCreateAccount = "Créer un compte",
    emailLabel = "Adresse e-mail", passwordLabel = "Mot de passe", forgotPassword = "Mot de passe oublié ?",
    guestWarning = "Les données invité restent uniquement sur cet appareil. La désinstallation peut les supprimer.",
    nameHeading = "Comment vous appelez-vous ?", nameSubtitle = "Personnalisez votre tableau financier.",
    nameLabel = "Votre nom", nameError = "Veuillez saisir votre nom.",
    regionHeading = "Pays, devise et langue", regionSubtitle = "Choisissez votre pays pour suggérer sa devise officielle.",
    countryLabel = "Pays", currencyLabel = "Devise", languageLabel = "Langue",
    searchCountryHint = "Rechercher un pays...", searchCurrencyHint = "Rechercher une devise...", searchLanguageHint = "Rechercher une langue...",
    continueLabel = "Continuer", backLabel = "Retour", finishLabel = "Ouvrir DECIDELY"
)

private val OnboardingDe = OnboardingEn.copy(
    stepAccount = "Konto", stepName = "Ihr Name", stepRegion = "Land & Sprache", stepOf = "Schritt",
    welcomeHeading = "Willkommen bei DECIDELY",
    welcomeSub = "Kluge Entscheidungen & globale Finanzen an einem Ort.",
    continueWithGoogle = "Mit Google fortfahren", continueAsGuest = "Als Gast fortfahren",
    emailSignIn = "Mit E-Mail anmelden", emailCreateAccount = "Konto erstellen",
    emailLabel = "E-Mail-Adresse", passwordLabel = "Passwort", forgotPassword = "Passwort vergessen?",
    guestWarning = "Gastdaten werden nur lokal auf diesem Gerät gespeichert. Eine Deinstallation kann sie löschen.",
    nameHeading = "Wie dürfen wir Sie nennen?", nameSubtitle = "Personalisieren Sie Ihr Finanz-Dashboard.",
    nameLabel = "Ihr Name", nameError = "Bitte geben Sie Ihren Namen ein.",
    regionHeading = "Land, Währung & Sprache", regionSubtitle = "Wählen Sie Ihr Land für die passende Währung.",
    countryLabel = "Land", currencyLabel = "Währung", languageLabel = "Sprache",
    searchCountryHint = "Länder suchen...", searchCurrencyHint = "Währungen suchen...", searchLanguageHint = "Sprachen suchen...",
    continueLabel = "Weiter", backLabel = "Zurück", finishLabel = "DECIDELY starten"
)

private val OnboardingAr = OnboardingEn.copy(
    stepAccount = "الحساب", stepName = "اسمك", stepRegion = "البلد واللغة", stepOf = "خطوة",
    welcomeHeading = "مرحبًا بك في DECIDELY",
    welcomeSub = "قرارات ذكية وتمويل شخصي عالمي في مكان واحد بسيط.",
    continueWithGoogle = "المتابعة باستخدام Google", continueAsGuest = "المتابعة كضيف",
    emailSignIn = "تسجيل الدخول بالبريد", emailCreateAccount = "إنشاء حساب",
    emailLabel = "البريد الإلكتروني", passwordLabel = "كلمة المرور", forgotPassword = "نسيت كلمة المرور؟",
    guestWarning = "تُحفظ بيانات الضيف على هذا الجهاز فقط وقد تُحذف عند إلغاء تثبيت التطبيق.",
    nameHeading = "ماذا يجب أن نناديك؟", nameSubtitle = "خصص لوحة التحكم المالية الخاصة بك.",
    nameLabel = "اسمك", nameError = "يرجى إدخال اسمك للمتابعة.",
    regionHeading = "البلد والعملة واللغة", regionSubtitle = "اختر بلدك لاقتراح عملته الرسمية تلقائيًا.",
    countryLabel = "البلد", currencyLabel = "العملة", languageLabel = "اللغة",
    searchCountryHint = "ابحث عن بلد...", searchCurrencyHint = "ابحث عن عملة...", searchLanguageHint = "ابحث عن لغة...",
    continueLabel = "متابعة", backLabel = "رجوع", finishLabel = "ابدأ DECIDELY"
)

private val OnboardingPt = OnboardingEn.copy(
    stepAccount = "Conta", stepName = "Seu nome", stepRegion = "País e idioma", stepOf = "Etapa",
    welcomeHeading = "Bem-vindo ao DECIDELY",
    continueWithGoogle = "Continuar com o Google", continueAsGuest = "Continuar como convidado",
    emailSignIn = "Entrar com e-mail", emailCreateAccount = "Criar conta",
    countryLabel = "País", currencyLabel = "Moeda", languageLabel = "Idioma",
    continueLabel = "Continuar", backLabel = "Voltar", finishLabel = "Entrar no DECIDELY"
)

private val FinanceEn = FinanceStrings(
    navFinance = "Finance",
    deptTitle = "Finance Department",
    deptSubtitle = "Markets, calculators, trackers & AI money guidance",
    overviewTitle = "Today's Financial Overview",
    liveMarketTitle = "Live Stock Market Graph",
    financeNewsTitle = "Finance News",
    quickToolsTitle = "Quick Tools",
    allCategoriesTitle = "All Finance Categories",
    searchToolsHint = "Search any finance tool, calculator or rate...",
    refreshLabel = "Refresh",
    updatedPrefix = "Updated",
    sourcePrefix = "Source",
    delayedNotice = "Market feeds may be delayed. Always confirm prices with NSE/BSE or your broker before trading.",
    noLiveDataFallback = "Live data unavailable right now. Check internet and tap Refresh.",
    quickCalendar = "Finance Calendar",
    quickCalendarSub = "RBI & tax deadlines",
    quickAlerts = "Price Alerts",
    quickAlertsSub = "Stocks, gold & FX",
    quickLearning = "Daily Learning",
    quickLearningSub = "1 concept per day",
    quickCompare = "Compare Invest.",
    quickCompareSub = "FD, RD, SIP, PPF, NSC",
    catInvestmentWealth = "Investment & Wealth",
    catBankingCredit = "Banking & Credit",
    catAdvancedFinance = "Advanced Finance",
    catLiveInfo = "Live Financial Information",
    catAiTools = "AI Finance Tools",
    catCalculators = "Finance Calculators",
    compareInvestmentsTitle = "Investment Comparison",
    guaranteedLabel = "Guaranteed Rate (Govt/Bank)",
    marketLinkedLabel = "Estimated Market-Linked (Not Guaranteed)",
    disclaimerShort = "Illustrative projections only. Market-linked returns vary and are never guaranteed.",
    calculateBtn = "Calculate",
    resetBtn = "Reset",
    addBtn = "Add",
    retryBtn = "Retry",
    openArticleBtn = "Read Original",
    openSourceBtn = "Official Source",
    emptyPortfolio = "No holdings yet. Add stocks, mutual funds, ETFs, or gold to track value & P/L.",
    emptyAlerts = "No price alerts set yet. Add alerts for Nifty, Sensex, Gold, Silver, or FX.",
    emptyNetWorth = "Add assets and liabilities to calculate your true net worth.",
    guestLocalBanner = "Guest Mode: saved on this device only."
)

private val FinanceHi = FinanceEn.copy(
    navFinance = "वित्त",
    deptTitle = "वित्त विभाग",
    deptSubtitle = "बाज़ार, कैलकुलेटर, ट्रैकर और AI वित्तीय मार्गदर्शन",
    overviewTitle = "आज का वित्तीय अवलोकन",
    liveMarketTitle = "लाइव शेयर बाज़ार ग्राफ़",
    financeNewsTitle = "वित्त समाचार",
    quickToolsTitle = "त्वरित टूल",
    allCategoriesTitle = "सभी वित्त श्रेणियाँ",
    searchToolsHint = "कोई भी वित्त टूल, कैलकुलेटर या दर खोजें...",
    refreshLabel = "रिफ़्रेश",
    updatedPrefix = "अपडेट",
    sourcePrefix = "स्रोत",
    delayedNotice = "बाज़ार डेटा थोड़ा विलंबित हो सकता है। निवेश से पहले आधिकारिक स्रोत जांचें।",
    noLiveDataFallback = "लाइव डेटा अभी उपलब्ध नहीं है। इंटरनेट जांचकर रिफ़्रेश दबाएं।",
    quickCalendar = "वित्त कैलेंडर",
    quickCalendarSub = "RBI व टैक्स तारीखें",
    quickAlerts = "प्राइस अलर्ट",
    quickAlertsSub = "शेयर, सोना व FX",
    quickLearning = "दैनिक सीख",
    quickLearningSub = "रोज़ 1 नया कॉन्सेप्ट",
    quickCompare = "निवेश तुलना",
    quickCompareSub = "FD, RD, SIP, PPF, NSC",
    catInvestmentWealth = "निवेश और संपत्ति",
    catBankingCredit = "बैंकिंग और क्रेडिट",
    catAdvancedFinance = "उन्नत वित्त",
    catLiveInfo = "लाइव वित्तीय जानकारी",
    catAiTools = "AI वित्त टूल",
    catCalculators = "वित्त कैलकुलेटर",
    compareInvestmentsTitle = "निवेश तुलना",
    guaranteedLabel = "गारंटीड दर (सरकार/बैंक)",
    marketLinkedLabel = "बाज़ार आधारित अनुमान (गारंटीड नहीं)",
    disclaimerShort = "ये केवल अनुमानित गणनाएं हैं। बाज़ार आधारित रिटर्न की कोई गारंटी नहीं होती।",
    calculateBtn = "गणना करें",
    resetBtn = "रीसेट",
    addBtn = "जोड़ें",
    retryBtn = "पुनः प्रयास",
    openArticleBtn = "मूल लेख पढ़ें",
    openSourceBtn = "आधिकारिक स्रोत",
    guestLocalBanner = "अतिथि मोड: केवल इस डिवाइस पर सहेजा गया।"
)

private val FinanceMr = FinanceEn.copy(
    navFinance = "वित्त",
    deptTitle = "वित्त विभाग",
    deptSubtitle = "बाजार, कॅल्क्युलेटर, ट्रॅकर आणि AI आर्थिक मार्गदर्शन",
    overviewTitle = "आजचा आर्थिक आढावा",
    liveMarketTitle = "लाइव्ह शेअर बाजार ग्राफ",
    financeNewsTitle = "आर्थिक बातम्या",
    quickToolsTitle = "झटपट टूल्स",
    allCategoriesTitle = "सर्व वित्त विभाग",
    searchToolsHint = "कोणतेही वित्त टूल, कॅल्क्युलेटर किंवा दर शोधा...",
    refreshLabel = "रिफ्रेश",
    updatedPrefix = "अपडेट",
    sourcePrefix = "स्रोत",
    delayedNotice = "बाजार डेटा थोडा उशिरा येऊ शकतो. व्यवहारापूर्वी अधिकृत स्रोत तपासा.",
    noLiveDataFallback = "लाइव्ह डेटा सध्या उपलब्ध नाही. नेटवर्क तपासून रिफ्रेश दाबा.",
    quickCalendar = "वित्त कॅलेंडर",
    quickCalendarSub = "RBI व कर तारखा",
    quickAlerts = "किंमत अलर्ट",
    quickAlertsSub = "शेअर्स, सोने व चलन",
    quickLearning = "दैनंदिन शिक्षण",
    quickLearningSub = "दररोज 1 नवी संकल्पना",
    quickCompare = "गुंतवणूक तुलना",
    quickCompareSub = "FD, RD, SIP, PPF, NSC",
    catInvestmentWealth = "गुंतवणूक आणि संपत्ती",
    catBankingCredit = "बँकिंग आणि कर्ज",
    catAdvancedFinance = "प्रगत वित्त",
    catLiveInfo = "लाइव्ह आर्थिक माहिती",
    catAiTools = "AI वित्त टूल्स",
    catCalculators = "वित्त कॅल्क्युलेटर",
    compareInvestmentsTitle = "गुंतवणूक तुलना",
    guaranteedLabel = "हमी दिलेला दर (सरकार/बँक)",
    marketLinkedLabel = "बाजार आधारित अंदाज (हमी नाही)",
    disclaimerShort = "हे केवळ अंदाजित गणित आहे. बाजार आधारित परताव्याची हमी नसते.",
    calculateBtn = "गणना करा",
    resetBtn = "रीसेट",
    addBtn = "जोडा",
    retryBtn = "पुन्हा प्रयत्न करा",
    openArticleBtn = "मूळ बातमी वाचा",
    openSourceBtn = "अधिकृत स्रोत",
    guestLocalBanner = "अतिथी मोड: फक्त या डिव्हाइसवर जतन."
)

private val FinanceEs = FinanceEn.copy(
    navFinance = "Finanzas", deptTitle = "Departamento de Finanzas",
    overviewTitle = "Resumen financiero de hoy", liveMarketTitle = "Gráfico del mercado en vivo",
    financeNewsTitle = "Noticias financieras", quickToolsTitle = "Herramientas rápidas",
    allCategoriesTitle = "Todas las categorías financieras", refreshLabel = "Actualizar",
    compareInvestmentsTitle = "Comparación de inversiones",
    catInvestmentWealth = "Inversión y patrimonio", catBankingCredit = "Banca y crédito",
    catAdvancedFinance = "Finanzas avanzadas", catLiveInfo = "Información financiera en vivo",
    catAiTools = "Herramientas financieras IA", catCalculators = "Calculadoras financieras",
    calculateBtn = "Calcular", resetBtn = "Restablecer", addBtn = "Añadir", retryBtn = "Reintentar"
)

private val FinanceFr = FinanceEn.copy(
    navFinance = "Finance", deptTitle = "Département Finance",
    overviewTitle = "Aperçu financier du jour", liveMarketTitle = "Graphique boursier en direct",
    financeNewsTitle = "Actualités financières", quickToolsTitle = "Outils rapides",
    allCategoriesTitle = "Toutes les catégories financières", refreshLabel = "Actualiser",
    compareInvestmentsTitle = "Comparaison d'investissements",
    catInvestmentWealth = "Investissement & patrimoine", catBankingCredit = "Banque & crédit",
    catAdvancedFinance = "Finance avancée", catLiveInfo = "Informations financières en direct",
    catAiTools = "Outils IA Finance", catCalculators = "Calculatrices financières",
    calculateBtn = "Calculer", resetBtn = "Réinitialiser", addBtn = "Ajouter", retryBtn = "Réessayer"
)

private val FinanceDe = FinanceEn.copy(
    navFinance = "Finanzen", deptTitle = "Finanzabteilung",
    overviewTitle = "Finanzüberblick heute", liveMarketTitle = "Live-Börsengrafik",
    financeNewsTitle = "Finanznachrichten", quickToolsTitle = "Schnellwerkzeuge",
    allCategoriesTitle = "Alle Finanzkategorien", refreshLabel = "Aktualisieren",
    compareInvestmentsTitle = "Anlagevergleich",
    catInvestmentWealth = "Investment & Vermögen", catBankingCredit = "Banking & Kredit",
    catAdvancedFinance = "Erweiterte Finanzen", catLiveInfo = "Live-Finanzinfos",
    catAiTools = "KI-Finanztools", catCalculators = "Finanzrechner",
    calculateBtn = "Berechnen", resetBtn = "Zurücksetzen", addBtn = "Hinzufügen", retryBtn = "Erneut versuchen"
)

private val FinanceAr = FinanceEn.copy(
    navFinance = "المالية", deptTitle = "قسم المالية",
    overviewTitle = "الملخص المالي اليوم", liveMarketTitle = "مخطط السوق المباشر",
    financeNewsTitle = "أخبار المال والاقتصاد", quickToolsTitle = "أدوات سريعة",
    allCategoriesTitle = "جميع فئات المالية", refreshLabel = "تحديث",
    compareInvestmentsTitle = "مقارنة الاستثمارات",
    catInvestmentWealth = "الاستثمار والثروة", catBankingCredit = "البنوك والائتمان",
    catAdvancedFinance = "المالية المتقدمة", catLiveInfo = "معلومات مالية مباشرة",
    catAiTools = "أدوات الذكاء المالي", catCalculators = "حاسبات مالية",
    calculateBtn = "احسب", resetBtn = "إعادة ضبط", addBtn = "إضافة", retryBtn = "إعادة المحاولة"
)

private val FinancePt = FinanceEn.copy(
    navFinance = "Finanças", deptTitle = "Departamento Financeiro",
    overviewTitle = "Visão financeira de hoje", liveMarketTitle = "Gráfico do mercado ao vivo",
    financeNewsTitle = "Notícias financeiras", quickToolsTitle = "Ferramentas rápidas",
    allCategoriesTitle = "Todas as categorias financeiras", refreshLabel = "Atualizar",
    calculateBtn = "Calcular", resetBtn = "Limpar", addBtn = "Adicionar", retryBtn = "Tentar novamente"
)

fun onboardingStringsFor(code: String): OnboardingStrings = when (code.uppercase()) {
    "HI" -> OnboardingHi
    "MR" -> OnboardingMr
    "ES" -> OnboardingEs
    "FR" -> OnboardingFr
    "DE" -> OnboardingDe
    "AR" -> OnboardingAr
    "PT" -> OnboardingPt
    else -> OnboardingEn
}

fun financeStringsFor(code: String): FinanceStrings = when (code.uppercase()) {
    "HI" -> FinanceHi
    "MR" -> FinanceMr
    "ES" -> FinanceEs
    "FR" -> FinanceFr
    "DE" -> FinanceDe
    "AR" -> FinanceAr
    "PT" -> FinancePt
    else -> FinanceEn
}

/**
 * Translates core DecidelyStrings into additional global languages beyond EN/HI/MR
 * while keeping every key non-empty and falling back cleanly to English when needed.
 */
fun globalDecidelyStringsFor(code: String): DecidelyStrings {
    val upper = code.uppercase()
    if (upper == "EN") return stringsFor(com.example.model.AppLanguage.EN)
    if (upper == "HI") return stringsFor(com.example.model.AppLanguage.HI)
    if (upper == "MR") return stringsFor(com.example.model.AppLanguage.MR)
    val base = stringsFor(com.example.model.AppLanguage.EN)
    return when (upper) {
        "ES" -> base.copy(
            navHome = "Inicio", navCategories = "Categorías", navHistory = "Historial", navSettings = "Ajustes",
            navCompare = "Comparar", navCalculators = "Herramientas", navGuides = "Guías", navProfile = "Perfil",
            welcomeTitle = "¡Hola! ¿En qué te ayudamos hoy?", welcomeSubtitle = "Compara opciones y decide mejor.",
            homeSearchPlaceholder = "¿Qué quieres saber?", exploreCategories = "Explorar categorías",
            popularTools = "Herramientas populares", askAiHeading = "Preguntar a IA",
            languageLabel = "Idioma", currencyLabel = "Moneda", appearanceLabel = "Apariencia",
            signOut = "Cerrar sesión", cancelLabel = "Cancelar", saveLabel = "Guardar", deleteLabel = "Eliminar"
        )
        "FR" -> base.copy(
            navHome = "Accueil", navCategories = "Catégories", navHistory = "Historique", navSettings = "Réglages",
            navCompare = "Comparer", navCalculators = "Outils", navGuides = "Guides", navProfile = "Profil",
            welcomeTitle = "Bonjour ! Comment pouvons-nous vous aider ?", welcomeSubtitle = "Comparez et décidez mieux.",
            homeSearchPlaceholder = "Que souhaitez-vous savoir ?", exploreCategories = "Explorer les catégories",
            popularTools = "Outils populaires", askAiHeading = "Demander à l'IA",
            languageLabel = "Langue", currencyLabel = "Devise", appearanceLabel = "Apparence",
            signOut = "Déconnexion", cancelLabel = "Annuler", saveLabel = "Enregistrer", deleteLabel = "Supprimer"
        )
        "DE" -> base.copy(
            navHome = "Start", navCategories = "Kategorien", navHistory = "Verlauf", navSettings = "Einstellungen",
            navCompare = "Vergleich", navCalculators = "Rechner", navGuides = "Ratgeber", navProfile = "Profil",
            welcomeTitle = "Hallo! Wobei können wir helfen?", welcomeSubtitle = "Optionen vergleichen & klug entscheiden.",
            homeSearchPlaceholder = "Was möchten Sie wissen?", exploreCategories = "Kategorien entdecken",
            popularTools = "Beliebte Tools", askAiHeading = "KI fragen",
            languageLabel = "Sprache", currencyLabel = "Währung", appearanceLabel = "Darstellung",
            signOut = "Abmelden", cancelLabel = "Abbrechen", saveLabel = "Speichern", deleteLabel = "Löschen"
        )
        "AR" -> base.copy(
            navHome = "الرئيسية", navCategories = "الفئات", navHistory = "السجل", navSettings = "الإعدادات",
            navCompare = "مقارنة", navCalculators = "الأدوات", navGuides = "الأدلة", navProfile = "الملف",
            welcomeTitle = "مرحبًا! كيف يمكننا مساعدتك؟", welcomeSubtitle = "قارن الخيارات واتخذ قرارات أذكى.",
            homeSearchPlaceholder = "ماذا تريد أن تعرف؟", exploreCategories = "استكشف الفئات",
            popularTools = "الأدوات الشائعة", askAiHeading = "اسأل الذكاء الاصطناعي",
            languageLabel = "اللغة", currencyLabel = "العملة", appearanceLabel = "المظهر",
            signOut = "تسجيل الخروج", cancelLabel = "إلغاء", saveLabel = "حفظ", deleteLabel = "حذف"
        )
        "PT" -> base.copy(
            navHome = "Início", navCategories = "Categorias", navHistory = "Histórico", navSettings = "Ajustes",
            navCompare = "Comparar", navCalculators = "Ferramentas", navGuides = "Guias", navProfile = "Perfil",
            welcomeTitle = "Olá! Como podemos ajudar?", welcomeSubtitle = "Compare opções e decida melhor.",
            languageLabel = "Idioma", currencyLabel = "Moeda", appearanceLabel = "Aparência",
            signOut = "Sair", cancelLabel = "Cancelar", saveLabel = "Salvar", deleteLabel = "Excluir"
        )
        else -> base
    }
}

val LocalOnboardingStrings = compositionLocalOf { OnboardingEn }
val LocalFinanceStrings = compositionLocalOf { FinanceEn }
val LocalLanguageCode = compositionLocalOf { "EN" }
