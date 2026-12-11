# Quiz: Secure Coding

Die folgenden Fragen beziehen sich auf die Beispiele in diesem Verzeichnis.
Jede Frage hat vier Antwortmöglichkeiten, und **1 bis 4 Antworten sind richtig**.
Wählen Sie **alle** richtigen Antworten aus.


## Fragen

### Frage 1: Defensive Kopien

`PrivateList` enthält die Klasse `User` mit einer Liste von
`EMail`-Objekten:

```Java
private List<EMail> mails = new ArrayList<EMail>();

public final List<EMail> getMails()
{
    // Vulnerability: return mails;
    List<EMail> list = new ArrayList<EMail>();
    for(EMail mail : mails)
        list.add(new EMail(mail.getAddress()));
    return list;
}

public final void setMails(final List<EMail> mails)
{
    if(mails == null)
        throw new IllegalArgumentException();
    // Vulnerability: this.mails = mails;
    this.mails = new ArrayList<EMail>();
    for(int i=0; i< mails.size();i++)
        this.mails.add(new EMail(mails.get(i).getAddress()));
}
```

Welche Aussagen sind richtig?

- [ ] A) Mit `return mails;` könnte ein Aufrufer den internen Zustand
  eines `User`-Objekts ändern, ohne eine seiner Methoden aufzurufen.
- [ ] B) Die Deklaration von `getMails()` als `final` verhindert, dass
  der Aufrufer die zurückgegebene Liste verändert.
- [ ] C) Ohne die Kopie in `setMails()` könnte der Aufrufer seine
  Referenz auf die Liste behalten und die Mails des Benutzers später
  verändern.
- [ ] D) Sind die Listenelemente veränderlich, reicht es nicht aus, nur
  die Liste zu kopieren (`new ArrayList<>(mails)`); die Elemente müssen
  ebenfalls kopiert werden.


### Frage 2: Klonen

`Java-Clone` enthält die Klasse `WrongUserList`:

```Java
public class WrongUserList implements Cloneable
{
    private List<User> users = new ArrayList<User>();
    ...
    @Override
    public WrongUserList clone() throws CloneNotSupportedException
    {
        return (WrongUserList)super.clone();
    }
}
```

Welche Aussagen sind richtig?

- [ ] A) `super.clone()` ruft den Konstruktor von `WrongUserList` auf,
  daher werden alle Validierungen im Konstruktor ausgeführt.
- [ ] B) Das Original und der Klon teilen sich dieselbe `users`-Liste
  (flache Kopie).
- [ ] C) Die Implementierung von `Cloneable` garantiert, dass eine tiefe
  Kopie aller Felder erstellt wird.
- [ ] D) Wird ein Benutzer zur Liste des Klons hinzugefügt, wird er auch
  zur Liste des Originals hinzugefügt.


### Frage 3: Unveränderliche Objekte

`ImmutableMessage` und `Record-Person` enthalten:

```Java
public final class Message
{
    private final long id;
    private final List<String> data;
    // constructor and getData() create copies of the list
    ...
}

public record Person (String name, String address) {}
```

Welche Aussagen sind richtig?

- [ ] A) Die Deklaration des Feldes `data` als `private final` macht den
  Inhalt der Liste unveränderlich.
- [ ] B) Die Klasse `Message` ist `final` deklariert, daher kann keine
  Subklasse veränderlichen Zustand hinzufügen oder ihre Methoden
  überschreiben.
- [ ] C) `Person` ist unveränderlich, da die Felder eines Records `final`
  sind und `String` unveränderlich ist.
- [ ] D) Ein Record `record Message(long id, List<String> data) {}` ohne
  eigenen Konstruktor und Accessor ist **nicht** unveränderlich, da der
  Aufrufer die Liste weiterhin verändern kann.


### Frage 4: Reflection

`Reflection-Attack` enthält:

```Java
User user = new User(7, "teini", "*****");
Field id = user.getClass().getDeclaredField("id");   // private int id;
id.setAccessible(true);
id.setInt(user, 17);
Assert.assertEquals(17, user.getId());
```

