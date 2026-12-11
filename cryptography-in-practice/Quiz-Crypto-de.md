# Quiz: Kryptographie in der Praxis

Die folgenden Fragen beziehen sich auf die Beispiele in diesem Verzeichnis.
Jede Frage hat vier Antwortmöglichkeiten, und **1 bis 4 Antworten sind richtig**.
Wählen Sie **alle** richtigen Antworten aus.


## Fragen

### Frage 1: Zufallszahlen

Die Beispiele in `RandomNumbers` enthalten folgenden Code:

```Java
Random rand = new Random(0L);
rand.nextBytes(bytes);

double value = Math.random();

SecureRandom random = new SecureRandom();
random.nextBytes(bytes);
```

Welche Aussagen sind richtig?

- [ ] A) `Math.random()` ist kryptographisch sicher, da es eine statische
  Methode der Java-Standardbibliothek ist.
- [ ] B) `new Random(0L)` erzeugt bei jedem Programmlauf dieselbe
  Folge von Bytes.
- [ ] C) `java.util.Random` ist zur Erzeugung geheimer Schlüssel geeignet,
  solange es mit der aktuellen Systemzeit initialisiert wird.
- [ ] D) Ein `SecureRandom.getInstance("SHA1PRNG")`-Objekt, das vor seiner
  ersten Verwendung über `setSeed()` mit einem konstanten Wert
  initialisiert wird, erzeugt trotzdem unvorhersagbare Ausgaben.


### Frage 2: Message Digest

`SHATest` berechnet einen SHA-256-Hash:

```Java
MessageDigest algorithm = MessageDigest.getInstance("SHA-256");
algorithm.update(inBytes);
byte[] bytes = algorithm.digest();

assertEquals(64, Hex.encodeHexString(bytes).length());
assertEquals(44, Base64.encodeBase64String(bytes).length());
```

Welche Aussagen sind richtig?

- [ ] A) Der SHA-256-Digest ist immer 32 Bytes lang, unabhängig von der
  Länge der Eingabenachricht.
- [ ] B) Der Hex-String (64 Zeichen) und der Base64-String
  (44 Zeichen) repräsentieren dieselben 32 Bytes.
- [ ] C) Die Änderung eines einzelnen Bits der Eingabenachricht führt zu
  einer unvorhersagbaren Änderung des Digests.
- [ ] D) Eine veröffentlichte SHA-256-Prüfsumme schützt einen Download
  sogar vor einem Angreifer, der sowohl die Datei als auch die Prüfsumme
  auf der Website ersetzen kann.


### Frage 3: Salted Passwort-Hashes

`PasswordEncrypter` speichert Passwörter wie folgt:

```Java
byte[] salt = new byte[16];
random.nextBytes(salt);
...
MessageDigest md = MessageDigest.getInstance("SHA-256");
md.update(salt);
md.update(password);
byte[] hash = md.digest();
// result = salt + hash
...
return Arrays.equals(result, encryptedPassword);
```

Welche Aussagen sind richtig?

- [ ] A) Durch den zufälligen Salt erhalten zwei Benutzer mit demselben
  Passwort unterschiedliche Hashwerte, und vorberechnete Tabellen
  (Rainbow Tables) sind nutzlos.
- [ ] B) Der Salt muss geheim gehalten werden, sonst ist ein salted
  Hash nicht sicherer als ein unsalted Hash.
- [ ] C) Eine einzelne SHA-256-Berechnung ist sehr schnell, daher ist
  ein Wörterbuchangriff auf einen einzelnen gestohlenen Hash (wie in
  `Password-BruteForceAttack`) immer noch günstig.
- [ ] D) `Arrays.equals()` kehrt beim ersten unterschiedlichen Byte
  zurück; `MessageDigest.isEqual()` vergleicht in konstanter Zeit und
  vermeidet einen Timing-Seitenkanal.


### Frage 4: Schlüsselableitungsfunktionen

Die Beispiele verwenden folgende Passwort-Hashfunktionen:

```Java
// PBKDF2
PBEKeySpec spec = new PBEKeySpec(chars, salt, 1024, 64 * 8);
SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1");
String storedPassword = iterations + ":" + salt + ":" + hash;

// BCrypt
BCrypt.gensalt(12);

// scrypt
SCryptUtil.scrypt(password, 16, 8, 1);
```

Welche Aussagen sind richtig?

- [ ] A) Wird die Iterationszahl zusammen mit Salt und Hash gespeichert,
  kann der Arbeitsfaktor später für neue Hashes erhöht werden, während
  alte Hashes weiterhin überprüft werden können.
