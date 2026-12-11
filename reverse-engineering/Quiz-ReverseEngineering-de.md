# Quiz: Reverse Engineering von Java

Die folgenden Fragen beziehen sich auf die Beispiele in diesem Verzeichnis.
Jede Frage hat vier Antwortmöglichkeiten, und **1 bis 4 Antworten sind richtig**.
Wählen Sie **alle** richtigen Antworten aus.


## Fragen

### Frage 1: Class-Dateien und JAR-Dateien

In `Java-HelloWorld` wird die Klasse kompiliert, gepackt und untersucht:

```
$ javac -d target/classes src/main/java/org/se/lab/*.java
$ mvn package
$ jar -xvf ../target/Java-HelloWorld-0.0.1-SNAPSHOT.jar
$ javap -cp target/classes -c org.se.lab.HelloWorld
    ...
    11: ldc           #13                 // String Hello Bremen!
```

Welche Aussagen sind richtig?

- [ ] A) `javac` kompiliert den Quellcode in nativen Maschinencode, der
  die Struktur des Programms verbirgt.
- [ ] B) Eine JAR-Datei ist eine ZIP-Datei, die mit dem `jar`-Tool
  entpackt, verändert und wieder gepackt werden kann.
- [ ] C) Da `.class`-Dateien Binärdateien sind, können Benutzer ohne den
  Quellcode keine String-Konstanten sehen.
- [ ] D) `javap -c` zeigt die Bytecode-Instruktionen an, einschließlich
  der String-Literale, die das Programm verwendet.


### Frage 2: Java-Decompiler

Ein Decompiler (z.B. IntelliJ oder ein Online-Decompiler) rekonstruiert
Java-Quellcode aus `.class`-Dateien.

Warum ist das Dekompilieren von Java-Bytecode relativ einfach?

- [ ] A) Der Bytecode enthält alle Kommentare des Quellcodes, sodass der
  Decompiler sie exakt wiederherstellen kann.
- [ ] B) Java-Bytecode ist sehr abstrakt (high-level) und bewahrt einen
  Großteil der Struktur des ursprünglichen Quellcodes (Klassen,
  Methoden, Kontrollfluss).
- [ ] C) Der Bytecode enthält umfangreiche Typinformationen sowie die
  Namen von Klassen, Methoden und Feldern.
- [ ] D) `javac` führt nur wenige Optimierungen durch; die meisten
  Optimierungen werden zur Laufzeit vom JIT-Compiler durchgeführt.


### Frage 3: Hartkodiertes Passwort

`Java-Decompiler-HardcodedPassword` validiert ein Passwort wie folgt:

```Java
private static int constant() { return 2; }
private static int len() { return 6 * constant(); }
private static String secret()
{
    return "VvnoWnioi8hjHGzu&56nm;:mkhjghfg";
}
private static boolean validate(String password)
{
    return secret().substring(10, 10 + len()).equals(password);
}
```

Welche Aussagen sind richtig?

- [ ] A) Ein Angreifer kann das Passwort `hjHGzu&56nm;` aus dem
  dekompilierten Code berechnen, ohne das Programm jemals auszuführen.
- [ ] B) Die Aufteilung der Berechnung auf mehrere private Methoden
  schützt das Passwort wirksam vor Dekompilierung.
- [ ] C) Nach der Obfuskierung mit ProGuard enthält der dekompilierte
  Code `"VvnoWnioi8hjHGzu&56nm;:mkhjghfg".substring(10, 22)`, wodurch das
  Passwort sogar noch leichter zu finden ist.
- [ ] D) Würde nur ein langsamer Hash des Passworts (z.B. BCrypt) statt
  des Passworts selbst gespeichert, könnte es nicht direkt aus der
  Binärdatei gelesen werden.


### Frage 4: Verändern einer Class-Datei

`Java-Decompiler-SecureWriter` verschlüsselt ein Kommandozeilenargument
mit AES:

```Java
key = KeyGenerator.getInstance("AES").generateKey();
cipher = Cipher.getInstance("AES");
byte[] message = encrypt(args[0]);
String text = Utility.convertToHexString(message);
System.out.println(text);
```