Welche Aussagen sind richtig?

- [ ] A) Zugriffsmodifikatoren wie `private` sind kein
  Sicherheitsmechanismus gegen Code, der in derselben Anwendung läuft;
  Reflection kann sie umgehen.
- [ ] B) Die private Methode `setId()` kann von außerhalb der Klasse
  nicht aufgerufen werden, auch nicht mit Reflection.
- [ ] C) Liegt `User` in einem benannten Modul, dessen Package nicht
  `opens` ist, schlägt `setAccessible(true)` mit einer
  `InaccessibleObjectException` fehl.
- [ ] D) Ein Reflection-Angriff erfordert den Quellcode der Klasse.


### Frage 5: Sealed Classes

`SealedClasses` enthält:

```Java
public sealed class User permits Admin { ... }

public non-sealed class Admin extends User { ... }

public class Attacker extends Admin { ... }
```

Welche Aussagen sind richtig?

- [ ] A) Eine `sealed`-Klasse kann nicht instanziiert werden, nur ihre
  erlaubten Subklassen.
- [ ] B) `Attacker` kompiliert, da `Admin` als `non-sealed` deklariert
  ist, was die Klasse wieder für Erweiterungen öffnet.
- [ ] C) `sealed` schränkt ein, welche Klassen die Methoden von `User`
  aufrufen dürfen.
- [ ] D) Wäre `Admin` als `final` deklariert, wäre die Klassenhierarchie
  geschlossen und `Attacker` würde nicht kompilieren.


### Frage 6: Objektserialisierung

`Java-Serialization-Attack` enthält die Klasse `FileEntry`:

```Java
private void readObject(ObjectInputStream in)
        throws IOException, ClassNotFoundException
{
    in.defaultReadObject();
    FileOutputStream file = new FileOutputStream(getPath());
    file.write(getContent());
    file.close();
}
```

Die Anwendung erwartet ein `Product`, liest aber die Datei `data.bin`,
die ein serialisiertes `FileEntry` enthält:

```Java
ObjectInputStream ois = new ObjectInputStream(in);
Product copy = (Product) ois.readObject(); // ClassCastException
```

Welche Aussagen sind richtig?

- [ ] A) Der Cast auf `Product` verhindert, dass Objekte anderer Typen
  deserialisiert werden.
- [ ] B) `FileEntry.readObject()` wird ausgeführt, **bevor** die
  `ClassCastException` auftritt, daher wird die Datei `evil.exe`
  geschrieben.
- [ ] C) Durch Verändern von `product.bin` mit einem Hex-Editor kann ein
  Angreifer ein `Product` mit `quantity <= 0` erzeugen, da die
  Deserialisierung den Setter `setQuantity()` nicht aufruft.
- [ ] D) Ein `ObjectInputFilter`, der nur erwartete Klassen zulässt,
  entschärft diese Art von Angriff.


### Frage 7: Datenrepräsentation

Die Beispiele in `Representation` enthalten:

```Java
int result = Integer.MAX_VALUE + 1;

public int add(int a, int b)
{
    long result = (long) a + (long) b;
    return intRangeCheck(result);   // throws ArithmeticException
}

int i = 6789;
double d = i / 100;

BigDecimal big1 = new BigDecimal(0.1);
BigDecimal big2 = new BigDecimal("0.1");
```

Welche Aussagen sind richtig?

- [ ] A) `Integer.MAX_VALUE + 1` läuft stillschweigend auf
  `Integer.MIN_VALUE` über, ohne jede Exception.
- [ ] B) Mit dem größeren Typ `long` zu rechnen und den Wertebereich vor
  der Rückumwandlung in `int` zu prüfen, erkennt einen Überlauf.
- [ ] C) `d` hat den Wert `67.0`, da die Division mit Ganzzahlen
  durchgeführt wird, bevor das Ergebnis in `double` umgewandelt wird.
- [ ] D) `big2` repräsentiert exakt 0.1, während `big1` die binäre
  Näherung des `double`-Literals enthält.