- [ ] B) 1024 Iterationen von PBKDF2 liegen weit unter den aktuellen
  Empfehlungen für die Speicherung von Passwörtern.
- [ ] C) Die Erhöhung des BCrypt-Kostenfaktors von 10 auf 12 macht jede
  Hashberechnung etwa viermal langsamer.
- [ ] D) scrypt ist speicherintensiv (memory-hard), was Angriffe mit GPUs
  oder spezieller Hardware teurer macht als bei PBKDF2.


### Frage 5: Message Authentication Code

`HMACTest` berechnet einen HMAC:

```Java
String key = "d77cc40cf67845a619bcee9113093780c843fadf252db07a5fa87fec7bd8c385";
Key hmacKey = new SecretKeySpec(Hex.decodeHex(key.toCharArray()), "HmacSHA256");

Mac hmac = Mac.getInstance("HmacSHA256");
hmac.init(hmacKey);
hmac.update(inputBytes);
byte[] macBytes = hmac.doFinal();
```

Welche Aussagen sind richtig?

- [ ] A) Ein HMAC bietet Nichtabstreitbarkeit (Non-Repudiation): Ein
  Dritter kann beweisen, welcher der beiden Kommunikationspartner die
  Nachricht erstellt hat.
- [ ] B) Ein HMAC schützt die Integrität und Authentizität der Nachricht,
  aber nicht ihre Vertraulichkeit.
- [ ] C) Den Schlüssel als Hex-String im Quellcode zu speichern ist in
  Produktion akzeptabel, da die Hex-Kodierung den Schlüssel verbirgt.
- [ ] D) Der Empfänger benötigt denselben geheimen Schlüssel, um den HMAC
  neu zu berechnen und zu überprüfen.


### Frage 6: AES im Counter Mode

`SymmetricEncryption-File` verschlüsselt Dateien wie folgt. Schlüssel und
IV werden dem Konstruktor übergeben und für **jede** Datei verwendet:

```Java
cipher = Cipher.getInstance("AES/CTR/NoPadding");
key = new SecretKeySpec(keyBytes, "AES");
iv = new IvParameterSpec(ivBytes);
...
cipher.init(Cipher.ENCRYPT_MODE, key, iv);
byte[] cipherText = cipher.doFinal(data);
```

Welche Aussagen sind richtig?

- [ ] A) Werden zwei Dateien mit demselben Schlüssel und IV im CTR-Modus
  verschlüsselt, entsteht derselbe Schlüsselstrom, sodass das XOR beider
  Chiffretexte dem XOR beider Klartexte entspricht.
- [ ] B) Der CTR-Modus erkennt Manipulationen: Kippt ein Angreifer ein Bit
  im Chiffretext, schlägt die Entschlüsselung mit einer Exception fehl.
- [ ] C) Der CTR-Modus benötigt kein Padding, daher hat der Chiffretext
  dieselbe Länge wie der Klartext.
- [ ] D) Ein Wechsel zu `AES/ECB/PKCS5Padding` würde das IV-Problem lösen,
  da ECB keinen IV benötigt.


### Frage 7: AES im Galois/Counter Mode

`AES256_GCM_Test` verwendet:

```Java
cipher = Cipher.getInstance("AES/GCM/NoPadding");
iv = new byte[cipher.getBlockSize()];    // 16 bytes
random.nextBytes(iv);
cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(128, iv));
byte[] cipherText = cipher.doFinal(plainText);
```

Welche Aussagen sind richtig?

- [ ] A) Der IV muss genauso wie der Schlüssel geheim gehalten werden.
- [ ] B) GCM bietet Vertraulichkeit und Integrität: Wird der Chiffretext
  manipuliert, schlägt die Entschlüsselung mit einer
  `AEADBadTagException` fehl.
- [ ] C) Bei einer 32 Byte langen Nachricht ist das Ergebnis von
  `doFinal()` 48 Bytes lang, da das 128 Bit lange Authentication Tag
  angehängt wird.
- [ ] D) Die empfohlene IV-Länge für GCM beträgt 12 Bytes (96 Bit),
  nicht die Blockgröße von 16 Bytes.


### Frage 8: RSA-Verschlüsselung

`AsymmetricEncryption-File` verschlüsselt ganze Dateien mit RSA:

```Java
cipher = Cipher.getInstance("RSA");
...
cipher.init(Cipher.ENCRYPT_MODE, publicKey);
byte[] cipherText = cipher.doFinal(data);
...
cipher.init(Cipher.DECRYPT_MODE, privateKey);
byte[] plain = cipher.doFinal(data);
```