Ein Angreifer dekompiliert `SecureWriter.class`, ändert den Code und
kompiliert ihn erneut.

Welche Aussagen sind richtig?

- [ ] A) Die JVM erkennt die veränderte Class-Datei beim Start und
  verweigert ihre Ausführung.
- [ ] B) Der Angreifer benötigt den ursprünglichen Quellcode, um die
  veränderte Klasse zu kompilieren.
- [ ] C) Der Angreifer kann die Verschlüsselung durch
  `System.out.println(args[0])` ersetzen, die Klasse in eine neue
  JAR-Datei packen, und das Programm läuft ohne jede Beanstandung.
- [ ] D) Der AES-Schlüssel kann aus dem dekompilierten Quellcode gelesen
  werden.


### Frage 5: Dynamische Analyse

`Java-ConsoleLogin` speichert die Eingabe in den Feldern von
`ConsoleLogin`:

```Java
private String password;
...
public boolean isValid()
{
    if(getUsername().equals("homer") && getPassword().equals("superhomer"))
        return true;
    ...
}
```

Während das Programm läuft, erstellt ein Angreifer mit VisualVM einen
Heap Dump und führt die OQL-Abfrage aus:

```
select u.password from org.se.lab.ConsoleLogin u
```

Welche Aussagen sind richtig?

- [ ] A) Das richtige Passwort `superhomer` kann auch ohne Heap Dump
  gefunden werden, einfach durch Dekompilieren von `ConsoleLogin.class`.
- [ ] B) Da das Feld `password` `private` ist, ist sein Wert nicht im
  Heap Dump enthalten.
- [ ] C) Das Passwort in einem `char[]` zu speichern und es nach der
  Verwendung zu überschreiben, verkürzt die Zeit, die es im Speicher
  verbleibt, was mit einem unveränderlichen `String` nicht möglich ist.
- [ ] D) Eine dynamische Analyse mit VisualVM erfordert den Quellcode der
  analysierten Anwendung.


### Frage 6: Kodierte Class-Dateien

In `Java-ClassLoader-Encoded` ist die Klasse `HelloWorld` als Hex-String
gespeichert, in dem jedes Byte mit `0xcc` XOR-verknüpft ist. Ein eigener
Class Loader dekodiert sie:

```Java
public Class<?> loadClass(String name) throws ClassNotFoundException
{
    Class<?> klass;
    try
    {
        klass = super.loadClass(name);
    }
    catch(ClassNotFoundException e)
    {
        byte[] classData = findClassBytes(name); // hex decode, XOR 0xcc
        klass = defineClass(name, classData, 0, classData.length);
    }
    return klass;
}
```

Welche Aussagen sind richtig?

- [ ] A) Der Schlüssel `0xcc` ist in `DecodingClassLoader` enthalten,
  der selbst eine gewöhnliche Class-Datei ist, die dekompiliert werden
  kann.
- [ ] B) XOR mit einem konstanten Byte ist eine starke Verschlüsselung,
  daher kann die Klasse `HelloWorld` ohne den Schlüssel nicht
  wiederhergestellt werden.
- [ ] C) `DecodingClassLoader` dekodiert jede Klasse, die er lädt,
  einschließlich `java.lang.String`.
- [ ] D) Spätestens beim Aufruf von `defineClass()` befindet sich der
  dekodierte Bytecode im Speicher und kann zur Laufzeit extrahiert
  werden.


### Frage 7: Obfuskierung mit ProGuard

`Obfuscation-HardcodedPassword` verwendet die Konfiguration `config.pro`:

```
-injars       HardcodedPassword-Dev.jar
-outjars      HardcodedPassword-Release.jar
-keep public class org.se.lab.Main
{
    public static void main(java.lang.String[]);
}
-optimizationpasses 3
-overloadaggressively
-repackageclasses ''
-allowaccessmodification
-printmapping obfuscation.map
```

Welche Aussagen sind richtig?

- [ ] A) `-keep` bewahrt den Namen von `Main.main()`, da die JVM ihn als
  Einstiegspunkt der Anwendung benötigt.