### Frage 8: Eingabevalidierung

Das Value Object `EMail` validiert seine Eingabe:

```Java
public EMail(String address)
{
    if(address == null)
        throw new IllegalArgumentException("Address is null!");
    String s = Normalizer.normalize(address, Form.NFKC);
    Matcher m = ADDRESS_PATTERN.matcher(s);
    if(!m.matches())
        throw new IllegalArgumentException("Invalid address!");
    this.address = address;
}

private final static Pattern ADDRESS_PATTERN =
    Pattern.compile("^[a-z0-9._%+-]+@[a-z0-9.-]+\\.[a-z]{2,4}$");
```

Welche Aussagen sind richtig?

- [ ] A) Das Pattern ist eine Allowlist: Alles, was nicht dem erwarteten
  Format entspricht, wird abgelehnt.
- [ ] B) Der Konstruktor speichert den normalisierten Wert, der validiert
  wurde.
- [ ] C) Die Normalisierung mit NFKC ist notwendig, da z.B. das
  Unicode-Zeichen `﹤` sonst nicht als `<` erkannt würde.
- [ ] D) Da `EMail` im Konstruktor validiert und unveränderlich ist, hat
  jedes `EMail`-Objekt in der Anwendung die Validierung durchlaufen.


### Frage 9: Output Encoding

Die Beispiele in `OutputEncoding` enthalten:

```Java
String html = Encode.forHtmlContent("<script>");
// => "&lt;script&gt;"

String s = "app?path=\\..\\..\\home&username=homer";
String urlString = new URLCodec().encode(s);
// => "app%3Fpath%3D%5C..%5C..%5Chome%26username%3Dhomer"
```

Welche Aussagen sind richtig?

- [ ] A) Werden alle Eingaben validiert, ist Output Encoding nicht mehr
  notwendig.
- [ ] B) HTML-Encoding ist für jeden Ausgabekontext ausreichend, z.B.
  auch innerhalb von JavaScript-Code oder URLs.
- [ ] C) Durch das HTML-Encoding zeigt der Browser den Text `<script>` an,
  statt ihn als Tag zu interpretieren.
- [ ] D) URL-Encoding schützt die Parameterwerte, da es sie verschlüsselt.


### Frage 10: Fehlerbehandlung und Logging

`log4j-LogForgingAttack` enthält:

```Java
logger.info("bart\n2099-01-01 00:00:00,000 [main] INFO HACK!!!!");

public static String encode(String message)
{
    message = Normalizer.normalize(message, Normalizer.Form.NFKC);
    String log = message.replaceAll("[\n\r]", "_");
    return log;
}
```

Welche Aussagen sind richtig?

- [ ] A) Detaillierte Fehlermeldungen, einschließlich Stack Traces und
  Datenbankfehlern, sollten dem Benutzer angezeigt werden, um bei der
  Behebung des Problems zu helfen.
- [ ] B) Ohne Encoding kann ein Angreifer, der einen geloggten Wert
  kontrolliert (z.B. einen Benutzernamen), einen gefälschten Logeintrag
  einfügen.
- [ ] C) `LogEncoder` schützt auch vor Log4Shell (CVE-2021-44228), da er
  Zeilenumbrüche entfernt.
- [ ] D) Catch-Blöcke können nicht getestet werden, daher ist es nicht
  sinnvoll, ihre Codeabdeckung zu messen.


## Antworten

### Antwort 1: A, C, D

* A) Richtig. Der Aufrufer erhält eine Referenz auf die private Liste und
    kann Elemente hinzufügen, entfernen oder ersetzen. Jede Validierung
    in `setMails()` wird umgangen.
* B) Falsch. `final` verhindert nur das Überschreiben der Methode in
    einer Subklasse. Es hat keine Auswirkung auf das zurückgegebene
    Objekt.
* C) Richtig. Veränderliche Eingaben müssen genauso defensiv kopiert
    werden wie veränderliche Ausgaben.
