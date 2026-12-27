# Einkaufsliste – Android-App mit Widget

Eigenständig, ohne Server und ohne claude.ai. App und Widget nutzen dieselbe Liste (Store.kt).

## APK ohne Android Studio (GitHub)
1. Auf github.com ein neues, privates Repository anlegen.
2. "uploading an existing file" wählen und den ganzen Inhalt dieses Ordners hochladen
   (auch den versteckten Ordner .github) und committen.
3. Reiter "Actions" öffnen, der Lauf "APK bauen" startet automatisch (ca. 3-5 Minuten).
4. Im fertigen Lauf unten unter "Artifacts" Einkaufsliste-APK herunterladen, entpacken,
   app-debug.apk auf dem Handy öffnen und installieren (Installation aus dieser Quelle erlauben).
5. Widget: Startbildschirm lange drücken > Widgets > Einkaufsliste.

Widget: Tipp auf Kopfzeile öffnet die App, Tipp auf einen Artikel hakt ihn ab.
Die App übernimmt Änderungen vom Widget beim Öffnen.

Hinweis: Das Projekt wurde ohne Android-SDK geschrieben und nicht kompiliert.
Falls der Build fehlschlägt, den Fehlertext aus dem Actions-Log an Claude schicken.