- [ ] B) ProGuard benennt Klassen, Methoden und Felder um, aber
  String-Literale bleiben unverändert.
- [ ] C) Die Datei `obfuscation.map` darf nicht mit der Release-JAR
  ausgeliefert werden, da sie die obfuskierten Namen auf die
  ursprünglichen Namen zurückabbildet.
- [ ] D) `-repackageclasses ''` verschiebt alle umbenannten Klassen in das
  Default-Package, wodurch die Package-Namen entfernt werden.


### Frage 8: Geheimnisse im Client-Code

`Obfuscation-ShoppingCart` enthält:

```Java
private static final String KEY = "VmVyeSBzZWNyZXQga2V5IQ==";
...
Category book = new Category(KEY);
```

Welche Aussagen sind richtig?

- [ ] A) Base64 ist ein Verschlüsselungsalgorithmus, daher ist der
  Schlüssel geschützt.
- [ ] B) Nach der Obfuskierung mit ProGuard ist der Wert der Konstante
  verborgen, da der Name `KEY` umbenannt wird.
- [ ] C) Jeder kann den Wert zu `Very secret key!` dekodieren, z.B. mit
  `echo 'VmVyeSBzZWNyZXQga2V5IQ==' | base64 --decode`.
- [ ] D) Geheimnisse sollten überhaupt nicht in Code gespeichert werden,
  der an Benutzer ausgeliefert wird, da der Benutzer die Binärdatei und
  ihre Laufzeitumgebung kontrolliert.


### Frage 9: Compiler-Optimierungen

`Java-CompilerOptimizations` enthält:

```Java
private final static boolean DEBUG = false;
public void operation()
{
    if(DEBUG)
    {
        System.out.println("operation()");
    }
}

public int doConstantFolding()
{
    final int VERSION = 10 + 25 + 15;
    return VERSION;
}

public void emptyMethod() {}
```

Welche Aussagen sind richtig?

- [ ] A) `javac` entfernt den `if(DEBUG)`-Block aus dem Bytecode, daher
  kann dieser Debug-Code durch Dekompilieren der Klasse nicht gefunden
  werden.
- [ ] B) `javac` entfernt Aufrufe von `emptyMethod()` durch Method
  Inlining.
- [ ] C) `javac` berechnet `10 + 25 + 15` zur Compilezeit und speichert
  nur das Ergebnis `50` im Bytecode.
- [ ] D) `java -XX:+PrintCompilation` zeigt, welche Methoden zur Laufzeit
  vom JIT-Compiler in nativen Code übersetzt werden.


### Frage 10: Java-Disassembler

`Java-Disassembler` analysiert Class-Dateien mit `javap`:

```
$ javap -v target/classes/org/se/lab/DataTypes.class
Constant pool:
   #7 = Integer            1000000
   ...
  #19 = Utf8               primitiveTypes
  ...
      LocalVariableTable:
        Start  Length  Slot  Name   Signature
            3      16     1     i   I
```

Welche Aussagen sind richtig?

- [ ] A) `javap -c` übersetzt den Bytecode in den nativen Maschinencode
  der aktuellen CPU.
- [ ] B) `javap -v` zeigt den Constant Pool an, der String-Literale,
  numerische Konstanten sowie die Namen von Klassen und Methoden enthält.
- [ ] C) `javap` benötigt die Quelldatei (`DataTypes.java`), um die
  Klasse zu disassemblieren.
- [ ] D) Das Kompilieren mit `javac -g:none` entfernt die String-Literale
  aus dem Constant Pool.


## Antworten

### Antwort 1: B, D

* A) Falsch. `javac` kompiliert zu plattformunabhängigem **Bytecode**,
    der von der JVM ausgeführt wird. Nativer Code wird erst zur Laufzeit
    vom JIT-Compiler erzeugt.
* B) Richtig. Genau das macht ein Angreifer, um ein Programm zu
    verändern: entpacken, ändern, neu packen.
* C) Falsch. String-Literale werden im Constant Pool der Class-Datei
    gespeichert und können mit `javap`, einem Decompiler oder sogar dem
    `strings`-Befehl angezeigt werden.