* D) Richtig. Eine flache Kopie der Liste würde sich die `EMail`-Objekte
    weiterhin teilen. Deshalb erzeugen beide Methoden neue
    `EMail`-Objekte (tiefe Kopie). Ist `EMail` unveränderlich, wäre das
    Teilen der Elemente sicher.


### Antwort 2: B, D

* A) Falsch. `Object.clone()` erstellt die Kopie, ohne einen Konstruktor
    aufzurufen, daher werden Validierungen im Konstruktor umgangen.
* B) Richtig. Die Standardimplementierung kopiert jedes Feld, daher wird
    nur die Referenz auf die Liste kopiert.
* C) Falsch. `Cloneable` ist nur ein Marker-Interface. Die tiefe Kopie
    muss in `clone()` implementiert werden, z.B. wie in `UserList`.
* D) Richtig. Beide Objekte verwenden dasselbe Listenobjekt. Eine
    Alternative mit voller Kontrolle ist ein Copy-Konstruktor, wie in
    `CopyConstructor` gezeigt (`Order(Order order)`).


### Antwort 3: B, C, D

* A) Falsch. `final` bedeutet nur, dass die Referenz nicht geändert
    werden kann. Die Liste selbst bleibt veränderlich. Deshalb erzeugen
    der Konstruktor und `getData()` Kopien.
* B) Richtig. Eine Subklasse könnte sonst `getData()` überschreiben und
    die interne Liste zurückgeben oder veränderliche Felder hinzufügen.
* C) Richtig. Records sind implizit `final`, und ihre Felder sind
    `private final`. Da `String` unveränderlich ist, ist es `Person`
    ebenfalls.
* D) Richtig. Der generierte Accessor `data()` gibt die Referenz auf die
    Liste zurück. `Record-Message` löst das mit einem eigenen Konstruktor
    und Accessor, die Kopien erzeugen.


### Antwort 4: A, C

* A) Richtig. `private` ist ein Mittel der Kapselung für den Compiler,
    kein Schutz gegen Code in derselben JVM.
* B) Falsch. `MethodTest` ruft das private `setId()` mit
    `getDeclaredMethod()`, `setAccessible(true)` und `invoke()` auf.
* C) Richtig. Seit Java 9 bietet das Modulsystem starke Kapselung: Deep
    Reflection ist nur für Packages möglich, die von ihrem Modul geöffnet
    werden (`opens`). Code im Classpath (unbenanntes Modul) ist nicht
    geschützt.
* D) Falsch. Die Namen von Feldern und Methoden sind in der Class-Datei
    enthalten und können mit `getDeclaredFields()` oder `javap`
    aufgelistet werden.


### Antwort 5: B, D

* A) Falsch. Eine Sealed Class kann eine normale, nicht abstrakte Klasse
    sein. Sie schränkt nur ein, welche Klassen von ihr **erben** dürfen.
* B) Richtig. Eine erlaubte Subklasse muss `final`, `sealed` oder
    `non-sealed` sein. `non-sealed` erlaubt uneingeschränkte Vererbung,
    was die Hierarchie wieder öffnet, z.B. für eine `Attacker`-Klasse.
* C) Falsch. Der Zugriff auf Methoden wird durch Zugriffsmodifikatoren
    gesteuert, nicht durch `sealed`.
* D) Richtig. Mit `final` erlaubt der Compiler nur die in `permits`
    aufgeführten Subklassen.


### Antwort 6: B, C, D

* A) Falsch. Der Cast erfolgt **nachdem** `readObject()` das Objekt
    erzeugt hat. Jede serialisierbare Klasse im Classpath kann
    eingeschleust werden.
* B) Richtig. Das ist das Kernproblem der Java-Deserialisierung: Code in
    `readObject()` einer unerwarteten Klasse wird mit vom Angreifer
    kontrollierten Daten ausgeführt. In Kombination mit geeigneten
    Klassen ("Gadget Chains") kann das zu Remote Code Execution führen.
* C) Richtig. `defaultReadObject()` schreibt die Feldwerte direkt. Ein
    eigenes `readObject()` sollte die Felder genauso validieren wie die
    Setter.
