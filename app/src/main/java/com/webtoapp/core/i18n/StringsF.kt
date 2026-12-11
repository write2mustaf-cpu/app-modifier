package com.webtoapp.core.i18n

object StringsF {

    val apkToolTitle: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "解包应用并浏览文件"
        AppLanguage.ENGLISH -> "Unpack app and browse files"
        AppLanguage.ARABIC -> "فك التطبيق وتصفح ملفاته"
        AppLanguage.PORTUGUESE -> "Desempacotar e navegar"
        AppLanguage.SPANISH -> "Desempaquetar y explorar"
        AppLanguage.FRENCH -> "Décompresser et parcourir"
        AppLanguage.GERMAN -> "Entpacken und durchsuchen"
        AppLanguage.RUSSIAN -> "Распаковать и просмотреть"
        AppLanguage.JAPANESE -> "アプリを展開して閲覧"
        AppLanguage.KOREAN -> "앱 풀기 및 파일 탐색"
    }

    val apkToolSubtitle: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "解包、编辑并重新构建 APK"
        AppLanguage.ENGLISH -> "Unpack, edit and rebuild APKs"
        AppLanguage.ARABIC -> "فك وتعديل وإعادة بناء ملفات APK"
        AppLanguage.PORTUGUESE -> "Desempacotar, editar e reconstruir"
        AppLanguage.SPANISH -> "Desempaquetar, editar y reconstruir"
        AppLanguage.FRENCH -> "Décompresser, modifier, reconstruire"
        AppLanguage.GERMAN -> "Entpacken, bearbeiten, neu bauen"
        AppLanguage.RUSSIAN -> "Распаковка, правка, сборка"
        AppLanguage.JAPANESE -> "展開・編集・再ビルド"
        AppLanguage.KOREAN -> "풀기·편집·다시 빌드"
    }

    val apkToolPickFile: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "选择 APK / APKS / XAPK"
        AppLanguage.ENGLISH -> "Choose APK / APKS / XAPK"
        AppLanguage.ARABIC -> "اختيار ملف APK أو APKS أو XAPK"
        AppLanguage.PORTUGUESE -> "Escolher APK / APKS / XAPK"
        AppLanguage.SPANISH -> "Elegir APK / APKS / XAPK"
        AppLanguage.FRENCH -> "Choisir APK / APKS / XAPK"
        AppLanguage.GERMAN -> "APK / APKS / XAPK wählen"
        AppLanguage.RUSSIAN -> "Выбрать APK / APKS / XAPK"
        AppLanguage.JAPANESE -> "APK / APKS / XAPK を選択"
        AppLanguage.KOREAN -> "APK / APKS / XAPK 선택"
    }

    val apkToolPickInstalled: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "已安装的应用"
        AppLanguage.ENGLISH -> "Installed app"
        AppLanguage.ARABIC -> "تطبيق مثبت"
        AppLanguage.PORTUGUESE -> "Aplicativo instalado"
        AppLanguage.SPANISH -> "Aplicación instalada"
        AppLanguage.FRENCH -> "Application installée"
        AppLanguage.GERMAN -> "Installierte App"
        AppLanguage.RUSSIAN -> "Установленное приложение"
        AppLanguage.JAPANESE -> "インストール済みアプリ"
        AppLanguage.KOREAN -> "설치된 앱"
    }

    val apkToolProjects: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "项目"
        AppLanguage.ENGLISH -> "Projects"
        AppLanguage.ARABIC -> "المشاريع"
        AppLanguage.PORTUGUESE -> "Projetos"
        AppLanguage.SPANISH -> "Proyectos"
        AppLanguage.FRENCH -> "Projets"
        AppLanguage.GERMAN -> "Projekte"
        AppLanguage.RUSSIAN -> "Проекты"
        AppLanguage.JAPANESE -> "プロジェクト"
        AppLanguage.KOREAN -> "프로젝트"
    }

    val apkToolInfo: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "应用信息"
        AppLanguage.ENGLISH -> "App info"
        AppLanguage.ARABIC -> "معلومات التطبيق"
        AppLanguage.PORTUGUESE -> "Informações"
        AppLanguage.SPANISH -> "Información"
        AppLanguage.FRENCH -> "Informations"
        AppLanguage.GERMAN -> "App-Info"
        AppLanguage.RUSSIAN -> "Информация"
        AppLanguage.JAPANESE -> "アプリ情報"
        AppLanguage.KOREAN -> "앱 정보"
    }

    val apkToolPackage: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "包名"
        AppLanguage.ENGLISH -> "Package"
        AppLanguage.ARABIC -> "الحزمة"
        AppLanguage.PORTUGUESE -> "Pacote"
        AppLanguage.SPANISH -> "Paquete"
        AppLanguage.FRENCH -> "Paquet"
        AppLanguage.GERMAN -> "Paket"
        AppLanguage.RUSSIAN -> "Пакет"
        AppLanguage.JAPANESE -> "パッケージ"
        AppLanguage.KOREAN -> "패키지"
    }

    val apkToolVersion: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "版本"
        AppLanguage.ENGLISH -> "Version"
        AppLanguage.ARABIC -> "الإصدار"
        AppLanguage.PORTUGUESE -> "Versão"
        AppLanguage.SPANISH -> "Versión"
        AppLanguage.FRENCH -> "Version"
        AppLanguage.GERMAN -> "Version"
        AppLanguage.RUSSIAN -> "Версия"
        AppLanguage.JAPANESE -> "バージョン"
        AppLanguage.KOREAN -> "버전"
    }

    val apkToolSdk: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "SDK"
        AppLanguage.ENGLISH -> "SDK"
        AppLanguage.ARABIC -> "SDK"
        AppLanguage.PORTUGUESE -> "SDK"
        AppLanguage.SPANISH -> "SDK"
        AppLanguage.FRENCH -> "SDK"
        AppLanguage.GERMAN -> "SDK"
        AppLanguage.RUSSIAN -> "SDK"
        AppLanguage.JAPANESE -> "SDK"
        AppLanguage.KOREAN -> "SDK"
    }

    val apkToolPermissions: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "权限"
        AppLanguage.ENGLISH -> "Permissions"
        AppLanguage.ARABIC -> "الأذونات"
        AppLanguage.PORTUGUESE -> "Permissões"
        AppLanguage.SPANISH -> "Permisos"
        AppLanguage.FRENCH -> "Autorisations"
        AppLanguage.GERMAN -> "Berechtigungen"
        AppLanguage.RUSSIAN -> "Разрешения"
        AppLanguage.JAPANESE -> "権限"
        AppLanguage.KOREAN -> "권한"
    }

    val apkToolSignature: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "签名"
        AppLanguage.ENGLISH -> "Signature"
        AppLanguage.ARABIC -> "التوقيع"
        AppLanguage.PORTUGUESE -> "Assinatura"
        AppLanguage.SPANISH -> "Firma"
        AppLanguage.FRENCH -> "Signature"
        AppLanguage.GERMAN -> "Signatur"
        AppLanguage.RUSSIAN -> "Подпись"
        AppLanguage.JAPANESE -> "署名"
        AppLanguage.KOREAN -> "서명"
    }

    val apkToolSize: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "大小"
        AppLanguage.ENGLISH -> "Size"
        AppLanguage.ARABIC -> "الحجم"
        AppLanguage.PORTUGUESE -> "Tamanho"
        AppLanguage.SPANISH -> "Tamaño"
        AppLanguage.FRENCH -> "Taille"
        AppLanguage.GERMAN -> "Größe"
        AppLanguage.RUSSIAN -> "Размер"
        AppLanguage.JAPANESE -> "サイズ"
        AppLanguage.KOREAN -> "크기"
    }

    val apkToolEntries: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "文件数"
        AppLanguage.ENGLISH -> "Files"
        AppLanguage.ARABIC -> "عدد الملفات"
        AppLanguage.PORTUGUESE -> "Arquivos"
        AppLanguage.SPANISH -> "Archivos"
        AppLanguage.FRENCH -> "Fichiers"
        AppLanguage.GERMAN -> "Dateien"
        AppLanguage.RUSSIAN -> "Файлы"
        AppLanguage.JAPANESE -> "ファイル数"
        AppLanguage.KOREAN -> "파일 수"
    }

    val apkToolSplits: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "拆分 APK"
        AppLanguage.ENGLISH -> "Split APKs"
        AppLanguage.ARABIC -> "ملفات التجزئة"
        AppLanguage.PORTUGUESE -> "APKs divididos"
        AppLanguage.SPANISH -> "APKs divididos"
        AppLanguage.FRENCH -> "APK fractionnés"
        AppLanguage.GERMAN -> "Split-APKs"
        AppLanguage.RUSSIAN -> "Split APK"
        AppLanguage.JAPANESE -> "分割 APK"
        AppLanguage.KOREAN -> "분할 APK"
    }

    val apkToolUnpackFull: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "完整解包（smali + 资源）"
        AppLanguage.ENGLISH -> "Full unpack (smali + resources)"
        AppLanguage.ARABIC -> "فك كامل (smali والموارد)"
        AppLanguage.PORTUGUESE -> "Completo (smali + recursos)"
        AppLanguage.SPANISH -> "Completo (smali + recursos)"
        AppLanguage.FRENCH -> "Complet (smali + ressources)"
        AppLanguage.GERMAN -> "Vollständig (smali + Ressourcen)"
        AppLanguage.RUSSIAN -> "Полная (smali + ресурсы)"
        AppLanguage.JAPANESE -> "完全展開（smali＋リソース）"
        AppLanguage.KOREAN -> "전체 풀기 (smali + 리소스)"
    }

    val apkToolUnpackResources: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "仅资源"
        AppLanguage.ENGLISH -> "Resources only"
        AppLanguage.ARABIC -> "موارد فقط"
        AppLanguage.PORTUGUESE -> "Somente recursos"
        AppLanguage.SPANISH -> "Solo recursos"
        AppLanguage.FRENCH -> "Ressources seulement"
        AppLanguage.GERMAN -> "Nur Ressourcen"
        AppLanguage.RUSSIAN -> "Только ресурсы"
        AppLanguage.JAPANESE -> "リソースのみ"
        AppLanguage.KOREAN -> "리소스만"
    }

    val apkToolStartUnpack: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "开始解包"
        AppLanguage.ENGLISH -> "Start unpacking"
        AppLanguage.ARABIC -> "ابدأ الفك"
        AppLanguage.PORTUGUESE -> "Iniciar desempacotamento"
        AppLanguage.SPANISH -> "Iniciar desempaquetado"
        AppLanguage.FRENCH -> "Démarrer la décompression"
        AppLanguage.GERMAN -> "Entpacken starten"
        AppLanguage.RUSSIAN -> "Начать распаковку"
        AppLanguage.JAPANESE -> "展開を開始"
        AppLanguage.KOREAN -> "풀기 시작"
    }

    val apkToolUnpacking: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "正在解包…"
        AppLanguage.ENGLISH -> "Unpacking…"
        AppLanguage.ARABIC -> "جارٍ الفك…"
        AppLanguage.PORTUGUESE -> "Desempacotando…"
        AppLanguage.SPANISH -> "Desempaquetando…"
        AppLanguage.FRENCH -> "Décompression…"
        AppLanguage.GERMAN -> "Entpacken…"
        AppLanguage.RUSSIAN -> "Распаковка…"
        AppLanguage.JAPANESE -> "展開中…"
        AppLanguage.KOREAN -> "푸는 중…"
    }

    val apkToolCancel: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "取消"
        AppLanguage.ENGLISH -> "Cancel"
        AppLanguage.ARABIC -> "إلغاء"
        AppLanguage.PORTUGUESE -> "Cancelar"
        AppLanguage.SPANISH -> "Cancelar"
        AppLanguage.FRENCH -> "Annuler"
        AppLanguage.GERMAN -> "Abbrechen"
        AppLanguage.RUSSIAN -> "Отмена"
        AppLanguage.JAPANESE -> "キャンセル"
        AppLanguage.KOREAN -> "취소"
    }

    val apkToolFiles: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "文件"
        AppLanguage.ENGLISH -> "Files"
        AppLanguage.ARABIC -> "الملفات"
        AppLanguage.PORTUGUESE -> "Arquivos"
        AppLanguage.SPANISH -> "Archivos"
        AppLanguage.FRENCH -> "Fichiers"
        AppLanguage.GERMAN -> "Dateien"
        AppLanguage.RUSSIAN -> "Файлы"
        AppLanguage.JAPANESE -> "ファイル"
        AppLanguage.KOREAN -> "파일"
    }

    val apkToolChanges: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "更改"
        AppLanguage.ENGLISH -> "Changes"
        AppLanguage.ARABIC -> "التغييرات"
        AppLanguage.PORTUGUESE -> "Alterações"
        AppLanguage.SPANISH -> "Cambios"
        AppLanguage.FRENCH -> "Modifications"
        AppLanguage.GERMAN -> "Änderungen"
        AppLanguage.RUSSIAN -> "Изменения"
        AppLanguage.JAPANESE -> "変更"
        AppLanguage.KOREAN -> "변경 사항"
    }

    val apkToolBuild: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "构建"
        AppLanguage.ENGLISH -> "Build"
        AppLanguage.ARABIC -> "بناء"
        AppLanguage.PORTUGUESE -> "Compilar"
        AppLanguage.SPANISH -> "Compilar"
        AppLanguage.FRENCH -> "Compiler"
        AppLanguage.GERMAN -> "Bauen"
        AppLanguage.RUSSIAN -> "Собрать"
        AppLanguage.JAPANESE -> "ビルド"
        AppLanguage.KOREAN -> "빌드"
    }

    val apkToolStrings: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "字符串表"
        AppLanguage.ENGLISH -> "Strings table"
        AppLanguage.ARABIC -> "جدول النصوص"
        AppLanguage.PORTUGUESE -> "Tabela de textos"
        AppLanguage.SPANISH -> "Tabla de textos"
        AppLanguage.FRENCH -> "Table des textes"
        AppLanguage.GERMAN -> "Texttabelle"
        AppLanguage.RUSSIAN -> "Таблица строк"
        AppLanguage.JAPANESE -> "文字列テーブル"
        AppLanguage.KOREAN -> "문자열 표"
    }

    val apkToolJava: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "Java 代码（只读）"
        AppLanguage.ENGLISH -> "Java (read-only)"
        AppLanguage.ARABIC -> "Java (للقراءة فقط)"
        AppLanguage.PORTUGUESE -> "Java (somente leitura)"
        AppLanguage.SPANISH -> "Java (solo lectura)"
        AppLanguage.FRENCH -> "Java (lecture seule)"
        AppLanguage.GERMAN -> "Java (nur lesen)"
        AppLanguage.RUSSIAN -> "Java (только чтение)"
        AppLanguage.JAPANESE -> "Java（閲覧のみ）"
        AppLanguage.KOREAN -> "Java (읽기 전용)"
    }

    val apkToolSave: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "保存"
        AppLanguage.ENGLISH -> "Save"
        AppLanguage.ARABIC -> "حفظ"
        AppLanguage.PORTUGUESE -> "Salvar"
        AppLanguage.SPANISH -> "Guardar"
        AppLanguage.FRENCH -> "Enregistrer"
        AppLanguage.GERMAN -> "Speichern"
        AppLanguage.RUSSIAN -> "Сохранить"
        AppLanguage.JAPANESE -> "保存"
        AppLanguage.KOREAN -> "저장"
    }

    val apkToolUndo: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "撤销"
        AppLanguage.ENGLISH -> "Undo"
        AppLanguage.ARABIC -> "تراجع"
        AppLanguage.PORTUGUESE -> "Desfazer"
        AppLanguage.SPANISH -> "Deshacer"
        AppLanguage.FRENCH -> "Annuler"
        AppLanguage.GERMAN -> "Rückgängig"
        AppLanguage.RUSSIAN -> "Отменить"
        AppLanguage.JAPANESE -> "元に戻す"
        AppLanguage.KOREAN -> "실행 취소"
    }

    val apkToolRedo: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "重做"
        AppLanguage.ENGLISH -> "Redo"
        AppLanguage.ARABIC -> "إعادة"
        AppLanguage.PORTUGUESE -> "Refazer"
        AppLanguage.SPANISH -> "Rehacer"
        AppLanguage.FRENCH -> "Rétablir"
        AppLanguage.GERMAN -> "Wiederholen"
        AppLanguage.RUSSIAN -> "Повторить"
        AppLanguage.JAPANESE -> "やり直す"
        AppLanguage.KOREAN -> "다시 실행"
    }

    val apkToolValid: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "有效"
        AppLanguage.ENGLISH -> "Valid"
        AppLanguage.ARABIC -> "صالح"
        AppLanguage.PORTUGUESE -> "Válido"
        AppLanguage.SPANISH -> "Válido"
        AppLanguage.FRENCH -> "Valide"
        AppLanguage.GERMAN -> "Gültig"
        AppLanguage.RUSSIAN -> "Корректно"
        AppLanguage.JAPANESE -> "有効"
        AppLanguage.KOREAN -> "유효"
    }

    val apkToolInvalid: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "无效"
        AppLanguage.ENGLISH -> "Invalid"
        AppLanguage.ARABIC -> "غير صالح"
        AppLanguage.PORTUGUESE -> "Inválido"
        AppLanguage.SPANISH -> "Inválido"
        AppLanguage.FRENCH -> "Invalide"
        AppLanguage.GERMAN -> "Ungültig"
        AppLanguage.RUSSIAN -> "Ошибка"
        AppLanguage.JAPANESE -> "無効"
        AppLanguage.KOREAN -> "잘못됨"
    }

    val apkToolLine: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "行"
        AppLanguage.ENGLISH -> "Line"
        AppLanguage.ARABIC -> "سطر"
        AppLanguage.PORTUGUESE -> "Linha"
        AppLanguage.SPANISH -> "Línea"
        AppLanguage.FRENCH -> "Ligne"
        AppLanguage.GERMAN -> "Zeile"
        AppLanguage.RUSSIAN -> "Строка"
        AppLanguage.JAPANESE -> "行"
        AppLanguage.KOREAN -> "줄"
    }

    val apkToolAddTranslation: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "添加翻译"
        AppLanguage.ENGLISH -> "Add translation"
        AppLanguage.ARABIC -> "إضافة ترجمة"
        AppLanguage.PORTUGUESE -> "Adicionar tradução"
        AppLanguage.SPANISH -> "Añadir traducción"
        AppLanguage.FRENCH -> "Ajouter une traduction"
        AppLanguage.GERMAN -> "Übersetzung hinzufügen"
        AppLanguage.RUSSIAN -> "Добавить перевод"
        AppLanguage.JAPANESE -> "翻訳を追加"
        AppLanguage.KOREAN -> "번역 추가"
    }

    val apkToolImageSize: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "尺寸"
        AppLanguage.ENGLISH -> "Size"
        AppLanguage.ARABIC -> "المقاس"
        AppLanguage.PORTUGUESE -> "Dimensões"
        AppLanguage.SPANISH -> "Tamaño"
        AppLanguage.FRENCH -> "Dimensions"
        AppLanguage.GERMAN -> "Größe"
        AppLanguage.RUSSIAN -> "Размер"
        AppLanguage.JAPANESE -> "サイズ"
        AppLanguage.KOREAN -> "크기"
    }

    val apkToolReplaceImage: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "替换图片"
        AppLanguage.ENGLISH -> "Replace image"
        AppLanguage.ARABIC -> "استبدال الصورة"
        AppLanguage.PORTUGUESE -> "Substituir imagem"
        AppLanguage.SPANISH -> "Reemplazar imagen"
        AppLanguage.FRENCH -> "Remplacer l'image"
        AppLanguage.GERMAN -> "Bild ersetzen"
        AppLanguage.RUSSIAN -> "Заменить изображение"
        AppLanguage.JAPANESE -> "画像を置換"
        AppLanguage.KOREAN -> "이미지 교체"
    }

    val apkToolSameSize: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "尺寸必须相同"
        AppLanguage.ENGLISH -> "Must be the same size"
        AppLanguage.ARABIC -> "يجب أن يكون المقاس مطابقًا"
        AppLanguage.PORTUGUESE -> "Mesmo tamanho obrigatório"
        AppLanguage.SPANISH -> "Debe ser el mismo tamaño"
        AppLanguage.FRENCH -> "Même taille requise"
        AppLanguage.GERMAN -> "Gleiche Größe nötig"
        AppLanguage.RUSSIAN -> "Нужен тот же размер"
        AppLanguage.JAPANESE -> "同じサイズが必要"
        AppLanguage.KOREAN -> "같은 크기여야 함"
    }

    val apkToolReadOnly: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "只读"
        AppLanguage.ENGLISH -> "Read-only"
        AppLanguage.ARABIC -> "للقراءة فقط"
        AppLanguage.PORTUGUESE -> "Somente leitura"
        AppLanguage.SPANISH -> "Solo lectura"
        AppLanguage.FRENCH -> "Lecture seule"
        AppLanguage.GERMAN -> "Nur lesen"
        AppLanguage.RUSSIAN -> "Только чтение"
        AppLanguage.JAPANESE -> "閲覧のみ"
        AppLanguage.KOREAN -> "읽기 전용"
    }

    val apkToolStartBuild: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "开始构建"
        AppLanguage.ENGLISH -> "Start build"
        AppLanguage.ARABIC -> "ابدأ البناء"
        AppLanguage.PORTUGUESE -> "Compilar"
        AppLanguage.SPANISH -> "Compilar"
        AppLanguage.FRENCH -> "Compiler"
        AppLanguage.GERMAN -> "Bauen starten"
        AppLanguage.RUSSIAN -> "Начать сборку"
        AppLanguage.JAPANESE -> "ビルド開始"
        AppLanguage.KOREAN -> "빌드 시작"
    }

    val apkToolBuilding: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "正在构建…"
        AppLanguage.ENGLISH -> "Building…"
        AppLanguage.ARABIC -> "جارٍ البناء…"
        AppLanguage.PORTUGUESE -> "Compilando…"
        AppLanguage.SPANISH -> "Compilando…"
        AppLanguage.FRENCH -> "Compilation…"
        AppLanguage.GERMAN -> "Bauen…"
        AppLanguage.RUSSIAN -> "Сборка…"
        AppLanguage.JAPANESE -> "ビルド中…"
        AppLanguage.KOREAN -> "빌드 중…"
    }

    val apkToolBuildSuccess: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "构建并签名成功"
        AppLanguage.ENGLISH -> "Built and signed"
        AppLanguage.ARABIC -> "تم البناء والتوقيع بنجاح"
        AppLanguage.PORTUGUESE -> "Compilado e assinado"
        AppLanguage.SPANISH -> "Compilado y firmado"
        AppLanguage.FRENCH -> "Compilé et signé"
        AppLanguage.GERMAN -> "Gebaut und signiert"
        AppLanguage.RUSSIAN -> "Собрано и подписано"
        AppLanguage.JAPANESE -> "ビルドと署名が完了"
        AppLanguage.KOREAN -> "빌드 및 서명 완료"
    }

    val apkToolBuildFailed: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "构建失败"
        AppLanguage.ENGLISH -> "Build failed"
        AppLanguage.ARABIC -> "فشل البناء"
        AppLanguage.PORTUGUESE -> "Falha na compilação"
        AppLanguage.SPANISH -> "Error de compilación"
        AppLanguage.FRENCH -> "Échec de compilation"
        AppLanguage.GERMAN -> "Bauen fehlgeschlagen"
        AppLanguage.RUSSIAN -> "Ошибка сборки"
        AppLanguage.JAPANESE -> "ビルド失敗"
        AppLanguage.KOREAN -> "빌드 실패"
    }

    val apkToolOpenError: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "打开出错的文件"
        AppLanguage.ENGLISH -> "Open the failing file"
        AppLanguage.ARABIC -> "افتح الملف عند الخطأ"
        AppLanguage.PORTUGUESE -> "Abrir o arquivo"
        AppLanguage.SPANISH -> "Abrir el archivo"
        AppLanguage.FRENCH -> "Ouvrir le fichier"
        AppLanguage.GERMAN -> "Datei öffnen"
        AppLanguage.RUSSIAN -> "Открыть файл"
        AppLanguage.JAPANESE -> "エラー箇所を開く"
        AppLanguage.KOREAN -> "오류 파일 열기"
    }

    val apkToolLog: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "日志"
        AppLanguage.ENGLISH -> "Log"
        AppLanguage.ARABIC -> "السجل"
        AppLanguage.PORTUGUESE -> "Registro"
        AppLanguage.SPANISH -> "Registro"
        AppLanguage.FRENCH -> "Journal"
        AppLanguage.GERMAN -> "Protokoll"
        AppLanguage.RUSSIAN -> "Журнал"
        AppLanguage.JAPANESE -> "ログ"
        AppLanguage.KOREAN -> "로그"
    }

    val apkToolVerified: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "签名已验证"
        AppLanguage.ENGLISH -> "Signature verified"
        AppLanguage.ARABIC -> "تم التحقق من التوقيع"
        AppLanguage.PORTUGUESE -> "Assinatura verificada"
        AppLanguage.SPANISH -> "Firma verificada"
        AppLanguage.FRENCH -> "Signature vérifiée"
        AppLanguage.GERMAN -> "Signatur geprüft"
        AppLanguage.RUSSIAN -> "Подпись проверена"
        AppLanguage.JAPANESE -> "署名を確認済み"
        AppLanguage.KOREAN -> "서명 확인됨"
    }

    val apkToolUnverified: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "未验证"
        AppLanguage.ENGLISH -> "Unverified"
        AppLanguage.ARABIC -> "غير متحقق"
        AppLanguage.PORTUGUESE -> "Não verificado"
        AppLanguage.SPANISH -> "No verificado"
        AppLanguage.FRENCH -> "Non vérifiée"
        AppLanguage.GERMAN -> "Ungeprüft"
        AppLanguage.RUSSIAN -> "Не проверено"
        AppLanguage.JAPANESE -> "未確認"
        AppLanguage.KOREAN -> "미확인"
    }

    val apkToolNoChanges: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "没有更改"
        AppLanguage.ENGLISH -> "No changes"
        AppLanguage.ARABIC -> "لا تغييرات"
        AppLanguage.PORTUGUESE -> "Sem alterações"
        AppLanguage.SPANISH -> "Sin cambios"
        AppLanguage.FRENCH -> "Aucune modification"
        AppLanguage.GERMAN -> "Keine Änderungen"
        AppLanguage.RUSSIAN -> "Нет изменений"
        AppLanguage.JAPANESE -> "変更なし"
        AppLanguage.KOREAN -> "변경 없음"
    }

    val apkToolDiff: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "比较"
        AppLanguage.ENGLISH -> "Compare"
        AppLanguage.ARABIC -> "المقارنة"
        AppLanguage.PORTUGUESE -> "Comparar"
        AppLanguage.SPANISH -> "Comparar"
        AppLanguage.FRENCH -> "Comparer"
        AppLanguage.GERMAN -> "Vergleichen"
        AppLanguage.RUSSIAN -> "Сравнить"
        AppLanguage.JAPANESE -> "比較"
        AppLanguage.KOREAN -> "비교"
    }

    val apkToolRestore: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "恢复"
        AppLanguage.ENGLISH -> "Restore"
        AppLanguage.ARABIC -> "استرجاع"
        AppLanguage.PORTUGUESE -> "Restaurar"
        AppLanguage.SPANISH -> "Restaurar"
        AppLanguage.FRENCH -> "Restaurer"
        AppLanguage.GERMAN -> "Wiederherstellen"
        AppLanguage.RUSSIAN -> "Восстановить"
        AppLanguage.JAPANESE -> "復元"
        AppLanguage.KOREAN -> "복원"
    }

    val apkToolExport: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "导出"
        AppLanguage.ENGLISH -> "Export"
        AppLanguage.ARABIC -> "تصدير"
        AppLanguage.PORTUGUESE -> "Exportar"
        AppLanguage.SPANISH -> "Exportar"
        AppLanguage.FRENCH -> "Exporter"
        AppLanguage.GERMAN -> "Exportieren"
        AppLanguage.RUSSIAN -> "Экспорт"
        AppLanguage.JAPANESE -> "エクスポート"
        AppLanguage.KOREAN -> "내보내기"
    }

    val apkToolImport: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "导入"
        AppLanguage.ENGLISH -> "Import"
        AppLanguage.ARABIC -> "استيراد"
        AppLanguage.PORTUGUESE -> "Importar"
        AppLanguage.SPANISH -> "Importar"
        AppLanguage.FRENCH -> "Importer"
        AppLanguage.GERMAN -> "Importieren"
        AppLanguage.RUSSIAN -> "Импорт"
        AppLanguage.JAPANESE -> "インポート"
        AppLanguage.KOREAN -> "가져오기"
    }

    val apkToolShare: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "分享"
        AppLanguage.ENGLISH -> "Share"
        AppLanguage.ARABIC -> "مشاركة"
        AppLanguage.PORTUGUESE -> "Compartilhar"
        AppLanguage.SPANISH -> "Compartir"
        AppLanguage.FRENCH -> "Partager"
        AppLanguage.GERMAN -> "Teilen"
        AppLanguage.RUSSIAN -> "Поделиться"
        AppLanguage.JAPANESE -> "共有"
        AppLanguage.KOREAN -> "공유"
    }

    val apkToolSearch: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "搜索"
        AppLanguage.ENGLISH -> "Search"
        AppLanguage.ARABIC -> "بحث"
        AppLanguage.PORTUGUESE -> "Pesquisar"
        AppLanguage.SPANISH -> "Buscar"
        AppLanguage.FRENCH -> "Rechercher"
        AppLanguage.GERMAN -> "Suchen"
        AppLanguage.RUSSIAN -> "Поиск"
        AppLanguage.JAPANESE -> "検索"
        AppLanguage.KOREAN -> "검색"
    }

    val apkToolReplaceAll: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "全部替换"
        AppLanguage.ENGLISH -> "Replace all"
        AppLanguage.ARABIC -> "استبدال الكل"
        AppLanguage.PORTUGUESE -> "Substituir tudo"
        AppLanguage.SPANISH -> "Reemplazar todo"
        AppLanguage.FRENCH -> "Tout remplacer"
        AppLanguage.GERMAN -> "Alle ersetzen"
        AppLanguage.RUSSIAN -> "Заменить всё"
        AppLanguage.JAPANESE -> "すべて置換"
        AppLanguage.KOREAN -> "모두 바꾸기"
    }

    val apkToolFavorites: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "收藏"
        AppLanguage.ENGLISH -> "Favorites"
        AppLanguage.ARABIC -> "المفضلة"
        AppLanguage.PORTUGUESE -> "Favoritos"
        AppLanguage.SPANISH -> "Favoritos"
        AppLanguage.FRENCH -> "Favoris"
        AppLanguage.GERMAN -> "Favoriten"
        AppLanguage.RUSSIAN -> "Избранное"
        AppLanguage.JAPANESE -> "お気に入り"
        AppLanguage.KOREAN -> "즐겨찾기"
    }

    val apkToolRecent: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "最近"
        AppLanguage.ENGLISH -> "Recent"
        AppLanguage.ARABIC -> "الأخيرة"
        AppLanguage.PORTUGUESE -> "Recentes"
        AppLanguage.SPANISH -> "Recientes"
        AppLanguage.FRENCH -> "Récents"
        AppLanguage.GERMAN -> "Zuletzt"
        AppLanguage.RUSSIAN -> "Недавние"
        AppLanguage.JAPANESE -> "最近"
        AppLanguage.KOREAN -> "최근"
    }

    val apkToolDeleteProject: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "删除项目"
        AppLanguage.ENGLISH -> "Delete project"
        AppLanguage.ARABIC -> "حذف المشروع"
        AppLanguage.PORTUGUESE -> "Excluir projeto"
        AppLanguage.SPANISH -> "Eliminar proyecto"
        AppLanguage.FRENCH -> "Supprimer le projet"
        AppLanguage.GERMAN -> "Projekt löschen"
        AppLanguage.RUSSIAN -> "Удалить проект"
        AppLanguage.JAPANESE -> "プロジェクトを削除"
        AppLanguage.KOREAN -> "프로젝트 삭제"
    }

    val apkToolInstallPermission: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "需要允许安装应用"
        AppLanguage.ENGLISH -> "Install permission required"
        AppLanguage.ARABIC -> "يلزم السماح بتثبيت التطبيقات"
        AppLanguage.PORTUGUESE -> "Permissão de instalação necessária"
        AppLanguage.SPANISH -> "Se requiere permiso de instalación"
        AppLanguage.FRENCH -> "Autorisation d'installation requise"
        AppLanguage.GERMAN -> "Installationsberechtigung nötig"
        AppLanguage.RUSSIAN -> "Нужно разрешение на установку"
        AppLanguage.JAPANESE -> "インストール許可が必要"
        AppLanguage.KOREAN -> "설치 권한 필요"
    }

    val apkToolProjectSize: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "项目大小"
        AppLanguage.ENGLISH -> "Project size"
        AppLanguage.ARABIC -> "حجم المشروع"
        AppLanguage.PORTUGUESE -> "Tamanho do projeto"
        AppLanguage.SPANISH -> "Tamaño del proyecto"
        AppLanguage.FRENCH -> "Taille du projet"
        AppLanguage.GERMAN -> "Projektgröße"
        AppLanguage.RUSSIAN -> "Размер проекта"
        AppLanguage.JAPANESE -> "プロジェクト容量"
        AppLanguage.KOREAN -> "프로젝트 크기"
    }

    val apkToolOpen: String get() = when (Strings.lang) {
        AppLanguage.CHINESE -> "打开"
        AppLanguage.ENGLISH -> "Open"
        AppLanguage.ARABIC -> "فتح"
        AppLanguage.PORTUGUESE -> "Abrir"
        AppLanguage.SPANISH -> "Abrir"
        AppLanguage.FRENCH -> "Ouvrir"
        AppLanguage.GERMAN -> "Öffnen"
        AppLanguage.RUSSIAN -> "Открыть"
        AppLanguage.JAPANESE -> "開く"
        AppLanguage.KOREAN -> "열기"
    }

}