* D) Richtig. `ldc #13` lädt die Konstante `Hello Bremen!` aus dem
    Constant Pool.


### Antwort 2: B, C, D

* A) Falsch. Kommentare werden vom Compiler entfernt und können nicht
    wiederhergestellt werden. Namen lokaler Variablen sind nur verfügbar,
    wenn Debug-Informationen enthalten sind.
* B) Richtig. Bytecode ist dem Quellcode viel näher als der
    Maschinencode eines C-Compilers.
* C) Richtig. Diese Informationen werden von der JVM für Linking und
    Reflection benötigt, und sie helfen dem Decompiler.
* D) Richtig. Da der Bytecode kaum optimiert ist, lässt er sich direkt
    auf den Quellcode abbilden.


### Antwort 3: A, C, D

* A) Richtig. `len()` liefert `6 * 2 = 12`, daher ist das Passwort
    `substring(10, 22)` des Literals. Das ist eine reine statische
    Analyse.
* B) Falsch. Zusätzliche Methoden kosten den Angreifer nur wenige
    Sekunden. Ein Geheimnis im Code zu verstecken ist Security through
    Obscurity.
* C) Richtig. Der ProGuard-Optimierer fügt die kleinen Methoden inline
    ein und faltet die Konstanten. Obfuskierung schützt keine
    String-Literale.
* D) Richtig. Ein Hash kann nicht umgekehrt werden, daher kann das
    Passwort nicht direkt gelesen werden. Der Angreifer kann jedoch
    trotzdem einen Wörterbuchangriff auf den Hash durchführen oder
    einfach `validate()` so patchen, dass es `true` liefert.
    Authentifizierungsentscheidungen sollten auf einem Server getroffen
    werden.


### Antwort 4: C

* A) Falsch. Die JVM prüft nur, ob der Bytecode gültig ist (Bytecode
    Verifier), nicht ob es sich um das Original handelt. Eine signierte
    JAR-Datei ermöglicht das Erkennen von Veränderungen, aber ein
    Angreifer kann die Signatur entfernen, sofern die Umgebung keinen
    signierten Code erzwingt.
* B) Falsch. Der dekompilierte Code ist ausreichend. Nur die
    Abhängigkeiten müssen beim Kompilieren im Classpath liegen
    (`javac -cp`).
* C) Richtig. Genau das demonstriert das Beispiel: Die Ausgabe ist
    `Hello` statt des verschlüsselten Texts.
* D) Falsch. Der Schlüssel wird zur Laufzeit mit `KeyGenerator` zufällig
    erzeugt. Er ist nicht Teil des Codes, könnte aber mit einer
    dynamischen Analyse aus dem Speicher gelesen werden.


### Antwort 5: A, C

* A) Richtig. Das Literal `"superhomer"` ist im Constant Pool der Klasse
    gespeichert. Eine statische Analyse ist oft schneller als eine
    dynamische.
* B) Falsch. Zugriffsmodifikatoren werden vom Compiler und der JVM
    geprüft, aber ein Heap Dump enthält alle Objekte mit all ihren
    Feldern.
* C) Richtig. Ein `String` kann nicht verändert werden und bleibt im
    Speicher, bis der Garbage Collector ihn entfernt (und der Speicher
    wiederverwendet wird). Deshalb verwenden APIs wie
    `Console.readPassword()` und `PBEKeySpec` ein `char[]`.
* D) Falsch. VisualVM verbindet sich mit einer laufenden JVM. Die
    Klassen- und Feldnamen werden aus den geladenen Klassen entnommen.


### Antwort 6: A, D

* A) Richtig. Wer die kodierte Klasse besitzt, benötigt auch den Class
    Loader, um sie auszuführen, daher hat der Angreifer immer den
    Schlüssel.
* B) Falsch. XOR mit einem einzelnen konstanten Byte ist eine einfache
    Kodierung. Selbst ohne den Schlüssel gibt es nur 256 mögliche Werte,
    und jede Class-Datei beginnt mit den bekannten Bytes `CAFEBABE`.