* D) Richtig. Eine Allowlist von Klassen wird geprüft, bevor die Objekte
    erzeugt werden. Noch besser: Deserialisieren Sie überhaupt keine
    nicht vertrauenswürdigen Daten, und verwenden Sie Formate wie JSON
    mit expliziter Validierung.


### Antwort 7: A, B, C, D

* A) Richtig. Java-Ganzzahltypen verwenden das Zweierkomplement und
    signalisieren keine Überläufe. Eine Prüfung wie `result > 0` würde
    fehlschlagen.
* B) Richtig. Das `long`-Ergebnis der Addition zweier `int`-Werte kann
    nicht überlaufen, daher ist die Bereichsprüfung zuverlässig.
    Alternativen sind `Math.addExact()` und `BigInteger`.
* C) Richtig. `6789 / 100` ist eine Ganzzahldivision (`67`). Mindestens
    ein Operand muss eine Gleitkommazahl sein, z.B. `i / 100.0`.
* D) Richtig. `0.1` kann binär nicht exakt dargestellt werden. Verwenden
    Sie den Konstruktor `BigDecimal(String)`, z.B. für Geldbeträge.


### Antwort 8: A, C, D

* A) Richtig. Allowlisting ist robuster als der Versuch, alle
    gefährlichen Eingaben aufzuzählen (Blocklist).
* B) Falsch. Der Konstruktor validiert den normalisierten String `s`,
    speichert aber die ursprüngliche `address`. Der gespeicherte Wert
    kann sich vom validierten unterscheiden. Der Konstruktor sollte
    stattdessen `s` speichern.
* C) Richtig. `﹤` (Small Less-Than Sign) wird durch NFKC zu `<`
    normalisiert. Eine Validierung vor der Normalisierung kann mit
    alternativen Unicode-Darstellungen umgangen werden.
* D) Richtig. Das ist der Hauptvorteil des Value-Object-Patterns: Die
    Validierung ist zentralisiert, und das Objekt kann nach seiner
    Erzeugung nicht in einen ungültigen Zustand versetzt werden.


### Antwort 9: C

* A) Falsch. Eingabevalidierung und Output Encoding ergänzen einander
    (Defense in Depth). Viele gültige Eingaben (z.B. der Name `O'Brien`)
    enthalten Zeichen, die in manchen Ausgabekontexten gefährlich sind.
* B) Falsch. Jeder Kontext hat seine eigenen Regeln. Der OWASP Encoder
    bietet z.B. `forHtmlAttribute()`, `forJavaScript()` und
    `forUriComponent()`.
* C) Richtig. `<` und `>` werden als `&lt;` und `&gt;` kodiert, was
    Cross-Site Scripting (XSS) verhindert.
* D) Falsch. URL-Encoding ist eine Kodierung ohne Schlüssel. Es stellt
    sicher, dass Zeichen wie `?`, `=` und `&` als Daten statt als
    URL-Syntax interpretiert werden.


### Antwort 10: B

* A) Falsch. Ausführliche Fehlermeldungen geben Informationen an
    Angreifer preis. Benutzer sollten eine allgemeine Fehlermeldung
    erhalten; die Details gehören in die Logdatei.
* B) Richtig. Der Zeilenumbruch beginnt eine neue Zeile, die wie ein
    echter Logeintrag aussieht. Das zerstört die Integrität der
    Logdatei, die zur Analyse von Angriffen benötigt wird.
* C) Falsch. Log4Shell wird durch Lookups wie `${jndi:ldap://...}`
    ausgelöst, die keine Zeilenumbrüche enthalten. Die Lösung ist ein
    Update von Log4j (2.17.1 oder neuer).
* D) Falsch. Catch-Blöcke können mit Test Doubles (Stubs oder Mocks)
    getestet werden, die Exceptions werfen. Die Codeabdeckung zeigt,
    welche Catch-Blöcke nicht getestet wurden.


*Egon Teiniker, 2016-2026, GPL v3.0*