Welche Aussagen sind richtig?

- [ ] A) Jeder, der den öffentlichen Schlüssel besitzt, kann eine Datei
  verschlüsseln, aber nur der Besitzer des privaten Schlüssels kann sie
  entschlüsseln.
- [ ] B) Mit einem 2048-Bit-Schlüssel kann RSA Dateien beliebiger Größe
  verschlüsseln.
- [ ] C) `Cipher.getInstance("RSA")` überlässt die Wahl von Modus und
  Padding dem Provider; besser ist es, die vollständige Transformation
  anzugeben, z.B. `RSA/ECB/OAEPWithSHA-256AndMGF1Padding`.
- [ ] D) In der Praxis wird hybride Verschlüsselung verwendet: Die Daten
  werden mit einem zufälligen AES-Schlüssel verschlüsselt, und nur dieser
  Schlüssel wird mit RSA verschlüsselt (wie der "JWE Encrypted Key" in
  einem JWE-Token).


### Frage 9: Digitale Signaturen

`SignatureTest` signiert und verifiziert eine Nachricht:

```Java
Signature privateSignature = Signature.getInstance("SHA256withRSA");
privateSignature.initSign(privateKey);
privateSignature.update(plainText);
byte[] signature = privateSignature.sign();

Signature publicSignature = Signature.getInstance("SHA256withRSA");
publicSignature.initVerify(publicKey);
publicSignature.update(plainText);
boolean result = publicSignature.verify(signature);
```

Welche Aussagen sind richtig?

- [ ] A) Die Nachricht wird mit dem privaten Schlüssel signiert, und
  jeder, der den öffentlichen Schlüssel besitzt, kann die Signatur
  verifizieren.
- [ ] B) Nach dem Signieren wird die Nachricht verschlüsselt, sodass nur
  der Besitzer des öffentlichen Schlüssels sie lesen kann.
- [ ] C) Im Gegensatz zu einem HMAC bietet eine digitale Signatur
  Nichtabstreitbarkeit, da nur der Besitzer des privaten Schlüssels sie
  erstellen kann.
- [ ] D) Eine erfolgreiche Verifikation beweist, dass der öffentliche
  Schlüssel der Person gehört, die behauptet, ihn zu besitzen.


### Frage 10: Digitale Zertifikate

In `DigitalSignatures-JAR-Signing` wird ein Schlüsselpaar mit
`keytool -genkeypair` erzeugt und eine JAR-Datei mit `jarsigner`
signiert.

Welche Aussagen sind richtig?

- [ ] A) Ein selbstsigniertes Zertifikat (Besitzer gleich Aussteller)
  beweist die Identität seines Besitzers genauso gut wie ein Zertifikat,
  das von einer Certificate Authority signiert wurde.
- [ ] B) `jarsigner` signiert die JAR-Datei mit dem öffentlichen
  Schlüssel, sodass jeder sie mit dem privaten Schlüssel verifizieren
  kann.
- [ ] C) Ein X.509-Zertifikat enthält den privaten Schlüssel seines
  Besitzers, damit der Empfänger Signaturen verifizieren kann.
- [ ] D) Ein Zertifikat bindet einen öffentlichen Schlüssel an eine
  Identität, und diese Bindung ist durch die Signatur des Ausstellers
  geschützt.


## Antworten

### Antwort 1: B

* A) Falsch. `Math.random()` verwendet intern eine Instanz von
    `java.util.Random`, einem nicht-kryptographischen PRNG.
* B) Richtig. Ein PRNG ist deterministisch: Derselbe Seed erzeugt immer
    dieselbe Folge. Wer den Seed kennt, kann alle Werte reproduzieren.
* C) Falsch. `java.util.Random` ist nur für eine Gleichverteilung
    ausgelegt, nicht für Unvorhersagbarkeit. Die aktuelle Zeit ist leicht
    zu erraten, und der interne Zustand kann aus wenigen Ausgaben
    rekonstruiert werden.
* D) Falsch. Wird `setSeed()` vor dem ersten `nextBytes()` aufgerufen,
    verwendet der SUN-`SHA1PRNG` **nur** diesen Seed, und die Ausgabe wird
    vorhersagbar. Verwenden Sie `new SecureRandom()` ohne festen Seed.


### Antwort 2: A, B, C

* A) Richtig. Eine Hashfunktion komprimiert eine Eingabe beliebiger Länge
    auf eine Ausgabe fester Länge (256 Bit = 32 Bytes).
