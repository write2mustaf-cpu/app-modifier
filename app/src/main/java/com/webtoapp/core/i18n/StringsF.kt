package com.webtoapp.core.i18n

object StringsF {

    val splashLogoTitle: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "启动画面标志"
        AppLanguage.ENGLISH -> "Splash logo"
        AppLanguage.ARABIC -> "شعار شاشة البداية"
        AppLanguage.PORTUGUESE -> "Logotipo da tela inicial"
        AppLanguage.SPANISH -> "Logotipo de la pantalla de inicio"
        AppLanguage.FRENCH -> "Logo de l'écran de démarrage"
        AppLanguage.GERMAN -> "Startbildschirm-Logo"
        AppLanguage.RUSSIAN -> "Логотип заставки"
        AppLanguage.JAPANESE -> "スプラッシュのロゴ"
        AppLanguage.KOREAN -> "스플래시 로고"
    }

    val splashLogoPick: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "选择标志"
        AppLanguage.ENGLISH -> "Choose logo"
        AppLanguage.ARABIC -> "اختيار شعار"
        AppLanguage.PORTUGUESE -> "Escolher logotipo"
        AppLanguage.SPANISH -> "Elegir logotipo"
        AppLanguage.FRENCH -> "Choisir un logo"
        AppLanguage.GERMAN -> "Logo auswählen"
        AppLanguage.RUSSIAN -> "Выбрать логотип"
        AppLanguage.JAPANESE -> "ロゴを選択"
        AppLanguage.KOREAN -> "로고 선택"
    }

    val splashLogoReplace: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "更换标志"
        AppLanguage.ENGLISH -> "Replace logo"
        AppLanguage.ARABIC -> "تغيير الشعار"
        AppLanguage.PORTUGUESE -> "Substituir logotipo"
        AppLanguage.SPANISH -> "Cambiar logotipo"
        AppLanguage.FRENCH -> "Remplacer le logo"
        AppLanguage.GERMAN -> "Logo ersetzen"
        AppLanguage.RUSSIAN -> "Заменить логотип"
        AppLanguage.JAPANESE -> "ロゴを変更"
        AppLanguage.KOREAN -> "로고 교체"
    }

    val splashLogoRemove: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "移除标志"
        AppLanguage.ENGLISH -> "Remove logo"
        AppLanguage.ARABIC -> "إزالة الشعار"
        AppLanguage.PORTUGUESE -> "Remover logotipo"
        AppLanguage.SPANISH -> "Quitar logotipo"
        AppLanguage.FRENCH -> "Retirer le logo"
        AppLanguage.GERMAN -> "Logo entfernen"
        AppLanguage.RUSSIAN -> "Удалить логотип"
        AppLanguage.JAPANESE -> "ロゴを削除"
        AppLanguage.KOREAN -> "로고 제거"
    }

    val splashLogoPositionTitle: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "标志位置"
        AppLanguage.ENGLISH -> "Logo position"
        AppLanguage.ARABIC -> "موضع الشعار"
        AppLanguage.PORTUGUESE -> "Posição do logotipo"
        AppLanguage.SPANISH -> "Posición del logotipo"
        AppLanguage.FRENCH -> "Position du logo"
        AppLanguage.GERMAN -> "Logo-Position"
        AppLanguage.RUSSIAN -> "Положение логотипа"
        AppLanguage.JAPANESE -> "ロゴの位置"
        AppLanguage.KOREAN -> "로고 위치"
    }

    val splashLogoPositionTop: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "顶部"
        AppLanguage.ENGLISH -> "Top"
        AppLanguage.ARABIC -> "أعلى"
        AppLanguage.PORTUGUESE -> "Topo"
        AppLanguage.SPANISH -> "Arriba"
        AppLanguage.FRENCH -> "Haut"
        AppLanguage.GERMAN -> "Oben"
        AppLanguage.RUSSIAN -> "Сверху"
        AppLanguage.JAPANESE -> "上"
        AppLanguage.KOREAN -> "위"
    }

    val splashLogoPositionCenter: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "中间"
        AppLanguage.ENGLISH -> "Center"
        AppLanguage.ARABIC -> "وسط"
        AppLanguage.PORTUGUESE -> "Centro"
        AppLanguage.SPANISH -> "Centro"
        AppLanguage.FRENCH -> "Centre"
        AppLanguage.GERMAN -> "Mitte"
        AppLanguage.RUSSIAN -> "По центру"
        AppLanguage.JAPANESE -> "中央"
        AppLanguage.KOREAN -> "가운데"
    }

    val splashLogoPositionBottom: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "底部"
        AppLanguage.ENGLISH -> "Bottom"
        AppLanguage.ARABIC -> "أسفل"
        AppLanguage.PORTUGUESE -> "Fundo"
        AppLanguage.SPANISH -> "Abajo"
        AppLanguage.FRENCH -> "Bas"
        AppLanguage.GERMAN -> "Unten"
        AppLanguage.RUSSIAN -> "Снизу"
        AppLanguage.JAPANESE -> "下"
        AppLanguage.KOREAN -> "아래"
    }

    val splashLogoSize: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "标志大小"
        AppLanguage.ENGLISH -> "Logo size"
        AppLanguage.ARABIC -> "حجم الشعار"
        AppLanguage.PORTUGUESE -> "Tamanho do logotipo"
        AppLanguage.SPANISH -> "Tamaño del logotipo"
        AppLanguage.FRENCH -> "Taille du logo"
        AppLanguage.GERMAN -> "Logo-Größe"
        AppLanguage.RUSSIAN -> "Размер логотипа"
        AppLanguage.JAPANESE -> "ロゴのサイズ"
        AppLanguage.KOREAN -> "로고 크기"
    }

    val splashStyleTitle: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "闪屏样式"
        AppLanguage.ENGLISH -> "Splash style"
        AppLanguage.ARABIC -> "نمط شاشة البداية"
        AppLanguage.PORTUGUESE -> "Estilo da tela inicial"
        AppLanguage.SPANISH -> "Estilo de la pantalla de inicio"
        AppLanguage.FRENCH -> "Style de l'écran de démarrage"
        AppLanguage.GERMAN -> "Startbildschirm-Stil"
        AppLanguage.RUSSIAN -> "Стиль заставки"
        AppLanguage.JAPANESE -> "スプラッシュのスタイル"
        AppLanguage.KOREAN -> "스플래시 스타일"
    }

    val splashBackgroundColor: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "背景颜色"
        AppLanguage.ENGLISH -> "Background"
        AppLanguage.ARABIC -> "الخلفية"
        AppLanguage.PORTUGUESE -> "Fundo"
        AppLanguage.SPANISH -> "Fondo"
        AppLanguage.FRENCH -> "Arrière-plan"
        AppLanguage.GERMAN -> "Hintergrund"
        AppLanguage.RUSSIAN -> "Фон"
        AppLanguage.JAPANESE -> "背景"
        AppLanguage.KOREAN -> "배경"
    }

    val splashGradientEnd: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "渐变结束色"
        AppLanguage.ENGLISH -> "Gradient end"
        AppLanguage.ARABIC -> "نهاية التدرج"
        AppLanguage.PORTUGUESE -> "Fim do degradê"
        AppLanguage.SPANISH -> "Fin del degradado"
        AppLanguage.FRENCH -> "Fin du dégradé"
        AppLanguage.GERMAN -> "Verlaufsende"
        AppLanguage.RUSSIAN -> "Конец градиента"
        AppLanguage.JAPANESE -> "グラデーション終了"
        AppLanguage.KOREAN -> "그라데이션 끝"
    }

    val splashColorReset: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "恢复默认黑色"
        AppLanguage.ENGLISH -> "Reset to black"
        AppLanguage.ARABIC -> "إعادة الضبط إلى الأسود"
        AppLanguage.PORTUGUESE -> "Redefinir para preto"
        AppLanguage.SPANISH -> "Restablecer a negro"
        AppLanguage.FRENCH -> "Réinitialiser en noir"
        AppLanguage.GERMAN -> "Auf Schwarz zurücksetzen"
        AppLanguage.RUSSIAN -> "Сбросить на чёрный"
        AppLanguage.JAPANESE -> "黒に戻す"
        AppLanguage.KOREAN -> "검정으로 초기화"
    }

    val splashCaptionLabel: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "底部文字"
        AppLanguage.ENGLISH -> "Caption text"
        AppLanguage.ARABIC -> "نص أسفل الشاشة"
        AppLanguage.PORTUGUESE -> "Texto de legenda"
        AppLanguage.SPANISH -> "Texto inferior"
        AppLanguage.FRENCH -> "Texte de légende"
        AppLanguage.GERMAN -> "Beschriftungstext"
        AppLanguage.RUSSIAN -> "Текст подписи"
        AppLanguage.JAPANESE -> "キャプション"
        AppLanguage.KOREAN -> "캡션 텍스트"
    }

    val splashCaptionHint: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "例如：欢迎使用"
        AppLanguage.ENGLISH -> "e.g. Welcome"
        AppLanguage.ARABIC -> "مثال: مرحبًا بك"
        AppLanguage.PORTUGUESE -> "ex.: Bem-vindo"
        AppLanguage.SPANISH -> "p. ej.: Bienvenido"
        AppLanguage.FRENCH -> "ex. : Bienvenue"
        AppLanguage.GERMAN -> "z. B.: Willkommen"
        AppLanguage.RUSSIAN -> "напр. Добро пожаловать"
        AppLanguage.JAPANESE -> "例：ようこそ"
        AppLanguage.KOREAN -> "예: 환영합니다"
    }

    val splashSkipLabel: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "跳过按钮文字"
        AppLanguage.ENGLISH -> "Skip label"
        AppLanguage.ARABIC -> "نص زر التخطي"
        AppLanguage.PORTUGUESE -> "Texto de pular"
        AppLanguage.SPANISH -> "Texto de omitir"
        AppLanguage.FRENCH -> "Texte d'ignorer"
        AppLanguage.GERMAN -> "Überspringen-Text"
        AppLanguage.RUSSIAN -> "Текст «Пропустить»"
        AppLanguage.JAPANESE -> "スキップの文字"
        AppLanguage.KOREAN -> "건너뛰기 문구"
    }

    val splashSkipHint: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "例如：跳过"
        AppLanguage.ENGLISH -> "e.g. Skip"
        AppLanguage.ARABIC -> "مثال: تخطي"
        AppLanguage.PORTUGUESE -> "ex.: Pular"
        AppLanguage.SPANISH -> "p. ej.: Omitir"
        AppLanguage.FRENCH -> "ex. : Ignorer"
        AppLanguage.GERMAN -> "z. B.: Überspringen"
        AppLanguage.RUSSIAN -> "напр. Пропустить"
        AppLanguage.JAPANESE -> "例：スキップ"
        AppLanguage.KOREAN -> "예: 건너뛰기"
    }

    val popupOncePerDay: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "每天只显示一次"
        AppLanguage.ENGLISH -> "Once per day"
        AppLanguage.ARABIC -> "مرة واحدة يوميًا"
        AppLanguage.PORTUGUESE -> "Uma vez por dia"
        AppLanguage.SPANISH -> "Una vez al día"
        AppLanguage.FRENCH -> "Une fois par jour"
        AppLanguage.GERMAN -> "Einmal pro Tag"
        AppLanguage.RUSSIAN -> "Раз в день"
        AppLanguage.JAPANESE -> "1日1回"
        AppLanguage.KOREAN -> "하루 한 번"
    }

    val popupOncePerDayHint: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "弹窗每天最多显示一次"
        AppLanguage.ENGLISH -> "Shows at most once per calendar day"
        AppLanguage.ARABIC -> "لن يظهر الإعلان أكثر من مرة في اليوم نفسه"
        AppLanguage.PORTUGUESE -> "Mostra no máximo uma vez por dia"
        AppLanguage.SPANISH -> "Se muestra como máximo una vez al día"
        AppLanguage.FRENCH -> "Affiche au plus une fois par jour"
        AppLanguage.GERMAN -> "Höchstens einmal pro Kalendertag"
        AppLanguage.RUSSIAN -> "Не чаще одного раза в календарный день"
        AppLanguage.JAPANESE -> "暦日ごとに最大1回表示します"
        AppLanguage.KOREAN -> "하루에 한 번만 표시합니다"
    }

    val popupMinLaunches: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "至少启动次数"
        AppLanguage.ENGLISH -> "Show after launches"
        AppLanguage.ARABIC -> "لا يظهر قبل عدد الإطلاقات"
        AppLanguage.PORTUGUESE -> "Mostrar após aberturas"
        AppLanguage.SPANISH -> "Mostrar tras aperturas"
        AppLanguage.FRENCH -> "Afficher après ouvertures"
        AppLanguage.GERMAN -> "Erst nach Starts anzeigen"
        AppLanguage.RUSSIAN -> "Показывать после запусков"
        AppLanguage.JAPANESE -> "起動回数後に表示"
        AppLanguage.KOREAN -> "실행 횟수 이후 표시"
    }

    val activationPolicyTitle: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "激活策略"
        AppLanguage.ENGLISH -> "Activation policy"
        AppLanguage.ARABIC -> "سياسة التفعيل"
        AppLanguage.PORTUGUESE -> "Política de ativação"
        AppLanguage.SPANISH -> "Política de activación"
        AppLanguage.FRENCH -> "Politique d'activation"
        AppLanguage.GERMAN -> "Aktivierungsrichtlinie"
        AppLanguage.RUSSIAN -> "Политика активации"
        AppLanguage.JAPANESE -> "アクティベーション方針"
        AppLanguage.KOREAN -> "활성화 정책"
    }

    val activationRemainingFormat: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "剩余 %1\$d 天 %2\$d 小时"
        AppLanguage.ENGLISH -> "%1\$d days %2\$d hours left"
        AppLanguage.ARABIC -> "المتبقي: %1\$d يوم و%2\$d ساعة"
        AppLanguage.PORTUGUESE -> "Restam %1\$d dias e %2\$d horas"
        AppLanguage.SPANISH -> "Quedan %1\$d días y %2\$d horas"
        AppLanguage.FRENCH -> "Il reste %1\$d jours et %2\$d heures"
        AppLanguage.GERMAN -> "Noch %1\$d Tage und %2\$d Stunden"
        AppLanguage.RUSSIAN -> "Осталось %1\$d дн. %2\$d ч."
        AppLanguage.JAPANESE -> "残り %1\$d 日 %2\$d 時間"
        AppLanguage.KOREAN -> "%1\$d일 %2\$d시간 남음"
    }

    val activationTrialDays: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "免费试用天数"
        AppLanguage.ENGLISH -> "Free trial days"
        AppLanguage.ARABIC -> "أيام التجربة المجانية"
        AppLanguage.PORTUGUESE -> "Dias de teste"
        AppLanguage.SPANISH -> "Días de prueba"
        AppLanguage.FRENCH -> "Jours d'essai"
        AppLanguage.GERMAN -> "Testtage"
        AppLanguage.RUSSIAN -> "Дни пробного периода"
        AppLanguage.JAPANESE -> "無料トライアル日数"
        AppLanguage.KOREAN -> "무료 체험 일수"
    }

    val activationTrialDaysHint: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "首次启动后该天数内无需激活码，之后需要输入。0 = 不提供试用"
        AppLanguage.ENGLISH -> "The app runs without a code for this many days from first launch, then asks for one. 0 = no trial"
        AppLanguage.ARABIC -> "يعمل التطبيق دون رمز لهذه المدة من أول تشغيل، ثم يُطلب الرمز. 0 = بلا تجربة"
        AppLanguage.PORTUGUESE -> "O app funciona sem código por esses dias desde a primeira abertura, depois pede um. 0 = sem teste"
        AppLanguage.SPANISH -> "La app funciona sin código esos días desde el primer inicio y luego lo pide. 0 = sin prueba"
        AppLanguage.FRENCH -> "L'app fonctionne sans code pendant ces jours depuis le premier lancement, puis le demande. 0 = pas d'essai"
        AppLanguage.GERMAN -> "Die App läuft ab dem ersten Start so viele Tage ohne Code und fragt danach. 0 = kein Test"
        AppLanguage.RUSSIAN -> "Приложение работает без кода столько дней с первого запуска, затем запросит его. 0 = без пробного периода"
        AppLanguage.JAPANESE -> "初回起動からこの日数だけコードなしで動作し、その後コードを要求します。0 = トライアルなし"
        AppLanguage.KOREAN -> "첫 실행 후 이 일수만큼 코드 없이 동작하고 이후 코드를 요구합니다. 0 = 체험 없음"
    }

    val activationValidDays: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "激活有效天数"
        AppLanguage.ENGLISH -> "Activation valid days"
        AppLanguage.ARABIC -> "صلاحية التفعيل بالأيام"
        AppLanguage.PORTUGUESE -> "Dias de validade"
        AppLanguage.SPANISH -> "Días de validez"
        AppLanguage.FRENCH -> "Jours de validité"
        AppLanguage.GERMAN -> "Gültigkeitstage"
        AppLanguage.RUSSIAN -> "Дни действия"
        AppLanguage.JAPANESE -> "有効日数"
        AppLanguage.KOREAN -> "유효 일수"
    }

    val activationValidDaysHint: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "激活后可使用该天数，之后需要新的激活码。0 = 永久"
        AppLanguage.ENGLISH -> "After activation the app works this long, then asks for a new code. 0 = permanent"
        AppLanguage.ARABIC -> "بعد التفعيل يعمل التطبيق هذه المدة ثم يطلب رمزًا جديدًا. 0 = دائم"
        AppLanguage.PORTUGUESE -> "Após ativar, o app funciona por esses dias e depois pede um novo código. 0 = permanente"
        AppLanguage.SPANISH -> "Tras activar, la app funciona esos días y luego pide un código nuevo. 0 = permanente"
        AppLanguage.FRENCH -> "Après activation, l'app fonctionne ces jours puis demande un nouveau code. 0 = permanent"
        AppLanguage.GERMAN -> "Nach der Aktivierung läuft die App so viele Tage und fragt dann nach einem neuen Code. 0 = dauerhaft"
        AppLanguage.RUSSIAN -> "После активации приложение работает столько дней, затем запросит новый код. 0 = навсегда"
        AppLanguage.JAPANESE -> "有効化後この日数動作し、その後新しいコードを要求します。0 = 永久"
        AppLanguage.KOREAN -> "활성화 후 이 일수만큼 동작하고 이후 새 코드를 요구합니다. 0 = 영구"
    }

    val presetTitle: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "配置预设"
        AppLanguage.ENGLISH -> "Configuration preset"
        AppLanguage.ARABIC -> "قالب الإعدادات"
        AppLanguage.PORTUGUESE -> "Predefinição de configuração"
        AppLanguage.SPANISH -> "Preajuste de configuración"
        AppLanguage.FRENCH -> "Préréglage de configuration"
        AppLanguage.GERMAN -> "Konfigurationsvorlage"
        AppLanguage.RUSSIAN -> "Шаблон настроек"
        AppLanguage.JAPANESE -> "設定プリセット"
        AppLanguage.KOREAN -> "설정 프리셋"
    }

    val presetHint: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "导出当前设置（激活、公告、启动画面）为文件，在另一个应用或设备上导入。图片和视频文件不包含在内。"
        AppLanguage.ENGLISH -> "Export the current settings (activation, announcement, splash) to a file and import them in another app or device. Image and video files are not included."
        AppLanguage.ARABIC -> "صدّر الإعدادات الحالية (التفعيل، الإعلان، شاشة البداية) إلى ملف واستوردها في تطبيق أو جهاز آخر. لا تُضمَّن ملفات الصور والفيديو."
        AppLanguage.PORTUGUESE -> "Exporte as configurações atuais (ativação, anúncio, tela inicial) para um arquivo e importe em outro app ou dispositivo. Imagens e vídeos não são incluídos."
        AppLanguage.SPANISH -> "Exporta los ajustes actuales (activación, anuncio, pantalla de inicio) a un archivo e impórtalos en otra app o dispositivo. Las imágenes y videos no se incluyen."
        AppLanguage.FRENCH -> "Exportez les réglages actuels (activation, annonce, écran de démarrage) dans un fichier et importez-les dans une autre app ou un autre appareil. Les images et vidéos ne sont pas incluses."
        AppLanguage.GERMAN -> "Exportiere die aktuellen Einstellungen (Aktivierung, Ankündigung, Startbildschirm) in eine Datei und importiere sie in einer anderen App oder auf einem anderen Gerät. Bilder und Videos sind nicht enthalten."
        AppLanguage.RUSSIAN -> "Экспортируйте текущие настройки (активация, объявление, заставка) в файл и импортируйте их в другом приложении или на другом устройстве. Изображения и видео не включаются."
        AppLanguage.JAPANESE -> "現在の設定（アクティベーション、お知らせ、スプラッシュ）をファイルに書き出し、別のアプリや端末で読み込みます。画像と動画は含まれません。"
        AppLanguage.KOREAN -> "현재 설정(활성화, 공지, 스플래시)을 파일로 내보내 다른 앱이나 기기에서 불러옵니다. 이미지와 동영상은 포함되지 않습니다."
    }

    val presetExport: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "导出设置"
        AppLanguage.ENGLISH -> "Export settings"
        AppLanguage.ARABIC -> "تصدير الإعدادات"
        AppLanguage.PORTUGUESE -> "Exportar configurações"
        AppLanguage.SPANISH -> "Exportar ajustes"
        AppLanguage.FRENCH -> "Exporter les réglages"
        AppLanguage.GERMAN -> "Einstellungen exportieren"
        AppLanguage.RUSSIAN -> "Экспорт настроек"
        AppLanguage.JAPANESE -> "設定を書き出す"
        AppLanguage.KOREAN -> "설정 내보내기"
    }

    val presetImport: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "导入设置"
        AppLanguage.ENGLISH -> "Import settings"
        AppLanguage.ARABIC -> "استيراد الإعدادات"
        AppLanguage.PORTUGUESE -> "Importar configurações"
        AppLanguage.SPANISH -> "Importar ajustes"
        AppLanguage.FRENCH -> "Importer les réglages"
        AppLanguage.GERMAN -> "Einstellungen importieren"
        AppLanguage.RUSSIAN -> "Импорт настроек"
        AppLanguage.JAPANESE -> "設定を読み込む"
        AppLanguage.KOREAN -> "설정 가져오기"
    }

    val presetExported: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "文件已导出。"
        AppLanguage.ENGLISH -> "The file was exported."
        AppLanguage.ARABIC -> "تم تصدير الملف."
        AppLanguage.PORTUGUESE -> "Arquivo exportado."
        AppLanguage.SPANISH -> "Archivo exportado."
        AppLanguage.FRENCH -> "Fichier exporté."
        AppLanguage.GERMAN -> "Datei exportiert."
        AppLanguage.RUSSIAN -> "Файл экспортирован."
        AppLanguage.JAPANESE -> "ファイルを書き出しました。"
        AppLanguage.KOREAN -> "파일을 내보냈습니다."
    }

    val presetExportFailed: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "无法导出文件。"
        AppLanguage.ENGLISH -> "Could not export the file."
        AppLanguage.ARABIC -> "تعذّر تصدير الملف."
        AppLanguage.PORTUGUESE -> "Não foi possível exportar."
        AppLanguage.SPANISH -> "No se pudo exportar."
        AppLanguage.FRENCH -> "Impossible d'exporter le fichier."
        AppLanguage.GERMAN -> "Datei konnte nicht exportiert werden."
        AppLanguage.RUSSIAN -> "Не удалось экспортировать файл."
        AppLanguage.JAPANESE -> "書き出しに失敗しました。"
        AppLanguage.KOREAN -> "내보내지 못했습니다."
    }

    val presetImported: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "设置已导入。"
        AppLanguage.ENGLISH -> "Settings imported."
        AppLanguage.ARABIC -> "تم استيراد الإعدادات."
        AppLanguage.PORTUGUESE -> "Configurações importadas."
        AppLanguage.SPANISH -> "Ajustes importados."
        AppLanguage.FRENCH -> "Réglages importés."
        AppLanguage.GERMAN -> "Einstellungen importiert."
        AppLanguage.RUSSIAN -> "Настройки импортированы."
        AppLanguage.JAPANESE -> "設定を読み込みました。"
        AppLanguage.KOREAN -> "설정을 가져왔습니다."
    }

    val presetInvalid: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "文件无效或不是设置文件。"
        AppLanguage.ENGLISH -> "The file is not a valid settings file."
        AppLanguage.ARABIC -> "الملف غير صالح أو ليس ملف إعدادات."
        AppLanguage.PORTUGUESE -> "O arquivo não é um arquivo de configurações válido."
        AppLanguage.SPANISH -> "El archivo no es un archivo de ajustes válido."
        AppLanguage.FRENCH -> "Le fichier n'est pas un fichier de réglages valide."
        AppLanguage.GERMAN -> "Die Datei ist keine gültige Einstellungsdatei."
        AppLanguage.RUSSIAN -> "Файл не является корректным файлом настроек."
        AppLanguage.JAPANESE -> "有効な設定ファイルではありません。"
        AppLanguage.KOREAN -> "유효한 설정 파일이 아닙니다."
    }

    val reviewTitle: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "构建前检查"
        AppLanguage.ENGLISH -> "Review before build"
        AppLanguage.ARABIC -> "مراجعة قبل البناء"
        AppLanguage.PORTUGUESE -> "Revisão antes de compilar"
        AppLanguage.SPANISH -> "Revisión antes de compilar"
        AppLanguage.FRENCH -> "Vérification avant compilation"
        AppLanguage.GERMAN -> "Prüfung vor dem Bau"
        AppLanguage.RUSSIAN -> "Проверка перед сборкой"
        AppLanguage.JAPANESE -> "ビルド前の確認"
        AppLanguage.KOREAN -> "빌드 전 검토"
    }

    val reviewOk: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "所有设置正常，可以构建"
        AppLanguage.ENGLISH -> "All settings are valid and ready to build"
        AppLanguage.ARABIC -> "كل الإعدادات سليمة وجاهزة للبناء"
        AppLanguage.PORTUGUESE -> "Todas as configurações estão válidas e prontas"
        AppLanguage.SPANISH -> "Toda la configuración es válida y está lista"
        AppLanguage.FRENCH -> "Tous les réglages sont valides et prêts"
        AppLanguage.GERMAN -> "Alle Einstellungen sind gültig und bereit"
        AppLanguage.RUSSIAN -> "Все настройки корректны и готовы"
        AppLanguage.JAPANESE -> "設定はすべて有効でビルドできます"
        AppLanguage.KOREAN -> "모든 설정이 유효하며 빌드할 준비가 되었습니다"
    }

    val reviewIssueNameMissing: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "需要填写应用名称"
        AppLanguage.ENGLISH -> "App name is required"
        AppLanguage.ARABIC -> "اسم التطبيق مطلوب"
        AppLanguage.PORTUGUESE -> "O nome do app é obrigatório"
        AppLanguage.SPANISH -> "El nombre de la app es obligatorio"
        AppLanguage.FRENCH -> "Le nom de l'app est requis"
        AppLanguage.GERMAN -> "App-Name ist erforderlich"
        AppLanguage.RUSSIAN -> "Требуется имя приложения"
        AppLanguage.JAPANESE -> "アプリ名が必要です"
        AppLanguage.KOREAN -> "앱 이름이 필요합니다"
    }

    val reviewIssuePackageInvalid: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "包名格式无效"
        AppLanguage.ENGLISH -> "Package name is invalid"
        AppLanguage.ARABIC -> "اسم الحزمة غير صالح"
        AppLanguage.PORTUGUESE -> "Nome do pacote inválido"
        AppLanguage.SPANISH -> "Nombre de paquete no válido"
        AppLanguage.FRENCH -> "Nom de paquet invalide"
        AppLanguage.GERMAN -> "Paketname ist ungültig"
        AppLanguage.RUSSIAN -> "Недопустимое имя пакета"
        AppLanguage.JAPANESE -> "パッケージ名が無効です"
        AppLanguage.KOREAN -> "패키지 이름이 잘못되었습니다"
    }

    val reviewIssuePackageInUse: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "包名已被本机应用使用"
        AppLanguage.ENGLISH -> "Package name is already installed"
        AppLanguage.ARABIC -> "اسم الحزمة مستخدم على الجهاز"
        AppLanguage.PORTUGUESE -> "O pacote já está instalado"
        AppLanguage.SPANISH -> "El paquete ya está instalado"
        AppLanguage.FRENCH -> "Le paquet est déjà installé"
        AppLanguage.GERMAN -> "Paket ist bereits installiert"
        AppLanguage.RUSSIAN -> "Пакет уже установлен"
        AppLanguage.JAPANESE -> "パッケージは既にインストール済みです"
        AppLanguage.KOREAN -> "패키지가 이미 설치되어 있습니다"
    }

    val reviewIssueActivationNoCodes: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "已开启激活，但没有激活码，也没有远程验证"
        AppLanguage.ENGLISH -> "Activation is on with no codes and no remote check"
        AppLanguage.ARABIC -> "التفعيل مفعّل بدون رموز ولا تحقق عن بُعد"
        AppLanguage.PORTUGUESE -> "Ativação ativa sem códigos e sem verificação remota"
        AppLanguage.SPANISH -> "Activación activa sin códigos ni verificación remota"
        AppLanguage.FRENCH -> "Activation active sans codes ni vérification distante"
        AppLanguage.GERMAN -> "Aktivierung aktiv, aber ohne Codes und ohne Remote-Prüfung"
        AppLanguage.RUSSIAN -> "Активация включена без кодов и без удалённой проверки"
        AppLanguage.JAPANESE -> "コードもリモート確認もないまま有効化がオンです"
        AppLanguage.KOREAN -> "코드도 원격 확인도 없이 활성화가 켜져 있습니다"
    }

    fun reviewIssueDuplicateCodes(count: Int): String = when (Strings.lang) {
        AppLanguage.CHINESE -> "重复的激活码：%d".replace("%d", count.toString())
        AppLanguage.ENGLISH -> "Duplicate codes: %d".replace("%d", count.toString())
        AppLanguage.ARABIC -> "رموز مكررة: %d".replace("%d", count.toString())
        AppLanguage.PORTUGUESE -> "Códigos duplicados: %d".replace("%d", count.toString())
        AppLanguage.SPANISH -> "Códigos duplicados: %d".replace("%d", count.toString())
        AppLanguage.FRENCH -> "Codes en double : %d".replace("%d", count.toString())
        AppLanguage.GERMAN -> "Doppelte Codes: %d".replace("%d", count.toString())
        AppLanguage.RUSSIAN -> "Дубликаты кодов: %d".replace("%d", count.toString())
        AppLanguage.JAPANESE -> "重複コード: %d".replace("%d", count.toString())
        AppLanguage.KOREAN -> "중복 코드: %d".replace("%d", count.toString())
    }

    fun reviewIssueExpiredCodes(count: Int): String = when (Strings.lang) {
        AppLanguage.CHINESE -> "已过期的激活码：%d".replace("%d", count.toString())
        AppLanguage.ENGLISH -> "Expired codes: %d".replace("%d", count.toString())
        AppLanguage.ARABIC -> "رموز منتهية الصلاحية: %d".replace("%d", count.toString())
        AppLanguage.PORTUGUESE -> "Códigos expirados: %d".replace("%d", count.toString())
        AppLanguage.SPANISH -> "Códigos caducados: %d".replace("%d", count.toString())
        AppLanguage.FRENCH -> "Codes expirés : %d".replace("%d", count.toString())
        AppLanguage.GERMAN -> "Abgelaufene Codes: %d".replace("%d", count.toString())
        AppLanguage.RUSSIAN -> "Истёкшие коды: %d".replace("%d", count.toString())
        AppLanguage.JAPANESE -> "期限切れコード: %d".replace("%d", count.toString())
        AppLanguage.KOREAN -> "만료된 코드: %d".replace("%d", count.toString())
    }

    fun reviewIssueInvalidWindow(count: Int): String = when (Strings.lang) {
        AppLanguage.CHINESE -> "有效期区间无效：%d".replace("%d", count.toString())
        AppLanguage.ENGLISH -> "Invalid validity window: %d".replace("%d", count.toString())
        AppLanguage.ARABIC -> "نافذة صلاحية غير صحيحة: %d".replace("%d", count.toString())
        AppLanguage.PORTUGUESE -> "Janela de validade inválida: %d".replace("%d", count.toString())
        AppLanguage.SPANISH -> "Ventana de validez no válida: %d".replace("%d", count.toString())
        AppLanguage.FRENCH -> "Fenêtre de validité invalide : %d".replace("%d", count.toString())
        AppLanguage.GERMAN -> "Ungültiges Gültigkeitsfenster: %d".replace("%d", count.toString())
        AppLanguage.RUSSIAN -> "Неверное окно действия: %d".replace("%d", count.toString())
        AppLanguage.JAPANESE -> "有効期間の設定が不正: %d".replace("%d", count.toString())
        AppLanguage.KOREAN -> "유효 기간 설정 오류: %d".replace("%d", count.toString())
    }

    val reviewIssueTimeLimitMissing: (Int) -> String get() = { count ->
        when (Strings.lang) {
            AppLanguage.CHINESE -> "限时激活码没有设置时长：%d".replace("%d", count.toString())
            AppLanguage.ENGLISH -> "Time-limited codes without a duration: %d".replace("%d", count.toString())
            AppLanguage.ARABIC -> "رموز محددة بالوقت بدون مدة: %d".replace("%d", count.toString())
            AppLanguage.PORTUGUESE -> "Códigos com tempo limitado sem duração: %d".replace("%d", count.toString())
            AppLanguage.SPANISH -> "Códigos de tiempo limitado sin duración: %d".replace("%d", count.toString())
            AppLanguage.FRENCH -> "Codes à durée limitée sans durée : %d".replace("%d", count.toString())
            AppLanguage.GERMAN -> "Zeitlich begrenzte Codes ohne Dauer: %d".replace("%d", count.toString())
            AppLanguage.RUSSIAN -> "Коды с ограничением по времени без срока: %d".replace("%d", count.toString())
            AppLanguage.JAPANESE -> "期間未設定の期間限定コード：%d".replace("%d", count.toString())
            AppLanguage.KOREAN -> "기간이 없는 기간제 코드: %d".replace("%d", count.toString())
        }
    }

    val reviewIssueUsageLimitMissing: (Int) -> String get() = { count ->
        when (Strings.lang) {
            AppLanguage.CHINESE -> "限次数激活码没有设置次数：%d".replace("%d", count.toString())
            AppLanguage.ENGLISH -> "Usage-limited codes without a use count: %d".replace("%d", count.toString())
            AppLanguage.ARABIC -> "رموز محددة بعدد استخدامات بدون عدد: %d".replace("%d", count.toString())
            AppLanguage.PORTUGUESE -> "Códigos com limite de uso sem contagem: %d".replace("%d", count.toString())
            AppLanguage.SPANISH -> "Códigos con límite de uso sin cantidad: %d".replace("%d", count.toString())
            AppLanguage.FRENCH -> "Codes à usage limité sans nombre d'utilisations : %d".replace("%d", count.toString())
            AppLanguage.GERMAN -> "Nutzungsbegrenzte Codes ohne Anzahl: %d".replace("%d", count.toString())
            AppLanguage.RUSSIAN -> "Коды с лимитом использований без числа: %d".replace("%d", count.toString())
            AppLanguage.JAPANESE -> "回数が未設定の回数制限コード：%d".replace("%d", count.toString())
            AppLanguage.KOREAN -> "횟수가 없는 횟수 제한 코드: %d".replace("%d", count.toString())
        }
    }

    val reviewIssueUsageLimitEveryTime: (Int) -> String get() = { count ->
        when (Strings.lang) {
            AppLanguage.CHINESE -> "开启每次启动都要激活码时，每次启动都会消耗一次使用次数：%d".replace("%d", count.toString())
            AppLanguage.ENGLISH -> "Codes with a use count while the code is required on every launch burn one use per launch: %d".replace("%d", count.toString())
            AppLanguage.ARABIC -> "رموز بعدد استخدامات مع طلب الرمز عند كل فتح تستهلك استخدامًا في كل فتح: %d".replace("%d", count.toString())
            AppLanguage.PORTUGUESE -> "Códigos com contagem de uso e pedido em cada abertura gastam um uso por abertura: %d".replace("%d", count.toString())
            AppLanguage.SPANISH -> "Códigos con límite de uso y petición en cada apertura gastan un uso por apertura: %d".replace("%d", count.toString())
            AppLanguage.FRENCH -> "Les codes à usage limité demandés à chaque lancement consomment une utilisation par lancement : %d".replace("%d", count.toString())
            AppLanguage.GERMAN -> "Codes mit Nutzungsanzahl, die bei jedem Start verlangt werden, verbrauchen pro Start eine Nutzung: %d".replace("%d", count.toString())
            AppLanguage.RUSSIAN -> "Коды с лимитом использований, запрашиваемые при каждом запуске, тратят одно использование за запуск: %d".replace("%d", count.toString())
            AppLanguage.JAPANESE -> "起動のたびに要求する回数制限コードは起動ごとに1回消費します：%d".replace("%d", count.toString())
            AppLanguage.KOREAN -> "실행할 때마다 요구하는 횟수 제한 코드는 실행마다 1회씩 소모합니다: %d".replace("%d", count.toString())
        }
    }

    val reviewIssueSplashNoMedia: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "已开启启动画面，但没有图片或视频"
        AppLanguage.ENGLISH -> "Splash is on with no image or video"
        AppLanguage.ARABIC -> "شاشة البداية مفعّلة بدون صورة أو فيديو"
        AppLanguage.PORTUGUESE -> "A tela inicial está ativa sem mídia"
        AppLanguage.SPANISH -> "La pantalla de inicio está activa sin medio"
        AppLanguage.FRENCH -> "L'écran de démarrage est actif sans média"
        AppLanguage.GERMAN -> "Startbildschirm aktiv, aber ohne Medium"
        AppLanguage.RUSSIAN -> "Заставка включена без медиафайла"
        AppLanguage.JAPANESE -> "スプラッシュが有効ですが画像も動画もありません"
        AppLanguage.KOREAN -> "스플래시가 켜져 있지만 미디어가 없습니다"
    }

    val reviewIssueAnnouncementNoTitle: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "已开启公告，但没有标题"
        AppLanguage.ENGLISH -> "The popup is on with no title"
        AppLanguage.ARABIC -> "الإعلان مفعّل بدون عنوان"
        AppLanguage.PORTUGUESE -> "O pop-up está ativo sem título"
        AppLanguage.SPANISH -> "El aviso está activo sin título"
        AppLanguage.FRENCH -> "La fenêtre est active sans titre"
        AppLanguage.GERMAN -> "Pop-up aktiv, aber ohne Titel"
        AppLanguage.RUSSIAN -> "Всплывающее окно включено без заголовка"
        AppLanguage.JAPANESE -> "ポップアップが有効ですがタイトルがありません"
        AppLanguage.KOREAN -> "팝업이 켜져 있지만 제목이 없습니다"
    }

    val reviewIssueAnnouncementNeverShown: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "公告不会显示：没有启动触发，也没有网络触发"
        AppLanguage.ENGLISH -> "The popup will never show: no launch or network trigger"
        AppLanguage.ARABIC -> "لن يظهر الإعلان: لا مشغّل تشغيل ولا شبكة"
        AppLanguage.PORTUGUESE -> "O pop-up nunca aparecerá: sem gatilho de abertura ou rede"
        AppLanguage.SPANISH -> "El aviso nunca aparecerá: sin disparador de inicio ni red"
        AppLanguage.FRENCH -> "La fenêtre ne s'affichera jamais : aucun déclencheur"
        AppLanguage.GERMAN -> "Das Pop-up erscheint nie: kein Start- oder Netzwerk-Auslöser"
        AppLanguage.RUSSIAN -> "Окно никогда не появится: нет триггера запуска или сети"
        AppLanguage.JAPANESE -> "ポップアップは表示されません：起動もネットワークのトリガーもありません"
        AppLanguage.KOREAN -> "팝업이 표시되지 않습니다: 실행 또는 네트워크 트리거 없음"
    }

    val reviewBlockedByErrors: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "请先修复上面的错误"
        AppLanguage.ENGLISH -> "Fix the errors above first"
        AppLanguage.ARABIC -> "أصلح الأخطاء أعلاه أولًا"
        AppLanguage.PORTUGUESE -> "Corrija os erros acima primeiro"
        AppLanguage.SPANISH -> "Corrige los errores anteriores primero"
        AppLanguage.FRENCH -> "Corrigez d'abord les erreurs ci-dessus"
        AppLanguage.GERMAN -> "Behebe zuerst die Fehler oben"
        AppLanguage.RUSSIAN -> "Сначала исправьте ошибки выше"
        AppLanguage.JAPANESE -> "先に上記のエラーを修正してください"
        AppLanguage.KOREAN -> "위 오류를 먼저 해결하세요"
    }

}