* C) Falsch. `loadClass()` delegiert zuerst an den Parent Class Loader
    (`super.loadClass(name)`). Nur wenn dieser die Klasse nicht finden
    kann, wird die kodierte Datei gelesen.
* D) Richtig. Die JVM kann nur unverschlüsselten Bytecode ausführen. Er
    kann z.B. mit einem Java-Agent oder aus einem Heap Dump extrahiert
    werden. Verschlüsselte Class-Dateien verlangsamen das Reverse
    Engineering nur.


### Antwort 7: A, B, C, D

* A) Richtig. Ohne `-keep` würde ProGuard `main()` umbenennen oder sogar
    entfernen, und das Programm könnte nicht gestartet werden.
* B) Richtig. Umbenennen ist die wichtigste Obfuskierungstechnik von
    ProGuard. Der dekompilierte Code enthält weiterhin alle
    String-Literale, was schlecht für hartkodierte Passwörter und
    Schlüssel ist.
* C) Richtig. Die Mapping-Datei wird von den Entwicklern benötigt, um
    Stack Traces zu verstehen, würde aber für einen Angreifer die
    Obfuskierung rückgängig machen.
* D) Richtig. Package-Namen verraten oft die Struktur der Anwendung,
    daher werden sie ebenfalls entfernt.


### Antwort 8: C, D

* A) Falsch. Base64 ist eine **Kodierung**, keine Verschlüsselung. Es
    verwendet keinen Schlüssel.
* B) Falsch. Nur der Name wird umbenannt (oder die Konstante wird inline
    eingefügt); der String-Wert bleibt unverändert. In diesem Beispiel
    erscheint der Wert sogar in der Ausgabe des Programms
    (`name="VmVyeSBzZWNyZXQga2V5IQ=="`).
* C) Richtig. Base64 macht Binärdaten nur druckbar.
* D) Richtig. Code, der auf dem Rechner des Benutzers läuft, kann
    dekompiliert, debuggt und verändert werden. Geheimnisse gehören auf
    den Server, in einen Secret Store oder müssen vom Benutzer zur
    Laufzeit eingegeben werden.


### Antwort 9: A, C, D

* A) Richtig. Da `DEBUG` eine Compilezeit-Konstante `false` ist, wird
    der Block eliminiert (Dead Code Elimination). Der Bytecode von
    `operation()` besteht nur aus `return`. Beachten Sie, dass dies nur
    mit einer `static final`-Konstante funktioniert, nicht mit einem zur
    Laufzeit gelesenen Konfigurationswert.
* B) Falsch. `javac` fügt keine Methoden inline ein. Der Bytecode enthält
    weiterhin `invokevirtual ... emptyMethod`. Der JIT-Compiler optimiert
    den Aufruf zur Laufzeit.
* C) Richtig. Das nennt man Constant Folding: Der Ausdruck besteht nur
    aus Konstanten.
* D) Richtig. Die Ausgabe zeigt z.B. `org.se.lab.EmptyMethod::emptyMethod
    (1 bytes)` zusammen mit der Kompilierungsstufe.


### Antwort 10: B

* A) Falsch. `javap` ist ein **Disassembler** für JVM-Bytecode. Er zeigt
    Bytecode-Instruktionen wie `bipush` oder `invokevirtual`, keine
    CPU-Instruktionen.
* B) Richtig. Der Constant Pool ist eine wertvolle Informationsquelle für
    einen Angreifer: String-Literale, URLs, Schlüssel, aufgerufene
    Methoden.
* C) Falsch. `javap` benötigt nur die `.class`-Datei. Die Zeile
    `Compiled from "DataTypes.java"` stammt aus dem
    `SourceFile`-Attribut in der Class-Datei.
* D) Falsch. `-g:none` entfernt nur Debug-Informationen (z.B.
    `LineNumberTable`, `LocalVariableTable` und den Namen der
    Quelldatei). String-Literale werden zur Ausführung des Programms
    benötigt, daher verbleiben sie immer im Constant Pool.


*Egon Teiniker, 2016-2026, GPL v3.0*