* B) Richtig. Hex verwendet 2 Zeichen pro Byte (64), Base64 verwendet
    4 Zeichen pro 3 Bytes, einschließlich Padding (44).
* C) Richtig. Diese Eigenschaft macht Digests nützlich, um die Integrität
    von Daten zu überprüfen.
* D) Falsch. Ein Hash hat keinen Schlüssel. Ein Angreifer, der die Datei
    ersetzt, kann einfach einen neuen passenden Hash berechnen. Die
    Prüfsumme muss aus einer vertrauenswürdigen Quelle stammen, oder es
    muss ein MAC bzw. eine digitale Signatur verwendet werden.


### Antwort 3: A, C, D

* A) Richtig. Jeder Hash muss einzeln angegriffen werden.
* B) Falsch. Der Salt wird zusammen mit dem Hash gespeichert (hier als
    die ersten 16 Bytes des Ergebnisses). Er muss nicht geheim sein, nur
    zufällig und eindeutig.
* C) Richtig. Eine schnelle Hashfunktion erlaubt Milliarden von Versuchen
    pro Sekunde auf einer GPU. Passwörter sollten mit einer langsamen
    Funktion wie BCrypt, scrypt, PBKDF2 oder Argon2 gespeichert werden.
* D) Richtig. Die Ausführungszeit von `Arrays.equals()` hängt von der
    Position des ersten unterschiedlichen Bytes ab, was ein Angreifer
    messen kann. Beachten Sie auch, dass der Methodenname
    `encryptPassword()` irreführend ist: Eine Hashfunktion ist keine
    Verschlüsselung und kann nicht umgekehrt werden.


### Antwort 4: A, B, C, D

* A) Richtig. Das Format `iterations:salt:hash` enthält alle für die
    Verifikation nötigen Parameter, wie das BCrypt-Format `$2a$10$...`.
* B) Richtig. OWASP empfiehlt z.B. 1.300.000 Iterationen für
    PBKDF2-HMAC-SHA1 und 600.000 für PBKDF2-HMAC-SHA256.
* C) Richtig. Der Aufwand steigt exponentiell (2^cost), daher verdoppelt
    jede Erhöhung um eins die Zeit: 2^12 / 2^10 = 4.
* D) Richtig. scrypt benötigt viel Speicher, dessen Bereitstellung für
    viele parallele Versuche teuer ist. Beachten Sie, dass der Parameter
    `N = 16` im Beispiel nur zur Demonstration dient; reale Anwendungen
    verwenden deutlich höhere Werte (z.B. 2^17).


### Antwort 5: B, D

* A) Falsch. Sender und Empfänger teilen denselben Schlüssel, daher
    könnten beide den HMAC erstellt haben. Nichtabstreitbarkeit erfordert
    eine digitale Signatur.
* B) Richtig. Die Nachricht wird im Klartext gesendet. Wird
    Vertraulichkeit benötigt, muss die Nachricht zusätzlich verschlüsselt
    werden.
* C) Falsch. Hex ist eine Kodierung, kein Schutz. Ein Schlüssel im
    Quellcode landet im Versionskontrollsystem und in jedem Build.
    Geheime Schlüssel gehören in einen Key Store, einen Secrets Manager
    oder eine Umgebungsvariable.
* D) Richtig. Der Empfänger berechnet den HMAC mit dem gemeinsamen
    geheimen Schlüssel neu und vergleicht ihn mit dem empfangenen Wert.


### Antwort 6: A, C

* A) Richtig. Der CTR-Modus funktioniert wie eine Stromchiffre: Der
    Chiffretext ist der Klartext XOR einem Schlüsselstrom, der nur von
    Schlüssel und IV abhängt. Ist ein Klartext bekannt, kann der andere
    rekonstruiert werden. Jede Verschlüsselung benötigt einen neuen
    zufälligen IV, der zusammen mit dem Chiffretext gespeichert wird.
* B) Falsch. CTR bietet nur Vertraulichkeit. Das Kippen eines Bits im
    Chiffretext kippt dasselbe Bit im Klartext, ohne jeden Fehler.
    Verwenden Sie einen authentifizierten Modus wie GCM oder fügen Sie
    einen HMAC hinzu.
* C) Richtig. CTR ist ein Streaming-Modus, daher ist kein Padding nötig.
* D) Falsch. ECB verschlüsselt identische Klartextblöcke zu identischen
    Chiffretextblöcken, sodass Muster in den Daten sichtbar bleiben.
    Verwenden Sie niemals ECB.


### Antwort 7: B, C, D

