package com.webtoapp.core.i18n

object StringsG {

    val appModderBehaviorTitle: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "按钮行为"
        AppLanguage.ENGLISH -> "Button behavior"
        AppLanguage.ARABIC -> "سلوك الزر"
        AppLanguage.PORTUGUESE -> "Comportamento do botão"
        AppLanguage.SPANISH -> "Comportamiento del botón"
        AppLanguage.FRENCH -> "Comportement du bouton"
        AppLanguage.GERMAN -> "Button-Verhalten"
        AppLanguage.RUSSIAN -> "Поведение кнопки"
        AppLanguage.JAPANESE -> "ボタンの動作"
        AppLanguage.KOREAN -> "버튼 동작"
    }

    val appModderModeLabel: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "模式"
        AppLanguage.ENGLISH -> "Mode"
        AppLanguage.ARABIC -> "الوضع"
        AppLanguage.PORTUGUESE -> "Modo"
        AppLanguage.SPANISH -> "Modo"
        AppLanguage.FRENCH -> "Mode"
        AppLanguage.GERMAN -> "Modus"
        AppLanguage.RUSSIAN -> "Режим"
        AppLanguage.JAPANESE -> "モード"
        AppLanguage.KOREAN -> "모드"
    }

    val appModderModeFixed: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "固定"
        AppLanguage.ENGLISH -> "Fixed"
        AppLanguage.ARABIC -> "ثابت"
        AppLanguage.PORTUGUESE -> "Fixo"
        AppLanguage.SPANISH -> "Fijo"
        AppLanguage.FRENCH -> "Fixe"
        AppLanguage.GERMAN -> "Fest"
        AppLanguage.RUSSIAN -> "Фиксированный"
        AppLanguage.JAPANESE -> "固定"
        AppLanguage.KOREAN -> "고정"
    }

    val appModderModeDraggable: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "可拖动"
        AppLanguage.ENGLISH -> "Movable"
        AppLanguage.ARABIC -> "متحرك"
        AppLanguage.PORTUGUESE -> "Móvel"
        AppLanguage.SPANISH -> "Móvil"
        AppLanguage.FRENCH -> "Mobile"
        AppLanguage.GERMAN -> "Beweglich"
        AppLanguage.RUSSIAN -> "Перемещаемый"
        AppLanguage.JAPANESE -> "可動"
        AppLanguage.KOREAN -> "이동"
    }

    val appModderFixedX: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "水平位置 %"
        AppLanguage.ENGLISH -> "Horizontal position %"
        AppLanguage.ARABIC -> "الموضع الأفقي %"
        AppLanguage.PORTUGUESE -> "Posição horizontal %"
        AppLanguage.SPANISH -> "Posición horizontal %"
        AppLanguage.FRENCH -> "Position horizontale %"
        AppLanguage.GERMAN -> "Horizontale Position %"
        AppLanguage.RUSSIAN -> "Позиция по X %"
        AppLanguage.JAPANESE -> "水平位置 %"
        AppLanguage.KOREAN -> "가로 위치 %"
    }

    val appModderFixedY: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "垂直位置 %"
        AppLanguage.ENGLISH -> "Vertical position %"
        AppLanguage.ARABIC -> "الموضع الرأسي %"
        AppLanguage.PORTUGUESE -> "Posição vertical %"
        AppLanguage.SPANISH -> "Posición vertical %"
        AppLanguage.FRENCH -> "Position vertical %"
        AppLanguage.GERMAN -> "Vertikale Position %"
        AppLanguage.RUSSIAN -> "Позиция по Y %"
        AppLanguage.JAPANESE -> "垂直位置 %"
        AppLanguage.KOREAN -> "세로 위치 %"
    }

    val appModderAutoHide: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "自动隐藏（秒）"
        AppLanguage.ENGLISH -> "Auto-hide (seconds)"
        AppLanguage.ARABIC -> "إخفاء تلقائي (ثانية)"
        AppLanguage.PORTUGUESE -> "Ocultar após (s)"
        AppLanguage.SPANISH -> "Ocultar tras (s)"
        AppLanguage.FRENCH -> "Masquer après (s)"
        AppLanguage.GERMAN -> "Automatisch ausblenden (s)"
        AppLanguage.RUSSIAN -> "Скрыть через (с)"
        AppLanguage.JAPANESE -> "自動非表示（秒）"
        AppLanguage.KOREAN -> "자동 숨김(초)"
    }

    val appModderSnapEdge: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "吸附到边缘"
        AppLanguage.ENGLISH -> "Snap to edge"
        AppLanguage.ARABIC -> "الالتصاق بالحافة"
        AppLanguage.PORTUGUESE -> "Fixar na borda"
        AppLanguage.SPANISH -> "Ajustar al borde"
        AppLanguage.FRENCH -> "Coller au bord"
        AppLanguage.GERMAN -> "Am Rand einrasten"
        AppLanguage.RUSSIAN -> "Прилипание к краю"
        AppLanguage.JAPANESE -> "端に吸着"
        AppLanguage.KOREAN -> "가장자리 고정"
    }

    val appModderRemember: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "记住上次位置"
        AppLanguage.ENGLISH -> "Remember last position"
        AppLanguage.ARABIC -> "تذكّر آخر موضع"
        AppLanguage.PORTUGUESE -> "Lembrar posição"
        AppLanguage.SPANISH -> "Recordar posición"
        AppLanguage.FRENCH -> "Mémoriser la position"
        AppLanguage.GERMAN -> "Letzte Position merken"
        AppLanguage.RUSSIAN -> "Запоминать позицию"
        AppLanguage.JAPANESE -> "前回の位置を記憶"
        AppLanguage.KOREAN -> "마지막 위치 기억"
    }

    val appModderGestureToggle: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "手势隐藏/显示"
        AppLanguage.ENGLISH -> "Hide/show by gesture"
        AppLanguage.ARABIC -> "إخفاء/إظهار بالإيماءة"
        AppLanguage.PORTUGUESE -> "Ocultar por gesto"
        AppLanguage.SPANISH -> "Ocultar por gesto"
        AppLanguage.FRENCH -> "Masquer par geste"
        AppLanguage.GERMAN -> "Per Geste ausblenden"
        AppLanguage.RUSSIAN -> "Скрыть жестом"
        AppLanguage.JAPANESE -> "ジェスチャーで表示切替"
        AppLanguage.KOREAN -> "제스처로 숨기기"
    }

    val appModderReappear: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "返回时重新出现"
        AppLanguage.ENGLISH -> "Reappear on return"
        AppLanguage.ARABIC -> "إعادة الظهور عند العودة"
        AppLanguage.PORTUGUESE -> "Reaparecer ao voltar"
        AppLanguage.SPANISH -> "Reaparecer al volver"
        AppLanguage.FRENCH -> "Réapparaître au retour"
        AppLanguage.GERMAN -> "Beim Zurückkehren zeigen"
        AppLanguage.RUSSIAN -> "Появляться при возврате"
        AppLanguage.JAPANESE -> "戻ると再表示"
        AppLanguage.KOREAN -> "돌아오면 다시 표시"
    }

    val appModderActionsTitle: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "动作"
        AppLanguage.ENGLISH -> "Actions"
        AppLanguage.ARABIC -> "الإجراءات"
        AppLanguage.PORTUGUESE -> "Ações"
        AppLanguage.SPANISH -> "Acciones"
        AppLanguage.FRENCH -> "Actions"
        AppLanguage.GERMAN -> "Aktionen"
        AppLanguage.RUSSIAN -> "Действия"
        AppLanguage.JAPANESE -> "アクション"
        AppLanguage.KOREAN -> "동작"
    }

    val appModderPickAction: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "选择动作"
        AppLanguage.ENGLISH -> "Choose action"
        AppLanguage.ARABIC -> "اختيار إجراء"
        AppLanguage.PORTUGUESE -> "Escolher ação"
        AppLanguage.SPANISH -> "Elegir acción"
        AppLanguage.FRENCH -> "Choisir une action"
        AppLanguage.GERMAN -> "Aktion wählen"
        AppLanguage.RUSSIAN -> "Выбрать действие"
        AppLanguage.JAPANESE -> "アクションを選択"
        AppLanguage.KOREAN -> "동작 선택"
    }

    val appModderNoAction: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "无动作"
        AppLanguage.ENGLISH -> "No action"
        AppLanguage.ARABIC -> "بلا إجراء"
        AppLanguage.PORTUGUESE -> "Sem ação"
        AppLanguage.SPANISH -> "Sin acción"
        AppLanguage.FRENCH -> "Aucune action"
        AppLanguage.GERMAN -> "Keine Aktion"
        AppLanguage.RUSSIAN -> "Нет действия"
        AppLanguage.JAPANESE -> "アクションなし"
        AppLanguage.KOREAN -> "동작 없음"
    }

    val appModderActionValue: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "值"
        AppLanguage.ENGLISH -> "Value"
        AppLanguage.ARABIC -> "القيمة"
        AppLanguage.PORTUGUESE -> "Valor"
        AppLanguage.SPANISH -> "Valor"
        AppLanguage.FRENCH -> "Valeur"
        AppLanguage.GERMAN -> "Wert"
        AppLanguage.RUSSIAN -> "Значение"
        AppLanguage.JAPANESE -> "値"
        AppLanguage.KOREAN -> "값"
    }

    val appModderActionDelay: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "延迟（毫秒）"
        AppLanguage.ENGLISH -> "Delay (ms)"
        AppLanguage.ARABIC -> "التأخير (ms)"
        AppLanguage.PORTUGUESE -> "Atraso (ms)"
        AppLanguage.SPANISH -> "Retardo (ms)"
        AppLanguage.FRENCH -> "Délai (ms)"
        AppLanguage.GERMAN -> "Verzögerung (ms)"
        AppLanguage.RUSSIAN -> "Задержка (мс)"
        AppLanguage.JAPANESE -> "遅延（ms）"
        AppLanguage.KOREAN -> "지연(ms)"
    }

    val appModderActionAdd: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "添加"
        AppLanguage.ENGLISH -> "Add"
        AppLanguage.ARABIC -> "إضافة"
        AppLanguage.PORTUGUESE -> "Adicionar"
        AppLanguage.SPANISH -> "Añadir"
        AppLanguage.FRENCH -> "Ajouter"
        AppLanguage.GERMAN -> "Hinzufügen"
        AppLanguage.RUSSIAN -> "Добавить"
        AppLanguage.JAPANESE -> "追加"
        AppLanguage.KOREAN -> "추가"
    }

    val appModderActionRemove: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "移除"
        AppLanguage.ENGLISH -> "Remove"
        AppLanguage.ARABIC -> "إزالة"
        AppLanguage.PORTUGUESE -> "Remover"
        AppLanguage.SPANISH -> "Quitar"
        AppLanguage.FRENCH -> "Retirer"
        AppLanguage.GERMAN -> "Entfernen"
        AppLanguage.RUSSIAN -> "Удалить"
        AppLanguage.JAPANESE -> "削除"
        AppLanguage.KOREAN -> "삭제"
    }

    val appModderMenuTitle: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "菜单项"
        AppLanguage.ENGLISH -> "Menu items"
        AppLanguage.ARABIC -> "عناصر القائمة"
        AppLanguage.PORTUGUESE -> "Itens do menu"
        AppLanguage.SPANISH -> "Elementos del menú"
        AppLanguage.FRENCH -> "Éléments du menu"
        AppLanguage.GERMAN -> "Menüpunkte"
        AppLanguage.RUSSIAN -> "Пункты меню"
        AppLanguage.JAPANESE -> "メニュー項目"
        AppLanguage.KOREAN -> "메뉴 항목"
    }

    val appModderMenuAdd: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "添加菜单项"
        AppLanguage.ENGLISH -> "Add menu item"
        AppLanguage.ARABIC -> "إضافة عنصر للقائمة"
        AppLanguage.PORTUGUESE -> "Adicionar item"
        AppLanguage.SPANISH -> "Añadir elemento"
        AppLanguage.FRENCH -> "Ajouter un élément"
        AppLanguage.GERMAN -> "Menüpunkt hinzufügen"
        AppLanguage.RUSSIAN -> "Добавить пункт"
        AppLanguage.JAPANESE -> "メニュー項目を追加"
        AppLanguage.KOREAN -> "메뉴 항목 추가"
    }

    val appModderMenuLabel: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "标签"
        AppLanguage.ENGLISH -> "Label"
        AppLanguage.ARABIC -> "نص العنصر"
        AppLanguage.PORTUGUESE -> "Rótulo"
        AppLanguage.SPANISH -> "Etiqueta"
        AppLanguage.FRENCH -> "Libellé"
        AppLanguage.GERMAN -> "Bezeichnung"
        AppLanguage.RUSSIAN -> "Подпись"
        AppLanguage.JAPANESE -> "ラベル"
        AppLanguage.KOREAN -> "라벨"
    }

    val appModderPreviewTitle: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "实时预览"
        AppLanguage.ENGLISH -> "Live preview"
        AppLanguage.ARABIC -> "معاينة حية"
        AppLanguage.PORTUGUESE -> "Prévia ao vivo"
        AppLanguage.SPANISH -> "Vista previa"
        AppLanguage.FRENCH -> "Aperçu en direct"
        AppLanguage.GERMAN -> "Live-Vorschau"
        AppLanguage.RUSSIAN -> "Живой предпросмотр"
        AppLanguage.JAPANESE -> "ライブプレビュー"
        AppLanguage.KOREAN -> "실시간 미리보기"
    }

    val appModderPreviewHint: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "在按钮上尝试点击和拖动"
        AppLanguage.ENGLISH -> "Tap and drag the button to test"
        AppLanguage.ARABIC -> "جرّب النقر والسحب على الزر"
        AppLanguage.PORTUGUESE -> "Toque e arraste o botão"
        AppLanguage.SPANISH -> "Toca y arrastra el botón"
        AppLanguage.FRENCH -> "Touchez et faites glisser"
        AppLanguage.GERMAN -> "Tippen und ziehen"
        AppLanguage.RUSSIAN -> "Нажмите и перетащите"
        AppLanguage.JAPANESE -> "タップとドラッグで試す"
        AppLanguage.KOREAN -> "탭하고 드래그해 보세요"
    }

    val appModderPreviewTry: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "试用"
        AppLanguage.ENGLISH -> "Try"
        AppLanguage.ARABIC -> "تجربة"
        AppLanguage.PORTUGUESE -> "Testar"
        AppLanguage.SPANISH -> "Probar"
        AppLanguage.FRENCH -> "Essayer"
        AppLanguage.GERMAN -> "Testen"
        AppLanguage.RUSSIAN -> "Проверить"
        AppLanguage.JAPANESE -> "試す"
        AppLanguage.KOREAN -> "체험"
    }

    val appModderEventTap: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "单击"
        AppLanguage.ENGLISH -> "Tap"
        AppLanguage.ARABIC -> "نقرة"
        AppLanguage.PORTUGUESE -> "Toque"
        AppLanguage.SPANISH -> "Toque"
        AppLanguage.FRENCH -> "Appui"
        AppLanguage.GERMAN -> "Tippen"
        AppLanguage.RUSSIAN -> "Нажатие"
        AppLanguage.JAPANESE -> "タップ"
        AppLanguage.KOREAN -> "탭"
    }

    val appModderEventDoubleTap: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "双击"
        AppLanguage.ENGLISH -> "Double tap"
        AppLanguage.ARABIC -> "نقرتان"
        AppLanguage.PORTUGUESE -> "Toque duplo"
        AppLanguage.SPANISH -> "Doble toque"
        AppLanguage.FRENCH -> "Double appui"
        AppLanguage.GERMAN -> "Doppeltippen"
        AppLanguage.RUSSIAN -> "Двойное нажатие"
        AppLanguage.JAPANESE -> "ダブルタップ"
        AppLanguage.KOREAN -> "더블 탭"
    }

    val appModderEventLongPress: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "长按"
        AppLanguage.ENGLISH -> "Long press"
        AppLanguage.ARABIC -> "ضغطة مطولة"
        AppLanguage.PORTUGUESE -> "Toque longo"
        AppLanguage.SPANISH -> "Pulsación larga"
        AppLanguage.FRENCH -> "Appui long"
        AppLanguage.GERMAN -> "Langdruck"
        AppLanguage.RUSSIAN -> "Долгое нажатие"
        AppLanguage.JAPANESE -> "長押し"
        AppLanguage.KOREAN -> "길게 누르기"
    }

    val appModderEventSwipeUp: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "上滑"
        AppLanguage.ENGLISH -> "Swipe up"
        AppLanguage.ARABIC -> "سحب لأعلى"
        AppLanguage.PORTUGUESE -> "Deslizar para cima"
        AppLanguage.SPANISH -> "Deslizar arriba"
        AppLanguage.FRENCH -> "Glisser vers le haut"
        AppLanguage.GERMAN -> "Nach oben wischen"
        AppLanguage.RUSSIAN -> "Свайп вверх"
        AppLanguage.JAPANESE -> "上スワイプ"
        AppLanguage.KOREAN -> "위로 스와이프"
    }

    val appModderEventSwipeDown: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "下滑"
        AppLanguage.ENGLISH -> "Swipe down"
        AppLanguage.ARABIC -> "سحب لأسفل"
        AppLanguage.PORTUGUESE -> "Deslizar para baixo"
        AppLanguage.SPANISH -> "Deslizar abajo"
        AppLanguage.FRENCH -> "Glisser vers le bas"
        AppLanguage.GERMAN -> "Nach unten wischen"
        AppLanguage.RUSSIAN -> "Свайп вниз"
        AppLanguage.JAPANESE -> "下スワイプ"
        AppLanguage.KOREAN -> "아래로 스와이프"
    }

    val appModderEventSwipeLeft: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "左滑"
        AppLanguage.ENGLISH -> "Swipe left"
        AppLanguage.ARABIC -> "سحب لليسار"
        AppLanguage.PORTUGUESE -> "Deslizar à esquerda"
        AppLanguage.SPANISH -> "Deslizar izquierda"
        AppLanguage.FRENCH -> "Glisser à gauche"
        AppLanguage.GERMAN -> "Nach links wischen"
        AppLanguage.RUSSIAN -> "Свайп влево"
        AppLanguage.JAPANESE -> "左スワイプ"
        AppLanguage.KOREAN -> "왼쪽으로 스와이프"
    }

    val appModderEventSwipeRight: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "右滑"
        AppLanguage.ENGLISH -> "Swipe right"
        AppLanguage.ARABIC -> "سحب لليمين"
        AppLanguage.PORTUGUESE -> "Deslizar à direita"
        AppLanguage.SPANISH -> "Deslizar derecha"
        AppLanguage.FRENCH -> "Glisser à droite"
        AppLanguage.GERMAN -> "Nach rechts wischen"
        AppLanguage.RUSSIAN -> "Свайп вправо"
        AppLanguage.JAPANESE -> "右スワイプ"
        AppLanguage.KOREAN -> "오른쪽으로 스와이프"
    }

    val appModderActMenu: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "弹出菜单"
        AppLanguage.ENGLISH -> "Popup menu"
        AppLanguage.ARABIC -> "قائمة منبثقة"
        AppLanguage.PORTUGUESE -> "Menu"
        AppLanguage.SPANISH -> "Menú"
        AppLanguage.FRENCH -> "Menu"
        AppLanguage.GERMAN -> "Menü"
        AppLanguage.RUSSIAN -> "Меню"
        AppLanguage.JAPANESE -> "メニュー"
        AppLanguage.KOREAN -> "메뉴"
    }

    val appModderActToggleActivation: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "激活码开关"
        AppLanguage.ENGLISH -> "Activation toggle"
        AppLanguage.ARABIC -> "تفعيل/تعطيل شاشة التفعيل"
        AppLanguage.PORTUGUESE -> "Alternar ativação"
        AppLanguage.SPANISH -> "Alternar activación"
        AppLanguage.FRENCH -> "Basculer l'activation"
        AppLanguage.GERMAN -> "Aktivierung umschalten"
        AppLanguage.RUSSIAN -> "Переключить активацию"
        AppLanguage.JAPANESE -> "ライセンス切替"
        AppLanguage.KOREAN -> "라이선스 전환"
    }

    val appModderActToggleAnnouncement: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "弹窗广告开关"
        AppLanguage.ENGLISH -> "Announcement toggle"
        AppLanguage.ARABIC -> "تفعيل/تعطيل الإعلان"
        AppLanguage.PORTUGUESE -> "Alternar anúncio"
        AppLanguage.SPANISH -> "Alternar anuncio"
        AppLanguage.FRENCH -> "Basculer l'annonce"
        AppLanguage.GERMAN -> "Hinweis umschalten"
        AppLanguage.RUSSIAN -> "Переключить объявление"
        AppLanguage.JAPANESE -> "告知切替"
        AppLanguage.KOREAN -> "공지 전환"
    }

    val appModderActFullscreen: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "全屏"
        AppLanguage.ENGLISH -> "Fullscreen"
        AppLanguage.ARABIC -> "ملء الشاشة"
        AppLanguage.PORTUGUESE -> "Tela cheia"
        AppLanguage.SPANISH -> "Pantalla completa"
        AppLanguage.FRENCH -> "Plein écran"
        AppLanguage.GERMAN -> "Vollbild"
        AppLanguage.RUSSIAN -> "Полный экран"
        AppLanguage.JAPANESE -> "全画面"
        AppLanguage.KOREAN -> "전체 화면"
    }

    val appModderActTimer: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "计时器"
        AppLanguage.ENGLISH -> "Timer"
        AppLanguage.ARABIC -> "مؤقت"
        AppLanguage.PORTUGUESE -> "Cronômetro"
        AppLanguage.SPANISH -> "Temporizador"
        AppLanguage.FRENCH -> "Minuteur"
        AppLanguage.GERMAN -> "Timer"
        AppLanguage.RUSSIAN -> "Таймер"
        AppLanguage.JAPANESE -> "タイマー"
        AppLanguage.KOREAN -> "타이머"
    }

    val appModderActScreenshot: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "截屏"
        AppLanguage.ENGLISH -> "Screenshot"
        AppLanguage.ARABIC -> "لقطة شاشة"
        AppLanguage.PORTUGUESE -> "Captura de tela"
        AppLanguage.SPANISH -> "Captura de pantalla"
        AppLanguage.FRENCH -> "Capture d'écran"
        AppLanguage.GERMAN -> "Screenshot"
        AppLanguage.RUSSIAN -> "Скриншот"
        AppLanguage.JAPANESE -> "スクリーンショット"
        AppLanguage.KOREAN -> "스크린샷"
    }

    val appModderActScreenRecord: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "录屏"
        AppLanguage.ENGLISH -> "Screen recording"
        AppLanguage.ARABIC -> "تسجيل الشاشة"
        AppLanguage.PORTUGUESE -> "Gravar tela"
        AppLanguage.SPANISH -> "Grabar pantalla"
        AppLanguage.FRENCH -> "Enregistrer l'écran"
        AppLanguage.GERMAN -> "Bildschirmaufnahme"
        AppLanguage.RUSSIAN -> "Запись экрана"
        AppLanguage.JAPANESE -> "画面録画"
        AppLanguage.KOREAN -> "화면 녹화"
    }

    val appModderActDiagnose: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "注入诊断"
        AppLanguage.ENGLISH -> "Injection diagnostics"
        AppLanguage.ARABIC -> "تشخيص الحقن"
        AppLanguage.PORTUGUESE -> "Diagnóstico de injeção"
        AppLanguage.SPANISH -> "Diagnóstico de inyección"
        AppLanguage.FRENCH -> "Diagnostic d'injection"
        AppLanguage.GERMAN -> "Injektionsdiagnose"
        AppLanguage.RUSSIAN -> "Диагностика внедрения"
        AppLanguage.JAPANESE -> "注入診断"
        AppLanguage.KOREAN -> "주입 진단"
    }

    val appModderHideOnKeyboard: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "输入时淡出按钮"
        AppLanguage.ENGLISH -> "Fade the button while typing"
        AppLanguage.ARABIC -> "إخفاء الزر أثناء الكتابة"
        AppLanguage.PORTUGUESE -> "Esbater o botão ao escrever"
        AppLanguage.SPANISH -> "Atenuar el botón al escribir"
        AppLanguage.FRENCH -> "Estomper le bouton pendant la saisie"
        AppLanguage.GERMAN -> "Button beim Tippen ausblenden"
        AppLanguage.RUSSIAN -> "Скрывать кнопку при вводе"
        AppLanguage.JAPANESE -> "入力中はボタンを薄く表示"
        AppLanguage.KOREAN -> "입력 중 버튼 흐리게"
    }

    val appModderHideOnKeyboardHint: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "键盘弹出时按钮变为几乎透明且不可点击，收起后恢复。"
        AppLanguage.ENGLISH -> "When the keyboard opens the button fades to nearly invisible and stops responding, then returns."
        AppLanguage.ARABIC -> "عند ظهور لوحة المفاتيح يبهت الزر ويصبح غير قابل للنقر، ثم يعود بعد إغلاقها."
        AppLanguage.PORTUGUESE -> "Com o teclado aberto o botão fica quase invisível e sem resposta, e volta ao fechar."
        AppLanguage.SPANISH -> "Con el teclado abierto el botón queda casi invisible y sin respuesta, y vuelve al cerrarlo."
        AppLanguage.FRENCH -> "Clavier ouvert, le bouton devient presque invisible et inactif, puis revient à la fermeture."
        AppLanguage.GERMAN -> "Bei offener Tastatur wird der Button fast unsichtbar und reagiert nicht, danach kehrt er zurück."
        AppLanguage.RUSSIAN -> "При открытой клавиатуре кнопка становится почти невидимой и не реагирует, затем возвращается."
        AppLanguage.JAPANESE -> "キーボード表示中はボタンがほぼ透明になり反応しなくなり、閉じると戻ります。"
        AppLanguage.KOREAN -> "키보드가 열리면 버튼이 거의 투명해지고 반응하지 않으며, 닫으면 돌아옵니다."
    }

    val appModderScheduleTitle: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "按时间显示按钮"
        AppLanguage.ENGLISH -> "Show the button on a schedule"
        AppLanguage.ARABIC -> "إظهار الزر وفق جدول زمني"
        AppLanguage.PORTUGUESE -> "Mostrar o botão segundo um horário"
        AppLanguage.SPANISH -> "Mostrar el botón según un horario"
        AppLanguage.FRENCH -> "Afficher le bouton selon un horaire"
        AppLanguage.GERMAN -> "Button nach Zeitplan anzeigen"
        AppLanguage.RUSSIAN -> "Показывать кнопку по расписанию"
        AppLanguage.JAPANESE -> "スケジュールでボタンを表示"
        AppLanguage.KOREAN -> "일정에 따라 버튼 표시"
    }

    val appModderScheduleHint: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "在设定的小时内按钮才会出现；时段外不注入。"
        AppLanguage.ENGLISH -> "The button only appears inside the chosen hours; outside them it is not injected."
        AppLanguage.ARABIC -> "لا يظهر الزر إلا داخل الساعات المحددة، وخارجها لا يُحقن إطلاقًا."
        AppLanguage.PORTUGUESE -> "O botão só aparece dentro das horas escolhidas; fora delas não é injetado."
        AppLanguage.SPANISH -> "El botón solo aparece dentro de las horas elegidas; fuera de ellas no se inyecta."
        AppLanguage.FRENCH -> "Le bouton n'apparaît que dans les heures choisies ; en dehors il n'est pas injecté."
        AppLanguage.GERMAN -> "Der Button erscheint nur innerhalb der gewählten Stunden; außerhalb wird er nicht eingefügt."
        AppLanguage.RUSSIAN -> "Кнопка появляется только в выбранные часы; вне их она не внедряется."
        AppLanguage.JAPANESE -> "設定した時間内だけボタンが表示され、時間外は挿入されません。"
        AppLanguage.KOREAN -> "선택한 시간 안에서만 버튼이 나타나고, 그 외에는 삽입되지 않습니다."
    }

    val appModderScheduleStart: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "开始小时 (0-23)"
        AppLanguage.ENGLISH -> "Start hour (0-23)"
        AppLanguage.ARABIC -> "ساعة البداية (0-23)"
        AppLanguage.PORTUGUESE -> "Hora de início (0-23)"
        AppLanguage.SPANISH -> "Hora de inicio (0-23)"
        AppLanguage.FRENCH -> "Heure de début (0-23)"
        AppLanguage.GERMAN -> "Startstunde (0-23)"
        AppLanguage.RUSSIAN -> "Час начала (0-23)"
        AppLanguage.JAPANESE -> "開始時刻 (0-23)"
        AppLanguage.KOREAN -> "시작 시 (0-23)"
    }

    val appModderScheduleEnd: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "结束小时 (0-23)"
        AppLanguage.ENGLISH -> "End hour (0-23)"
        AppLanguage.ARABIC -> "ساعة النهاية (0-23)"
        AppLanguage.PORTUGUESE -> "Hora de fim (0-23)"
        AppLanguage.SPANISH -> "Hora de fin (0-23)"
        AppLanguage.FRENCH -> "Heure de fin (0-23)"
        AppLanguage.GERMAN -> "Endstunde (0-23)"
        AppLanguage.RUSSIAN -> "Час окончания (0-23)"
        AppLanguage.JAPANESE -> "終了時刻 (0-23)"
        AppLanguage.KOREAN -> "종료 시 (0-23)"
    }

    val appModderScheduleDays: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "显示的日期"
        AppLanguage.ENGLISH -> "Days"
        AppLanguage.ARABIC -> "الأيام"
        AppLanguage.PORTUGUESE -> "Dias"
        AppLanguage.SPANISH -> "Días"
        AppLanguage.FRENCH -> "Jours"
        AppLanguage.GERMAN -> "Tage"
        AppLanguage.RUSSIAN -> "Дни"
        AppLanguage.JAPANESE -> "曜日"
        AppLanguage.KOREAN -> "요일"
    }

    val appModderDaysAll: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "每天"
        AppLanguage.ENGLISH -> "Every day"
        AppLanguage.ARABIC -> "كل يوم"
        AppLanguage.PORTUGUESE -> "Todos os dias"
        AppLanguage.SPANISH -> "Todos los días"
        AppLanguage.FRENCH -> "Tous les jours"
        AppLanguage.GERMAN -> "Jeden Tag"
        AppLanguage.RUSSIAN -> "Каждый день"
        AppLanguage.JAPANESE -> "毎日"
        AppLanguage.KOREAN -> "매일"
    }

    val appModderDaysWeek: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "工作日"
        AppLanguage.ENGLISH -> "Weekdays"
        AppLanguage.ARABIC -> "أيام العمل"
        AppLanguage.PORTUGUESE -> "Dias úteis"
        AppLanguage.SPANISH -> "Días laborables"
        AppLanguage.FRENCH -> "Jours ouvrés"
        AppLanguage.GERMAN -> "Wochentage"
        AppLanguage.RUSSIAN -> "Будни"
        AppLanguage.JAPANESE -> "平日"
        AppLanguage.KOREAN -> "평일"
    }

    val appModderDaysWeekend: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "周末"
        AppLanguage.ENGLISH -> "Weekend"
        AppLanguage.ARABIC -> "عطلة الأسبوع"
        AppLanguage.PORTUGUESE -> "Fim de semana"
        AppLanguage.SPANISH -> "Fin de semana"
        AppLanguage.FRENCH -> "Week-end"
        AppLanguage.GERMAN -> "Wochenende"
        AppLanguage.RUSSIAN -> "Выходные"
        AppLanguage.JAPANESE -> "週末"
        AppLanguage.KOREAN -> "주말"
    }

    val appModderLockTitle: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "按钮密码锁"
        AppLanguage.ENGLISH -> "Button password lock"
        AppLanguage.ARABIC -> "قفل الزر بكلمة مرور"
        AppLanguage.PORTUGUESE -> "Bloqueio por palavra-passe"
        AppLanguage.SPANISH -> "Bloqueo con contraseña"
        AppLanguage.FRENCH -> "Verrou par mot de passe"
        AppLanguage.GERMAN -> "Passwort-Sperre"
        AppLanguage.RUSSIAN -> "Блокировка паролем"
        AppLanguage.JAPANESE -> "パスワードロック"
        AppLanguage.KOREAN -> "비밀번호 잠금"
    }

    val appModderLockHint: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "打开菜单或运行操作前需要输入密码。留空表示不锁定。"
        AppLanguage.ENGLISH -> "A password is required before the menu opens or an action runs. Leave empty to disable."
        AppLanguage.ARABIC -> "تُطلب كلمة المرور قبل فتح القائمة أو تنفيذ أي إجراء. اتركها فارغة لإلغاء القفل."
        AppLanguage.PORTUGUESE -> "É pedida uma palavra-passe antes de abrir o menu ou executar uma ação. Deixe vazio para desativar."
        AppLanguage.SPANISH -> "Se pide una contraseña antes de abrir el menú o ejecutar una acción. Déjalo vacío para desactivar."
        AppLanguage.FRENCH -> "Un mot de passe est demandé avant d'ouvrir le menu ou d'exécuter une action. Laissez vide pour désactiver."
        AppLanguage.GERMAN -> "Vor dem Öffnen des Menüs oder einer Aktion wird ein Passwort verlangt. Leer lassen zum Deaktivieren."
        AppLanguage.RUSSIAN -> "Пароль запрашивается перед открытием меню или выполнением действия. Оставьте пустым, чтобы отключить."
        AppLanguage.JAPANESE -> "メニューを開く前やアクションの実行前にパスワードが必要です。空欄で無効になります。"
        AppLanguage.KOREAN -> "메뉴를 열거나 동작을 실행하기 전에 비밀번호가 필요합니다. 비워 두면 해제됩니다."
    }

    val appModderLockPassword: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "密码"
        AppLanguage.ENGLISH -> "Password"
        AppLanguage.ARABIC -> "كلمة المرور"
        AppLanguage.PORTUGUESE -> "Palavra-passe"
        AppLanguage.SPANISH -> "Contraseña"
        AppLanguage.FRENCH -> "Mot de passe"
        AppLanguage.GERMAN -> "Passwort"
        AppLanguage.RUSSIAN -> "Пароль"
        AppLanguage.JAPANESE -> "パスワード"
        AppLanguage.KOREAN -> "비밀번호"
    }

    val appModderActAutoClick: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "自动点击"
        AppLanguage.ENGLISH -> "Auto clicker"
        AppLanguage.ARABIC -> "نقر تلقائي"
        AppLanguage.PORTUGUESE -> "Clique automático"
        AppLanguage.SPANISH -> "Clic automático"
        AppLanguage.FRENCH -> "Clic automatique"
        AppLanguage.GERMAN -> "Auto-Klicker"
        AppLanguage.RUSSIAN -> "Автокликер"
        AppLanguage.JAPANESE -> "自動クリック"
        AppLanguage.KOREAN -> "자동 클릭"
    }

    val appModderActLockRotation: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "锁定旋转"
        AppLanguage.ENGLISH -> "Lock rotation"
        AppLanguage.ARABIC -> "قفل التدوير"
        AppLanguage.PORTUGUESE -> "Bloquear rotação"
        AppLanguage.SPANISH -> "Bloquear rotación"
        AppLanguage.FRENCH -> "Verrouiller la rotation"
        AppLanguage.GERMAN -> "Rotation sperren"
        AppLanguage.RUSSIAN -> "Блокировка поворота"
        AppLanguage.JAPANESE -> "回転をロック"
        AppLanguage.KOREAN -> "회전 잠금"
    }

    val appModderActCopyText: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "复制文本"
        AppLanguage.ENGLISH -> "Copy text"
        AppLanguage.ARABIC -> "نسخ نص"
        AppLanguage.PORTUGUESE -> "Copiar texto"
        AppLanguage.SPANISH -> "Copiar texto"
        AppLanguage.FRENCH -> "Copier le texte"
        AppLanguage.GERMAN -> "Text kopieren"
        AppLanguage.RUSSIAN -> "Копировать текст"
        AppLanguage.JAPANESE -> "テキストをコピー"
        AppLanguage.KOREAN -> "텍스트 복사"
    }

    val appModderActBrightness: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "亮度"
        AppLanguage.ENGLISH -> "Brightness"
        AppLanguage.ARABIC -> "السطوع"
        AppLanguage.PORTUGUESE -> "Brilho"
        AppLanguage.SPANISH -> "Brillo"
        AppLanguage.FRENCH -> "Luminosité"
        AppLanguage.GERMAN -> "Helligkeit"
        AppLanguage.RUSSIAN -> "Яркость"
        AppLanguage.JAPANESE -> "明るさ"
        AppLanguage.KOREAN -> "밝기"
    }

    val appModderActVolume: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "音量"
        AppLanguage.ENGLISH -> "Volume"
        AppLanguage.ARABIC -> "الصوت"
        AppLanguage.PORTUGUESE -> "Volume"
        AppLanguage.SPANISH -> "Volumen"
        AppLanguage.FRENCH -> "Volume"
        AppLanguage.GERMAN -> "Lautstärke"
        AppLanguage.RUSSIAN -> "Громкость"
        AppLanguage.JAPANESE -> "音量"
        AppLanguage.KOREAN -> "볼륨"
    }

    val appModderActNightMode: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "夜间模式"
        AppLanguage.ENGLISH -> "Night mode"
        AppLanguage.ARABIC -> "الوضع الليلي"
        AppLanguage.PORTUGUESE -> "Modo noturno"
        AppLanguage.SPANISH -> "Modo nocturno"
        AppLanguage.FRENCH -> "Mode nuit"
        AppLanguage.GERMAN -> "Nachtmodus"
        AppLanguage.RUSSIAN -> "Ночной режим"
        AppLanguage.JAPANESE -> "ナイトモード"
        AppLanguage.KOREAN -> "야간 모드"
    }

    val appModderActOpenActivity: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "打开页面"
        AppLanguage.ENGLISH -> "Open screen"
        AppLanguage.ARABIC -> "فتح شاشة"
        AppLanguage.PORTUGUESE -> "Abrir tela"
        AppLanguage.SPANISH -> "Abrir pantalla"
        AppLanguage.FRENCH -> "Ouvrir un écran"
        AppLanguage.GERMAN -> "Bildschirm öffnen"
        AppLanguage.RUSSIAN -> "Открыть экран"
        AppLanguage.JAPANESE -> "画面を開く"
        AppLanguage.KOREAN -> "화면 열기"
    }

    val appModderActOpenUrl: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "打开链接"
        AppLanguage.ENGLISH -> "Open URL"
        AppLanguage.ARABIC -> "فتح رابط"
        AppLanguage.PORTUGUESE -> "Abrir link"
        AppLanguage.SPANISH -> "Abrir enlace"
        AppLanguage.FRENCH -> "Ouvrir un lien"
        AppLanguage.GERMAN -> "Link öffnen"
        AppLanguage.RUSSIAN -> "Открыть ссылку"
        AppLanguage.JAPANESE -> "URLを開く"
        AppLanguage.KOREAN -> "링크 열기"
    }

    val appModderActOpenApp: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "打开应用"
        AppLanguage.ENGLISH -> "Open app"
        AppLanguage.ARABIC -> "فتح تطبيق"
        AppLanguage.PORTUGUESE -> "Abrir app"
        AppLanguage.SPANISH -> "Abrir app"
        AppLanguage.FRENCH -> "Ouvrir une app"
        AppLanguage.GERMAN -> "App öffnen"
        AppLanguage.RUSSIAN -> "Открыть приложение"
        AppLanguage.JAPANESE -> "アプリを開く"
        AppLanguage.KOREAN -> "앱 열기"
    }

    val appModderActTapAt: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "坐标点击"
        AppLanguage.ENGLISH -> "Tap at point"
        AppLanguage.ARABIC -> "نقرة في إحداثيات"
        AppLanguage.PORTUGUESE -> "Toque em ponto"
        AppLanguage.SPANISH -> "Toque en punto"
        AppLanguage.FRENCH -> "Appui à un point"
        AppLanguage.GERMAN -> "Tippen an Position"
        AppLanguage.RUSSIAN -> "Нажатие в точке"
        AppLanguage.JAPANESE -> "座標タップ"
        AppLanguage.KOREAN -> "좌표 탭"
    }

    val appModderActSwipe: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "手势滑动"
        AppLanguage.ENGLISH -> "Gesture swipe"
        AppLanguage.ARABIC -> "إيماءة سحب"
        AppLanguage.PORTUGUESE -> "Gesto de deslize"
        AppLanguage.SPANISH -> "Gesto de deslizamiento"
        AppLanguage.FRENCH -> "Geste de glissement"
        AppLanguage.GERMAN -> "Wischgeste"
        AppLanguage.RUSSIAN -> "Жест-свайп"
        AppLanguage.JAPANESE -> "スワイプ操作"
        AppLanguage.KOREAN -> "제스처 스와이프"
    }

    val appModderActRunMacro: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "运行宏"
        AppLanguage.ENGLISH -> "Run macro"
        AppLanguage.ARABIC -> "تشغيل ماكرو"
        AppLanguage.PORTUGUESE -> "Executar macro"
        AppLanguage.SPANISH -> "Ejecutar macro"
        AppLanguage.FRENCH -> "Lancer une macro"
        AppLanguage.GERMAN -> "Makro ausführen"
        AppLanguage.RUSSIAN -> "Запустить макрос"
        AppLanguage.JAPANESE -> "マクロ実行"
        AppLanguage.KOREAN -> "매크로 실행"
    }

    val appModderActRecordMacro: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "录制宏"
        AppLanguage.ENGLISH -> "Record macro"
        AppLanguage.ARABIC -> "تسجيل ماكرو"
        AppLanguage.PORTUGUESE -> "Gravar macro"
        AppLanguage.SPANISH -> "Grabar macro"
        AppLanguage.FRENCH -> "Enregistrer une macro"
        AppLanguage.GERMAN -> "Makro aufzeichnen"
        AppLanguage.RUSSIAN -> "Записать макрос"
        AppLanguage.JAPANESE -> "マクロ記録"
        AppLanguage.KOREAN -> "매크로 기록"
    }

    val appModderActInfoPanel: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "信息面板"
        AppLanguage.ENGLISH -> "Info panel"
        AppLanguage.ARABIC -> "لوحة المعلومات"
        AppLanguage.PORTUGUESE -> "Painel de info"
        AppLanguage.SPANISH -> "Panel de info"
        AppLanguage.FRENCH -> "Panneau d'info"
        AppLanguage.GERMAN -> "Info-Panel"
        AppLanguage.RUSSIAN -> "Инфопанель"
        AppLanguage.JAPANESE -> "情報パネル"
        AppLanguage.KOREAN -> "정보 패널"
    }

    val appModderActCloseApp: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "关闭应用"
        AppLanguage.ENGLISH -> "Close app"
        AppLanguage.ARABIC -> "إغلاق التطبيق"
        AppLanguage.PORTUGUESE -> "Fechar app"
        AppLanguage.SPANISH -> "Cerrar app"
        AppLanguage.FRENCH -> "Fermer l'app"
        AppLanguage.GERMAN -> "App schließen"
        AppLanguage.RUSSIAN -> "Закрыть приложение"
        AppLanguage.JAPANESE -> "アプリを閉じる"
        AppLanguage.KOREAN -> "앱 종료"
    }

    val appModderActRestartApp: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "重启应用"
        AppLanguage.ENGLISH -> "Restart app"
        AppLanguage.ARABIC -> "إعادة تشغيل التطبيق"
        AppLanguage.PORTUGUESE -> "Reiniciar app"
        AppLanguage.SPANISH -> "Reiniciar app"
        AppLanguage.FRENCH -> "Redémarrer l'app"
        AppLanguage.GERMAN -> "App neu starten"
        AppLanguage.RUSSIAN -> "Перезапустить"
        AppLanguage.JAPANESE -> "アプリを再起動"
        AppLanguage.KOREAN -> "앱 재시작"
    }

    val appModderActClearCache: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "清除缓存"
        AppLanguage.ENGLISH -> "Clear cache"
        AppLanguage.ARABIC -> "مسح الكاش"
        AppLanguage.PORTUGUESE -> "Limpar cache"
        AppLanguage.SPANISH -> "Borrar caché"
        AppLanguage.FRENCH -> "Vider le cache"
        AppLanguage.GERMAN -> "Cache leeren"
        AppLanguage.RUSSIAN -> "Очистить кэш"
        AppLanguage.JAPANESE -> "キャッシュ削除"
        AppLanguage.KOREAN -> "캐시 지우기"
    }

    val appModderActHideButton: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "隐藏按钮"
        AppLanguage.ENGLISH -> "Hide button"
        AppLanguage.ARABIC -> "إخفاء الزر"
        AppLanguage.PORTUGUESE -> "Ocultar botão"
        AppLanguage.SPANISH -> "Ocultar botón"
        AppLanguage.FRENCH -> "Masquer le bouton"
        AppLanguage.GERMAN -> "Button ausblenden"
        AppLanguage.RUSSIAN -> "Скрыть кнопку"
        AppLanguage.JAPANESE -> "ボタンを隠す"
        AppLanguage.KOREAN -> "버튼 숨기기"
    }
}