* A) Falsch. Der IV muss für jede Verschlüsselung mit demselben Schlüssel
    **eindeutig** sein, ist aber nicht geheim. Er wird zusammen mit dem
    Chiffretext gesendet (siehe den JWE Initialization Vector).
* B) Richtig. GCM ist ein authentifizierter Verschlüsselungsmodus (AEAD).
    Das Authentication Tag wird überprüft, bevor der Klartext
    zurückgegeben wird.
* C) Richtig. GCM ist ein Counter-Modus, daher hat der Chiffretext die
    Länge des Klartexts (32 Bytes), plus das 16 Byte lange Tag. Beachten
    Sie, dass die Variable `GMC_NONCE_LENGTH = 128` im Beispiel
    eigentlich die **Tag-Länge** in Bit ist, nicht die Nonce-Länge.
* D) Richtig. NIST SP 800-38D empfiehlt 96-Bit-IVs. Andere Längen sind
    möglich, werden aber mit einem zusätzlichen Hash-Schritt verarbeitet.
    Die Wiederverwendung einer Nonce mit demselben Schlüssel ist bei GCM
    katastrophal: Sie offenbart das XOR der Klartexte und ermöglicht das
    Fälschen von Tags.


### Antwort 8: A, C, D

* A) Richtig. Das löst das Schlüsselverteilungsproblem der symmetrischen
    Verschlüsselung: Der öffentliche Schlüssel muss nicht geheim gehalten
    werden.
* B) Falsch. RSA kann nur Daten verschlüsseln, die kleiner sind als die
    Schlüsselgröße abzüglich Padding, z.B. höchstens 245 Bytes bei einem
    2048-Bit-Schlüssel und PKCS#1-v1.5-Padding. Größere Dateien führen zu
    einer `IllegalBlockSizeException`. RSA ist außerdem viel langsamer
    als AES.
* C) Richtig. Der SunJCE-Provider verwendet standardmäßig
    `RSA/ECB/PKCS1Padding`, das anfällig für Padding-Oracle-Angriffe ist.
    OAEP ist das empfohlene Padding für RSA-Verschlüsselung.
* D) Richtig. Hybride Verschlüsselung kombiniert die Vorteile beider: die
    schnelle symmetrische Chiffre für die Daten und die asymmetrische
    Chiffre für den Schlüsselaustausch.


### Antwort 9: A, C

* A) Richtig. `SHA256withRSA` berechnet den SHA-256-Hash der Nachricht
    und signiert ihn mit dem privaten Schlüssel. Die Verifikation
    verwendet den öffentlichen Schlüssel.
* B) Falsch. Eine Signatur verschlüsselt die Nachricht nicht. Sie schützt
    Integrität und Authentizität, nicht die Vertraulichkeit.
* C) Richtig. Bei einem HMAC kennen beide Partner denselben Schlüssel.
    Bei einer Signatur kann nur der Besitzer des privaten Schlüssels
    signieren.
* D) Falsch. Die Verifikation beweist nur, dass die Nachricht mit dem
    privaten Schlüssel signiert wurde, der zu **diesem** öffentlichen
    Schlüssel gehört. Wem der Schlüssel gehört, muss separat bestätigt
    werden, z.B. durch ein Zertifikat, das von einer vertrauenswürdigen
    CA signiert wurde.


### Antwort 10: D

* A) Falsch. Ein selbstsigniertes Zertifikat wird mit dem eigenen
    Schlüssel des Besitzers signiert, daher kann jeder eines mit
    beliebigem Namen erstellen. Ihm kann nur vertraut werden, wenn sein
    Fingerprint über einen separaten, vertrauenswürdigen Kanal überprüft
    wird. Deshalb zeigt `jarsigner` eine Warnung an.
* B) Falsch. Es ist genau umgekehrt: Die JAR-Datei wird mit dem
    **privaten Schlüssel** aus dem Keystore signiert und mit dem
    öffentlichen Schlüssel aus dem Zertifikat verifiziert.
* C) Falsch. Ein Zertifikat enthält den **öffentlichen Schlüssel**,
    Identifikationsinformationen und den Namen des Ausstellers. Der
    private Schlüssel verlässt niemals seinen Besitzer.
* D) Richtig. Die CA signiert den Inhalt des Zertifikats mit ihrem
    privaten Schlüssel. Jeder, der dem öffentlichen Schlüssel der CA
    vertraut, kann überprüfen, dass der öffentliche Schlüssel zur
    genannten Identität gehört.


*Egon Teiniker, 2016-2026, GPL v3.0*
